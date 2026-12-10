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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Address
import com.example.data.model.CartItem
import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyFormatter
import com.example.data.model.PaymentMethod
import com.example.data.model.StoreSettings
import com.example.ui.components.CurrencyPillBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductArtwork
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamSurfaceAlt
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGoldContainer
import kotlin.math.max

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    selectedCurrency: CurrencyCode,
    storeSettings: StoreSettings,
    activeAddress: Address?,
    customerName: String,
    onSelectCurrency: (CurrencyCode) -> Unit,
    onUpdateQuantity: (cartItemId: String, newQty: Long) -> Unit,
    onRemoveItem: (cartItemId: String) -> Unit,
    onOpenAddressPicker: () -> Unit,
    onBrowseProducts: () -> Unit,
    onPlaceOrder: (
        address: Address,
        customerName: String,
        paymentMethod: PaymentMethod,
        notes: String,
        onSuccessOrder: (String) -> Unit
    ) -> Unit,
    onViewOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPayment by remember { mutableStateOf(PaymentMethod.COD) }
    var orderNotes by remember { mutableStateOf("") }
    var recipientName by remember(customerName) { mutableStateOf(customerName) }
    var completedOrderNumber by remember { mutableStateOf<String?>(null) }

    val subtotalBeforeDiscount = remember(cartItems) {
        cartItems.sumOf { item ->
            val oldUnit = item.oldPriceSar?.takeIf { it > item.unitPriceSar } ?: item.unitPriceSar
            oldUnit * item.quantity
        }
    }
    val netTotalSar = remember(cartItems) {
        cartItems.sumOf { it.unitPriceSar * it.quantity }
    }
    val discountSavingsSar = max(0.0, subtotalBeforeDiscount - netTotalSar)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "سلة التسوق",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${cartItems.sumOf { it.quantity }} قطعة في السلة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (cartItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.ShoppingCart,
                title = "سلة التسوق فارغة",
                subtitle = "تصفح تشكيلة أمين الدبعي الفاخرة وأضف ما يعجبك إلى السلة.",
                actionLabel = "تصفح المنتجات",
                onAction = onBrowseProducts,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Currency bar
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("عملة العرض والطلب", style = MaterialTheme.typography.titleSmall)
                        CurrencyPillBar(
                            selected = selectedCurrency,
                            onSelect = onSelectCurrency
                        )
                    }
                }

                // Cart Items
                items(cartItems, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                ProductArtwork(
                                    imageKey = item.imageKey,
                                    imageDataBase64 = item.imageDataBase64,
                                    contentDescription = item.productNameAr,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = item.productNameAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onRemoveItem(item.id) },
                                        modifier = Modifier.size(36.dp).testTag("cart_remove_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "حذف من السلة",
                                            tint = CrimsonSale,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                val variantParts = listOfNotNull(
                                    item.selectedColor.takeIf { it.isNotBlank() },
                                    item.selectedSize.takeIf { it.isNotBlank() }
                                )
                                if (variantParts.isNotEmpty()) {
                                    Text(
                                        text = variantParts.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = CurrencyFormatter.format(
                                            item.unitPriceSar * item.quantity,
                                            selectedCurrency,
                                            storeSettings
                                        ),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            onClick = { onUpdateQuantity(item.id, item.quantity - 1L) },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.background,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Filled.Remove, contentDescription = "إنقاص", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text(
                                            text = "${item.quantity}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Surface(
                                            onClick = { onUpdateQuantity(item.id, item.quantity + 1L) },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Filled.Add,
                                                    contentDescription = "زيادة",
                                                    tint = ObsidianBlack,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Delivery Address Section
                item {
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
                                Text("عنوان التوصيل", style = MaterialTheme.typography.titleMedium)
                                TextButton(onClick = onOpenAddressPicker) {
                                    Text(
                                        text = if (activeAddress == null) "إضافة عنوان" else "تغيير",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            if (activeAddress == null) {
                                OutlinedButton(
                                    onClick = onOpenAddressPicker,
                                    modifier = Modifier.fillMaxWidth().testTag("checkout_add_address_btn"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("اختر أو أضف عنوان التوصيل")
                                }
                            } else {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = activeAddress.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${activeAddress.city} - ${activeAddress.district} - ${activeAddress.street}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "هاتف: ${activeAddress.phone}",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = recipientName,
                                onValueChange = { recipientName = it },
                                label = { Text("اسم المستلم") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = orderNotes,
                                onValueChange = { orderNotes = it },
                                label = { Text("ملاحظات التوصيل (اختياري)") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Payment Options
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("طريقة الدفع", style = MaterialTheme.typography.titleMedium)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = storeSettings.codEnabled) {
                                        selectedPayment = PaymentMethod.COD
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedPayment == PaymentMethod.COD,
                                    onClick = { if (storeSettings.codEnabled) selectedPayment = PaymentMethod.COD }
                                )
                                Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = DeepBronzeGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("الدفع عند الاستلام", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "ادفع نقداً عند استلام طلبك",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = storeSettings.onlinePayEnabled) {
                                        selectedPayment = PaymentMethod.ONLINE
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedPayment == PaymentMethod.ONLINE,
                                    enabled = storeSettings.onlinePayEnabled,
                                    onClick = { if (storeSettings.onlinePayEnabled) selectedPayment = PaymentMethod.ONLINE }
                                )
                                Icon(
                                    Icons.Filled.CreditCard,
                                    contentDescription = null,
                                    tint = if (storeSettings.onlinePayEnabled) DeepBronzeGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (storeSettings.onlinePayEnabled) "الدفع الإلكتروني" else "الدفع الإلكتروني (قابل للتفعيل لاحقاً)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (storeSettings.onlinePayEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (storeSettings.onlinePayEnabled) "متاح عبر البطاقة أو المحفظة" else "سيتم تفعيله من إدارة المتجر قريباً",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Order Summary + Confirm CTA
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("ملخص الفاتورة", style = MaterialTheme.typography.titleMedium)
                            SummaryLine(
                                label = "المجموع قبل الخصم",
                                value = CurrencyFormatter.format(subtotalBeforeDiscount, selectedCurrency, storeSettings)
                            )
                            if (discountSavingsSar > 0.0) {
                                SummaryLine(
                                    label = "إجمالي الخصم",
                                    value = "- ${CurrencyFormatter.format(discountSavingsSar, selectedCurrency, storeSettings)}",
                                    valueColor = EmeraldSuccess
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            SummaryLine(
                                label = "الإجمالي النهائي",
                                value = CurrencyFormatter.format(netTotalSar, selectedCurrency, storeSettings),
                                bold = true
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Button(
                                onClick = {
                                    if (activeAddress == null) {
                                        onOpenAddressPicker()
                                    } else {
                                        onPlaceOrder(
                                            activeAddress,
                                            recipientName,
                                            selectedPayment,
                                            orderNotes
                                        ) { orderNo ->
                                            completedOrderNumber = orderNo
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("checkout_submit_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = ObsidianBlack
                                )
                            ) {
                                Text(
                                    text = if (activeAddress == null) "اختر عنوان التوصيل لإتمام الطلب" else "تأكيد وإتمام الطلب",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (completedOrderNumber != null) {
        AlertDialog(
            onDismissRequest = { completedOrderNumber = null },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = { Text("تم استلام طلبك بنجاح!", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "رقم الطلب: $completedOrderNumber\nتم إصدار فاتورة المبيعات تلقائياً وحفظها في حسابك. يمكنك متابعة الطلب وعرض الفاتورة من صفحة حسابي.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        completedOrderNumber = null
                        onViewOrders()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("متابعة طلباتي وفواتيري", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { completedOrderNumber = null }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.titleSmall,
            color = valueColor ?: MaterialTheme.colorScheme.onSurface
        )
    }
}
