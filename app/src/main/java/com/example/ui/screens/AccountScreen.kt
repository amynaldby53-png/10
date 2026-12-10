package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.signOutUser
import com.example.data.model.Address
import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Invoice
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.ui.components.CurrencyPillBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InvoiceDetailDialog
import com.example.ui.components.LuxuryProductCard
import com.example.ui.components.OrderStatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AccountScreen(
    userProfile: UserProfile?,
    userEmail: String,
    isAdmin: Boolean,
    ordersState: UiState<List<Order>>,
    userInvoices: List<Invoice> = emptyList(),
    addresses: List<Address>,
    favoriteProducts: List<Product>,
    selectedCurrency: CurrencyCode,
    storeSettings: StoreSettings,
    onSelectCurrency: (CurrencyCode) -> Unit,
    onUpdateProfile: (fullName: String, phone: String) -> Unit,
    onSaveAddress: (Address) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onQuickAddToCart: (Product) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var editingProfile by remember { mutableStateOf(false) }
    var fullNameInput by remember(userProfile) { mutableStateOf(userProfile?.fullName.orEmpty()) }
    var phoneInput by remember(userProfile) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var addressBeingEdited by remember { mutableStateOf<Address?>(null) }
    var showNewAddressDialog by remember { mutableStateOf(false) }
    var selectedInvoice by remember { mutableStateOf<Invoice?>(null) }

    val orders = (ordersState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = userProfile?.fullName?.ifBlank { "عميل أمين الدبعي" } ?: "عميل أمين الدبعي",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = userProfile?.phone?.ifBlank { "لم يتم إضافة رقم الهاتف بعد — اضغط تعديل لربطه" }
                                        ?: "لم يتم إضافة رقم الهاتف بعد — اضغط تعديل لربطه",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneGold
                                )
                                if (userEmail.isNotBlank()) {
                                    Text(
                                        text = userEmail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { editingProfile = !editingProfile }) {
                            Icon(Icons.Filled.Edit, contentDescription = "تعديل البيانات", tint = ChampagneGold)
                        }
                    }

                    if (editingProfile) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        OutlinedTextField(
                            value = fullNameInput,
                            onValueChange = { fullNameInput = it },
                            label = { Text("الاسم الكامل") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                        )
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("رقم الهاتف") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("profile_phone_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onUpdateProfile(fullNameInput, phoneInput)
                                    editingProfile = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = ObsidianBlack
                                ),
                                modifier = Modifier.testTag("profile_save_btn")
                            ) {
                                Text("حفظ البيانات", fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = { editingProfile = false }) {
                                Text("إلغاء")
                            }
                        }
                    }

                    Text("العملة المفضلة", style = MaterialTheme.typography.labelLarge)
                    CurrencyPillBar(selected = selectedCurrency, onSelect = onSelectCurrency)

                    if (isAdmin) {
                        Button(
                            onClick = onOpenAdminDashboard,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("account_admin_btn")
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("فتح لوحة تحكم الإدارة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section Tabs: Orders | Addresses | Favorites
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ChampagneGold,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = ChampagneGold
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(16.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("طلباتي (${orders.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("العناوين (${addresses.size})") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("المفضلة (${favoriteProducts.size})") }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                if (orders.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.ReceiptLong,
                            title = "لا توجد طلبات سابقة",
                            subtitle = "ستظهر هنا جميع طلباتك الحقيقية مع تتبع مباشر لحالة التوصيل."
                        )
                    }
                } else {
                    items(orders, key = { it.id }) { order ->
                        val matchingInvoice = remember(order, userInvoices) {
                            userInvoices.firstOrNull {
                                it.orderId == order.id || it.orderId == order.orderNumber
                            }
                        }
                        OrderHistoryCard(
                            order = order,
                            invoice = matchingInvoice,
                            onViewInvoice = { selectedInvoice = it },
                            onCancel = { onCancelOrder(order.id) }
                        )
                    }
                }
            }

            1 -> {
                item {
                    OutlinedButton(
                        onClick = { showNewAddressDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("account_add_address_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إضافة عنوان توصيل جديد")
                    }
                }

                if (addresses.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.LocationOn,
                            title = "لا توجد عناوين محفوظة",
                            subtitle = "أضف عنوان منزلك أو عملك لتسهيل إتمام الطلبات."
                        )
                    }
                } else {
                    items(addresses, key = { it.id }) { addr ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (addr.defaultAddress) ChampagneGold else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${addr.label}${if (addr.defaultAddress) " • افتراضي" else ""}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = "${addr.city} - ${addr.district} - ${addr.street}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = addr.phone,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = { addressBeingEdited = addr }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "تعديل العنوان")
                                    }
                                    IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف العنوان", tint = CrimsonSale)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (favoriteProducts.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.Favorite,
                            title = "قائمة المفضلة فارغة",
                            subtitle = "اضغط على أيقونة القلب في أي منتج لحفظه هنا."
                        )
                    }
                } else {
                    items(favoriteProducts.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { product ->
                                LuxuryProductCard(
                                    product = product,
                                    currency = selectedCurrency,
                                    settings = storeSettings,
                                    isFavorite = true,
                                    onClick = { onProductClick(product) },
                                    onToggleFavorite = { onToggleFavorite(product) },
                                    onQuickAdd = { onQuickAddToCart(product) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Sign Out Button
        item {
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = { signOutUser(credentialManager, scope) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonSale.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonSale)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل الخروج", color = CrimsonSale, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showNewAddressDialog) {
        AddressEditorDialog(
            defaultPhone = userProfile?.phone.orEmpty(),
            onDismiss = { showNewAddressDialog = false },
            onSave = { addr ->
                onSaveAddress(addr)
                showNewAddressDialog = false
            }
        )
    }

    if (addressBeingEdited != null) {
        AddressEditorDialog(
            initialAddress = addressBeingEdited,
            defaultPhone = userProfile?.phone.orEmpty(),
            onDismiss = { addressBeingEdited = null },
            onSave = { addr ->
                onSaveAddress(addr)
                addressBeingEdited = null
            }
        )
    }
    val invoiceToView = selectedInvoice
    if (invoiceToView != null) {
        InvoiceDetailDialog(
            invoice = invoiceToView,
            onDismiss = { selectedInvoice = null }
        )
    }
}

@Composable
private fun OrderHistoryCard(
    order: Order,
    invoice: Invoice?,
    onViewInvoice: (Invoice) -> Unit,
    onCancel: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US) }
    val dateStr = order.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "الآن"
    val status = OrderStatus.fromCode(order.status)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "طلب #${order.orderNumber}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OrderStatusPill(statusCode = order.status)
            }

            // Visual Order Progress Bar (when not cancelled)
            if (status != OrderStatus.CANCELLED) {
                val steps = listOf(
                    OrderStatus.PENDING,
                    OrderStatus.CONFIRMED,
                    OrderStatus.PREPARING,
                    OrderStatus.SHIPPED,
                    OrderStatus.DELIVERED
                )
                val activeIdx = steps.indexOf(status).coerceAtLeast(0)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    steps.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (idx <= activeIdx) EmeraldSuccess else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.productNameAr} × ${item.quantity}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = CurrencyFormatter.formatFixedOrderAmount(
                            item.unitPriceSar * item.quantity,
                            order.currency,
                            order.exchangeRate
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.city} - ${order.district}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = PaymentMethod.fromCode(order.paymentMethod).labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
                Text(
                    text = CurrencyFormatter.formatFixedOrderAmount(
                        order.totalSar,
                        order.currency,
                        order.exchangeRate
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (invoice != null) {
                    OutlinedButton(
                        onClick = { onViewInvoice(invoice) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("عرض الفاتورة", color = ChampagneGold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (status == OrderStatus.PENDING) {
                    TextButton(onClick = onCancel) {
                        Text("إلغاء الطلب", color = CrimsonSale)
                    }
                }
            }
        }
    }
}
