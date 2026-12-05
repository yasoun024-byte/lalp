package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DzArticle
import com.example.ui.DzittonUiState
import com.example.ui.LocalDzStrings
import com.example.ui.components.DzArticleCard
import com.example.ui.components.DzittonPullToRefreshBox
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassIconSurface
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.pressScale
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.OliveDeep

@Composable
fun TipsScreen(
    uiState: DzittonUiState,
    onArticleClick: (DzArticle) -> Unit,
    onBookmarkClick: (Int) -> Unit,
    onRefreshSite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    var showSavedOnly by remember { mutableStateOf(false) }

    val articles = if (showSavedOnly) {
        uiState.siteContent.articles.filter { uiState.bookmarkedArticleIds.contains(it.id) }
    } else {
        uiState.siteContent.articles
    }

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
                .widthIn(max = 860.dp),
        ) {
            StaggeredReveal(index = 0) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = s.tipsEyebrow,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = s.tipsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = s.tipsHeaderSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showSavedOnly,
                            onClick = { showSavedOnly = false },
                            label = { Text(s.allArticlesFormat(uiState.siteContent.articles.size)) },
                            modifier = Modifier.testTag("tips_filter_all"),
                        )
                        FilterChip(
                            selected = showSavedOnly,
                            onClick = { showSavedOnly = true },
                            label = { Text(s.savedArticlesFormat(uiState.bookmarkedArticleIds.size)) },
                            modifier = Modifier.testTag("tips_filter_saved"),
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = articles.isEmpty(),
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                modifier = Modifier.weight(1f),
                label = "tips_list_state",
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
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = s.noSavedArticlesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = s.noSavedArticlesSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(articles, key = { it.id }) { article ->
                            DzArticleCard(
                                article = article,
                                isBookmarked = uiState.bookmarkedArticleIds.contains(article.id),
                                onArticleClick = { onArticleClick(article) },
                                onBookmarkClick = { onBookmarkClick(article.id) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(220),
                                    fadeOutSpec = tween(160),
                                    placementSpec = spring(
                                        dampingRatio = 0.82f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                ),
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
fun ArticleDetailScreen(
    article: DzArticle,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onShareClick: () -> Unit,
    onGoToShop: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val bookmarkScale by animateFloatAsState(
        targetValue = if (isBookmarked) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "detail_bookmark_bounce",
    )
    val shopInteraction = remember { MutableInteractionSource() }
    val browserInteraction = remember { MutableInteractionSource() }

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
            if (!article.imageUrl.isNullOrBlank()) {
                StaggeredReveal(index = 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(MaterialTheme.shapes.large)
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
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f)),
                                    ),
                                ),
                        )
                    }
                }
            }

            StaggeredReveal(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = "${article.dateFormatted}  •  ${article.readMinutes} ${s.readMinutesSuffix}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LiquidGlassIconButton(
                                onClick = onShareClick,
                                icon = Icons.Filled.Share,
                                contentDescription = s.cdShare,
                                orbSize = 38.dp,
                                iconSize = 18.dp,
                                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                testTagName = "article_share_button",
                            )
                            LiquidGlassIconButton(
                                onClick = onBookmarkClick,
                                icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) s.bookmarkRemove else s.bookmarkAdd,
                                orbSize = 38.dp,
                                iconSize = 18.dp,
                                selected = isBookmarked,
                                iconTint = if (isBookmarked) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                testTagName = "article_detail_bookmark_button",
                                modifier = Modifier.graphicsLayer {
                                    scaleX = bookmarkScale
                                    scaleY = bookmarkScale
                                },
                            )
                        }
                    }

                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            StaggeredReveal(index = 2) {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        article.paragraphs.forEach { block ->
                            when {
                                block.isHeading -> {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = block.text,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                block.isBullet -> {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 9.dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(GoldAccent),
                                        )
                                        Text(
                                            text = block.text,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                else -> {
                                    Text(
                                        text = block.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            StaggeredReveal(index = 3) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onGoToShop,
                        interactionSource = shopInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressScale(shopInteraction, pressedScale = 0.96f)
                            .testTag("article_go_to_shop_button"),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = OliveDeep,
                        ),
                    ) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.browseDzittonProducts, fontWeight = FontWeight.Bold)
                    }

                    if (article.permalink.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onOpenInBrowser(article.permalink) },
                            interactionSource = browserInteraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .pressScale(browserInteraction, pressedScale = 0.96f)
                                .testTag("article_open_website_button"),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.readArticleOnWebsite)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

