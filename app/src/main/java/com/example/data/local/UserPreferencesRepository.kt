package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AsrMethod
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DefaultMakkahCity
import com.example.model.QuranReadingMode
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.noorDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val QURAN_LINE_HEIGHT = floatPreferencesKey("quran_line_height")
        val SHOW_TASHKEEL = booleanPreferencesKey("show_tashkeel")
        val READING_MODE = stringPreferencesKey("reading_mode")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val CITY_AR = stringPreferencesKey("city_ar")
        val CITY_EN = stringPreferencesKey("city_en")
        val CITY_FR = stringPreferencesKey("city_fr")
        val COUNTRY_AR = stringPreferencesKey("country_ar")
        val COUNTRY_EN = stringPreferencesKey("country_en")
        val COUNTRY_FR = stringPreferencesKey("country_fr")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val IS_FROM_GPS = booleanPreferencesKey("is_from_gps")
        val CALC_METHOD = intPreferencesKey("calc_method")
        val ASR_METHOD = intPreferencesKey("asr_method")
        val RAMADAN_MODE = booleanPreferencesKey("ramadan_mode")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val LAST_PAGE = intPreferencesKey("last_page")
        val LIFETIME_TASBIH = longPreferencesKey("lifetime_tasbih")
        val KHATMAH_JUZ_CSV = stringPreferencesKey("khatmah_juz_csv")
    }

    val preferencesFlow: Flow<UserPreferences> = context.noorDataStore.data.map { p ->
        val khatmahCsv = p[Keys.KHATMAH_JUZ_CSV].orEmpty()
        val khatmahSet = if (khatmahCsv.isBlank()) {
            emptySet()
        } else {
            khatmahCsv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        }

        val location = if (p.contains(Keys.LATITUDE) && p.contains(Keys.LONGITUDE)) {
            CityLocation(
                cityAr = p[Keys.CITY_AR] ?: DefaultMakkahCity.cityAr,
                cityEn = p[Keys.CITY_EN] ?: DefaultMakkahCity.cityEn,
                cityFr = p[Keys.CITY_FR] ?: DefaultMakkahCity.cityFr,
                countryAr = p[Keys.COUNTRY_AR] ?: DefaultMakkahCity.countryAr,
                countryEn = p[Keys.COUNTRY_EN] ?: DefaultMakkahCity.countryEn,
                countryFr = p[Keys.COUNTRY_FR] ?: DefaultMakkahCity.countryFr,
                latitude = p[Keys.LATITUDE] ?: DefaultMakkahCity.latitude,
                longitude = p[Keys.LONGITUDE] ?: DefaultMakkahCity.longitude,
                timeZoneId = p[Keys.TIMEZONE_ID] ?: DefaultMakkahCity.timeZoneId,
                isFromGps = p[Keys.IS_FROM_GPS] ?: false
            )
        } else {
            DefaultMakkahCity
        }

        UserPreferences(
            language = AppLanguage.fromCode(p[Keys.LANGUAGE]),
            themeMode = ThemeMode.fromKey(p[Keys.THEME_MODE]),
            quranFontSizeSp = p[Keys.QURAN_FONT_SIZE] ?: 26f,
            quranLineHeightMultiplier = p[Keys.QURAN_LINE_HEIGHT] ?: 1.75f,
            showTashkeel = p[Keys.SHOW_TASHKEEL] ?: true,
            readingMode = QuranReadingMode.fromKey(p[Keys.READING_MODE]),
            selectedReciterId = p[Keys.RECITER_ID] ?: "alafasy",
            playbackSpeed = p[Keys.PLAYBACK_SPEED] ?: 1.0f,
            location = location,
            calculationMethod = CalculationMethod.fromId(p[Keys.CALC_METHOD]),
            asrMethod = AsrMethod.fromId(p[Keys.ASR_METHOD]),
            ramadanModeEnabled = p[Keys.RAMADAN_MODE] ?: true,
            lastReadSurah = p[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = p[Keys.LAST_AYAH] ?: 1,
            lastReadPage = p[Keys.LAST_PAGE] ?: 1,
            lifetimeTasbihCount = p[Keys.LIFETIME_TASBIH] ?: 0L,
            completedKhatmahJuz = khatmahSet
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.noorDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.noorDataStore.edit { it[Keys.THEME_MODE] = themeMode.key }
    }

    suspend fun setQuranTypography(fontSizeSp: Float, lineHeightMult: Float) {
        context.noorDataStore.edit {
            it[Keys.QURAN_FONT_SIZE] = fontSizeSp.coerceIn(18f, 40f)
            it[Keys.QURAN_LINE_HEIGHT] = lineHeightMult.coerceIn(1.3f, 2.3f)
        }
    }

    suspend fun setShowTashkeel(show: Boolean) {
        context.noorDataStore.edit { it[Keys.SHOW_TASHKEEL] = show }
    }

    suspend fun setReadingMode(mode: QuranReadingMode) {
        context.noorDataStore.edit { it[Keys.READING_MODE] = mode.key }
    }

    suspend fun setReciter(reciterId: String) {
        context.noorDataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.noorDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    }

    suspend fun setLocation(city: CityLocation) {
        context.noorDataStore.edit {
            it[Keys.CITY_AR] = city.cityAr
            it[Keys.CITY_EN] = city.cityEn
            it[Keys.CITY_FR] = city.cityFr
            it[Keys.COUNTRY_AR] = city.countryAr
            it[Keys.COUNTRY_EN] = city.countryEn
            it[Keys.COUNTRY_FR] = city.countryFr
            it[Keys.LATITUDE] = city.latitude
            it[Keys.LONGITUDE] = city.longitude
            it[Keys.TIMEZONE_ID] = city.timeZoneId
            it[Keys.IS_FROM_GPS] = city.isFromGps
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.noorDataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun setAsrMethod(asr: AsrMethod) {
        context.noorDataStore.edit { it[Keys.ASR_METHOD] = asr.id }
    }

    suspend fun setRamadanMode(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.RAMADAN_MODE] = enabled }
    }

    suspend fun updateLastRead(surah: Int, ayah: Int, page: Int) {
        context.noorDataStore.edit {
            it[Keys.LAST_SURAH] = surah
            it[Keys.LAST_AYAH] = ayah
            it[Keys.LAST_PAGE] = page
        }
    }

    suspend fun incrementLifetimeTasbih() {
        context.noorDataStore.edit {
            val current = it[Keys.LIFETIME_TASBIH] ?: 0L
            it[Keys.LIFETIME_TASBIH] = current + 1L
        }
    }

    suspend fun toggleKhatmahJuz(juz: Int) {
        context.noorDataStore.edit { p ->
            val current = p[Keys.KHATMAH_JUZ_CSV].orEmpty()
                .split(",")
                .mapNotNull { it.toIntOrNull() }
                .toMutableSet()
            if (current.contains(juz)) current.remove(juz) else current.add(juz)
            p[Keys.KHATMAH_JUZ_CSV] = current.sorted().joinToString(",")
        }
    }

    suspend fun clearAll() {
        context.noorDataStore.edit { it.clear() }
    }
}
