package com.example.ui.navigation

import android.net.Uri

object Routes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val CATEGORY_PATTERN = "category/{slug}"
    const val OFFERS = "offers"
    const val FAVORITES = "favorites"
    const val MORE = "more"
    const val SEARCH_PATTERN = "search?q={q}"
    const val SEARCH_BASE = "search"
    const val PRODUCT_PATTERN = "product/{sku}"
    const val CART = "cart"
    const val ORDERS = "orders"
    const val ADMIN = "admin"

    fun category(slug: String) = "category/${Uri.encode(slug)}"
    fun product(sku: String) = "product/${Uri.encode(sku)}"
    fun search(q: String = "") = if (q.isBlank()) SEARCH_BASE else "search?q=${Uri.encode(q)}"
}
