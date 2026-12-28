package com.smartbrowser.app.compose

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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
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
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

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
        brush = Brush.verticalGradient(listOf(palette.borderTop, palette.borderBottom)),
        shape = shape
    )

@Composable
fun AmbientMeshBackdrop(palette: GlassPalette, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize().background(palette.bgBase)) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(listOf(palette.orb1, Color.Transparent), Offset(w * 0.14f, h * 0.10f), w * 0.92f),
            radius = w * 0.92f,
            center = Offset(w * 0.14f, h * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(palette.orb2, Color.Transparent), Offset(w * 0.92f, h * 0.34f), w * 0.85f),
            radius = w * 0.85f,
            center = Offset(w * 0.92f, h * 0.34f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(palette.orb3, Color.Transparent), Offset(w * 0.25f, h * 0.82f), w * 0.88f),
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
        drawRect(Color(0xFFFF9933), Offset(0f, 0f), Size(w, band))
        drawRect(Color.White, Offset(0f, band), Size(w, band))
        drawRect(Color(0xFF138808), Offset(0f, band * 2f), Size(w, band))
        drawCircle(Color(0xFF000080), band * 0.36f, Offset(w / 2f, h / 2f), style = Stroke(w * 0.045f))
        drawCircle(Color(0xFF000080), band * 0.12f, Offset(w / 2f, h / 2f))
    }
}

@Composable
fun GlassVectorIcon(kind: String, color: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.minDimension / 24f
        val st = Stroke(width = 1.9f * s, cap = StrokeCap.Round)
        when (kind) {
            "shield" -> {
                val p = Path().apply {
                    moveTo(12f * s, 3f * s)
                    lineTo(19.5f * s, 6f * s)
                    lineTo(19.5f * s, 11.8f * s)
                    quadraticTo(19.5f * s, 17.5f * s, 12f * s, 21f * s)
                    quadraticTo(4.5f * s, 17.5f * s, 4.5f * s, 11.8f * s)
                    lineTo(4.5f * s, 6f * s)
                    close()
                }
                drawPath(p, color)
                val ck = Path().apply {
                    moveTo(8.5f * s, 12.2f * s)
                    lineTo(11f * s, 14.7f * s)
                    lineTo(15.6f * s, 9.8f * s)
                }
                drawPath(ck, Color.White, style = Stroke(2.0f * s, cap = StrokeCap.Round))
            }
            "sparkle" -> {
                val p = Path().apply {
                    moveTo(12f * s, 3.2f * s)
                    quadraticTo(12.8f * s, 11.2f * s, 20.8f * s, 12f * s)
                    quadraticTo(12.8f * s, 12.8f * s, 12f * s, 20.8f * s)
                    quadraticTo(11.2f * s, 12.8f * s, 3.2f * s, 12f * s)
                    quadraticTo(11.2f * s, 11.2f * s, 12f * s, 3.2f * s)
                    close()
                }
                drawPath(p, color)
            }
            "contrast" -> {
                drawCircle(color, 7.6f * s, Offset(12f * s, 12f * s), style = st)
                drawArc(color, 90f, 180f, true, Offset(4.4f * s, 4.4f * s), Size(15.2f * s, 15.2f * s))
            }
            "qr" -> {
                drawRoundRect(color, Offset(4f * s, 4f * s), Size(5.8f * s, 5.8f * s), CornerRadius(1.3f * s), style = st)
                drawRoundRect(color, Offset(14.2f * s, 4f * s), Size(5.8f * s, 5.8f * s), CornerRadius(1.3f * s), style = st)
                drawRoundRect(color, Offset(4f * s, 14.2f * s), Size(5.8f * s, 5.8f * s), CornerRadius(1.3f * s), style = st)
                drawRect(color, Offset(14.5f * s, 14.5f * s), Size(2.4f * s, 2.4f * s))
                drawRect(color, Offset(17.6f * s, 17.6f * s), Size(2.4f * s, 2.4f * s))
            }
            "notes" -> {
                drawRoundRect(color, Offset(5f * s, 3.5f * s), Size(14f * s, 17f * s), CornerRadius(2.2f * s), style = st)
                drawLine(color, Offset(8.5f * s, 9f * s), Offset(15.5f * s, 9f * s), 1.7f * s, StrokeCap.Round)
                drawLine(color, Offset(8.5f * s, 13f * s), Offset(15.5f * s, 13f * s), 1.7f * s, StrokeCap.Round)
                drawLine(color, Offset(8.5f * s, 16.5f * s), Offset(12.5f * s, 16.5f * s), 1.7f * s, StrokeCap.Round)
            }
            "sliders" -> {
                drawLine(color, Offset(4f * s, 7f * s), Offset(20f * s, 7f * s), 1.7f * s, StrokeCap.Round)
                drawCircle(color, 2.1f * s, Offset(9f * s, 7f * s))
                drawLine(color, Offset(4f * s, 12f * s), Offset(20f * s, 12f * s), 1.7f * s, StrokeCap.Round)
                drawCircle(color, 2.1f * s, Offset(15f * s, 12f * s))
                drawLine(color, Offset(4f * s, 17f * s), Offset(20f * s, 17f * s), 1.7f * s, StrokeCap.Round)
                drawCircle(color, 2.1f * s, Offset(10f * s, 17f * s))
            }
            "sun" -> {
                drawCircle(color, 4.4f * s, Offset(12f * s, 12f * s))
                for (deg in 0 until 360 step 45) {
                    val rad = Math.toRadians(deg.toDouble())
                    val x1 = (12f + 6.9f * Math.cos(rad).toFloat()) * s
                    val y1 = (12f + 6.9f * Math.sin(rad).toFloat()) * s
                    val x2 = (12f + 9.4f * Math.cos(rad).toFloat()) * s
                    val y2 = (12f + 9.4f * Math.sin(rad).toFloat()) * s
                    drawLine(color, Offset(x1, y1), Offset(x2, y2), 1.9f * s, StrokeCap.Round)
                }
            }
            "mic" -> {
                drawRoundRect(color, Offset(9f * s, 3.8f * s), Size(6f * s, 10.2f * s), CornerRadius(3f * s), style = st)
                drawArc(color, 0f, 180f, false, Offset(6f * s, 8f * s), Size(12f * s, 9f * s), style = st)
                drawLine(color, Offset(12f * s, 17f * s), Offset(12f * s, 20.5f * s), 1.9f * s, StrokeCap.Round)
                drawLine(color, Offset(9f * s, 20.5f * s), Offset(15f * s, 20.5f * s), 1.9f * s, StrokeCap.Round)
            }
            "lens" -> {
                val r = 2.6f * s
                val p = Path().apply {
                    moveTo(4.2f * s, 8.6f * s); lineTo(4.2f * s, 4.2f * s + r); quadraticTo(4.2f * s, 4.2f * s, 4.2f * s + r, 4.2f * s); lineTo(8.6f * s, 4.2f * s)
                    moveTo(15.4f * s, 4.2f * s); lineTo(19.8f * s - r, 4.2f * s); quadraticTo(19.8f * s, 4.2f * s, 19.8f * s, 4.2f * s + r); lineTo(19.8f * s, 8.6f * s)
                    moveTo(19.8f * s, 15.4f * s); lineTo(19.8f * s, 19.8f * s - r); quadraticTo(19.8f * s, 19.8f * s, 19.8f * s - r, 19.8f * s); lineTo(15.4f * s, 19.8f * s)
                    moveTo(8.6f * s, 19.8f * s); lineTo(4.2f * s + r, 19.8f * s); quadraticTo(4.2f * s, 19.8f * s, 4.2f * s, 19.8f * s - r); lineTo(4.2f * s, 15.4f * s)
                }
                drawPath(p, color, style = st)
                drawCircle(color, 3.1f * s, Offset(12f * s, 12f * s), style = st)
            }
            "back" -> {
                val p = Path().apply { moveTo(14.5f * s, 6f * s); lineTo(8.5f * s, 12f * s); lineTo(14.5f * s, 18f * s) }
                drawPath(p, color, style = st)
            }
            "fwd" -> {
                val p = Path().apply { moveTo(9.5f * s, 6f * s); lineTo(15.5f * s, 12f * s); lineTo(9.5f * s, 18f * s) }
                drawPath(p, color, style = st)
            }
            "share" -> {
                drawLine(color, Offset(12f * s, 14f * s), Offset(12f * s, 4f * s), 1.9f * s, StrokeCap.Round)
                val arr = Path().apply { moveTo(8.5f * s, 7.5f * s); lineTo(12f * s, 4f * s); lineTo(15.5f * s, 7.5f * s) }
                drawPath(arr, color, style = st)
                val box = Path().apply {
                    moveTo(7f * s, 11f * s); lineTo(5.5f * s, 11f * s); lineTo(5.5f * s, 19.5f * s)
                    lineTo(18.5f * s, 19.5f * s); lineTo(18.5f * s, 11f * s); lineTo(17f * s, 11f * s)
                }
                drawPath(box, color, style = st)
            }
            "home" -> {
                val roof = Path().apply {
                    moveTo(4f * s, 11.2f * s); lineTo(12f * s, 4.5f * s); lineTo(20f * s, 11.2f * s)
                    moveTo(6.2f * s, 10.5f * s); lineTo(6.2f * s, 19.2f * s); lineTo(17.8f * s, 19.2f * s); lineTo(17.8f * s, 10.5f * s)
                }
                drawPath(roof, color, style = st)
            }
            "tabs" -> {
                drawRoundRect(color, Offset(6f * s, 7f * s), Size(11f * s, 11f * s), CornerRadius(2.4f * s), style = st)
                val back = Path().apply {
                    moveTo(9f * s, 7f * s); lineTo(9f * s, 4.8f * s); lineTo(19f * s, 4.8f * s); lineTo(19f * s, 14.8f * s); lineTo(17f * s, 14.8f * s)
                }
                drawPath(back, color, style = st)
            }
            "more" -> {
                drawCircle(color, 1.75f * s, Offset(6f * s, 12f * s))
                drawCircle(color, 1.75f * s, Offset(12f * s, 12f * s))
                drawCircle(color, 1.75f * s, Offset(18f * s, 12f * s))
            }
            "gallery" -> {
                drawRoundRect(color, Offset(4f * s, 5f * s), Size(16f * s, 14f * s), CornerRadius(2.5f * s), style = st)
                val m = Path().apply { moveTo(5.5f * s, 16f * s); lineTo(10f * s, 11.5f * s); lineTo(13.5f * s, 15f * s); lineTo(16f * s, 12.5f * s); lineTo(19f * s, 16f * s) }
                drawPath(m, color, style = st)
                drawCircle(color, 1.4f * s, Offset(15.5f * s, 8.8f * s))
            }
            "gamepad" -> {
                drawRoundRect(color, Offset(3.5f * s, 7.5f * s), Size(17f * s, 9.5f * s), CornerRadius(4.5f * s), style = st)
                drawLine(color, Offset(7f * s, 12.2f * s), Offset(10.5f * s, 12.2f * s), 1.8f * s, StrokeCap.Round)
                drawLine(color, Offset(8.75f * s, 10.4f * s), Offset(8.75f * s, 14f * s), 1.8f * s, StrokeCap.Round)
                drawCircle(color, 1.1f * s, Offset(15.2f * s, 11.2f * s))
                drawCircle(color, 1.1f * s, Offset(17.1f * s, 13.1f * s))
            }
            "play" -> {
                val p = Path().apply { moveTo(7.5f * s, 5.5f * s); lineTo(18.5f * s, 12f * s); lineTo(7.5f * s, 18.5f * s); close() }
                drawPath(p, color)
            }
        }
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
        drawLine(Color(0xFF4285F4), Offset(this.size.width * 0.52f, this.size.height * 0.50f), Offset(this.size.width - pad * 0.7f, this.size.height * 0.50f), stroke)
    }
}

@Composable
fun QuickPageSquircleIcon(brandKey: String, isDark: Boolean, size: Dp = 54.dp) {
    val shape = RoundedCornerShape(15.dp)
    val bgBrush = when (brandKey) {
        "wikipedia" -> if (isDark) Brush.linearGradient(listOf(Color(0xFF2C313F), Color(0xFF1D212B)))
                       else Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE9EEF5)))
        "amazon" -> Brush.linearGradient(listOf(Color(0xFFFFF8ED), Color(0xFFFDEBD0)))
        "instagram" -> Brush.linearGradient(listOf(Color(0xFFFDF497), Color(0xFFFD5949), Color(0xFFD6249F), Color(0xFF285AEB)), Offset(0f, 160f), Offset(160f, 0f))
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
            val s = this.size.width / 24f
            when (brandKey) {
                "wikipedia" -> {
                    val tp = AndroidPaint().apply {
                        isAntiAlias = true
                        color = (if (isDark) Color(0xFFF8FAFC) else Color(0xFF111827)).toArgb()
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
                    val smile = Path().apply { moveTo(6.2f * s, 16.0f * s); quadraticTo(12f * s, 19.4f * s, 17.8f * s, 15.8f * s) }
                    drawPath(smile, Color(0xFFFF9900), style = Stroke(1.75f * s, cap = StrokeCap.Round))
                    drawLine(Color(0xFFFF9900), Offset(16.1f * s, 15.3f * s), Offset(18.0f * s, 15.7f * s), 1.6f * s, StrokeCap.Round)
                    drawLine(Color(0xFFFF9900), Offset(18.0f * s, 15.7f * s), Offset(17.1f * s, 17.6f * s), 1.6f * s, StrokeCap.Round)
                }
                "instagram" -> {
                    drawRoundRect(Color.White, Offset(5.4f * s, 5.4f * s), Size(13.2f * s, 13.2f * s), CornerRadius(3.8f * s), style = Stroke(1.75f * s))
                    drawCircle(Color.White, 3.2f * s, Offset(12f * s, 12f * s), style = Stroke(1.75f * s))
                    drawCircle(Color.White, 1.0f * s, Offset(15.9f * s, 8.1f * s))
                }
                "x" -> {
                    val xp = Path().apply {
                        moveTo(6.3f * s, 6.2f * s); lineTo(9.3f * s, 6.2f * s); lineTo(17.7f * s, 17.8f * s); lineTo(14.7f * s, 17.8f * s); close()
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
                    drawRoundRect(darkCat, Offset(9.9f * s, 13.6f * s), Size(4.2f * s, 5.8f * s), CornerRadius(1.8f * s))
                    val tail = Path().apply { moveTo(10.1f * s, 16.4f * s); quadraticTo(7.8f * s, 16.6f * s, 7.3f * s, 14.9f * s) }
                    drawPath(tail, darkCat, style = Stroke(1.25f * s, cap = StrokeCap.Round))
                }
            }
        }
    }
}

fun Modifier.iosSpringClickable(
    pressedScale: Float = 0.91f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.54f, stiffness = 540f),
        label = "iosSpringScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}
