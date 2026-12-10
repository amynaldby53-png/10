package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.StoreRepository
import com.example.data.model.Address
import com.example.data.model.Banner
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.CurrencyCode
import com.example.data.model.Invoice
import com.example.data.model.InvoicePaymentStatus
import com.example.data.model.Order
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.ProductFilterState
import com.example.data.model.SortOption
import com.example.data.model.StoreSettings
import com.example.data.model.Supplier
import com.example.data.model.UserProfile
import com.example.data.preferences.LocalPrefs
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class StoreViewModel(
    private val repository: StoreRepository,
    private val localPrefs: LocalPrefs,
    private val currentUserId: String,
    private val currentUser: FirebaseUser
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(
        currentUser.email.equals("alolhanlover@gmail.com", ignoreCase = true) && currentUser.isEmailVerified
    )
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterState = MutableStateFlow(ProductFilterState())
    val filterState: StateFlow<ProductFilterState> = _filterState.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.NEWEST)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _selectedCurrency = MutableStateFlow(CurrencyCode.SAR)
    val selectedCurrency: StateFlow<CurrencyCode> = _selectedCurrency.asStateFlow()

    private val _selectedAddressId = MutableStateFlow<String?>(null)
    val selectedAddressId: StateFlow<String?> = _selectedAddressId.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private fun <T> Flow<T>.toUiState(tag: String, fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "$tag stream error", rootError)
                emit(UiState.Error(rootError.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val categoriesState: StateFlow<UiState<List<Category>>> = _isAdmin
        .flatMapLatest { admin -> repository.observeCategories(admin) }
        .toUiState("Categories", "تعذر تحميل التصنيفات")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val productsState: StateFlow<UiState<List<Product>>> = _isAdmin
        .flatMapLatest { admin -> repository.observeProducts(admin) }
        .toUiState("Products", "تعذر تحميل المنتجات")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val bannersState: StateFlow<UiState<List<Banner>>> = _isAdmin
        .flatMapLatest { admin -> repository.observeBanners(admin) }
        .toUiState("Banners", "تعذر تحميل البنرات")

    val storeSettings: StateFlow<StoreSettings> = repository.observeStoreSettings()
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Settings fallback", error)
            emit(StoreSettings())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StoreSettings()
        )

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val addresses: StateFlow<List<Address>> = repository.observeAddresses(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val cartItems: StateFlow<List<CartItem>> = repository.observeCart(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val favoriteIds: StateFlow<Set<String>> = repository.observeFavorites(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val userOrdersState: StateFlow<UiState<List<Order>>> = repository.observeUserOrders(currentUserId)
        .toUiState("UserOrders", "تعذر تحميل سجل الطلبات")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val adminOrdersState: StateFlow<UiState<List<Order>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllOrders() else flowOf(emptyList())
        }
        .toUiState("AdminOrders", "تعذر تحميل طلبات العملاء")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllUsers() else flowOf(emptyList())
        }
        .toUiState("AdminUsers", "تعذر تحميل قائمة العملاء")

    val userInvoicesState: StateFlow<UiState<List<Invoice>>> = repository.observeUserInvoices(currentUserId)
        .toUiState("UserInvoices", "تعذر تحميل الفواتير")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val adminInvoicesState: StateFlow<UiState<List<Invoice>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllInvoices() else flowOf(emptyList())
        }
        .toUiState("AdminInvoices", "تعذر تحميل فواتير المتجر")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val suppliersState: StateFlow<UiState<List<Supplier>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeSuppliers() else flowOf(emptyList())
        }
        .toUiState("Suppliers", "تعذر تحميل قائمة الموردين")

    val filteredProducts: StateFlow<List<Product>> = combine(
        productsState,
        _searchQuery,
        _filterState,
        _sortOption
    ) { state, query, filter, sort ->
        val raw = (state as? UiState.Success)?.data.orEmpty().filter { it.active }
        applyFilterAndSort(raw, query, filter, sort)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            localPrefs.preferredCurrency.collect { savedCurrency ->
                _selectedCurrency.value = savedCurrency
            }
        }
        viewModelScope.launch {
            repository.ensureUserProfile(currentUser)
            val admin = repository.checkIsAdmin(currentUser)
            _isAdmin.value = admin
            if (admin) {
                repository.seedInitialCatalogIfNeeded()
            }
        }
        viewModelScope.launch {
            userProfile.collect { profile ->
                if (profile != null) {
                    _selectedCurrency.value = CurrencyCode.fromCode(profile.preferredCurrency)
                }
            }
        }
    }

    fun applyFilterAndSort(
        source: List<Product>,
        query: String,
        filter: ProductFilterState,
        sort: SortOption
    ): List<Product> {
        val q = query.trim().lowercase()
        val filtered = source.filter { p ->
            val matchesQuery = q.isEmpty() ||
                p.nameAr.lowercase().contains(q) ||
                p.nameEn.lowercase().contains(q) ||
                p.brand.lowercase().contains(q) ||
                p.descriptionAr.lowercase().contains(q)
            val matchesCategory = filter.categoryId == null || p.categoryId == filter.categoryId
            val matchesOffers = !filter.offersOnly || p.hasDiscount
            val matchesStock = !filter.inStockOnly || p.stock > 0L
            val matchesMin = filter.minPriceSar == null || p.priceSar >= filter.minPriceSar
            val matchesMax = filter.maxPriceSar == null || p.priceSar <= filter.maxPriceSar
            val matchesColor = filter.selectedColor == null || p.colors.any { it.equals(filter.selectedColor, ignoreCase = true) }
            val matchesSize = filter.selectedSize == null || p.sizes.any { it.equals(filter.selectedSize, ignoreCase = true) }
            matchesQuery && matchesCategory && matchesOffers && matchesStock && matchesMin && matchesMax && matchesColor && matchesSize
        }

        return when (sort) {
            SortOption.NEWEST -> filtered.sortedWith(
                compareByDescending<Product> { it.newArrival }.thenByDescending { it.createdAt?.seconds ?: 0L }
            )
            SortOption.BEST_SELLING -> filtered.sortedByDescending { it.soldCount }
            SortOption.TRENDING -> filtered.sortedWith(
                compareByDescending<Product> { it.trending }.thenByDescending { it.soldCount }
            )
            SortOption.TOP_RATED -> filtered.sortedByDescending { it.rating }
            SortOption.PRICE_ASC -> filtered.sortedBy { it.priceSar }
            SortOption.PRICE_DESC -> filtered.sortedByDescending { it.priceSar }
            SortOption.DISCOUNT_DESC -> filtered.sortedByDescending { it.effectiveDiscountPercent }
            SortOption.DISCOUNT_ASC -> filtered.sortedBy { it.effectiveDiscountPercent }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilters(newFilter: ProductFilterState) {
        _filterState.value = newFilter
    }

    fun clearFilters() {
        _filterState.value = ProductFilterState()
    }

    fun selectCategoryFilter(categoryId: String?) {
        _filterState.value = _filterState.value.copy(categoryId = categoryId)
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun selectCurrency(currency: CurrencyCode) {
        _selectedCurrency.value = currency
        viewModelScope.launch {
            localPrefs.setPreferredCurrency(currency)
            val profile = userProfile.value
            if (profile != null) {
                repository.updateUserProfile(profile.fullName, profile.phone, currency)
            }
        }
    }

    fun selectDeliveryAddress(addressId: String?) {
        _selectedAddressId.value = addressId
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- Customer Actions ---

    fun addToCart(
        product: Product,
        quantity: Long = 1L,
        selectedColor: String = "",
        selectedSize: String = ""
    ) {
        viewModelScope.launch {
            repository.addToCart(product, quantity, selectedColor, selectedSize)
                .onSuccess { _snackbarMessage.value = "تمت إضافة «${product.nameAr}» إلى السلة" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر إضافة المنتج للسلة" }
        }
    }

    fun updateCartQuantity(cartItemId: String, newQuantity: Long) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, newQuantity)
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر تحديث الكمية" }
        }
    }

    fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
                .onSuccess { _snackbarMessage.value = "تم حذف المنتج من السلة" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حذف المنتج" }
        }
    }

    fun toggleFavorite(product: Product) {
        val isFav = favoriteIds.value.contains(product.id)
        viewModelScope.launch {
            repository.toggleFavorite(product.id, isFav)
                .onSuccess {
                    _snackbarMessage.value = if (isFav) "تمت الإزالة من المفضلة" else "تمت الإضافة إلى المفضلة"
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر تحديث المفضلة" }
        }
    }

    fun linkUserPhone(phone: String) {
        viewModelScope.launch {
            repository.linkUserPhone(phone)
                .onSuccess { _snackbarMessage.value = "تم ربط رقم الهاتف بحسابك بنجاح" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حفظ رقم الهاتف" }
        }
    }

    fun updateProfile(fullName: String, phone: String) {
        viewModelScope.launch {
            repository.updateUserProfile(fullName, phone, _selectedCurrency.value)
                .onSuccess { _snackbarMessage.value = "تم حفظ بيانات الحساب بنجاح" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حفظ البيانات" }
        }
    }

    fun saveAddress(address: Address, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveAddress(address)
                .onSuccess {
                    _snackbarMessage.value = "تم حفظ العنوان بنجاح"
                    onDone()
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حفظ العنوان" }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            repository.deleteAddress(addressId)
                .onSuccess { _snackbarMessage.value = "تم حذف العنوان" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حذف العنوان" }
        }
    }

    fun placeOrder(
        address: Address,
        customerName: String,
        paymentMethod: PaymentMethod,
        notes: String,
        onSuccessOrder: (String) -> Unit
    ) {
        val items = cartItems.value
        val products = (productsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            repository.placeOrder(
                cartItems = items,
                products = products,
                address = address,
                customerName = customerName,
                currency = _selectedCurrency.value,
                settings = storeSettings.value,
                paymentMethod = paymentMethod,
                notes = notes
            ).onSuccess { orderNo ->
                _snackbarMessage.value = "تم إرسال طلبك بنجاح رقم $orderNo"
                onSuccessOrder(orderNo)
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "تعذر إتمام الطلب"
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            repository.cancelPendingOrder(orderId)
                .onSuccess { _snackbarMessage.value = "تم إلغاء الطلب" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر إلغاء الطلب" }
        }
    }

    // --- Admin Actions ---

    fun seedCatalog() {
        viewModelScope.launch {
            repository.seedInitialCatalogIfNeeded()
                .onSuccess { _snackbarMessage.value = "تمت تهيئة الكتالوج الافتراضي بنجاح" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر تهيئة الكتالوج" }
        }
    }

    fun saveCategory(category: Category, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsertCategory(category)
                .onSuccess {
                    _snackbarMessage.value = "تم حفظ التصنيف بنجاح"
                    onDone()
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حفظ التصنيف" }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCategory(categoryId)
                .onSuccess { _snackbarMessage.value = "تم حذف التصنيف" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حذف التصنيف" }
        }
    }

    fun saveProduct(product: Product, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsertProduct(product)
                .onSuccess {
                    _snackbarMessage.value = "تم حفظ المنتج بنجاح"
                    onDone()
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حفظ المنتج" }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
                .onSuccess { _snackbarMessage.value = "تم حذف المنتج" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حذف المنتج" }
        }
    }

    fun saveBanner(banner: Banner, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsertBanner(banner)
                .onSuccess {
                    _snackbarMessage.value = "تم حفظ البانر الإعلاني"
                    onDone()
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حفظ البانر" }
        }
    }

    fun deleteBanner(bannerId: String) {
        viewModelScope.launch {
            repository.deleteBanner(bannerId)
                .onSuccess { _snackbarMessage.value = "تم حذف البانر" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حذف البانر" }
        }
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus, notes: String? = null) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status, notes)
                .onSuccess { _snackbarMessage.value = "تم تحديث حالة الطلب إلى ${status.labelAr}" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر تحديث حالة الطلب" }
        }
    }

    fun updateStoreSettings(
        usdRate: Double,
        yerRate: Double,
        codEnabled: Boolean,
        onlinePayEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.updateStoreSettings(usdRate, yerRate, codEnabled, onlinePayEnabled)
                .onSuccess { _snackbarMessage.value = "تم حفظ إعدادات العملات والدفع" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حفظ الإعدادات" }
        }
    }

    fun saveSupplier(supplier: Supplier, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsertSupplier(supplier)
                .onSuccess {
                    _snackbarMessage.value = "تم حفظ بيانات المورد بنجاح"
                    onDone()
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حفظ المورد" }
        }
    }

    fun deleteSupplier(supplierId: String) {
        viewModelScope.launch {
            repository.deleteSupplier(supplierId)
                .onSuccess { _snackbarMessage.value = "تم حذف المورد" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر حذف المورد" }
        }
    }

    fun createPurchaseInvoice(
        supplier: Supplier,
        items: List<OrderLineItem>,
        currency: CurrencyCode,
        paymentMethod: String,
        paymentStatus: InvoicePaymentStatus,
        notes: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createPurchaseInvoice(
                supplier = supplier,
                items = items,
                currency = currency,
                settings = storeSettings.value,
                paymentMethod = paymentMethod,
                paymentStatus = paymentStatus,
                notes = notes
            ).onSuccess { invNo ->
                _snackbarMessage.value = "تم إصدار فاتورة المشتريات $invNo وتحديث المخزون"
                onDone()
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "تعذر إنشاء فاتورة المشتريات"
            }
        }
    }

    fun updateInvoicePaymentStatus(invoiceId: String, status: InvoicePaymentStatus) {
        viewModelScope.launch {
            repository.updateInvoicePaymentStatus(invoiceId, status)
                .onSuccess { _snackbarMessage.value = "تم تحديث حالة الفاتورة إلى ${status.labelAr}" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "تعذر تحديث الفاتورة" }
        }
    }

    private companion object {
        const val TAG = "StoreViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
