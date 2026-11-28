package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PreferencesStore
import com.example.data.local.SeedLoader
import com.example.domain.Product
import com.example.domain.ProductUnit
import com.example.domain.StoreConstants
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches localized Arabic branding`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("عبدالسلام العمدة", appName)
    }

    @Test
    fun `seed loader parses all 140 products and historical order`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val products = SeedLoader.loadProducts(context)
        val orders = SeedLoader.loadOrders(context)

        assertEquals(140, products.size)
        assertTrue(products.all { it.name.isNotBlank() && it.units.isNotEmpty() })
        assertEquals(1, orders.size)
        assertEquals("OM484816", orders.first().code)
    }

    @Test
    fun `store constants delivery and quantity cap logic`() {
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
    fun `preferences store verifies default PIN and updates PIN`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = PreferencesStore(context)
        assertTrue(prefs.verifyPin("1234"))
        assertFalse(prefs.verifyPin("9999"))
        prefs.updatePin("5678")
        assertTrue(prefs.verifyPin("5678"))
        assertFalse(prefs.verifyPin("1234"))
    }
}
