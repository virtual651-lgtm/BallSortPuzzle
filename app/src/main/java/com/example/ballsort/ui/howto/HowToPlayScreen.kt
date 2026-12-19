/*
 * com.example.ballsort.ui.howto
 * Açılış ekranıyla uyumlu 3D altın çerçeveli interaktif Walkthrough (Nasıl Oynanır) rehberi.
 */
package com.example.ballsort.ui.howto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ballsort.R
import com.example.ballsort.ui.components.GameBackdrop
import com.example.ballsort.ui.components.RoyalGlossyButton
import com.example.ballsort.ui.components.RoyalMedallionButton
import com.example.ballsort.ui.components.RoyalPillBadge
import com.example.ballsort.ui.components.TubeView
import com.example.ballsort.ui.theme.EmeraldBorderBrushColors
import com.example.ballsort.ui.theme.GoldBorderBrushColors
import com.example.ballsort.ui.theme.RoyalBlueBorderColors
import kotlinx.coroutines.launch

private data class WalkthroughPage(
    val titleRes: Int,
    val descRes: Int,
    val preview: @Composable () -> Unit,
)

@Composable
fun HowToPlayScreen(
    onBack: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val pages = listOf(
        WalkthroughPage(
            titleRes = R.string.walkthrough_slide_1_title,
            descRes = R.string.walkthrough_slide_1_desc,
            preview = { GoalPreview() },
        ),
        WalkthroughPage(
            titleRes = R.string.walkthrough_slide_2_title,
            descRes = R.string.walkthrough_slide_2_desc,
            preview = { RulePreview() },
        ),
        WalkthroughPage(
            titleRes = R.string.walkthrough_slide_3_title,
            descRes = R.string.walkthrough_slide_3_desc,
            preview = { BoostersPreview() },
        ),
        WalkthroughPage(
            titleRes = R.string.walkthrough_slide_4_title,
            descRes = R.string.walkthrough_slide_4_desc,
            preview = { DuelPreview() },
        ),
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val isLastPage = pagerState.currentPage == pages.size - 1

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
                    .padding(innerPadding)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                // 3D Üst Bar: Geri Madalyonu, Başlık ve Geç Kapsülü
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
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
                        text = stringResource(R.string.howto_title),
                        style = TextStyle(
                            fontSize = 20.sp,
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
                        onClick = onBack,
                        modifier = Modifier.height(34.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.walkthrough_skip),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) Color(0xFFFFE082) else Color(0xFF1B4332),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3D Altın Çerçeveli Kaydırılabilir Kartlar
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) { pageIndex ->
                    val page = pages[pageIndex]
                    val cardShape = RoundedCornerShape(28.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp)
                            .shadow(
                                elevation = 10.dp,
                                shape = cardShape,
                                spotColor = if (isDark) Color.Black else Color(0xFF2E7D32).copy(alpha = 0.30f),
                            )
                            .clip(cardShape)
                            .background(
                                Brush.verticalGradient(
                                    if (isDark) listOf(Color(0xFF20275E).copy(alpha = 0.94f), Color(0xFF13173D).copy(alpha = 0.94f))
                                    else listOf(Color(0xFFFFFFFF).copy(alpha = 0.95f), Color(0xFFEAF6EA).copy(alpha = 0.95f)),
                                ),
                            )
                            .border(BorderStroke(2.2.dp, Brush.linearGradient(GoldBorderBrushColors)), cardShape),
                    ) {
                        // Üst cam parlama şeridi
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .fillMaxHeight(0.18f)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = if (isDark) 0.14f else 0.7f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                page.preview()
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = stringResource(page.titleRes),
                                    style = TextStyle(
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.Black,
                                        shadow = if (isDark) {
                                            Shadow(Color.Black.copy(alpha = 0.5f), Offset(0f, 2f), 4f)
                                        } else {
                                            Shadow.None
                                        },
                                    ),
                                    color = if (isDark) Color(0xFFFFE082) else Color(0xFF1B4332),
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = stringResource(page.descRes),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Alt Kısım: Nokta Göstergeleri ve 3D İleri / Başla Butonu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(pages.size) { index ->
                            val isSelected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(10.dp)
                                    .width(if (isSelected) 26.dp else 10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Brush.horizontalGradient(GoldBorderBrushColors)
                                        else Brush.horizontalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                            ),
                                        ),
                                    ),
                            )
                        }
                    }

                    RoyalGlossyButton(
                        text = if (isLastPage) stringResource(R.string.walkthrough_start)
                        else stringResource(R.string.walkthrough_next),
                        onClick = {
                            if (isLastPage) {
                                onBack()
                            } else {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        height = 46.dp,
                        cornerRadius = 24.dp,
                        lipDepth = 4.dp,
                        topColor = if (isLastPage) Color(0xFFFFDF5D) else Color(0xFF66BB6A),
                        midColor = if (isLastPage) Color(0xFFFFB300) else Color(0xFF388E3C),
                        bottomColor = if (isLastPage) Color(0xFFF57C00) else Color(0xFF1B5E20),
                        lipColor = if (isLastPage) Color(0xFF9C4700) else Color(0xFF0E3E14),
                        borderColors = GoldBorderBrushColors,
                        pulseEnabled = isLastPage,
                        modifier = Modifier.width(156.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalPreview() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DemoTube(tubes = listOf(0, 0, 0, 0))
        DemoTube(tubes = listOf(1, 1, 1, 1))
        DemoTube(tubes = emptyList())
    }
}

@Composable
private fun RulePreview() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DemoTube(tubes = listOf(0, 2, 1), isSelected = true)
        DemoTube(tubes = listOf(3, 1))
    }
}

@Composable
private fun BoostersPreview() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoosterCard(
            icon = Icons.AutoMirrored.Filled.Undo,
            label = stringResource(R.string.action_undo),
            topColor = Color(0xFF42A5F5),
            bottomColor = Color(0xFF1565C0),
            lipColor = Color(0xFF0D3C7D),
            borderColors = RoyalBlueBorderColors,
        )
        BoosterCard(
            icon = Icons.Default.Lightbulb,
            label = stringResource(R.string.action_hint),
            topColor = Color(0xFFFFD54F),
            bottomColor = Color(0xFFEF8F00),
            lipColor = Color(0xFF9C5400),
            borderColors = GoldBorderBrushColors,
        )
        BoosterCard(
            icon = Icons.Default.AddCircle,
            label = stringResource(R.string.action_add_tube),
            topColor = Color(0xFF66BB6A),
            bottomColor = Color(0xFF2E7D32),
            lipColor = Color(0xFF144B18),
            borderColors = EmeraldBorderBrushColors,
        )
    }
}

@Composable
private fun BoosterCard(
    icon: ImageVector,
    label: String,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    borderColors: List<Color>,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(modifier = Modifier.size(width = 88.dp, height = 96.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .align(Alignment.BottomCenter)
                .shadow(elevation = 6.dp, shape = shape, spotColor = lipColor)
                .background(lipColor, shape),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(BorderStroke(2.dp, Brush.linearGradient(borderColors)), shape),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.42f)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
                    .background(Color.White.copy(alpha = 0.28f)),
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(8.dp),
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun DuelPreview() {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .shadow(elevation = 8.dp, shape = shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (isDark) listOf(Color(0xFF283070), Color(0xFF171B47))
                    else listOf(Color(0xFFFFFFFF), Color(0xFFEAF6EA)),
                ),
            )
            .border(BorderStroke(2.dp, Brush.linearGradient(GoldBorderBrushColors)), shape)
            .padding(24.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(62.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF0277BD))), CircleShape)
                        .border(2.dp, Brush.linearGradient(RoyalBlueBorderColors), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Wi-Fi", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
            }
            Text(
                text = "VS",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFFB300),
                style = TextStyle(
                    shadow = Shadow(Color(0xFF6B3200).copy(alpha = 0.6f), Offset(0f, 3f), 4f),
                ),
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(62.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFFAB47BC), Color(0xFF6A1B9A))), CircleShape)
                        .border(2.dp, Brush.linearGradient(GoldBorderBrushColors), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "QR Kod", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun DemoTube(
    tubes: List<Int>,
    isSelected: Boolean = false,
) {
    TubeView(
        index = 0,
        tube = tubes,
        capacity = 4,
        tubeWidth = 46.dp,
        ballSize = 28.dp,
        isSelected = isSelected,
        isHintSource = false,
        isHintTarget = false,
        shakeToken = 0L,
        hiddenSlots = IntRange.EMPTY,
        colorBlind = false,
        onSlotMeasured = { _, _ -> },
        onTopExitMeasured = {},
        onClick = {},
    )
}
