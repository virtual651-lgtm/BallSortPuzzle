/*
 * com.example.ballsort.ui.settings
 * Açılış ekranıyla uyumlu 3D altın çerçeveli kart yapısında Ayarlar ekranı.
 */
package com.example.ballsort.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ballsort.BuildConfig
import com.example.ballsort.R
import com.example.ballsort.ui.components.GameBackdrop
import com.example.ballsort.ui.components.RoyalMedallionButton
import com.example.ballsort.ui.components.RoyalPillBadge
import com.example.ballsort.ui.components.TubeView
import com.example.ballsort.ui.theme.BallSkin
import com.example.ballsort.ui.theme.EmeraldBorderBrushColors
import com.example.ballsort.ui.theme.GoldBorderBrushColors
import com.example.ballsort.ui.theme.TubeSkin

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val totalStars by viewModel.totalStars.collectAsStateWithLifecycle()
    val cloudState by viewModel.cloudState.collectAsStateWithLifecycle()
    val cloudFeedback by viewModel.cloudFeedback.collectAsStateWithLifecycle()
    val context = LocalContext.current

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
                        text = stringResource(R.string.settings_title),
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
                        modifier = Modifier.height(36.dp),
                    ) {
                        Text(
                            text = "⭐ $totalStars",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDark) Color(0xFFFFD54F) else Color(0xFF1B4332),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 0. Google Hesabı & Bulut Yedekleme Kartı
                    RoyalSettingsCard(isDark = isDark) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.cloud_backup_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = when {
                                        !cloudState.isConfigured -> stringResource(R.string.cloud_backup_not_configured)
                                        cloudState.isSignedIn -> cloudState.email ?: cloudState.displayName ?: stringResource(R.string.cloud_backup_connected)
                                        else -> stringResource(R.string.cloud_backup_desc)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (cloudState.isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                )
                            }
                        }

                        if (!cloudState.isSignedIn) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { viewModel.signInWithGoogle(context) },
                                enabled = !cloudState.isBusy && cloudState.isConfigured,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(text = stringResource(R.string.cloud_sign_in_google))
                            }
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            if (cloudState.lastBackupMs != null) {
                                val formatted = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
                                    .format(java.util.Date(cloudState.lastBackupMs!!))
                                Text(
                                    text = stringResource(R.string.cloud_last_backup, formatted),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Button(
                                    onClick = viewModel::backupToCloud,
                                    enabled = !cloudState.isBusy,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(text = stringResource(R.string.cloud_backup_now))
                                }
                                OutlinedButton(
                                    onClick = viewModel::restoreFromCloud,
                                    enabled = !cloudState.isBusy,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(text = stringResource(R.string.cloud_restore_now))
                                }
                            }
                            TextButton(
                                onClick = viewModel::signOutGoogle,
                                enabled = !cloudState.isBusy,
                                modifier = Modifier.align(Alignment.End),
                            ) {
                                Text(text = stringResource(R.string.cloud_sign_out))
                            }
                        }

                        if (cloudFeedback != null) {
                            Text(
                                text = cloudFeedback!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDark) Color(0xFFFFE082) else Color(0xFF1B5E20),
                            )
                        }
                    }

                    // 1. Oyun ve Ses Ayarları Kartı
                    RoyalSettingsCard(isDark = isDark) {
                        SettingToggleRow(
                            title = stringResource(R.string.settings_sound),
                            checked = settings.sound,
                            onCheckedChange = viewModel::setSound,
                        )
                        CardDivider(isDark)
                        SettingToggleRow(
                            title = stringResource(R.string.settings_vibration),
                            checked = settings.vibration,
                            onCheckedChange = viewModel::setVibration,
                        )
                        CardDivider(isDark)
                        SettingToggleRow(
                            title = stringResource(R.string.settings_multi_move),
                            subtitle = stringResource(R.string.settings_multi_move_desc),
                            checked = settings.multiMove,
                            onCheckedChange = viewModel::setMultiMove,
                        )
                        CardDivider(isDark)
                        SettingToggleRow(
                            title = stringResource(R.string.settings_color_blind),
                            subtitle = stringResource(R.string.settings_color_blind_desc),
                            checked = settings.colorBlind,
                            onCheckedChange = viewModel::setColorBlind,
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            CardDivider(isDark)
                            SettingToggleRow(
                                title = stringResource(R.string.settings_dynamic_color),
                                checked = settings.dynamicColor,
                                onCheckedChange = viewModel::setDynamicColor,
                            )
                        }
                    }

                    // 2. Tema & Dil Kartı
                    RoyalSettingsCard(isDark = isDark) {
                        Text(
                            text = stringResource(R.string.settings_theme),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.theme == "system",
                                onClick = { viewModel.setTheme("system") },
                                label = { Text(stringResource(R.string.theme_system)) },
                            )
                            FilterChip(
                                selected = settings.theme == "light",
                                onClick = { viewModel.setTheme("light") },
                                label = { Text(stringResource(R.string.theme_light)) },
                            )
                            FilterChip(
                                selected = settings.theme == "dark",
                                onClick = { viewModel.setTheme("dark") },
                                label = { Text(stringResource(R.string.theme_dark)) },
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = stringResource(R.string.settings_language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.language == "system",
                                onClick = { viewModel.setLanguage("system") },
                                label = { Text(stringResource(R.string.lang_system)) },
                            )
                            FilterChip(
                                selected = settings.language == "tr",
                                onClick = { viewModel.setLanguage("tr") },
                                label = { Text(stringResource(R.string.lang_tr)) },
                            )
                            FilterChip(
                                selected = settings.language == "en",
                                onClick = { viewModel.setLanguage("en") },
                                label = { Text(stringResource(R.string.lang_en)) },
                            )
                        }
                    }

                    // 3. Top ve Tüp Görünümleri + Canlı Önizleme Kartı
                    RoyalSettingsCard(
                        isDark = isDark,
                        borderColors = GoldBorderBrushColors,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_skins_stars_hint, totalStars),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Text(
                            text = stringResource(R.string.settings_ball_skin),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        ) {
                            BallSkin.entries.forEach { skin ->
                                val unlocked = totalStars >= skin.requiredStars
                                val name = stringResource(skin.nameRes)
                                FilterChip(
                                    selected = settings.ballSkin == skin.id,
                                    enabled = unlocked,
                                    onClick = { viewModel.setBallSkin(skin.id) },
                                    leadingIcon = if (!unlocked) {
                                        { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    label = {
                                        Text(
                                            if (unlocked) name else stringResource(R.string.skin_locked_format, name, skin.requiredStars)
                                        )
                                    },
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_tube_skin),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        ) {
                            TubeSkin.entries.forEach { skin ->
                                val unlocked = totalStars >= skin.requiredStars
                                val name = stringResource(skin.nameRes)
                                FilterChip(
                                    selected = settings.tubeSkin == skin.id,
                                    enabled = unlocked,
                                    onClick = { viewModel.setTubeSkin(skin.id) },
                                    leadingIcon = if (!unlocked) {
                                        { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    label = {
                                        Text(
                                            if (unlocked) name else stringResource(R.string.skin_locked_format, name, skin.requiredStars)
                                        )
                                    },
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.settings_skin_preview),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        if (isDark) listOf(Color(0xFF0E133D), Color(0xFF1A2059))
                                        else listOf(Color(0xFFEAF7E9), Color(0xFFD4EED6)),
                                    ),
                                )
                                .border(
                                    BorderStroke(1.2.dp, Color.White.copy(alpha = if (isDark) 0.22f else 0.7f)),
                                    RoundedCornerShape(18.dp),
                                )
                                .padding(vertical = 12.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TubeView(
                                    index = 0,
                                    tube = listOf(0, 1, 2),
                                    capacity = 4,
                                    tubeWidth = 48.dp,
                                    ballSize = 30.dp,
                                    isSelected = false,
                                    isHintSource = false,
                                    isHintTarget = false,
                                    shakeToken = 0L,
                                    hiddenSlots = IntRange.EMPTY,
                                    colorBlind = settings.colorBlind,
                                    ballSkin = settings.ballSkin,
                                    tubeSkin = settings.tubeSkin,
                                    onSlotMeasured = { _, _ -> },
                                    onTopExitMeasured = {},
                                    onClick = {},
                                )
                                TubeView(
                                    index = 1,
                                    tube = listOf(3, 3, 3, 3),
                                    capacity = 4,
                                    tubeWidth = 48.dp,
                                    ballSize = 30.dp,
                                    isSelected = false,
                                    isHintSource = false,
                                    isHintTarget = false,
                                    shakeToken = 0L,
                                    hiddenSlots = IntRange.EMPTY,
                                    colorBlind = settings.colorBlind,
                                    ballSkin = settings.ballSkin,
                                    tubeSkin = settings.tubeSkin,
                                    onSlotMeasured = { _, _ -> },
                                    onTopExitMeasured = {},
                                    onClick = {},
                                )
                            }
                        }
                    }

                    // 4. Geri Bildirim & Sürüm Kartı
                    RoyalSettingsCard(isDark = isDark) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:attemption@activist.com")
                                        putExtra(
                                            Intent.EXTRA_SUBJECT,
                                            context.getString(R.string.settings_feedback_subject, BuildConfig.VERSION_NAME),
                                        )
                                    }
                                    runCatching { context.startActivity(intent) }
                                }
                                .padding(vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_feedback),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stringResource(R.string.settings_feedback_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        CardDivider(isDark)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                            )
                            Text(
                                text = stringResource(
                                    R.string.settings_app_version,
                                    BuildConfig.VERSION_NAME,
                                    BuildConfig.VERSION_CODE,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun RoyalSettingsCard(
    isDark: Boolean,
    borderColors: List<Color> = if (isDark) listOf(Color(0xFF4F5BA8), Color(0xFF283069)) else EmeraldBorderBrushColors,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = shape, spotColor = if (isDark) Color.Black else Color(0xFF2E7D32).copy(alpha = 0.25f))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (isDark) listOf(Color(0xFF1E2457).copy(alpha = 0.94f), Color(0xFF141840).copy(alpha = 0.94f))
                    else listOf(Color(0xFFFFFFFF).copy(alpha = 0.94f), Color(0xFFF3FAF4).copy(alpha = 0.94f)),
                ),
            )
            .border(BorderStroke(1.8.dp, Brush.linearGradient(borderColors)), shape),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            content = content,
        )
    }
}

@Composable
private fun CardDivider(isDark: Boolean) {
    HorizontalDivider(
        color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF2E7D32).copy(alpha = 0.12f),
    )
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
