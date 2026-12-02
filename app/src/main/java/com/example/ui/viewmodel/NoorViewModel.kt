package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Geocoder
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.QuranAudioPlayer
import com.example.data.calculation.PrayerTimeCalculator
import com.example.data.local.BookmarkEntity
import com.example.data.local.CityDirectory
import com.example.data.local.PreloadedAdhkarData
import com.example.data.local.PreloadedQuranCatalog
import com.example.data.local.RamadanDayEntity
import com.example.data.local.TasbihCounterEntity
import com.example.data.repository.NoorRepository
import com.example.model.AdhkarCategory
import com.example.model.AppLanguage
import com.example.model.AsrMethod
import com.example.model.AudioPlaybackState
import com.example.model.Ayah
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DailyPrayerSchedule
import com.example.model.DefaultMakkahCity
import com.example.model.DefaultReciters
import com.example.model.DhikrItem
import com.example.model.QuranReadingMode
import com.example.model.Reciter
import com.example.model.SurahSummary
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

enum class QuranBrowseTab { SURAH, JUZ, PAGE, BOOKMARKS }

sealed interface SurahReaderState {
    data object Closed : SurahReaderState
    data class Loading(val surah: SurahSummary) : SurahReaderState
    data class Ready(
        val surah: SurahSummary,
        val ayahs: List<Ayah>,
        val isPartialOfflineFallback: Boolean,
        val highlightAyah: Int? = null
    ) : SurahReaderState
}

data class QuranUiState(
    val browseTab: QuranBrowseTab = QuranBrowseTab.SURAH,
    val searchQuery: String = "",
    val readerState: SurahReaderState = SurahReaderState.Closed,
    val selectedAyahForTafsir: Ayah? = null
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NoorRepository(application)
    private val audioPlayer = QuranAudioPlayer()

    val preferences: StateFlow<UserPreferences> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihCounters: StateFlow<List<TasbihCounterEntity>> = repository.tasbihCountersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adhkarProgress: StateFlow<Map<String, Int>> = repository.observeTodayAdhkarProgress()
        .map { list -> list.associate { it.dhikrId to it.currentCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val todayRamadanDay: StateFlow<RamadanDayEntity> = repository.observeTodayRamadanDay()
        .map { it ?: RamadanDayEntity(dateKey = repository.todayDateKey()) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            RamadanDayEntity(dateKey = repository.todayDateKey())
        )

    val allRamadanDays: StateFlow<List<RamadanDayEntity>> = repository.allRamadanDaysFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    private val _prayerSchedule = MutableStateFlow(
        PrayerTimeCalculator.computeDailySchedule(
            DefaultMakkahCity,
            CalculationMethod.UMM_AL_QURA,
            AsrMethod.SHAFII,
            AppLanguage.AR
        )
    )
    val prayerSchedule: StateFlow<DailyPrayerSchedule> = _prayerSchedule.asStateFlow()

    private val _isFetchingPrayer = MutableStateFlow(false)
    val isFetchingPrayer: StateFlow<Boolean> = _isFetchingPrayer.asStateFlow()

    private val _quranUiState = MutableStateFlow(QuranUiState())
    val quranUiState: StateFlow<QuranUiState> = _quranUiState.asStateFlow()

    private val _compassHeading = MutableStateFlow(0f)
    val compassHeading: StateFlow<Float> = _compassHeading.asStateFlow()

    private val _compassAvailable = MutableStateFlow(true)
    val compassAvailable: StateFlow<Boolean> = _compassAvailable.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _selectedAdhkarCategory = MutableStateFlow(AdhkarCategory.MORNING)
    val selectedAdhkarCategory: StateFlow<AdhkarCategory> = _selectedAdhkarCategory.asStateFlow()

    private val _selectedTasbihId = MutableStateFlow("subhanallah")
    val selectedTasbihId: StateFlow<String> = _selectedTasbihId.asStateFlow()

    private var sensorManager: SensorManager? = null
    private var sensorListener: SensorEventListener? = null

    init {
        viewModelScope.launch {
            repository.ensureDefaultsInitialized()
        }

        viewModelScope.launch {
            preferences.collectLatest { prefs ->
                audioPlayer.selectReciterById(prefs.selectedReciterId)
                audioPlayer.setPlaybackSpeed(prefs.playbackSpeed)
                refreshPrayerSchedule(prefs, allowRemote = true)
            }
        }

        // Live 1-second countdown ticker
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val prefs = preferences.value
                val current = _prayerSchedule.value
                val tz = runCatching { TimeZone.getTimeZone(prefs.location.timeZoneId) }
                    .getOrDefault(TimeZone.getDefault())
                val cal = java.util.Calendar.getInstance(tz)
                val currentMin = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
                val currentSec = cal.get(java.util.Calendar.SECOND)
                _prayerSchedule.value = PrayerTimeCalculator.enrichWithCountdownAndDates(
                    items = current.prayers,
                    location = prefs.location,
                    method = prefs.calculationMethod,
                    asrMethod = prefs.asrMethod,
                    language = prefs.language,
                    currentMinutes = currentMin,
                    currentSeconds = currentSec,
                    cal = cal,
                    isFromRemote = current.isFromRemoteApi
                )
            }
        }
    }

    private suspend fun refreshPrayerSchedule(prefs: UserPreferences, allowRemote: Boolean) {
        _isFetchingPrayer.value = true
        val offline = PrayerTimeCalculator.computeDailySchedule(
            prefs.location,
            prefs.calculationMethod,
            prefs.asrMethod,
            prefs.language
        )
        _prayerSchedule.value = offline
        if (allowRemote) {
            val remote = repository.fetchPrayerSchedule(
                prefs.location,
                prefs.calculationMethod,
                prefs.asrMethod,
                prefs.language,
                allowRemote = true
            )
            _prayerSchedule.value = remote
        }
        _isFetchingPrayer.value = false
    }

    fun startCompass() {
        if (sensorListener != null) return
        val sm = getApplication<Application>().getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        sensorManager = sm
        val rotSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accelSensor == null || magSensor == null)) {
            _compassAvailable.value = false
            return
        }
        _compassAvailable.value = true

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        smoothHeading(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (rotSensor == null && hasGravity && hasMag) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        smoothHeading(deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }
        sensorListener = listener
    }

    private fun smoothHeading(target: Float) {
        val prev = _compassHeading.value
        var delta = target - prev
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        _compassHeading.value = (prev + delta * 0.2f + 360f) % 360f
    }

    fun stopCompass() {
        sensorListener?.let { sensorManager?.unregisterListener(it) }
        sensorListener = null
    }

    @SuppressLint("MissingPermission")
    fun detectGpsLocation(deniedFallbackMessage: String) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val loc = try {
                lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            } catch (_: SecurityException) {
                null
            }

            if (loc != null) {
                val resolvedCity = withContext(Dispatchers.IO) {
                    val nearest = CityDirectory.nearestCity(loc.latitude, loc.longitude)
                    try {
                        @Suppress("DEPRECATION")
                        val addresses = Geocoder(ctx, Locale.ENGLISH).getFromLocation(loc.latitude, loc.longitude, 1)
                        val addr = addresses?.firstOrNull()
                        val locality = addr?.locality ?: addr?.adminArea
                        val country = addr?.countryName
                        if (!locality.isNullOrBlank() && !country.isNullOrBlank()) {
                            CityLocation(
                                cityAr = locality,
                                cityEn = locality,
                                cityFr = locality,
                                countryAr = country,
                                countryEn = country,
                                countryFr = country,
                                latitude = loc.latitude,
                                longitude = loc.longitude,
                                timeZoneId = TimeZone.getDefault().id,
                                isFromGps = true
                            )
                        } else {
                            nearest.copy(latitude = loc.latitude, longitude = loc.longitude, isFromGps = true)
                        }
                    } catch (_: Exception) {
                        nearest.copy(latitude = loc.latitude, longitude = loc.longitude, isFromGps = true)
                    }
                }
                repository.setLocation(resolvedCity)
            } else {
                _statusBannerMessage.value = deniedFallbackMessage
            }
        }
    }

    fun clearStatusMessage() {
        _statusBannerMessage.value = null
    }

    fun showStatusMessage(msg: String) {
        _statusBannerMessage.value = msg
    }

    // Preferences actions
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { repository.setLanguage(lang) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setQuranTypography(size: Float, lineHeight: Float) = viewModelScope.launch { repository.setQuranTypography(size, lineHeight) }
    fun setShowTashkeel(show: Boolean) = viewModelScope.launch { repository.setShowTashkeel(show) }
    fun setReadingMode(mode: QuranReadingMode) = viewModelScope.launch { repository.setReadingMode(mode) }
    fun setLocation(city: CityLocation) = viewModelScope.launch { repository.setLocation(city) }
    fun setCalculationMethod(method: CalculationMethod) = viewModelScope.launch { repository.setCalculationMethod(method) }
    fun setAsrMethod(asr: AsrMethod) = viewModelScope.launch { repository.setAsrMethod(asr) }
    fun setRamadanMode(enabled: Boolean) = viewModelScope.launch { repository.setRamadanMode(enabled) }

    // Quran actions
    fun setQuranBrowseTab(tab: QuranBrowseTab) {
        _quranUiState.update { it.copy(browseTab = tab) }
    }

    fun setQuranSearchQuery(query: String) {
        _quranUiState.update { it.copy(searchQuery = query) }
    }

    fun filteredSurahs(): List<SurahSummary> {
        val q = _quranUiState.value.searchQuery.trim()
        if (q.isEmpty()) return PreloadedQuranCatalog.allSurahs
        val num = q.toIntOrNull()
        return PreloadedQuranCatalog.allSurahs.filter { s ->
            (num != null && s.number == num) ||
                s.nameAr.contains(q, ignoreCase = true) ||
                NoorRepository.stripTashkeel(s.nameAr).contains(NoorRepository.stripTashkeel(q), ignoreCase = true) ||
                s.transliteration.contains(q, ignoreCase = true) ||
                s.nameEn.contains(q, ignoreCase = true) ||
                s.nameFr.contains(q, ignoreCase = true)
        }
    }

    fun matchingVerses(): List<Ayah> =
        repository.searchPreloadedVerses(_quranUiState.value.searchQuery)

    fun openSurah(surahNumber: Int, highlightAyah: Int? = null) {
        val summary = PreloadedQuranCatalog.allSurahs.firstOrNull { it.number == surahNumber }
            ?: PreloadedQuranCatalog.allSurahs.first()
        _quranUiState.update { it.copy(readerState = SurahReaderState.Loading(summary)) }
        viewModelScope.launch {
            val result = repository.loadSurahAyahs(summary.number)
            val targetAyah = highlightAyah ?: result.ayahs.firstOrNull()?.numberInSurah ?: 1
            val targetPage = result.ayahs.firstOrNull { it.numberInSurah == targetAyah }?.page ?: summary.startPage
            repository.updateLastRead(summary.number, targetAyah, targetPage)
            _quranUiState.update {
                it.copy(
                    readerState = SurahReaderState.Ready(
                        surah = summary,
                        ayahs = result.ayahs,
                        isPartialOfflineFallback = result.isPartialOfflineFallback,
                        highlightAyah = highlightAyah
                    )
                )
            }
        }
    }

    fun openByPage(page: Int) {
        val surah = PreloadedQuranCatalog.allSurahs.lastOrNull { it.startPage <= page }
            ?: PreloadedQuranCatalog.allSurahs.first()
        openSurah(surah.number)
    }

    fun closeSurahReader() {
        _quranUiState.update { it.copy(readerState = SurahReaderState.Closed, selectedAyahForTafsir = null) }
    }

    fun selectAyahForTafsir(ayah: Ayah?) {
        _quranUiState.update { it.copy(selectedAyahForTafsir = ayah) }
    }

    fun toggleBookmark(ayah: Ayah, savedMsg: String, removedMsg: String) {
        viewModelScope.launch {
            val added = repository.toggleBookmark(ayah)
            _statusBannerMessage.value = if (added) savedMsg else removedMsg
        }
    }

    fun updateLastReadAyah(ayah: Ayah) {
        viewModelScope.launch {
            repository.updateLastRead(ayah.surahNumber, ayah.numberInSurah, ayah.page)
        }
    }

    // Audio controls
    fun toggleAudioPlayPause() {
        val reader = _quranUiState.value.readerState
        if (reader is SurahReaderState.Ready) {
            audioPlayer.togglePlayPause(reader.ayahs, reader.surah.number)
        }
    }

    fun playAyahAudio(ayah: Ayah) {
        val reader = _quranUiState.value.readerState
        if (reader is SurahReaderState.Ready) {
            audioPlayer.playAyah(ayah.surahNumber, ayah.numberInSurah, reader.ayahs)
        }
    }

    fun selectReciter(reciter: Reciter) {
        viewModelScope.launch { repository.setReciter(reciter.id) }
        audioPlayer.setReciter(reciter)
    }

    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch { repository.setPlaybackSpeed(speed) }
        audioPlayer.setPlaybackSpeed(speed)
    }

    fun configureHifzRepeat(enabled: Boolean, startAyah: Int, endAyah: Int, loops: Int) {
        audioPlayer.configureRepeat(enabled, startAyah, endAyah, loops)
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    // Adhkar & Tasbih
    fun selectAdhkarCategory(cat: AdhkarCategory) {
        _selectedAdhkarCategory.value = cat
    }

    fun incrementAdhkar(item: DhikrItem) {
        viewModelScope.launch { repository.incrementAdhkar(item) }
    }

    fun resetAdhkar(dhikrId: String) {
        viewModelScope.launch { repository.resetAdhkar(dhikrId) }
    }

    fun selectTasbih(id: String) {
        _selectedTasbihId.value = id
    }

    fun incrementActiveTasbih(id: String) {
        viewModelScope.launch { repository.incrementTasbih(id) }
    }

    fun resetTasbihSession(id: String) {
        viewModelScope.launch { repository.resetTasbihSession(id) }
    }

    fun addCustomTasbih(phrase: String, target: Int) {
        viewModelScope.launch { repository.addCustomTasbih(phrase, target) }
    }

    fun deleteCustomTasbih(id: String) {
        viewModelScope.launch { repository.deleteCustomTasbih(id) }
    }

    // Ramadan actions
    fun toggleFastingToday() = viewModelScope.launch {
        repository.updateTodayRamadan { it.copy(isFasting = !it.isFasting) }
    }

    fun updateTarawihRakaat(delta: Int) = viewModelScope.launch {
        repository.updateTodayRamadan { it.copy(tarawihRakaat = (it.tarawihRakaat + delta).coerceIn(0, 36)) }
    }

    fun toggleQiyamDone() = viewModelScope.launch {
        repository.updateTodayRamadan { it.copy(qiyamDone = !it.qiyamDone) }
    }

    fun toggleRamadanDeed(deedIndex: Int) = viewModelScope.launch {
        repository.updateTodayRamadan { day ->
            when (deedIndex) {
                0 -> day.copy(sadaqahGiven = !day.sadaqahGiven)
                1 -> day.copy(deedCharity = !day.deedCharity)
                2 -> day.copy(deedDuaParents = !day.deedDuaParents)
                3 -> day.copy(deedSmileKindness = !day.deedSmileKindness)
                else -> day.copy(deedSunnahPrayers = !day.deedSunnahPrayers)
            }
        }
    }

    fun toggleKhatmahJuz(juz: Int) = viewModelScope.launch {
        repository.toggleKhatmahJuz(juz)
    }

    fun exportBackupJson(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportBackupJson()
            onResult(json)
        }
    }

    fun resetAllData(confirmationMsg: String) {
        viewModelScope.launch {
            audioPlayer.stop()
            repository.resetAllData()
            _statusBannerMessage.value = confirmationMsg
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopCompass()
        audioPlayer.stop()
    }
}
