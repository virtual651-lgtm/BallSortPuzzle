/*
 * com.example.ballsort.ui.menu
 * Ana menü ekranı.
 */
package com.example.ballsort.ui.menu

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ballsort.ui.components.GameBackdrop
import com.example.ballsort.ui.components.RoyalGlossyButton
import com.example.ballsort.ui.components.RoyalMedallionButton
import com.example.ballsort.ui.components.RoyalModeCard
import com.example.ballsort.ui.components.RoyalPillBadge
import com.example.ballsort.ui.components.drawFourPointStar
import com.example.ballsort.ui.theme.BallPalette
import com.example.ballsort.ui.theme.EmeraldBorderBrushColors
import com.example.ballsort.ui.theme.GoldBorderBrushColors
import com.example.ballsort.ui.theme.RoyalBlueBorderColors
import com.example.ballsort.ui.theme.RoyalRoseBorderColors
import com.example.ballsort.ui.theme.RoyalTealBorderColors
import com.example.ballsort.ui.theme.RoyalVioletBorderColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ballsort.domain.model.BotDifficulty
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ballsort.R
import com.example.ballsort.platform.LanDuelManager
import com.example.ballsort.platform.LanDuelState
import com.example.ballsort.platform.UpdateDownloadState
import com.example.ballsort.ui.components.QrCodeHelper
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable
fun MenuScreen(
    onPlayLevel: (Int) -> Unit,
    onOpenLevels: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHowTo: () -> Unit,
    viewModel: MenuViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lanState by viewModel.lanDuelState.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showAchievements by remember { mutableStateOf(false) }
    var showBotDifficultyDialog by remember { mutableStateOf(false) }
    var showLanLobby by remember { mutableStateOf(false) }
    var dismissedUpdateVersion by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(lanState) {
        if (showLanLobby && lanState is LanDuelState.InMatch) {
            showLanLobby = false
            onPlayLevel(-3)
        }
    }

    LaunchedEffect(uiState.shouldShowWalkthrough) {
        if (uiState.shouldShowWalkthrough) {
            viewModel.dismissInitialWalkthrough()
            onOpenHowTo()
        }
    }

    GameBackdrop(modifier = Modifier.fillMaxSize()) {
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) { innerPadding ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 18.dp, vertical = 6.dp),
            ) {
                // 1. ÜST BAR (Sol: 3D Ayarlar Madalyonu, Sağ: Altın & Kupa Kapsülleri)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoyalMedallionButton(
                        icon = Icons.Default.Settings,
                        label = null,
                        isDark = isDark,
                        topColor = if (isDark) Color(0xFF3A4491) else Color(0xFF66BB6A),
                        bottomColor = if (isDark) Color(0xFF1D2359) else Color(0xFF2E7D32),
                        lipColor = if (isDark) Color(0xFF0E1236) else Color(0xFF1B5E20),
                        iconTint = if (isDark) Color(0xFFFFF3C4) else Color.White,
                        ringColors = GoldBorderBrushColors,
                        size = 42.dp,
                        iconSize = 21.dp,
                        onClick = onOpenSettings,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RoyalPillBadge(
                            isDark = isDark,
                            borderColors = GoldBorderBrushColors,
                            backgroundColors = if (isDark) {
                                listOf(Color(0xFF4A3106), Color(0xFF2A1B02))
                            } else {
                                listOf(Color(0xFFFFF8E1), Color(0xFFFFE082))
                            },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🪙", fontSize = 15.sp)
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${uiState.coins}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isDark) Color(0xFFFFD54F) else Color(0xFF5D3A00),
                                )
                            }
                        }

                        RoyalPillBadge(
                            isDark = isDark,
                            borderColors = if (isDark) RoyalBlueBorderColors else GoldBorderBrushColors,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(21.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${uiState.totalStars}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isDark) Color.White else Color(0xFF1B4332),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(0.35f))

                // 2. HERO BÖLÜMÜ (3 Parlak Cam Tüp + Sıçrayan Damlacıklar & Yıldızlar)
                HeroTubesIllustration(isDark = isDark)

                Spacer(modifier = Modifier.height(4.dp))

                // 3D "Renk Tüpleri" Logosu (Açılış ekranı tarzı konturlu + parlak)
                RoyalLogoTitle(isDark = isDark)

                Spacer(modifier = Modifier.height(4.dp))

                val currentPacing = com.example.ballsort.domain.model.PalaceTheme.getPacing(uiState.nextLevelId)
                val badgeArtwork = com.example.ballsort.ui.theme.PalaceArtwork.introDrawableFor(currentPacing)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isDark) Color(0xFF281D0A).copy(alpha = 0.78f) else Color(0xFFFFF8E1).copy(alpha = 0.92f),
                    border = BorderStroke(
                        1.4.dp,
                        Brush.linearGradient(GoldBorderBrushColors),
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = 5.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                    ) {
                        Image(
                            painter = androidx.compose.ui.res.painterResource(id = badgeArtwork),
                            contentDescription = currentPacing.bossTitle ?: currentPacing.eraName,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(1.2.dp, Brush.linearGradient(GoldBorderBrushColors), CircleShape),
                        )
                        Text(
                            text = if (currentPacing.tier == com.example.ballsort.domain.model.LevelTier.BOSS && currentPacing.bossTitle != null) {
                                "👑 ${currentPacing.eraName} • ${currentPacing.bossTitle}"
                            } else {
                                "${currentPacing.eraName} • Bölüm ${uiState.nextLevelId}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = if (isDark) Color(0xFFFFE082) else Color(0xFF5D3A00),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(0.55f))

                // 3. BÜYÜK 3D KABARTMALI "BAŞLA" BUTONU (Shimmer + Nabız + Altın Çerçeve)
                RoyalGlossyButton(
                    text = if (uiState.hasInProgress) {
                        stringResource(R.string.menu_continue, uiState.nextLevelId)
                    } else {
                        stringResource(R.string.menu_play_short)
                    },
                    onClick = { onPlayLevel(uiState.nextLevelId) },
                    leadingIcon = Icons.Default.PlayArrow,
                    height = 56.dp,
                    cornerRadius = 30.dp,
                    lipDepth = 6.dp,
                    topColor = if (isDark) Color(0xFFFFDF5D) else Color(0xFF66BB6A),
                    midColor = if (isDark) Color(0xFFFFB300) else Color(0xFF388E3C),
                    bottomColor = if (isDark) Color(0xFFF57C00) else Color(0xFF1B5E20),
                    lipColor = if (isDark) Color(0xFFA64B00) else Color(0xFF0E3E14),
                    borderColors = GoldBorderBrushColors,
                    contentColor = Color.White,
                    textShadowColor = if (isDark) Color(0xFF6B3200) else Color(0xFF0A2E0F),
                    pulseEnabled = true,
                    modifier = Modifier.fillMaxWidth(0.94f),
                )

                Spacer(modifier = Modifier.weight(0.55f))

                // 4. 3'LÜ 3D MADALYON NAVİGASYON (Seviyeler, Başarılar, Tema)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoyalMedallionButton(
                        icon = Icons.Default.Leaderboard,
                        label = stringResource(R.string.menu_levels),
                        isDark = isDark,
                        topColor = Color(0xFF42A5F5),
                        bottomColor = Color(0xFF1565C0),
                        lipColor = Color(0xFF0D3C7D),
                        ringColors = GoldBorderBrushColors,
                        size = 56.dp,
                        iconSize = 26.dp,
                        onClick = onOpenLevels,
                    )
                    RoyalMedallionButton(
                        icon = Icons.Default.EmojiEvents,
                        label = stringResource(R.string.menu_achievements_tab),
                        isDark = isDark,
                        topColor = Color(0xFFFFD54F),
                        bottomColor = Color(0xFFEF8F00),
                        lipColor = Color(0xFF9C5400),
                        iconTint = Color(0xFFFFFDE7),
                        ringColors = GoldBorderBrushColors,
                        size = 62.dp,
                        iconSize = 30.dp,
                        onClick = { showAchievements = true },
                    )
                    RoyalMedallionButton(
                        icon = Icons.Default.Palette,
                        label = stringResource(R.string.menu_theme_tab),
                        isDark = isDark,
                        topColor = Color(0xFFAB47BC),
                        bottomColor = Color(0xFF6A1B9A),
                        lipColor = Color(0xFF410D63),
                        ringColors = GoldBorderBrushColors,
                        size = 56.dp,
                        iconSize = 26.dp,
                        onClick = onOpenSettings,
                    )
                }

                Spacer(modifier = Modifier.weight(0.55f))

                // 5. 2x2 RENKLİ 3D OYUN MODU KARTLARI
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    RoyalModeCard(
                        title = stringResource(R.string.menu_duel_bot),
                        icon = Icons.Default.Bolt,
                        topColor = Color(0xFFFF9800),
                        bottomColor = Color(0xFFE65100),
                        lipColor = Color(0xFF8C2D00),
                        borderColors = GoldBorderBrushColors,
                        onClick = { showBotDifficultyDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                    RoyalModeCard(
                        title = stringResource(R.string.menu_duel_lan_short),
                        icon = Icons.Default.Wifi,
                        topColor = Color(0xFF29B6F6),
                        bottomColor = Color(0xFF0277BD),
                        lipColor = Color(0xFF014775),
                        borderColors = RoyalBlueBorderColors,
                        onClick = { showLanLobby = true },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    RoyalModeCard(
                        title = if (uiState.isDailyCompleted) {
                            stringResource(R.string.menu_daily_done)
                        } else {
                            stringResource(R.string.menu_daily_challenge)
                        },
                        icon = Icons.Default.CalendarToday,
                        topColor = if (uiState.isDailyCompleted) Color(0xFF66BB6A) else Color(0xFF26A69A),
                        bottomColor = if (uiState.isDailyCompleted) Color(0xFF2E7D32) else Color(0xFF00695C),
                        lipColor = if (uiState.isDailyCompleted) Color(0xFF164A1A) else Color(0xFF003D35),
                        borderColors = if (uiState.isDailyCompleted) EmeraldBorderBrushColors else RoyalTealBorderColors,
                        onClick = { onPlayLevel(-1) },
                        modifier = Modifier.weight(1f),
                    )
                    RoyalModeCard(
                        title = stringResource(R.string.menu_howto),
                        icon = Icons.Default.Lightbulb,
                        topColor = Color(0xFFEC407A),
                        bottomColor = Color(0xFFAD1457),
                        lipColor = Color(0xFF6E0A37),
                        borderColors = RoyalRoseBorderColors,
                        onClick = onOpenHowTo,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.weight(0.25f))

            uiState.updateInfo?.let { update ->
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.update_available_title, update.versionName),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            when (val state = downloadState) {
                                is UpdateDownloadState.Idle -> {
                                    TextButton(
                                        onClick = {
                                            viewModel.downloadAndInstallUpdate(context, update.apkUrl)
                                        },
                                    ) {
                                        Text(text = stringResource(R.string.update_available_action))
                                    }
                                }
                                is UpdateDownloadState.Downloading -> {
                                    Text(
                                        text = stringResource(R.string.update_downloading, (state.progress * 100).toInt()),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                                is UpdateDownloadState.ReadyToInstall -> {
                                    Button(
                                        onClick = {
                                            viewModel.installApkFile(context, state.file)
                                        },
                                    ) {
                                        Text(text = stringResource(R.string.update_install_btn))
                                    }
                                }
                                is UpdateDownloadState.Error -> {
                                    TextButton(
                                        onClick = {
                                            viewModel.downloadAndInstallUpdate(context, update.apkUrl)
                                        },
                                    ) {
                                        Text(text = stringResource(R.string.update_available_action))
                                    }
                                }
                            }
                        }
                        if (downloadState is UpdateDownloadState.Downloading) {
                            val dl = downloadState as UpdateDownloadState.Downloading
                            Spacer(modifier = Modifier.height(6.dp))
                            androidx.compose.material3.LinearProgressIndicator(
                                progress = { dl.progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else if (downloadState is UpdateDownloadState.Error) {
                            val err = downloadState as UpdateDownloadState.Error
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.update_failed, err.message),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.menu_version_label, com.example.ballsort.BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        }
    }

    uiState.updateInfo?.let { update ->
        val showPopup = dismissedUpdateVersion != update.versionName
        if (showPopup) {
            AlertDialog(
                onDismissRequest = {
                    if (downloadState !is UpdateDownloadState.Downloading) {
                        dismissedUpdateVersion = update.versionName
                    }
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    )
                },
                title = {
                    Text(
                        text = stringResource(R.string.update_dialog_title),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.update_dialog_desc, update.versionName),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                        when (val state = downloadState) {
                            is UpdateDownloadState.Downloading -> {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    androidx.compose.material3.LinearProgressIndicator(
                                        progress = { state.progress },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = stringResource(R.string.update_downloading, (state.progress * 100).toInt()),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                            is UpdateDownloadState.ReadyToInstall -> {
                                Text(
                                    text = stringResource(R.string.update_install_btn),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            is UpdateDownloadState.Error -> {
                                Text(
                                    text = stringResource(R.string.update_failed, state.message),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            is UpdateDownloadState.Idle -> { /* Başlangıç */ }
                        }
                    }
                },
                confirmButton = {
                    when (val state = downloadState) {
                        is UpdateDownloadState.ReadyToInstall -> {
                            Button(
                                onClick = {
                                    viewModel.installApkFile(context, state.file)
                                },
                            ) {
                                Text(text = stringResource(R.string.update_install_btn))
                            }
                        }
                        is UpdateDownloadState.Downloading -> { /* İndirilirken buton gizli veya devre dışı */ }
                        else -> {
                            Button(
                                onClick = {
                                    viewModel.downloadAndInstallUpdate(context, update.apkUrl)
                                },
                            ) {
                                Text(text = stringResource(R.string.update_start_btn))
                            }
                        }
                    }
                },
                dismissButton = {
                    if (downloadState !is UpdateDownloadState.Downloading) {
                        TextButton(
                            onClick = {
                                dismissedUpdateVersion = update.versionName
                            },
                        ) {
                            Text(text = stringResource(R.string.update_later_btn))
                        }
                    }
                },
            )
        }
    }

    if (showAchievements) {
        AlertDialog(
            onDismissRequest = { showAchievements = false },
            title = { Text(text = stringResource(R.string.achievements_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.achievements.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = if (item.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (item.unlocked) Color(0xFFFFC107) else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(
                                    text = stringResource(item.titleRes),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (item.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = stringResource(item.descRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAchievements = false }) {
                    Text(text = stringResource(R.string.close))
                }
            },
        )
    }

    if (showLanLobby) {
        var manualIp by remember { mutableStateOf("") }
        var manualPort by remember { mutableStateOf(LanDuelManager.DEFAULT_PORT.toString()) }
        var selectedLanDifficulty by remember { mutableStateOf(BotDifficulty.MEDIUM) }
        val qrScannerLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
            val raw = result.contents ?: return@rememberLauncherForActivityResult
            val parsed = QrCodeHelper.parseEndpoint(raw) ?: return@rememberLauncherForActivityResult
            viewModel.connectLanDuel(parsed.first, parsed.second)
        }
        AlertDialog(
            onDismissRequest = {
                showLanLobby = false
                viewModel.closeLanDuel()
            },
            title = { Text(text = stringResource(R.string.lan_lobby_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Oda kuran için seviye / zorluk seçici
                    Text(
                        text = "Oda Seviyesi (Oda Kurarken):",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        BotDifficulty.entries.forEach { diff ->
                            val isSelected = selectedLanDifficulty == diff
                            val chipColor = when (diff) {
                                BotDifficulty.TRAINEE -> Color(0xFF26A69A)
                                BotDifficulty.EASY -> Color(0xFF4CAF50)
                                BotDifficulty.MEDIUM -> Color(0xFFFFA000)
                                BotDifficulty.HARD -> Color(0xFFE53935)
                            }
                            Surface(
                                onClick = { selectedLanDifficulty = diff },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) chipColor else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else chipColor.copy(alpha = 0.45f),
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                ) {
                                    Text(
                                        text = stringResource(diff.titleRes),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "${diff.colorCount} renk",
                                        fontSize = 8.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.hostLanDuel(selectedLanDifficulty) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(text = stringResource(R.string.lan_host_btn))
                        }
                        OutlinedButton(
                            onClick = { viewModel.browseLanDuel() },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(text = stringResource(R.string.lan_join_btn))
                        }
                    }

                    when (val st = lanState) {
                        LanDuelState.Idle -> Unit
                        is LanDuelState.Hosting -> {
                            Text(
                                text = "Seçili Seviye: ${stringResource(st.difficulty.titleRes)} (${st.difficulty.colorCount} renk)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            val qrBitmap = remember(st.localIp, st.port) {
                                QrCodeHelper.generateQrBitmap(QrCodeHelper.encodeEndpoint(st.localIp, st.port))
                            }
                            if (qrBitmap != null) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                ) {
                                    Image(
                                        bitmap = qrBitmap,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(176.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White)
                                            .padding(8.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.lan_qr_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text(
                                    text = stringResource(R.string.lan_waiting_guest),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            Text(
                                text = stringResource(R.string.lan_ip_port_hint, st.localIp, st.port),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        is LanDuelState.Browsing -> {
                            Button(
                                onClick = {
                                    qrScannerLauncher.launch(
                                        ScanOptions().apply {
                                            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                                            setBeepEnabled(false)
                                            setOrientationLocked(true)
                                        }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = stringResource(R.string.lan_scan_qr_btn))
                            }
                            Text(
                                text = stringResource(R.string.lan_searching_rooms),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            st.rooms.forEach { room ->
                                FilledTonalButton(
                                    onClick = { viewModel.connectLanDuel(room.host, room.port) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(text = stringResource(R.string.lan_room_item, room.name, room.host, room.port))
                                }
                            }
                            OutlinedTextField(
                                value = manualIp,
                                onValueChange = { manualIp = it },
                                label = { Text(stringResource(R.string.lan_manual_ip_label)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = manualPort,
                                    onValueChange = { manualPort = it },
                                    label = { Text(stringResource(R.string.lan_manual_port_label)) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                Button(
                                    enabled = manualIp.isNotBlank() && (manualPort.toIntOrNull() ?: 0) > 0,
                                    onClick = {
                                        val port = manualPort.toIntOrNull() ?: return@Button
                                        viewModel.connectLanDuel(manualIp, port)
                                    },
                                ) {
                                    Text(stringResource(R.string.lan_connect_btn))
                                }
                            }
                        }
                        LanDuelState.Connecting -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text(text = stringResource(R.string.lan_connecting))
                            }
                        }
                        is LanDuelState.Error -> {
                            Text(
                                text = st.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        is LanDuelState.InMatch -> Unit
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLanLobby = false
                        viewModel.closeLanDuel()
                    },
                ) {
                    Text(text = stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showBotDifficultyDialog) {
        BotDifficultyDialog(
            onDismiss = { showBotDifficultyDialog = false },
            onSelectDifficulty = { diff ->
                showBotDifficultyDialog = false
                onPlayLevel(diff.levelId)
            },
        )
    }
}

@Composable
private fun BotDifficultyDialog(
    onDismiss: () -> Unit,
    onSelectDifficulty: (BotDifficulty) -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFFFFD54F) else Color(0xFFF57F17),
                )
                Text(
                    text = stringResource(R.string.bot_difficulty_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = stringResource(R.string.bot_difficulty_dialog_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                BotDifficulty.entries.forEach { diff ->
                    val (accentColor, containerColor) = when (diff) {
                        BotDifficulty.TRAINEE -> Color(0xFF26A69A) to (if (isDark) Color(0xFF143330) else Color(0xFFE0F2F1))
                        BotDifficulty.EASY -> Color(0xFF4CAF50) to (if (isDark) Color(0xFF1E3A24) else Color(0xFFE8F5E9))
                        BotDifficulty.MEDIUM -> Color(0xFFFFA000) to (if (isDark) Color(0xFF3E3014) else Color(0xFFFFF8E1))
                        BotDifficulty.HARD -> Color(0xFFE53935) to (if (isDark) Color(0xFF3E1919) else Color(0xFFFFEBEE))
                    }

                    Card(
                        onClick = { onSelectDifficulty(diff) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = stringResource(diff.titleRes),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color.White else Color(0xFF1C1B1F),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = accentColor.copy(alpha = 0.2f),
                                    ) {
                                        Text(
                                            text = stringResource(diff.badgeRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(diff.descRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun RoyalLogoTitle(isDark: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // "Renk" (Beyaz + Zümrüt gölge/kenarlık — açılış ekranı logosuyla uyumlu)
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "Renk",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                style = androidx.compose.ui.text.TextStyle(
                    color = if (isDark) Color(0xFF0A4D23) else Color(0xFF145A2B),
                    drawStyle = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 10f,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round,
                    ),
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.45f),
                        offset = Offset(0f, 6f),
                        blurRadius = 8f,
                    ),
                ),
            )
            Text(
                text = "Renk",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                style = androidx.compose.ui.text.TextStyle(
                    brush = Brush.verticalGradient(
                        listOf(Color.White, Color(0xFFE8F5E9), Color(0xFFC8E6C9)),
                    ),
                ),
            )
        }

        // "Tüpleri" (Altın/Kehribar 3D parlak başlık)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(top = 0.dp),
        ) {
            Text(
                text = "Tüpleri",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                style = androidx.compose.ui.text.TextStyle(
                    color = Color(0xFF6B3200),
                    drawStyle = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 11f,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round,
                    ),
                    shadow = Shadow(
                        color = Color(0xFF3E1C00).copy(alpha = 0.55f),
                        offset = Offset(0f, 6f),
                        blurRadius = 10f,
                    ),
                ),
            )
            Text(
                text = "Tüpleri",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                style = androidx.compose.ui.text.TextStyle(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFF59D),
                            Color(0xFFFFCA28),
                            Color(0xFFFF9800),
                        ),
                    ),
                ),
            )
        }
    }
}

@Composable
private fun HeroTubesIllustration(isDark: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "heroShowcase")
    val swingAngle by infiniteTransition.animateFloat(
        initialValue = -2.8f,
        targetValue = 2.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "swingAngle",
    )
    val sparklePulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sparklePulse",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp),
    ) {
        // Arka plan ışıltı halesi, sıçrayan renkli damlacıklar ve 4 köşeli altın yıldızlar
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.56f

            // Merkez sıcak aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDark) Color(0xFFFFCA28) else Color(0xFFFFFFFF)).copy(alpha = if (isDark) 0.22f else 0.72f),
                        (if (isDark) Color(0xFF4F8DFF) else Color(0xFFA5D6A7)).copy(alpha = 0.16f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.42f,
                ),
                radius = w * 0.42f,
                center = Offset(cx, cy),
            )

            // Alt kaide / mermer gölge elipsi
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = if (isDark) 0.42f else 0.18f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, h * 0.90f),
                    radius = 105.dp.toPx(),
                ),
                topLeft = Offset(cx - 102.dp.toPx(), h * 0.83f),
                size = androidx.compose.ui.geometry.Size(204.dp.toPx(), 24.dp.toPx()),
            )

            // Sıçrayan parlak damlacıklar (top/sıvı efektleri)
            val droplets = listOf(
                Triple(-84.dp.toPx(), -48.dp.toPx(), Pair(6.dp.toPx(), Color(0xFFE53935))),
                Triple(-62.dp.toPx(), -68.dp.toPx(), Pair(5.dp.toPx(), Color(0xFFFDD835))),
                Triple(-34.dp.toPx(), -76.dp.toPx(), Pair(4.5.dp.toPx(), Color(0xFFAB47BC))),
                Triple(32.dp.toPx(), -74.dp.toPx(), Pair(5.dp.toPx(), Color(0xFF00ACC1))),
                Triple(64.dp.toPx(), -62.dp.toPx(), Pair(6.dp.toPx(), Color(0xFF43A047))),
                Triple(86.dp.toPx(), -38.dp.toPx(), Pair(5.dp.toPx(), Color(0xFF1E88E5))),
                Triple(-96.dp.toPx(), -16.dp.toPx(), Pair(4.dp.toPx(), Color(0xFFFB8C00))),
                Triple(94.dp.toPx(), -10.dp.toPx(), Pair(4.5.dp.toPx(), Color(0xFFEC407A))),
            )
            droplets.forEach { (dx, dy, meta) ->
                val (rad, col) = meta
                val pos = Offset(cx + dx, cy + dy)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), col, col.copy(alpha = 0.7f)),
                        center = Offset(pos.x - rad * 0.3f, pos.y - rad * 0.3f),
                        radius = rad * 1.4f,
                    ),
                    radius = rad,
                    center = pos,
                )
            }

            // Parlayan 4 köşeli altın ve beyaz yıldızlar
            drawFourPointStar(
                center = Offset(cx + 22.dp.toPx(), cy - 72.dp.toPx()),
                radius = 10.dp.toPx() * sparklePulse,
                color = Color(0xFFFFE066),
            )
            drawFourPointStar(
                center = Offset(cx - 52.dp.toPx(), cy - 52.dp.toPx()),
                radius = 8.dp.toPx() * (2f - sparklePulse).coerceIn(0.6f, 1.2f),
                color = Color.White.copy(alpha = 0.92f),
            )
            drawFourPointStar(
                center = Offset(cx + 78.dp.toPx(), cy - 48.dp.toPx()),
                radius = 7.dp.toPx() * sparklePulse,
                color = Color(0xFFFFE066).copy(alpha = 0.9f),
            )
            drawFourPointStar(
                center = Offset(cx - 88.dp.toPx(), cy - 30.dp.toPx()),
                radius = 6.dp.toPx() * (2f - sparklePulse).coerceIn(0.6f, 1.2f),
                color = Color(0xFFFFF59D),
            )
        }

        // 3 Parlak 3D Cam Tüp (Yelpaze düzeni)
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.padding(bottom = 18.dp),
        ) {
            CartoonTube(
                rotation = -14f + swingAngle * 0.6f,
                colors = listOf(Color(0xFFE53935), Color(0xFFEC407A), Color(0xFF1E88E5)),
                glowColor = Color(0xFFE53935),
                isDark = isDark,
            )
            CartoonTube(
                rotation = -swingAngle * 0.35f,
                colors = listOf(Color(0xFFFDD835), Color(0xFF43A047), Color(0xFFE53935)),
                glowColor = Color(0xFFFFCA28),
                isDark = isDark,
                height = 126.dp,
            )
            CartoonTube(
                rotation = 14f + swingAngle * 0.6f,
                colors = listOf(Color(0xFF1E88E5), Color(0xFFFDD835), Color(0xFF43A047)),
                glowColor = Color(0xFF29B6F6),
                isDark = isDark,
            )
        }
    }
}

@Composable
private fun CartoonTube(
    rotation: Float,
    colors: List<Color>,
    glowColor: Color,
    isDark: Boolean,
    height: Dp = 116.dp,
) {
    val bodyShape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    val rimShape = RoundedCornerShape(8.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.rotate(rotation),
    ) {
        // Kalın parlak cam ağız bileziği
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(10.dp)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.92f),
                            Color(0xFFD6E9FF).copy(alpha = 0.72f),
                            Color.White.copy(alpha = 0.45f),
                        ),
                    ),
                    shape = rimShape,
                )
                .border(
                    BorderStroke(1.2.dp, Color.White.copy(alpha = 0.85f)),
                    shape = rimShape,
                ),
        )

        // Cam tüp gövdesi
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .width(46.dp)
                .height(height)
                .clip(bodyShape)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            glowColor.copy(alpha = if (isDark) 0.24f else 0.16f),
                            Color.White.copy(alpha = if (isDark) 0.14f else 0.36f),
                            glowColor.copy(alpha = if (isDark) 0.28f else 0.22f),
                        ),
                    ),
                )
                .border(
                    BorderStroke(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.92f),
                                Color(0xFFB3E5FC).copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.78f),
                            ),
                        ),
                    ),
                    shape = bodyShape,
                )
                .padding(bottom = 6.dp),
        ) {
            // İçerideki 3D parlak toplar
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                colors.forEach { ballColor ->
                    GlossyBall(ballColor = ballColor, size = 31.dp)
                }
            }

            // Sol dikey cam yansıma şeridi
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 5.dp, top = 8.dp, bottom = 14.dp)
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.65f),
                                Color.White.copy(alpha = 0.12f),
                                Color.White.copy(alpha = 0.35f),
                            ),
                        ),
                        shape = RoundedCornerShape(4.dp),
                    ),
            )

            // Sağ ince parıltı çizgisi
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 5.dp, top = 16.dp, bottom = 22.dp)
                    .width(2.5.dp)
                    .fillMaxHeight()
                    .background(
                        Color.White.copy(alpha = 0.32f),
                        shape = RoundedCornerShape(2.dp),
                    ),
            )
        }
    }
}

@Composable
private fun GlossyBall(ballColor: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val center = Offset(r, r)

        // Ana 3D küre gradyanı
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f),
                    ballColor,
                    ballColor,
                    Color.Black.copy(alpha = 0.52f),
                ),
                center = Offset(r * 0.68f, r * 0.62f),
                radius = r * 1.38f,
            ),
            radius = r,
            center = center,
        )

        // Üst sol keskin parlaklık (specular highlight)
        drawOval(
            color = Color.White.copy(alpha = 0.72f),
            topLeft = Offset(r * 0.42f, r * 0.24f),
            size = androidx.compose.ui.geometry.Size(r * 0.56f, r * 0.30f),
        )

        // Alt iç yansıma (bounce light)
        drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = r * 0.28f,
            center = Offset(r * 1.25f, r * 1.38f),
        )

        // İnce kenar ışığı
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = r - 0.8f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4f),
        )
    }
}

