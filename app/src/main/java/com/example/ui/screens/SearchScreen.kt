package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CartItem
import com.example.domain.Product
import com.example.domain.StoreConstants
import com.example.ui.components.ProductCard
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone300
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone700
import com.example.ui.theme.Stone900

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    allProducts: List<Product>,
    favorites: Set<String>,
    cartItems: List<CartItem>,
    onPickSuggestion: (String) -> Unit,
    onNavigateCategories: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product, String) -> Unit,
    onUpdateCartQty: (String, Int, Int?) -> Unit
) {
    val trimmed = query.trim()
    val results = remember(trimmed, allProducts) {
        if (trimmed.isEmpty()) emptyList()
        else {
            val lower = trimmed.lowercase()
            allProducts.filter { p ->
                p.name.lowercase().contains(lower) ||
                    p.description.lowercase().contains(lower) ||
                    p.sku.lowercase().contains(lower) ||
                    StoreConstants.catBySlug(p.categorySlug).name.lowercase().contains(lower)
            }.take(60)
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 104.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("search_screen")
    ) {
        if (trimmed.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "دوّر على أي منتج",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        color = Stone900
                    )
                    Text(
                        text = "اكتب اسم المنتج في خانة البحث فوق أو اختار كلمة سريعة",
                        fontSize = 12.5.sp,
                        color = Stone500
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StoreConstants.SEARCH_SUGGESTIONS.forEach { chip ->
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onPickSuggestion(chip) }
                                    .testTag("search_suggestion_$chip"),
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(1.dp, Stone200)
                            ) {
                                Text(
                                    text = chip,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Stone700,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else if (results.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Stone300),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 52.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = Stone300,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "مفيش نتائج لـ «$trimmed»",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone700
                        )
                        Text(
                            text = "جرّب كلمة أبسط زي «زيت» أو «أرز»",
                            fontSize = 12.sp,
                            color = Stone500
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onNavigateCategories),
                            shape = CircleShape,
                            color = BrandPrimary
                        ) {
                            Text(
                                text = "اتفرج على الأقسام",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        } else {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "نتائج البحث عن «$trimmed» — ${results.size} صنف",
                    fontSize = 12.5.sp,
                    color = Stone500
                )
            }

            items(results, key = { it.id }) { p ->
                ProductCard(
                    product = p,
                    isFavorite = favorites.contains(p.sku),
                    cartItems = cartItems,
                    onOpenProduct = onOpenProduct,
                    onToggleFavorite = onToggleFavorite,
                    onAdd = onAddToCart,
                    onUpdateQty = onUpdateCartQty
                )
            }
        }
    }
}
