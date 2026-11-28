package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.CartItemEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.SavedAddressEntity
import com.example.data.local.SeedLoader
import com.example.data.local.StoreIntegrationSettings
import com.example.data.local.SupportMessageEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.remote.SupabaseClientProvider
import com.example.data.remote.toEntity
import com.example.data.remote.toSupabaseDto
import com.example.domain.CartItem
import com.example.domain.Order
import com.example.domain.OrderItem
import com.example.domain.OrderStatus
import com.example.domain.Product
import com.example.domain.SavedAddress
import com.example.domain.StoreConstants
import com.example.domain.SupportMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

sealed class SyncResult {
    data class Success(val message: String) : SyncResult()
    data class Error(val message: String) : SyncResult()
}

class StoreRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val prefs: PreferencesStore
) {
    private val supabaseProvider = SupabaseClientProvider()

    val productsFlow: Flow<List<Product>> = db.productDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val cartFlow: Flow<List<CartItem>> = db.cartDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val favoritesFlow: Flow<Set<String>> = db.favoriteDao().observeSkus().map { it.toSet() }

    val ordersFlow: Flow<List<Order>> = db.orderDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val addressesFlow: Flow<List<SavedAddress>> = db.addressDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val supportMessagesFlow: Flow<List<SupportMessage>> = db.supportDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val integrationSettingsFlow: Flow<StoreIntegrationSettings> = prefs.settingsFlow

    fun observeProductBySku(sku: String): Flow<Product?> =
        db.productDao().observeBySku(sku).map { it?.toDomain() }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (db.productDao().count() == 0) {
            val seedProducts = SeedLoader.loadProducts(context)
            if (seedProducts.isNotEmpty()) {
                db.productDao().upsertAll(seedProducts)
            }
        }
        if (db.orderDao().count() == 0) {
            val seedOrders = SeedLoader.loadOrders(context)
            if (seedOrders.isNotEmpty()) {
                db.orderDao().upsertAll(seedOrders)
            }
        }
    }

    suspend fun addToCart(product: Product, unitLabel: String, qtyToAdd: Int = 1) {
        val units = StoreConstants.productUnits(product)
        val unit = units.firstOrNull { it.label == unitLabel } ?: units.first()
        val key = "${product.sku}::${unit.label}"
        val limit = StoreConstants.limitFor(product, unit.label)
        if (limit != null && limit <= 0) return

        val existing = db.cartDao().getByKey(key)
        val rawQty = (existing?.qty ?: 0) + qtyToAdd
        val finalQty = if (limit != null) rawQty.coerceIn(1, limit) else rawQty.coerceAtLeast(1)

        db.cartDao().upsert(
            CartItemEntity(
                key = key,
                sku = product.sku,
                name = product.name,
                unitLabel = unit.label,
                price = unit.price,
                qty = finalQty,
                emoji = product.emoji,
                image = product.image,
                stock = unit.stock,
                maxQty = product.maxQty
            )
        )
    }

    suspend fun updateCartQty(key: String, newQty: Int, cap: Int?) {
        if (newQty <= 0) {
            db.cartDao().deleteByKey(key)
            return
        }
        val existing = db.cartDao().getByKey(key) ?: return
        val clamped = if (cap != null && cap > 0) newQty.coerceAtMost(cap) else newQty
        db.cartDao().upsert(existing.copy(qty = clamped))
    }

    suspend fun removeCartItem(key: String) {
        db.cartDao().deleteByKey(key)
    }

    suspend fun clearCart() {
        db.cartDao().clear()
    }

    suspend fun toggleFavorite(sku: String) {
        if (db.favoriteDao().exists(sku)) {
            db.favoriteDao().remove(sku)
        } else {
            db.favoriteDao().add(FavoriteEntity(sku))
        }
    }

    suspend fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        notes: String,
        rememberAddress: Boolean,
        orderItems: List<OrderItem>,
        subtotal: Double,
        delivery: Double,
        total: Double
    ): Order {
        val now = StoreConstants.nowIso()
        val code = "OM" + (System.currentTimeMillis() % 1_000_000L).toString().padStart(6, '0')
        val order = Order(
            id = UUID.randomUUID().toString(),
            code = code,
            customerName = customerName.trim(),
            phone = phone.trim(),
            address = address.trim(),
            notes = notes.trim(),
            items = orderItems,
            count = orderItems.sumOf { it.qty },
            subtotal = subtotal,
            delivery = delivery,
            total = total,
            payment = "الدفع عند الاستلام",
            status = OrderStatus.NEW,
            placedAt = now
        )
        db.orderDao().upsert(order.toEntity())

        if (rememberAddress) {
            db.addressDao().upsert(
                SavedAddressEntity(
                    id = System.currentTimeMillis(),
                    name = customerName.trim(),
                    phone = phone.trim(),
                    address = address.trim()
                )
            )
        }
        db.cartDao().clear()

        // Best-effort push to Supabase if configured
        pushOrderIfConfigured(order)
        return order
    }

    suspend fun deleteAddress(id: Long) {
        db.addressDao().deleteById(id)
    }

    suspend fun sendSupportMessage(message: String, contact: String) {
        val entity = SupportMessageEntity(
            id = UUID.randomUUID().toString(),
            message = message.trim(),
            contact = contact.trim(),
            createdAt = StoreConstants.nowIso()
        )
        db.supportDao().insert(entity)
        try {
            val settings = prefs.settingsFlow.first()
            if (settings.isSupabaseConfigured) {
                val api = supabaseProvider.create(settings.supabaseUrl)
                api.upsertSupportMessage(
                    apiKey = settings.supabaseAnonKey,
                    auth = "Bearer ${settings.supabaseAnonKey}",
                    messages = listOf(entity.toSupabaseDto())
                )
            }
        } catch (_: Exception) {
            // Kept locally; will remain available offline
        }
    }

    suspend fun saveProduct(product: Product) {
        val entity = product.copy(updatedAt = StoreConstants.nowIso()).toEntity()
        db.productDao().upsert(entity)
        try {
            val settings = prefs.settingsFlow.first()
            if (settings.isSupabaseConfigured) {
                val api = supabaseProvider.create(settings.supabaseUrl)
                api.upsertProducts(
                    apiKey = settings.supabaseAnonKey,
                    auth = "Bearer ${settings.supabaseAnonKey}",
                    products = listOf(entity.toSupabaseDto())
                )
            }
        } catch (_: Exception) {
            // Saved locally
        }
    }

    suspend fun deleteProduct(id: String) {
        db.productDao().deleteById(id)
        try {
            val settings = prefs.settingsFlow.first()
            if (settings.isSupabaseConfigured) {
                val api = supabaseProvider.create(settings.supabaseUrl)
                api.deleteProduct(
                    apiKey = settings.supabaseAnonKey,
                    auth = "Bearer ${settings.supabaseAnonKey}",
                    idFilter = "eq.$id"
                )
            }
        } catch (_: Exception) {
            // Deleted locally
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        db.orderDao().updateStatus(orderId, status.key)
        try {
            val settings = prefs.settingsFlow.first()
            if (settings.isSupabaseConfigured) {
                val updated = db.orderDao().getAllOnce().firstOrNull { it.id == orderId }
                if (updated != null) {
                    val api = supabaseProvider.create(settings.supabaseUrl)
                    api.upsertOrders(
                        apiKey = settings.supabaseAnonKey,
                        auth = "Bearer ${settings.supabaseAnonKey}",
                        orders = listOf(updated.toSupabaseDto())
                    )
                }
            }
        } catch (_: Exception) {
            // Updated locally
        }
    }

    suspend fun copyPickedImageToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "product_images").apply { mkdirs() }
            val dest = File(dir, "omda_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            dest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun verifyOwnerPin(pin: String): Boolean = prefs.verifyPin(pin)

    suspend fun changeOwnerPin(newPin: String) = prefs.updatePin(newPin)

    suspend fun saveIntegrationSettings(
        supabaseUrl: String,
        supabaseAnonKey: String,
        whatsappNumber: String
    ) = prefs.saveIntegrationSettings(supabaseUrl, supabaseAnonKey, whatsappNumber)

    suspend fun syncWithSupabase(): SyncResult = withContext(Dispatchers.IO) {
        val settings = prefs.settingsFlow.first()
        if (!settings.isSupabaseConfigured) {
            return@withContext SyncResult.Error("أدخل رابط ومفتاح Supabase أولًا لتفعيل المزامنة")
        }
        return@withContext try {
            val api = supabaseProvider.create(settings.supabaseUrl)
            val bearer = "Bearer ${settings.supabaseAnonKey}"

            // Push local products & orders
            val localProducts = db.productDao().getAllOnce()
            if (localProducts.isNotEmpty()) {
                api.upsertProducts(
                    apiKey = settings.supabaseAnonKey,
                    auth = bearer,
                    products = localProducts.map { it.toSupabaseDto() }
                )
            }
            val localOrders = db.orderDao().getAllOnce()
            if (localOrders.isNotEmpty()) {
                api.upsertOrders(
                    apiKey = settings.supabaseAnonKey,
                    auth = bearer,
                    orders = localOrders.map { it.toSupabaseDto() }
                )
            }

            // Pull remote updates
            val remoteProdResp = api.getProducts(apiKey = settings.supabaseAnonKey, auth = bearer)
            if (remoteProdResp.isSuccessful) {
                val remoteProducts = remoteProdResp.body().orEmpty().map { dto ->
                    val existingLocal = localProducts.firstOrNull { it.id == dto.id }
                    val entity = dto.toEntity()
                    if (existingLocal?.image?.startsWith("images/") == true &&
                        (entity.image == null || entity.image == existingLocal.remoteImage)
                    ) {
                        entity.copy(image = existingLocal.image)
                    } else {
                        entity
                    }
                }
                if (remoteProducts.isNotEmpty()) {
                    db.productDao().upsertAll(remoteProducts)
                }
            }

            val remoteOrderResp = api.getOrders(apiKey = settings.supabaseAnonKey, auth = bearer)
            if (remoteOrderResp.isSuccessful) {
                val remoteOrders = remoteOrderResp.body().orEmpty().map { it.toEntity() }
                if (remoteOrders.isNotEmpty()) {
                    db.orderDao().upsertAll(remoteOrders)
                }
            }

            if (remoteProdResp.isSuccessful || remoteOrderResp.isSuccessful) {
                prefs.setLastSync(StoreConstants.nowIso())
                SyncResult.Success("تمت المزامنة مع Supabase بنجاح")
            } else {
                SyncResult.Error("تعذر الاتصال بـ Supabase (كود ${remoteProdResp.code()})")
            }
        } catch (e: Exception) {
            SyncResult.Error("خطأ في المزامنة: ${e.localizedMessage ?: "تحقق من الاتصال"}")
        }
    }

    private suspend fun pushOrderIfConfigured(order: Order) {
        try {
            val settings = prefs.settingsFlow.first()
            if (settings.isSupabaseConfigured) {
                val api = supabaseProvider.create(settings.supabaseUrl)
                api.upsertOrders(
                    apiKey = settings.supabaseAnonKey,
                    auth = "Bearer ${settings.supabaseAnonKey}",
                    orders = listOf(order.toEntity().toSupabaseDto())
                )
            }
        } catch (_: Exception) {
            // Order is safely persisted in Room
        }
    }
}
