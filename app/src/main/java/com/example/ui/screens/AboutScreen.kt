package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.DzittonUiState
import com.example.ui.LocalDzStrings
import com.example.ui.components.LiquidGlassIconSurface
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.formatPrice
import com.example.ui.components.pressScale
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.OliveDeep

@Composable
fun AboutScreen(
    uiState: DzittonUiState,
    onGoToShop: () -> Unit,
    onCallClick: () -> Unit,
    onEmailClick: () -> Unit,
    onOpenWebsiteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalDzStrings.current
    val content = uiState.siteContent
    val rates = content.shipping.ratesByZone
    val shopInteraction = remember { MutableInteractionSource() }
    val websiteInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Story Banner
            item {
                StaggeredReveal(index = 0) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.38f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(232.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_olive_heritage_1796342489137),
                                contentDescription = s.aboutBannerTitle,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                OliveDeep.copy(alpha = 0.18f),
                                                OliveDeep.copy(alpha = 0.72f),
                                                OliveDeep.copy(alpha = 0.94f),
                                            ),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(18.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = GoldAccent.copy(alpha = 0.24f),
                                    border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.65f)),
                                ) {
                                    Text(
                                        text = s.aboutEyebrow,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldLight,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = s.aboutBannerTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = s.aboutBannerSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }
            }

            // Brand Story Paragraphs
            item {
                StaggeredReveal(index = 1) {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(GoldAccent, GoldLight, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                content.aboutParagraphs.forEach { paragraph ->
                                    Text(
                                        text = paragraph,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quality Standards
            item {
                StaggeredReveal(index = 2) {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(GoldAccent, GoldLight, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    LiquidGlassIconSurface(
                                        size = 38.dp,
                                        selected = true,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Text(
                                        text = s.aboutQualityTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                                content.qualityPillars.forEach { pillar ->
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = pillar.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    border = BorderStroke(0.5.dp, GoldAccent.copy(alpha = 0.45f)),
                                                ) {
                                                    Text(
                                                        text = pillar.badge,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = pillar.description,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Shipping Rates across Algeria's 69 Wilayas
            item {
                StaggeredReveal(index = 3) {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.32f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(GoldAccent, GoldLight, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    LiquidGlassIconSurface(
                                        size = 38.dp,
                                        selected = true,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalShipping,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = s.aboutShippingTitle,
                                            style = MaterialTheme.typography.titleLarge,
                                        )
                                        Text(
                                            text = s.aboutZonesHint,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(
                                                        GoldAccent.copy(alpha = 0.18f),
                                                        GoldLight.copy(alpha = 0.14f),
                                                    ),
                                                ),
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = s.aboutFreeShippingFormat(formatPrice(content.shipping.freeThresholdDzd)),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                ShippingRateRow(s.regionAlgiersZone, rates["A"] ?: 400)
                                ShippingRateRow(s.regionNorthZone, rates["N"] ?: 600)
                                ShippingRateRow(s.regionHighlandsZone, rates["H"] ?: 800)
                                ShippingRateRow(s.regionSouthZone, rates["S"] ?: 1200)
                            }
                        }
                    }
                }
            }

            // Contact Actions
            item {
                StaggeredReveal(index = 4) {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                                        ),
                                    ),
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = s.contactUsTitle,
                                style = MaterialTheme.typography.titleLarge,
                            )
                            ContactInfoRow(icon = Icons.Filled.LocationOn, text = s.cityAlgiers)
                            ContactInfoRow(icon = Icons.Filled.Phone, text = "+213 555 019 283")
                            ContactInfoRow(icon = Icons.Filled.Email, text = "info@dzitton.dz")
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = onCallClick,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("about_call_button"),
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(s.callAction)
                                }
                                OutlinedButton(
                                    onClick = onEmailClick,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("about_email_button"),
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(s.emailAction)
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenWebsiteClick,
                                interactionSource = websiteInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pressScale(websiteInteraction, pressedScale = 0.96f)
                                    .testTag("about_open_website_button"),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(s.visitWebsite)
                            }
                            Button(
                                onClick = onGoToShop,
                                interactionSource = shopInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pressScale(shopInteraction, pressedScale = 0.96f)
                                    .testTag("about_go_to_shop_button"),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = OliveDeep,
                                ),
                            ) {
                                Text(s.browseShop, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactInfoRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LiquidGlassIconSurface(
            size = 32.dp,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ShippingRateRow(region: String, priceDzd: Int) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        border = BorderStroke(0.75.dp, GoldAccent.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LiquidGlassIconSurface(size = 28.dp) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Text(
                    text = region,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(0.5.dp, GoldAccent.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = formatPrice(priceDzd),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
        }
    }
}

