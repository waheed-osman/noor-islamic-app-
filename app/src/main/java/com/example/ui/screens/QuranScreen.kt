package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookmarkEntity
import com.example.data.local.PreloadedQuranCatalog
import com.example.data.repository.NoorRepository
import com.example.i18n.LocalAppStrings
import com.example.model.AudioPlaybackState
import com.example.model.Ayah
import com.example.model.DefaultReciters
import com.example.model.QuranReadingMode
import com.example.model.Reciter
import com.example.model.RevelationType
import com.example.model.SurahSummary
import com.example.model.UserPreferences
import com.example.ui.components.IslamicGeometricDivider
import com.example.ui.components.ShimmerLoadingCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.viewmodel.QuranBrowseTab
import com.example.ui.viewmodel.QuranUiState
import com.example.ui.viewmodel.SurahReaderState

@Composable
fun QuranScreen(
    preferences: UserPreferences,
    uiState: QuranUiState,
    audioState: AudioPlaybackState,
    bookmarks: List<BookmarkEntity>,
    filteredSurahs: List<SurahSummary>,
    matchingVerses: List<Ayah>,
    onSelectTab: (QuranBrowseTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenSurah: (Int, Int?) -> Unit,
    onOpenPage: (Int) -> Unit,
    onCloseReader: () -> Unit,
    onSelectReadingMode: (QuranReadingMode) -> Unit,
    onToggleTashkeel: (Boolean) -> Unit,
    onToggleBookmark: (Ayah) -> Unit,
    onSelectTafsirAyah: (Ayah?) -> Unit,
    onPlayAyah: (Ayah) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSelectReciter: (Reciter) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onConfigureRepeat: (Boolean, Int, Int, Int) -> Unit,
    onAyahRead: (Ayah) -> Unit,
    modifier: Modifier = Modifier
) {
    when (val reader = uiState.readerState) {
        is SurahReaderState.Closed -> {
            QuranBrowseView(
                preferences = preferences,
                uiState = uiState,
                bookmarks = bookmarks,
                filteredSurahs = filteredSurahs,
                matchingVerses = matchingVerses,
                onSelectTab = onSelectTab,
                onSearchChange = onSearchChange,
                onOpenSurah = onOpenSurah,
                onOpenPage = onOpenPage,
                modifier = modifier
            )
        }
        is SurahReaderState.Loading -> {
            BackHandler { onCloseReader() }
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCloseReader) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            text = reader.surah.localizedName(preferences.language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    repeat(4) { ShimmerLoadingCard(heightDp = 110) }
                }
            }
        }
        is SurahReaderState.Ready -> {
            BackHandler { onCloseReader() }
            SurahReaderView(
                preferences = preferences,
                surah = reader.surah,
                ayahs = reader.ayahs,
                isPartialOfflineFallback = reader.isPartialOfflineFallback,
                highlightAyah = reader.highlightAyah,
                selectedTafsirAyah = uiState.selectedAyahForTafsir,
                audioState = audioState,
                bookmarks = bookmarks,
                onBack = onCloseReader,
                onSelectReadingMode = onSelectReadingMode,
                onToggleTashkeel = onToggleTashkeel,
                onToggleBookmark = onToggleBookmark,
                onSelectTafsirAyah = onSelectTafsirAyah,
                onPlayAyah = onPlayAyah,
                onTogglePlayPause = onTogglePlayPause,
                onSelectReciter = onSelectReciter,
                onSelectSpeed = onSelectSpeed,
                onConfigureRepeat = onConfigureRepeat,
                onAyahRead = onAyahRead,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun QuranBrowseView(
    preferences: UserPreferences,
    uiState: QuranUiState,
    bookmarks: List<BookmarkEntity>,
    filteredSurahs: List<SurahSummary>,
    matchingVerses: List<Ayah>,
    onSelectTab: (QuranBrowseTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenSurah: (Int, Int?) -> Unit,
    onOpenPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val noorColors = LocalNoorColors.current
    val lang = preferences.language

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(strings.searchQuranHint) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input")
            )

            TabRow(
                selectedTabIndex = uiState.browseTab.ordinal,
                containerColor = Color.Transparent
            ) {
                QuranBrowseTab.entries.forEach { tab ->
                    val label = when (tab) {
                        QuranBrowseTab.SURAH -> strings.tabSurah
                        QuranBrowseTab.JUZ -> strings.tabJuz
                        QuranBrowseTab.PAGE -> strings.tabPage
                        QuranBrowseTab.BOOKMARKS -> strings.tabBookmarks
                    }
                    Tab(
                        selected = uiState.browseTab == tab,
                        onClick = { onSelectTab(tab) },
                        text = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("quran_tab_${tab.name.lowercase()}")
                    )
                }
            }

            if (uiState.searchQuery.isNotBlank() && matchingVerses.isNotEmpty()) {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredSurahs, key = { "s_${it.number}" }) { surah ->
                        SurahRowCard(surah, preferences) { onOpenSurah(surah.number, null) }
                    }
                    items(matchingVerses, key = { "v_${it.surahNumber}_${it.numberInSurah}" }) { ayah ->
                        val s = PreloadedQuranCatalog.allSurahs.firstOrNull { it.number == ayah.surahNumber }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, noorColors.goldAccent.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSurah(ayah.surahNumber, ayah.numberInSurah) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${s?.localizedName(lang) ?: ""} • ${ayah.numberInSurah}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = ayah.textAr,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 32.sp
                                )
                                if (lang != com.example.model.AppLanguage.AR) {
                                    Text(
                                        text = ayah.translation(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                when (uiState.browseTab) {
                    QuranBrowseTab.SURAH -> {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredSurahs, key = { it.number }) { surah ->
                                SurahRowCard(surah, preferences) {
                                    onOpenSurah(surah.number, null)
                                }
                            }
                        }
                    }
                    QuranBrowseTab.JUZ -> {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(PreloadedQuranCatalog.allJuz, key = { it.number }) { juz ->
                                val startSurah = PreloadedQuranCatalog.allSurahs.firstOrNull { it.number == juz.startSurah }
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenSurah(juz.startSurah, juz.startAyah) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${juz.number}",
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = "${strings.juzLabel} ${juz.number} — ${juz.nameAr}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "${startSurah?.localizedName(lang) ?: ""} • ${strings.pageLabel} ${juz.startPage}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = noorColors.goldAccent)
                                    }
                                }
                            }
                        }
                    }
                    QuranBrowseTab.PAGE -> {
                        val pages = remember { (1..604).toList() }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 76.dp),
                            contentPadding = PaddingValues(bottom = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(pages) { page ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (page == preferences.lastReadPage) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .clickable { onOpenPage(page) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$page",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                    QuranBrowseTab.BOOKMARKS -> {
                        if (bookmarks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = noorColors.goldAccent,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(strings.noBookmarksTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        strings.noBookmarksSub,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(bookmarks, key = { it.id }) { bm ->
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenSurah(bm.surahNumber, bm.ayahNumber) }
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${if (lang == com.example.model.AppLanguage.AR) bm.surahNameAr else bm.surahNameEn} • ${bm.ayahNumber}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = noorColors.goldAccent)
                                            }
                                            Text(
                                                text = bm.ayahTextPreview,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 20.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahSummary,
    preferences: UserPreferences,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val noorColors = LocalNoorColors.current
    val lang = preferences.language

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_card_${surah.number}")
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, noorColors.goldAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${surah.number}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = surah.localizedName(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${if (surah.revelationType == RevelationType.MECCAN) strings.meccan else strings.medinan} • ${surah.ayahCount} ${strings.ayahsLabel} • ${strings.pageLabel} ${surah.startPage}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = surah.nameAr,
                fontFamily = AmiriFontFamily,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SurahReaderView(
    preferences: UserPreferences,
    surah: SurahSummary,
    ayahs: List<Ayah>,
    isPartialOfflineFallback: Boolean,
    highlightAyah: Int?,
    selectedTafsirAyah: Ayah?,
    audioState: AudioPlaybackState,
    bookmarks: List<BookmarkEntity>,
    onBack: () -> Unit,
    onSelectReadingMode: (QuranReadingMode) -> Unit,
    onToggleTashkeel: (Boolean) -> Unit,
    onToggleBookmark: (Ayah) -> Unit,
    onSelectTafsirAyah: (Ayah?) -> Unit,
    onPlayAyah: (Ayah) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSelectReciter: (Reciter) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onConfigureRepeat: (Boolean, Int, Int, Int) -> Unit,
    onAyahRead: (Ayah) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val noorColors = LocalNoorColors.current
    val lang = preferences.language
    val listState = rememberLazyListState()

    var showReciterSheet by remember { mutableStateOf(false) }
    var showRepeatDialog by remember { mutableStateOf(false) }

    LaunchedEffect(highlightAyah, ayahs) {
        if (highlightAyah != null) {
            val idx = ayahs.indexOfFirst { it.numberInSurah == highlightAyah }
            if (idx >= 0) {
                listState.scrollToItem(idx + 1)
            }
        }
    }

    val bookmarkIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }

    Column(modifier = modifier.fillMaxSize()) {
        // Reader Header Controls
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("quran_reader_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text(
                                text = surah.localizedName(lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${if (surah.revelationType == RevelationType.MECCAN) strings.meccan else strings.medinan} • ${surah.ayahCount} ${strings.ayahsLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = preferences.readingMode == QuranReadingMode.VERSE_BY_VERSE,
                            onClick = {
                                onSelectReadingMode(
                                    if (preferences.readingMode == QuranReadingMode.VERSE_BY_VERSE) {
                                        QuranReadingMode.MUSHAF
                                    } else {
                                        QuranReadingMode.VERSE_BY_VERSE
                                    }
                                )
                            },
                            label = {
                                Text(
                                    if (preferences.readingMode == QuranReadingMode.VERSE_BY_VERSE) {
                                        strings.verseMode
                                    } else {
                                        strings.mushafMode
                                    }
                                )
                            },
                            modifier = Modifier.testTag("quran_mode_toggle")
                        )
                        FilterChip(
                            selected = preferences.showTashkeel,
                            onClick = { onToggleTashkeel(!preferences.showTashkeel) },
                            label = { Text(strings.tashkeelLabel) },
                            modifier = Modifier.testTag("quran_tashkeel_toggle")
                        )
                    }
                }
            }
        }

        // Main Reading Area (constrained width for comfortable ~68ch reading)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Surah Ornate Header
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, noorColors.goldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "سورة ${surah.nameAr}",
                                fontFamily = AmiriFontFamily,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IslamicGeometricDivider()
                            if (surah.number != 1 && surah.number != 9) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (isPartialOfflineFallback) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = strings.offlinePartialNotice,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                if (preferences.readingMode == QuranReadingMode.MUSHAF) {
                    // Continuous Mushaf Paragraph View (always RTL for authentic Arabic Mushaf flow)
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, noorColors.goldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                val annotated = buildAnnotatedString {
                                    ayahs.forEach { ayah ->
                                        val isPlayingThis = audioState.isPlaying &&
                                            audioState.currentSurahNumber == ayah.surahNumber &&
                                            audioState.currentAyahInSurah == ayah.numberInSurah
                                        val displayAr = if (preferences.showTashkeel) {
                                            ayah.textAr
                                        } else {
                                            NoorRepository.stripTashkeel(ayah.textAr)
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = if (isPlayingThis) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                fontWeight = if (isPlayingThis) FontWeight.Bold else FontWeight.Normal
                                            )
                                        ) {
                                            append(displayAr)
                                        }
                                        withStyle(SpanStyle(color = noorColors.goldAccent)) {
                                            append(" ﴿${ayah.numberInSurah}﴾ ")
                                        }
                                    }
                                }
                                Text(
                                    text = annotated,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = preferences.quranFontSizeSp.sp,
                                    lineHeight = (preferences.quranFontSizeSp * preferences.quranLineHeightMultiplier).sp,
                                    textAlign = TextAlign.Justify,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Verse-by-Verse Mode
                    items(ayahs, key = { "${it.surahNumber}:${it.numberInSurah}" }) { ayah ->
                        val isBookmarked = bookmarkIds.contains("${ayah.surahNumber}:${ayah.numberInSurah}")
                        val isPlayingThis = audioState.isPlaying &&
                            audioState.currentSurahNumber == ayah.surahNumber &&
                            audioState.currentAyahInSurah == ayah.numberInSurah
                        val displayAr = if (preferences.showTashkeel) {
                            ayah.textAr
                        } else {
                            NoorRepository.stripTashkeel(ayah.textAr)
                        }

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isPlayingThis) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isPlayingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAyahRead(ayah) }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${ayah.numberInSurah}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        IconButton(onClick = { onPlayAyah(ayah) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.PlayCircleOutline,
                                                contentDescription = strings.playAudio,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { onSelectTafsirAyah(ayah) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = strings.tafsirAndTranslation,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onToggleBookmark(ayah) }) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = "Bookmark",
                                                tint = if (isBookmarked) noorColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = "$displayAr ﴿${ayah.numberInSurah}﴾",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = preferences.quranFontSizeSp.sp,
                                        lineHeight = (preferences.quranFontSizeSp * preferences.quranLineHeightMultiplier).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (lang != com.example.model.AppLanguage.AR) {
                                    Text(
                                        text = ayah.translation(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Audio Companion Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 3.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (audioState.isBuffering) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("quran_audio_play_btn")
                                .clickable { onTogglePlayPause() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (audioState.isPlaying) strings.pauseAudio else strings.playAudio,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.clickable { showReciterSheet = true }) {
                            Text(
                                text = audioState.reciter.localizedName(lang),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = if (audioState.errorMessage != null) {
                                    audioState.errorMessage
                                } else {
                                    "${surah.localizedName(lang)} • ${audioState.currentAyahInSurah}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (audioState.errorMessage != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { showReciterSheet = true },
                            modifier = Modifier.testTag("quran_reciter_btn")
                        ) {
                            Icon(Icons.Outlined.RecordVoiceOver, contentDescription = strings.reciterLabel, modifier = Modifier.size(18.dp))
                        }
                        TextButton(
                            onClick = {
                                val nextSpeed = when (audioState.playbackSpeed) {
                                    0.75f -> 1.0f
                                    1.0f -> 1.25f
                                    1.25f -> 1.5f
                                    else -> 0.75f
                                }
                                onSelectSpeed(nextSpeed)
                            },
                            modifier = Modifier.testTag("quran_speed_btn")
                        ) {
                            Icon(Icons.Outlined.Speed, contentDescription = strings.speedLabel, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${audioState.playbackSpeed}x", style = MaterialTheme.typography.labelMedium)
                        }
                        IconButton(
                            onClick = { showRepeatDialog = true },
                            modifier = Modifier.testTag("quran_hifz_repeat_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Repeat,
                                contentDescription = strings.hifzRepeatTitle,
                                tint = if (audioState.repeatEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // Tafsir & Translation Drawer
    if (selectedTafsirAyah != null) {
        ModalBottomSheet(onDismissRequest = { onSelectTafsirAyah(null) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${strings.tafsirAndTranslation} • ${surah.localizedName(lang)} (${selectedTafsirAyah.numberInSurah})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider()
                Text(
                    text = selectedTafsirAyah.textAr,
                    fontFamily = AmiriFontFamily,
                    fontSize = 24.sp,
                    lineHeight = 40.sp
                )
                Text(
                    text = selectedTafsirAyah.tafsirAr,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider()
                Text(
                    text = selectedTafsirAyah.translationEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = selectedTafsirAyah.translationFr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // Reciter Selector Sheet
    if (showReciterSheet) {
        ModalBottomSheet(onDismissRequest = { showReciterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(strings.reciterLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                DefaultReciters.forEach { reciter ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectReciter(reciter)
                                showReciterSheet = false
                            }
                            .padding(vertical = 8.dp)
                    ) {
                        RadioButton(
                            selected = audioState.reciter.id == reciter.id,
                            onClick = {
                                onSelectReciter(reciter)
                                showReciterSheet = false
                            }
                        )
                        Text(reciter.localizedName(lang), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }

    // Hifz Repeat Range Dialog
    if (showRepeatDialog) {
        val maxAyah = ayahs.lastOrNull()?.numberInSurah ?: surah.ayahCount
        var startStr by remember { mutableStateOf("${audioState.repeatStartAyah.coerceIn(1, maxAyah)}") }
        var endStr by remember { mutableStateOf("${audioState.repeatEndAyah.coerceIn(1, maxAyah)}") }
        var loops by remember { mutableIntStateOf(audioState.repeatIterationsRemaining.coerceIn(1, 10)) }

        AlertDialog(
            onDismissRequest = { showRepeatDialog = false },
            title = { Text(strings.hifzRepeatTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startStr,
                            onValueChange = { startStr = it.filter(Char::isDigit) },
                            label = { Text(strings.fromAyah) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endStr,
                            onValueChange = { endStr = it.filter(Char::isDigit) },
                            label = { Text(strings.toAyah) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${strings.repeatCountLabel}: $loops")
                        Row {
                            TextButton(onClick = { if (loops > 1) loops-- }) { Text("-") }
                            TextButton(onClick = { if (loops < 20) loops++ }) { Text("+") }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val s = (startStr.toIntOrNull() ?: 1).coerceIn(1, maxAyah)
                        val e = (endStr.toIntOrNull() ?: maxAyah).coerceIn(s, maxAyah)
                        onConfigureRepeat(true, s, e, loops)
                        showRepeatDialog = false
                    }
                ) {
                    Text(strings.enableRepeat)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onConfigureRepeat(false, 1, maxAyah, 1)
                        showRepeatDialog = false
                    }
                ) {
                    Text(strings.disableRepeat)
                }
            }
        )
    }
}
