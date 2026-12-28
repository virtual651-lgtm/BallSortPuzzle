/*
 * com.example.ballsort.ui.settings
 * Ayarlar ekranı ViewModel'i: ses, titreşim, tema, dinamik renk, renk körlüğü, çoklu taşıma ve dil.
 */
package com.example.ballsort.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballsort.data.CloudAccountState
import com.example.ballsort.data.CloudBackupManager
import com.example.ballsort.data.CloudSyncResult
import com.example.ballsort.data.ProgressRepository
import com.example.ballsort.data.Settings
import com.example.ballsort.data.SettingsRepository
import com.example.ballsort.platform.LocaleHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    progressRepository: ProgressRepository,
    private val cloudBackupManager: CloudBackupManager,
) : ViewModel() {

    val cloudState: StateFlow<CloudAccountState> = cloudBackupManager.state

    private val _cloudFeedback = MutableStateFlow<String?>(null)
    val cloudFeedback: StateFlow<String?> = _cloudFeedback.asStateFlow()

    val settings: StateFlow<Settings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = Settings(),
    )

    val totalStars: StateFlow<Int> = progressRepository.saveData
        .map { save -> save.levels.values.sumOf { it.stars } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = 0,
        )

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            _cloudFeedback.value = null
            when (val res = cloudBackupManager.signInWithGoogle(activityContext)) {
                is CloudSyncResult.Success -> {
                    _cloudFeedback.value = "Google hesabı bağlandı."
                    cloudBackupManager.autoBackupIfSignedIn()
                }
                CloudSyncResult.NotConfigured -> _cloudFeedback.value = "Firebase yapılandırması (google-services.json) henüz eklenmemiş."
                CloudSyncResult.Cancelled -> Unit
                is CloudSyncResult.Error -> _cloudFeedback.value = res.message
                else -> Unit
            }
        }
    }

    fun backupToCloud() {
        viewModelScope.launch {
            _cloudFeedback.value = null
            when (val res = cloudBackupManager.backupNow()) {
                is CloudSyncResult.Success -> _cloudFeedback.value = "Buluta yedeklendi (Seviye ${res.unlockedLevel})."
                CloudSyncResult.NotConfigured -> _cloudFeedback.value = "Firebase yapılandırması (google-services.json) henüz eklenmemiş."
                CloudSyncResult.NotSignedIn -> _cloudFeedback.value = "Önce Google hesabınızla giriş yapın."
                is CloudSyncResult.Error -> _cloudFeedback.value = res.message
                else -> Unit
            }
        }
    }

    fun restoreFromCloud() {
        viewModelScope.launch {
            _cloudFeedback.value = null
            when (val res = cloudBackupManager.restoreFromCloud()) {
                is CloudSyncResult.Success -> _cloudFeedback.value = "Yedek geri yüklendi (Seviye ${res.unlockedLevel})."
                CloudSyncResult.NotConfigured -> _cloudFeedback.value = "Firebase yapılandırması (google-services.json) henüz eklenmemiş."
                CloudSyncResult.NotSignedIn -> _cloudFeedback.value = "Önce Google hesabınızla giriş yapın."
                CloudSyncResult.NoCloudBackup -> _cloudFeedback.value = "Bu hesapta henüz bulut yedeği yok."
                is CloudSyncResult.Error -> _cloudFeedback.value = res.message
                else -> Unit
            }
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            cloudBackupManager.signOut()
            _cloudFeedback.value = "Google hesabından çıkış yapıldı."
        }
    }

    fun setSound(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateSettings { it.copy(sound = enabled) } }
    }

    fun setVibration(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateSettings { it.copy(vibration = enabled) } }
    }

    fun setMultiMove(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateSettings { it.copy(multiMove = enabled) } }
    }

    fun setColorBlind(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateSettings { it.copy(colorBlind = enabled) } }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateSettings { it.copy(dynamicColor = enabled) } }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch { settingsRepository.updateSettings { it.copy(theme = theme) } }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(language = language) }
            LocaleHelper.applyLanguage(language)
        }
    }

    fun setBallSkin(ballSkin: String) {
        viewModelScope.launch { settingsRepository.updateSettings { it.copy(ballSkin = ballSkin) } }
    }

    fun setTubeSkin(tubeSkin: String) {
        viewModelScope.launch { settingsRepository.updateSettings { it.copy(tubeSkin = tubeSkin) } }
    }
}

