package com.example.ui

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.firebase.StoreRepository
import com.example.data.model.Product
import com.example.data.preferences.LocalPrefs
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AddressEditorDialog
import com.example.ui.screens.AddressPickerBottomSheet
import com.example.ui.screens.AiConciergeScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LuxurySplashScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.theme.AldabaiTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.viewmodel.AiAdvisorViewModel
import com.example.ui.viewmodel.StoreViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class BottomNavTab(
    val route: String,
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    CATEGORIES("categories", "التصنيفات", Icons.Filled.Category, Icons.Outlined.Category),
    OFFERS("offers", "العروض", Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer),
    ACCOUNT("account", "حسابي", Icons.Filled.Person, Icons.Outlined.Person),
    CART("cart", "السلة", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart)
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth -> trySend(auth.currentUser) }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppRoot() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        AldabaiTheme {
            var splashFinished by remember { mutableStateOf(false) }
            val auth = Firebase.auth
            val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

            if (!splashFinished) {
                LuxurySplashScreen(onSplashFinished = { splashFinished = true })
            } else {
                val user = currentUser
                if (user == null) {
                    AuthScreen(onAuthSuccess = { })
                } else {
                    key(user.uid) {
                        AuthenticatedStoreShell(currentUser = user)
                    }
                }
            }
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun AuthenticatedStoreShell(currentUser: FirebaseUser) {
    val uid = currentUser.uid
    val viewModel: StoreViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StoreViewModel(
                    repository = StoreRepository(db),
                    localPrefs = LocalPrefs(app.applicationContext),
                    currentUserId = uid,
                    currentUser = currentUser
                )
            }
        }
    )

    val aiViewModel: AiAdvisorViewModel = viewModel(key = "ai_$uid")
    val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
    val aiState by aiViewModel.aiState.collectAsStateWithLifecycle()
    val adminCopyState by aiViewModel.adminCopyState.collectAsStateWithLifecycle()

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val bannersState by viewModel.bannersState.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val userOrdersState by viewModel.userOrdersState.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrdersState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val userInvoicesState by viewModel.userInvoicesState.collectAsStateWithLifecycle()
    val adminInvoicesState by viewModel.adminInvoicesState.collectAsStateWithLifecycle()
    val suppliersState by viewModel.suppliersState.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val selectedCurrency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
    val selectedAddressId by viewModel.selectedAddressId.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val allProducts = (productsState as? UiState.Success)?.data.orEmpty()
    val banners = (bannersState as? UiState.Success)?.data.orEmpty()
    val adminOrders = (adminOrdersState as? UiState.Success)?.data.orEmpty()
    val adminUsers = (adminUsersState as? UiState.Success)?.data.orEmpty()
    val userInvoices = (userInvoicesState as? UiState.Success)?.data.orEmpty()
    val adminInvoices = (adminInvoicesState as? UiState.Success)?.data.orEmpty()
    val suppliers = (suppliersState as? UiState.Success)?.data.orEmpty()

    val activeAddress = remember(addresses, selectedAddressId) {
        addresses.firstOrNull { it.id == selectedAddressId }
            ?: addresses.firstOrNull { it.defaultAddress }
            ?: addresses.firstOrNull()
    }
    val favoriteProducts = remember(allProducts, favoriteIds) {
        allProducts.filter { it.active && favoriteIds.contains(it.id) }
    }
    val cartTotalCount = remember(cartItems) { cartItems.sumOf { it.quantity }.toInt() }

    var currentTab by remember { mutableStateOf(BottomNavTab.HOME) }
    var accountInitialTab by remember { mutableIntStateOf(0) }
    var showCatalog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var showAiConcierge by remember { mutableStateOf(false) }
    var showAdminDashboard by remember { mutableStateOf(false) }
    var showAddressPicker by remember { mutableStateOf(false) }
    var showQuickAddAddress by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    if (showCatalog) {
        BackHandler { showCatalog = false }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 680.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !showAdminDashboard && !showAiConcierge && selectedProduct == null) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            BottomNavTab.entries.forEach { tab ->
                                val selected = !showCatalog && currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        showCatalog = false
                                        currentTab = tab
                                    },
                                    icon = {
                                        if (tab == BottomNavTab.CART && cartTotalCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack) {
                                                        Text("$cartTotalCount")
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.labelAr
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelAr
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = tab.labelAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianBlack,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail && !showAdminDashboard && !showAiConcierge && selectedProduct == null) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            BottomNavTab.entries.forEach { tab ->
                                val selected = !showCatalog && currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        showCatalog = false
                                        currentTab = tab
                                    },
                                    icon = {
                                        if (tab == BottomNavTab.CART && cartTotalCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack) {
                                                        Text("$cartTotalCount")
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.labelAr
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelAr
                                            )
                                        }
                                    },
                                    label = { Text(tab.labelAr) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianBlack,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (showCatalog) {
                            CatalogScreen(
                                allProducts = allProducts.filter { it.active },
                                filteredProducts = filteredProducts,
                                categories = categories.filter { it.active },
                                favoriteIds = favoriteIds,
                                searchQuery = searchQuery,
                                filterState = filterState,
                                sortOption = sortOption,
                                selectedCurrency = selectedCurrency,
                                storeSettings = storeSettings,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onUpdateFilter = viewModel::updateFilters,
                                onClearFilters = viewModel::clearFilters,
                                onSortChange = viewModel::setSortOption,
                                onProductClick = { selectedProduct = it },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onQuickAddToCart = { viewModel.addToCart(it) },
                                onBack = { showCatalog = false }
                            )
                        } else {
                            when (currentTab) {
                                BottomNavTab.HOME -> {
                                    HomeScreen(
                                        productsState = productsState,
                                        categoriesState = categoriesState,
                                        bannersState = bannersState,
                                        favoriteIds = favoriteIds,
                                        selectedCurrency = selectedCurrency,
                                        storeSettings = storeSettings,
                                        activeAddress = activeAddress,
                                        searchQuery = searchQuery,
                                        userPhone = userProfile?.phone.orEmpty(),
                                        isAdmin = isAdmin,
                                        onSearchQueryChange = viewModel::setSearchQuery,
                                        onSearchSubmit = { showCatalog = true },
                                        onSelectCurrency = viewModel::selectCurrency,
                                        onSavePhone = viewModel::linkUserPhone,
                                        onOpenAddressPicker = { showAddressPicker = true },
                                        onOpenAdmin = { showAdminDashboard = true },
                                        onOpenAiConcierge = { showAiConcierge = true },
                                        onOpenCatalog = { catId ->
                                            viewModel.selectCategoryFilter(catId)
                                            showCatalog = true
                                        },
                                        onOpenOffers = { currentTab = BottomNavTab.OFFERS },
                                        onProductClick = { selectedProduct = it },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onQuickAddToCart = { viewModel.addToCart(it) }
                                    )
                                }

                                BottomNavTab.CATEGORIES -> {
                                    CategoriesScreen(
                                        categories = categories,
                                        products = allProducts,
                                        onCategorySelected = { cat ->
                                            viewModel.selectCategoryFilter(cat.id)
                                            showCatalog = true
                                        },
                                        onViewAllProducts = {
                                            viewModel.selectCategoryFilter(null)
                                            showCatalog = true
                                        }
                                    )
                                }

                                BottomNavTab.OFFERS -> {
                                    OffersScreen(
                                        products = allProducts,
                                        favoriteIds = favoriteIds,
                                        selectedCurrency = selectedCurrency,
                                        storeSettings = storeSettings,
                                        onProductClick = { selectedProduct = it },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onQuickAddToCart = { viewModel.addToCart(it) }
                                    )
                                }

                                BottomNavTab.ACCOUNT -> {
                                    AccountScreen(
                                        userProfile = userProfile,
                                        userEmail = currentUser.email.orEmpty(),
                                        isAdmin = isAdmin,
                                        ordersState = userOrdersState,
                                        userInvoices = userInvoices,
                                        addresses = addresses,
                                        favoriteProducts = favoriteProducts,
                                        selectedCurrency = selectedCurrency,
                                        storeSettings = storeSettings,
                                        onSelectCurrency = viewModel::selectCurrency,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onSaveAddress = { addr -> viewModel.saveAddress(addr) },
                                        onDeleteAddress = viewModel::deleteAddress,
                                        onCancelOrder = viewModel::cancelOrder,
                                        onProductClick = { selectedProduct = it },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onQuickAddToCart = { viewModel.addToCart(it) },
                                        onOpenAdminDashboard = { showAdminDashboard = true },
                                        initialTab = accountInitialTab
                                    )
                                }

                                BottomNavTab.CART -> {
                                    CartScreen(
                                        cartItems = cartItems,
                                        selectedCurrency = selectedCurrency,
                                        storeSettings = storeSettings,
                                        activeAddress = activeAddress,
                                        customerName = userProfile?.fullName ?: currentUser.displayName ?: "عميل أمين الدبعي",
                                        onSelectCurrency = viewModel::selectCurrency,
                                        onUpdateQuantity = viewModel::updateCartQuantity,
                                        onRemoveItem = viewModel::removeFromCart,
                                        onOpenAddressPicker = { showAddressPicker = true },
                                        onBrowseProducts = {
                                            viewModel.selectCategoryFilter(null)
                                            showCatalog = true
                                        },
                                        onPlaceOrder = { addr, name, payment, notes, onSuccessOrder ->
                                            viewModel.placeOrder(addr, name, payment, notes, onSuccessOrder)
                                        },
                                        onViewOrders = {
                                            accountInitialTab = 0
                                            currentTab = BottomNavTab.ACCOUNT
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fullscreen AI Concierge Overlay
        if (showAiConcierge) {
            AiConciergeScreen(
                messages = aiMessages,
                aiState = aiState,
                products = allProducts,
                selectedCurrency = selectedCurrency,
                storeSettings = storeSettings,
                onSendMessage = { text, bitmap ->
                    aiViewModel.sendConciergeMessage(
                        userText = text,
                        attachedBitmap = bitmap,
                        products = allProducts,
                        categories = categories,
                        currency = selectedCurrency,
                        settings = storeSettings
                    )
                },
                onClearChat = aiViewModel::clearConversation,
                onProductClick = { selectedProduct = it },
                onClose = { showAiConcierge = false }
            )
        }

        // Fullscreen Product Detail Overlay (above AI concierge so clicking a recommended product opens detail cleanly)
        val productToShow = selectedProduct
        if (productToShow != null) {
            val categoryName = categories.firstOrNull { it.id == productToShow.categoryId }?.nameAr ?: "أمين الدبعي"
            ProductDetailScreen(
                product = productToShow,
                categoryName = categoryName,
                currency = selectedCurrency,
                settings = storeSettings,
                isFavorite = favoriteIds.contains(productToShow.id),
                onClose = { selectedProduct = null },
                onToggleFavorite = { viewModel.toggleFavorite(productToShow) },
                onAddToCart = { qty, color, size ->
                    viewModel.addToCart(productToShow, qty, color, size)
                }
            )
        }

        // Fullscreen Admin Dashboard Overlay
        if (showAdminDashboard && isAdmin) {
            AdminDashboardScreen(
                products = allProducts,
                categories = categories,
                banners = banners,
                orders = adminOrders,
                customers = adminUsers,
                suppliers = suppliers,
                invoices = adminInvoices,
                storeSettings = storeSettings,
                onBack = { showAdminDashboard = false },
                onSeedCatalog = viewModel::seedCatalog,
                onSaveProduct = { p -> viewModel.saveProduct(p) },
                onDeleteProduct = viewModel::deleteProduct,
                onSaveCategory = { c -> viewModel.saveCategory(c) },
                onDeleteCategory = viewModel::deleteCategory,
                onSaveBanner = { b -> viewModel.saveBanner(b) },
                onDeleteBanner = viewModel::deleteBanner,
                onUpdateOrderStatus = { id, status -> viewModel.updateOrderStatus(id, status) },
                onSaveSupplier = { sup -> viewModel.saveSupplier(sup) },
                onDeleteSupplier = viewModel::deleteSupplier,
                onCreatePurchaseInvoice = { sup, items, curr, method, status, notes ->
                    viewModel.createPurchaseInvoice(sup, items, curr, method, status, notes)
                },
                onUpdateInvoiceStatus = viewModel::updateInvoicePaymentStatus,
                adminCopyState = adminCopyState,
                onGenerateProductDescription = aiViewModel::generateAdminProductDescription,
                onResetAdminCopyState = aiViewModel::resetAdminCopyState,
                onUpdateStoreSettings = viewModel::updateStoreSettings
            )
        }
    }

    if (showAddressPicker) {
        AddressPickerBottomSheet(
            addresses = addresses,
            selectedAddressId = selectedAddressId,
            onSelect = { addr -> viewModel.selectDeliveryAddress(addr.id) },
            onAddNew = {
                showAddressPicker = false
                showQuickAddAddress = true
            },
            onDismiss = { showAddressPicker = false }
        )
    }

    if (showQuickAddAddress) {
        AddressEditorDialog(
            defaultPhone = userProfile?.phone.orEmpty(),
            onDismiss = { showQuickAddAddress = false },
            onSave = { addr ->
                viewModel.saveAddress(addr) { showQuickAddAddress = false }
            }
        )
    }
}
