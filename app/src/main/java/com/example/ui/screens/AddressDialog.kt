package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Address
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGoldContainer

@Composable
fun AddressEditorDialog(
    initialAddress: Address? = null,
    defaultPhone: String = "",
    onDismiss: () -> Unit,
    onSave: (Address) -> Unit
) {
    var label by remember(initialAddress) { mutableStateOf(initialAddress?.label ?: "المنزل") }
    var city by remember(initialAddress) { mutableStateOf(initialAddress?.city ?: "") }
    var district by remember(initialAddress) { mutableStateOf(initialAddress?.district ?: "") }
    var street by remember(initialAddress) { mutableStateOf(initialAddress?.street ?: "") }
    var phone by remember(initialAddress) { mutableStateOf(initialAddress?.phone?.ifBlank { defaultPhone } ?: defaultPhone) }
    var notes by remember(initialAddress) { mutableStateOf(initialAddress?.notes ?: "") }
    var isDefault by remember(initialAddress) { mutableStateOf(initialAddress?.defaultAddress ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initialAddress == null) "إضافة عنوان جديد" else "تعديل العنوان",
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
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("اسم العنوان (المنزل، العمل...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("addr_label_input")
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("المدينة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("addr_city_input")
                )
                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text("المنطقة / الحي *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("addr_district_input")
                )
                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text("الشارع ورقم المبنى *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("addr_street_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف للتوصيل *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("addr_phone_input")
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات إضافية (اختياري)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تعيين كعنوان افتراضي", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isDefault, onCheckedChange = { isDefault = it })
                }

                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (city.isBlank() || district.isBlank() || street.isBlank()) {
                        error = "يرجى تعبئة المدينة والمنطقة والشارع"
                        return@Button
                    }
                    if (phone.trim().length < 6) {
                        error = "يرجى إدخال رقم هاتف صحيح"
                        return@Button
                    }
                    onSave(
                        Address(
                            id = initialAddress?.id.orEmpty(),
                            label = label.ifBlank { "المنزل" },
                            city = city,
                            district = district,
                            street = street,
                            phone = phone,
                            notes = notes,
                            defaultAddress = isDefault
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("save_address_btn")
            ) {
                Text("حفظ العنوان", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressPickerBottomSheet(
    addresses: List<Address>,
    selectedAddressId: String?,
    onSelect: (Address) -> Unit,
    onAddNew: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("اختر عنوان التوصيل", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onAddNew) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("عنوان جديد", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }

            if (addresses.isEmpty()) {
                Text(
                    text = "لا توجد عناوين محفوظة بعد. أضف عنوانك الأول لتوصيل أسرع.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                addresses.forEach { addr ->
                    val isSelected = addr.id == selectedAddressId || (selectedAddressId == null && addr.defaultAddress)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) ChampagneGold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(addr)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "${addr.label}${if (addr.defaultAddress) " (افتراضي)" else ""}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${addr.city} - ${addr.district} - ${addr.street}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = addr.phone,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "مختار",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
