package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.Address
import com.example.data.model.Banner
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Favorite
import com.example.data.model.Invoice
import com.example.data.model.InvoicePaymentStatus
import com.example.data.model.InvoiceType
import com.example.data.model.Order
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.Supplier
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

class StoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول أولاً.")

    private fun isIdValid(id: String): Boolean =
        id.isNotBlank() && id.length <= 128 && id.matches(Regex("^[a-zA-Z0-9_\\-]+$"))

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String? = null): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- Real-time Streams ---

    fun observeCategories(isAdmin: Boolean): Flow<List<Category>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("categories")
        } else {
            db.collection("categories").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logFirestoreErrors(OperationType.LIST, "categories", uid)
        )
    }

    fun observeProducts(isAdmin: Boolean): Flow<List<Product>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("products")
        } else {
            db.collection("products").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "products", uid)
        )
    }

    fun observeBanners(isAdmin: Boolean): Flow<List<Banner>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("banners")
        } else {
            db.collection("banners").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Banner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logFirestoreErrors(OperationType.LIST, "banners", uid)
        )
    }

    fun observeStoreSettings(): Flow<StoreSettings> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("store_settings").document("config")
                .snapshots()
                .map { snap ->
                    snap.toObject(StoreSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: StoreSettings()
                }
                .logFirestoreErrors(OperationType.GET, "store_settings/config", uid)
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, "users/$userId", userId)
        )
    }

    fun observeAddresses(userId: String): Flow<List<Address>> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("users").document(userId).collection("addresses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Address::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.defaultAddress }
                }
                .logFirestoreErrors(OperationType.LIST, "users/$userId/addresses", userId)
        )
    }

    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("users").document(userId).collection("cart")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "users/$userId/cart", userId)
        )
    }

    fun observeFavorites(userId: String): Flow<Set<String>> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Favorite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.productId }
                        .toSet()
                }
                .logFirestoreErrors(OperationType.LIST, "users/$userId/favorites", userId)
        )
    }

    fun observeUserOrders(userId: String): Flow<List<Order>> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "orders", userId)
        )
    }

    fun observeAllOrders(): Flow<List<Order>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("orders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "orders", uid)
        )
    }

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "users", uid)
        )
    }

    fun observeUserInvoices(userId: String): Flow<List<Invoice>> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("invoices")
                .whereEqualTo("userId", userId)
                .whereEqualTo("invoiceType", InvoiceType.SALES.code)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Invoice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "invoices", userId)
        )
    }

    fun observeAllInvoices(): Flow<List<Invoice>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("invoices")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Invoice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "invoices", uid)
        )
    }

    fun observeSuppliers(): Flow<List<Supplier>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("suppliers")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Supplier::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .logFirestoreErrors(OperationType.LIST, "suppliers", uid)
        )
    }

    // --- Admin Bootstrap / Catalog Seed ---

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        if (user.email.equals("alolhanlover@gmail.com", ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun seedInitialCatalogIfNeeded(): Result<Unit> {
        return try {
            requireUserId()
            val existingCategories = db.collection("categories").limit(1).get().await()
            if (!existingCategories.isEmpty) {
                return Result.success(Unit)
            }

            val batch = db.batch()

            // Settings
            batch.set(
                db.collection("store_settings").document("config"),
                CatalogSeedData.defaultSettingsPayload()
            )

            // Categories
            CatalogSeedData.categories.forEach { cat ->
                val ref = db.collection("categories").document(cat.id)
                batch.set(
                    ref,
                    mapOf(
                        "nameAr" to cat.nameAr,
                        "nameEn" to cat.nameEn,
                        "iconKey" to cat.iconKey,
                        "imageKey" to cat.imageKey,
                        "sortOrder" to cat.sortOrder,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Banners
            CatalogSeedData.banners.forEach { b ->
                val ref = db.collection("banners").document(b.id)
                batch.set(
                    ref,
                    mapOf(
                        "titleAr" to b.titleAr,
                        "subtitleAr" to b.subtitleAr,
                        "badgeAr" to b.badgeAr,
                        "categoryId" to b.categoryId,
                        "imageKey" to b.imageKey,
                        "sortOrder" to b.sortOrder,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Products
            CatalogSeedData.products.forEach { p ->
                val ref = db.collection("products").document(p.id)
                val payload = mapOf(
                    "nameAr" to p.nameAr,
                    "nameEn" to p.nameEn,
                    "brand" to p.brand,
                    "descriptionAr" to p.descriptionAr,
                    "categoryId" to p.categoryId,
                    "priceSar" to p.priceSar,
                    "oldPriceSar" to p.oldPriceSar,
                    "discountPercent" to p.discountPercent,
                    "stock" to p.stock,
                    "rating" to p.rating,
                    "reviewCount" to p.reviewCount,
                    "soldCount" to p.soldCount,
                    "colors" to p.colors,
                    "sizes" to p.sizes,
                    "imageKey" to p.imageKey,
                    "featured" to p.featured,
                    "newArrival" to p.newArrival,
                    "bestSeller" to p.bestSeller,
                    "trending" to p.trending,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(ref, payload)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalog_seed")
            Result.failure(e)
        }
    }

    // --- User Profile & Addresses ---

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val ref = db.collection("users").document(user.uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: "عميل أمين الدبعي").take(80)
                val payload = mapOf(
                    "userId" to user.uid,
                    "fullName" to safeName,
                    "email" to (user.email ?: "").take(120),
                    "phone" to (user.phoneNumber ?: "").take(30),
                    "preferredCurrency" to CurrencyCode.SAR.code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun linkUserPhone(phone: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val trimmedPhone = phone.trim().take(30)
            require(trimmedPhone.length >= 6) { "يرجى إدخال رقم هاتف صحيح (٦ أرقام على الأقل)" }
            db.collection("users").document(uid).update(
                mapOf(
                    "phone" to trimmedPhone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        fullName: String,
        phone: String,
        preferredCurrency: CurrencyCode
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val trimmedName = fullName.trim().take(80)
            require(trimmedName.isNotEmpty()) { "يرجى إدخال الاسم الكامل" }
            val trimmedPhone = phone.trim().take(30)
            db.collection("users").document(uid).update(
                mapOf(
                    "fullName" to trimmedName,
                    "phone" to trimmedPhone,
                    "preferredCurrency" to preferredCurrency.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAddress(address: Address): Result<Unit> {
        var path = "users/unknown/addresses"
        return try {
            val uid = requireUserId()
            val label = address.label.trim().take(40).ifBlank { "المنزل" }
            val city = address.city.trim().take(60)
            val district = address.district.trim().take(60)
            val street = address.street.trim().take(120)
            val phone = address.phone.trim().take(25)
            val notes = address.notes.trim().take(200)
            require(city.isNotEmpty() && district.isNotEmpty() && street.isNotEmpty()) {
                "يرجى تعبئة المدينة والحي والشارع"
            }
            require(phone.length >= 6) { "يرجى إدخال رقم هاتف صحيح (٦ أرقام على الأقل)" }

            val colRef = db.collection("users").document(uid).collection("addresses")
            val isNew = address.id.isBlank()
            val docRef = if (isNew) colRef.document() else colRef.document(address.id)
            path = docRef.path

            if (address.defaultAddress) {
                val existingDefaults = colRef.whereEqualTo("defaultAddress", true).get().await()
                existingDefaults.documents.forEach { doc ->
                    if (doc.id != docRef.id) {
                        doc.reference.update(
                            mapOf(
                                "defaultAddress" to false,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            if (isNew) {
                docRef.set(
                    mapOf(
                        "label" to label,
                        "city" to city,
                        "district" to district,
                        "street" to street,
                        "phone" to phone,
                        "notes" to notes,
                        "defaultAddress" to address.defaultAddress,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "label" to label,
                        "city" to city,
                        "district" to district,
                        "street" to street,
                        "phone" to phone,
                        "notes" to notes,
                        "defaultAddress" to address.defaultAddress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        var path = "users/unknown/addresses/$addressId"
        return try {
            val uid = requireUserId()
            require(isIdValid(addressId))
            path = "users/$uid/addresses/$addressId"
            db.collection("users").document(uid).collection("addresses").document(addressId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Cart & Favorites ---

    suspend fun addToCart(
        product: Product,
        quantity: Long = 1L,
        selectedColor: String = "",
        selectedSize: String = ""
    ): Result<Unit> {
        var path = "users/unknown/cart"
        return try {
            val uid = requireUserId()
            require(product.id.isNotBlank())
            require(product.stock > 0L) { "المنتج غير متوفر حالياً في المخزون" }
            val safeColor = selectedColor.ifBlank { product.colors.firstOrNull().orEmpty() }.take(40)
            val safeSize = selectedSize.ifBlank { product.sizes.firstOrNull().orEmpty() }.take(40)
            val keyRaw = "${product.id}_${safeColor}_${safeSize}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val cartDocId = keyRaw.take(120)
            val docRef = db.collection("users").document(uid).collection("cart").document(cartDocId)
            path = docRef.path

            val snap = docRef.get().await()
            if (snap.exists()) {
                val prevQty = snap.getLong("quantity") ?: 1L
                val newQty = (prevQty + quantity).coerceIn(1L, minOf(99L, product.stock))
                docRef.update(
                    mapOf(
                        "unitPriceSar" to product.priceSar,
                        "oldPriceSar" to product.oldPriceSar,
                        "quantity" to newQty,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                ).await()
            } else {
                val newQty = quantity.coerceIn(1L, minOf(99L, product.stock))
                val payload = mapOf(
                    "productId" to product.id,
                    "productNameAr" to product.nameAr.take(120),
                    "imageKey" to product.imageKey.ifBlank { "banner_perfumes" }.take(500),
                    "imageDataBase64" to product.imageDataBase64,
                    "unitPriceSar" to product.priceSar,
                    "oldPriceSar" to product.oldPriceSar,
                    "selectedColor" to safeColor,
                    "selectedSize" to safeSize,
                    "quantity" to newQty,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit> {
        var path = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(isIdValid(cartItemId))
            path = "users/$uid/cart/$cartItemId"
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            if (newQuantity <= 0L) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQuantity.coerceIn(1L, 99L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        var path = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(isIdValid(cartItemId))
            path = "users/$uid/cart/$cartItemId"
            db.collection("users").document(uid).collection("cart").document(cartItemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(productId: String, currentlyFavorite: Boolean): Result<Unit> {
        var path = "users/unknown/favorites/$productId"
        return try {
            val uid = requireUserId()
            require(isIdValid(productId))
            path = "users/$uid/favorites/$productId"
            val ref = db.collection("users").document(uid).collection("favorites").document(productId)
            if (currentlyFavorite) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "productId" to productId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Checkout & Orders ---

    suspend fun placeOrder(
        cartItems: List<CartItem>,
        products: List<Product>,
        address: Address,
        customerName: String,
        currency: CurrencyCode,
        settings: StoreSettings,
        paymentMethod: PaymentMethod,
        notes: String
    ): Result<String> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            require(cartItems.isNotEmpty() && cartItems.size <= 50) { "السلة فارغة" }
            require(address.city.isNotBlank() && address.district.isNotBlank() && address.street.isNotBlank()) {
                "يرجى اختيار عنوان توصيل مكتمل"
            }
            require(address.phone.trim().length >= 6) { "يرجى إدخال رقم هاتف للتوصيل" }

            val dateCode = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
            val rand = (1000..9999).random()
            val orderNumber = "AD-$dateCode-$rand"

            var subtotalBeforeDiscount = 0.0
            var netTotal = 0.0
            val lineMaps = cartItems.map { item ->
                val itemTotal = item.unitPriceSar * item.quantity
                val oldUnit = item.oldPriceSar?.takeIf { it > item.unitPriceSar } ?: item.unitPriceSar
                subtotalBeforeDiscount += oldUnit * item.quantity
                netTotal += itemTotal
                mapOf(
                    "productId" to item.productId,
                    "productNameAr" to item.productNameAr.take(120),
                    "quantity" to item.quantity,
                    "unitPriceSar" to item.unitPriceSar,
                    "selectedColor" to item.selectedColor,
                    "selectedSize" to item.selectedSize
                )
            }
            val discountSar = max(0.0, subtotalBeforeDiscount - netTotal)
            val rate = CurrencyFormatter.exchangeRateFor(currency, settings)

            val orderRef = db.collection("orders").document()
            path = orderRef.path

            val orderPayload = mapOf(
                "orderNumber" to orderNumber,
                "userId" to uid,
                "customerName" to customerName.trim().take(80).ifBlank { "عميل أمين الدبعي" },
                "customerPhone" to address.phone.trim().take(25),
                "city" to address.city.trim().take(60),
                "district" to address.district.trim().take(60),
                "street" to address.street.trim().take(120),
                "currency" to currency.code,
                "exchangeRate" to rate,
                "subtotalSar" to subtotalBeforeDiscount,
                "discountSar" to discountSar,
                "totalSar" to netTotal,
                "paymentMethod" to paymentMethod.code,
                "status" to OrderStatus.PENDING.code,
                "items" to lineMaps,
                "notes" to notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            orderRef.set(orderPayload).await()

            // Automatically create Sales Invoice linked to this order
            val invoiceNumber = "INV-S-$dateCode-$rand"
            val invoiceStatus = if (paymentMethod == PaymentMethod.ONLINE) {
                InvoicePaymentStatus.PAID.code
            } else {
                InvoicePaymentStatus.UNPAID.code
            }
            val invoicePayload = mapOf(
                "invoiceNumber" to invoiceNumber,
                "invoiceType" to InvoiceType.SALES.code,
                "orderId" to orderRef.id,
                "supplierId" to "",
                "userId" to uid,
                "partyName" to customerName.trim().take(100).ifBlank { "عميل أمين الدبعي" },
                "partyPhone" to address.phone.trim().take(30),
                "currency" to currency.code,
                "exchangeRate" to rate,
                "subtotalSar" to subtotalBeforeDiscount,
                "discountSar" to discountSar,
                "totalSar" to netTotal,
                "paymentMethod" to paymentMethod.code,
                "paymentStatus" to invoiceStatus,
                "items" to lineMaps,
                "notes" to notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("invoices").document().set(invoicePayload).await()

            // Decrement stock & increment soldCount for ordered products
            val productMap = products.associateBy { it.id }
            cartItems.forEach { cartItem ->
                val prod = productMap[cartItem.productId]
                if (prod != null) {
                    val nextStock = max(0L, prod.stock - cartItem.quantity)
                    val nextSold = prod.soldCount + cartItem.quantity
                    try {
                        db.collection("products").document(prod.id).update(
                            mapOf(
                                "stock" to nextStock,
                                "soldCount" to nextSold,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } catch (e: Exception) {
                        handleFirestoreError(e, OperationType.UPDATE, "products/${prod.id}")
                    }
                }
            }

            // Clear user's cart
            val cartCol = db.collection("users").document(uid).collection("cart")
            cartItems.forEach { item ->
                if (item.id.isNotBlank()) {
                    cartCol.document(item.id).delete().await()
                }
            }

            Result.success(orderNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelPendingOrder(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(isIdValid(orderId))
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Operations ---

    suspend fun upsertCategory(category: Category): Result<Unit> {
        var path = "categories"
        return try {
            requireUserId()
            val nameAr = category.nameAr.trim().take(80)
            require(nameAr.isNotEmpty()) { "يرجى إدخال اسم التصنيف بالعربية" }
            val isNew = category.id.isBlank()
            val docRef = if (isNew) db.collection("categories").document() else db.collection("categories").document(category.id)
            path = docRef.path

            if (isNew) {
                docRef.set(
                    mapOf(
                        "nameAr" to nameAr,
                        "nameEn" to category.nameEn.trim().take(80),
                        "iconKey" to category.iconKey.ifBlank { "general" }.take(40),
                        "imageKey" to category.imageKey.ifBlank { "banner_perfumes" }.take(120),
                        "sortOrder" to category.sortOrder.coerceIn(0L, 10000L),
                        "active" to category.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "nameAr" to nameAr,
                        "nameEn" to category.nameEn.trim().take(80),
                        "iconKey" to category.iconKey.ifBlank { "general" }.take(40),
                        "imageKey" to category.imageKey.ifBlank { "banner_perfumes" }.take(120),
                        "sortOrder" to category.sortOrder.coerceIn(0L, 10000L),
                        "active" to category.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireUserId()
            require(isIdValid(categoryId))
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProduct(product: Product): Result<Unit> {
        var path = "products"
        return try {
            requireUserId()
            val nameAr = product.nameAr.trim().take(120)
            require(nameAr.isNotEmpty()) { "يرجى إدخال اسم المنتج" }
            require(product.priceSar > 0.0) { "السعر يجب أن يكون أكبر من صفر" }
            require(product.categoryId.isNotBlank()) { "يرجى اختيار التصنيف" }

            val isNew = product.id.isBlank()
            val docRef = if (isNew) db.collection("products").document() else db.collection("products").document(product.id)
            path = docRef.path

            val safeOldPrice = product.oldPriceSar?.takeIf { it > product.priceSar }
            val computedDiscount = if (product.discountPercent > 0L) {
                product.discountPercent.coerceIn(0L, 95L)
            } else if (safeOldPrice != null && safeOldPrice > product.priceSar) {
                (((safeOldPrice - product.priceSar) / safeOldPrice) * 100).toLong().coerceIn(1L, 95L)
            } else 0L

            val baseFields = mutableMapOf<String, Any?>(
                "nameAr" to nameAr,
                "nameEn" to product.nameEn.trim().take(120),
                "brand" to product.brand.trim().ifBlank { "AMEEN ALDABAI" }.take(80),
                "descriptionAr" to product.descriptionAr.trim().take(1500),
                "categoryId" to product.categoryId.take(128),
                "priceSar" to product.priceSar,
                "oldPriceSar" to safeOldPrice,
                "discountPercent" to computedDiscount,
                "stock" to product.stock.coerceIn(0L, 1_000_000L),
                "rating" to product.rating.coerceIn(0.0, 5.0),
                "reviewCount" to product.reviewCount.coerceAtLeast(0L),
                "soldCount" to product.soldCount.coerceAtLeast(0L),
                "colors" to product.colors.map { it.trim() }.filter { it.isNotEmpty() }.take(10),
                "sizes" to product.sizes.map { it.trim() }.filter { it.isNotEmpty() }.take(10),
                "imageKey" to product.imageKey.ifBlank { "banner_perfumes" }.take(500),
                "imageDataBase64" to product.imageDataBase64?.take(350_000),
                "featured" to product.featured,
                "newArrival" to product.newArrival,
                "bestSeller" to product.bestSeller,
                "trending" to product.trending,
                "active" to product.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (isNew) {
                baseFields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(baseFields.filterValues { it != null }).await()
            } else {
                // For updates, explicitly handle null optional fields or omit nulls
                val updateMap = baseFields.toMutableMap()
                if (safeOldPrice == null) updateMap["oldPriceSar"] = FieldValue.delete()
                if (product.imageDataBase64 == null) updateMap["imageDataBase64"] = FieldValue.delete()
                docRef.update(updateMap.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            require(isIdValid(productId))
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertBanner(banner: Banner): Result<Unit> {
        var path = "banners"
        return try {
            requireUserId()
            val titleAr = banner.titleAr.trim().take(100)
            require(titleAr.isNotEmpty()) { "يرجى إدخال عنوان البانر" }
            val isNew = banner.id.isBlank()
            val docRef = if (isNew) db.collection("banners").document() else db.collection("banners").document(banner.id)
            path = docRef.path
            if (isNew) {
                docRef.set(
                    mapOf(
                        "titleAr" to titleAr,
                        "subtitleAr" to banner.subtitleAr.trim().take(180),
                        "badgeAr" to banner.badgeAr.trim().take(40),
                        "categoryId" to banner.categoryId.take(128),
                        "imageKey" to banner.imageKey.ifBlank { "banner_perfumes" }.take(120),
                        "sortOrder" to banner.sortOrder.coerceIn(0L, 1000L),
                        "active" to banner.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "titleAr" to titleAr,
                        "subtitleAr" to banner.subtitleAr.trim().take(180),
                        "badgeAr" to banner.badgeAr.trim().take(40),
                        "categoryId" to banner.categoryId.take(128),
                        "imageKey" to banner.imageKey.ifBlank { "banner_perfumes" }.take(120),
                        "sortOrder" to banner.sortOrder.coerceIn(0L, 1000L),
                        "active" to banner.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val path = "banners/$bannerId"
        return try {
            requireUserId()
            require(isIdValid(bannerId))
            db.collection("banners").document(bannerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus, adminNotes: String? = null): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(isIdValid(orderId))
            val map = mutableMapOf<String, Any>(
                "status" to status.code,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (adminNotes != null) {
                map["notes"] = adminNotes.trim().take(300)
            }
            db.collection("orders").document(orderId).update(map).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStoreSettings(
        usdRate: Double,
        yerRate: Double,
        codEnabled: Boolean,
        onlinePayEnabled: Boolean
    ): Result<Unit> {
        val path = "store_settings/config"
        return try {
            requireUserId()
            require(usdRate > 0.0 && yerRate > 0.0) { "أسعار الصرف يجب أن تكون موجبة" }
            val ref = db.collection("store_settings").document("config")
            val payload = mapOf(
                "usdRate" to usdRate,
                "yerRate" to yerRate,
                "codEnabled" to codEnabled,
                "onlinePayEnabled" to onlinePayEnabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(payload).await()
            } else {
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Admin Suppliers & Invoices Operations ---

    suspend fun upsertSupplier(supplier: Supplier): Result<Unit> {
        var path = "suppliers"
        return try {
            requireUserId()
            val name = supplier.name.trim().take(100)
            val phone = supplier.phone.trim().take(30)
            val city = supplier.city.trim().take(60)
            require(name.isNotEmpty()) { "يرجى إدخال اسم المورد" }
            require(phone.length >= 6) { "يرجى إدخال رقم هاتف المورد (٦ أرقام على الأقل)" }
            require(city.isNotEmpty()) { "يرجى إدخال مدينة المورد" }

            val isNew = supplier.id.isBlank()
            val docRef = if (isNew) db.collection("suppliers").document() else db.collection("suppliers").document(supplier.id)
            path = docRef.path

            val safeBalance = max(0.0, supplier.balanceSar)
            if (isNew) {
                docRef.set(
                    mapOf(
                        "name" to name,
                        "company" to supplier.company.trim().take(120),
                        "phone" to phone,
                        "email" to supplier.email.trim().take(120),
                        "city" to city,
                        "categorySpecialization" to supplier.categorySpecialization.trim().take(100),
                        "balanceSar" to safeBalance,
                        "notes" to supplier.notes.trim().take(300),
                        "active" to supplier.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to name,
                        "company" to supplier.company.trim().take(120),
                        "phone" to phone,
                        "email" to supplier.email.trim().take(120),
                        "city" to city,
                        "categorySpecialization" to supplier.categorySpecialization.trim().take(100),
                        "balanceSar" to safeBalance,
                        "notes" to supplier.notes.trim().take(300),
                        "active" to supplier.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSupplier(supplierId: String): Result<Unit> {
        val path = "suppliers/$supplierId"
        return try {
            requireUserId()
            require(isIdValid(supplierId))
            db.collection("suppliers").document(supplierId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createPurchaseInvoice(
        supplier: Supplier,
        items: List<OrderLineItem>,
        currency: CurrencyCode,
        settings: StoreSettings,
        paymentMethod: String,
        paymentStatus: InvoicePaymentStatus,
        notes: String
    ): Result<String> {
        var path = "invoices"
        return try {
            val uid = requireUserId()
            require(supplier.id.isNotBlank() && supplier.name.isNotBlank()) { "يرجى اختيار المورد" }
            require(items.isNotEmpty() && items.size <= 50) { "يرجى إضافة صنف واحد على الأقل للفاتورة" }

            val dateCode = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
            val rand = (1000..9999).random()
            val invoiceNumber = "INV-P-$dateCode-$rand"

            val totalSar = items.sumOf { it.unitPriceSar * it.quantity }
            require(totalSar > 0.0) { "إجمالي الفاتورة يجب أن يكون أكبر من صفر" }

            val lineMaps = items.map { it.toMap() }
            val rate = CurrencyFormatter.exchangeRateFor(currency, settings)

            val invoiceRef = db.collection("invoices").document()
            path = invoiceRef.path

            invoiceRef.set(
                mapOf(
                    "invoiceNumber" to invoiceNumber,
                    "invoiceType" to InvoiceType.PURCHASE.code,
                    "orderId" to "",
                    "supplierId" to supplier.id,
                    "userId" to uid,
                    "partyName" to supplier.name.trim().take(100),
                    "partyPhone" to supplier.phone.trim().take(30),
                    "currency" to currency.code,
                    "exchangeRate" to rate,
                    "subtotalSar" to totalSar,
                    "discountSar" to 0.0,
                    "totalSar" to totalSar,
                    "paymentMethod" to paymentMethod.trim().ifBlank { "CASH" }.take(40),
                    "paymentStatus" to paymentStatus.code,
                    "items" to lineMaps,
                    "notes" to notes.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Auto-restock linked catalog products
            items.forEach { item ->
                if (item.productId.isNotBlank() && isIdValid(item.productId) && item.quantity > 0L) {
                    try {
                        db.collection("products").document(item.productId).update(
                            mapOf(
                                "stock" to FieldValue.increment(item.quantity),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } catch (e: Exception) {
                        handleFirestoreError(e, OperationType.UPDATE, "products/${item.productId}")
                    }
                }
            }

            // Update supplier balance if unpaid/partial
            if (paymentStatus != InvoicePaymentStatus.PAID && isIdValid(supplier.id)) {
                val addedDebt = if (paymentStatus == InvoicePaymentStatus.UNPAID) totalSar else totalSar * 0.5
                try {
                    db.collection("suppliers").document(supplier.id).update(
                        mapOf(
                            "balanceSar" to FieldValue.increment(addedDebt),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.UPDATE, "suppliers/${supplier.id}")
                }
            }

            Result.success(invoiceNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateInvoicePaymentStatus(
        invoiceId: String,
        paymentStatus: InvoicePaymentStatus,
        notes: String? = null
    ): Result<Unit> {
        val path = "invoices/$invoiceId"
        return try {
            requireUserId()
            require(isIdValid(invoiceId))
            val updateMap = mutableMapOf<String, Any>(
                "paymentStatus" to paymentStatus.code,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (notes != null) {
                updateMap["notes"] = notes.trim().take(300)
            }
            db.collection("invoices").document(invoiceId).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
