package com.example.data.local

import android.content.Context
import com.example.domain.OrderItem
import com.example.domain.ProductUnit
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class SeedProductJson(
    val id: String,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val name: String,
    val cat: String,
    val emoji: String? = null,
    val sku: String? = null,
    val image: String? = null,
    val remoteImage: String? = null,
    val desc: String? = null,
    val units: List<ProductUnit>? = null,
    val maxQty: Int? = null,
    val offer: Boolean? = null,
    val oldPrice: Double? = null,
    val best: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class SeedOrderJson(
    val id: String,
    val createdAt: String? = null,
    val code: String? = null,
    val customer: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val notes: String? = null,
    val items: List<OrderItem>? = null,
    val count: Int? = null,
    val subtotal: Double? = null,
    val delivery: Double? = null,
    val total: Double? = null,
    val payment: String? = null,
    val status: String? = null,
    val placedAt: String? = null
)

object SeedLoader {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    fun loadProducts(context: Context): List<ProductEntity> {
        return try {
            val json = context.assets.open("products_seed.json").bufferedReader().use { it.readText() }
            val type = Types.newParameterizedType(List::class.java, SeedProductJson::class.java)
            val adapter = moshi.adapter<List<SeedProductJson>>(type)
            val list = adapter.fromJson(json).orEmpty()
            list.map { p ->
                ProductEntity(
                    id = p.id,
                    sku = p.sku ?: p.id,
                    name = p.name,
                    categorySlug = p.cat,
                    emoji = p.emoji ?: "🛍️",
                    image = p.image,
                    remoteImage = p.remoteImage,
                    description = p.desc.orEmpty(),
                    units = p.units.orEmpty(),
                    maxQty = p.maxQty,
                    isOffer = p.offer ?: false,
                    oldPrice = p.oldPrice,
                    isBestSeller = p.best ?: false,
                    updatedAt = p.updatedAt ?: p.createdAt.orEmpty()
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun loadOrders(context: Context): List<OrderEntity> {
        return try {
            val json = context.assets.open("orders_seed.json").bufferedReader().use { it.readText() }
            val type = Types.newParameterizedType(List::class.java, SeedOrderJson::class.java)
            val adapter = moshi.adapter<List<SeedOrderJson>>(type)
            val list = adapter.fromJson(json).orEmpty()
            list.map { o ->
                OrderEntity(
                    id = o.id,
                    code = o.code ?: o.id.takeLast(6).uppercase(),
                    customerName = o.customer.orEmpty(),
                    phone = o.phone.orEmpty(),
                    address = o.address.orEmpty(),
                    notes = o.notes.orEmpty(),
                    items = o.items.orEmpty(),
                    count = o.count ?: o.items.orEmpty().sumOf { it.qty },
                    subtotal = o.subtotal ?: 0.0,
                    delivery = o.delivery ?: 0.0,
                    total = o.total ?: 0.0,
                    payment = o.payment ?: "الدفع عند الاستلام",
                    statusKey = o.status ?: "new",
                    placedAt = o.placedAt ?: o.createdAt.orEmpty()
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
