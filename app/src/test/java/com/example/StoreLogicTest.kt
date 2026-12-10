package com.example

import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Invoice
import com.example.data.model.InvoicePaymentStatus
import com.example.data.model.InvoiceType
import com.example.data.model.OrderLineItem
import com.example.data.model.Product
import com.example.data.model.ProductFilterState
import com.example.data.model.SortOption
import com.example.data.model.StoreSettings
import com.example.data.model.Supplier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreLogicTest {

    @Test
    fun currencyConversion_matchesConfiguredRates() {
        val settings = StoreSettings(usdRate = 0.25, yerRate = 140.0)
        assertEquals(100.0, CurrencyFormatter.convertFromSar(100.0, CurrencyCode.SAR, settings), 0.001)
        assertEquals(25.0, CurrencyFormatter.convertFromSar(100.0, CurrencyCode.USD, settings), 0.001)
        assertEquals(14000.0, CurrencyFormatter.convertFromSar(100.0, CurrencyCode.YER, settings), 0.001)
    }

    @Test
    fun productDiscountCalculation_computesExpectedPercent() {
        val product = Product(
            id = "p1",
            nameAr = "عود ملكي",
            priceSar = 300.0,
            oldPriceSar = 400.0,
            discountPercent = 0L
        )
        assertTrue(product.hasDiscount)
        assertEquals(25, product.effectiveDiscountPercent)
    }

    @Test
    fun productFilterAndSort_filtersByStockDiscountColorAndPrice() {
        val products = listOf(
            Product(id = "1", nameAr = "عطر A", priceSar = 200.0, discountPercent = 20, stock = 5, colors = listOf("ذهبي")),
            Product(id = "2", nameAr = "عطر B", priceSar = 500.0, discountPercent = 10, stock = 0, colors = listOf("ذهبي")),
            Product(id = "3", nameAr = "ساعة C", priceSar = 350.0, discountPercent = 30, stock = 8, colors = listOf("أسود"))
        )
        val filter = ProductFilterState(
            offersOnly = true,
            inStockOnly = true,
            minPriceSar = 150.0,
            maxPriceSar = 400.0,
            selectedColor = "ذهبي"
        )
        val matched = products.filter { p ->
            (!filter.offersOnly || p.hasDiscount) &&
                (!filter.inStockOnly || p.stock > 0L) &&
                (filter.minPriceSar == null || p.priceSar >= filter.minPriceSar) &&
                (filter.maxPriceSar == null || p.priceSar <= filter.maxPriceSar) &&
                (filter.selectedColor == null || p.colors.contains(filter.selectedColor))
        }
        assertEquals(1, matched.size)
        assertEquals("1", matched.first().id)

        val sortedByDiscount = products.sortedByDescending { it.effectiveDiscountPercent }
        assertEquals(listOf("3", "1", "2"), sortedByDiscount.map { it.id })
        assertEquals("الأعلى تخفيضاً", SortOption.DISCOUNT_DESC.labelAr)
    }

    @Test
    fun invoiceAndSupplierModels_mapEnumsAndFixedRatesCorrectly() {
        assertEquals(InvoiceType.SALES, InvoiceType.fromCode("SALES"))
        assertEquals(InvoiceType.PURCHASE, InvoiceType.fromCode("PURCHASE"))
        assertEquals("فاتورة مبيعات", InvoiceType.SALES.labelAr)
        assertEquals("فاتورة مشتريات", InvoiceType.PURCHASE.labelAr)

        assertEquals(InvoicePaymentStatus.PAID, InvoicePaymentStatus.fromCode("PAID"))
        assertEquals(InvoicePaymentStatus.UNPAID, InvoicePaymentStatus.fromCode("UNPAID"))
        assertEquals(InvoicePaymentStatus.PARTIAL, InvoicePaymentStatus.fromCode("PARTIAL"))

        val supplier = Supplier(id = "sup-1", name = "مؤسسة العود", balanceSar = 1200.0, city = "صنعاء")
        assertEquals("مؤسسة العود", supplier.name)

        val lineItems = listOf(
            OrderLineItem(productId = "p1", productNameAr = "عطر أمين الدبعي", quantity = 2L, unitPriceSar = 150.0)
        )
        val invoice = Invoice(
            id = "inv-1",
            invoiceNumber = "INV-1001",
            invoiceType = InvoiceType.SALES.code,
            partyName = "أحمد",
            items = lineItems,
            subtotalSar = 300.0,
            totalSar = 300.0,
            currency = "YER",
            exchangeRate = 142.0,
            paymentStatus = InvoicePaymentStatus.UNPAID.code
        )
        val formattedYer = CurrencyFormatter.formatFixedOrderAmount(
            invoice.totalSar,
            invoice.currency,
            invoice.exchangeRate
        )
        assertEquals("42,600 ر.ي", formattedYer)
    }
}
