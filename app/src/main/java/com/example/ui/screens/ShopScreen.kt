package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DzProduct
import com.example.data.ProductCategory
import com.example.ui.DzittonUiState
import com.example.ui.LocalDzStrings
import com.example.ui.components.DzProductCard
import com.example.ui.components.DzittonPullToRefreshBox
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassIconSurface
import com.example.ui.components.formatPrice
import com.example.ui.components.pressScale
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.OliveDeep

@Composable
fun ShopScreen(
    uiState: DzittonUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (ProductCategory) -> Unit,
    onToggleFavoritesOnly: (Boolean) -> Unit,
    onCycleSort: () -> Unit,
    onProductClick: (DzProduct) -> Unit,
    onAddToCart: (DzProduct) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onGoToCart: () -> Unit,
    onRefreshSite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val products = uiState.filteredProducts
    val sortInteraction = remember { MutableInteractionSource() }
    val stickyCartInteraction = remember { MutableInteractionSource() }

    DzittonPullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefreshSite,
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
        ) {
            // Search & Filters Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_search_input"),
                    placeholder = {
                        Text(s.searchPlaceholder)
                    },
                    leadingIcon = {
                        LiquidGlassIconSurface(
                            size = 32.dp,
                            elevation = 1.dp,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = s.cdSearch,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = uiState.searchQuery.isNotEmpty(),
                            enter = fadeIn(tween(150)),
                            exit = fadeOut(tween(150)),
                        ) {
                            LiquidGlassIconButton(
                                onClick = { onSearchQueryChange("") },
                                icon = Icons.Filled.Clear,
                                contentDescription = s.cdClearSearch,
                                orbSize = 32.dp,
                                iconSize = 16.dp,
                                testTagName = "clear_search_button",
                            )
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ProductCategory.entries.forEach { category ->
                            val selected = uiState.selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = {
                                    Text(
                                        text = s.categoryLabel(category),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.testTag("category_chip_${category.name}"),
                            )
                        }
                        FilterChip(
                            selected = uiState.showFavoritesOnly,
                            onClick = { onToggleFavoritesOnly(!uiState.showFavoritesOnly) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = s.shopFavoritesFilterFormat(uiState.favoriteProductIds.size),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor = OliveDeep,
                                selectedLeadingIconColor = OliveDeep,
                            ),
                            modifier = Modifier.testTag("shop_favorites_filter_chip"),
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = onCycleSort,
                        interactionSource = sortInteraction,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .pressScale(sortInteraction, pressedScale = 0.94f)
                            .testTag("shop_sort_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = s.cdSort,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        AnimatedContent(
                            targetState = s.sortOrderLabel(uiState.sortOrder),
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "sort_label",
                        ) { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = products.isEmpty(),
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                modifier = Modifier.weight(1f),
                label = "shop_content_state",
            ) { isEmpty ->
                if (isEmpty) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LiquidGlassIconSurface(
                                size = 76.dp,
                                selected = true,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Inventory2,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = s.noMatchingProductsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = s.noMatchingProductsSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(
                                onClick = {
                                    onSearchQueryChange("")
                                    onSelectCategory(ProductCategory.ALL)
                                    onToggleFavoritesOnly(false)
                                },
                                modifier = Modifier.testTag("reset_shop_filters_button"),
                            ) {
                                Text(s.resetFilters)
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 165.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 6.dp,
                            bottom = if (uiState.cartTotalCount > 0) 96.dp else 20.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(products, key = { it.id }) { product ->
                            DzProductCard(
                                product = product,
                                quantityInCart = uiState.cartQuantities[product.id] ?: 0,
                                onProductClick = { onProductClick(product) },
                                onAddToCart = { onAddToCart(product) },
                                isFavorite = uiState.favoriteProductIds.contains(product.id),
                                onToggleFavorite = { onToggleFavorite(product.id) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(220),
                                    fadeOutSpec = tween(160),
                                    placementSpec = spring(
                                        dampingRatio = 0.8f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Sticky Cart Summary Bar
        AnimatedVisibility(
            visible = uiState.cartTotalCount > 0,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                initialOffsetY = { it },
            ) + fadeIn(tween(220)),
            exit = slideOutVertically(
                animationSpec = tween(180),
                targetOffsetY = { it },
            ) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = OliveDeep,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        AnimatedContent(
                            targetState = uiState.cartTotalCount,
                            transitionSpec = {
                                (slideInVertically { it / 2 } + fadeIn(tween(180))) togetherWith
                                    (slideOutVertically { -it / 2 } + fadeOut(tween(120)))
                            },
                            label = "sticky_cart_count",
                        ) { count ->
                            Text(
                                text = s.itemsInCartFormat(count),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            )
                        }
                        AnimatedContent(
                            targetState = uiState.cartSubtotalDzd,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "sticky_cart_subtotal",
                        ) { subtotal ->
                            Text(
                                text = formatPrice(subtotal),
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Button(
                        onClick = onGoToCart,
                        interactionSource = stickyCartInteraction,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = OliveDeep,
                        ),
                        modifier = Modifier
                            .pressScale(stickyCartInteraction, pressedScale = 0.94f)
                            .testTag("shop_go_to_cart_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCartCheckout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.goToCart)
                    }
                }
            }
        }
    }
    }
}

