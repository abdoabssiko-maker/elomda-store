package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.components.ProductCard
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Stone300
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone700
import com.example.ui.theme.Stone900

@Composable
fun FavoritesScreen(
    favoriteProducts: List<Product>,
    favorites: Set<String>,
    cartItems: List<CartItem>,
    onNavigateCategories: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product, String) -> Unit,
    onUpdateCartQty: (String, Int, Int?) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 104.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("favorites_screen")
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = "المفضلة",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = Stone900
                )
                Text(
                    text = "الأصناف اللي بتطلبها على طول — إعادة الطلب بقت أسهل",
                    fontSize = 12.5.sp,
                    color = Stone500
                )
            }
        }

        if (favoriteProducts.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Stone300),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 52.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = Stone300,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "قائمة المفضلة فاضية",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone700
                        )
                        Text(
                            text = "دوس على القلب في أي منتج وهتلاقيه هنا",
                            fontSize = 12.sp,
                            color = Stone500
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onNavigateCategories)
                                .testTag("favorites_start_shopping"),
                            shape = CircleShape,
                            color = BrandPrimary
                        ) {
                            Text(
                                text = "ابدأ التسوّق",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        } else {
            items(favoriteProducts, key = { it.id }) { p ->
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
