package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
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
import com.example.data.AppLanguage
import com.example.data.DzittonRepository
import com.example.data.ProductCategory
import com.example.data.ThemeMode
import com.example.ui.components.DzittonDrawerSheet
import com.example.ui.components.DzittonFloatingBottomBar
import com.example.ui.components.DzittonNavTab
import com.example.ui.components.DzittonTopBar
import com.example.ui.components.SettingsBottomSheet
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

@Composable
fun DzittonApp(
    viewModel: DzittonViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDark = when (uiState.themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val s = remember(uiState.language) { stringsFor(uiState.language) }
    val layoutDirection = if (uiState.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, uiState.readingTextSize) {
        Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale * uiState.readingTextSize.scale,
        )
    }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val topLevelTabs = remember(s) {
        listOf(
            DzittonNavTab(Routes.HOME, s.navHome, Icons.Filled.Home, Icons.Outlined.Home),
            DzittonNavTab(Routes.SHOP, s.navShop, Icons.Filled.Storefront, Icons.Outlined.Storefront),
            DzittonNavTab(Routes.TIPS, s.navTips, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
            DzittonNavTab(Routes.ABOUT, s.navAbout, Icons.Filled.Info, Icons.Outlined.Info),
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalDzStrings provides s,
        LocalDensity provides scaledDensity,
    ) {
        DzittonTheme(darkTheme = isDark) {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            val snackbarHostState = remember { SnackbarHostState() }
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            val context = LocalContext.current

            val isTopLevel = topLevelTabs.any { it.route == currentRoute }
            val isDrawerMode = uiState.useSideMenu

            LaunchedEffect(isDrawerMode, isTopLevel) {
                if ((!isDrawerMode || !isTopLevel) && drawerState.isOpen) {
                    drawerState.close()
                }
            }

            BackHandler(enabled = drawerState.isOpen) {
                scope.launch { drawerState.close() }
            }

            val topBarTitle = when {
                currentRoute == Routes.HOME -> "Dzitton"
                currentRoute == Routes.SHOP -> s.titleShop
                currentRoute == Routes.TIPS -> s.titleTips
                currentRoute == Routes.ABOUT -> s.titleAbout
                currentRoute == Routes.CART -> s.titleCart
                currentRoute?.startsWith("product/") == true -> s.titleProductDetail
                currentRoute?.startsWith("article/") == true -> s.titleArticleDetail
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

            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = isDrawerMode && isTopLevel,
                drawerContent = {
                    DzittonDrawerSheet(
                        tabs = topLevelTabs,
                        currentRoute = currentRoute,
                        cartCount = uiState.cartTotalCount,
                        onSelectTab = { route ->
                            scope.launch { drawerState.close() }
                            navigateTab(route)
                        },
                        onOpenCart = {
                            scope.launch { drawerState.close() }
                            if (currentRoute != Routes.CART) {
                                navController.navigate(Routes.CART) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onOpenSettings = {
                            scope.launch { drawerState.close() }
                            showSettingsSheet = true
                        },
                    )
                },
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp && !isDrawerMode
                    val showBottomBar = maxWidth < 600.dp && !isDrawerMode

                    Row(modifier = Modifier.fillMaxSize()) {
                        AnimatedVisibility(
                            visible = useNavRail && isTopLevel,
                            enter = expandHorizontally(spring(dampingRatio = 0.85f)) + fadeIn(tween(200)),
                            exit = shrinkHorizontally(tween(180)) + fadeOut(tween(150)),
                        ) {
                            Row(modifier = Modifier.fillMaxHeight()) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ) {
                                    Spacer(modifier = Modifier.weight(0.08f))
                                    topLevelTabs.forEach { tab ->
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
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                            ),
                                            modifier = Modifier.testTag("nav_rail_${tab.route}"),
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                                VerticalDivider(
                                    thickness = 0.75.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                                )
                            }
                        }

                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            topBar = {
                                DzittonTopBar(
                                    title = topBarTitle,
                                    cartCount = uiState.cartTotalCount,
                                    onSettingsClick = { showSettingsSheet = true },
                                    onCartClick = {
                                        if (currentRoute != Routes.CART) {
                                            navController.navigate(Routes.CART) {
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                    showBack = !isTopLevel,
                                    onBackClick = { navController.navigateUp() },
                                    showMenuButton = isDrawerMode && isTopLevel,
                                    onMenuClick = {
                                        scope.launch {
                                            if (drawerState.isOpen) drawerState.close() else drawerState.open()
                                        }
                                    },
                                )
                            },
                            bottomBar = {
                                AnimatedVisibility(
                                    visible = showBottomBar && isTopLevel,
                                    enter = expandVertically(spring(dampingRatio = 0.85f)) + fadeIn(tween(200)),
                                    exit = shrinkVertically(tween(180)) + fadeOut(tween(150)),
                                ) {
                                    DzittonFloatingBottomBar(
                                        tabs = topLevelTabs,
                                        currentRoute = currentRoute,
                                        onSelectTab = { navigateTab(it) },
                                    )
                                }
                            },
                        ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME,
                            modifier = Modifier.padding(innerPadding),
                            enterTransition = {
                                val isDetailTarget = targetState.destination.route in listOf(
                                    Routes.CART,
                                    Routes.PRODUCT_DETAIL,
                                    Routes.ARTICLE_DETAIL,
                                )
                                if (isDetailTarget) {
                                    slideIntoContainer(
                                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                                        animationSpec = spring(
                                            dampingRatio = 0.85f,
                                            stiffness = Spring.StiffnessMediumLow,
                                        ),
                                    ) + fadeIn(tween(220))
                                } else {
                                    fadeIn(tween(220)) + scaleIn(
                                        initialScale = 0.97f,
                                        animationSpec = tween(220),
                                    )
                                }
                            },
                            exitTransition = {
                                val isDetailTarget = targetState.destination.route in listOf(
                                    Routes.CART,
                                    Routes.PRODUCT_DETAIL,
                                    Routes.ARTICLE_DETAIL,
                                )
                                if (isDetailTarget) {
                                    slideOutOfContainer(
                                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                                        animationSpec = tween(220),
                                        targetOffset = { it / 4 },
                                    ) + fadeOut(tween(180))
                                } else {
                                    fadeOut(tween(160))
                                }
                            },
                            popEnterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                                    animationSpec = spring(
                                        dampingRatio = 0.85f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                    initialOffset = { it / 4 },
                                ) + fadeIn(tween(220))
                            },
                            popExitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                                    animationSpec = tween(220),
                                ) + fadeOut(tween(180))
                            },
                        ) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onNavigateToShop = {
                                        viewModel.selectCategory(ProductCategory.ALL)
                                        navigateTab(Routes.SHOP)
                                    },
                                    onNavigateToShopCategory = { category ->
                                        viewModel.selectCategory(category)
                                        navigateTab(Routes.SHOP)
                                    },
                                    onNavigateToTips = { navigateTab(Routes.TIPS) },
                                    onNavigateToAbout = { navigateTab(Routes.ABOUT) },
                                    onProductClick = { product ->
                                        navController.navigate(Routes.productDetail(product.id))
                                    },
                                    onAddToCart = { product ->
                                        viewModel.addToCart(product.id)
                                        showToast(s.addedToCartToast(product.title))
                                    },
                                    onToggleProductFavorite = { id -> viewModel.toggleProductFavorite(id) },
                                    onArticleClick = { article ->
                                        navController.navigate(Routes.articleDetail(article.id))
                                    },
                                    onBookmarkArticle = { id -> viewModel.toggleArticleBookmark(id) },
                                    onCallClick = { dialDzitton(context) },
                                    onEmailClick = { emailDzitton(context) },
                                    onRetrySync = { viewModel.refreshSiteContent() },
                                )
                            }

                            composable(Routes.SHOP) {
                                ShopScreen(
                                    uiState = uiState,
                                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                    onSelectCategory = { viewModel.selectCategory(it) },
                                    onToggleFavoritesOnly = { viewModel.setFavoritesOnly(it) },
                                    onCycleSort = { viewModel.cycleSortOrder() },
                                    onProductClick = { product ->
                                        navController.navigate(Routes.productDetail(product.id))
                                    },
                                    onAddToCart = { product ->
                                        viewModel.addToCart(product.id)
                                        showToast(s.addedToCartToast(product.title))
                                    },
                                    onToggleFavorite = { id -> viewModel.toggleProductFavorite(id) },
                                    onGoToCart = { navController.navigate(Routes.CART) },
                                    onRefreshSite = { viewModel.refreshSiteContent() },
                                )
                            }

                            composable(Routes.TIPS) {
                                TipsScreen(
                                    uiState = uiState,
                                    onArticleClick = { article ->
                                        navController.navigate(Routes.articleDetail(article.id))
                                    },
                                    onBookmarkClick = { id -> viewModel.toggleArticleBookmark(id) },
                                    onRefreshSite = { viewModel.refreshSiteContent() },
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
                                    onClearCart = { viewModel.clearCart() },
                                    onReorder = { record -> viewModel.reorderFromHistory(record) },
                                    onClearOrderHistory = { viewModel.clearOrderHistory() },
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
                                        isFavorite = uiState.favoriteProductIds.contains(product.id),
                                        relatedProducts = uiState.relatedProductsFor(product),
                                        cartQuantities = uiState.cartQuantities,
                                        favoriteProductIds = uiState.favoriteProductIds,
                                        onAddToCart = { qty ->
                                            viewModel.addToCart(product.id, qty)
                                            showToast(s.addedQtyToCartToast(qty, product.title))
                                        },
                                        onQuickAddRelated = { related ->
                                            viewModel.addToCart(related.id)
                                            showToast(s.addedToCartToast(related.title))
                                        },
                                        onToggleFavorite = { prodId -> viewModel.toggleProductFavorite(prodId) },
                                        onRelatedProductClick = { related ->
                                            navController.navigate(Routes.productDetail(related.id))
                                        },
                                        onShareClick = {
                                            shareItem(
                                                context = context,
                                                title = product.title,
                                                url = product.permalink.ifBlank { DzittonRepository.BASE_URL },
                                            )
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
                                        onShareClick = {
                                            shareItem(
                                                context = context,
                                                title = article.title,
                                                url = article.permalink.ifBlank { DzittonRepository.BASE_URL },
                                            )
                                        },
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

                    if (showSettingsSheet) {
                        SettingsBottomSheet(
                            themeMode = uiState.themeMode,
                            useSideMenu = uiState.useSideMenu,
                            selectedLanguage = uiState.language,
                            readingTextSize = uiState.readingTextSize,
                            isOnline = uiState.isOnline,
                            isRefreshing = uiState.isRefreshing,
                            isLiveSynced = uiState.siteContent.isLiveSynced,
                            lastSyncedAtMillis = uiState.lastSyncedAtMillis,
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onToggleSideMenu = { viewModel.setUseSideMenu(it) },
                            onSelectLanguage = { viewModel.setAppLanguage(it) },
                            onSelectReadingTextSize = { viewModel.setReadingTextSize(it) },
                            onRefreshSite = { viewModel.refreshSiteContent() },
                            onOpenWebsite = { openUrl(context, DzittonRepository.BASE_URL) },
                            onDismiss = { showSettingsSheet = false },
                        )
                    }
                }
            }
        }
    }
}

private fun shareItem(context: Context, title: String, url: String) {
    runCatching {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n$url")
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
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

