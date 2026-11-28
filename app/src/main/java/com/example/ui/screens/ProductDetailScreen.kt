package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CartItem
import com.example.domain.Product
import com.example.domain.StoreConstants
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductThumb
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandSurfaceWarm
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.OfferRed
import com.example.ui.theme.OfferRedSoft
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone400
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone600
import com.example.ui.theme.Stone800
import com.example.ui.theme.Stone900
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    product: Product?,
    allProducts: List<Product>,
    favorites: Set<String>,
    cartItems: List<CartItem>,
    onBack: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product, String, Int) -> Unit,
    onUpdateCartQty: (String, Int, Int?) -> Unit,
    onOpenCart: () -> Unit
) {
    if (product == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "🔍", fontSize = 48.sp)
                Text(
                    text = "المنتج غير موجود",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Stone800
                )
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary)
                ) {
                    Text("رجوع")
                }
            }
        }
        return
    }

    val category = remember(product.categorySlug) { StoreConstants.catBySlug(product.categorySlug) }
    val units = remember(product) { StoreConstants.productUnits(product) }
    var selectedUnitLabel by remember(product.sku) { mutableStateOf(units.first().label) }
    val selectedUnit = units.firstOrNull { it.label == selectedUnitLabel } ?: units.first()
    val limit = StoreConstants.limitFor(product, selectedUnit.label)
    val soldOut = limit != null && limit <= 0
    val cartLine = cartItems.firstOrNull { it.sku == product.sku && it.unitLabel == selectedUnit.label }

    var qty by remember(product.sku, selectedUnit.label) { mutableIntStateOf(1) }
    var addedNotice by remember(product.sku, selectedUnit.label) { mutableStateOf(false) }

    LaunchedEffect(limit) {
        if (limit != null && limit > 0 && qty > limit) {
            qty = limit
        } else if (qty < 1) {
            qty = 1
        }
    }

    val isFav = favorites.contains(product.sku)
    val hasOffer = product.isOffer && (product.oldPrice ?: 0.0) > 0.0
    val similarProducts = remember(allProducts, product.sku, product.categorySlug) {
        allProducts
            .filter { it.categorySlug == product.categorySlug && it.sku != product.sku }
            .take(8)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("product_detail_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 112.dp)
        ) {
            // Top navigation bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Stone100)
                            .testTag("product_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Stone800
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onOpenCategory(category.slug) },
                        shape = CircleShape,
                        color = category.tintStart,
                        border = BorderStroke(1.dp, category.ringColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = category.emoji, fontSize = 14.sp)
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = category.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onToggleFavorite(product.sku) },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isFav) OfferRedSoft else Stone100)
                        .testTag("product_detail_fav_button")
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "المفضلة",
                        tint = if (isFav) OfferRed else Stone500
                    )
                }
            }

            // Product Image / Emoji hero box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Stone200),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                ) {
                    ProductThumb(
                        product = product,
                        modifier = Modifier.fillMaxSize(),
                        emojiSize = 86.sp,
                        contentScale = ContentScale.Fit,
                        dimmed = soldOut
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (hasOffer) {
                            Surface(shape = CircleShape, color = OfferRed) {
                                Text(
                                    text = "عرض خاص",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (product.isBestSeller) {
                            Surface(shape = CircleShape, color = BrandPrimary) {
                                Text(
                                    text = "الأكثر مبيعاً",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (soldOut) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp),
                            shape = CircleShape,
                            color = Stone900.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "غير متاح حاليًا",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Product info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = product.name,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = Stone900
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = StoreConstants.money(selectedUnit.price),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        color = BrandPrimary
                    )
                    if (hasOffer && product.oldPrice != null && selectedUnit.label == units.first().label) {
                        Text(
                            text = StoreConstants.money(product.oldPrice),
                            fontSize = 15.sp,
                            color = Stone400,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Stone100
                    ) {
                        Text(
                            text = "SKU: ${product.sku}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Stone500,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (product.description.isNotBlank()) {
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Stone600,
                        lineHeight = 22.sp
                    )
                }

                HorizontalDivider(color = Stone200.copy(alpha = 0.7f))

                // Unit selector
                Text(
                    text = "اختر وحدة الشراء",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Stone800
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    units.forEach { unit ->
                        val isSelected = unit.label == selectedUnit.label
                        val uLimit = StoreConstants.limitFor(product, unit.label)
                        val uOut = uLimit != null && uLimit <= 0
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedUnitLabel = unit.label
                                    addedNotice = false
                                }
                                .testTag("unit_chip_${unit.label}"),
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isSelected -> BrandPrimary.copy(alpha = 0.1f)
                                uOut -> Stone100
                                else -> Color.White
                            },
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) BrandPrimary else Stone200
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = unit.label,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = if (isSelected) BrandPrimary else Stone800
                                )
                                Text(
                                    text = StoreConstants.money(unit.price),
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (isSelected) BrandPrimary else Stone500
                                )
                                if (uOut) {
                                    Text(
                                        text = "نفد",
                                        fontSize = 10.5.sp,
                                        color = OfferRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Limit / stock notice
                if (limit != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (soldOut) OfferRedSoft else WarningAmberSoft
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = if (soldOut) OfferRed else WarningAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (soldOut) {
                                    "هذه الوحدة غير متوفرة في المخزون حاليًا"
                                } else {
                                    "الحد الأقصى المتاح لهذه الوحدة: $limit ${selectedUnit.label}"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (soldOut) OfferRed else WarningAmber
                            )
                        }
                    }
                }

                // Quantity picker
                if (!soldOut) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandSurfaceWarm),
                        border = BorderStroke(1.dp, Stone200)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "الكمية المطلوبة",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Stone800
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                IconButton(
                                    onClick = { if (qty > 1) qty-- },
                                    enabled = qty > 1,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(1.dp, Stone200, CircleShape)
                                        .testTag("detail_qty_dec")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Remove,
                                        contentDescription = "تقليل الكمية",
                                        tint = Stone800
                                    )
                                }
                                Text(
                                    text = qty.toString(),
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = Stone900
                                )
                                val canInc = limit == null || qty < limit
                                IconButton(
                                    onClick = { if (canInc) qty++ },
                                    enabled = canInc,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (canInc) BrandSecondary else Stone200)
                                        .testTag("detail_qty_inc")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "زيادة الكمية",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                if (cartLine != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SuccessEmeraldSoft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenCart)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "في السلة حاليًا: ${cartLine.qty} ${cartLine.unitLabel}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessEmerald
                                )
                            }
                            Text(
                                text = "عرض السلة",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandSecondary
                            )
                        }
                    }
                }
            }

            // Similar products
            if (similarProducts.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "أصناف مشابهة من نفس القسم",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = Stone900,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(similarProducts, key = { it.id }) { sim ->
                            ProductCard(
                                product = sim,
                                isFavorite = favorites.contains(sim.sku),
                                cartItems = cartItems,
                                onOpenProduct = onOpenProduct,
                                onToggleFavorite = onToggleFavorite,
                                onAdd = { p, unit -> onAddToCart(p, unit, 1) },
                                onUpdateQty = onUpdateCartQty,
                                modifier = Modifier.width(172.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sticky bottom Add-to-Cart bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = Color.White,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, Stone200)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (addedNotice) "تمت الإضافة للسلة" else "الإجمالي",
                        fontSize = 11.5.sp,
                        color = if (addedNotice) SuccessEmerald else Stone500,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = StoreConstants.money(selectedUnit.price * qty),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Stone900
                    )
                }

                Button(
                    onClick = {
                        onAddToCart(product, selectedUnit.label, qty)
                        addedNotice = true
                    },
                    enabled = !soldOut,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandSecondary,
                        disabledContainerColor = Stone200
                    ),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("detail_add_to_cart_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (soldOut) "غير متاح" else "أضف للسلة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
