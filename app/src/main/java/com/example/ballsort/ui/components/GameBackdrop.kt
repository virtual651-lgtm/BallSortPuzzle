/*
 * com.example.ballsort.ui.components
 * Açılış ekranıyla uyumlu, ışık huzmeli, bokeh ve parlayan yıldız efektli sahne arka planı.
 */
package com.example.ballsort.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

private data class BackdropSparkle(
    val xFraction: Float,
    val yFraction: Float,
    val baseRadiusDp: Float,
    val phaseOffset: Float,
    val isGold: Boolean,
)

private val BackdropSparkles = listOf(
    BackdropSparkle(0.11f, 0.14f, 6.5f, 0.0f, true),
    BackdropSparkle(0.86f, 0.12f, 5.5f, 0.35f, false),
    BackdropSparkle(0.24f, 0.28f, 4.5f, 0.70f, false),
    BackdropSparkle(0.78f, 0.26f, 7.0f, 0.20f, true),
    BackdropSparkle(0.91f, 0.44f, 5.0f, 0.55f, true),
    BackdropSparkle(0.08f, 0.52f, 5.5f, 0.85f, false),
    BackdropSparkle(0.18f, 0.73f, 4.5f, 0.42f, true),
    BackdropSparkle(0.84f, 0.69f, 6.0f, 0.12f, false),
    BackdropSparkle(0.50f, 0.09f, 4.0f, 0.62f, true),
)

@Composable
fun GameBackdrop(
    modifier: Modifier = Modifier,
    showRays: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val gradientColors = if (isDark) {
        listOf(
            Color(0xFF0A0F35),
            Color(0xFF141D5A),
            Color(0xFF1F246B),
            Color(0xFF131542),
        )
    } else {
        listOf(
            Color(0xFFEAF7E4),
            Color(0xFFFFFBE8),
            Color(0xFFE1F3DA),
            Color(0xFFC8E9C5),
        )
    }

    val rayColor = if (isDark) {
        Color(0xFF6B8AFF).copy(alpha = 0.07f)
    } else {
        Color(0xFFFFE57F).copy(alpha = 0.22f)
    }

    val bokehWarm = if (isDark) {
        Color(0xFFFFB300).copy(alpha = 0.14f)
    } else {
        Color(0xFFFFD54F).copy(alpha = 0.28f)
    }

    val bokehCool = if (isDark) {
        Color(0xFF4F8DFF).copy(alpha = 0.22f)
    } else {
        Color(0xFF81C784).copy(alpha = 0.26f)
    }

    val bokehAccent = if (isDark) {
        Color(0xFF9C4DFF).copy(alpha = 0.16f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.45f)
    }

    val waveBack = if (isDark) {
        Color(0xFF1E2668).copy(alpha = 0.55f)
    } else {
        Color(0xFF66BB6A).copy(alpha = 0.36f)
    }

    val waveFront = if (isDark) {
        Color(0xFF121646).copy(alpha = 0.85f)
    } else {
        Color(0xFF2E7D32).copy(alpha = 0.62f)
    }

    val waveRim = if (isDark) {
        Color(0xFFFFD54F).copy(alpha = 0.22f)
    } else {
        Color(0xFFFFF59D).copy(alpha = 0.55f)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "BackdropAnim")
    val twinklePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "twinklePhase",
    )
    val drift by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Yumuşak Güneş / Sahne Işık Huzmeleri
            if (showRays) {
                val origin = Offset(w * 0.5f, -h * 0.12f)
                val rayAngles = listOf(0.08f, 0.28f, 0.50f, 0.72f, 0.92f)
                rayAngles.forEachIndexed { idx, xPos ->
                    val halfSpread = w * (0.09f + (idx % 2) * 0.03f)
                    val sway = drift * w * 0.02f * if (idx % 2 == 0) 1f else -1f
                    val rayPath = Path().apply {
                        moveTo(origin.x, origin.y)
                        lineTo(w * xPos - halfSpread + sway, h * 0.78f)
                        lineTo(w * xPos + halfSpread + sway, h * 0.78f)
                        close()
                    }
                    drawPath(
                        path = rayPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(rayColor, Color.Transparent),
                            startY = 0f,
                            endY = h * 0.78f,
                        ),
                    )
                }
            }

            // 2. Üst Merkezi Sıcak Aydınlatma Halesi
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isDark) Color(0xFF3E56C4).copy(alpha = 0.28f)
                        else Color(0xFFFFFFFF).copy(alpha = 0.65f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.26f),
                    radius = w * 0.68f,
                ),
                radius = w * 0.68f,
                center = Offset(w * 0.5f, h * 0.26f),
            )

            // 3. Yumuşak Radial Bokeh Işık Baloncukları
            drawBokehOrb(
                color = bokehWarm,
                center = Offset(w * 0.14f, h * (0.19f + drift * 0.012f)),
                radius = w * 0.26f,
            )
            drawBokehOrb(
                color = bokehCool,
                center = Offset(w * 0.88f, h * (0.31f - drift * 0.015f)),
                radius = w * 0.34f,
            )
            drawBokehOrb(
                color = bokehAccent,
                center = Offset(w * 0.22f, h * (0.63f + drift * 0.010f)),
                radius = w * 0.24f,
            )
            drawBokehOrb(
                color = bokehWarm.copy(alpha = bokehWarm.alpha * 0.75f),
                center = Offset(w * 0.80f, h * (0.76f - drift * 0.010f)),
                radius = w * 0.22f,
            )

            // 4. Parıldayan 4 Köşeli Yıldızlar
            BackdropSparkles.forEach { sp ->
                val wave = 0.5f + 0.5f * sin(((twinklePhase + sp.phaseOffset) * 2f * PI).toFloat())
                val alpha = 0.22f + wave * 0.68f
                val radiusPx = (sp.baseRadiusDp * (0.72f + wave * 0.45f)).dp.toPx()
                val center = Offset(
                    x = w * sp.xFraction,
                    y = h * sp.yFraction + drift * 4.dp.toPx() * (if (sp.isGold) 1f else -1f),
                )
                val starColor = if (sp.isGold) {
                    Color(0xFFFFE066).copy(alpha = alpha)
                } else {
                    Color.White.copy(alpha = alpha * if (isDark) 0.9f else 0.95f)
                }
                drawFourPointStar(center = center, radius = radiusPx, color = starColor)
            }

            // 5. Alt Dalga Katmanı (Arka)
            val pathBack = Path().apply {
                moveTo(0f, h * 0.91f)
                cubicTo(
                    w * 0.26f, h * 0.87f,
                    w * 0.66f, h * 0.95f,
                    w, h * 0.89f,
                )
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = pathBack, color = waveBack)

            // 6. Alt Dalga Katmanı (Ön + İnce Işıklı Kenar)
            val pathFront = Path().apply {
                moveTo(0f, h * 0.945f)
                cubicTo(
                    w * 0.34f, h * 0.985f,
                    w * 0.70f, h * 0.915f,
                    w, h * 0.95f,
                )
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = pathFront, color = waveFront)

            val rimPath = Path().apply {
                moveTo(0f, h * 0.945f)
                cubicTo(
                    w * 0.34f, h * 0.985f,
                    w * 0.70f, h * 0.915f,
                    w, h * 0.95f,
                )
            }
            drawPath(
                path = rimPath,
                color = waveRim,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
            )

            // 7. Hafif Köşe Vinyeti (odak ortada kalsın)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = if (isDark) 0.26f else 0.08f),
                    ),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = maxOf(w, h) * 0.75f,
                ),
            )
        }
        content()
    }
}

private fun DrawScope.drawBokehOrb(
    color: Color,
    center: Offset,
    radius: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color,
                color.copy(alpha = color.alpha * 0.35f),
                Color.Transparent,
            ),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

internal fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.24f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.5f, center.y - inner * 0.5f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.5f, center.y + inner * 0.5f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.5f, center.y + inner * 0.5f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.5f, center.y - inner * 0.5f, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}
