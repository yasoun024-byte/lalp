package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

@Composable
fun isDzDarkSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

/**
 * Refractive, translucent Liquid Glass icon vessel with specular rim and top highlight sheen.
 */
@Composable
fun LiquidGlassIconSurface(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    shape: Shape = CircleShape,
    accentColor: Color = GoldAccent,
    overPhoto: Boolean = false,
    selected: Boolean = false,
    elevation: Dp = if (overPhoto) 4.dp else 2.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = isDzDarkSurface()
    val tintAlpha = if (selected) 0.26f else 0.14f

    val bodyBrush = remember(isDark, overPhoto, selected, accentColor) {
        when {
            overPhoto -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (selected) 0.36f else 0.28f),
                    accentColor.copy(alpha = if (selected) 0.24f else 0.10f),
                    Color.Black.copy(alpha = 0.30f),
                ),
                start = Offset.Zero,
                end = Offset(120f, 120f),
            )
            isDark -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (selected) 0.24f else 0.16f),
                    accentColor.copy(alpha = tintAlpha),
                    Color.Black.copy(alpha = 0.24f),
                ),
                start = Offset.Zero,
                end = Offset(120f, 120f),
            )
            else -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (selected) 0.94f else 0.88f),
                    accentColor.copy(alpha = tintAlpha),
                    Color.White.copy(alpha = 0.66f),
                ),
                start = Offset.Zero,
                end = Offset(120f, 120f),
            )
        }
    }

    val rimBrush = remember(isDark, overPhoto, selected, accentColor) {
        when {
            overPhoto -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.80f),
                    GoldLight.copy(alpha = if (selected) 0.72f else 0.42f),
                    Color.White.copy(alpha = 0.24f),
                ),
                start = Offset.Zero,
                end = Offset(110f, 110f),
            )
            isDark -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (selected) 0.62f else 0.44f),
                    accentColor.copy(alpha = if (selected) 0.58f else 0.34f),
                    Color.White.copy(alpha = 0.14f),
                ),
                start = Offset.Zero,
                end = Offset(110f, 110f),
            )
            else -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.98f),
                    accentColor.copy(alpha = if (selected) 0.62f else 0.36f),
                    Color.White.copy(alpha = 0.58f),
                ),
                start = Offset.Zero,
                end = Offset(110f, 110f),
            )
        }
    }

    val topGlossAlpha = when {
        overPhoto -> 0.42f
        isDark -> 0.24f
        else -> 0.68f
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.25f),
                spotColor = accentColor.copy(alpha = 0.25f),
            )
            .clip(shape)
            .background(bodyBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape),
        contentAlignment = Alignment.Center,
    ) {
        // Specular top caustic gloss
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(size * 0.46f)
                .padding(horizontal = 3.dp, vertical = 1.5.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = topGlossAlpha),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        // Subtle bottom caustic tint
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(size * 0.32f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = if (selected) 0.22f else 0.10f),
                        ),
                    ),
                ),
        )
        content()
    }
}

/**
 * Accessible 48dp touch-target button hosting a refractive Liquid Glass orb.
 */
@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    orbSize: Dp = 38.dp,
    iconSize: Dp = 20.dp,
    accentColor: Color = GoldAccent,
    iconTint: Color? = null,
    overPhoto: Boolean = false,
    selected: Boolean = false,
    testTagName: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium),
        label = "glass_btn_scale",
    )
    val resolvedTint by animateColorAsState(
        targetValue = iconTint ?: when {
            overPhoto -> Color.White
            selected -> GoldAccent
            else -> MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(200),
        label = "glass_icon_tint",
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pressScale(interactionSource, pressedScale = 0.90f)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp),
                role = Role.Button,
                onClick = onClick,
            )
            .let { base -> if (testTagName != null) base.testTag(testTagName) else base },
        contentAlignment = Alignment.Center,
    ) {
        LiquidGlassIconSurface(
            size = orbSize,
            accentColor = accentColor,
            overPhoto = overPhoto,
            selected = selected,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = resolvedTint,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

/**
 * Reusable Liquid Glass pill container for floating bars and translucent over-photo chips.
 */
@Composable
fun LiquidGlassCapsule(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    accentColor: Color = GoldAccent,
    overPhoto: Boolean = false,
    elevation: Dp = 8.dp,
    content: @Composable () -> Unit,
) {
    val isDark = isDzDarkSurface()
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val containerBrush = remember(isDark, overPhoto, accentColor, surfaceColor, surfaceVariantColor) {
        when {
            overPhoto -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.24f),
                    Color.Black.copy(alpha = 0.34f),
                ),
            )
            isDark -> Brush.linearGradient(
                colors = listOf(
                    surfaceColor.copy(alpha = 0.84f),
                    surfaceVariantColor.copy(alpha = 0.72f),
                ),
            )
            else -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.90f),
                    surfaceVariantColor.copy(alpha = 0.78f),
                ),
            )
        }
    }
    val borderBrush = remember(isDark, overPhoto, accentColor) {
        when {
            overPhoto -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.62f),
                    GoldLight.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.20f),
                ),
            )
            isDark -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f),
                    accentColor.copy(alpha = 0.45f),
                    Color.White.copy(alpha = 0.14f),
                ),
            )
            else -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.96f),
                    accentColor.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.65f),
                ),
            )
        }
    }

    Surface(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.22f),
                spotColor = accentColor.copy(alpha = 0.22f),
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderBrush),
    ) {
        Box(
            modifier = Modifier.background(containerBrush),
        ) {
            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDark || overPhoto) 0.22f else 0.58f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
            }
            content()
        }
    }
}
