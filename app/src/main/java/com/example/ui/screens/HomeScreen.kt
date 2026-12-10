package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Address
import com.example.data.model.Banner
import com.example.data.model.Category
import com.example.data.model.CurrencyCode
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.ui.components.AldabaiBrandWordmark
import com.example.ui.components.CurrencyPillBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryProductCard
import com.example.ui.components.ProductArtwork
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGoldContainer
import com.example.ui.viewmodel.UiState

@Composable
fun HomeScreen(
    productsState: UiState<List<Product>>,
    categoriesState: UiState<List<Category>>,
    bannersState: UiState<List<Banner>>,
    favoriteIds: Set<String>,
    selectedCurrency: CurrencyCode,
    storeSettings: StoreSettings,
    activeAddress: Address?,
    searchQuery: String,
    userPhone: String,
    isAdmin: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onSelectCurrency: (CurrencyCode) -> Unit,
    onSavePhone: (String) -> Unit,
    onOpenAddressPicker: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenAiConcierge: () -> Unit = {},
    onOpenCatalog: (categoryId: String?) -> Unit,
    onOpenOffers: () -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onQuickAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val allProducts = (productsState as? UiState.Success)?.data.orEmpty().filter { it.active }
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty().filter { it.active }
    val banners = (bannersState as? UiState.Success)?.data.orEmpty().filter { it.active }

    val featuredProducts = allProducts.filter { it.featured }.ifEmpty { allProducts.take(6) }
    val newArrivals = allProducts.filter { it.newArrival }.ifEmpty { allProducts.take(6) }
    val bestSellers = allProducts.sortedByDescending { it.soldCount }.take(6)
    val discounted = allProducts.filter { it.hasDiscount }.sortedByDescending { it.effectiveDiscountPercent }.take(6)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand Top Bar
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AldabaiBrandWordmark()

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isAdmin) {
                            Surface(
                                onClick = onOpenAdmin,
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianBlack,
                                border = BorderStroke(1.dp, ChampagneGold),
                                modifier = Modifier.testTag("open_admin_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = "لوحة الإدارة",
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "الإدارة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                    }
                }

                // Delivery Address Selector Pill + Currency Switcher
                Surface(
                    onClick = onOpenAddressPicker,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_address_selector")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "التوصيل إلى",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (activeAddress != null) {
                                        "${activeAddress.label}: ${activeAddress.city} - ${activeAddress.district}"
                                    } else {
                                        "اختر أو أضف عنوان التوصيل"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "تغيير العنوان",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Search Bar (inspired by reference image)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "ابحث عن عطر، ساعة، مستحضر أو جهاز...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            TextButton(onClick = onSearchSubmit) {
                                Text("بحث", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )

                // Currency Switcher
                CurrencyPillBar(
                    selected = selectedCurrency,
                    onSelect = onSelectCurrency
                )

                // Luxury AI Concierge Banner Pill
                Surface(
                    onClick = onOpenAiConcierge,
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_open_ai_concierge_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "المستشار الذكي الفاخر",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGold
                                )
                                Text(
                                    text = "اسأل الذكاء الاصطناعي لترشيح العطور والساعات والهدايا",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "فتح المستشار الذكي",
                            tint = ChampagneGold
                        )
                    }
                }
            }
        }

        // Quick Phone Linking Card (shown once until phone is saved to profile)
        if (userPhone.isBlank()) {
            item {
                var quickPhone by remember { mutableStateOf("") }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneAndroid,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ربط رقم الهاتف بالحساب والطلبات",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "أضف رقم جوالك لتسهيل التوصيل وإصدار الفواتير",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = quickPhone,
                                onValueChange = { quickPhone = it },
                                placeholder = { Text("مثال: +967770000000") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_phone_link_input")
                            )
                            Button(
                                onClick = {
                                    if (quickPhone.trim().length >= 6) {
                                        onSavePhone(quickPhone.trim())
                                    }
                                },
                                enabled = quickPhone.trim().length >= 6,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = ObsidianBlack
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("home_phone_link_save")
                            ) {
                                Text("حفظ", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Loading / Error / Empty indicator
        if (productsState is UiState.Loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ChampagneGold)
                }
            }
        } else if (productsState is UiState.Error) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateView(
                        icon = Icons.Filled.Inventory2,
                        title = "تعذر تحميل المنتجات حالياً",
                        subtitle = productsState.message
                    )
                }
            }
        } else if (productsState is UiState.Success && allProducts.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateView(
                        icon = Icons.Filled.Inventory2,
                        title = "المتجر قيد التجهيز",
                        subtitle = if (isAdmin) {
                            "افتح لوحة الإدارة واضغط تهيئة الكتالوج أو أضف منتجاتك الأولى."
                        } else {
                            "سيتم عرض العطور والساعات والمنتجات فور إضافتها من الإدارة."
                        }
                    )
                }
            }
        }

        // Hero Promotional Banners Carousel
        if (banners.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(pageCount = { banners.size })
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 12.dp
                    ) { page ->
                        val banner = banners[page]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(188.dp)
                                .clickable {
                                    onOpenCatalog(banner.categoryId.ifBlank { null })
                                }
                                .testTag("banner_card_${banner.id}"),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                ProductArtwork(
                                    imageKey = banner.imageKey,
                                    imageDataBase64 = null,
                                    contentDescription = banner.titleAr,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    ObsidianBlack.copy(alpha = 0.84f),
                                                    ObsidianBlack.copy(alpha = 0.45f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (banner.badgeAr.isNotBlank()) {
                                        Surface(
                                            color = ChampagneGold,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = banner.badgeAr,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ObsidianBlack,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                                        Text(
                                            text = banner.titleAr,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            maxLines = 2
                                        )
                                        if (banner.subtitleAr.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = banner.subtitleAr,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFFE7DFD0),
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(banners.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(6.dp)
                                    .width(if (selected) 20.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) ChampagneGold else MaterialTheme.colorScheme.outline)
                            )
                        }
                    }
                }
            }
        }

        // Quick Category Strip
        if (categories.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitleRow(
                        title = "التصنيفات",
                        actionLabel = "جميع المنتجات",
                        onAction = { onOpenCatalog(null) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(categories, key = { it.id }) { category ->
                            Surface(
                                onClick = { onOpenCatalog(category.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.testTag("home_cat_chip_${category.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ProductArtwork(
                                            imageKey = category.imageKey,
                                            imageDataBase64 = null,
                                            contentDescription = category.nameAr,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Text(
                                        text = category.nameAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Products Horizontal Showcase
        if (featuredProducts.isNotEmpty()) {
            item {
                HorizontalProductSection(
                    title = "المنتجات المميزة",
                    products = featuredProducts,
                    favoriteIds = favoriteIds,
                    currency = selectedCurrency,
                    settings = storeSettings,
                    onSeeAll = { onOpenCatalog(null) },
                    onProductClick = onProductClick,
                    onToggleFavorite = onToggleFavorite,
                    onQuickAdd = onQuickAddToCart
                )
            }
        }

        // New Arrivals
        if (newArrivals.isNotEmpty()) {
            item {
                HorizontalProductSection(
                    title = "أحدث المنتجات",
                    products = newArrivals,
                    favoriteIds = favoriteIds,
                    currency = selectedCurrency,
                    settings = storeSettings,
                    onSeeAll = { onOpenCatalog(null) },
                    onProductClick = onProductClick,
                    onToggleFavorite = onToggleFavorite,
                    onQuickAdd = onQuickAddToCart
                )
            }
        }

        // Best Sellers
        if (bestSellers.isNotEmpty()) {
            item {
                HorizontalProductSection(
                    title = "المنتجات الأكثر مبيعاً",
                    products = bestSellers,
                    favoriteIds = favoriteIds,
                    currency = selectedCurrency,
                    settings = storeSettings,
                    onSeeAll = { onOpenCatalog(null) },
                    onProductClick = onProductClick,
                    onToggleFavorite = onToggleFavorite,
                    onQuickAdd = onQuickAddToCart
                )
            }
        }

        // Offers & Discounts 2-Column Preview
        if (discounted.isNotEmpty()) {
            item {
                SectionTitleRow(
                    title = "العروض والخصومات",
                    actionLabel = "كل العروض",
                    onAction = onOpenOffers
                )
            }
            items(discounted.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { product ->
                        LuxuryProductCard(
                            product = product,
                            currency = selectedCurrency,
                            settings = storeSettings,
                            isFavorite = favoriteIds.contains(product.id),
                            onClick = { onProductClick(product) },
                            onToggleFavorite = { onToggleFavorite(product) },
                            onQuickAdd = { onQuickAddToCart(product) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HorizontalProductSection(
    title: String,
    products: List<Product>,
    favoriteIds: Set<String>,
    currency: CurrencyCode,
    settings: StoreSettings,
    onSeeAll: () -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onQuickAdd: (Product) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitleRow(
            title = title,
            actionLabel = "عرض الكل",
            onAction = onSeeAll
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { "${title}_${it.id}" }) { product ->
                LuxuryProductCard(
                    product = product,
                    currency = currency,
                    settings = settings,
                    isFavorite = favoriteIds.contains(product.id),
                    onClick = { onProductClick(product) },
                    onToggleFavorite = { onToggleFavorite(product) },
                    onQuickAdd = { onQuickAdd(product) },
                    modifier = Modifier.width(178.dp)
                )
            }
        }
    }
}
