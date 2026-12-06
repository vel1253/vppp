package com.example.ui.components

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TvBackgroundDark
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvVioletSecondary

/**
 * Full-screen luminous aurora & blurred cinema backdrop that shines through all frosted glass panes.
 */
@Composable
fun LiquidGlassAuroraBackdrop(
    @DrawableRes artworkRes: Int,
    accentColor: Color,
    ambientGlowEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedAccent by animateColorAsState(
        targetValue = if (ambientGlowEnabled) accentColor else TvCyanPrimary,
        animationSpec = tween(durationMillis = 700),
        label = "glass_backdrop_accent"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "aurora_drift")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TvBackgroundDark)
    ) {
        // Blurred key art layer providing organic color depth behind the glass surfaces
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (ambientGlowEnabled) 0.42f else 0.22f,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(radius = 44.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                    } else {
                        Modifier
                    }
                )
        )

        // Luminous drifting liquid-glass aurora spheres so translucency & specular edges pop vividly
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Primary dynamic cinema orb (top-left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedAccent.copy(alpha = 0.42f),
                        animatedAccent.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.18f + 0.08f * drift), h * (0.20f + 0.06f * drift)),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * (0.18f + 0.08f * drift), h * (0.20f + 0.06f * drift))
            )

            // Electric violet glass prism orb (bottom-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        TvVioletSecondary.copy(alpha = 0.36f),
                        TvVioletSecondary.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.82f - 0.08f * drift), h * (0.78f - 0.08f * drift)),
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = Offset(w * (0.82f - 0.08f * drift), h * (0.78f - 0.08f * drift))
            )

            // Specular ice-cyan highlight orb (top-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        TvCyanPrimary.copy(alpha = 0.26f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.78f, h * (0.14f + 0.05f * drift)),
                    radius = w * 0.36f
                ),
                radius = w * 0.36f,
                center = Offset(w * 0.78f, h * (0.14f + 0.05f * drift))
            )
        }

        // Deep subtle cinema wash to guarantee crisp 10-foot white text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x66060913),
                        0.5f to Color(0x7A060913),
                        1.0f to Color(0xB8050811)
                    )
                )
        )
    }
}

/**
 * Reusable Frosted Liquid Glass Modifier:
 * - Multi-stop translucent frosted glass fill
 * - Diagonal specular white-to-accent crystalline refraction border
 * - Top inner specular sheen line simulating curved physical glass reflection
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(20.dp),
    accentColor: Color = TvCyanPrimary,
    isFocused: Boolean = false,
    isSelected: Boolean = false,
    glassAlpha: Float = 0.14f,
    borderWidth: Dp = if (isFocused) 2.2.dp else 1.2.dp,
    cornerRadiusDp: Dp = 20.dp
): Modifier {
    val topAlpha = (glassAlpha + if (isFocused) 0.12f else if (isSelected) 0.06f else 0f).coerceAtMost(0.38f)
    val midAlpha = (glassAlpha * 0.55f).coerceAtLeast(0.05f)
    val bottomAlpha = (glassAlpha * 0.35f).coerceAtLeast(0.03f)

    val fillBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = topAlpha),
            accentColor.copy(alpha = if (isFocused || isSelected) 0.16f else 0.06f),
            Color(0xFF0A1122).copy(alpha = 0.42f + bottomAlpha),
            Color.White.copy(alpha = midAlpha)
        )
    )

    val borderBrush = Brush.linearGradient(
        colors = when {
            isFocused -> listOf(
                Color.White.copy(alpha = 0.95f),
                accentColor.copy(alpha = 0.92f),
                Color.White.copy(alpha = 0.55f),
                accentColor.copy(alpha = 0.75f)
            )
            isSelected -> listOf(
                Color.White.copy(alpha = 0.65f),
                accentColor.copy(alpha = 0.60f),
                Color.White.copy(alpha = 0.18f)
            )
            else -> listOf(
                Color.White.copy(alpha = 0.46f),
                Color.White.copy(alpha = 0.16f),
                accentColor.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.08f)
            )
        }
    )

    return this
        .then(
            if (isFocused) {
                Modifier.shadow(
                    elevation = 20.dp,
                    shape = shape,
                    ambientColor = accentColor.copy(alpha = 0.65f),
                    spotColor = accentColor.copy(alpha = 0.85f)
                )
            } else {
                Modifier.shadow(
                    elevation = 8.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = Color.Black.copy(alpha = 0.55f)
                )
            }
        )
        .clip(shape)
        .background(fillBrush)
        .drawBehind {
            // Subtle top specular highlight streak mimicking polished frosted glass refraction
            val r = cornerRadiusDp.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = if (isFocused) 0.22f else 0.12f),
                    0.26f to Color.White.copy(alpha = 0.02f),
                    1.0f to Color.Transparent
                ),
                topLeft = Offset.Zero,
                size = Size(size.width, size.height * 0.45f),
                cornerRadius = CornerRadius(r, r)
            )
        }
        .border(
            width = borderWidth,
            brush = borderBrush,
            shape = shape
        )
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    accentColor: Color = TvCyanPrimary,
    isFocused: Boolean = false,
    isSelected: Boolean = false,
    glassAlpha: Float = 0.14f,
    cornerRadiusDp: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.liquidGlass(
            shape = shape,
            accentColor = accentColor,
            isFocused = isFocused,
            isSelected = isSelected,
            glassAlpha = glassAlpha,
            cornerRadiusDp = cornerRadiusDp
        ),
        content = content
    )
}
