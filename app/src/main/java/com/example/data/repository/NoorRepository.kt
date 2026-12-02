package com.example.data.repository

import android.content.Context
import com.example.data.calculation.PrayerTimeCalculator
import com.example.data.local.AdhkarProgressEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.NoorDatabase
import com.example.data.local.PreloadedAdhkarData
import com.example.data.local.PreloadedQuranCatalog
import com.example.data.local.PreloadedQuranVerses
import com.example.data.local.RamadanDayEntity
import com.example.data.local.TasbihCounterEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.IslamicApiClient
import com.example.model.AppLanguage
import com.example.model.AsrMethod
import com.example.model.Ayah
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DailyPrayerSchedule
import com.example.model.DhikrItem
import com.example.model.HijriDateInfo
import com.example.model.PrayerName
import com.example.model.PrayerTimeItem
import com.example.model.QuranReadingMode
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

data class SurahLoadResult(
    val ayahs: List<Ayah>,
    val isPartialOfflineFallback: Boolean
)

class NoorRepository(context: Context) {

    private val db = NoorDatabase.getInstance(context)
    private val prefs = UserPreferencesRepository(context)
    private val surahCache = ConcurrentHashMap<Int, List<Ayah>>()

    val preferencesFlow: Flow<UserPreferences> = prefs.preferencesFlow
    val bookmarksFlow: Flow<List<BookmarkEntity>> = db.bookmarkDao().observeBookmarks()
    val tasbihCountersFlow: Flow<List<TasbihCounterEntity>> = db.tasbihDao().observeAll()
    val allRamadanDaysFlow: Flow<List<RamadanDayEntity>> = db.ramadanDao().observeAllDays()

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun observeTodayAdhkarProgress(): Flow<List<AdhkarProgressEntity>> =
        db.adhkarDao().observeForDate(todayDateKey())

    fun observeTodayRamadanDay(): Flow<RamadanDayEntity?> =
        db.ramadanDao().observeDay(todayDateKey())

    suspend fun ensureDefaultsInitialized() = withContext(Dispatchers.IO) {
        db.tasbihDao().insertIfAbsent(NoorDatabase.defaultTasbihPresets)
    }

    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setQuranTypography(size: Float, lineHeight: Float) = prefs.setQuranTypography(size, lineHeight)
    suspend fun setShowTashkeel(show: Boolean) = prefs.setShowTashkeel(show)
    suspend fun setReadingMode(mode: QuranReadingMode) = prefs.setReadingMode(mode)
    suspend fun setReciter(id: String) = prefs.setReciter(id)
    suspend fun setPlaybackSpeed(speed: Float) = prefs.setPlaybackSpeed(speed)
    suspend fun setLocation(city: CityLocation) = prefs.setLocation(city)
    suspend fun setCalculationMethod(method: CalculationMethod) = prefs.setCalculationMethod(method)
    suspend fun setAsrMethod(asr: AsrMethod) = prefs.setAsrMethod(asr)
    suspend fun setRamadanMode(enabled: Boolean) = prefs.setRamadanMode(enabled)
    suspend fun updateLastRead(surah: Int, ayah: Int, page: Int) = prefs.updateLastRead(surah, ayah, page)
    suspend fun toggleKhatmahJuz(juz: Int) = prefs.toggleKhatmahJuz(juz)

    suspend fun toggleBookmark(ayah: Ayah) = withContext(Dispatchers.IO) {
        val id = "${ayah.surahNumber}:${ayah.numberInSurah}"
        val existing = db.bookmarkDao().getAllOnce().firstOrNull { it.id == id }
        if (existing != null) {
            db.bookmarkDao().deleteById(id)
            false
        } else {
            val surah = PreloadedQuranCatalog.allSurahs.firstOrNull { it.number == ayah.surahNumber }
            db.bookmarkDao().upsert(
                BookmarkEntity(
                    id = id,
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    surahNameAr = surah?.nameAr ?: "",
                    surahNameEn = surah?.transliteration ?: "",
                    ayahTextPreview = ayah.textAr.take(90)
                )
            )
            true
        }
    }

    suspend fun incrementAdhkar(item: DhikrItem) = withContext(Dispatchers.IO) {
        val dateKey = todayDateKey()
        val existingList = db.adhkarDao().observeForDate(dateKey).first()
        val current = existingList.firstOrNull { it.dhikrId == item.id }?.currentCount ?: 0
        if (current < item.targetCount) {
            db.adhkarDao().upsert(
                AdhkarProgressEntity(
                    dhikrId = item.id,
                    categoryId = item.category.id,
                    currentCount = current + 1,
                    targetCount = item.targetCount,
                    dateKey = dateKey
                )
            )
            prefs.incrementLifetimeTasbih()
        }
    }

    suspend fun resetAdhkar(dhikrId: String) = withContext(Dispatchers.IO) {
        db.adhkarDao().resetOne(dhikrId)
    }

    suspend fun incrementTasbih(id: String) = withContext(Dispatchers.IO) {
        db.tasbihDao().increment(id)
        prefs.incrementLifetimeTasbih()
    }

    suspend fun resetTasbihSession(id: String) = withContext(Dispatchers.IO) {
        db.tasbihDao().resetSession(id)
    }

    suspend fun addCustomTasbih(phrase: String, target: Int) = withContext(Dispatchers.IO) {
        val clean = phrase.trim()
        if (clean.isEmpty()) return@withContext
        db.tasbihDao().upsert(
            TasbihCounterEntity(
                id = "custom_${System.currentTimeMillis()}",
                titleAr = clean,
                titleEn = clean,
                titleFr = clean,
                arabicPhrase = clean,
                targetCount = target.coerceIn(1, 9999),
                sessionCount = 0,
                lifetimeCount = 0,
                isCustom = true
            )
        )
    }

    suspend fun deleteCustomTasbih(id: String) = withContext(Dispatchers.IO) {
        db.tasbihDao().deleteCustom(id)
    }

    suspend fun updateTodayRamadan(transform: (RamadanDayEntity) -> RamadanDayEntity) = withContext(Dispatchers.IO) {
        val key = todayDateKey()
        val current = db.ramadanDao().observeDay(key).first() ?: RamadanDayEntity(dateKey = key)
        db.ramadanDao().upsert(transform(current))
    }

    suspend fun fetchPrayerSchedule(
        location: CityLocation,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        language: AppLanguage,
        allowRemote: Boolean
    ): DailyPrayerSchedule = withContext(Dispatchers.IO) {
        val offlineSchedule = PrayerTimeCalculator.computeDailySchedule(location, method, asrMethod, language)
        if (!allowRemote) return@withContext offlineSchedule

        return@withContext try {
            val tz = runCatching { TimeZone.getTimeZone(location.timeZoneId) }.getOrDefault(TimeZone.getDefault())
            val cal = Calendar.getInstance(tz)
            val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).apply { timeZone = tz }.format(cal.time)
            val resp = IslamicApiClient.alAdhanApi.getTimings(
                dateDdMmYyyy = dateStr,
                latitude = location.latitude,
                longitude = location.longitude,
                method = method.id,
                school = asrMethod.id
            )
            val data = resp.data ?: return@withContext offlineSchedule
            val t = data.timings
            val parsedItems = listOf(
                parseTimeItem(PrayerName.FAJR, t.fajr),
                parseTimeItem(PrayerName.SUNRISE, t.sunrise),
                parseTimeItem(PrayerName.DHUHR, t.dhuhr),
                parseTimeItem(PrayerName.ASR, t.asr),
                parseTimeItem(PrayerName.MAGHRIB, t.maghrib),
                parseTimeItem(PrayerName.ISHA, t.isha)
            )
            val currentMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val currentSec = cal.get(Calendar.SECOND)
            val base = PrayerTimeCalculator.enrichWithCountdownAndDates(
                items = parsedItems,
                location = location,
                method = method,
                asrMethod = asrMethod,
                language = language,
                currentMinutes = currentMin,
                currentSeconds = currentSec,
                cal = cal,
                isFromRemote = true
            )
            val h = data.date.hijri
            val hijriDay = h.day.toIntOrNull() ?: base.hijriDate.day
            val hijriYear = h.year.toIntOrNull() ?: base.hijriDate.year
            val monthNum = h.month.number.coerceIn(1, 12)
            base.copy(
                hijriDate = HijriDateInfo(
                    day = hijriDay,
                    monthNumber = monthNum,
                    monthAr = h.month.ar.ifBlank { base.hijriDate.monthAr },
                    monthEn = h.month.en.ifBlank { base.hijriDate.monthEn },
                    monthFr = base.hijriDate.monthFr,
                    year = hijriYear
                )
            )
        } catch (_: Exception) {
            offlineSchedule
        }
    }

    private fun parseTimeItem(prayer: PrayerName, raw: String): PrayerTimeItem {
        val clean = raw.substringBefore(" ").trim()
        val parts = clean.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        return PrayerTimeItem(
            prayer = prayer,
            time24 = String.format(Locale.US, "%02d:%02d", h, m),
            hour = h,
            minute = m
        )
    }

    suspend fun loadSurahAyahs(surahNumber: Int): SurahLoadResult = withContext(Dispatchers.IO) {
        surahCache[surahNumber]?.let { cached ->
            return@withContext SurahLoadResult(cached, isPartialOfflineFallback = false)
        }

        // Fast path if complete preloaded surah
        if (surahNumber in PreloadedQuranCatalog.preloadedFullSurahIds) {
            val preloaded = PreloadedQuranVerses.bySurah[surahNumber].orEmpty()
            if (preloaded.isNotEmpty()) {
                surahCache[surahNumber] = preloaded
                return@withContext SurahLoadResult(preloaded, isPartialOfflineFallback = false)
            }
        }

        // Try live AlQuran Cloud API for full surah with Arabic, EN, FR, Tafsir Al-Muyassar
        try {
            val response = IslamicApiClient.alQuranCloudApi.getSurahEditions(surahNumber)
            val editions = response.data
            if (editions != null && editions.size >= 4) {
                val arList = editions[0].ayahs
                val enList = editions[1].ayahs
                val frList = editions[2].ayahs
                val tafsirList = editions[3].ayahs
                val combined = arList.mapIndexed { idx, arAyah ->
                    val enText = enList.getOrNull(idx)?.text.orEmpty()
                    val frText = frList.getOrNull(idx)?.text.orEmpty()
                    val tafsirArText = tafsirList.getOrNull(idx)?.text.orEmpty()
                    Ayah(
                        globalNumber = arAyah.number,
                        numberInSurah = arAyah.numberInSurah,
                        surahNumber = surahNumber,
                        textAr = arAyah.text,
                        translationEn = enText,
                        translationFr = frText,
                        tafsirAr = tafsirArText,
                        tafsirEn = enText,
                        tafsirFr = frText,
                        page = arAyah.page,
                        juz = arAyah.juz
                    )
                }
                if (combined.isNotEmpty()) {
                    surahCache[surahNumber] = combined
                    return@withContext SurahLoadResult(combined, isPartialOfflineFallback = false)
                }
            }
        } catch (_: Exception) {
            // Fall through to offline fallback
        }

        // Offline fallback: return preloaded highlights or synthesized offline summary notice
        val preloaded = PreloadedQuranVerses.bySurah[surahNumber]
        if (!preloaded.isNullOrEmpty()) {
            return@withContext SurahLoadResult(preloaded, isPartialOfflineFallback = true)
        }

        val summary = PreloadedQuranCatalog.allSurahs.firstOrNull { it.number == surahNumber }
        val bismillahFallback = listOf(
            Ayah(
                globalNumber = 1,
                numberInSurah = 1,
                surahNumber = surahNumber,
                textAr = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                translationEn = "In the name of Allah, the Entirely Merciful, the Especially Merciful. (Connect to internet to load all ${summary?.ayahCount ?: ""} ayahs of ${summary?.transliteration ?: ""})",
                translationFr = "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux. (Connectez-vous à Internet pour charger la sourate complète)",
                tafsirAr = "اتصل بالإنترنت لتحميل آيات سورة ${summary?.nameAr ?: ""} كاملة مع التفسير الميسّر.",
                tafsirEn = "Connect to the internet to fetch the full Surah text and Tafsir from AlQuran Cloud.",
                tafsirFr = "Connectez-vous à Internet pour charger le texte complet et le Tafsir.",
                page = summary?.startPage ?: 1,
                juz = summary?.juzNumber ?: 1
            )
        )
        SurahLoadResult(bismillahFallback, isPartialOfflineFallback = true)
    }

    fun searchPreloadedVerses(query: String): List<Ayah> {
        val q = query.trim()
        if (q.length < 2) return emptyList()
        val allLoaded = (PreloadedQuranVerses.bySurah.values.flatten() + surahCache.values.flatten())
            .distinctBy { "${it.surahNumber}:${it.numberInSurah}" }
        return allLoaded.filter { ayah ->
            ayah.textAr.contains(q, ignoreCase = true) ||
                stripTashkeel(ayah.textAr).contains(stripTashkeel(q), ignoreCase = true) ||
                ayah.translationEn.contains(q, ignoreCase = true) ||
                ayah.translationFr.contains(q, ignoreCase = true) ||
                "${ayah.surahNumber}:${ayah.numberInSurah}" == q
        }.take(25)
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val p = prefs.preferencesFlow.first()
        val bookmarks = db.bookmarkDao().getAllOnce()
        val tasbihs = db.tasbihDao().getAllOnce()
        val ramadanDays = db.ramadanDao().getAllOnce()

        JSONObject().apply {
            put("app", "Noor")
            put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date()))
            put("preferences", JSONObject().apply {
                put("language", p.language.code)
                put("themeMode", p.themeMode.key)
                put("quranFontSizeSp", p.quranFontSizeSp)
                put("showTashkeel", p.showTashkeel)
                put("city", p.location.cityEn)
                put("calculationMethod", p.calculationMethod.nameEn)
                put("lifetimeTasbihCount", p.lifetimeTasbihCount)
                put("lastRead", "${p.lastReadSurah}:${p.lastReadAyah}")
                put("completedKhatmahJuz", JSONArray(p.completedKhatmahJuz.toList()))
            })
            put("bookmarks", JSONArray().apply {
                bookmarks.forEach { b ->
                    put(JSONObject().apply {
                        put("surah", b.surahNumber)
                        put("ayah", b.ayahNumber)
                        put("surahName", b.surahNameEn)
                    })
                }
            })
            put("tasbihCounters", JSONArray().apply {
                tasbihs.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("phrase", t.arabicPhrase)
                        put("session", t.sessionCount)
                        put("lifetime", t.lifetimeCount)
                    })
                }
            })
            put("ramadanLogs", JSONArray().apply {
                ramadanDays.forEach { r ->
                    put(JSONObject().apply {
                        put("date", r.dateKey)
                        put("fasting", r.isFasting)
                        put("tarawihRakaat", r.tarawihRakaat)
                        put("qiyamDone", r.qiyamDone)
                    })
                }
            })
        }.toString(2)
    }

    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        prefs.clearAll()
        db.bookmarkDao().clearAll()
        db.adhkarDao().clearAll()
        db.tasbihDao().clearAll()
        db.ramadanDao().clearAll()
        db.tasbihDao().insertIfAbsent(NoorDatabase.defaultTasbihPresets)
    }

    companion object {
        private val tashkeelRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

        fun stripTashkeel(input: String): String = tashkeelRegex.replace(input, "")
    }
}
