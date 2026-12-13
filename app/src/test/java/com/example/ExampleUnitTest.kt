package com.example

import com.example.data.local.SalahLogEntity
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.GardenTier
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.repo.SalahRepository
import com.example.prayer.PrayerTimeCalculator
import com.example.quran.QuranAssetRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ExampleUnitTest {

    @Test
    fun prayerTimes_areStrictlyOrdered() {
        val times = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            monthZeroBased = Calendar.DECEMBER,
            dayOfMonth = 12,
            latitude = 21.4225,
            longitude = 39.8262,
            method = CalculationMethod.UMM_AL_QURA,
            madhab = AsrMadhab.SHAFI,
            timeZone = TimeZone.getTimeZone("Asia/Riyadh")
        )
        assertTrue(times.fajrMillis < times.sunriseMillis)
        assertTrue(times.sunriseMillis < times.dhuhrMillis)
        assertTrue(times.dhuhrMillis < times.asrMillis)
        assertTrue(times.asrMillis < times.maghribMillis)
        assertTrue(times.maghribMillis < times.ishaMillis)
    }

    @Test
    fun qiblaBearing_fromLondon_pointsSoutheast() {
        val bearing = PrayerTimeCalculator.calculateQiblaBearingDegrees(51.5074, -0.1278)
        assertTrue("Expected ~119 deg, got $bearing", bearing in 115f..125f)
    }

    @Test
    fun salahStreak_incrementsByOnePerConsecutiveSalah() {
        val day1 = 20000L
        val day2 = 20001L
        val logs = listOf(
            SalahLogEntity(day1, PrayerType.MAGHRIB.name, SalahStatus.ON_TIME.name, 1L),
            SalahLogEntity(day1, PrayerType.ISHA.name, SalahStatus.ON_TIME.name, 2L),
            SalahLogEntity(day2, PrayerType.FAJR.name, SalahStatus.ON_TIME.name, 3L),
            SalahLogEntity(day2, PrayerType.DHUHR.name, SalahStatus.LATE.name, 4L)
        )
        assertEquals(4, SalahRepository.computeCurrentSalahStreak(logs))
        assertEquals(4, SalahRepository.computeBestSalahStreak(logs))
    }

    @Test
    fun gardenTier_expandsWithStreak() {
        assertEquals(GardenTier.SPROUT_COURTYARD, GardenTier.forStreak(0))
        assertEquals(GardenTier.FOUNTAIN_TERRACE, GardenTier.forStreak(5))
        assertEquals(GardenTier.OLIVE_GROVE, GardenTier.forStreak(15))
        assertEquals(GardenTier.ARCHWAY_PAVILION, GardenTier.forStreak(30))
        assertEquals(GardenTier.ILLUMINATED_OASIS, GardenTier.forStreak(75))
    }

    @Test
    fun arabicNormalization_stripsDiacriticsForSearch() {
        val normalized = QuranAssetRepository.normalizeArabic("ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَالَمِينَ")
        assertTrue(normalized.contains("الحمد لله رب العالمين"))
    }
}
