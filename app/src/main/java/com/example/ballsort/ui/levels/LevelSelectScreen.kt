/*
 * com.example.ballsort.ui.levels
 * Açılış ekranıyla uyumlu 3D parlak, altın çerçeveli seviye seçim ızgarası
 * (Royal Pacing, Zor/Süper Zor/Boss rozetleri, altın kapsülü ve kilitler).
 */
package com.example.ballsort.ui.levels

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ballsort.R
import com.example.ballsort.domain.model.LevelTier
import com.example.ballsort.domain.model.PalaceTheme
import com.example.ballsort.ui.components.GameBackdrop
import com.example.ballsort.ui.components.RoyalMedallionButton
import com.example.ballsort.ui.components.RoyalPillBadge
import com.example.ballsort.ui.theme.EmeraldBorderBrushColors
import com.example.ballsort.ui.theme.GoldBorderBrushColors
import com.example.ballsort.ui.theme.RoyalBlueBorderColors
import com.example.ballsort.ui.theme.RoyalRoseBorderColors
import com.example.ballsort.ui.theme.RoyalVioletBorderColors
import kotlinx.coroutines.delay

@Composable
fun LevelSelectScreen(
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    viewModel: LevelSelectViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bossGlowTransition = rememberInfiniteTransition(label = "bossGlow")
    val bossPulse by bossGlowTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bossPulse",
    )

    GameBackdrop(modifier = Modifier.fillMaxSize()) {
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                // 3D Üst Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    RoyalMedallionButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        label = null,
                        isDark = isDark,
                        topColor = if (isDark) Color(0xFF3A4491) else Color(0xFF66BB6A),
                        bottomColor = if (isDark) Color(0xFF1D2359) else Color(0xFF2E7D32),
                        lipColor = if (isDark) Color(0xFF0E1236) else Color(0xFF1B5E20),
                        iconTint = if (isDark) Color(0xFFFFF3C4) else Color.White,
                        ringColors = GoldBorderBrushColors,
                        size = 44.dp,
                        iconSize = 22.dp,
                        onClick = onBack,
                    )

                    Text(
                        text = stringResource(R.string.levels_title),
                        style = TextStyle(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            shadow = Shadow(
                                color = if (isDark) Color.Black.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.85f),
                                offset = Offset(0f, 2f),
                                blurRadius = 4f,
                            ),
                        ),
                        color = if (isDark) Color.White else Color(0xFF1B4332),
                    )

                    RoyalPillBadge(
                        isDark = isDark,
                        borderColors = GoldBorderBrushColors,
                        backgroundColors = if (isDark) {
                            listOf(Color(0xFF4A3106), Color(0xFF2A1B02))
                        } else {
                            listOf(Color(0xFFFFF8E1), Color(0xFFFFE082))
                        },
                        modifier = Modifier.height(36.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(text = "🪙", fontSize = 14.sp)
                            Text(
                                text = "${uiState.coins}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isDark) Color(0xFFFFD54F) else Color(0xFF5D3A00),
                            )
                        }
                    }
                }

                // Aktif Saray / Çağ Şeridi (Minik Saray Madalyonu ile)
                val activePacing = PalaceTheme.getPacing(uiState.unlockedLevel)
                val eraArt = com.example.ballsort.ui.theme.PalaceArtwork.eraDrawableFor(uiState.unlockedLevel)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                ) {
                    RoyalPillBadge(
                        isDark = isDark,
                        borderColors = GoldBorderBrushColors,
                        backgroundColors = if (isDark) {
                            listOf(Color(0xFF3E2908), Color(0xFF241602))
                        } else {
                            listOf(Color(0xFFFFF8E1), Color(0xFFFFE082))
                        },
                        modifier = Modifier.height(36.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = eraArt),
                                contentDescription = activePacing.eraName,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .border(1.dp, Brush.linearGradient(GoldBorderBrushColors), androidx.compose.foundation.shape.CircleShape),
                            )
                            Text(
                                text = "${activePacing.eraName} • Açık Bölüm: ${uiState.unlockedLevel}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color(0xFFFFE082) else Color(0xFF5D3A00),
                            )
                        }
                    }
                }

                // 3D Seviye Kartları Izgarası
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 84.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(uiState.totalLevels) { index ->
                        val levelId = index + 1
                        val unlocked = levelId <= uiState.unlockedLevel
                        val isCurrent = levelId == uiState.unlockedLevel
                        val result = uiState.results[levelId]
                        val pacing = PalaceTheme.getPacing(levelId)
                        val isBoss = pacing.tier == LevelTier.BOSS

                        val tierBadge = when (pacing.tier) {
                            LevelTier.NORMAL -> null
                            LevelTier.HARD -> "ZOR" to Color(0xFF8E24AA)
                            LevelTier.SUPER_HARD -> "SÜPER" to Color(0xFFD32F2F)
                            LevelTier.BOSS -> "👑 BOSS" to Color(0xFFF57C00)
                        }

                        var visible by remember { mutableStateOf(false) }
                        LaunchedEffect(levelId) {
                            delay((index % 20 * 14L).coerceAtMost(220L))
                            visible = true
                        }

                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val pressScale by animateFloatAsState(
                            targetValue = when {
                                isPressed && unlocked -> 0.92f
                                isCurrent || (isBoss && unlocked) -> bossPulse
                                else -> 1f
                            },
                            animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
                            label = "cardPress_$levelId",
                        )

                        val (topCol, bottomCol, lipCol, borderCols, textCol) = when {
                            !unlocked -> TilePalette(
                                top = if (isDark) Color(0xFF1F244D) else Color(0xFFCFD8DC),
                                bottom = if (isDark) Color(0xFF141838) else Color(0xFFB0BEC5),
                                lip = if (isDark) Color(0xFF0A0D22) else Color(0xFF78909C),
                                border = listOf(Color.White.copy(alpha = 0.25f), Color.Gray.copy(alpha = 0.35f)),
                                text = if (isDark) Color(0xFF8E97C2) else Color(0xFF455A64),
                            )
                            isBoss -> TilePalette(
                                top = Color(0xFFFFDF5D),
                                bottom = Color(0xFFF57C00),
                                lip = Color(0xFF9C4700),
                                border = GoldBorderBrushColors,
                                text = Color.White,
                            )
                            pacing.tier == LevelTier.SUPER_HARD -> TilePalette(
                                top = Color(0xFFEF5350),
                                bottom = Color(0xFFB71C1C),
                                lip = Color(0xFF6B0A0A),
                                border = RoyalRoseBorderColors,
                                text = Color.White,
                            )
                            pacing.tier == LevelTier.HARD -> TilePalette(
                                top = Color(0xFFAB47BC),
                                bottom = Color(0xFF6A1B9A),
                                lip = Color(0xFF3E0B5E),
                                border = RoyalVioletBorderColors,
                                text = Color.White,
                            )
                            isCurrent -> TilePalette(
                                top = Color(0xFF66BB6A),
                                bottom = Color(0xFF2E7D32),
                                lip = Color(0xFF144B18),
                                border = GoldBorderBrushColors,
                                text = Color.White,
                            )
                            else -> TilePalette(
                                top = if (isDark) Color(0xFF3A4E9C) else Color(0xFFFFFFFF),
                                bottom = if (isDark) Color(0xFF23306B) else Color(0xFFE3F2E5),
                                lip = if (isDark) Color(0xFF12183E) else Color(0xFF96C79B),
                                border = if (isDark) RoyalBlueBorderColors else EmeraldBorderBrushColors,
                                text = if (isDark) Color.White else Color(0xFF1B4332),
                            )
                        }

                        val shape = RoundedCornerShape(18.dp)
                        val lip = 4.dp

                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.84f, animationSpec = spring(dampingRatio = 0.65f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .aspectRatio(0.92f)
                                    .scale(pressScale)
                                    .alpha(if (unlocked) 1f else 0.78f)
                                    .clickable(
                                        enabled = unlocked,
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = { onSelectLevel(levelId) },
                                    ),
                            ) {
                                // Alt 3D dudak
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = lip)
                                        .shadow(
                                            elevation = if (unlocked) 5.dp else 1.dp,
                                            shape = shape,
                                            spotColor = lipCol,
                                        )
                                        .background(lipCol, shape),
                                )

                                // Üst parlak yüz
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = lip)
                                        .offset(y = if (isPressed && unlocked) 3.dp else 0.dp)
                                        .clip(shape)
                                        .background(Brush.verticalGradient(listOf(topCol, bottomCol)))
                                        .border(BorderStroke(if (isCurrent || isBoss) 2.2.dp else 1.6.dp, Brush.linearGradient(borderCols)), shape),
                                ) {
                                    // Üst cam parlama şeridi
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .fillMaxWidth()
                                            .fillMaxHeight(0.42f)
                                            .padding(horizontal = 3.dp, vertical = 2.dp)
                                            .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                                            .background(Color.White.copy(alpha = if (unlocked) 0.28f else 0.14f)),
                                    )

                                    if (tierBadge != null && unlocked) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .background(tierBadge.second, RoundedCornerShape(bottomStart = 9.dp))
                                                .padding(horizontal = 5.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = tierBadge.first,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                            )
                                        }
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 4.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = levelId.toString(),
                                            style = TextStyle(
                                                fontSize = 21.sp,
                                                fontWeight = FontWeight.Black,
                                                shadow = if (textCol == Color.White) {
                                                    Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 2f), 3f)
                                                } else {
                                                    Shadow.None
                                                },
                                            ),
                                            color = textCol,
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        if (!unlocked) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = stringResource(R.string.levels_locked),
                                                tint = textCol.copy(alpha = 0.85f),
                                                modifier = Modifier.size(16.dp),
                                            )
                                        } else if (result != null) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                for (s in 1..3) {
                                                    Icon(
                                                        imageVector = if (s <= result.stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                                        contentDescription = null,
                                                        tint = if (s <= result.stars) Color(0xFFFFD54F) else textCol.copy(alpha = 0.35f),
                                                        modifier = Modifier.size(14.dp),
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(1.dp))
                                            Text(
                                                text = stringResource(R.string.levels_best_moves, result.bestMoves),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textCol.copy(alpha = 0.85f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class TilePalette(
    val top: Color,
    val bottom: Color,
    val lip: Color,
    val border: List<Color>,
    val text: Color,
)
