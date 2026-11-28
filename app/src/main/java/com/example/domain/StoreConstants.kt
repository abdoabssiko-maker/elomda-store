package com.example.domain

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

@Immutable
data class StoreCategory(
    val slug: String,
    val name: String,
    val emoji: String,
    val tintStart: Color,
    val tintEnd: Color,
    val ringColor: Color,
    val accentColor: Color,
    val image: String? = null
) {
    val shortName: String
        get() = name.split(" و").firstOrNull() ?: name
}

object StoreConstants {
    const val CURRENCY = "ج.م"
    const val DELIVERY_FEE = 25.0
    const val FREE_DELIVERY_OVER = 3000.0
    const val MIN_ORDER = 2000.0
    const val LOW_STOCK = 5

    private const val IMG_BASE =
        "https://api.whacka.app/storage/v1/object/public/app-images/3c1da487-70a2-4232-a450-9a3d2552eff6/"

    val CATEGORIES = listOf(
        StoreCategory(
            slug = "oils",
            name = "زيوت وسمن",
            emoji = "🫗",
            tintStart = Color(0xFFFFFBEB),
            tintEnd = Color(0xFFFEF3C7),
            ringColor = Color(0x99FDE68A),
            accentColor = Color(0xFFB45309),
            image = "${IMG_BASE}8d0c033b-664e-41f6-8078-84d7869882d3.jpg"
        ),
        StoreCategory(
            slug = "drinks",
            name = "مشروبات غازية وعصائر",
            emoji = "🥤",
            tintStart = Color(0xFFFFF7ED),
            tintEnd = Color(0xFFFFEDD5),
            ringColor = Color(0x99FED7AA),
            accentColor = Color(0xFFEA580C),
            image = "${IMG_BASE}d0e5fae1-867f-4fae-acdd-bc9b4a15853d.jpg"
        ),
        StoreCategory(
            slug = "staples",
            name = "سكر ودقيق وأرز",
            emoji = "🍚",
            tintStart = Color(0xFFFAFAF9),
            tintEnd = Color(0xFFE7E5E4),
            ringColor = Color(0x99E7E5E4),
            accentColor = Color(0xFF57534E),
            image = "${IMG_BASE}9eff5bfb-1518-47ad-ac34-1866657f31ad.jpg"
        ),
        StoreCategory(
            slug = "pasta",
            name = "مكرونة وشعرية",
            emoji = "🍝",
            tintStart = Color(0xFFFEFCE8),
            tintEnd = Color(0xFFFEF9C3),
            ringColor = Color(0x99FEF08A),
            accentColor = Color(0xFFA16207),
            image = "${IMG_BASE}abc69d92-12f9-46d9-a898-dc7d720c86f0.jpg"
        ),
        StoreCategory(
            slug = "noodles",
            name = "نودلز",
            emoji = "🍜",
            tintStart = Color(0xFFF7FEE7),
            tintEnd = Color(0xFFECFCCB),
            ringColor = Color(0x99D9F99D),
            accentColor = Color(0xFF4D7C0F),
            image = "${IMG_BASE}9cd7286d-f71f-4c30-8357-ba77179df7b4.jpg"
        ),
        StoreCategory(
            slug = "sauces",
            name = "صلصة وكاتشب ومايونيز",
            emoji = "🍅",
            tintStart = Color(0xFFFEF2F2),
            tintEnd = Color(0xFFFEE2E2),
            ringColor = Color(0x99FECACA),
            accentColor = Color(0xFFDC2626),
            image = "${IMG_BASE}f5950991-d87f-4ee9-9c98-c20758680b2c.jpg"
        ),
        StoreCategory(
            slug = "broth",
            name = "مرقة وخلطات",
            emoji = "🥣",
            tintStart = Color(0xFFF0FDFA),
            tintEnd = Color(0xFFCCFBF1),
            ringColor = Color(0x9999F6E4),
            accentColor = Color(0xFF0F766E),
            image = "${IMG_BASE}e209a68c-5320-4de7-956c-fa0598c6b20e.jpg"
        ),
        StoreCategory(
            slug = "hot",
            name = "شاي وبن ومشروبات ساخنة",
            emoji = "☕",
            tintStart = Color(0xFFECFDF5),
            tintEnd = Color(0xFFD1FAE5),
            ringColor = Color(0x99A7F3D0),
            accentColor = Color(0xFF047857),
            image = "${IMG_BASE}a7c8366c-746c-44d3-9a8f-024b26efcd38.jpg"
        ),
        StoreCategory(
            slug = "chips",
            name = "شيبسي وسناكس",
            emoji = "🍟",
            tintStart = Color(0xFFFEFCE8),
            tintEnd = Color(0xFFFFEDD5),
            ringColor = Color(0x99FED7AA),
            accentColor = Color(0xFFEA580C),
            image = "${IMG_BASE}bf0b1ace-7842-4fe8-be41-d53016da5e32.jpg"
        ),
        StoreCategory(
            slug = "snacks",
            name = "بسكويت وشوكولاتة",
            emoji = "🍫",
            tintStart = Color(0xFFFFF1F2),
            tintEnd = Color(0xFFFFE4E6),
            ringColor = Color(0x99FECDD3),
            accentColor = Color(0xFFE11D48),
            image = "images/26c9dffb-29dd-4930-a1b8-db099fa5d782_e4c4e5e6.jpg"
        ),
        StoreCategory(
            slug = "cleaning",
            name = "منظفات وورقيات",
            emoji = "🧺",
            tintStart = Color(0xFFF0F9FF),
            tintEnd = Color(0xFFE0F2FE),
            ringColor = Color(0x99BAE6FD),
            accentColor = Color(0xFF0284C7),
            image = "${IMG_BASE}9bfdbb3f-a412-44e4-88c6-516d88d16808.jpg"
        ),
        StoreCategory(
            slug = "dairy",
            name = "ألبان وأجبان",
            emoji = "🧀",
            tintStart = Color(0xFFEEF2FF),
            tintEnd = Color(0xFFE0E7FF),
            ringColor = Color(0x99C7D2FE),
            accentColor = Color(0xFF4F46E5),
            image = "images/c292c16d-e7cb-4f7a-8f7e-53e56013d14e_20a9ecfd.jpg"
        )
    )

    val SEARCH_SUGGESTIONS = listOf("زيت", "أرز", "سكر", "مكرونة", "شاي", "مناديل", "جبنة", "مياه")

    fun catBySlug(slug: String): StoreCategory =
        CATEGORIES.firstOrNull { it.slug == slug } ?: StoreCategory(
            slug = slug,
            name = slug,
            emoji = "🛍️",
            tintStart = Color(0xFFFAFAF9),
            tintEnd = Color(0xFFF5F5F4),
            ringColor = Color(0xFFE7E5E4),
            accentColor = Color(0xFF78716C)
        )

    fun money(amount: Double?): String {
        val v = amount ?: 0.0
        val fmt = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
        return "${fmt.format(v)} $CURRENCY"
    }

    fun productUnits(p: Product): List<ProductUnit> =
        p.units.ifEmpty { listOf(ProductUnit(label = "قطعة", price = 0.0)) }

    fun basePrice(p: Product): Double =
        productUnits(p).minOfOrNull { it.price } ?: 0.0

    fun deliveryFor(subtotal: Double): Double =
        if (subtotal >= FREE_DELIVERY_OVER || subtotal <= 0.0) 0.0 else DELIVERY_FEE

    fun unitStock(p: Product, unitLabel: String): Int? {
        val units = productUnits(p)
        val u = units.firstOrNull { it.label == unitLabel } ?: units.first()
        return u.stock?.let { max(0, it) }
    }

    fun productMaxQty(p: Product): Int? =
        p.maxQty?.takeIf { it > 0 }

    fun limitFor(p: Product, unitLabel: String): Int? {
        val parts = listOfNotNull(unitStock(p, unitLabel), productMaxQty(p))
        if (parts.isEmpty()) return null
        return max(0, parts.min())
    }

    fun limitFor(line: CartItem): Int? {
        val parts = listOfNotNull(line.stock?.let { max(0, it) }, line.maxQty?.takeIf { it > 0 })
        if (parts.isEmpty()) return null
        return max(0, parts.min())
    }

    fun nameGroupKey(p: Product): String {
        val trimmed = p.name.trim()
        if (trimmed.isEmpty()) return "أخرى"
        val firstWord = trimmed.split(Regex("\\s+")).firstOrNull().orEmpty()
        val cleaned = firstWord.replace(Regex("[^\\p{L}\\p{N}]"), "")
        return cleaned.ifEmpty { "أخرى" }
    }

    fun groupByName(products: List<Product>): List<ProductGroup> {
        val map = linkedMapOf<String, MutableList<Product>>()
        for (p in products) {
            val key = nameGroupKey(p)
            map.getOrPut(key) { mutableListOf() }.add(p)
        }
        return map.entries
            .map { (k, list) -> ProductGroup(k, list.sortedBy { it.name }) }
            .sortedBy { it.key }
    }

    fun nowIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun formatDateArabic(iso: String): String {
        return try {
            val cleaned = iso.replace("Z", "").substringBefore("+")
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(cleaned.take(19)) ?: return iso
            val out = SimpleDateFormat("d MMMM yyyy · h:mm a", Locale.forLanguageTag("ar-EG"))
            out.format(date)
        } catch (_: Exception) {
            iso.take(10)
        }
    }

    fun buildWhatsAppOrderMessage(order: Order): String {
        val sb = StringBuilder()
        sb.appendLine("🛒 *طلب جديد - عبدالسلام العمدة*")
        sb.appendLine("رقم الطلب: *${order.code}*")
        sb.appendLine("الاسم: ${order.customerName}")
        sb.appendLine("الموبايل: ${order.phone}")
        sb.appendLine("العنوان: ${order.address}")
        if (order.notes.isNotBlank()) {
            sb.appendLine("ملاحظات: ${order.notes}")
        }
        sb.appendLine("──────────────")
        order.items.forEach { item ->
            sb.appendLine("• ${item.qty}× ${item.name} (${item.unitLabel}) = ${money(item.price * item.qty)}")
        }
        sb.appendLine("──────────────")
        sb.appendLine("الإجمالي الفرعي: ${money(order.subtotal)}")
        sb.appendLine("التوصيل: ${if (order.delivery == 0.0) "مجانًا" else money(order.delivery)}")
        sb.appendLine("الإجمالي المطلوب: *${money(order.total)}*")
        sb.appendLine("طريقة الدفع: ${order.payment}")
        return sb.toString()
    }
}
