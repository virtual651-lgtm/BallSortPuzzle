/*
 * com.example.ballsort.domain
 * Seviye numarasına, saray aşamasına ve günlük tarihe göre zorluk parametrelerini hesaplar.
 * Sonsuz seviye ölçeklendirmesini ve Royal Pacing dengesini destekler.
 */
package com.example.ballsort.domain

import com.example.ballsort.domain.model.BotDifficulty
import com.example.ballsort.domain.model.LevelConfig
import com.example.ballsort.domain.model.LevelTier
import com.example.ballsort.domain.model.PalaceTheme

object DifficultyCurve {

    const val TOTAL_CURATED_LEVELS = 400

    fun configFor(levelId: Int): LevelConfig {
        val safeId = levelId.coerceAtLeast(1)
        val pacing = PalaceTheme.getPacing(safeId)

        // Standart tüp kapasitesi 4 (mobil ekran akıcılığı ve kombinatorik doğruluk için)
        val capacity = 4
        val emptyTubes = 2

        // Renk sayısı eğrisi (kademeli artış)
        val baseColors = when {
            safeId <= 4 -> 3
            safeId <= 10 -> 4
            safeId <= 20 -> 5
            safeId <= 35 -> 6
            safeId <= 55 -> 7
            safeId <= 80 -> 8
            safeId <= 120 -> 9
            safeId <= 170 -> 10
            else -> 11 // 170+ bölümlerde taban 11 renk (+1 / +2 ile en fazla 12 renk)
        }

        // Her 10 bölümlük döngüde belirgin zorluk sıçraması (1. döngüden itibaren aktif)
        val colors = when (pacing.tier) {
            LevelTier.NORMAL -> baseColors
            LevelTier.HARD -> minOf(12, baseColors + 1)
            LevelTier.SUPER_HARD -> minOf(12, baseColors + 2)
            LevelTier.BOSS -> minOf(12, baseColors + 2)
        }

        val shuffleMultiplier = when (pacing.tier) {
            LevelTier.NORMAL -> 5
            LevelTier.HARD -> 9
            LevelTier.SUPER_HARD -> 12
            LevelTier.BOSS -> 11
        }

        val shuffleMoves = 25 + colors * capacity * shuffleMultiplier
        val minSolutionMoves = when (pacing.tier) {
            LevelTier.NORMAL -> (colors * capacity * 0.40).toInt()
            LevelTier.HARD -> (colors * capacity * 0.62).toInt()
            LevelTier.SUPER_HARD -> (colors * capacity * 0.78).toInt()
            LevelTier.BOSS -> (colors * capacity * 0.72).toInt()
        }

        // Gizli (?) top mekaniği: 15. bölümden itibaren Zor/Süper Zor/Boss ve ileri çağlarda aktif
        val mysteryCount = when {
            safeId < 15 -> 0
            pacing.tier == LevelTier.NORMAL -> if (safeId >= 201 && safeId % 3 == 0) 2 else 0
            pacing.tier == LevelTier.HARD -> when {
                safeId < 100 -> 2
                safeId < 200 -> 3
                else -> 4
            }
            pacing.tier == LevelTier.SUPER_HARD -> when {
                safeId < 100 -> 3
                safeId < 200 -> 4
                else -> 5
            }
            pacing.tier == LevelTier.BOSS -> when {
                safeId < 100 -> 3
                safeId < 200 -> 5
                else -> 6
            }
            else -> 0
        }.coerceAtMost(colors * (capacity - 1))

        // Hamle sınırı mekaniği: Süper Zor bölümlerde 29. bölümden itibaren ve 3. Çağ+ Boss'larda aktif
        val hasMoveLimit = (pacing.tier == LevelTier.SUPER_HARD && safeId >= 29) ||
            (pacing.tier == LevelTier.BOSS && safeId >= 210)

        return LevelConfig(
            levelId = safeId,
            colorCount = colors,
            capacity = capacity,
            emptyTubes = emptyTubes,
            seed = 1_000L + safeId * 7919L,
            shuffleMoves = shuffleMoves,
            minSolutionMoves = minSolutionMoves,
            maxMoves = null,
            mysteryCount = mysteryCount,
            hasMoveLimit = hasMoveLimit,
        )
    }

    /**
     * Günlük meydan okuma için tarih tabanlı deterministik yapılandırma.
     */
    fun dailyConfig(epochDay: Long): LevelConfig {
        val colors = 7 + ((epochDay % 3L).toInt().let { if (it < 0) it + 3 else it })
        val capacity = 4
        return LevelConfig(
            levelId = -1,
            colorCount = colors,
            capacity = capacity,
            emptyTubes = 2,
            seed = 9_000_000L + epochDay * 104_729L,
            shuffleMoves = 50 + colors * capacity * 6,
            minSolutionMoves = (colors * capacity * 0.5).toInt(),
        )
    }

    /**
     * Bot düellosu veya Boss mücadelesi için seçilen zorluğa göre tahta yapılandırması.
     */
    fun duelConfig(
        seed: Long = System.currentTimeMillis(),
        difficulty: BotDifficulty = BotDifficulty.MEDIUM,
    ): LevelConfig {
        val colors = difficulty.colorCount
        val capacity = difficulty.capacity
        return LevelConfig(
            levelId = difficulty.levelId,
            colorCount = colors,
            capacity = capacity,
            emptyTubes = difficulty.emptyTubes,
            seed = seed,
            shuffleMoves = 45 + colors * capacity * 5,
            minSolutionMoves = (colors * capacity * 0.45).toInt(),
        )
    }
}
