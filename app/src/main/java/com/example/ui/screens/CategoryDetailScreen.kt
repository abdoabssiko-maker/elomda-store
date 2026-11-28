package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CartItem
import com.example.domain.Product
import com.example.domain.StoreConstants
import com.example.ui.components.CategoryImage
import com.example.ui.components.ProductCard
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone300
import com.example.ui.theme.Stone400
import com.example.ui.theme.Stone500
import com.example.ui.theme.Stone600
import com.example.ui.theme.Stone700
import com.example.ui.theme.Stone800

@Composable
fun CategoryDetailScreen(
    slug: String,
    allProducts: List<Product>,
    favorites: Set<String>,
    cartItems: List<CartItem>,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product, String) -> Unit,
    onUpdateCartQty: (String, Int, Int?) -> Unit
) {
    val category = remember(slug) { StoreConstants.catBySlug(slug) }
    val categoryProducts = remember(allProducts, slug) {
        allProducts.filter { it.categorySlug == slug }
    }
    val groups = remember(categoryProducts) { StoreConstants.groupByName(categoryProducts) }
    var activeGroup by remember(slug) { mutableStateOf("all") }

    val visibleGroups = remember(groups, activeGroup) {
        if (activeGroup == "all") groups else groups.filter { it.key == activeGroup }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 104.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("category_detail_screen")
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Stone100)
                        .testTag("category_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Stone600,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(category.tintStart, category.tintEnd)))
                        .border(1.dp, category.ringColor, CircleShape)
                        .padding(start = 5.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryImage(
                        category = category,
                        emojiSize = 14.sp,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                    )
                    Text(
                        text = category.name,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Stone700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = buildString {
                        append("${categoryProducts.size} صنف")
                        if (groups.size > 1) append(" · ${groups.size} مجموعة")
                    },
                    fontSize = 11.5.sp,
                    color = Stone500
                )
            }
        }

        if (categoryProducts.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Stone300),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 48.dp, horizontal = 16.dp),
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
                            text = "لسه مفيش منتجات في القسم ده",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone600
                        )
                        Text(
                            text = "جرّب قسم تاني من صفحة الأقسام",
                            fontSize = 12.sp,
                            color = Stone400
                        )
                    }
                }
            }
        } else {
            if (groups.size > 1) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        item {
                            val selected = activeGroup == "all"
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { activeGroup = "all" }
                                    .testTag("group_chip_all"),
                                shape = CircleShape,
                                color = if (selected) BrandPrimary else Color.White,
                                border = if (selected) null else BorderStroke(1.dp, Stone200)
                            ) {
                                Text(
                                    text = "الكل",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else Stone600,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }

                        items(groups, key = { it.key }) { g ->
                            val selected = activeGroup == g.key
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { activeGroup = if (selected) "all" else g.key }
                                    .testTag("group_chip_${g.key}"),
                                shape = CircleShape,
                                color = if (selected) BrandPrimary else Color.White,
                                border = if (selected) null else BorderStroke(1.dp, Stone200)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = g.key,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else Stone600
                                    )
                                    Text(
                                        text = g.items.size.toString(),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White.copy(alpha = 0.75f) else Stone400
                                    )
                                }
                            }
                        }
                    }
                }
            }

            visibleGroups.forEach { group ->
                item(
                    key = "hdr_${group.key}",
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = group.key,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Stone800
                        )
                        Surface(
                            shape = CircleShape,
                            color = Stone100
                        ) {
                            Text(
                                text = group.items.size.toString(),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Stone500,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Stone200.copy(alpha = 0.8f)
                        )
                    }
                }

                items(group.items, key = { "${group.key}_${it.id}" }) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = favorites.contains(product.sku),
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
}
