package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.domain.CartItem
import com.example.domain.Order
import com.example.domain.OrderItem
import com.example.domain.OrderStatus
import com.example.domain.Product
import com.example.domain.ProductUnit
import com.example.domain.SavedAddress
import com.example.domain.SupportMessage
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val categorySlug: String,
    val emoji: String,
    val image: String?,
    val remoteImage: String?,
    val description: String,
    val units: List<ProductUnit>,
    val maxQty: Int?,
    val isOffer: Boolean,
    val oldPrice: Double?,
    val isBestSeller: Boolean,
    val updatedAt: String
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val key: String,
    val sku: String,
    val name: String,
    val unitLabel: String,
    val price: Double,
    val qty: Int,
    val emoji: String,
    val image: String?,
    val stock: Int?,
    val maxQty: Int?
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val code: String,
    val customerName: String,
    val phone: String,
    val address: String,
    val notes: String,
    val items: List<OrderItem>,
    val count: Int,
    val subtotal: Double,
    val delivery: Double,
    val total: Double,
    val payment: String,
    val statusKey: String,
    val placedAt: String
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val sku: String
)

@Entity(tableName = "saved_addresses")
data class SavedAddressEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val phone: String,
    val address: String
)

@Entity(tableName = "support_messages")
data class SupportMessageEntity(
    @PrimaryKey val id: String,
    val message: String,
    val contact: String,
    val createdAt: String
)

class StoreTypeConverters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val unitsType = Types.newParameterizedType(List::class.java, ProductUnit::class.java)
    private val unitsAdapter = moshi.adapter<List<ProductUnit>>(unitsType)
    private val orderItemsType = Types.newParameterizedType(List::class.java, OrderItem::class.java)
    private val orderItemsAdapter = moshi.adapter<List<OrderItem>>(orderItemsType)

    @TypeConverter
    fun fromUnits(units: List<ProductUnit>?): String =
        unitsAdapter.toJson(units ?: emptyList())

    @TypeConverter
    fun toUnits(json: String?): List<ProductUnit> =
        if (json.isNullOrBlank()) emptyList() else unitsAdapter.fromJson(json) ?: emptyList()

    @TypeConverter
    fun fromOrderItems(items: List<OrderItem>?): String =
        orderItemsAdapter.toJson(items ?: emptyList())

    @TypeConverter
    fun toOrderItems(json: String?): List<OrderItem> =
        if (json.isNullOrBlank()) emptyList() else orderItemsAdapter.fromJson(json) ?: emptyList()
}

fun ProductEntity.toDomain() = Product(
    id = id,
    sku = sku,
    name = name,
    categorySlug = categorySlug,
    emoji = emoji,
    image = image,
    remoteImage = remoteImage,
    description = description,
    units = units,
    maxQty = maxQty,
    isOffer = isOffer,
    oldPrice = oldPrice,
    isBestSeller = isBestSeller,
    updatedAt = updatedAt
)

fun Product.toEntity() = ProductEntity(
    id = id,
    sku = sku,
    name = name,
    categorySlug = categorySlug,
    emoji = emoji,
    image = image,
    remoteImage = remoteImage,
    description = description,
    units = units,
    maxQty = maxQty,
    isOffer = isOffer,
    oldPrice = oldPrice,
    isBestSeller = isBestSeller,
    updatedAt = updatedAt
)

fun CartItemEntity.toDomain() = CartItem(
    key = key,
    sku = sku,
    name = name,
    unitLabel = unitLabel,
    price = price,
    qty = qty,
    emoji = emoji,
    image = image,
    stock = stock,
    maxQty = maxQty
)

fun CartItem.toEntity() = CartItemEntity(
    key = key,
    sku = sku,
    name = name,
    unitLabel = unitLabel,
    price = price,
    qty = qty,
    emoji = emoji,
    image = image,
    stock = stock,
    maxQty = maxQty
)

fun OrderEntity.toDomain() = Order(
    id = id,
    code = code,
    customerName = customerName,
    phone = phone,
    address = address,
    notes = notes,
    items = items,
    count = count,
    subtotal = subtotal,
    delivery = delivery,
    total = total,
    payment = payment,
    status = OrderStatus.fromKey(statusKey),
    placedAt = placedAt
)

fun Order.toEntity() = OrderEntity(
    id = id,
    code = code,
    customerName = customerName,
    phone = phone,
    address = address,
    notes = notes,
    items = items,
    count = count,
    subtotal = subtotal,
    delivery = delivery,
    total = total,
    payment = payment,
    statusKey = status.key,
    placedAt = placedAt
)

fun SavedAddressEntity.toDomain() = SavedAddress(id = id, name = name, phone = phone, address = address)
fun SavedAddress.toEntity() = SavedAddressEntity(id = id, name = name, phone = phone, address = address)

fun SupportMessageEntity.toDomain() = SupportMessage(id = id, message = message, contact = contact, createdAt = createdAt)
fun SupportMessage.toEntity() = SupportMessageEntity(id = id, message = message, contact = contact, createdAt = createdAt)
