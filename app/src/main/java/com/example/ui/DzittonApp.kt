package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.DzittonRepository
import com.example.ui.components.DzittonTopBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.TipsScreen
import com.example.ui.theme.DzittonTheme
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val SHOP = "shop"
    const val TIPS = "tips"
    const val ABOUT = "about"
    const val CART = "cart"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val ARTICLE_DETAIL = "article/{articleId}"

    fun productDetail(id: String) = "product/$id"
    fun articleDetail(id: Int) = "article/$id"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val TopLevelTabs = listOf(
    TopLevelTab(Routes.HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelTab(Routes.SHOP, "المتجر", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    TopLevelTab(Routes.TIPS, "نصائح", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    TopLevelTab(Routes.ABOUT, "من نحن", Icons.Filled.Info, Icons.Outlined.Info),
)

@Composable
fun DzittonApp(
    viewModel: DzittonViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDark = uiState.darkThemeOverride ?: systemDark

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        DzittonTheme(darkTheme = isDark) {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val context = LocalContext.current

            val isTopLevel = TopLevelTabs.any { it.route == currentRoute }

            val topBarTitle = when {
                currentRoute == Routes.HOME -> "Dzitton"
                currentRoute == Routes.SHOP -> "المتجر"
                currentRoute == Routes.TIPS -> "نصائح وفوائد"
                currentRoute == Routes.ABOUT -> "من نحن"
                currentRoute == Routes.CART -> "السلة وإتمام الطلب"
                currentRoute?.startsWith("product/") == true -> "تفاصيل المنتج"
                currentRoute?.startsWith("article/") == true -> "المقال"
                else -> "Dzitton"
            }

            fun showToast(message: String) {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(message)
                }
            }

            fun navigateTab(route: String) {
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail && isTopLevel) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            Spacer(modifier = Modifier.weight(0.1f))
                            TopLevelTabs.forEach { tab ->
                                val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_rail_${tab.route}"),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            DzittonTopBar(
                                title = topBarTitle,
                                cartCount = uiState.cartTotalCount,
                                isDark = isDark,
                                isRefreshing = uiState.isRefreshing,
                                onRefreshClick = { viewModel.refreshSiteContent() },
                                onToggleTheme = { viewModel.toggleDarkTheme(isDark) },
                                onCartClick = {
                                    if (currentRoute != Routes.CART) {
                                        navController.navigate(Routes.CART) {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                showBack = !isTopLevel,
                                onBackClick = { navController.navigateUp() },
                            )
                        },
                        bottomBar = {
                            if (!useNavRail && isTopLevel) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ) {
                                    TopLevelTabs.forEach { tab ->
                                        val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label,
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag("nav_bar_${tab.route}"),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME,
                            modifier = Modifier.padding(innerPadding),
                        ) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onNavigateToShop = { navigateTab(Routes.SHOP) },
                                    onNavigateToTips = { navigateTab(Routes.TIPS) },
                                    onNavigateToAbout = { navigateTab(Routes.ABOUT) },
                                    onProductClick = { product ->
                                        navController.navigate(Routes.productDetail(product.id))
                                    },
                                    onAddToCart = { product ->
                                        viewModel.addToCart(product.id)
                                        showToast("تمت إضافة «${product.title}» إلى السلة")
                                    },
                                    onArticleClick = { article ->
                                        navController.navigate(Routes.articleDetail(article.id))
                                    },
                                    onBookmarkArticle = { id -> viewModel.toggleArticleBookmark(id) },
                                    onCallClick = { dialDzitton(context) },
                                    onEmailClick = { emailDzitton(context) },
                                )
                            }

                            composable(Routes.SHOP) {
                                ShopScreen(
                                    uiState = uiState,
                                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                    onSelectCategory = { viewModel.selectCategory(it) },
                                    onCycleSort = { viewModel.cycleSortOrder() },
                                    onProductClick = { product ->
                                        navController.navigate(Routes.productDetail(product.id))
                                    },
                                    onAddToCart = { product ->
                                        viewModel.addToCart(product.id)
                                        showToast("تمت إضافة «${product.title}» إلى السلة")
                                    },
                                    onGoToCart = { navController.navigate(Routes.CART) },
                                )
                            }

                            composable(Routes.TIPS) {
                                TipsScreen(
                                    uiState = uiState,
                                    onArticleClick = { article ->
                                        navController.navigate(Routes.articleDetail(article.id))
                                    },
                                    onBookmarkClick = { id -> viewModel.toggleArticleBookmark(id) },
                                )
                            }

                            composable(Routes.ABOUT) {
                                AboutScreen(
                                    uiState = uiState,
                                    onGoToShop = { navigateTab(Routes.SHOP) },
                                    onCallClick = { dialDzitton(context) },
                                    onEmailClick = { emailDzitton(context) },
                                    onOpenWebsiteClick = { openUrl(context, DzittonRepository.BASE_URL) },
                                )
                            }

                            composable(Routes.CART) {
                                CartScreen(
                                    uiState = uiState,
                                    onLoadCommunes = { viewModel.loadCommunesIfNeeded() },
                                    onUpdateQuantity = { id, delta -> viewModel.updateCartQuantity(id, delta) },
                                    onRemoveItem = { id -> viewModel.removeFromCart(id) },
                                    onSubmitOrder = { name, phone, wilaya, city, addr, note, pay ->
                                        viewModel.submitOrder(name, phone, wilaya, city, addr, note, pay)
                                    },
                                    onResetOrderState = { viewModel.resetOrderState() },
                                    onGoToShop = {
                                        navController.popBackStack(Routes.HOME, inclusive = false)
                                        navigateTab(Routes.SHOP)
                                    },
                                    onNotify = { showToast(it) },
                                )
                            }

                            composable(
                                route = Routes.PRODUCT_DETAIL,
                                arguments = listOf(navArgument("productId") { type = NavType.StringType }),
                            ) { entry ->
                                val id = entry.arguments?.getString("productId").orEmpty()
                                val product = uiState.findProduct(id)
                                if (product != null) {
                                    ProductDetailScreen(
                                        product = product,
                                        quantityInCart = uiState.cartQuantities[product.id] ?: 0,
                                        onAddToCart = { qty ->
                                            viewModel.addToCart(product.id, qty)
                                            showToast("تمت إضافة $qty × «${product.title}» إلى السلة")
                                        },
                                        onGoToCart = { navController.navigate(Routes.CART) },
                                        onOpenInBrowser = { url -> openUrl(context, url) },
                                    )
                                }
                            }

                            composable(
                                route = Routes.ARTICLE_DETAIL,
                                arguments = listOf(navArgument("articleId") { type = NavType.IntType }),
                            ) { entry ->
                                val id = entry.arguments?.getInt("articleId") ?: 0
                                val article = uiState.findArticle(id)
                                if (article != null) {
                                    ArticleDetailScreen(
                                        article = article,
                                        isBookmarked = uiState.bookmarkedArticleIds.contains(article.id),
                                        onBookmarkClick = { viewModel.toggleArticleBookmark(article.id) },
                                        onGoToShop = {
                                            navController.popBackStack(Routes.HOME, inclusive = false)
                                            navigateTab(Routes.SHOP)
                                        },
                                        onOpenInBrowser = { url -> openUrl(context, url) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun dialDzitton(context: Context) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+213555019283")))
    }
}

private fun emailDzitton(context: Context) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:info@dzitton.dz")))
    }
}
