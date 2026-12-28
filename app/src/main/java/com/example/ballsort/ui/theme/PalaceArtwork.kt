/*
 * com.example.ballsort.ui.theme
 * Osmanlı / Saray & Hükümdarlar teması için WebP illüstrasyon eşleştiricisi.
 * 3 çağ sarayı ve 1. Çağ'daki 10 hükümdar / karakterin tamamını kapsar;
 * sonraki çağlardaki boss'lar için uyumlu portre döngüsü kullanır.
 */
package com.example.ballsort.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ballsort.R
import com.example.ballsort.domain.model.LevelPacing
import com.example.ballsort.domain.model.LevelTier

data class EraVisualTheme(
    val accentColor: Color,
    val badgeTop: Color,
    val badgeBottom: Color,
    val medallionTint: Color,
)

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

    private val eraVisualThemes = listOf(
        // 1. Çağ: Şah Sarayı (Zümrüt & Altın)
        EraVisualTheme(
            accentColor = Color(0xFFFFD54F),
            badgeTop = Color(0xFF1B5E20),
            badgeBottom = Color(0xFF0E3312),
            medallionTint = Color(0x00000000),
        ),
        // 2. Çağ: Sultan Divanı (Kızıl Kadife & Altın)
        EraVisualTheme(
            accentColor = Color(0xFFFFB74D),
            badgeTop = Color(0xFF6D1B2C),
            badgeBottom = Color(0xFF2E0A12),
            medallionTint = Color(0x288E24AA),
        ),
        // 3. Çağ: Han Otağı (Safir & Turkuaz)
        EraVisualTheme(
            accentColor = Color(0xFF4DD0E1),
            badgeTop = Color(0xFF0D47A1),
            badgeBottom = Color(0xFF08204A),
            medallionTint = Color(0x2600838F),
        ),
        // 4. Çağ: Halife Köşkü (Kraliyet Moru & Zümrüt)
        EraVisualTheme(
            accentColor = Color(0xFFCE93D8),
            badgeTop = Color(0xFF4A148C),
            badgeBottom = Color(0xFF1A0536),
            medallionTint = Color(0x241B5E20),
        ),
    )

    fun eraThemeFor(levelId: Int): EraVisualTheme {
        val safeId = levelId.coerceAtLeast(1)
        val eraIndex = (safeId - 1) / 100
        return eraVisualThemes[eraIndex % eraVisualThemes.size]
    }

    @DrawableRes
    fun eraDrawableFor(levelId: Int): Int {
        val safeId = levelId.coerceAtLeast(1)
        val eraIndex = (safeId - 1) / 100
        return when (eraIndex % 4) {
            0 -> R.drawable.palace_sah_sarayi
            1 -> R.drawable.palace_sultan_divani
            2 -> R.drawable.palace_han_otagi
            else -> R.drawable.palace_sultan_divani
        }
    }

    @DrawableRes
    fun bossDrawableFor(pacing: LevelPacing): Int {
        return when (pacing.bossTitle) {
            "Saray Nakkaşı", "Çavuşbaşı", "Toygun Beyi", "Hüdavendigar" -> R.drawable.boss_saray_nakkasi
            "Hekimbaşı", "Bostancıbaşı", "Tarkan", "Emirü'l-Ümera" -> R.drawable.boss_hekimbasi
            "Sipahi Beyi", "Yeniçeri Ağası", "Atabey", "Mührdar" -> R.drawable.boss_sipahi_beyi
            "Divan Katibi", "Kaptan-ı Derya", "Buyruk", "Kadıasker" -> R.drawable.boss_divan_katibi
            "Baş Mimar", "Defterdar", "Otacı", "Silahdar Ağa" -> R.drawable.boss_bas_mimar
            "Hazinedar", "Nişancı", "Yalvaç", "Mimarbaşı" -> R.drawable.boss_hazinedar
            "Baş Pehlivan", "Kazasker", "Bahadır", "Kubbe Veziri" -> R.drawable.boss_bas_pehlivan
            "Acem Veziri", "Şeyhülislam", "Yabgu", "Serdar-ı Ekrem" -> R.drawable.boss_acem_veziri
            "Müneccimbaşı", "Vezir-i Azam", "Şad", "Başvezir" -> R.drawable.boss_muneccimbasi
            "Kudretli Şah", "Cihan Sultanı", "Ulu Kağan", "Büyük Halife" -> R.drawable.boss_kudretli_sah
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
