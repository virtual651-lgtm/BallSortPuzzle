/*
 * com.example.ballsort.ui.components
 * Açılış ekranıyla uyumlu 3D parlak, metalik çerçeveli oyun alt araç çubuğu:
 * Geri Al, Top Takası, İpucu ve Ekstra Tüp (+1).
 */
package com.example.ballsort.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ballsort.R
import com.example.ballsort.domain.GameEconomy
import com.example.ballsort.ui.theme.EmeraldBorderBrushColors
import com.example.ballsort.ui.theme.GoldBorderBrushColors
import com.example.ballsort.ui.theme.RoyalBlueBorderColors
import com.example.ballsort.ui.theme.RoyalVioletBorderColors

@Composable
fun GameBottomBar(
    canUndo: Boolean,
    freeUndosRemaining: Int = 3,
    undoTokens: Int = 0,
    coins: Int = 0,
    extraTubeAvailable: Boolean = true,
    extraTubeTokens: Int = 0,
    swapTokens: Int = 0,
    isSwapMode: Boolean = false,
    isSolvingHint: Boolean = false,
    onUndo: () -> Unit,
    onSwap: () -> Unit,
    onHint: () -> Unit,
    onAddTube: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val undoBadge = when {
        freeUndosRemaining > 0 -> "$freeUndosRemaining"
        undoTokens > 0 -> "${undoTokens}x"
        else -> "${GameEconomy.UNDO_COST}🪙"
    }

    val swapBadge = when {
        isSwapMode -> "✕"
        swapTokens > 0 -> "${swapTokens}x"
        else -> "${GameEconomy.SWAP_COST}🪙"
    }

    val hintBadge = "${GameEconomy.HINT_COST}🪙"

    val tubeBadge = when {
        extraTubeTokens > 0 -> "${extraTubeTokens}x"
        else -> "${GameEconomy.EXTRA_TUBE_COST}🪙"
    }

    Surface(
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            // Geri Al (Undo) — Safir Mavi
            CircularGameAction(
                icon = Icons.AutoMirrored.Filled.Undo,
                label = stringResource(R.string.action_undo),
                badgeText = undoBadge,
                enabled = canUndo && !isSwapMode,
                isDark = isDark,
                topColor = Color(0xFF42A5F5),
                bottomColor = Color(0xFF1565C0),
                lipColor = Color(0xFF0D3C7D),
                ringColors = RoyalBlueBorderColors,
                onClick = onUndo,
            )

            // Top Takası (Swap Booster) — Mor / Aktifken Altın
            CircularGameAction(
                icon = Icons.Default.SwapHoriz,
                label = stringResource(R.string.action_swap),
                badgeText = swapBadge,
                enabled = true,
                isDark = isDark,
                isHighlighted = isSwapMode,
                topColor = if (isSwapMode) Color(0xFFFFDF5D) else Color(0xFFAB47BC),
                bottomColor = if (isSwapMode) Color(0xFFF57C00) else Color(0xFF6A1B9A),
                lipColor = if (isSwapMode) Color(0xFF9C4700) else Color(0xFF410D63),
                ringColors = if (isSwapMode) GoldBorderBrushColors else RoyalVioletBorderColors,
                onClick = onSwap,
            )

            // İpucu (Hint / Ampul) — Altın / Kehribar
            CircularGameAction(
                icon = Icons.Default.Lightbulb,
                label = stringResource(R.string.action_hint),
                badgeText = hintBadge,
                enabled = !isSolvingHint && !isSwapMode,
                loading = isSolvingHint,
                isDark = isDark,
                topColor = Color(0xFFFFD54F),
                bottomColor = Color(0xFFEF8F00),
                lipColor = Color(0xFF9C5400),
                ringColors = GoldBorderBrushColors,
                onClick = onHint,
            )

            // Ekstra Tüp (+1) — Zümrüt Yeşili
            if (extraTubeAvailable) {
                CircularGameAction(
                    icon = Icons.Default.AddBox,
                    label = stringResource(R.string.action_add_tube),
                    badgeText = tubeBadge,
                    enabled = !isSwapMode,
                    isDark = isDark,
                    topColor = Color(0xFF66BB6A),
                    bottomColor = Color(0xFF2E7D32),
                    lipColor = Color(0xFF144B18),
                    ringColors = EmeraldBorderBrushColors,
                    onClick = onAddTube,
                )
            }
        }
    }
}

@Composable
private fun CircularGameAction(
    icon: ImageVector,
    label: String,
    badgeText: String?,
    enabled: Boolean,
    isDark: Boolean,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    ringColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    isHighlighted: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 0.96f
            isPressed -> 0.88f
            isHighlighted -> 1.07f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.52f),
        label = "actionScale_$label",
    )

    val labelColor = when {
        isHighlighted -> if (isDark) Color(0xFFFFD54F) else Color(0xFFB85B00)
        isDark -> Color(0xFFFFF3CC)
        else -> Color(0xFF1B4332)
    }

    val buttonSize = 56.dp
    val lip = 4.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .scale(scale)
            .alpha(if (enabled || loading) 1f else 0.50f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(width = buttonSize, height = buttonSize + lip)
                    .clickable(
                        enabled = enabled && !loading,
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    ),
            ) {
                // Alt 3D dudak gölgesi
                Box(
                    modifier = Modifier
                        .size(buttonSize)
                        .align(Alignment.BottomCenter)
                        .shadow(
                            elevation = if (enabled) 7.dp else 1.dp,
                            shape = CircleShape,
                            spotColor = lipColor,
                        )
                        .background(lipColor, CircleShape),
                )

                // Üst parlak 3D kubbe
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(buttonSize)
                        .offset(y = if (isPressed && enabled) 3.dp else 0.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                        .border(BorderStroke(2.2.dp, Brush.linearGradient(ringColors)), CircleShape),
                ) {
                    // Üst cam parlama
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth(0.76f)
                            .fillMaxHeight(0.42f)
                            .padding(top = 3.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                                ),
                                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                            ),
                    )

                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White,
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            // Parlak Rozet (Badge)
            if (badgeText != null) {
                val isCoinBadge = badgeText.contains("🪙")
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-2).dp)
                        .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                        .shadow(elevation = 3.dp, shape = RoundedCornerShape(10.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                if (isCoinBadge) {
                                    listOf(Color(0xFFFFCA28), Color(0xFFF57C00))
                                } else {
                                    listOf(Color(0xFFAB47BC), Color(0xFF6A1B9A))
                                },
                            ),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .border(1.2.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = TextStyle(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                shadow = Shadow(
                    color = if (isDark) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.8f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 3f,
                ),
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
