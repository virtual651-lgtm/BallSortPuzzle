/*
 * com.example.ballsort.ui.components
 * Oyuna özgü saray atmosferli gradyan, süzülen bokeh parıltıları ve yumuşak dalga sahne arka planı.
 */
package com.example.ballsort.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.graphics.luminance

@Composable
fun GameBackdrop(
    modifier: Modifier = Modifier,
    eraIndex: Int = 0,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val normalizedEra = eraIndex.coerceAtLeast(0) % 4

    val gradientColors = if (isDark) {
        when (normalizedEra) {
            1 -> listOf(Color(0xFF1A0E2E), Color(0xFF261447), Color(0xFF301954)) // Sultan Divanı (Mor-Kehribar Gece)
            2 -> listOf(Color(0xFF0A1D2E), Color(0xFF102A42), Color(0xFF163554)) // Han Otağı (Safir Turkuaz Gece)
            3 -> listOf(Color(0xFF1E1218), Color(0xFF2D1924), Color(0xFF3A202D)) // Halife Köşkü (Yakut Gece)
            else -> listOf(Color(0xFF0C1033), Color(0xFF141847), Color(0xFF1B1E54)) // Şah Sarayı (Klasik Lacivert)
        }
    } else {
        when (normalizedEra) {
            1 -> listOf(Color(0xFFFFF8EE), Color(0xFFFDF1DC), Color(0xFFFAE7C8)) // Sultan Divanı (Sıcak Krem-Altın)
            2 -> listOf(Color(0xFFEFF8FC), Color(0xFFE1F2FA), Color(0xFFD2EBF7)) // Han Otağı (Ferah Turkuaz)
            3 -> listOf(Color(0xFFF9F2FA), Color(0xFFF2E6F5), Color(0xFFEBD9F0)) // Halife Köşkü (Soft Lavanta)
            else -> listOf(Color(0xFFF3FAF4), Color(0xFFE9F7EC), Color(0xFFDEF2E3)) // Şah Sarayı (Zümrüt Ferahlığı)
        }
    }

    val bokehColor = if (isDark) {
        when (normalizedEra) {
            1 -> Color(0xFF7E57C2).copy(alpha = 0.20f)
            2 -> Color(0xFF29B6F6).copy(alpha = 0.16f)
            3 -> Color(0xFFEC407A).copy(alpha = 0.15f)
            else -> Color(0xFF333A8A).copy(alpha = 0.24f)
        }
    } else {
        when (normalizedEra) {
            1 -> Color(0xFFFFCA28).copy(alpha = 0.22f)
            2 -> Color(0xFF81D4FA).copy(alpha = 0.28f)
            3 -> Color(0xFFCE93D8).copy(alpha = 0.22f)
            else -> Color(0xFFA5D6A7).copy(alpha = 0.32f)
        }
    }

    val waveBack = if (isDark) {
        Color(0xFF1E235E).copy(alpha = 0.45f)
    } else {
        when (normalizedEra) {
            1 -> Color(0xFFFFD54F).copy(alpha = 0.28f)
            2 -> Color(0xFF4FC3F7).copy(alpha = 0.25f)
            3 -> Color(0xFFBA68C8).copy(alpha = 0.22f)
            else -> Color(0xFF81C784).copy(alpha = 0.35f)
        }
    }

    val waveFront = if (isDark) {
        Color(0xFF16194A).copy(alpha = 0.75f)
    } else {
        when (normalizedEra) {
            1 -> Color(0xFFFFB300).copy(alpha = 0.42f)
            2 -> Color(0xFF0288D1).copy(alpha = 0.40f)
            3 -> Color(0xFF8E24AA).copy(alpha = 0.38f)
            else -> Color(0xFF2E7D32).copy(alpha = 0.65f)
        }
    }

    // Yavaş süzülen canlı bokeh animasyonu
    val floatTransition = rememberInfiniteTransition(label = "backdropFloat")
    val drift by floatTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bokehDrift",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val dx = drift * w * 0.025f
            val dy = drift * h * 0.018f

            // Yumuşak Süzülen Bokeh Işık Baloncukları
            drawCircle(
                color = bokehColor,
                radius = w * 0.28f,
                center = Offset(w * 0.12f + dx, h * 0.20f - dy),
            )
            drawCircle(
                color = bokehColor.copy(alpha = bokehColor.alpha * 0.7f),
                radius = w * 0.38f,
                center = Offset(w * 0.88f - dx, h * 0.35f + dy),
            )
            drawCircle(
                color = bokehColor.copy(alpha = bokehColor.alpha * 0.55f),
                radius = w * 0.22f,
                center = Offset(w * 0.25f + dx * 0.8f, h * 0.65f + dy),
            )

            // Alt Dalga Katmanı (Arka)
            val pathBack = Path().apply {
                moveTo(0f, h * 0.94f)
                cubicTo(
                    w * 0.25f, h * 0.90f,
                    w * 0.65f, h * 0.97f,
                    w, h * 0.92f,
                )
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = pathBack, color = waveBack)

            // Alt Dalga Katmanı (Ön)
            val pathFront = Path().apply {
                moveTo(0f, h * 0.96f)
                cubicTo(
                    w * 0.35f, h * 0.99f,
                    w * 0.70f, h * 0.92f,
                    w, h * 0.96f,
                )
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = pathFront, color = waveFront)
        }
        content()
    }
}

