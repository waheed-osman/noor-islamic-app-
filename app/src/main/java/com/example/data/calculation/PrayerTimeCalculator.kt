package com.example.data.calculation

import com.example.model.AppLanguage
import com.example.model.AsrMethod
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DailyPrayerSchedule
import com.example.model.HijriDateInfo
import com.example.model.PrayerName
import com.example.model.PrayerTimeItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )
    private val hijriMonthsFr = listOf(
        "Mouharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani",
        "Joumada al-Oula", "Joumada al-Akhira", "Rajab", "Chaabane",
        "Ramadan", "Chawwal", "Dhou al-Qi'da", "Dhou al-Hijja"
    )

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val phiK = Math.toRadians(KAABA_LAT)
        val lambdaK = Math.toRadians(KAABA_LNG)
        val phi = Math.toRadians(latitude)
        val lambda = Math.toRadians(longitude)
        val deltaLambda = lambdaK - lambda
        val y = sin(deltaLambda)
        val x = cos(phi) * tan(phiK) - sin(phi) * cos(deltaLambda)
        var angle = Math.toDegrees(atan2(y, x))
        if (angle < 0) angle += 360.0
        return angle
    }

    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Int {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LNG - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadiusKm * c).roundToInt()
    }

    fun computeDailySchedule(
        location: CityLocation,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        language: AppLanguage,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val tz = runCatching { TimeZone.getTimeZone(location.timeZoneId) }
            .getOrDefault(TimeZone.getDefault())
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = tz.getOffset(nowMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - location.longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd)

        val dhuhrHours = fixHour(12.0 + tzOffsetHours - location.longitude / 15.0 - eqTime)
        val sunriseHours = dhuhrHours - hourAngle(location.latitude, declination, 0.833) / 15.0
        val sunsetHours = dhuhrHours + hourAngle(location.latitude, declination, 0.833) / 15.0
        val fajrHours = dhuhrHours - hourAngle(location.latitude, declination, method.fajrAngle) / 15.0
        val asrHours = dhuhrHours + asrHourAngle(location.latitude, declination, asrMethod.shadowFactor) / 15.0
        val maghribHours = sunsetHours
        val ishaHours = if (method.ishaFixedMinutes != null) {
            maghribHours + method.ishaFixedMinutes / 60.0
        } else {
            dhuhrHours + hourAngle(location.latitude, declination, method.ishaAngle) / 15.0
        }

        val rawTimes = listOf(
            PrayerName.FAJR to fajrHours,
            PrayerName.SUNRISE to sunriseHours,
            PrayerName.DHUHR to dhuhrHours,
            PrayerName.ASR to asrHours,
            PrayerName.MAGHRIB to maghribHours,
            PrayerName.ISHA to ishaHours
        )

        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val currentSeconds = cal.get(Calendar.SECOND)

        val items = rawTimes.map { (name, decHours) ->
            val fixed = fixHour(decHours)
            val totalMinutes = (fixed * 60.0).roundToInt().coerceIn(0, 23 * 60 + 59)
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            PrayerTimeItem(
                prayer = name,
                time24 = String.format(Locale.US, "%02d:%02d", h, m),
                hour = h,
                minute = m
            )
        }

        return enrichWithCountdownAndDates(
            items = items,
            location = location,
            method = method,
            asrMethod = asrMethod,
            language = language,
            currentMinutes = currentMinutes,
            currentSeconds = currentSeconds,
            cal = cal,
            isFromRemote = false
        )
    }

    fun enrichWithCountdownAndDates(
        items: List<PrayerTimeItem>,
        location: CityLocation,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        language: AppLanguage,
        currentMinutes: Int,
        currentSeconds: Int,
        cal: Calendar,
        isFromRemote: Boolean
    ): DailyPrayerSchedule {
        val nextIndex = items.indexOfFirst { (it.hour * 60 + it.minute) > currentMinutes }
        val effectiveNextIndex = if (nextIndex == -1) 0 else nextIndex
        val nextPrayerItem = items.getOrNull(effectiveNextIndex)?.copy(isNext = true)

        val annotated = items.mapIndexed { idx, item ->
            val itemMin = item.hour * 60 + item.minute
            item.copy(
                isNext = idx == effectiveNextIndex,
                isPassed = if (nextIndex == -1) true else itemMin <= currentMinutes
            )
        }

        val diffSeconds = if (nextPrayerItem != null) {
            val targetSec = (nextPrayerItem.hour * 60 + nextPrayerItem.minute) * 60
            val nowSec = currentMinutes * 60 + currentSeconds
            if (targetSec > nowSec) targetSec - nowSec else (24 * 3600 - nowSec) + targetSec
        } else 0

        val hh = diffSeconds / 3600
        val mm = (diffSeconds % 3600) / 60
        val ss = diffSeconds % 60
        val countdown = String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)

        val locale = when (language) {
            AppLanguage.AR -> Locale("ar")
            AppLanguage.EN -> Locale.ENGLISH
            AppLanguage.FR -> Locale.FRENCH
        }
        val dateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", locale).apply {
            timeZone = cal.timeZone
        }

        val hijri = gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )

        return DailyPrayerSchedule(
            location = location,
            method = method,
            asrMethod = asrMethod,
            gregorianDateFormatted = dateFormat.format(cal.time),
            hijriDate = hijri,
            prayers = annotated,
            nextPrayer = nextPrayerItem,
            countdownText = countdown,
            qiblaBearingDegrees = calculateQiblaBearing(location.latitude, location.longitude),
            distanceToKaabaKm = calculateDistanceToKaabaKm(location.latitude, location.longitude),
            isFromRemoteApi = isFromRemote
        )
    }

    fun gregorianToHijri(year: Int, month: Int, day: Int): HijriDateInfo {
        var m = month
        var y = year
        if (m < 3) {
            y -= 1
            m += 12
        }
        var a = floor(y / 100.0)
        var b = 2 - a + floor(a / 4.0)
        if (y < 1583) b = 0.0
        if (y == 1582) {
            if (m > 10) b = -10.0
            if (m == 10) {
                b = 0.0
                if (day > 4) b = -10.0
            }
        }
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524
        val iyear = 10631.0 / 30.0
        val epochAstro = 1948084.0
        val shift1 = 8.01 / 60.0
        var z = jd - epochAstro
        val cyc = floor(z / 10631.0)
        z -= 10631.0 * cyc
        val j = floor((z - shift1) / iyear)
        val iy = (30 * cyc + j).toInt()
        z -= floor(j * iyear + shift1)
        var im = floor((z + 28.5001) / 29.5).toInt()
        if (im == 13) im = 12
        val id = (z - floor(29.5001 * im - 29)).toInt().coerceIn(1, 30)
        val monthIdx = (im - 1).coerceIn(0, 11)
        return HijriDateInfo(
            day = id,
            monthNumber = monthIdx + 1,
            monthAr = hijriMonthsAr[monthIdx],
            monthEn = hijriMonthsEn[monthIdx],
            monthFr = hijriMonthsFr[monthIdx],
            year = iy
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun hourAngle(latitude: Double, declination: Double, angle: Double): Double {
        val term = (-sinDeg(angle) - sinDeg(latitude) * sinDeg(declination)) /
            (cosDeg(latitude) * cosDeg(declination))
        val clamped = term.coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(clamped))
    }

    private fun asrHourAngle(latitude: Double, declination: Double, shadowFactor: Int): Double {
        val angleRad = atan(1.0 / (shadowFactor + tan(Math.toRadians(abs(latitude - declination)))))
        val angleDeg = Math.toDegrees(angleRad)
        val term = (sinDeg(angleDeg) - sinDeg(latitude) * sinDeg(declination)) /
            (cosDeg(latitude) * cosDeg(declination))
        val clamped = term.coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(clamped))
    }

    private fun sinDeg(deg: Double) = sin(deg * PI / 180.0)
    private fun cosDeg(deg: Double) = cos(deg * PI / 180.0)

    private fun fixAngle(a: Double): Double {
        val res = a % 360.0
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(h: Double): Double {
        val res = h % 24.0
        return if (res < 0) res + 24.0 else res
    }
}
