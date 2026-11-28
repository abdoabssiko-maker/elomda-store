package com.example.domain

import androidx.compose.runtime.Immutable
import com.squareup.moshi.JsonClass

@Immutable
@JsonClass(generateAdapter = true)
data class ProductUnit(
    val label: String,
    val price: Double,
    val stock: Int? = null
)

@Immutable
data class Product(
    val id: String,
    val sku: String,
    val name: String,
    val categorySlug: String,
    val emoji: String = "🛍️",
    val image: String? = null,
    val remoteImage: String? = null,
    val description: String = "",
    val units: List<ProductUnit> = emptyList(),
    val maxQty: Int? = null,
    val isOffer: Boolean = false,
    val oldPrice: Double? = null,
    val isBestSeller: Boolean = false,
    val updatedAt: String = ""
)

@Immutable
data class CartItem(
    val key: String,
    val sku: String,
    val name: String,
    val unitLabel: String,
    val price: Double,
    val qty: Int,
    val emoji: String = "🛍️",
    val image: String? = null,
    val stock: Int? = null,
    val maxQty: Int? = null
)

@Immutable
@JsonClass(generateAdapter = true)
data class OrderItem(
    val key: String,
    val sku: String,
    val name: String,
    val unitLabel: String,
    val price: Double,
    val qty: Int,
    val emoji: String = "🛍️",
    val categorySlug: String = ""
)

enum class OrderStatus(val key: String, val label: String) {
    NEW("new", "جديد"),
    CONFIRMED("confirmed", "مؤكد"),
    DELIVERED("delivered", "تم التوصيل"),
    CANCELLED("cancelled", "ملغي");

    companion object {
        fun fromKey(key: String?): OrderStatus =
            entries.firstOrNull { it.key == key } ?: NEW
    }
}

@Immutable
data class Order(
    val id: String,
    val code: String,
    val customerName: String,
    val phone: String,
    val address: String,
    val notes: String = "",
    val items: List<OrderItem>,
    val count: Int,
    val subtotal: Double,
    val delivery: Double,
    val total: Double,
    val payment: String = "الدفع عند الاستلام",
    val status: OrderStatus = OrderStatus.NEW,
    val placedAt: String
)

@Immutable
data class SavedAddress(
    val id: Long,
    val name: String,
    val phone: String,
    val address: String
)

@Immutable
data class SupportMessage(
    val id: String,
    val message: String,
    val contact: String,
    val createdAt: String
)

@Immutable
data class ProductGroup(
    val key: String,
    val items: List<Product>
)
