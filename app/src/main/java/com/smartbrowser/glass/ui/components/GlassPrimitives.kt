package com.smartbrowser.glass.ui.components

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.smartbrowser.glass.ui.theme.GlassPalette
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Authentic iOS 26 Liquid Glass surface powered by real-time GPU Haze blur,
 * layered soft elevation shadow, and a bright top-to-bottom specular rim.
 */
fun Modifier.liquidGlass(
    hazeState: HazeState,
    palette: GlassPalette,
    shape: Shape,
    tint: Color = palette.cardTint,
    blurRadius: Dp = 24.dp,
    shadowElevation: Dp = 10.dp
): Modifier = this
    .shadow(
        elevation = shadowElevation,
        shape = shape,
        ambientColor = palette.shadowColor,
        spotColor = palette.shadowColor
    )
    .clip(shape)
    .hazeEffect(
        state = hazeState,
        style = HazeStyle(
            backgroundColor = palette.bgBase,
            tints = listOf(HazeTint(tint)),
            blurRadius = blurRadius,
            noiseFactor = 0.03f
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            colors = listOf(palette.borderTop, palette.borderBottom)
        ),
        shape = shape
    )

/**
 * Rich soft ambient mesh wallpaper (Sky / Sunset / Mint) behind all Liquid Glass cards.
 */
@Composable
fun AmbientMeshBackdrop(
    palette: GlassPalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize().background(palette.bgBase)) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orb1, Color.Transparent),
                center = Offset(w * 0.14f, h * 0.10f),
                radius = w * 0.92f
            ),
            radius = w * 0.92f,
            center = Offset(w * 0.14f, h * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orb2, Color.Transparent),
                center = Offset(w * 0.92f, h * 0.34f),
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = Offset(w * 0.92f, h * 0.34f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orb3, Color.Transparent),
                center = Offset(w * 0.25f, h * 0.82f),
                radius = w * 0.88f
            ),
            radius = w * 0.88f,
            center = Offset(w * 0.25f, h * 0.82f)
        )
    }
}

@Composable
fun IndianFlagCircle(size: Dp = 32.dp) {
    Canvas(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
    ) {
        val w = this.size.width
        val h = this.size.height
        val band = h / 3f
        drawRect(Color(0xFFFF9933), topLeft = Offset(0f, 0f), size = Size(w, band))
        drawRect(Color.White, topLeft = Offset(0f, band), size = Size(w, band))
        drawRect(Color(0xFF138808), topLeft = Offset(0f, band * 2f), size = Size(w, band))
        drawCircle(
            color = Color(0xFF000080),
            radius = band * 0.36f,
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = w * 0.045f)
        )
        drawCircle(
            color = Color(0xFF000080),
            radius = band * 0.12f,
            center = Offset(w / 2f, h / 2f)
        )
    }
}

@Composable
fun GoogleGIcon(size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = this.size.minDimension * 0.19f
        val pad = stroke / 2f + 1f
        val arcSize = Size(this.size.width - pad * 2f, this.size.height - pad * 2f)
        val topLeft = Offset(pad, pad)
        drawArc(Color(0xFFEA4335), 205f, 112f, false, topLeft, arcSize, style = Stroke(stroke))
        drawArc(Color(0xFFFBBC05), 140f, 68f, false, topLeft, arcSize, style = Stroke(stroke))
        drawArc(Color(0xFF34A853), 42f, 100f, false, topLeft, arcSize, style = Stroke(stroke))
        drawArc(Color(0xFF4285F4), -6f, 52f, false, topLeft, arcSize, style = Stroke(stroke))
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(this.size.width * 0.52f, this.size.height * 0.50f),
            end = Offset(this.size.width - pad * 0.7f, this.size.height * 0.50f),
            strokeWidth = stroke
        )
    }
}

@Composable
fun LensViewfinderIcon(color: Color, size: Dp = 19.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val s = w / 24f
        val st = Stroke(width = 1.9f * s, cap = StrokeCap.Round)
        val r = 2.6f * s
        val p = Path().apply {
            moveTo(4.2f * s, 8.6f * s)
            lineTo(4.2f * s, 4.2f * s + r)
            quadraticTo(4.2f * s, 4.2f * s, 4.2f * s + r, 4.2f * s)
            lineTo(8.6f * s, 4.2f * s)

            moveTo(15.4f * s, 4.2f * s)
            lineTo(19.8f * s - r, 4.2f * s)
            quadraticTo(19.8f * s, 4.2f * s, 19.8f * s, 4.2f * s + r)
            lineTo(19.8f * s, 8.6f * s)

            moveTo(19.8f * s, 15.4f * s)
            lineTo(19.8f * s, 19.8f * s - r)
            quadraticTo(19.8f * s, 19.8f * s, 19.8f * s - r, 19.8f * s)
            lineTo(15.4f * s, 19.8f * s)

            moveTo(8.6f * s, 19.8f * s)
            lineTo(4.2f * s + r, 19.8f * s)
            quadraticTo(4.2f * s, 19.8f * s, 4.2f * s, 19.8f * s - r)
            lineTo(4.2f * s, 15.4f * s)
        }
        drawPath(p, color = color, style = st)
        drawCircle(color = color, radius = 3.1f * s, center = Offset(12f * s, 12f * s), style = st)
    }
}

@Composable
fun QuickPageSquircleIcon(brandKey: String, isDark: Boolean, size: Dp = 54.dp) {
    val shape = RoundedCornerShape(15.dp)
    val bgBrush = when (brandKey) {
        "wikipedia" -> if (isDark) {
            Brush.linearGradient(listOf(Color(0xFF2C313F), Color(0xFF1D212B)))
        } else {
            Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE9EEF5)))
        }
        "amazon" -> Brush.linearGradient(listOf(Color(0xFFFFF8ED), Color(0xFFFDEBD0)))
        "instagram" -> Brush.linearGradient(
            colors = listOf(Color(0xFFFDF497), Color(0xFFFD5949), Color(0xFFD6249F), Color(0xFF285AEB)),
            start = Offset(0f, 160f),
            end = Offset(160f, 0f)
        )
        "x" -> Brush.linearGradient(listOf(Color(0xFF27272A), Color(0xFF09090B)))
        "github" -> Brush.linearGradient(listOf(Color(0xFF24292F), Color(0xFF12151A)))
        else -> Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF007AFF)))
    }

    Box(
        modifier = Modifier
            .size(size)
            .shadow(6.dp, shape, ambientColor = Color.Black.copy(alpha = 0.14f), spotColor = Color.Black.copy(alpha = 0.14f))
            .clip(shape)
            .background(bgBrush)
            .border(0.75.dp, Color.White.copy(alpha = if (isDark) 0.22f else 0.60f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val s = w / 24f
            when (brandKey) {
                "wikipedia" -> {
                    val tp = AndroidPaint().apply {
                        isAntiAlias = true
                        color = if (isDark) Color(0xFFF8FAFC).toArgb() else Color(0xFF111827).toArgb()
                        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                        textSize = 13.4f * s
                        textAlign = AndroidPaint.Align.CENTER
                    }
                    drawContext.canvas.nativeCanvas.drawText("W", 12f * s, 16.6f * s, tp)
                }
                "amazon" -> {
                    val tp = AndroidPaint().apply {
                        isAntiAlias = true
                        color = Color(0xFF111827).toArgb()
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 13.6f * s
                        textAlign = AndroidPaint.Align.CENTER
                    }
                    drawContext.canvas.nativeCanvas.drawText("a", 12f * s, 13.8f * s, tp)
                    val smile = Path().apply {
                        moveTo(6.2f * s, 16.0f * s)
                        quadraticTo(12f * s, 19.4f * s, 17.8f * s, 15.8f * s)
                    }
                    drawPath(smile, Color(0xFFFF9900), style = Stroke(1.75f * s, cap = StrokeCap.Round))
                    drawLine(Color(0xFFFF9900), Offset(16.1f * s, 15.3f * s), Offset(18.0f * s, 15.7f * s), 1.6f * s, StrokeCap.Round)
                    drawLine(Color(0xFFFF9900), Offset(18.0f * s, 15.7f * s), Offset(17.1f * s, 17.6f * s), 1.6f * s, StrokeCap.Round)
                }
                "instagram" -> {
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(5.4f * s, 5.4f * s),
                        size = Size(13.2f * s, 13.2f * s),
                        cornerRadius = CornerRadius(3.8f * s, 3.8f * s),
                        style = Stroke(1.75f * s)
                    )
                    drawCircle(Color.White, 3.2f * s, Offset(12f * s, 12f * s), style = Stroke(1.75f * s))
                    drawCircle(Color.White, 1.0f * s, Offset(15.9f * s, 8.1f * s))
                }
                "x" -> {
                    val xp = Path().apply {
                        moveTo(6.3f * s, 6.2f * s)
                        lineTo(9.3f * s, 6.2f * s)
                        lineTo(17.7f * s, 17.8f * s)
                        lineTo(14.7f * s, 17.8f * s)
                        close()
                    }
                    drawPath(xp, Color.White, style = Stroke(1.45f * s))
                    drawLine(Color.White, Offset(17.1f * s, 6.2f * s), Offset(6.9f * s, 17.8f * s), 1.75f * s)
                }
                "github" -> {
                    drawCircle(Color.White, 6.9f * s, Offset(12f * s, 12f * s))
                    val darkCat = Color(0xFF1B1F23)
                    drawOval(darkCat, Offset(8.3f * s, 8.9f * s), Size(7.4f * s, 5.4f * s))
                    val ears = Path().apply {
                        moveTo(8.8f * s, 10.2f * s); lineTo(8.5f * s, 7.5f * s); lineTo(10.8f * s, 9.0f * s); close()
                        moveTo(15.2f * s, 10.2f * s); lineTo(15.5f * s, 7.5f * s); lineTo(13.2f * s, 9.0f * s); close()
                    }
                    drawPath(ears, darkCat)
                    drawRoundRect(darkCat, Offset(9.9f * s, 13.6f * s), Size(4.2f * s, 5.8f * s), CornerRadius(1.8f * s, 1.8f * s))
                    val tail = Path().apply {
                        moveTo(10.1f * s, 16.4f * s)
                        quadraticTo(7.8f * s, 16.6f * s, 7.3f * s, 14.9f * s)
                    }
                    drawPath(tail, darkCat, style = Stroke(1.25f * s, cap = StrokeCap.Round))
                }
            }
        }
    }
}
