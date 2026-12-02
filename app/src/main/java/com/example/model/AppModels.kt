package com.example.model

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    AR("ar", "العربية", true),
    EN("en", "English", false),
    FR("fr", "Français", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class QuranReadingMode(val key: String) {
    VERSE_BY_VERSE("verse"),
    MUSHAF("mushaf");

    companion object {
        fun fromKey(key: String?): QuranReadingMode =
            entries.firstOrNull { it.key == key } ?: VERSE_BY_VERSE
    }
}

enum class CalculationMethod(
    val id: Int,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutes: Int?,
    val nameAr: String,
    val nameEn: String,
    val nameFr: String
) {
    UMM_AL_QURA(4, 18.5, 0.0, 90, "أم القرى (مكة المكرمة)", "Umm Al-Qura (Makkah)", "Oumm al-Qura (La Mecque)"),
    EGYPTIAN(5, 19.5, 17.5, null, "الهيئة المصرية العامة للمساحة", "Egyptian General Authority", "Autorité générale égyptienne"),
    MWL(3, 18.0, 17.0, null, "رابطة العالم الإسلامي", "Muslim World League (MWL)", "Ligue islamique mondiale"),
    ISNA(2, 15.0, 15.0, null, "الجمعية الإسلامية بأمريكا الشمالية", "ISNA (North America)", "ISNA (Amérique du Nord)"),
    KARACHI(1, 18.0, 18.0, null, "جامعة العلوم الإسلامية بكراتشي", "University of Karachi", "Université de Karachi");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.EN -> nameEn
        AppLanguage.FR -> nameFr
    }

    companion object {
        fun fromId(id: Int?): CalculationMethod =
            entries.firstOrNull { it.id == id } ?: UMM_AL_QURA
    }
}

enum class AsrMethod(val id: Int, val shadowFactor: Int, val nameAr: String, val nameEn: String, val nameFr: String) {
    SHAFII(0, 1, "الجمهور (الشافعي / المالكي / الحنبلي)", "Shafi'i / Maliki / Hanbali", "Chaféite / Malikite / Hanbalite"),
    HANAFI(1, 2, "الحنفي", "Hanafi", "Hanafite");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.EN -> nameEn
        AppLanguage.FR -> nameFr
    }

    companion object {
        fun fromId(id: Int?): AsrMethod =
            entries.firstOrNull { it.id == id } ?: SHAFII
    }
}

data class CityLocation(
    val cityAr: String,
    val cityEn: String,
    val cityFr: String,
    val countryAr: String,
    val countryEn: String,
    val countryFr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isFromGps: Boolean = false
) {
    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> "$cityAr، $countryAr"
        AppLanguage.EN -> "$cityEn, $countryEn"
        AppLanguage.FR -> "$cityFr, $countryFr"
    }

    fun cityOnly(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> cityAr
        AppLanguage.EN -> cityEn
        AppLanguage.FR -> cityFr
    }
}

enum class PrayerName(val key: String) {
    FAJR("fajr"),
    SUNRISE("sunrise"),
    DHUHR("dhuhr"),
    ASR("asr"),
    MAGHRIB("maghrib"),
    ISHA("isha")
}

data class PrayerTimeItem(
    val prayer: PrayerName,
    val time24: String,
    val hour: Int,
    val minute: Int,
    val isNext: Boolean = false,
    val isPassed: Boolean = false
)

data class HijriDateInfo(
    val day: Int,
    val monthNumber: Int,
    val monthAr: String,
    val monthEn: String,
    val monthFr: String,
    val year: Int
) {
    fun formatted(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> "$day $monthAr $year هـ"
        AppLanguage.EN -> "$day $monthEn $year AH"
        AppLanguage.FR -> "$day $monthFr $year H"
    }
}

data class DailyPrayerSchedule(
    val location: CityLocation,
    val method: CalculationMethod,
    val asrMethod: AsrMethod,
    val gregorianDateFormatted: String,
    val hijriDate: HijriDateInfo,
    val prayers: List<PrayerTimeItem>,
    val nextPrayer: PrayerTimeItem?,
    val countdownText: String,
    val qiblaBearingDegrees: Double,
    val distanceToKaabaKm: Int,
    val isFromRemoteApi: Boolean = false
)

enum class RevelationType {
    MECCAN,
    MEDINAN
}

data class SurahSummary(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val nameFr: String,
    val transliteration: String,
    val ayahCount: Int,
    val revelationType: RevelationType,
    val startPage: Int,
    val juzNumber: Int,
    val isPreloadedFull: Boolean = false
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.EN -> "$transliteration ($nameEn)"
        AppLanguage.FR -> "$transliteration ($nameFr)"
    }
}

data class Ayah(
    val globalNumber: Int,
    val numberInSurah: Int,
    val surahNumber: Int,
    val textAr: String,
    val translationEn: String,
    val translationFr: String,
    val tafsirAr: String,
    val tafsirEn: String,
    val tafsirFr: String,
    val page: Int,
    val juz: Int
) {
    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> tafsirAr
        AppLanguage.EN -> translationEn
        AppLanguage.FR -> translationFr
    }

    fun tafsir(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> tafsirAr
        AppLanguage.EN -> tafsirEn
        AppLanguage.FR -> tafsirFr
    }
}

data class JuzInfo(
    val number: Int,
    val nameAr: String,
    val startSurah: Int,
    val startAyah: Int,
    val startPage: Int
)

data class Reciter(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val nameFr: String,
    val cdnFolder: String
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.EN -> nameEn
        AppLanguage.FR -> nameFr
    }
}

enum class AdhkarCategory(val id: String) {
    MORNING("morning"),
    EVENING("evening"),
    AFTER_PRAYER("after_prayer"),
    SLEEP("sleep"),
    TRAVEL("travel"),
    DISTRESS("distress")
}

data class DhikrItem(
    val id: String,
    val category: AdhkarCategory,
    val arabicText: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningFr: String,
    val virtueAr: String,
    val virtueEn: String,
    val virtueFr: String,
    val targetCount: Int
) {
    fun meaning(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> virtueAr
        AppLanguage.EN -> meaningEn
        AppLanguage.FR -> meaningFr
    }

    fun virtue(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> virtueAr
        AppLanguage.EN -> virtueEn
        AppLanguage.FR -> virtueFr
    }
}

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSurahNumber: Int = 1,
    val currentAyahInSurah: Int = 1,
    val currentGlobalAyah: Int = 1,
    val reciter: Reciter = DefaultReciters.first(),
    val playbackSpeed: Float = 1.0f,
    val repeatEnabled: Boolean = false,
    val repeatStartAyah: Int = 1,
    val repeatEndAyah: Int = 7,
    val repeatIterationsRemaining: Int = 3,
    val errorMessage: String? = null
)

val DefaultReciters = listOf(
    Reciter("alafasy", "مشاري راشد العفاسي", "Mishary Rashid Alafasy", "Mishary Rashid Alafasy", "ar.alafasy"),
    Reciter("husary", "محمود خليل الحصري", "Mahmoud Khalil Al-Husary", "Mahmoud Khalil Al-Houssary", "ar.husary"),
    Reciter("abdulbasit", "عبد الباسط عبد الصمد", "Abdul Basit Abdus Samad", "Abdelbasset Abdessamad", "ar.abdulbasitmurattal"),
    Reciter("minshawi", "محمد صديق المنشاوي", "Muhammad Siddiq Al-Minshawi", "Mohammed Siddiq Al-Minchaoui", "ar.minshawi"),
    Reciter("muaiqly", "ماهر المعيقلي", "Maher Al-Muaiqly", "Maher Al-Mouaiqly", "ar.mahermuaiqly")
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val quranFontSizeSp: Float = 26f,
    val quranLineHeightMultiplier: Float = 1.75f,
    val showTashkeel: Boolean = true,
    val readingMode: QuranReadingMode = QuranReadingMode.VERSE_BY_VERSE,
    val selectedReciterId: String = "alafasy",
    val playbackSpeed: Float = 1.0f,
    val location: CityLocation = DefaultMakkahCity,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMethod: AsrMethod = AsrMethod.SHAFII,
    val ramadanModeEnabled: Boolean = true,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val lastReadPage: Int = 1,
    val lifetimeTasbihCount: Long = 0L,
    val completedKhatmahJuz: Set<Int> = emptySet()
)

val DefaultMakkahCity = CityLocation(
    cityAr = "مكة المكرمة",
    cityEn = "Makkah",
    cityFr = "La Mecque",
    countryAr = "المملكة العربية السعودية",
    countryEn = "Saudi Arabia",
    countryFr = "Arabie saoudite",
    latitude = 21.4225,
    longitude = 39.8262,
    timeZoneId = "Asia/Riyadh"
)
