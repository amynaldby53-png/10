package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Invoice
import com.example.data.model.InvoicePaymentStatus
import com.example.data.model.InvoiceType
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun InvoicePaymentPill(paymentStatusCode: String, modifier: Modifier = Modifier) {
    val status = InvoicePaymentStatus.fromCode(paymentStatusCode)
    val (bg, fg) = when (status) {
        InvoicePaymentStatus.PAID -> EmeraldSoft to EmeraldSuccess
        InvoicePaymentStatus.UNPAID -> CrimsonSoft to CrimsonSale
        InvoicePaymentStatus.PARTIAL -> Color(0xFF332610) to AmberWarning
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = status.labelAr,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun InvoiceDetailDialog(
    invoice: Invoice,
    onDismiss: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US) }
    val dateStr = invoice.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "الآن"
    val invType = InvoiceType.fromCode(invoice.invoiceType)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = invType.labelAr,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "#${invoice.invoiceNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                InvoicePaymentPill(paymentStatusCode = invoice.paymentStatus)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "أمين الدبعي – AMEEN ALDABAI",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (invType == InvoiceType.SALES) "العميل: ${invoice.partyName}" else "المورد: ${invoice.partyName}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (invoice.partyPhone.isNotBlank()) {
                            Text(
                                text = "الهاتف: ${invoice.partyPhone}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "التاريخ: $dateStr • الدفع: ${invoice.paymentMethod}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text("تفاصيل الأصناف", style = MaterialTheme.typography.titleSmall)
                invoice.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.productNameAr} × ${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val variant = listOfNotNull(
                                item.selectedColor.takeIf { it.isNotBlank() },
                                item.selectedSize.takeIf { it.isNotBlank() }
                            ).joinToString(" • ")
                            if (variant.isNotBlank()) {
                                Text(
                                    text = variant,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = CurrencyFormatter.formatFixedOrderAmount(
                                item.unitPriceSar * item.quantity,
                                invoice.currency,
                                invoice.exchangeRate
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("المجموع الفرعي", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        CurrencyFormatter.formatFixedOrderAmount(
                            invoice.subtotalSar,
                            invoice.currency,
                            invoice.exchangeRate
                        )
                    )
                }
                if (invoice.discountSar > 0.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("الخصم", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "- ${
                                CurrencyFormatter.formatFixedOrderAmount(
                                    invoice.discountSar,
                                    invoice.currency,
                                    invoice.exchangeRate
                                )
                            }",
                            color = EmeraldSuccess
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("الإجمالي النهائي", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = CurrencyFormatter.formatFixedOrderAmount(
                            invoice.totalSar,
                            invoice.currency,
                            invoice.exchangeRate
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGold
                    )
                }

                if (invoice.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "ملاحظات: ${invoice.notes}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = ObsidianBlack
                )
            ) {
                Text("إغلاق", fontWeight = FontWeight.Bold)
            }
        }
    )
}
