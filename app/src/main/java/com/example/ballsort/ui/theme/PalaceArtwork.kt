/*
 * com.example.ballsort.ui.theme
 * Osmanlı / Saray & Hükümdarlar teması için WebP illüstrasyon eşleştiricisi.
 * 3 çağ sarayı ve 1. Çağ'daki 10 hükümdar / karakterin tamamını kapsar;
 * sonraki çağlardaki boss'lar için uyumlu portre döngüsü kullanır.
 */
package com.example.ballsort.ui.theme

import androidx.annotation.DrawableRes
import com.example.ballsort.R
import com.example.ballsort.domain.model.LevelPacing
import com.example.ballsort.domain.model.LevelTier

object PalaceArtwork {

    private val bossRotation = listOf(
        R.drawable.boss_saray_nakkasi,
        R.drawable.boss_hekimbasi,
        R.drawable.boss_sipahi_beyi,
        R.drawable.boss_divan_katibi,
        R.drawable.boss_bas_mimar,
        R.drawable.boss_hazinedar,
        R.drawable.boss_bas_pehlivan,
        R.drawable.boss_acem_veziri,
        R.drawable.boss_muneccimbasi,
        R.drawable.boss_kudretli_sah,
    )

    @DrawableRes
    fun eraDrawableFor(levelId: Int): Int {
        val safeId = levelId.coerceAtLeast(1)
        val eraIndex = (safeId - 1) / 100
        return when (eraIndex % 3) {
            0 -> R.drawable.palace_sah_sarayi
            1 -> R.drawable.palace_sultan_divani
            else -> R.drawable.palace_han_otagi
        }
    }

    @DrawableRes
    fun bossDrawableFor(pacing: LevelPacing): Int {
        return when (pacing.bossTitle) {
            "Saray Nakkaşı" -> R.drawable.boss_saray_nakkasi
            "Hekimbaşı" -> R.drawable.boss_hekimbasi
            "Sipahi Beyi" -> R.drawable.boss_sipahi_beyi
            "Divan Katibi" -> R.drawable.boss_divan_katibi
            "Baş Mimar" -> R.drawable.boss_bas_mimar
            "Hazinedar" -> R.drawable.boss_hazinedar
            "Baş Pehlivan" -> R.drawable.boss_bas_pehlivan
            "Acem Veziri" -> R.drawable.boss_acem_veziri
            "Müneccimbaşı" -> R.drawable.boss_muneccimbasi
            "Kudretli Şah", "Cihan Sultanı", "Ulu Kağan" -> R.drawable.boss_kudretli_sah
            else -> {
                val bossStep = (((pacing.levelId - 1).coerceAtLeast(0) % 100) / 10).coerceIn(0, bossRotation.lastIndex)
                bossRotation[bossStep]
            }
        }
    }

    @DrawableRes
    fun introDrawableFor(pacing: LevelPacing): Int {
        return if (pacing.tier == LevelTier.BOSS) {
            bossDrawableFor(pacing)
        } else {
            eraDrawableFor(pacing.levelId)
        }
    }
}
