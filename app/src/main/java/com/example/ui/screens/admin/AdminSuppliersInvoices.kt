package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Invoice
import com.example.data.model.InvoicePaymentStatus
import com.example.data.model.InvoiceType
import com.example.data.model.OrderLineItem
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.Supplier
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InvoiceDetailDialog
import com.example.ui.components.InvoicePaymentPill
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminSuppliersTab(
    suppliers: List<Supplier>,
    storeSettings: StoreSettings,
    onSaveSupplier: (Supplier) -> Unit,
    onDeleteSupplier: (String) -> Unit
) {
    var editingSupplier by remember { mutableStateOf<Supplier?>(null) }
    var showNewSupplierDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(
                onClick = { showNewSupplierDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_supplier_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("إضافة مورد جديد", fontWeight = FontWeight.Bold)
            }
        }

        if (suppliers.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.LocalShipping,
                    title = "لا يوجد موردون مسجلون",
                    subtitle = "أضف موردي المتجر لربطهم بفواتير المشتريات وتحديث المخزون."
                )
            }
        } else {
            items(suppliers, key = { it.id }) { supplier ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = supplier.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (supplier.company.isNotBlank()) {
                                Text(supplier.company, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                text = "${supplier.city} • ${supplier.phone}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (supplier.categorySpecialization.isNotBlank()) {
                                Text(
                                    text = "التخصص: ${supplier.categorySpecialization}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "الرصيد المستحق: ${CurrencyFormatter.format(supplier.balanceSar, CurrencyCode.SAR, storeSettings)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (supplier.balanceSar > 0.0) CrimsonSale else EmeraldSuccess
                            )
                        }
                        Row {
                            IconButton(onClick = { editingSupplier = supplier }) {
                                Icon(Icons.Filled.Edit, contentDescription = "تعديل المورد")
                            }
                            IconButton(onClick = { onDeleteSupplier(supplier.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف المورد", tint = CrimsonSale)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewSupplierDialog || editingSupplier != null) {
        SupplierEditorDialog(
            initialSupplier = editingSupplier,
            onDismiss = {
                showNewSupplierDialog = false
                editingSupplier = null
            },
            onSave = { sup ->
                onSaveSupplier(sup)
                showNewSupplierDialog = false
                editingSupplier = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminInvoicesTab(
    invoices: List<Invoice>,
    suppliers: List<Supplier>,
    products: List<Product>,
    storeSettings: StoreSettings,
    onCreatePurchaseInvoice: (
        supplier: Supplier,
        items: List<OrderLineItem>,
        currency: CurrencyCode,
        paymentMethod: String,
        paymentStatus: InvoicePaymentStatus,
        notes: String
    ) -> Unit,
    onUpdateInvoiceStatus: (invoiceId: String, status: InvoicePaymentStatus) -> Unit
) {
    var filterType by remember { mutableStateOf<String?>(null) }
    var selectedInvoice by remember { mutableStateOf<Invoice?>(null) }
    var showCreatePurchase by remember { mutableStateOf(false) }

    val filtered = remember(invoices, filterType) {
        if (filterType == null) invoices else invoices.filter { it.invoiceType == filterType }
    }
    val totalSalesSar = remember(invoices) {
        invoices.filter { it.invoiceType == InvoiceType.SALES.code }.sumOf { it.totalSar }
    }
    val totalPurchasesSar = remember(invoices) {
        invoices.filter { it.invoiceType == InvoiceType.PURCHASE.code }.sumOf { it.totalSar }
    }
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("فواتير المبيعات", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = CurrencyFormatter.format(totalSalesSar, CurrencyCode.SAR, storeSettings),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldSuccess
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("فواتير المشتريات", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = CurrencyFormatter.format(totalPurchasesSar, CurrencyCode.SAR, storeSettings),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = { showCreatePurchase = true },
                enabled = suppliers.isNotEmpty() && products.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_new_purchase_invoice_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (suppliers.isEmpty()) "أضف مورداً أولاً لإصدار فاتورة شراء" else "إصدار فاتورة مشتريات وتوريد مخزون",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filterType == null,
                    onClick = { filterType = null },
                    label = { Text("الكل (${invoices.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = ObsidianBlack
                    )
                )
                FilterChip(
                    selected = filterType == InvoiceType.SALES.code,
                    onClick = { filterType = InvoiceType.SALES.code },
                    label = { Text("المبيعات (${invoices.count { it.invoiceType == InvoiceType.SALES.code }})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = ObsidianBlack
                    )
                )
                FilterChip(
                    selected = filterType == InvoiceType.PURCHASE.code,
                    onClick = { filterType = InvoiceType.PURCHASE.code },
                    label = { Text("المشتريات (${invoices.count { it.invoiceType == InvoiceType.PURCHASE.code }})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = ObsidianBlack
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.Receipt,
                    title = "لا توجد فواتير مطابقة",
                    subtitle = "تصدر فواتير المبيعات تلقائياً مع طلبات العملاء، ويمكنك إصدار فواتير المشتريات للموردين من هنا."
                )
            }
        } else {
            items(filtered, key = { it.id }) { invoice ->
                val type = InvoiceType.fromCode(invoice.invoiceType)
                val dateStr = invoice.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "الآن"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedInvoice = invoice },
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${type.labelAr} • #${invoice.invoiceNumber}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${invoice.partyName} • $dateStr",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            InvoicePaymentPill(paymentStatusCode = invoice.paymentStatus)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${invoice.items.size} أصناف • ${invoice.paymentMethod}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyFormatter.formatFixedOrderAmount(
                                    invoice.totalSar,
                                    invoice.currency,
                                    invoice.exchangeRate
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            InvoicePaymentStatus.entries.forEach { st ->
                                val isCur = invoice.paymentStatus == st.code
                                FilterChip(
                                    selected = isCur,
                                    onClick = { if (!isCur) onUpdateInvoiceStatus(invoice.id, st) },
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

    val invToShow = selectedInvoice
    if (invToShow != null) {
        InvoiceDetailDialog(invoice = invToShow, onDismiss = { selectedInvoice = null })
    }

    if (showCreatePurchase) {
        PurchaseInvoiceDialog(
            suppliers = suppliers.filter { it.active }.ifEmpty { suppliers },
            products = products,
            storeSettings = storeSettings,
            onDismiss = { showCreatePurchase = false },
            onSave = { sup, items, curr, method, status, notes ->
                onCreatePurchaseInvoice(sup, items, curr, method, status, notes)
                showCreatePurchase = false
            }
        )
    }
}

@Composable
private fun SupplierEditorDialog(
    initialSupplier: Supplier? = null,
    onDismiss: () -> Unit,
    onSave: (Supplier) -> Unit
) {
    var name by remember(initialSupplier) { mutableStateOf(initialSupplier?.name.orEmpty()) }
    var company by remember(initialSupplier) { mutableStateOf(initialSupplier?.company.orEmpty()) }
    var phone by remember(initialSupplier) { mutableStateOf(initialSupplier?.phone.orEmpty()) }
    var email by remember(initialSupplier) { mutableStateOf(initialSupplier?.email.orEmpty()) }
    var city by remember(initialSupplier) { mutableStateOf(initialSupplier?.city.orEmpty()) }
    var specialization by remember(initialSupplier) { mutableStateOf(initialSupplier?.categorySpecialization.orEmpty()) }
    var balanceText by remember(initialSupplier) { mutableStateOf((initialSupplier?.balanceSar ?: 0.0).toString()) }
    var notes by remember(initialSupplier) { mutableStateOf(initialSupplier?.notes.orEmpty()) }
    var active by remember(initialSupplier) { mutableStateOf(initialSupplier?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initialSupplier == null) "إضافة مورد جديد" else "تعديل بيانات المورد") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم المورد *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("الشركة / المؤسسة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("البريد الإلكتروني") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("المدينة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = specialization,
                    onValueChange = { specialization = it },
                    label = { Text("التخصص (عطور، ساعات، إلخ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { balanceText = it },
                    label = { Text("الرصيد المستحق (ر.س)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("مورد نشط", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || phone.trim().length < 6 || city.isBlank()) {
                        error = "يرجى إدخال الاسم ورقم الهاتف الصحيح والمدينة"
                        return@Button
                    }
                    onSave(
                        Supplier(
                            id = initialSupplier?.id.orEmpty(),
                            name = name.trim(),
                            company = company.trim(),
                            phone = phone.trim(),
                            email = email.trim(),
                            city = city.trim(),
                            categorySpecialization = specialization.trim(),
                            balanceSar = (balanceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            notes = notes.trim(),
                            active = active
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = ObsidianBlack
                )
            ) {
                Text("حفظ المورد", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PurchaseInvoiceDialog(
    suppliers: List<Supplier>,
    products: List<Product>,
    storeSettings: StoreSettings,
    onDismiss: () -> Unit,
    onSave: (
        supplier: Supplier,
        items: List<OrderLineItem>,
        currency: CurrencyCode,
        paymentMethod: String,
        paymentStatus: InvoicePaymentStatus,
        notes: String
    ) -> Unit
) {
    var selectedSupplier by remember { mutableStateOf(suppliers.firstOrNull()) }
    var selectedProduct by remember { mutableStateOf(products.firstOrNull()) }
    var qtyText by remember { mutableStateOf("5") }
    var unitCostText by remember {
        mutableStateOf(((products.firstOrNull()?.priceSar ?: 100.0) * 0.7).toInt().toString())
    }
    val addedLines = remember { mutableStateListOf<OrderLineItem>() }
    var selectedCurrency by remember { mutableStateOf(CurrencyCode.SAR) }
    var paymentMethod by remember { mutableStateOf("TRANSFER") }
    var paymentStatus by remember { mutableStateOf(InvoicePaymentStatus.PAID) }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val totalSar = addedLines.sumOf { it.unitPriceSar * it.quantity }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("فاتورة مشتريات وتوريد مخزون") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("اختر المورد *", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    suppliers.forEach { sup ->
                        FilterChip(
                            selected = selectedSupplier?.id == sup.id,
                            onClick = { selectedSupplier = sup },
                            label = { Text(sup.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text("إضافة أصناف للفاتورة (سيُضاف للمخزون تلقائياً)", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    products.take(12).forEach { prod ->
                        FilterChip(
                            selected = selectedProduct?.id == prod.id,
                            onClick = {
                                selectedProduct = prod
                                unitCostText = (prod.priceSar * 0.7).toInt().coerceAtLeast(1).toString()
                            },
                            label = { Text(prod.nameAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { c -> c.isDigit() } },
                        label = { Text("الكمية") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitCostText,
                        onValueChange = { unitCostText = it },
                        label = { Text("تكلفة الوحدة (ر.س)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                }

                OutlinedButton(
                    onClick = {
                        val prod = selectedProduct
                        val qty = qtyText.toLongOrNull() ?: 0L
                        val cost = unitCostText.toDoubleOrNull() ?: 0.0
                        if (prod == null || qty <= 0L || cost <= 0.0) {
                            error = "يرجى اختيار منتج وتحديد الكمية والتكلفة"
                        } else {
                            addedLines.add(
                                OrderLineItem(
                                    productId = prod.id,
                                    productNameAr = prod.nameAr,
                                    quantity = qty,
                                    unitPriceSar = cost,
                                    selectedColor = prod.colors.firstOrNull().orEmpty(),
                                    selectedSize = prod.sizes.firstOrNull().orEmpty()
                                )
                            )
                            error = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إدراج الصنف في الفاتورة")
                }

                if (addedLines.isNotEmpty()) {
                    addedLines.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${line.productNameAr} (${line.quantity} × ${line.unitPriceSar} ر.س)",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { addedLines.removeAt(idx) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف الصنف", tint = CrimsonSale)
                            }
                        }
                    }
                    Text(
                        text = "الإجمالي: ${CurrencyFormatter.format(totalSar, selectedCurrency, storeSettings)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text("العملة", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurrencyCode.entries.forEach { code ->
                        FilterChip(
                            selected = selectedCurrency == code,
                            onClick = { selectedCurrency = code },
                            label = { Text(code.symbolAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                Text("حالة السداد", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InvoicePaymentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = paymentStatus == st,
                            onClick = { paymentStatus = st },
                            label = { Text(st.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات الفاتورة") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sup = selectedSupplier
                    if (sup == null || addedLines.isEmpty()) {
                        error = "اختر مورداً وأضف صنفاً واحداً على الأقل"
                        return@Button
                    }
                    onSave(sup, addedLines.toList(), selectedCurrency, paymentMethod, paymentStatus, notes)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = ObsidianBlack
                )
            ) {
                Text("اعتماد الفاتورة", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
