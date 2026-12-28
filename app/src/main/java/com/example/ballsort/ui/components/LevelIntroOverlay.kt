/*
 * com.example.ballsort.ui.components
 * Bölüm başlangıcında gösterilen Osmanlı / Saray temalı animasyonlu giriş kartı.
 * Normal, Zor, Süper Zor ve Hükümdar (Boss) bölümlerine göre renk, unvan ve efekt değişir.
 * Dokunarak anında kapatılabilir veya kısa süre sonra kendiliğinden kaybolur.
 */
package com.example.ballsort.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ballsort.domain.model.LevelPacing
import com.example.ballsort.domain.model.LevelTier
import com.example.ballsort.ui.theme.GoldBorderBrushColors
import com.example.ballsort.ui.theme.PalaceArtwork
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LevelIntroOverlay(
    levelId: Int,
    pacing: LevelPacing?,
    isDaily: Boolean,
    isDuel: Boolean,
    isVisible: Boolean,
    hasMysteryBalls: Boolean = false,
    hasMoveLimit: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (pacing == null || levelId <= 0 || isDaily || isDuel) return

    var showing by remember(levelId) { mutableStateOf(false) }

    val durationMs = when (pacing.tier) {
        LevelTier.BOSS -> 2200L
        LevelTier.SUPER_HARD -> 1850L
        LevelTier.HARD -> 1650L
        LevelTier.NORMAL -> 1350L
    }

    LaunchedEffect(levelId, isVisible) {
        if (isVisible) {
            showing = true
            delay(durationMs)
            showing = false
        } else {
            showing = false
        }
    }

    val isBoss = pacing.tier == LevelTier.BOSS
    val eraTheme = PalaceArtwork.eraThemeFor(levelId)
    val (bgTop, bgBottom, accentGlow, badgeLabel) = when (pacing.tier) {
        LevelTier.NORMAL -> IntroTheme(
            top = eraTheme.badgeTop,
            bottom = eraTheme.badgeBottom,
            accent = eraTheme.accentColor,
            badge = null,
        )
        LevelTier.HARD -> IntroTheme(
            top = Color(0xFF6A1B9A),
            bottom = Color(0xFF310B4F),
            accent = Color(0xFFCE93D8),
            badge = "ZOR BÖLÜM",
        )
        LevelTier.SUPER_HARD -> IntroTheme(
            top = Color(0xFFB71C1C),
            bottom = Color(0xFF560A0A),
            accent = Color(0xFFEF9A9A),
            badge = "SÜPER ZOR",
        )
        LevelTier.BOSS -> IntroTheme(
            top = Color(0xFF5C2B00),
            bottom = Color(0xFF281000),
            accent = eraTheme.accentColor,
            badge = "👑 HÜKÜMDAR KARŞILAŞMASI",
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "LevelIntroAnim")
    val rayRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rayRotation",
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    AnimatedVisibility(
        visible = showing,
        enter = fadeIn(tween(220)) + scaleIn(
            initialScale = 0.72f,
            animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
        ),
        exit = fadeOut(tween(280)) + scaleOut(targetScale = 1.06f, animationSpec = tween(280)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isBoss) 0.52f else 0.28f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { showing = false },
                ),
        ) {
            // Arkada dönen altın ışık huzmeleri (Boss / Zor / Süper Zor)
            if (pacing.tier != LevelTier.NORMAL) {
                Canvas(modifier = Modifier.size(300.dp)) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    rotate(degrees = rayRotation, pivot = c) {
                        val rayCount = if (isBoss) 12 else 8
                        for (i in 0 until rayCount) {
                            rotate(degrees = (360f / rayCount) * i, pivot = c) {
                                val path = Path().apply {
                                    moveTo(c.x, c.y)
                                    lineTo(c.x - 18.dp.toPx(), 0f)
                                    lineTo(c.x + 18.dp.toPx(), 0f)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    brush = Brush.verticalGradient(
                                        listOf(accentGlow.copy(alpha = if (isBoss) 0.34f else 0.20f), Color.Transparent),
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Ana Osmanlı Kemerli / Altın Çerçeveli Arma Kartı
            val shape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .shadow(
                        elevation = if (isBoss) 22.dp else 14.dp,
                        shape = shape,
                        spotColor = accentGlow,
                    )
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                    .border(
                        BorderStroke(
                            width = if (isBoss) 3.dp else 2.2.dp,
                            brush = Brush.linearGradient(GoldBorderBrushColors),
                        ),
                        shape = shape,
                    ),
            ) {
                // Köşelerde ince 8 köşeli Osmanlı yıldızı süslemesi
                Canvas(modifier = Modifier.matchParentSize()) {
                    val r = 10.dp.toPx()
                    val pad = 16.dp.toPx()
                    val starCol = Color(0xFFFFE082).copy(alpha = 0.28f)
                    drawEightPointStar(Offset(pad, pad), r, starCol)
                    drawEightPointStar(Offset(size.width - pad, pad), r, starCol)
                    drawEightPointStar(Offset(pad, size.height - pad), r, starCol)
                    drawEightPointStar(Offset(size.width - pad, size.height - pad), r, starCol)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                ) {
                    // Üst Osmanlı Saray / Hükümdar Altın Madalyon Portresi
                    val medallionSize = if (isBoss) 128.dp else 104.dp
                    val artworkRes = PalaceArtwork.introDrawableFor(pacing)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(medallionSize)
                            .scale(if (isBoss) pulse else 1f)
                            .shadow(
                                elevation = if (isBoss) 16.dp else 10.dp,
                                shape = CircleShape,
                                spotColor = accentGlow,
                            )
                            .clip(CircleShape)
                            .border(
                                BorderStroke(
                                    width = if (isBoss) 3.5.dp else 2.8.dp,
                                    brush = Brush.linearGradient(GoldBorderBrushColors),
                                ),
                                shape = CircleShape,
                            ),
                    ) {
                        Image(
                            painter = painterResource(id = artworkRes),
                            contentDescription = pacing.bossTitle ?: pacing.eraName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Saray / Çağ adı
                    Text(
                        text = pacing.eraName.uppercase(),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        color = Color(0xFFFFE082),
                        textAlign = TextAlign.Center,
                    )

                    if (badgeLabel != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = accentGlow.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .border(
                                    BorderStroke(1.dp, accentGlow.copy(alpha = 0.75f)),
                                    RoundedCornerShape(12.dp),
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = badgeLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                                color = Color.White,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Ana başlık: Boss'ta hükümdar unvanı, diğerlerinde Bölüm numarası
                    val headline = if (isBoss && pacing.bossTitle != null) {
                        pacing.bossTitle
                    } else {
                        "Bölüm $levelId"
                    }
                    Text(
                        text = headline,
                        style = TextStyle(
                            fontSize = if (isBoss) 28.sp else 30.sp,
                            fontWeight = FontWeight.Black,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.65f),
                                offset = Offset(0f, 3f),
                                blurRadius = 6f,
                            ),
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    if (isBoss) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Bölüm $levelId",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF3C4),
                        )
                    }

                    if (hasMysteryBalls || hasMoveLimit) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val mechanicText = when {
                            hasMysteryBalls && hasMoveLimit -> "❓ Gizli Toplar  •  ⏳ Hamle Sınırı"
                            hasMysteryBalls -> "❓ Gizli Toplar"
                            else -> "⏳ Hamle Sınırı"
                        }
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color.Black.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .border(
                                    BorderStroke(1.dp, Color(0xFFFFE082).copy(alpha = 0.6f)),
                                    RoundedCornerShape(10.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = mechanicText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFE082),
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class IntroTheme(
    val top: Color,
    val bottom: Color,
    val accent: Color,
    val badge: String?,
)

private fun DrawScope.drawEightPointStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.48f
    val path = Path()
    for (i in 0 until 16) {
        val angle = (i * 22.5 - 90.0) * (PI / 180.0)
        val r = if (i % 2 == 0) radius else inner
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
