package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DzArticle
import com.example.data.DzProduct
import com.example.data.ProductCategory
import com.example.ui.DzittonUiState
import com.example.ui.LocalDzStrings
import com.example.ui.components.DzArticleCard
import com.example.ui.components.DzProductCard
import com.example.ui.components.DzittonPullToRefreshBox
import com.example.ui.components.LiquidGlassCapsule
import com.example.ui.components.LiquidGlassIconSurface
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.pressScale
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.OliveDeep
import com.example.ui.theme.SuccessGreen

@Composable
fun HomeScreen(
    uiState: DzittonUiState,
    onNavigateToShop: () -> Unit,
    onNavigateToShopCategory: (ProductCategory) -> Unit = { onNavigateToShop() },
    onNavigateToTips: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onProductClick: (DzProduct) -> Unit,
    onAddToCart: (DzProduct) -> Unit,
    onToggleProductFavorite: (String) -> Unit,
    onArticleClick: (DzArticle) -> Unit,
    onBookmarkArticle: (Int) -> Unit,
    onCallClick: () -> Unit,
    onEmailClick: () -> Unit,
    onRetrySync: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val content = uiState.siteContent
    val pillarIcons = listOf(
        Icons.Filled.Verified,
        Icons.Filled.Spa,
        Icons.Filled.Thermostat,
        Icons.Filled.Public,
    )

    DzittonPullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRetrySync,
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                AnimatedVisibility(
                    visible = !uiState.syncError.isNullOrBlank(),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = uiState.syncError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = onRetrySync,
                                modifier = Modifier.testTag("home_retry_sync_button"),
                            ) {
                                Text(s.retrySync)
                            }
                        }
                    }
                }
            }

            // Hero Section + Quick Category Shortcuts
            item {
                StaggeredReveal(index = 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HeroBanner(
                            isLiveSynced = content.isLiveSynced,
                            isRefreshing = uiState.isRefreshing,
                            onShopClick = onNavigateToShop,
                            onStoryClick = onNavigateToAbout,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        QuickCategoryShortcutsRow(
                            onSelectCategory = onNavigateToShopCategory,
                            onOpenTips = onNavigateToTips,
                        )
                    }
                }
            }

            // Featured Products Carousel
            item {
                StaggeredReveal(index = 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            eyebrow = s.featuredEyebrow,
                            title = s.featuredTitle,
                            actionLabel = s.viewAll,
                            onActionClick = onNavigateToShop,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(content.products, key = { it.id }) { product ->
                                DzProductCard(
                                    product = product,
                                    quantityInCart = uiState.cartQuantities[product.id] ?: 0,
                                    onProductClick = { onProductClick(product) },
                                    onAddToCart = { onAddToCart(product) },
                                    isFavorite = uiState.favoriteProductIds.contains(product.id),
                                    onToggleFavorite = { onToggleProductFavorite(product.id) },
                                    modifier = Modifier.width(196.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Story Spotlight
            item {
                StaggeredReveal(index = 2) {
                    StorySpotlightCard(
                        storyLead = content.aboutParagraphs.firstOrNull().orEmpty(),
                        onReadMoreClick = onNavigateToAbout,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // Quality Standards
            item {
                StaggeredReveal(index = 3) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            eyebrow = s.qualityEyebrow,
                            title = s.qualityTitle,
                        )
                        val pairs = content.qualityPillars.chunked(2)
                        pairs.forEachIndexed { rowIndex, rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowItems.forEachIndexed { colIndex, pillar ->
                                    val icon = pillarIcons[(rowIndex * 2 + colIndex) % pillarIcons.size]
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.medium,
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(3.dp)
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(
                                                                GoldAccent,
                                                                GoldLight,
                                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                                            ),
                                                        ),
                                                    ),
                                            )
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    LiquidGlassIconSurface(
                                                        size = 36.dp,
                                                        selected = true,
                                                    ) {
                                                        Icon(
                                                            imageVector = icon,
                                                            contentDescription = null,
                                                            tint = GoldAccent,
                                                            modifier = Modifier.size(18.dp),
                                                        )
                                                    }
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                                        shape = RoundedCornerShape(999.dp),
                                                    ) {
                                                        Text(
                                                            text = pillar.badge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Text(
                                                    text = pillar.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = pillar.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 4,
                                                    overflow = TextOverflow.Ellipsis,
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

            // Tips & Benefits Preview
            item {
                StaggeredReveal(index = 4) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            eyebrow = s.tipsEyebrow,
                            title = s.tipsTitle,
                            actionLabel = s.more,
                            onActionClick = onNavigateToTips,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            content.articles.take(3).forEach { article ->
                                DzArticleCard(
                                    article = article,
                                    isBookmarked = uiState.bookmarkedArticleIds.contains(article.id),
                                    onArticleClick = { onArticleClick(article) },
                                    onBookmarkClick = { onBookmarkArticle(article.id) },
                                )
                            }
                        }
                    }
                }
            }

            // Customer Testimonials
            item {
                StaggeredReveal(index = 5) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            eyebrow = s.testimonialsEyebrow,
                            title = s.testimonialsTitle,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(content.testimonials) { t ->
                                Card(
                                    modifier = Modifier.width(276.dp),
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(GoldAccent, GoldLight, GoldAccent.copy(alpha = 0.4f)),
                                                    ),
                                                ),
                                        )
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Icon(
                                                imageVector = Icons.Filled.FormatQuote,
                                                contentDescription = null,
                                                tint = GoldAccent,
                                                modifier = Modifier.size(28.dp),
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = t.quote,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "${t.author} • ${t.role}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Contact Footer Card
            item {
                StaggeredReveal(index = 6) {
                    HomeContactFooter(
                        onCallClick = onCallClick,
                        onEmailClick = onEmailClick,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun HeroBanner(
    isLiveSynced: Boolean,
    isRefreshing: Boolean,
    onShopClick: () -> Unit,
    onStoryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val shopInteraction = remember { MutableInteractionSource() }
    val storyInteraction = remember { MutableInteractionSource() }
    val infiniteTransition = rememberInfiniteTransition(label = "hero_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "live_dot_alpha",
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(344.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_grove_1796342474963),
                contentDescription = s.heroTitle,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                OliveDeep.copy(alpha = 0.22f),
                                OliveDeep.copy(alpha = 0.74f),
                                OliveDeep.copy(alpha = 0.96f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = GoldAccent.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            if (isLiveSynced || isRefreshing) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .graphicsLayer { alpha = pulseAlpha }
                                        .clip(CircleShape)
                                        .background(if (isRefreshing) GoldLight else SuccessGreen),
                                )
                            }
                            Text(
                                text = when {
                                    isRefreshing -> s.heroBadgeRefreshing
                                    isLiveSynced -> s.heroBadgeSynced
                                    else -> s.heroBadgeDefault
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = s.heroTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = s.heroSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onShopClick,
                        interactionSource = shopInteraction,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = OliveDeep,
                        ),
                        modifier = Modifier
                            .pressScale(shopInteraction, pressedScale = 0.95f)
                            .testTag("hero_shop_now_button"),
                    ) {
                        Text(
                            text = s.heroShopNow,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    OutlinedButton(
                        onClick = onStoryClick,
                        interactionSource = storyInteraction,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, GoldLight),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight),
                        modifier = Modifier
                            .pressScale(storyInteraction, pressedScale = 0.95f)
                            .testTag("hero_story_button"),
                    ) {
                        Text(
                            text = s.heroOurStory,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TrustBadgeChip(
                        icon = Icons.Filled.Payments,
                        label = s.trustCod,
                        modifier = Modifier.weight(1f),
                    )
                    TrustBadgeChip(
                        icon = Icons.Filled.LocalShipping,
                        label = s.trustWilayas,
                        modifier = Modifier.weight(1f),
                    )
                    TrustBadgeChip(
                        icon = Icons.Filled.Verified,
                        label = s.trustExtraVirgin,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private data class QuickShortcutItem(
    val tag: String,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

@Composable
private fun QuickCategoryShortcutsRow(
    onSelectCategory: (ProductCategory) -> Unit,
    onOpenTips: () -> Unit,
) {
    val s = LocalDzStrings.current
    val items = listOf(
        QuickShortcutItem(
            tag = "quick_cat_olive_oil",
            label = s.homeQuickOil,
            icon = Icons.Filled.WaterDrop,
            onClick = { onSelectCategory(ProductCategory.OLIVE_OIL) },
        ),
        QuickShortcutItem(
            tag = "quick_cat_care_gifts",
            label = s.homeQuickCare,
            icon = Icons.Filled.CardGiftcard,
            onClick = { onSelectCategory(ProductCategory.CARE_AND_GIFTS) },
        ),
        QuickShortcutItem(
            tag = "quick_cat_all",
            label = s.homeQuickAll,
            icon = Icons.Filled.Storefront,
            onClick = { onSelectCategory(ProductCategory.ALL) },
        ),
        QuickShortcutItem(
            tag = "quick_cat_tips",
            label = s.homeQuickTips,
            icon = Icons.Filled.MenuBook,
            onClick = onOpenTips,
        ),
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(items, key = { it.tag }) { item ->
            val interactionSource = remember { MutableInteractionSource() }
            LiquidGlassCapsule(
                modifier = Modifier
                    .pressScale(interactionSource, pressedScale = 0.95f)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(),
                        onClick = item.onClick,
                    )
                    .testTag(item.tag),
                shape = RoundedCornerShape(999.dp),
                elevation = 3.dp,
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LiquidGlassIconSurface(
                        size = 32.dp,
                        selected = true,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrustBadgeChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    LiquidGlassCapsule(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        overPhoto = true,
        elevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldLight,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StorySpotlightCard(
    storyLead: String,
    onReadMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val interaction = remember { MutableInteractionSource() }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .clip(MaterialTheme.shapes.large)
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClick = onReadMoreClick,
            )
            .testTag("story_spotlight_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_olive_heritage_1796342489137),
                    contentDescription = s.storyTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, OliveDeep.copy(alpha = 0.45f)),
                            ),
                        ),
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Spa,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.storyEyebrow,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = s.storyTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = storyLead,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = s.readMoreStory,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeContactFooter(
    onCallClick: () -> Unit,
    onEmailClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val callInteraction = remember { MutableInteractionSource() }
    val emailInteraction = remember { MutableInteractionSource() }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = OliveDeep),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiquidGlassIconSurface(
                    size = 34.dp,
                    overPhoto = true,
                    selected = true,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = s.footerTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldLight,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.footerSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onCallClick,
                    interactionSource = callInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .pressScale(callInteraction, pressedScale = 0.95f)
                        .testTag("home_call_button"),
                    border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                ) {
                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.callUs, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onEmailClick,
                    interactionSource = emailInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .pressScale(emailInteraction, pressedScale = 0.95f)
                        .testTag("home_email_button"),
                    border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.emailUs, maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = s.footerLocation,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }
        }
    }
}

