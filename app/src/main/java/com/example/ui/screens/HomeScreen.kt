package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CartItem
import com.example.domain.Product
import com.example.domain.StoreConstants
import com.example.ui.components.CategoryImage
import com.example.ui.components.ProductCard
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone400
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone700
import com.example.ui.theme.Stone800
import com.example.ui.theme.Stone900

@Composable
fun HomeScreen(
    offers: List<Product>,
    bestSellers: List<Product>,
    isLoading: Boolean,
    favorites: Set<String>,
    cartItems: List<CartItem>,
    onNavigateCategories: () -> Unit,
    onNavigateCategory: (String) -> Unit,
    onNavigateOffers: () -> Unit,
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
            .testTag("home_screen")
    ) {
        // HERO BANNER
        item(span = { GridItemSpan(maxLineSpan) }) {
            HeroBanner(
                onCategoriesClick = onNavigateCategories,
                onOffersClick = onNavigateOffers
            )
        }

        // FEATURES ROW
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeatureBadgeCard(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "دفع عند الاستلام",
                    subtitle = "كاش أو فيزا",
                    modifier = Modifier.weight(1f)
                )
                FeatureBadgeCard(
                    icon = Icons.Outlined.LocalShipping,
                    title = "توصيل سريع",
                    subtitle = "خلال 24 ساعة",
                    modifier = Modifier.weight(1f)
                )
                FeatureBadgeCard(
                    icon = Icons.Outlined.Verified,
                    title = "أسعار جملة",
                    subtitle = "خصم على الكراتين",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // CATEGORY PILLS
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                SectionTitleRow(
                    title = "الأقسام",
                    actionLabel = "الكل",
                    onAction = onNavigateCategories
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(StoreConstants.CATEGORIES, key = { it.slug }) { cat ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(cat.tintStart, cat.tintEnd)))
                                .border(1.dp, cat.ringColor, CircleShape)
                                .clickable { onNavigateCategory(cat.slug) }
                                .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp)
                                .testTag("home_cat_pill_${cat.slug}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryImage(
                                category = cat,
                                emojiSize = 15.sp,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                            )
                            Text(
                                text = cat.shortName,
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 12.sp,
                                color = Stone700
                            )
                        }
                    }
                }
            }
        }

        // QUICK OFFERS
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                SectionTitleRow(
                    title = "عروض سريعة",
                    actionLabel = "كل العروض",
                    onAction = onNavigateOffers
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (isLoading) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .width(156.dp)
                                    .height(185.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Stone100)
                            )
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(offers.take(8), key = { it.id }) { p ->
                            ProductCard(
                                product = p,
                                isFavorite = favorites.contains(p.sku),
                                cartItems = cartItems,
                                onOpenProduct = onOpenProduct,
                                onToggleFavorite = onToggleFavorite,
                                onAdd = onAddToCart,
                                onUpdateQty = onUpdateCartQty,
                                modifier = Modifier.width(162.dp)
                            )
                        }
                    }
                }
            }
        }

        // OFFERS BANNER
        item(span = { GridItemSpan(maxLineSpan) }) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 140.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(BrandPrimary)
                    .clickable(onClick = onNavigateOffers)
                    .testTag("home_offers_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_offers_banner),
                    contentDescription = "خصم على الكميات",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "خصم على الكميات",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            color = Color.White
                        )
                        Text(
                            text = "كل ما تزيد الكرتونة… السعر ينزل أكتر.",
                            fontSize = 12.5.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = CircleShape,
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "اتفرج على العروض",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // BESTSELLERS HEADER
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الأكثر مبيعاً",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    color = Stone900
                )
                Text(
                    text = "مختار لعملائنا",
                    fontSize = 11.5.sp,
                    color = Stone500
                )
            }
        }

        // BESTSELLERS GRID
        items(bestSellers, key = { it.id }) { p ->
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

        // FOOTER NOTE
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "الحد الأدنى للطلب ${StoreConstants.money(StoreConstants.MIN_ORDER)} · التوصيل مجاني فوق ${StoreConstants.money(StoreConstants.FREE_DELIVERY_OVER)}",
                fontSize = 11.5.sp,
                color = Stone400,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun HeroBanner(
    onCategoriesClick: () -> Unit,
    onOffersClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 205.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Stone900)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner),
            contentDescription = "بقالة البيت بأسعار العمدة",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.15f),
                            Color.Black.copy(alpha = 0.50f),
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "جملة وتجزئة · دفع عند الاستلام",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = "بقالة البيت بأسعار العمدة",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    lineHeight = 31.sp,
                    color = Color.White
                )

                Text(
                    text = "اطلب بالقطعة أو العلبة أو الكرتونة الكاملة، وإحنا نوصّلك لحد الباب.",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = Color.White.copy(alpha = 0.88f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onCategoriesClick)
                            .testTag("hero_categories_cta"),
                        shape = CircleShape,
                        color = BrandPrimary,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "تسوّق الأقسام",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOffersClick)
                            .testTag("hero_offers_cta"),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.96f)
                    ) {
                        Text(
                            text = "شوف العروض",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureBadgeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Stone200.copy(alpha = 0.85f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Stone800,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = Stone500,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 19.sp,
            color = Stone900
        )
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onAction)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = actionLabel,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPrimary
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = null,
                tint = BrandPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
