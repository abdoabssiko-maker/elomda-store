package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.navigation.Routes
import com.example.ui.theme.AlmaraiFontFamily
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandSurfaceWarm
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Stone100
import com.example.ui.theme.Stone200
import com.example.ui.theme.Stone400
import com.example.ui.theme.Stone500

data class StoreNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

val STORE_NAV_TABS = listOf(
    StoreNavTab(Routes.HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    StoreNavTab(Routes.CATEGORIES, "الأقسام", Icons.Filled.GridView, Icons.Outlined.GridView, "nav_categories"),
    StoreNavTab(Routes.OFFERS, "العروض", Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer, "nav_offers"),
    StoreNavTab(Routes.FAVORITES, "المفضلة", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_favorites"),
    StoreNavTab(Routes.MORE, "المزيد", Icons.Filled.Menu, Icons.Outlined.Menu, "nav_more")
)

private fun isTabSelected(tabRoute: String, currentRoute: String?): Boolean {
    if (currentRoute == null) return false
    return when (tabRoute) {
        Routes.HOME -> currentRoute == Routes.HOME
        Routes.CATEGORIES -> currentRoute == Routes.CATEGORIES || currentRoute.startsWith("category/")
        Routes.OFFERS -> currentRoute == Routes.OFFERS
        Routes.FAVORITES -> currentRoute == Routes.FAVORITES
        Routes.MORE -> currentRoute == Routes.MORE || currentRoute == Routes.ORDERS || currentRoute == Routes.ADMIN
        else -> currentRoute == tabRoute
    }
}

@Composable
fun StoreBottomBar(
    currentRoute: String?,
    onSelectTab: (String) -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.98f),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = Stone200.copy(alpha = 0.8f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                STORE_NAV_TABS.forEach { tab ->
                    val selected = isTabSelected(tab.route, currentRoute)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab.route) }
                            .padding(vertical = 4.dp)
                            .testTag(tab.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (selected) BrandPrimary.copy(alpha = 0.12f) else Color.Transparent
                                )
                                .padding(horizontal = 16.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (selected) BrandPrimary else Stone400,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Text(
                            text = tab.label,
                            fontFamily = AlmaraiFontFamily,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (selected) BrandPrimary else Stone500
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StoreNavigationRail(
    currentRoute: String?,
    cartCount: Int,
    onSelectTab: (String) -> Unit,
    onOpenCart: () -> Unit
) {
    Surface(
        color = BrandSurfaceWarm,
        modifier = Modifier
            .fillMaxHeight()
            .border(1.dp, Stone200.copy(alpha = 0.7f))
    ) {
        NavigationRail(
            containerColor = BrandSurfaceWarm,
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            header = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_store_logo),
                        contentDescription = "عبدالسلام العمدة",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "العمدة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = BrandSecondary
                    )
                }
            }
        ) {
            STORE_NAV_TABS.forEach { tab ->
                val selected = isTabSelected(tab.route, currentRoute)
                NavigationRailItem(
                    selected = selected,
                    onClick = { onSelectTab(tab.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            fontFamily = AlmaraiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = BrandPrimary,
                        selectedTextColor = BrandPrimary,
                        indicatorColor = BrandPrimary.copy(alpha = 0.12f),
                        unselectedIconColor = Stone500,
                        unselectedTextColor = Stone500
                    ),
                    modifier = Modifier.testTag("rail_${tab.tag}")
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            FloatingCartFab(
                count = cartCount,
                onClick = onOpenCart,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
fun FloatingCartFab(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = BrandSecondary,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .size(58.dp)
                .testTag("floating_cart_fab")
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = "سلة المشتريات",
                modifier = Modifier.size(25.dp)
            )
        }

        AnimatedVisibility(
            visible = count > 0,
            enter = scaleIn(),
            exit = scaleOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-2).dp, y = (-2).dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BrandPrimary)
                    .border(2.dp, Color.White, CircleShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (count > 99) "99+" else count.toString(),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = Color.White
                )
            }
        }
    }
}
