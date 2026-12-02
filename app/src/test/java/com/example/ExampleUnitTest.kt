package com.example

import com.example.data.calculation.PrayerTimeCalculator
import com.example.data.local.CityDirectory
import com.example.data.repository.NoorRepository
import com.example.model.AppLanguage
import com.example.model.AsrMethod
import com.example.model.CalculationMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun qiblaBearing_fromCairo_isSoutheastAround136Deg() {
        val cairo = CityDirectory.cities.first { it.cityEn == "Cairo" }
        val bearing = PrayerTimeCalculator.calculateQiblaBearing(cairo.latitude, cairo.longitude)
        assertTrue("Expected Qibla bearing ~136 deg, got $bearing", bearing in 130.0..142.0)
    }

    @Test
    fun qiblaBearing_fromNewYork_isNortheastAround58Deg() {
        val nyc = CityDirectory.cities.first { it.cityEn == "New York" }
        val bearing = PrayerTimeCalculator.calculateQiblaBearing(nyc.latitude, nyc.longitude)
        assertTrue("Expected Qibla bearing ~58 deg, got $bearing", bearing in 54.0..62.0)
    }

    @Test
    fun computeDailySchedule_producesSixOrderedPrayers() {
        val riyadh = CityDirectory.cities.first { it.cityEn == "Riyadh" }
        val schedule = PrayerTimeCalculator.computeDailySchedule(
            location = riyadh,
            method = CalculationMethod.UMM_AL_QURA,
            asrMethod = AsrMethod.SHAFII,
            language = AppLanguage.AR
        )
        assertEquals(6, schedule.prayers.size)
        val minutes = schedule.prayers.map { it.hour * 60 + it.minute }
        assertTrue("Prayer times should be strictly ascending: $minutes", minutes.zipWithNext().all { (a, b) -> a < b })
    }

    @Test
    fun stripTashkeel_removesArabicDiacritics() {
        val input = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        val stripped = NoorRepository.stripTashkeel(input)
        assertEquals("بسم الله الرحمن الرحيم", stripped)
    }
}
