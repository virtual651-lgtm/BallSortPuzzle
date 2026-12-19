/*
 * com.example.ballsort.ui.components
 * Açılış ekranı görsel diliyle uyumlu 3D parlak, altın çerçeveli ortak casual UI bileşenleri.
 */
package com.example.ballsort.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ballsort.ui.theme.GoldBorderBrushColors

/**
 * 3D kabartmalı, üst parlama şeritli, animasyonlu parıltı (shimmer) geçişli ana aksiyon butonu.
 */
@Composable
fun RoyalGlossyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    height: Dp = 58.dp,
    cornerRadius: Dp = 28.dp,
    lipDepth: Dp = 5.dp,
    topColor: Color,
    midColor: Color,
    bottomColor: Color,
    lipColor: Color,
    borderColors: List<Color> = GoldBorderBrushColors,
    contentColor: Color = Color.White,
    textShadowColor: Color = Color(0xFF1F0D1B),
    pulseEnabled: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "RoyalBtnAnim")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (pulseEnabled) 1.028f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -220f,
        targetValue = 980f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else pulseScale,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "btnScale",
    )
    val faceOffsetY = if (isPressed) (lipDepth - 1.dp) else 0.dp
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .height(height + lipDepth)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        // Alt 3D dudak / gölge katmanı
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    spotColor = lipColor,
                    ambientColor = lipColor,
                )
                .background(color = lipColor, shape = shape),
        )

        // Üst parlak yüz katmanı
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = faceOffsetY)
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(topColor, midColor, bottomColor),
                    ),
                )
                .border(
                    BorderStroke(
                        width = 2.5.dp,
                        brush = Brush.linearGradient(borderColors),
                    ),
                    shape = shape,
                ),
        ) {
            // Üst cam parlaklık şeridi
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.46f)
                    .padding(horizontal = 6.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius, bottomStart = 12.dp, bottomEnd = 12.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.44f),
                                Color.White.copy(alpha = 0.08f),
                            ),
                        ),
                    ),
            )

            // Diyagonal canlı shimmer geçişi
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent,
                            ),
                            start = Offset(shimmerOffset, 0f),
                            end = Offset(shimmerOffset + 120f, 120f),
                        ),
                    ),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 20.dp),
            ) {
                if (leadingIcon != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color.White.copy(alpha = 0.26f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                    ) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        letterSpacing = 0.6.sp,
                        shadow = Shadow(
                            color = textShadowColor.copy(alpha = 0.72f),
                            offset = Offset(0f, 3f),
                            blurRadius = 5f,
                        ),
                    ),
                )
            }
        }
    }
}

/**
 * Üst barda kullanılan altın çerçeveli, parlak kapsül göstergeler (Altın, Yıldız/Kupa vb.).
 */
@Composable
fun RoyalPillBadge(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    borderColors: List<Color> = GoldBorderBrushColors,
    backgroundColors: List<Color>? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    val bg = backgroundColors ?: if (isDark) {
        listOf(Color(0xFF282E6E), Color(0xFF161A45))
    } else {
        listOf(Color(0xFFFFFDF4), Color(0xFFF3E9C9))
    }

    val clickableMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .shadow(
                elevation = 5.dp,
                shape = shape,
                spotColor = if (isDark) Color.Black else Color(0xFF5D4037),
            )
            .clip(shape)
            .background(Brush.verticalGradient(bg))
            .border(BorderStroke(1.8.dp, Brush.linearGradient(borderColors)), shape = shape)
            .then(clickableMod),
    ) {
        // Üst ince parlama şeridi
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(Color.White.copy(alpha = if (isDark) 0.14f else 0.55f)),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            content()
        }
    }
}

/**
 * 3D metalik halkalı, parlak kubbeli dairesel menü madalyonu (Seviyeler, Başarılar, Tema, Ayarlar).
 */
@Composable
fun RoyalMedallionButton(
    icon: ImageVector,
    label: String?,
    isDark: Boolean,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    iconTint: Color = Color.White,
    ringColors: List<Color> = GoldBorderBrushColors,
    size: Dp = 56.dp,
    iconSize: Dp = 26.dp,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.5f),
        label = "medallionScale",
    )
    val lip = 4.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.scale(scale),
    ) {
        Box(
            modifier = Modifier
                .size(width = size, height = size + lip)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
        ) {
            // Alt 3D dudak
            Box(
                modifier = Modifier
                    .size(size)
                    .align(Alignment.BottomCenter)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        spotColor = lipColor,
                    )
                    .background(lipColor, CircleShape),
            )
            // Üst parlak madalyon yüzeyi
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(size)
                    .offset(y = if (isPressed) 3.dp else 0.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                    .border(BorderStroke(2.2.dp, Brush.linearGradient(ringColors)), CircleShape),
            ) {
                // Üst yansıma
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(0.76f)
                        .fillMaxHeight(0.42f)
                        .padding(top = 3.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.45f),
                                    Color.Transparent,
                                ),
                            ),
                            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                        ),
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize),
                )
            }
        }
        if (label != null) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) Color(0xFFFFF3CC) else Color(0xFF1B4332),
                maxLines = 1,
                style = TextStyle(
                    shadow = Shadow(
                        color = if (isDark) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.75f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 3f,
                    ),
                ),
            )
        }
    }
}

/**
 * Ana menüdeki 2x2 oyun modları için 3D kabartmalı, parlak, ikonlu renkli kart butonu.
 */
@Composable
fun RoyalModeCard(
    title: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    borderColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "modeCardScale",
    )
    val shape = RoundedCornerShape(18.dp)
    val lip = 4.dp
    val faceHeight = 52.dp

    Box(
        modifier = modifier
            .height(faceHeight + lip)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        // Alt 3D dudak
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(faceHeight)
                .align(Alignment.BottomCenter)
                .shadow(elevation = 6.dp, shape = shape, spotColor = lipColor)
                .background(lipColor, shape),
        )

        // Ana parlak kart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(faceHeight)
                .offset(y = if (isPressed) 3.dp else 0.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(BorderStroke(1.8.dp, Brush.linearGradient(borderColors)), shape),
        ) {
            // Üst parlama
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.34f),
                                Color.White.copy(alpha = 0.05f),
                            ),
                        ),
                    ),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.24f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.45f),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 3f,
                            ),
                        ),
                    )
                    if (badgeText != null) {
                        Text(
                            text = badgeText,
                            color = Color(0xFFFFF59D),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
