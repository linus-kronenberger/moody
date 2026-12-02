package org.moody.project.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.moody.project.habit.HabitAccent

data class AccentPalette(
    val primary: Color,
    val softGlow: Color,
    val deepText: Color,
)

fun HabitAccent.palette(): AccentPalette = when (this) {
    HabitAccent.OCEAN -> AccentPalette(
        primary = Color(0xFF0A84FF),
        softGlow = Color(0xFF60B2FF),
        deepText = Color(0xFF0051A8),
    )
    HabitAccent.EMERALD -> AccentPalette(
        primary = Color(0xFF10B981),
        softGlow = Color(0xFF5EEAD4),
        deepText = Color(0xFF047857),
    )
    HabitAccent.VIOLET -> AccentPalette(
        primary = Color(0xFF7C3AED),
        softGlow = Color(0xFFC4B5FD),
        deepText = Color(0xFF5B21B6),
    )
    HabitAccent.ROSE -> AccentPalette(
        primary = Color(0xFFF43F5E),
        softGlow = Color(0xFFFDA4AF),
        deepText = Color(0xFFBE123C),
    )
    HabitAccent.AMBER -> AccentPalette(
        primary = Color(0xFFF59E0B),
        softGlow = Color(0xFFFCD34D),
        deepText = Color(0xFFB45309),
    )
    HabitAccent.SKY -> AccentPalette(
        primary = Color(0xFF0EA5E9),
        softGlow = Color(0xFF7DD3FC),
        deepText = Color(0xFF0369A1),
    )
}

object GlassColors {
    val InkPrimary = Color(0xFF0F172A)
    val InkSecondary = Color(0xFF475569)
    val InkMuted = Color(0xFF64748B)
    val IosTint = Color(0xFF0A84FF)
    val AndroidPrimary = Color(0xFF1D4ED8)
}

/**
 * Ambient luminous mesh canvas behind Liquid Glass surfaces.
 * iOS uses vibrant aurora light orbs to accentuate glass refraction;
 * Android uses a calmer Material 3 expressive atmospheric canvas.
 */
@Composable
fun LiquidGlassBackdrop(
    platformStyle: PlatformStyle,
    modifier: Modifier = Modifier,
) {
    val isIos = platformStyle == PlatformStyle.IOS
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isIos) {
                    listOf(
                        Color(0xFFE7EFFC),
                        Color(0xFFEDF2FB),
                        Color(0xFFE3ECFA),
                    )
                } else {
                    listOf(
                        Color(0xFFF1F5FB),
                        Color(0xFFEBF0F8),
                        Color(0xFFE6EEF9),
                    )
                }
            )
        )

        // Top-left luminous ocean/indigo orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(if (isIos) 0xFF60A5FA else 0xFF93C5FD).copy(alpha = if (isIos) 0.42f else 0.28f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.14f, h * 0.10f),
                radius = w * 0.78f,
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.14f, h * 0.10f),
        )

        // Top-right aurora violet orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(if (isIos) 0xFFA78BFA else 0xFFC4B5FD).copy(alpha = if (isIos) 0.38f else 0.24f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.88f, h * 0.18f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.88f, h * 0.18f),
        )

        // Mid-left glacial mint orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(if (isIos) 0xFF5EEAD4 else 0xFF99F6E4).copy(alpha = if (isIos) 0.34f else 0.22f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.18f, h * 0.56f),
                radius = w * 0.70f,
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.18f, h * 0.56f),
        )

        // Bottom-right pearl-rose orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(if (isIos) 0xFFF9A8D4 else 0xFFFBCFE8).copy(alpha = if (isIos) 0.32f else 0.20f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.84f, h * 0.82f),
                radius = w * 0.74f,
            ),
            radius = w * 0.74f,
            center = Offset(w * 0.84f, h * 0.82f),
        )
    }
}

/**
 * Layered Liquid Glass surface with translucent frosted fill, specular top highlight,
 * and diagonal refractive rim border.
 */
@Composable
fun LiquidGlassCard(
    platformStyle: PlatformStyle,
    modifier: Modifier = Modifier,
    accentTint: Color = Color(0xFF0A84FF),
    cornerRadius: Dp = if (platformStyle == PlatformStyle.IOS) 28.dp else 22.dp,
    elevation: Dp = if (platformStyle == PlatformStyle.IOS) 12.dp else 6.dp,
    contentPadding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val isIos = platformStyle == PlatformStyle.IOS
    val shape: Shape = RoundedCornerShape(cornerRadius)

    val glassFill = Brush.verticalGradient(
        colors = if (isIos) {
            listOf(
                Color.White.copy(alpha = 0.68f),
                Color.White.copy(alpha = 0.44f),
                accentTint.copy(alpha = 0.08f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.86f),
                Color(0xFFF8FAFF).copy(alpha = 0.72f),
                accentTint.copy(alpha = 0.06f),
            )
        }
    )

    val rimBorder = Brush.linearGradient(
        colors = if (isIos) {
            listOf(
                Color.White.copy(alpha = 0.95f),
                Color.White.copy(alpha = 0.45f),
                accentTint.copy(alpha = 0.26f),
                Color.White.copy(alpha = 0.72f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFFCBD5E1).copy(alpha = 0.45f),
                accentTint.copy(alpha = 0.18f),
            )
        }
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color(0xFF1E3A8A).copy(alpha = if (isIos) 0.16f else 0.10f),
                spotColor = Color(0xFF1E3A8A).copy(alpha = if (isIos) 0.18f else 0.12f),
            )
            .clip(shape)
            .background(glassFill)
            .drawBehind {
                // Specular top refraction sheen (iconic Liquid Glass highlight)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isIos) 0.55f else 0.30f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.26f,
                    )
                )
            }
            .border(
                width = if (isIos) 1.25.dp else 1.dp,
                brush = rimBorder,
                shape = shape,
            )
            .then(clickableModifier)
            .padding(contentPadding),
        content = content,
    )
}

/**
 * Floating Liquid Glass pill/capsule container (used for floating tab bars, badges, and buttons).
 */
@Composable
fun LiquidGlassPill(
    platformStyle: PlatformStyle,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    selected: Boolean = false,
    shape: Shape = CircleShape,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val isIos = platformStyle == PlatformStyle.IOS
    val fill = if (selected) {
        Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = 0.92f),
                tint.copy(alpha = 0.76f),
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isIos) 0.88f else 0.94f),
                Color.White.copy(alpha = if (isIos) 0.76f else 0.86f),
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = if (selected) {
            listOf(
                Color.White.copy(alpha = 0.82f),
                tint.copy(alpha = 0.45f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.96f),
                Color.White.copy(alpha = 0.38f),
                Color(0xFF94A3B8).copy(alpha = 0.22f),
            )
        }
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (selected) 8.dp else if (isIos) 14.dp else 8.dp,
                shape = shape,
                ambientColor = if (selected) tint.copy(alpha = 0.35f) else Color(0xFF0F172A).copy(alpha = 0.14f),
                spotColor = if (selected) tint.copy(alpha = 0.40f) else Color(0xFF0F172A).copy(alpha = 0.16f),
            )
            .clip(shape)
            .background(fill)
            .border(width = 1.1.dp, brush = borderBrush, shape = shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
        content = content,
    )
}
