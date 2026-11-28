package com.example.data.remote

import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SupportMessageEntity
import com.example.domain.OrderItem
import com.example.domain.ProductUnit
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SupabaseProductDto(
    val id: String,
    val sku: String,
    val name: String,
    @Json(name = "cat") val categorySlug: String,
    val emoji: String = "🛍️",
    val image: String? = null,
    val desc: String = "",
    val units: List<ProductUnit> = emptyList(),
    @Json(name = "max_qty") val maxQty: Int? = null,
    val offer: Boolean = false,
    @Json(name = "old_price") val oldPrice: Double? = null,
    val best: Boolean = false,
    @Json(name = "updated_at") val updatedAt: String = ""
)

@JsonClass(generateAdapter = true)
data class SupabaseOrderDto(
    val id: String,
    val code: String,
    val customer: String,
    val phone: String,
    val address: String,
    val notes: String = "",
    val items: List<OrderItem> = emptyList(),
    val count: Int = 0,
    val subtotal: Double = 0.0,
    val delivery: Double = 0.0,
    val total: Double = 0.0,
    val payment: String = "الدفع عند الاستلام",
    val status: String = "new",
    @Json(name = "placed_at") val placedAt: String = ""
)

@JsonClass(generateAdapter = true)
data class SupabaseSupportDto(
    val id: String,
    val message: String,
    val contact: String = "",
    @Json(name = "created_at") val createdAt: String = ""
)

interface SupabasePostgrestApi {
    @GET("rest/v1/products")
    suspend fun getProducts(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("select") select: String = "*"
    ): Response<List<SupabaseProductDto>>

    @POST("rest/v1/products")
    suspend fun upsertProducts(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal",
        @Body products: List<SupabaseProductDto>
    ): Response<Unit>

    @DELETE("rest/v1/products")
    suspend fun deleteProduct(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    @GET("rest/v1/orders")
    suspend fun getOrders(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "placed_at.desc"
    ): Response<List<SupabaseOrderDto>>

    @POST("rest/v1/orders")
    suspend fun upsertOrders(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal",
        @Body orders: List<SupabaseOrderDto>
    ): Response<Unit>

    @POST("rest/v1/support_messages")
    suspend fun upsertSupportMessage(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal",
        @Body messages: List<SupabaseSupportDto>
    ): Response<Unit>
}

class SupabaseClientProvider {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun create(baseUrl: String): SupabasePostgrestApi {
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabasePostgrestApi::class.java)
    }
}

fun ProductEntity.toSupabaseDto() = SupabaseProductDto(
    id = id,
    sku = sku,
    name = name,
    categorySlug = categorySlug,
    emoji = emoji,
    image = remoteImage ?: image,
    desc = description,
    units = units,
    maxQty = maxQty,
    offer = isOffer,
    oldPrice = oldPrice,
    best = isBestSeller,
    updatedAt = updatedAt
)

fun SupabaseProductDto.toEntity() = ProductEntity(
    id = id,
    sku = sku,
    name = name,
    categorySlug = categorySlug,
    emoji = emoji,
    image = image,
    remoteImage = image?.takeIf { it.startsWith("http") },
    description = desc,
    units = units,
    maxQty = maxQty,
    isOffer = offer,
    oldPrice = oldPrice,
    isBestSeller = best,
    updatedAt = updatedAt
)

fun OrderEntity.toSupabaseDto() = SupabaseOrderDto(
    id = id,
    code = code,
    customer = customerName,
    phone = phone,
    address = address,
    notes = notes,
    items = items,
    count = count,
    subtotal = subtotal,
    delivery = delivery,
    total = total,
    payment = payment,
    status = statusKey,
    placedAt = placedAt
)

fun SupabaseOrderDto.toEntity() = OrderEntity(
    id = id,
    code = code,
    customerName = customer,
    phone = phone,
    address = address,
    notes = notes,
    items = items,
    count = count,
    subtotal = subtotal,
    delivery = delivery,
    total = total,
    payment = payment,
    statusKey = status,
    placedAt = placedAt
)

fun SupportMessageEntity.toSupabaseDto() = SupabaseSupportDto(
    id = id,
    message = message,
    contact = contact,
    createdAt = createdAt
)
