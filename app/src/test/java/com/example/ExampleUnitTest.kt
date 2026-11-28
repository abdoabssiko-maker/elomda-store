package com.example

import com.example.data.local.SeedOrderJson
import com.example.data.local.SeedProductJson
import com.example.domain.Order
import com.example.domain.OrderItem
import com.example.domain.Product
import com.example.domain.ProductUnit
import com.example.domain.StoreConstants
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @Test
    fun `seeded products and orders json parse cleanly`() {
        val prodFile = File("src/main/assets/products_seed.json")
        val orderFile = File("src/main/assets/orders_seed.json")
        assertTrue(prodFile.exists())
        assertTrue(orderFile.exists())

        val prodType = Types.newParameterizedType(List::class.java, SeedProductJson::class.java)
        val products = moshi.adapter<List<SeedProductJson>>(prodType).fromJson(prodFile.readText()).orEmpty()
        assertEquals(140, products.size)
        assertTrue(products.all { it.name.isNotBlank() && !it.units.isNullOrEmpty() })

        val orderType = Types.newParameterizedType(List::class.java, SeedOrderJson::class.java)
        val orders = moshi.adapter<List<SeedOrderJson>>(orderType).fromJson(orderFile.readText()).orEmpty()
        assertEquals(1, orders.size)
        assertEquals("OM484816", orders.first().code)
    }

    @Test
    fun `delivery fee and quantity limit logic are accurate`() {
        assertEquals(25.0, StoreConstants.deliveryFor(2200.0), 0.01)
        assertEquals(0.0, StoreConstants.deliveryFor(3000.0), 0.01)

        val product = Product(
            id = "p1",
            sku = "SKU1",
            name = "زيت حلوة",
            categorySlug = "oils",
            units = listOf(
                ProductUnit("زجاجة", 65.0, stock = 10),
                ProductUnit("كرتونة", 750.0, stock = 3)
            ),
            maxQty = 5
        )
        assertEquals(5, StoreConstants.limitFor(product, "زجاجة"))
        assertEquals(3, StoreConstants.limitFor(product, "كرتونة"))
    }

    @Test
    fun `whatsapp order summary includes tracking code and items`() {
        val order = Order(
            id = "1",
            code = "OM123456",
            customerName = "أحمد محمد",
            phone = "01000000000",
            address = "القاهرة",
            items = listOf(
                OrderItem(
                    key = "SKU1::كرتونة",
                    sku = "SKU1",
                    name = "زيت حلوة",
                    unitLabel = "كرتونة",
                    price = 750.0,
                    qty = 3
                )
            ),
            count = 3,
            subtotal = 2250.0,
            delivery = 25.0,
            total = 2275.0,
            placedAt = "2026-01-01T10:00:00.000Z"
        )
        val text = StoreConstants.buildWhatsAppOrderMessage(order)
        assertTrue(text.contains("OM123456"))
        assertTrue(text.contains("زيت حلوة"))
        assertTrue(text.contains("2,275 ج.م"))
    }
}
