package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.StoreViewModel
import com.example.ui.components.FloatingCartFab
import com.example.ui.components.StoreBottomBar
import com.example.ui.components.StoreHeader
import com.example.ui.components.StoreNavigationRail
import com.example.ui.navigation.Routes
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.BrandBackground
import com.example.ui.theme.ElOmdaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElOmdaTheme {
                ElOmdaApp()
            }
        }
    }
}

@Composable
fun ElOmdaApp(
    viewModel: StoreViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val offers by viewModel.offers.collectAsStateWithLifecycle()
    val bestSellers by viewModel.bestSellers.collectAsStateWithLifecycle()
    val categoryCounts by viewModel.categoryCounts.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartCount.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteProducts by viewModel.favoriteProducts.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    val integrationSettings by viewModel.integrationSettings.collectAsStateWithLifecycle()
    val isOwnerUnlocked by viewModel.isOwnerUnlocked.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncStatusMessage by viewModel.syncStatusMessage.collectAsStateWithLifecycle()

    val isPrimaryBrowseRoute = currentRoute == Routes.HOME ||
        currentRoute == Routes.CATEGORIES ||
        currentRoute == Routes.OFFERS ||
        currentRoute == Routes.FAVORITES ||
        currentRoute == Routes.MORE ||
        currentRoute == Routes.CATEGORY_PATTERN ||
        currentRoute == Routes.SEARCH_BASE ||
        currentRoute == Routes.SEARCH_PATTERN

    val showFloatingCart = currentRoute != Routes.CART &&
        currentRoute != Routes.PRODUCT_PATTERN &&
        currentRoute != Routes.ADMIN

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        Scaffold(
            containerColor = BrandBackground,
            bottomBar = {
                if (!isWide && isPrimaryBrowseRoute) {
                    StoreBottomBar(
                        currentRoute = currentRoute,
                        onSelectTab = ::navigateTopTab
                    )
                }
            },
            floatingActionButton = {
                if (!isWide && showFloatingCart) {
                    FloatingCartFab(
                        count = cartCount,
                        onClick = { navController.navigate(Routes.CART) }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    StoreNavigationRail(
                        currentRoute = currentRoute,
                        cartCount = cartCount,
                        onSelectTab = ::navigateTopTab,
                        onOpenCart = { navController.navigate(Routes.CART) }
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isPrimaryBrowseRoute) {
                        StoreHeader(
                            searchQuery = searchQuery,
                            onSearchChange = { q ->
                                viewModel.setSearchQuery(q)
                                if (!currentRoute.startsWith("search") && q.isNotBlank()) {
                                    navController.navigate(Routes.search(q)) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onSearchFocusOrTap = {
                                if (!currentRoute.startsWith("search")) {
                                    navController.navigate(Routes.search(searchQuery)) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onSearchSubmit = { q ->
                                viewModel.setSearchQuery(q)
                                navController.navigate(Routes.search(q)) {
                                    launchSingleTop = true
                                }
                            },
                            onLogoClick = { navigateTopTab(Routes.HOME) },
                            showWideBranding = isWide,
                            onFavoritesClick = { navigateTopTab(Routes.FAVORITES) }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 1100.dp)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME
                        ) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    offers = offers,
                                    bestSellers = bestSellers,
                                    isLoading = isLoading,
                                    favorites = favorites,
                                    cartItems = cartItems,
                                    onNavigateCategories = { navigateTopTab(Routes.CATEGORIES) },
                                    onNavigateCategory = { slug ->
                                        navController.navigate(Routes.category(slug))
                                    },
                                    onNavigateOffers = { navigateTopTab(Routes.OFFERS) },
                                    onOpenProduct = { sku ->
                                        navController.navigate(Routes.product(sku))
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToCart = { p, unit -> viewModel.addToCart(p, unit, 1) },
                                    onUpdateCartQty = viewModel::updateCartQty
                                )
                            }

                            composable(Routes.CATEGORIES) {
                                CategoriesScreen(
                                    categoryCounts = categoryCounts,
                                    isLoading = isLoading,
                                    onSelectCategory = { slug ->
                                        navController.navigate(Routes.category(slug))
                                    },
                                    onNavigateOffers = { navigateTopTab(Routes.OFFERS) }
                                )
                            }

                            composable(
                                route = Routes.CATEGORY_PATTERN,
                                arguments = listOf(navArgument("slug") { type = NavType.StringType })
                            ) { entry ->
                                val slug = entry.arguments?.getString("slug").orEmpty()
                                CategoryDetailScreen(
                                    slug = slug,
                                    allProducts = products,
                                    favorites = favorites,
                                    cartItems = cartItems,
                                    onBack = { navController.popBackStack() },
                                    onOpenProduct = { sku ->
                                        navController.navigate(Routes.product(sku))
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToCart = { p, unit -> viewModel.addToCart(p, unit, 1) },
                                    onUpdateCartQty = viewModel::updateCartQty
                                )
                            }

                            composable(Routes.OFFERS) {
                                OffersScreen(
                                    offers = offers,
                                    favorites = favorites,
                                    cartItems = cartItems,
                                    onOpenProduct = { sku ->
                                        navController.navigate(Routes.product(sku))
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToCart = { p, unit -> viewModel.addToCart(p, unit, 1) },
                                    onUpdateCartQty = viewModel::updateCartQty
                                )
                            }

                            composable(Routes.FAVORITES) {
                                FavoritesScreen(
                                    favoriteProducts = favoriteProducts,
                                    favorites = favorites,
                                    cartItems = cartItems,
                                    onNavigateCategories = { navigateTopTab(Routes.CATEGORIES) },
                                    onOpenProduct = { sku ->
                                        navController.navigate(Routes.product(sku))
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToCart = { p, unit -> viewModel.addToCart(p, unit, 1) },
                                    onUpdateCartQty = viewModel::updateCartQty
                                )
                            }

                            composable(
                                route = Routes.SEARCH_PATTERN,
                                arguments = listOf(
                                    navArgument("q") {
                                        type = NavType.StringType
                                        defaultValue = ""
                                    }
                                )
                            ) {
                                SearchScreen(
                                    query = searchQuery,
                                    allProducts = products,
                                    favorites = favorites,
                                    cartItems = cartItems,
                                    onPickSuggestion = viewModel::setSearchQuery,
                                    onNavigateCategories = { navigateTopTab(Routes.CATEGORIES) },
                                    onOpenProduct = { sku ->
                                        navController.navigate(Routes.product(sku))
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToCart = { p, unit -> viewModel.addToCart(p, unit, 1) },
                                    onUpdateCartQty = viewModel::updateCartQty
                                )
                            }

                            composable(
                                route = Routes.PRODUCT_PATTERN,
                                arguments = listOf(navArgument("sku") { type = NavType.StringType })
                            ) { entry ->
                                val sku = entry.arguments?.getString("sku").orEmpty()
                                val prod by viewModel.observeProduct(sku)
                                    .collectAsStateWithLifecycle(initialValue = products.firstOrNull { it.sku == sku })
                                ProductDetailScreen(
                                    product = prod,
                                    allProducts = products,
                                    favorites = favorites,
                                    cartItems = cartItems,
                                    onBack = { navController.popBackStack() },
                                    onOpenCategory = { slug ->
                                        navController.navigate(Routes.category(slug))
                                    },
                                    onOpenProduct = { nextSku ->
                                        navController.navigate(Routes.product(nextSku))
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToCart = viewModel::addToCart,
                                    onUpdateCartQty = viewModel::updateCartQty,
                                    onOpenCart = { navController.navigate(Routes.CART) }
                                )
                            }

                            composable(Routes.CART) {
                                CartScreen(
                                    cartItems = cartItems,
                                    products = products,
                                    addresses = addresses,
                                    storeWhatsappNumber = integrationSettings.whatsappNumber,
                                    onBack = { navController.popBackStack() },
                                    onNavigateCategories = { navigateTopTab(Routes.CATEGORIES) },
                                    onNavigateOrders = {
                                        navController.navigate(Routes.ORDERS) {
                                            popUpTo(Routes.HOME)
                                        }
                                    },
                                    onOpenProduct = { sku ->
                                        navController.navigate(Routes.product(sku))
                                    },
                                    onUpdateQty = viewModel::updateCartQty,
                                    onRemoveItem = viewModel::removeCartItem,
                                    onClearCart = viewModel::clearCart,
                                    onSubmitOrder = viewModel::submitOrder
                                )
                            }

                            composable(Routes.ORDERS) {
                                OrdersScreen(
                                    orders = orders,
                                    storeWhatsappNumber = integrationSettings.whatsappNumber,
                                    onBack = { navController.popBackStack() },
                                    onNavigateCategories = { navigateTopTab(Routes.CATEGORIES) }
                                )
                            }

                            composable(Routes.MORE) {
                                MoreScreen(
                                    ordersCount = orders.size,
                                    addresses = addresses,
                                    isOwnerUnlocked = isOwnerUnlocked,
                                    onOpenOrders = { navController.navigate(Routes.ORDERS) },
                                    onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                    onDeleteAddress = viewModel::deleteAddress,
                                    onSendSupport = viewModel::sendSupport
                                )
                            }

                            composable(Routes.ADMIN) {
                                AdminScreen(
                                    isUnlocked = isOwnerUnlocked,
                                    pinError = pinError,
                                    products = products,
                                    orders = orders,
                                    integrationSettings = integrationSettings,
                                    isSyncing = isSyncing,
                                    syncStatusMessage = syncStatusMessage,
                                    onBack = { navController.popBackStack() },
                                    onUnlock = { pin -> viewModel.unlockOwner(pin) },
                                    onClearPinError = viewModel::clearPinError,
                                    onLock = viewModel::lockOwner,
                                    onChangePin = viewModel::changeOwnerPin,
                                    onSaveProduct = viewModel::saveProduct,
                                    onDeleteProduct = viewModel::deleteProduct,
                                    onImportPickedImage = viewModel::importPickedImage,
                                    onUpdateOrderStatus = viewModel::updateOrderStatus,
                                    onSaveIntegrationSettings = viewModel::saveIntegrationSettings,
                                    onSyncNow = viewModel::syncWithSupabaseNow,
                                    onClearSyncStatus = viewModel::clearSyncStatusMessage
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
