package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DzArticle
import com.example.data.DzProduct
import com.example.ui.LocalDzStrings
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.OliveDeep
import java.text.NumberFormat
import java.util.Locale

fun formatDzd(amount: Int, suffix: String = "د.ج"): String {
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
    return "$formatted $suffix"
}

@Composable
fun formatPrice(amount: Int): String = formatDzd(amount, LocalDzStrings.current.currencySuffix)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DzittonPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val pullState = rememberPullToRefreshState()
    var userPulledToRefresh by remember { mutableStateOf(false) }

    LaunchedEffect(userPulledToRefresh, isRefreshing) {
        if (userPulledToRefresh && !isRefreshing) {
            delay(250)
            userPulledToRefresh = false
        }
    }

    val showIndicatorRefreshing = userPulledToRefresh && isRefreshing

    PullToRefreshBox(
        isRefreshing = showIndicatorRefreshing,
        onRefresh = {
            userPulledToRefresh = true
            onRefresh()
        },
        state = pullState,
        modifier = modifier,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = showIndicatorRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                color = GoldAccent,
            )
        },
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DzittonTopBar(
    title: String,
    cartCount: Int,
    onSettingsClick: () -> Unit,
    onCartClick: () -> Unit,
    showBack: Boolean = false,
    onBackClick: () -> Unit = {},
    showMenuButton: Boolean = false,
    onMenuClick: () -> Unit = {},
) {
    val s = LocalDzStrings.current

    Column {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
            navigationIcon = {
                when {
                    showBack -> {
                        LiquidGlassIconButton(
                            onClick = onBackClick,
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = s.cdBack,
                            testTagName = "top_back_button",
                        )
                    }
                    showMenuButton -> {
                        LiquidGlassIconButton(
                            onClick = onMenuClick,
                            icon = Icons.Filled.Menu,
                            contentDescription = s.cdOpenMenu,
                            testTagName = "menu_drawer_button",
                        )
                    }
                    else -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 12.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.7f)),
                                shadowElevation = 2.dp,
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_dzitton_logo_1796342474783),
                                    contentDescription = s.cdLogo,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                        }
                    }
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!showBack && showMenuButton) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(1.25.dp, GoldAccent.copy(alpha = 0.7f)),
                            shadowElevation = 1.dp,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_dzitton_logo_1796342474783),
                                contentDescription = s.cdLogo,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                    AnimatedContent(
                        targetState = title,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically { it / 4 }) togetherWith
                                (fadeOut(tween(150)) + slideOutVertically { -it / 4 })
                        },
                        label = "topbar_title",
                    ) { animatedTitle ->
                        Text(
                            text = animatedTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            actions = {
                LiquidGlassIconButton(
                    onClick = onSettingsClick,
                    icon = Icons.Filled.Settings,
                    contentDescription = s.cdSettings,
                    testTagName = "settings_button",
                )

                LiquidGlassCartButton(
                    cartCount = cartCount,
                    contentDescription = s.cdCart,
                    onClick = onCartClick,
                )

                Spacer(modifier = Modifier.width(6.dp))
            },
        )
        HorizontalDivider(
            thickness = 0.75.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        )
    }
}

@Composable
private fun LiquidGlassCartButton(
    cartCount: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hasItems = cartCount > 0
    val displayCount = if (cartCount > 99) "99+" else cartCount.toString()

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pressScale(interactionSource, pressedScale = 0.92f)
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 28.dp),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 2.dp)
            .testTag("top_cart_button"),
        contentAlignment = Alignment.Center,
    ) {
        if (!hasItems) {
            LiquidGlassIconSurface(
                size = 38.dp,
                selected = false,
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBag,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp),
                )
            }
        } else {
            LiquidGlassCapsule(
                shape = RoundedCornerShape(999.dp),
                accentColor = GoldAccent,
                elevation = 3.dp,
                modifier = Modifier
                    .height(38.dp)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = 0.72f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .height(38.dp)
                        .padding(start = 10.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = contentDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = GoldAccent,
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.70f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.defaultMinSize(minWidth = 22.dp, minHeight = 22.dp),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = displayCount,
                                transitionSpec = {
                                    (slideInVertically { it / 2 } + fadeIn()) togetherWith
                                        (slideOutVertically { -it / 2 } + fadeOut())
                                },
                                label = "cart_pill_count",
                            ) { countText ->
                                Text(
                                    text = countText,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum",
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    ),
                                    color = OliveDeep,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    eyebrow: String? = null,
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(GoldAccent),
                    )
                    Text(
                        text = eyebrow,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.testTag("section_action_$title"),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
fun DzProductCard(
    product: DzProduct,
    quantityInCart: Int,
    onProductClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
) {
    val s = LocalDzStrings.current
    val cardInteraction = remember { MutableInteractionSource() }
    val btnInteraction = remember { MutableInteractionSource() }
    val inCart = quantityInCart > 0
    val favScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "product_fav_bounce",
    )

    val borderColor by animateColorAsState(
        targetValue = if (inCart) GoldAccent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline,
        animationSpec = tween(250),
        label = "card_border",
    )
    val elevation by animateDpAsState(
        targetValue = if (inCart) 4.dp else 1.5.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_elevation",
    )

    Card(
        modifier = modifier
            .pressScale(cardInteraction)
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                interactionSource = cardInteraction,
                indication = androidx.compose.material3.ripple(),
                onClick = onProductClick,
            )
            .testTag("product_card_${product.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(if (inCart) 1.5.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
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
                        .height(44.dp)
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
                        .padding(8.dp),
                ) {
                    Text(
                        text = s.categoryLabel(product.category),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                if (onToggleFavorite != null) {
                    LiquidGlassIconButton(
                        onClick = onToggleFavorite,
                        icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) s.favRemove else s.favAdd,
                        orbSize = 36.dp,
                        iconSize = 18.dp,
                        accentColor = if (isFavorite) Color(0xFFD84339) else GoldAccent,
                        iconTint = if (isFavorite) Color(0xFFFF5A4E) else Color.White,
                        overPhoto = true,
                        selected = isFavorite,
                        testTagName = "favorite_product_${product.id}",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .graphicsLayer {
                                scaleX = favScale
                                scaleY = favScale
                            },
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = inCart,
                    enter = scaleIn(spring(dampingRatio = 0.48f)) + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = OliveDeep,
                        shadowElevation = 2.dp,
                    ) {
                        AnimatedContent(
                            targetState = quantityInCart,
                            transitionSpec = {
                                (scaleIn(spring(dampingRatio = 0.55f)) + fadeIn()) togetherWith fadeOut()
                            },
                            label = "qty_badge",
                        ) { qty ->
                            Text(
                                text = "×$qty",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formatPrice(product.priceDzd),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onAddToCart,
                interactionSource = btnInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(btnInteraction, pressedScale = 0.94f)
                    .testTag("add_to_cart_${product.id}"),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = OliveDeep,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                AnimatedContent(
                    targetState = inCart,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "add_btn_label",
                ) { alreadyInCart ->
                    Text(
                        text = if (alreadyInCart) s.addMore else s.addToCart,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun DzArticleCard(
    article: DzArticle,
    isBookmarked: Boolean,
    onArticleClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val cardInteraction = remember { MutableInteractionSource() }
    val bookmarkScale by animateFloatAsState(
        targetValue = if (isBookmarked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "bookmark_bounce",
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(cardInteraction)
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                interactionSource = cardInteraction,
                indication = androidx.compose.material3.ripple(),
                onClick = onArticleClick,
            )
            .testTag("article_card_${article.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
    ) {
        Column {
            if (!article.imageUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)),
                                ),
                            ),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = OliveDeep.copy(alpha = 0.88f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp),
                    ) {
                        Text(
                            text = "${article.readMinutes} ${s.readMinutesSuffix}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = article.dateFormatted,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                    )
                    LiquidGlassIconButton(
                        onClick = onBookmarkClick,
                        icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) s.bookmarkRemove else s.bookmarkAdd,
                        orbSize = 36.dp,
                        iconSize = 18.dp,
                        selected = isBookmarked,
                        iconTint = if (isBookmarked) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        testTagName = "bookmark_article_${article.id}",
                        modifier = Modifier.graphicsLayer {
                            scaleX = bookmarkScale
                            scaleY = bookmarkScale
                        },
                    )
                }

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = article.excerpt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

