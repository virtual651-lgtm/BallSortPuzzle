/*
 * com.example.ballsort.domain
 * Oyun içi booster (geri al, ipucu, takas, ekstra tüp) altın maliyetleri ve ödül dengesi.
 * Tek doğruluk kaynağı olarak ViewModel, Repository ve UI tarafından kullanılır.
 */
package com.example.ballsort.domain

object GameEconomy {
    // Booster altın maliyetleri (daha stratejik ve değerli olması için dengelendi)
    const val UNDO_COST = 50
    const val HINT_COST = 75
    const val SWAP_COST = 120
    const val EXTRA_TUBE_COST = 200

    // Seviye başına ücretsiz geri alma hakkı
    const val FREE_UNDOS_PER_LEVEL = 2

    // Seviye ödül katsayıları
    fun baseRewardForStars(stars: Int): Int = when (stars) {
        3 -> 30
        2 -> 20
        else -> 10
    }

    const val BOSS_CHEST_COINS = 100
    const val NO_HINT_BONUS_COINS = 10
    const val DUEL_WIN_COINS = 40
}
