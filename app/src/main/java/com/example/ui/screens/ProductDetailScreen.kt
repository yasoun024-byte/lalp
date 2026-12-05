package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DzProduct
import com.example.ui.LocalDzStrings
import com.example.ui.components.DzProductCard
import com.example.ui.components.LiquidGlassCapsule
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassIconSurface
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.ZoomableImageDialog
import com.example.ui.components.formatPrice
import com.example.ui.components.pressScale
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.OliveDeep

@Composable
fun ProductDetailScreen(
    product: DzProduct,
    quantityInCart: Int,
    isFavorite: Boolean,
    relatedProducts: List<DzProduct>,
    cartQuantities: Map<String, Int>,
    favoriteProductIds: Set<String>,
    onAddToCart: (Int) -> Unit,
    onQuickAddRelated: (DzProduct) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRelatedProductClick: (DzProduct) -> Unit,
    onShareClick: () -> Unit,
    onGoToCart: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    var selectedQty by remember(product.id) { mutableIntStateOf(1) }
    var showImageZoom by remember(product.id) { mutableStateOf(false) }
    val addBtnInteraction = remember { MutableInteractionSource() }
    val goToCartInteraction = remember { MutableInteractionSource() }
    val imageInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Product Image (tap to zoom + favorite button)
            StaggeredReveal(index = 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.1f)
                        .clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(
                            interactionSource = imageInteraction,
                            indication = ripple(),
                            onClick = { showImageZoom = true },
                        )
                        .testTag("detail_product_image"),
                ) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f)),
                                ),
                            ),
                    )

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.94f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                    ) {
                        Text(
                            text = s.categoryLabel(product.category),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    LiquidGlassIconButton(
                        onClick = { onToggleFavorite(product.id) },
                        icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) s.favRemove else s.favAdd,
                        orbSize = 42.dp,
                        iconSize = 21.dp,
                        accentColor = if (isFavorite) Color(0xFFD84339) else GoldAccent,
                        iconTint = if (isFavorite) Color(0xFFFF5A4E) else Color.White,
                        overPhoto = true,
                        selected = isFavorite,
                        testTagName = "detail_favorite_button",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                    )

                    LiquidGlassCapsule(
                        shape = RoundedCornerShape(999.dp),
                        overPhoto = true,
                        elevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ZoomIn,
                                contentDescription = s.cdZoomImage,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = s.zoomHintLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            // Title, Share & Price
            StaggeredReveal(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )
                        LiquidGlassIconButton(
                            onClick = onShareClick,
                            icon = Icons.Filled.Share,
                            contentDescription = s.cdShare,
                            orbSize = 40.dp,
                            iconSize = 19.dp,
                            iconTint = MaterialTheme.colorScheme.primary,
                            testTagName = "detail_share_button",
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = formatPrice(product.priceDzd),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                        )
                        AnimatedVisibility(
                            visible = quantityInCart > 0,
                            enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(),
                            exit = scaleOut() + fadeOut(),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = s.inCartFormat(quantityInCart),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Trust info strip
            StaggeredReveal(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LiquidGlassIconSurface(
                                size = 30.dp,
                                selected = true,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Payments,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.codOrCcpBadge,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LiquidGlassIconSurface(
                                size = 30.dp,
                                selected = true,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.delivery69WilayasBadge,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            // Quantity & Add to Cart Card
            StaggeredReveal(index = 3) {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = s.requestedQuantity,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                LiquidGlassIconButton(
                                    onClick = { if (selectedQty > 1) selectedQty-- },
                                    icon = Icons.Filled.Remove,
                                    contentDescription = s.cdDecreaseQty,
                                    orbSize = 40.dp,
                                    iconSize = 20.dp,
                                    testTagName = "detail_qty_decrease",
                                )
                                AnimatedContent(
                                    targetState = selectedQty,
                                    transitionSpec = {
                                        if (targetState > initialState) {
                                            (slideInVertically { -it } + fadeIn()) togetherWith
                                                (slideOutVertically { it } + fadeOut())
                                        } else {
                                            (slideInVertically { it } + fadeIn()) togetherWith
                                                (slideOutVertically { -it } + fadeOut())
                                        }
                                    },
                                    label = "detail_qty_counter",
                                ) { qty ->
                                    Text(
                                        text = qty.toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                    )
                                }
                                LiquidGlassIconButton(
                                    onClick = { if (selectedQty < 99) selectedQty++ },
                                    icon = Icons.Filled.Add,
                                    contentDescription = s.cdIncreaseQty,
                                    orbSize = 40.dp,
                                    iconSize = 20.dp,
                                    testTagName = "detail_qty_increase",
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onAddToCart(selectedQty) },
                                interactionSource = addBtnInteraction,
                                modifier = Modifier
                                    .weight(1f)
                                    .pressScale(addBtnInteraction, pressedScale = 0.95f)
                                    .testTag("detail_add_to_cart_button"),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = OliveDeep,
                                ),
                            ) {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                AnimatedContent(
                                    targetState = product.priceDzd * selectedQty,
                                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                                    label = "detail_add_price",
                                ) { total ->
                                    Text(s.addToCartWithPrice(formatPrice(total)))
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = quantityInCart > 0,
                            enter = expandVertically(spring(dampingRatio = 0.8f)) + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            OutlinedButton(
                                onClick = onGoToCart,
                                interactionSource = goToCartInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pressScale(goToCartInteraction, pressedScale = 0.96f)
                                    .testTag("detail_open_cart_button"),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(s.proceedToCartCheckout)
                            }
                        }
                    }
                }
            }

            // Full Description
            StaggeredReveal(index = 4) {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = s.productDetailsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = product.fullDesc.ifBlank { product.shortDesc },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        if (product.highlights.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            product.highlights.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier
                                            .padding(top = 3.dp)
                                            .size(16.dp),
                                    )
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (product.permalink.isNotBlank()) {
                StaggeredReveal(index = 5) {
                    OutlinedButton(
                        onClick = { onOpenInBrowser(product.permalink) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("detail_open_website_button"),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.openProductOnWebsite)
                    }
                }
            }

            if (relatedProducts.isNotEmpty()) {
                StaggeredReveal(index = 6) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            eyebrow = s.relatedProductsEyebrow,
                            title = s.relatedProductsTitle,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(relatedProducts, key = { it.id }) { related ->
                                DzProductCard(
                                    product = related,
                                    quantityInCart = cartQuantities[related.id] ?: 0,
                                    onProductClick = { onRelatedProductClick(related) },
                                    onAddToCart = { onQuickAddRelated(related) },
                                    isFavorite = favoriteProductIds.contains(related.id),
                                    onToggleFavorite = { onToggleFavorite(related.id) },
                                    modifier = Modifier.width(188.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showImageZoom) {
        ZoomableImageDialog(
            imageUrl = product.imageUrl,
            contentDescription = product.title,
            onDismiss = { showImageZoom = false },
        )
    }
}

