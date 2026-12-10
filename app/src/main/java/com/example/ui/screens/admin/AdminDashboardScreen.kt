package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Banner
import com.example.data.model.Category
import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Invoice
import com.example.data.model.InvoicePaymentStatus
import com.example.data.model.InvoiceType
import com.example.data.model.Order
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.Supplier
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.ProductArtwork
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.viewmodel.AiResponseState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    products: List<Product>,
    categories: List<Category>,
    banners: List<Banner>,
    orders: List<Order>,
    customers: List<UserProfile>,
    suppliers: List<Supplier> = emptyList(),
    invoices: List<Invoice> = emptyList(),
    storeSettings: StoreSettings,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveCategory: (Category) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveBanner: (Banner) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSaveSupplier: (Supplier) -> Unit = {},
    onDeleteSupplier: (String) -> Unit = {},
    onCreatePurchaseInvoice: (
        supplier: Supplier,
        items: List<OrderLineItem>,
        currency: CurrencyCode,
        paymentMethod: String,
        paymentStatus: InvoicePaymentStatus,
        notes: String
    ) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateInvoiceStatus: (String, InvoicePaymentStatus) -> Unit = { _, _ -> },
    adminCopyState: AiResponseState = AiResponseState.Idle,
    onGenerateProductDescription: (String, String, String, (String) -> Unit) -> Unit = { _, _, _, _ -> },
    onResetAdminCopyState: () -> Unit = {},
    onUpdateStoreSettings: (Double, Double, Boolean, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showNewProductDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<Banner?>(null) }
    var showNewBannerDialog by remember { mutableStateOf(false) }

    val tabs = listOf(
        "التقارير",
        "المنتجات",
        "التصنيفات",
        "الطلبات",
        "الفواتير",
        "الموردين",
        "البنرات والعملات",
        "العملاء"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Dark Luxury Admin Header
        Surface(
            color = ObsidianBlack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "العودة للمتجر",
                                tint = Color.White
                            )
                        }
                        Column {
                            Text(
                                text = "لوحة تحكم الإدارة",
                                style = MaterialTheme.typography.titleLarge,
                                color = ChampagneGold
                            )
                            Text(
                                text = "أمين الدبعي — إدارة شاملة",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD2C9B8)
                            )
                        }
                    }

                    TextButton(onClick = onSeedCatalog) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تهيئة الكتالوج", color = ChampagneGold)
                    }
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ObsidianBlack,
                    contentColor = ChampagneGold,
                    edgePadding = 12.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = ChampagneGold
                        )
                    }
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    color = if (selectedTab == idx) ChampagneGold else Color(0xFFD2C9B8)
                                )
                            }
                        )
                    }
                }
            }
        }

        // Admin Tab Content
        when (selectedTab) {
            // 0: Sales Reports
            0 -> {
                val activeOrders = orders.filter { it.status != OrderStatus.CANCELLED.code }
                val totalRevenueSar = activeOrders.sumOf { it.totalSar }
                val purchasesTotalSar = invoices
                    .filter { it.invoiceType == InvoiceType.PURCHASE.code }
                    .sumOf { it.totalSar }
                val pendingCount = orders.count { it.status == OrderStatus.PENDING.code }
                val deliveredCount = orders.count { it.status == OrderStatus.DELIVERED.code }
                val lowStockProducts = products.filter { it.stock <= 5L }
                val topSelling = products.sortedByDescending { it.soldCount }.take(5)

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Text("ملخص الأداء والمبيعات", style = MaterialTheme.typography.titleLarge)
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard(
                                title = "إجمالي المبيعات",
                                value = CurrencyFormatter.format(totalRevenueSar, CurrencyCode.SAR, storeSettings),
                                accent = EmeraldSuccess,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = "إجمالي الطلبات",
                                value = "${orders.size}",
                                accent = ChampagneGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard(
                                title = "فواتير المشتريات",
                                value = CurrencyFormatter.format(purchasesTotalSar, CurrencyCode.SAR, storeSettings),
                                accent = ChampagneGold,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = "الموردون النشطون",
                                value = "${suppliers.count { it.active }} / ${suppliers.size}",
                                accent = EmeraldSuccess,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard(
                                title = "طلبات قيد الانتظار",
                                value = "$pendingCount",
                                accent = AmberWarning,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = "طلبات مكتملة",
                                value = "$deliveredCount",
                                accent = EmeraldSuccess,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard(
                                title = "المنتجات النشطة",
                                value = "${products.count { it.active }} / ${products.size}",
                                accent = ChampagneGold,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = "العملاء المسجلون",
                                value = "${customers.size}",
                                accent = ChampagneGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (lowStockProducts.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "تنبيه انخفاض المخزون (${lowStockProducts.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    lowStockProducts.forEach { p ->
                                        Text(
                                            text = "• ${p.nameAr}: متبقي ${p.stock} قطعة",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = ChampagneGold)
                                    Text("الأكثر مبيعاً", style = MaterialTheme.typography.titleMedium)
                                }
                                if (topSelling.isEmpty()) {
                                    Text("لا توجد منتجات بعد", style = MaterialTheme.typography.bodyMedium)
                                } else {
                                    topSelling.forEach { prod ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(prod.nameAr, modifier = Modifier.weight(1f))
                                            Text("${prod.soldCount} مبيع", fontWeight = FontWeight.Bold, color = ChampagneGold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1: Products & Inventory
            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Button(
                            onClick = { showNewProductDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_product_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إضافة منتج جديد", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (products.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Filled.Inventory2,
                                title = "لا توجد منتجات",
                                subtitle = "أضف منتجك الأول أو اضغط تهيئة الكتالوج بالأعلى."
                            )
                        }
                    } else {
                        items(products, key = { it.id }) { prod ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        ProductArtwork(
                                            imageKey = prod.imageKey,
                                            imageDataBase64 = prod.imageDataBase64,
                                            contentDescription = prod.nameAr,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.nameAr, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${CurrencyFormatter.format(prod.priceSar, CurrencyCode.SAR, storeSettings)} • المخزون: ${prod.stock}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ChampagneGold
                                        )
                                        if (prod.hasDiscount) {
                                            Text(
                                                text = "خصم ${prod.effectiveDiscountPercent}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CrimsonSale
                                            )
                                        }
                                    }
                                    IconButton(onClick = { editingProduct = prod }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "تعديل")
                                    }
                                    IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = CrimsonSale)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2: Categories
            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Button(
                            onClick = { showNewCategoryDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إضافة قسم جديد", fontWeight = FontWeight.Bold)
                        }
                    }
                    items(categories, key = { it.id }) { cat ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.nameAr, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${cat.nameEn} • ترتيب: ${cat.sortOrder} • ${if (cat.active) "نشط" else "مخفي"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = { editingCategory = cat }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "تعديل")
                                    }
                                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = CrimsonSale)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3: Orders Management
            3 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (orders.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Filled.ReceiptLong,
                                title = "لا توجد طلبات حتى الآن",
                                subtitle = "ستظهر هنا جميع طلبات العملاء فور إنشائها."
                            )
                        }
                    } else {
                        items(orders, key = { it.id }) { order ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("#${order.orderNumber}", style = MaterialTheme.typography.titleMedium)
                                            Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                                            Text("${order.city} - ${order.district} - ${order.street}", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OrderStatusPill(order.status)
                                    }
                                    Text(
                                        text = "الإجمالي: ${CurrencyFormatter.formatFixedOrderAmount(order.totalSar, order.currency, order.exchangeRate)} (${order.items.size} أصناف)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChampagneGold
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Text("تغيير الحالة:", style = MaterialTheme.typography.labelMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OrderStatus.entries.forEach { st ->
                                            val isCur = order.status == st.code
                                            FilterChip(
                                                selected = isCur,
                                                onClick = { if (!isCur) onUpdateOrderStatus(order.id, st) },
                                                label = { Text(st.labelAr) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = ObsidianBlack
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4: Invoices (Sales & Purchases)
            4 -> {
                AdminInvoicesTab(
                    invoices = invoices,
                    suppliers = suppliers,
                    products = products,
                    storeSettings = storeSettings,
                    onCreatePurchaseInvoice = onCreatePurchaseInvoice,
                    onUpdateInvoiceStatus = onUpdateInvoiceStatus
                )
            }

            // 5: Suppliers
            5 -> {
                AdminSuppliersTab(
                    suppliers = suppliers,
                    storeSettings = storeSettings,
                    onSaveSupplier = onSaveSupplier,
                    onDeleteSupplier = onDeleteSupplier
                )
            }

            // 6: Banners, Currencies & Payment
            6 -> {
                var usdRateText by remember(storeSettings) { mutableStateOf(storeSettings.usdRate.toString()) }
                var yerRateText by remember(storeSettings) { mutableStateOf(storeSettings.yerRate.toString()) }
                var codEnabled by remember(storeSettings) { mutableStateOf(storeSettings.codEnabled) }
                var onlineEnabled by remember(storeSettings) { mutableStateOf(storeSettings.onlinePayEnabled) }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("إعدادات العملات والدفع", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "العملة الأساسية هي الريال السعودي (SAR). حدد معامل التحويل مقابل 1 ريال سعودي:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = usdRateText,
                                    onValueChange = { usdRateText = it },
                                    label = { Text("1 SAR يساوي بالدولار (USD)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = yerRateText,
                                    onValueChange = { yerRateText = it },
                                    label = { Text("1 SAR يساوي بالريال اليمني (YER)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("تفعيل الدفع عند الاستلام")
                                    Switch(checked = codEnabled, onCheckedChange = { codEnabled = it })
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("تفعيل الدفع الإلكتروني")
                                    Switch(checked = onlineEnabled, onCheckedChange = { onlineEnabled = it })
                                }
                                Button(
                                    onClick = {
                                        val usd = usdRateText.toDoubleOrNull() ?: 0.2667
                                        val yer = yerRateText.toDoubleOrNull() ?: 142.0
                                        onUpdateStoreSettings(usd, yer, codEnabled, onlineEnabled)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("حفظ إعدادات العملات والدفع", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("البنرات الإعلانية (${banners.size})", style = MaterialTheme.typography.titleMedium)
                            Button(
                                onClick = { showNewBannerDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("بانر جديد", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    items(banners, key = { it.id }) { b ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(b.titleAr, style = MaterialTheme.typography.titleSmall)
                                    Text(b.subtitleAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row {
                                    IconButton(onClick = { editingBanner = b }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "تعديل")
                                    }
                                    IconButton(onClick = { onDeleteBanner(b.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = CrimsonSale)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7: Customers
            7 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (customers.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Filled.People,
                                title = "لا يوجد عملاء مسجلون بعد",
                                subtitle = "سيظهر هنا العملاء بمجرد تسجيل دخولهم إلى المتجر."
                            )
                        }
                    } else {
                        items(customers, key = { it.id.ifBlank { it.userId } }) { user ->
                            val userOrders = orders.filter { it.userId == user.userId }
                            val spentSar = userOrders.filter { it.status != OrderStatus.CANCELLED.code }.sumOf { it.totalSar }
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(user.fullName, style = MaterialTheme.typography.titleSmall)
                                        Text("${userOrders.size} طلبات", color = ChampagneGold, fontWeight = FontWeight.Bold)
                                    }
                                    if (user.phone.isNotBlank()) {
                                        Text("الهاتف: ${user.phone}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (user.email.isNotBlank()) {
                                        Text(user.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = "إجمالي المشتريات: ${CurrencyFormatter.format(spentSar, CurrencyCode.SAR, storeSettings)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldSuccess
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewProductDialog || editingProduct != null) {
        ProductEditorDialog(
            initialProduct = editingProduct,
            categories = categories,
            adminCopyState = adminCopyState,
            onGenerateDescription = onGenerateProductDescription,
            onDismiss = {
                showNewProductDialog = false
                editingProduct = null
                onResetAdminCopyState()
            },
            onSave = { prod ->
                onSaveProduct(prod)
                showNewProductDialog = false
                editingProduct = null
                onResetAdminCopyState()
            }
        )
    }

    if (showNewCategoryDialog || editingCategory != null) {
        CategoryEditorDialog(
            initialCategory = editingCategory,
            onDismiss = {
                showNewCategoryDialog = false
                editingCategory = null
            },
            onSave = { cat ->
                onSaveCategory(cat)
                showNewCategoryDialog = false
                editingCategory = null
            }
        )
    }

    if (showNewBannerDialog || editingBanner != null) {
        BannerEditorDialog(
            initialBanner = editingBanner,
            categories = categories,
            onDismiss = {
                showNewBannerDialog = false
                editingBanner = null
            },
            onSave = { b ->
                onSaveBanner(b)
                showNewBannerDialog = false
                editingBanner = null
            }
        )
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}
