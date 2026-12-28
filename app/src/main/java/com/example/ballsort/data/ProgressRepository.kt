/*
 * com.example.ballsort.data
 * Oyun ilerlemesi, ekonomi ve ayarlar için repository arayüzleri.
 */
package com.example.ballsort.data

import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    val saveData: Flow<SaveData>
    suspend fun saveResult(levelId: Int, result: LevelResult)
    suspend fun saveDailyCompleted(epochDay: Long)
    suspend fun recordDuelWin() {}
    suspend fun recordNoHintWin() {}
    suspend fun saveInProgress(inProgress: InProgress)
    suspend fun clearInProgress()
    suspend fun setWalkthroughSeen() {}

    // Yeni Ekonomi & Ödül Sistemi
    suspend fun addCoins(amount: Int) {}
    suspend fun spendCoins(amount: Int): Boolean = true
    suspend fun useUndoToken(): Boolean = true
    suspend fun addUndoTokens(amount: Int) {}
    suspend fun useExtraTubeToken(): Boolean = true
    suspend fun addExtraTubeTokens(amount: Int) {}
    suspend fun useSwapToken(): Boolean = true
    suspend fun addSwapTokens(amount: Int) {}
    suspend fun unlockSkin(skinName: String) {}
    suspend fun replaceSaveData(saveData: SaveData) {}
}

interface SettingsRepository {
    val settings: Flow<Settings>
    suspend fun updateSettings(transform: (Settings) -> Settings)
}
