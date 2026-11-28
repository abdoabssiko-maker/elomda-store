package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.BrandPrimaryDark
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Stone300
import com.example.ui.theme.Stone400
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone600
import com.example.ui.theme.Stone900

@Composable
fun OffersScreen(
    offers: List<Product>,
    favorites: Set<String>,
    cartItems: List<CartItem>,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product, String) -> Unit,
    onUpdateCartQty: (String, Int, Int?) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 104.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("offers_screen")
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(BrandPrimaryDark, BrandPrimary)))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalOffer,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "عروض العمدة",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "خصومات على الباقات والكميات — كل ما تزيد الوحدة (قطعة ← كرتونة) السعر ينزل أكتر. التوصيل مجاني فوق ${StoreConstants.money(StoreConstants.FREE_DELIVERY_OVER)}.",
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "عروض متاحة",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Stone900
                )
                Text(
                    text = "${offers.size} صنف",
                    fontSize = 12.sp,
                    color = Stone500
                )
            }
        }

        if (offers.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Stone300),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = Stone300,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "مفيش عروض حالياً",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone600
                        )
                        Text(
                            text = "تابعنا، العروض بتتجدد كل أسبوع",
                            fontSize = 12.sp,
                            color = Stone400
                        )
                    }
                }
            }
        } else {
            items(offers, key = { it.id }) { p ->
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

        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                shape = RoundedCornerShape(18.dp),
                color = BrandSecondary.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.16f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = BrandSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "خصم الكميات للجملة",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandSecondary
                        )
                    }
                    Text(
                        text = "لو بتشتري بكميات للمحل أو المطعم، اختار وحدة «كرتونة» أو «بالة» من صفحة المنتج والسعر بيتحسب تلقائيًا.",
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = Stone600
                    )
                }
            }
        }
    }
}
