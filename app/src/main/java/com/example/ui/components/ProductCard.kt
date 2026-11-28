package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CartItem
import com.example.domain.Product
import com.example.domain.StoreConstants
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.OfferRed
import com.example.ui.theme.OfferRedSoft
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone400
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone800
import com.example.ui.theme.Stone900

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    cartItems: List<CartItem>,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAdd: (Product, String) -> Unit,
    onUpdateQty: (String, Int, Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val units = StoreConstants.productUnits(product)
    val firstUnit = units.first()
    val price = StoreConstants.basePrice(product)
    val hasOffer = product.isOffer && (product.oldPrice ?: 0.0) > 0.0
    val limit = StoreConstants.limitFor(product, firstUnit.label)
    val soldOut = limit != null && limit <= 0
    val cartLine = cartItems.firstOrNull { it.sku == product.sku && it.unitLabel == firstUnit.label }
    val qty = cartLine?.qty ?: 0
    val atMax = limit != null && qty >= limit

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.sku}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Stone200.copy(alpha = 0.85f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenProduct(product.sku) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                ) {
                    ProductThumb(
                        product = product,
                        modifier = Modifier.matchParentSize(),
                        emojiSize = 42.sp,
                        dimmed = soldOut
                    )

                    if (hasOffer) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp),
                            shape = CircleShape,
                            color = OfferRed,
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = "خصم",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else if (product.isBestSeller) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp),
                            shape = CircleShape,
                            color = BrandPrimary,
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = "الأكثر مبيعاً",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (soldOut) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp),
                            shape = CircleShape,
                            color = Stone900.copy(alpha = 0.85f),
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = "غير متاح حاليًا",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = Stone800,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.defaultMinSize(minHeight = 38.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = StoreConstants.money(price),
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = BrandPrimary
                        )
                        if (hasOffer && product.oldPrice != null) {
                            Text(
                                text = StoreConstants.money(product.oldPrice),
                                fontSize = 11.sp,
                                color = Stone400,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }

                    Text(
                        text = if (units.size > 1) {
                            "من ${units.first().label} إلى ${units.last().label}"
                        } else {
                            firstUnit.label
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Stone500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onToggleFavorite(product.sku) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isFavorite) OfferRedSoft else Color.Transparent)
                        .testTag("fav_button_${product.sku}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "أضف للمفضلة",
                        tint = if (isFavorite) OfferRed else Stone400,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (soldOut) {
                    Surface(
                        shape = CircleShape,
                        color = Stone100
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = Stone500,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "غير متاح",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Stone500
                            )
                        }
                    }
                } else if (qty > 0 && cartLine != null) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Stone100)
                            .padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { onUpdateQty(cartLine.key, qty - 1, limit) }
                                .testTag("dec_button_${product.sku}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = "قلل الكمية",
                                tint = Stone800,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Text(
                            text = qty.toString(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Stone800,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (atMax) BrandSecondary.copy(alpha = 0.4f) else BrandSecondary
                                )
                                .clickable(enabled = !atMax) { onAdd(product, firstUnit.label) }
                                .testTag("inc_button_${product.sku}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "زيد الكمية",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onAdd(product, firstUnit.label) }
                            .testTag("add_button_${product.sku}"),
                        shape = CircleShape,
                        color = BrandSecondary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "أضف للسلة",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "أضف",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
