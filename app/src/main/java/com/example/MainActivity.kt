package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.i18n.LocalAppStrings
import com.example.model.ThemeMode
import com.example.ui.components.NoorTopControlsBar
import com.example.ui.screens.AdhkarTasbihScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PrayerQiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RamadanScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.NoorTheme
import com.example.ui.viewmodel.NoorViewModel

object NoorRoutes {
    const val HOME = "home_dashboard"
    const val QURAN = "quran_reader"
    const val ADHKAR = "adhkar_tasbih"
    const val PRAYER = "prayer_qibla"
    const val RAMADAN = "ramadan_companion"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NoorViewModel = viewModel()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            NoorTheme(
                themeMode = preferences.themeMode,
                language = preferences.language
            ) {
                NoorAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun NoorAppRoot(viewModel: NoorViewModel) {
    val strings = LocalAppStrings.current
    val noorColors = LocalNoorColors.current

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val prayerSchedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val isFetchingPrayer by viewModel.isFetchingPrayer.collectAsStateWithLifecycle()
    val compassHeading by viewModel.compassHeading.collectAsStateWithLifecycle()
    val compassAvailable by viewModel.compassAvailable.collectAsStateWithLifecycle()
    val quranUiState by viewModel.quranUiState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val tasbihCounters by viewModel.tasbihCounters.collectAsStateWithLifecycle()
    val adhkarProgress by viewModel.adhkarProgress.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedAdhkarCategory.collectAsStateWithLifecycle()
    val selectedTasbihId by viewModel.selectedTasbihId.collectAsStateWithLifecycle()
    val todayRamadanDay by viewModel.todayRamadanDay.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    var showSettings by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NoorRoutes.HOME

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val destinations = buildList {
        add(NavDestination(NoorRoutes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"))
        add(NavDestination(NoorRoutes.QURAN, strings.navQuran, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_quran"))
        add(NavDestination(NoorRoutes.ADHKAR, strings.navAdhkar, Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement, "nav_adhkar"))
        add(NavDestination(NoorRoutes.PRAYER, strings.navPrayer, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_prayer"))
        if (preferences.ramadanModeEnabled) {
            add(NavDestination(NoorRoutes.RAMADAN, strings.navRamadan, Icons.Filled.NightlightRound, Icons.Outlined.NightlightRound, "nav_ramadan"))
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val screenTitle = when (currentRoute) {
        NoorRoutes.QURAN -> strings.quranTitle
        NoorRoutes.ADHKAR -> strings.navAdhkar
        NoorRoutes.PRAYER -> strings.prayerAndQiblaTitle
        NoorRoutes.RAMADAN -> strings.ramadanTitle
        else -> strings.appTitle
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0))
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NoorTopControlsBar(
                        title = screenTitle,
                        language = preferences.language,
                        themeMode = preferences.themeMode,
                        onSelectLanguage = { viewModel.setLanguage(it) },
                        onToggleTheme = {
                            val next = if (noorColors.isDark) ThemeMode.LIGHT else ThemeMode.DARK
                            viewModel.setThemeMode(next)
                        },
                        onOpenSettings = { showSettings = true }
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = NoorRoutes.HOME,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(NoorRoutes.HOME) {
                                HomeDashboardScreen(
                                    preferences = preferences,
                                    schedule = prayerSchedule,
                                    adhkarProgress = adhkarProgress,
                                    onResumeQuran = { surah, ayah ->
                                        viewModel.openSurah(surah, ayah)
                                        navigateTo(NoorRoutes.QURAN)
                                    },
                                    onOpenPrayerQibla = { navigateTo(NoorRoutes.PRAYER) },
                                    onOpenAdhkar = { navigateTo(NoorRoutes.ADHKAR) },
                                    onOpenRamadan = { navigateTo(NoorRoutes.RAMADAN) }
                                )
                            }

                            composable(NoorRoutes.QURAN) {
                                val filteredSurahs = remember(quranUiState.searchQuery) {
                                    viewModel.filteredSurahs()
                                }
                                val matchingVerses = remember(quranUiState.searchQuery) {
                                    viewModel.matchingVerses()
                                }
                                QuranScreen(
                                    preferences = preferences,
                                    uiState = quranUiState,
                                    audioState = audioState,
                                    bookmarks = bookmarks,
                                    filteredSurahs = filteredSurahs,
                                    matchingVerses = matchingVerses,
                                    onSelectTab = viewModel::setQuranBrowseTab,
                                    onSearchChange = viewModel::setQuranSearchQuery,
                                    onOpenSurah = viewModel::openSurah,
                                    onOpenPage = viewModel::openByPage,
                                    onCloseReader = viewModel::closeSurahReader,
                                    onSelectReadingMode = viewModel::setReadingMode,
                                    onToggleTashkeel = viewModel::setShowTashkeel,
                                    onToggleBookmark = { ayah ->
                                        viewModel.toggleBookmark(
                                            ayah,
                                            strings.bookmarkSaved,
                                            strings.bookmarkRemoved
                                        )
                                    },
                                    onSelectTafsirAyah = viewModel::selectAyahForTafsir,
                                    onPlayAyah = viewModel::playAyahAudio,
                                    onTogglePlayPause = viewModel::toggleAudioPlayPause,
                                    onSelectReciter = viewModel::selectReciter,
                                    onSelectSpeed = viewModel::setPlaybackSpeed,
                                    onConfigureRepeat = viewModel::configureHifzRepeat,
                                    onAyahRead = viewModel::updateLastReadAyah
                                )
                            }

                            composable(NoorRoutes.ADHKAR) {
                                AdhkarTasbihScreen(
                                    language = preferences.language,
                                    selectedCategory = selectedCategory,
                                    adhkarProgress = adhkarProgress,
                                    tasbihCounters = tasbihCounters,
                                    selectedTasbihId = selectedTasbihId,
                                    lifetimeTasbihTotal = preferences.lifetimeTasbihCount,
                                    onSelectCategory = viewModel::selectAdhkarCategory,
                                    onIncrementAdhkar = viewModel::incrementAdhkar,
                                    onResetAdhkar = viewModel::resetAdhkar,
                                    onSelectTasbih = viewModel::selectTasbih,
                                    onIncrementTasbih = viewModel::incrementActiveTasbih,
                                    onResetTasbihSession = viewModel::resetTasbihSession,
                                    onAddCustomTasbih = viewModel::addCustomTasbih,
                                    onDeleteCustomTasbih = viewModel::deleteCustomTasbih
                                )
                            }

                            composable(NoorRoutes.PRAYER) {
                                PrayerQiblaScreen(
                                    preferences = preferences,
                                    schedule = prayerSchedule,
                                    isFetching = isFetchingPrayer,
                                    compassHeading = compassHeading,
                                    compassAvailable = compassAvailable,
                                    onStartCompass = viewModel::startCompass,
                                    onStopCompass = viewModel::stopCompass,
                                    onDetectGps = viewModel::detectGpsLocation,
                                    onSelectCity = viewModel::setLocation,
                                    onSelectCalcMethod = viewModel::setCalculationMethod,
                                    onSelectAsrMethod = viewModel::setAsrMethod
                                )
                            }

                            composable(NoorRoutes.RAMADAN) {
                                RamadanScreen(
                                    preferences = preferences,
                                    todayLog = todayRamadanDay,
                                    onToggleFasting = viewModel::toggleFastingToday,
                                    onUpdateTarawih = viewModel::updateTarawihRakaat,
                                    onToggleQiyam = viewModel::toggleQiyamDone,
                                    onToggleDeed = viewModel::toggleRamadanDeed,
                                    onToggleKhatmahJuz = viewModel::toggleKhatmahJuz
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsSheet(
            preferences = preferences,
            onDismiss = { showSettings = false },
            onSelectLanguage = viewModel::setLanguage,
            onSelectTheme = viewModel::setThemeMode,
            onUpdateTypography = viewModel::setQuranTypography,
            onToggleRamadanModule = { enabled ->
                viewModel.setRamadanMode(enabled)
                if (!enabled && currentRoute == NoorRoutes.RAMADAN) {
                    navigateTo(NoorRoutes.HOME)
                }
            },
            onExportData = viewModel::exportBackupJson,
            onResetData = viewModel::resetAllData,
            onShowMessage = viewModel::showStatusMessage
        )
    }
}
