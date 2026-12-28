/*
 * com.example.ballsort
 * LevelGenerator deterministiklik ve dağılım testleri.
 */
package com.example.ballsort

import com.example.ballsort.domain.DifficultyCurve
import com.example.ballsort.domain.GameLogic
import com.example.ballsort.domain.LevelGenerator
import com.example.ballsort.domain.model.LevelTier
import com.example.ballsort.domain.model.PalaceTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelGeneratorTest {

    @Test
    fun sameSeed_producesIdenticalBoard() {
        val cfg = DifficultyCurve.configFor(12)
        val first = LevelGenerator.generate(cfg)
        val second = LevelGenerator.generate(cfg)
        assertEquals(first, second)
    }

    @Test
    fun all400Levels_haveExactColorCountsAndValidStarts() {
        assertEquals(400, DifficultyCurve.TOTAL_CURATED_LEVELS)
        for (levelId in 1..DifficultyCurve.TOTAL_CURATED_LEVELS) {
            val cfg = DifficultyCurve.configFor(levelId)
            val tubes = LevelGenerator.generate(cfg)

            assertEquals(cfg.colorCount + cfg.emptyTubes, tubes.size)
            assertFalse("Level $levelId başlangıçta çözülmüş olmamalı", GameLogic.isSolved(tubes, cfg.capacity))
            assertFalse("Level $levelId başlangıçta çıkmazda olmamalı", GameLogic.isStuck(tubes, cfg.capacity))

            val colorHistogram = tubes.flatten().groupingBy { it }.eachCount()
            assertEquals(cfg.colorCount, colorHistogram.size)
            for (color in 0 until cfg.colorCount) {
                assertEquals("Level $levelId renk $color sayısı hatalı", cfg.capacity, colorHistogram[color])
            }
        }
    }

    @Test
    fun mysteryBallsAndMoveLimit_followDifficultyProgression() {
        assertEquals(0, DifficultyCurve.configFor(1).mysteryCount)
        assertEquals(0, DifficultyCurve.configFor(14).mysteryCount)
        assertTrue(DifficultyCurve.configFor(15).mysteryCount > 0)
        assertTrue(DifficultyCurve.configFor(200).mysteryCount >= 5)

        assertFalse(DifficultyCurve.configFor(19).hasMoveLimit)
        assertTrue(DifficultyCurve.configFor(29).hasMoveLimit)
        assertTrue(DifficultyCurve.configFor(210).hasMoveLimit)
    }

    @Test
    fun era4Bosses_areConfiguredUpToLevel400() {
        val p310 = PalaceTheme.getPacing(310)
        assertEquals(LevelTier.BOSS, p310.tier)
        assertEquals("Halife Köşkü", p310.eraName)
        assertEquals("Hüdavendigar", p310.bossTitle)

        val p400 = PalaceTheme.getPacing(400)
        assertEquals(LevelTier.BOSS, p400.tier)
        assertEquals("Halife Köşkü", p400.eraName)
        assertEquals("Büyük Halife", p400.bossTitle)
        assertTrue(p400.isEraFinal)
    }
}

