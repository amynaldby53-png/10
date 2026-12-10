package com.example.ui.screens.admin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Banner
import com.example.data.model.Category
import com.example.data.model.Product
import com.example.ui.components.ProductArtwork
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.viewmodel.AiResponseState
import java.io.ByteArrayOutputStream

private val presetArtworks = listOf(
    "banner_perfumes" to "عطور فاخرة",
    "banner_watches" to "ساعات كلاسيك",
    "luxury_cosmetics" to "تجميل وعناية",
    "luxury_appliances" to "إلكترونيات وأجهزة"
)

private val categoryIconKeys = listOf(
    "perfume_men" to "عطر رجالي",
    "perfume_women" to "عطر نسائي",
    "cosmetics" to "تجميل",
    "watch_men" to "ساعة رجالية",
    "watch_women" to "ساعة نسائية",
    "electronics" to "إلكترونيات",
    "appliances" to "أجهزة منزلية",
    "personal_care" to "عناية شخصية",
    "soap" to "صابون ونظافة"
)

private fun encodePickedImageToBase64(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val original = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        if (original == null) return null

        val maxDim = 480
        val scale = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else original

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 72, out)
        val bytes = out.toByteArray()
        if (bytes.size > 240_000) null else Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductEditorDialog(
    initialProduct: Product? = null,
    categories: List<Category>,
    adminCopyState: AiResponseState = AiResponseState.Idle,
    onGenerateDescription: (productNameAr: String, brand: String, categoryNameAr: String, onStreamText: (String) -> Unit) -> Unit = { _, _, _, _ -> },
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    val context = LocalContext.current
    var nameAr by remember(initialProduct) { mutableStateOf(initialProduct?.nameAr.orEmpty()) }
    var nameEn by remember(initialProduct) { mutableStateOf(initialProduct?.nameEn.orEmpty()) }
    var brand by remember(initialProduct) { mutableStateOf(initialProduct?.brand ?: "AMEEN ALDABAI") }
    var descriptionAr by remember(initialProduct) { mutableStateOf(initialProduct?.descriptionAr.orEmpty()) }
    var categoryId by remember(initialProduct) {
        mutableStateOf(initialProduct?.categoryId ?: categories.firstOrNull()?.id.orEmpty())
    }
    var priceText by remember(initialProduct) { mutableStateOf(initialProduct?.priceSar?.toString().orEmpty()) }
    var oldPriceText by remember(initialProduct) { mutableStateOf(initialProduct?.oldPriceSar?.toString().orEmpty()) }
    var discountText by remember(initialProduct) { mutableStateOf(initialProduct?.discountPercent?.toString() ?: "0") }
    var stockText by remember(initialProduct) { mutableStateOf(initialProduct?.stock?.toString() ?: "10") }
    var colorsText by remember(initialProduct) { mutableStateOf(initialProduct?.colors?.joinToString("، ").orEmpty()) }
    var sizesText by remember(initialProduct) { mutableStateOf(initialProduct?.sizes?.joinToString("، ").orEmpty()) }
    var imageKey by remember(initialProduct) { mutableStateOf(initialProduct?.imageKey ?: "banner_perfumes") }
    var imageDataBase64 by remember(initialProduct) { mutableStateOf(initialProduct?.imageDataBase64) }
    var featured by remember(initialProduct) { mutableStateOf(initialProduct?.featured ?: false) }
    var newArrival by remember(initialProduct) { mutableStateOf(initialProduct?.newArrival ?: true) }
    var bestSeller by remember(initialProduct) { mutableStateOf(initialProduct?.bestSeller ?: false) }
    var active by remember(initialProduct) { mutableStateOf(initialProduct?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = encodePickedImageToBase64(context, uri)
            if (encoded != null) {
                imageDataBase64 = encoded
                error = null
            } else {
                error = "تعذر معالجة الصورة المختارة (تأكد من حجمها)"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initialProduct == null) "إضافة منتج جديد" else "تعديل المنتج",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Image Preview & Picker
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        ProductArtwork(
                            imageKey = imageKey,
                            imageDataBase64 = imageDataBase64,
                            contentDescription = nameAr,
                            modifier = Modifier.size(72.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("رفع صورة من الجهاز")
                        }
                        if (imageDataBase64 != null) {
                            TextButton(onClick = { imageDataBase64 = null }) {
                                Text("استخدام صورة افتراضية")
                            }
                        }
                    }
                }

                Text("أو اختر صورة جاهزة", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    presetArtworks.forEach { (key, label) ->
                        FilterChip(
                            selected = imageDataBase64 == null && imageKey == key,
                            onClick = {
                                imageDataBase64 = null
                                imageKey = key
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text("اسم المنتج بالعربية *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nameEn,
                    onValueChange = { nameEn = it },
                    label = { Text("الاسم بالإنجليزية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("العلامة التجارية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descriptionAr,
                    onValueChange = { descriptionAr = it },
                    label = { Text("الوصف") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                val isGeneratingCopy = adminCopyState is AiResponseState.Loading || adminCopyState is AiResponseState.Streaming
                OutlinedButton(
                    onClick = {
                        val catName = categories.firstOrNull { it.id == categoryId }?.nameAr.orEmpty()
                        onGenerateDescription(nameAr, brand, catName) { streamed ->
                            descriptionAr = streamed
                        }
                    },
                    enabled = !isGeneratingCopy && nameAr.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isGeneratingCopy) {
                        CircularProgressIndicator(
                            color = ChampagneGold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جاري صياغة الوصف بالذكاء الاصطناعي...")
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("توليد وصف تسويقي بالذكاء الاصطناعي", color = ChampagneGold)
                    }
                }
                if (adminCopyState is AiResponseState.Error) {
                    Text(
                        text = adminCopyState.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Text("التصنيف *", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id },
                            label = { Text(cat.nameAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("السعر (ر.س) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = oldPriceText,
                        onValueChange = { oldPriceText = it },
                        label = { Text("قبل الخصم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter { c -> c.isDigit() } },
                        label = { Text("نسبة الخصم %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { c -> c.isDigit() } },
                        label = { Text("المخزون *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = colorsText,
                    onValueChange = { colorsText = it },
                    label = { Text("الألوان (مفصولة بفاصلة)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sizesText,
                    onValueChange = { sizesText = it },
                    label = { Text("المقاسات / الأحجام (مفصولة بفاصلة)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                AdminSwitchRow("منتج مميز", featured) { featured = it }
                AdminSwitchRow("وصل حديثاً", newArrival) { newArrival = it }
                AdminSwitchRow("الأكثر مبيعاً", bestSeller) { bestSeller = it }
                AdminSwitchRow("متاح في المتجر", active) { active = it }

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    if (nameAr.isBlank() || price == null || price <= 0.0 || categoryId.isBlank()) {
                        error = "يرجى إدخال اسم المنتج والسعر الصحيح والتصنيف"
                        return@Button
                    }
                    val oldPrice = oldPriceText.toDoubleOrNull()?.takeIf { it > price }
                    val discount = discountText.toLongOrNull()?.coerceIn(0L, 95L) ?: 0L
                    val stock = stockText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                    val colors = colorsText.split(",", "،").map { it.trim() }.filter { it.isNotEmpty() }.take(10)
                    val sizes = sizesText.split(",", "،").map { it.trim() }.filter { it.isNotEmpty() }.take(10)

                    onSave(
                        Product(
                            id = initialProduct?.id.orEmpty(),
                            nameAr = nameAr,
                            nameEn = nameEn,
                            brand = brand.ifBlank { "AMEEN ALDABAI" },
                            descriptionAr = descriptionAr,
                            categoryId = categoryId,
                            priceSar = price,
                            oldPriceSar = oldPrice,
                            discountPercent = discount,
                            stock = stock,
                            rating = initialProduct?.rating ?: 4.8,
                            reviewCount = initialProduct?.reviewCount ?: 0L,
                            soldCount = initialProduct?.soldCount ?: 0L,
                            colors = colors,
                            sizes = sizes,
                            imageKey = imageKey,
                            imageDataBase64 = imageDataBase64,
                            featured = featured,
                            newArrival = newArrival,
                            bestSeller = bestSeller,
                            trending = initialProduct?.trending ?: false,
                            active = active
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack)
            ) {
                Text("حفظ المنتج")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    initialCategory: Category? = null,
    onDismiss: () -> Unit,
    onSave: (Category) -> Unit
) {
    var nameAr by remember(initialCategory) { mutableStateOf(initialCategory?.nameAr.orEmpty()) }
    var nameEn by remember(initialCategory) { mutableStateOf(initialCategory?.nameEn.orEmpty()) }
    var iconKey by remember(initialCategory) { mutableStateOf(initialCategory?.iconKey ?: "perfume_men") }
    var imageKey by remember(initialCategory) { mutableStateOf(initialCategory?.imageKey ?: "banner_perfumes") }
    var sortOrderText by remember(initialCategory) { mutableStateOf((initialCategory?.sortOrder ?: 10L).toString()) }
    var active by remember(initialCategory) { mutableStateOf(initialCategory?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initialCategory == null) "إضافة تصنيف جديد" else "تعديل التصنيف") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text("اسم التصنيف بالعربية *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nameEn,
                    onValueChange = { nameEn = it },
                    label = { Text("الاسم بالإنجليزية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sortOrderText,
                    onValueChange = { sortOrderText = it.filter { c -> c.isDigit() } },
                    label = { Text("ترتيب العرض") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("الأيقونة", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categoryIconKeys.forEach { (key, label) ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
                Text("صورة القسم", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    presetArtworks.forEach { (key, label) ->
                        FilterChip(
                            selected = imageKey == key,
                            onClick = { imageKey = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
                AdminSwitchRow("نشط في المتجر", active) { active = it }
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameAr.isBlank()) {
                        error = "يرجى إدخال اسم التصنيف"
                        return@Button
                    }
                    onSave(
                        Category(
                            id = initialCategory?.id.orEmpty(),
                            nameAr = nameAr,
                            nameEn = nameEn,
                            iconKey = iconKey,
                            imageKey = imageKey,
                            sortOrder = sortOrderText.toLongOrNull() ?: 10L,
                            active = active
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack)
            ) {
                Text("حفظ التصنيف")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BannerEditorDialog(
    initialBanner: Banner? = null,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Banner) -> Unit
) {
    var titleAr by remember(initialBanner) { mutableStateOf(initialBanner?.titleAr.orEmpty()) }
    var subtitleAr by remember(initialBanner) { mutableStateOf(initialBanner?.subtitleAr.orEmpty()) }
    var badgeAr by remember(initialBanner) { mutableStateOf(initialBanner?.badgeAr ?: "عرض حصري") }
    var categoryId by remember(initialBanner) { mutableStateOf(initialBanner?.categoryId.orEmpty()) }
    var imageKey by remember(initialBanner) { mutableStateOf(initialBanner?.imageKey ?: "banner_perfumes") }
    var active by remember(initialBanner) { mutableStateOf(initialBanner?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initialBanner == null) "إضافة بانر إعلاني" else "تعديل البانر") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titleAr,
                    onValueChange = { titleAr = it },
                    label = { Text("عنوان البانر *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitleAr,
                    onValueChange = { subtitleAr = it },
                    label = { Text("الوصف المختصر") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = badgeAr,
                    onValueChange = { badgeAr = it },
                    label = { Text("شارة البانر") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("صورة البانر", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    presetArtworks.forEach { (key, label) ->
                        FilterChip(
                            selected = imageKey == key,
                            onClick = { imageKey = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
                Text("القسم المرتبط", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = categoryId == cat.id,
                            onClick = { categoryId = if (categoryId == cat.id) "" else cat.id },
                            label = { Text(cat.nameAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
                AdminSwitchRow("بانر نشط", active) { active = it }
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleAr.isBlank()) {
                        error = "يرجى إدخال عنوان البانر"
                        return@Button
                    }
                    onSave(
                        Banner(
                            id = initialBanner?.id.orEmpty(),
                            titleAr = titleAr,
                            subtitleAr = subtitleAr,
                            badgeAr = badgeAr,
                            categoryId = categoryId,
                            imageKey = imageKey,
                            sortOrder = initialBanner?.sortOrder ?: 1L,
                            active = active
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack)
            ) {
                Text("حفظ البانر")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun AdminSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
