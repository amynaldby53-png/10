package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

enum class CurrencyCode(val code: String, val symbolAr: String, val labelAr: String) {
    SAR("SAR", "ر.س", "ريال سعودي (SAR)"),
    USD("USD", "$", "دولار أمريكي (USD)"),
    YER("YER", "ر.ي", "ريال يمني (YER)");

    companion object {
        fun fromCode(raw: String?): CurrencyCode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: SAR
    }
}

enum class OrderStatus(val code: String, val labelAr: String) {
    PENDING("pending", "قيد الانتظار"),
    CONFIRMED("confirmed", "تم التأكيد"),
    PREPARING("preparing", "قيد التجهيز"),
    SHIPPED("shipped", "تم الشحن"),
    DELIVERED("delivered", "تم التوصيل"),
    CANCELLED("cancelled", "ملغي");

    companion object {
        fun fromCode(raw: String?): OrderStatus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class PaymentMethod(val code: String, val labelAr: String) {
    COD("COD", "الدفع عند الاستلام"),
    ONLINE("ONLINE", "الدفع الإلكتروني");

    companion object {
        fun fromCode(raw: String?): PaymentMethod =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: COD
    }
}

enum class SortOption(val labelAr: String) {
    NEWEST("وصل حديثاً"),
    BEST_SELLING("الأكثر مبيعاً"),
    TRENDING("الأكثر رواجاً"),
    TOP_RATED("الأعلى تقييماً"),
    PRICE_ASC("الأقل سعراً"),
    PRICE_DESC("الأعلى سعراً"),
    DISCOUNT_DESC("الأعلى تخفيضاً"),
    DISCOUNT_ASC("الأقل تخفيضاً")
}

data class ProductFilterState(
    val offersOnly: Boolean = false,
    val inStockOnly: Boolean = false,
    val minPriceSar: Double? = null,
    val maxPriceSar: Double? = null,
    val selectedColor: String? = null,
    val selectedSize: String? = null,
    val categoryId: String? = null
) {
    val activeCount: Int
        get() = listOfNotNull(
            if (offersOnly) 1 else null,
            if (inStockOnly) 1 else null,
            if (minPriceSar != null) 1 else null,
            if (maxPriceSar != null) 1 else null,
            selectedColor,
            selectedSize,
            categoryId
        ).size
}

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val iconKey: String = "general",
    val imageKey: String = "banner_perfumes",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val brand: String = "AMEEN ALDABAI",
    val descriptionAr: String = "",
    val categoryId: String = "",
    val priceSar: Double = 0.0,
    val oldPriceSar: Double? = null,
    val discountPercent: Long = 0L,
    val stock: Long = 0L,
    val rating: Double = 4.8,
    val reviewCount: Long = 0L,
    val soldCount: Long = 0L,
    val colors: List<String> = emptyList(),
    val sizes: List<String> = emptyList(),
    val imageKey: String = "banner_perfumes",
    val imageDataBase64: String? = null,
    val featured: Boolean = false,
    val newArrival: Boolean = false,
    val bestSeller: Boolean = false,
    val trending: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val hasDiscount: Boolean
        get() = discountPercent > 0L || (oldPriceSar != null && oldPriceSar > priceSar)

    val effectiveDiscountPercent: Int
        get() = when {
            discountPercent > 0L -> discountPercent.toInt()
            oldPriceSar != null && oldPriceSar > priceSar && oldPriceSar > 0 ->
                (((oldPriceSar - priceSar) / oldPriceSar) * 100).toInt().coerceIn(1, 95)
            else -> 0
        }
}

@Keep
@IgnoreExtraProperties
data class Banner(
    @DocumentId val id: String = "",
    val titleAr: String = "",
    val subtitleAr: String = "",
    val badgeAr: String = "",
    val categoryId: String = "",
    val imageKey: String = "banner_perfumes",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreSettings(
    @DocumentId val id: String = "config",
    val usdRate: Double = 0.2667,
    val yerRate: Double = 142.0,
    val codEnabled: Boolean = true,
    val onlinePayEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val preferredCurrency: String = "SAR",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Address(
    @DocumentId val id: String = "",
    val label: String = "المنزل",
    val city: String = "",
    val district: String = "",
    val street: String = "",
    val phone: String = "",
    val notes: String = "",
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productNameAr: String = "",
    val imageKey: String = "banner_perfumes",
    val imageDataBase64: String? = null,
    val unitPriceSar: Double = 0.0,
    val oldPriceSar: Double? = null,
    val selectedColor: String = "",
    val selectedSize: String = "",
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Favorite(
    @DocumentId val id: String = "",
    val productId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderLineItem(
    val productId: String = "",
    val productNameAr: String = "",
    val quantity: Long = 1L,
    val unitPriceSar: Double = 0.0,
    val selectedColor: String = "",
    val selectedSize: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "productId" to productId,
        "productNameAr" to productNameAr,
        "quantity" to quantity,
        "unitPriceSar" to unitPriceSar,
        "selectedColor" to selectedColor,
        "selectedSize" to selectedSize
    )
}

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val city: String = "",
    val district: String = "",
    val street: String = "",
    val currency: String = "SAR",
    val exchangeRate: Double = 1.0,
    val subtotalSar: Double = 0.0,
    val discountSar: Double = 0.0,
    val totalSar: Double = 0.0,
    val paymentMethod: String = "COD",
    val status: String = "pending",
    val items: List<OrderLineItem> = emptyList(),
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class InvoiceType(val code: String, val labelAr: String) {
    SALES("SALES", "فاتورة مبيعات"),
    PURCHASE("PURCHASE", "فاتورة مشتريات");

    companion object {
        fun fromCode(raw: String?): InvoiceType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: SALES
    }
}

enum class InvoicePaymentStatus(val code: String, val labelAr: String) {
    PAID("PAID", "مدفوعة"),
    UNPAID("UNPAID", "غير مدفوعة"),
    PARTIAL("PARTIAL", "مدفوعة جزئياً");

    companion object {
        fun fromCode(raw: String?): InvoicePaymentStatus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: UNPAID
    }
}

@Keep
@IgnoreExtraProperties
data class Supplier(
    @DocumentId val id: String = "",
    val name: String = "",
    val company: String = "",
    val phone: String = "",
    val email: String = "",
    val city: String = "",
    val categorySpecialization: String = "",
    val balanceSar: Double = 0.0,
    val notes: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Invoice(
    @DocumentId val id: String = "",
    val invoiceNumber: String = "",
    val invoiceType: String = InvoiceType.SALES.code,
    val orderId: String = "",
    val supplierId: String = "",
    val userId: String = "",
    val partyName: String = "",
    val partyPhone: String = "",
    val currency: String = "SAR",
    val exchangeRate: Double = 1.0,
    val subtotalSar: Double = 0.0,
    val discountSar: Double = 0.0,
    val totalSar: Double = 0.0,
    val paymentMethod: String = "COD",
    val paymentStatus: String = InvoicePaymentStatus.UNPAID.code,
    val items: List<OrderLineItem> = emptyList(),
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object CurrencyFormatter {
    fun convertFromSar(amountSar: Double, currency: CurrencyCode, settings: StoreSettings): Double {
        return when (currency) {
            CurrencyCode.SAR -> amountSar
            CurrencyCode.USD -> amountSar * settings.usdRate
            CurrencyCode.YER -> amountSar * settings.yerRate
        }
    }

    fun exchangeRateFor(currency: CurrencyCode, settings: StoreSettings): Double {
        return when (currency) {
            CurrencyCode.SAR -> 1.0
            CurrencyCode.USD -> settings.usdRate
            CurrencyCode.YER -> settings.yerRate
        }
    }

    fun format(amountSar: Double, currency: CurrencyCode, settings: StoreSettings): String {
        val converted = convertFromSar(amountSar, currency, settings)
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = if (currency == CurrencyCode.USD) 2 else 0
            maximumFractionDigits = if (currency == CurrencyCode.USD) 2 else if (currency == CurrencyCode.YER) 0 else 2
        }
        return "${nf.format(converted)} ${currency.symbolAr}"
    }

    fun formatFixedOrderAmount(amountSar: Double, currencyCode: String, exchangeRate: Double): String {
        val code = CurrencyCode.fromCode(currencyCode)
        val converted = amountSar * (if (exchangeRate > 0.0) exchangeRate else 1.0)
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = if (code == CurrencyCode.USD) 2 else 0
            maximumFractionDigits = if (code == CurrencyCode.USD) 2 else if (code == CurrencyCode.YER) 0 else 2
        }
        return "${nf.format(converted)} ${code.symbolAr}"
    }
}
