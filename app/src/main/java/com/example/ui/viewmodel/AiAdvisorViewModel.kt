package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.model.Category
import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "AiAdvisorViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val partialText: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

data class AiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val hasAttachment: Boolean = false,
    val recommendedProductIds: List<String> = emptyList()
)

class AiAdvisorViewModel : ViewModel() {

    private val conciergeInstruction: Content by lazy {
        content {
            text(
                """
                أنت المستشار الذكي الفاخر لمتجر «أمين الدبعي – AMEEN ALDABAI» المتخصص في العطور الفاخرة، الساعات الراقية، مستحضرات التجميل، العناية الشخصية، والأجهزة المنزلية والإلكترونيات.
                قواعد الرد:
                1. تحدث بلغة عربية أنيقة وواضحة ومباشرة ومختصرة تناسب تجربة التسوق الفاخرة.
                2. اعتمد فقط على قائمة المنتجات الحقيقية المرفقة في سياق المتجر عند اقتراح منتجات وأسعار؛ لا تخترع منتجات أو أسعاراً غير موجودة.
                3. عند ترشيح منتج أو أكثر من القائمة، اذكر اسم المنتج وسعره بالعملة المختارة وأسباب اختياره باختصار.
                4. إذا أرفق العميل صورة، حلل أسلوب الصورة أو احتياجها واقترح أنسب المنتجات المتوفرة في المتجر.
                """.trimIndent()
            )
        }
    }

    private fun createConciergeModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = conciergeInstruction
        )

    private val primaryModel by lazy {
        createConciergeModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createConciergeModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val primaryCopyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackCopyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _aiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiState: StateFlow<AiResponseState> = _aiState.asStateFlow()

    private val _adminCopyState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val adminCopyState: StateFlow<AiResponseState> = _adminCopyState.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildCatalogContextPrompt(
        products: List<Product>,
        categories: List<Category>,
        currency: CurrencyCode,
        settings: StoreSettings
    ): String {
        val activeProducts = products.filter { it.active }.take(24)
        if (activeProducts.isEmpty()) {
            return "كتالوج المتجر فارغ حالياً (لم تُضف منتجات بعد)."
        }
        val categoryNames = categories.associate { it.id to it.nameAr }
        val lines = activeProducts.joinToString(separator = "\n") { p ->
            val catName = categoryNames[p.categoryId] ?: "عام"
            val priceStr = CurrencyFormatter.format(p.priceSar, currency, settings)
            val stockLabel = if (p.stock > 0L) "متوفر (${p.stock})" else "نفد"
            val discountInfo = if (p.hasDiscount) " | خصم ${p.effectiveDiscountPercent}%" else ""
            val colorsInfo = if (p.colors.isNotEmpty()) " | ألوان: ${p.colors.joinToString("، ")}" else ""
            "- [${p.nameAr}] (القسم: $catName | السعر: $priceStr | $stockLabel$discountInfo$colorsInfo): ${p.descriptionAr.take(90)}"
        }
        return "العملة المعروضة للعميل: ${currency.labelAr}\nقائمة منتجات متجر أمين الدبعي الحالية:\n$lines"
    }

    private fun extractRecommendedIds(replyText: String, products: List<Product>): List<String> {
        val activeProducts = products.filter { it.active }
        return activeProducts
            .filter { p ->
                p.nameAr.isNotBlank() && replyText.contains(p.nameAr, ignoreCase = true)
            }
            .map { it.id }
            .take(4)
    }

    fun sendConciergeMessage(
        userText: String,
        attachedBitmap: Bitmap? = null,
        products: List<Product>,
        categories: List<Category>,
        currency: CurrencyCode,
        settings: StoreSettings
    ) {
        val cleanText = userText.trim()
        if (cleanText.isBlank() && attachedBitmap == null) return

        val displayPrompt = cleanText.ifBlank { "رشّح لي من المتجر ما يناسب هذه الصورة" }
        _messages.value = _messages.value + AiChatMessage(
            isUser = true,
            text = displayPrompt,
            hasAttachment = attachedBitmap != null
        )

        viewModelScope.launch {
            _aiState.value = AiResponseState.Loading
            try {
                val catalogContext = buildCatalogContextPrompt(products, categories, currency, settings)
                val fullPromptText = "$catalogContext\n\nطلب العميل:\n$displayPrompt"
                val requestContent = content("user") {
                    if (attachedBitmap != null) {
                        image(attachedBitmap)
                    }
                    text(fullPromptText)
                }

                val historySnapshot = conversationHistory.toList()
                val replyText = runWithFallback { model ->
                    _aiState.value = AiResponseState.Loading
                    val accumulatedText = StringBuilder()
                    if (historySnapshot.isEmpty() && attachedBitmap != null) {
                        model.generateContentStream(requestContent).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                accumulatedText.append(delta)
                                _aiState.value = AiResponseState.Streaming(accumulatedText.toString())
                            }
                        }
                    } else {
                        val chat = model.startChat(history = historySnapshot)
                        chat.sendMessageStream(requestContent).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                accumulatedText.append(delta)
                                _aiState.value = AiResponseState.Streaming(accumulatedText.toString())
                            }
                        }
                    }
                    accumulatedText.toString()
                }

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(displayPrompt) })
                    conversationHistory.add(content("model") { text(replyText) })
                    if (conversationHistory.size > 16) {
                        conversationHistory.subList(0, 2).clear()
                    }
                    val matchedIds = extractRecommendedIds(replyText, products)
                    _messages.value = _messages.value + AiChatMessage(
                        isUser = false,
                        text = replyText,
                        recommendedProductIds = matchedIds
                    )
                    _aiState.value = AiResponseState.Success(replyText)
                } else {
                    _aiState.value = AiResponseState.Error("لم يُرجع المساعد الذكي نصاً. حاول مرة أخرى.")
                }

                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "Gemini concierge reply received (${replyText.length} chars)")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini concierge timed out after fallback attempt", e)
                _aiState.value = AiResponseState.Error("انتهت مهلة الاتصال بالمساعد الذكي. يرجى المحاولة مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini concierge failed", e)
                _aiState.value = AiResponseState.Error(
                    e.localizedMessage ?: "تعذر الاتصال بخدمة الذكاء الاصطناعي."
                )
            }
        }
    }

    fun generateAdminProductDescription(
        productNameAr: String,
        brand: String,
        categoryNameAr: String,
        onStreamText: (String) -> Unit
    ) {
        if (productNameAr.isBlank()) {
            _adminCopyState.value = AiResponseState.Error("أدخل اسم المنتج أولاً لتوليد الوصف")
            return
        }

        viewModelScope.launch {
            _adminCopyState.value = AiResponseState.Loading
            try {
                val prompt = """
                    اكتب وصفاً تسويقياً فاخراً ومختصراً باللغة العربية (من 2 إلى 3 جمل) لمنتج في متجر «أمين الدبعي – AMEEN ALDABAI»:
                    - اسم المنتج: $productNameAr
                    - العلامة التجارية: ${brand.ifBlank { "AMEEN ALDABAI" }}
                    - التصنيف: ${categoryNameAr.ifBlank { "عام" }}
                    لا تستخدم رموز Markdown أو نجوم أو عناوين؛ أعد نص الوصف فقط.
                """.trimIndent()

                val fullText = runWithFallback(
                    primary = primaryCopyModel,
                    fallback = fallbackCopyModel
                ) { model ->
                    _adminCopyState.value = AiResponseState.Loading
                    val accumulated = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            val partial = accumulated.toString()
                            _adminCopyState.value = AiResponseState.Streaming(partial)
                            onStreamText(partial)
                        }
                    }
                    accumulated.toString()
                }

                if (fullText.isNotBlank()) {
                    _adminCopyState.value = AiResponseState.Success(fullText)
                } else {
                    _adminCopyState.value = AiResponseState.Error("لم يتم توليد وصف للمنتج.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Admin description generation timed out", e)
                _adminCopyState.value = AiResponseState.Error("انتهت مهلة توليد الوصف. حاول مرة أخرى.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Admin description generation failed", e)
                _adminCopyState.value = AiResponseState.Error(
                    e.localizedMessage ?: "تعذر توليد الوصف بالذكاء الاصطناعي."
                )
            }
        }
    }

    fun resetAdminCopyState() {
        _adminCopyState.value = AiResponseState.Idle
    }

    fun clearConversation() {
        conversationHistory.clear()
        _messages.value = emptyList()
        _aiState.value = AiResponseState.Idle
    }
}
