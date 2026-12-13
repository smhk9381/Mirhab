package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.QuranNoteEntity
import com.example.data.local.QuranTranslationEntity
import com.example.data.local.TranslationEditionEntity
import com.example.data.local.UserPreferences
import com.example.data.model.ArabicFontOption
import com.example.quran.AvailableTranslation
import com.example.quran.JuzEntry
import com.example.quran.QuranAyah
import com.example.quran.QuranCatalogs
import com.example.quran.QuranPlaybackState
import com.example.quran.QuranSearchHit
import com.example.quran.QuranSurah
import com.example.ui.theme.LocalArabicFontFamily

private enum class QuranBrowserTab(val label: String) {
    SURAHS("Surahs"),
    JUZ("Juz (30)"),
    STUDY("Bookmarks & Notes"),
    DOWNLOADS("Translations & Audio")
}

@Composable
fun QuranScreen(
    preferences: UserPreferences,
    surahs: List<QuranSurah>,
    juzList: List<JuzEntry>,
    selectedSurah: QuranSurah?,
    translations: List<QuranTranslationEntity>,
    downloadedEditions: List<TranslationEditionEntity>,
    bookmarks: List<QuranBookmarkEntity>,
    notes: List<QuranNoteEntity>,
    searchResults: List<QuranSearchHit>,
    isSearching: Boolean,
    downloadingEdition: String?,
    audioDownloadProgress: Pair<Int, Int>?,
    playbackState: QuranPlaybackState,
    activeEditionId: String,
    activeReciterId: String,
    isSurahAudioCached: (QuranSurah) -> Boolean,
    onOpenSurah: (Int, Int) -> Unit,
    onCloseSurah: () -> Unit,
    onSearch: (String) -> Unit,
    onToggleBookmark: (QuranSurah, Int, Boolean) -> Unit,
    onSaveNote: (QuranSurah, Int, String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onSelectEdition: (String) -> Unit,
    onDownloadTranslation: (AvailableTranslation) -> Unit,
    onRemoveTranslation: (String) -> Unit,
    onSelectReciter: (String) -> Unit,
    onDownloadSurahAudio: (QuranSurah) -> Unit,
    onPlayAyah: (QuranSurah, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevAyah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSetHifzRange: (Int?, Int?) -> Unit,
    onChangeArabicFont: (ArabicFontOption) -> Unit,
    onChangeFontSizes: (Float, Float) -> Unit,
    onToggleShowTranslation: (Boolean) -> Unit,
    onMarkQuranStudyDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selectedSurah != null) {
        BackHandler { onCloseSurah() }
        QuranSurahReader(
            surah = selectedSurah,
            preferences = preferences,
            translations = translations,
            bookmarks = bookmarks,
            notes = notes,
            playbackState = playbackState,
            activeReciterId = activeReciterId,
            audioDownloadProgress = audioDownloadProgress,
            isAudioCached = isSurahAudioCached(selectedSurah),
            onBack = onCloseSurah,
            onToggleBookmark = { ayahNum, isBm -> onToggleBookmark(selectedSurah, ayahNum, isBm) },
            onSaveNote = { ayahNum, text -> onSaveNote(selectedSurah, ayahNum, text) },
            onPlayAyah = { ayahNum -> onPlayAyah(selectedSurah, ayahNum) },
            onTogglePlayPause = onTogglePlayPause,
            onNextAyah = onNextAyah,
            onPrevAyah = onPrevAyah,
            onCycleRepeat = onCycleRepeat,
            onSetHifzRange = onSetHifzRange,
            onDownloadAudio = { onDownloadSurahAudio(selectedSurah) },
            onSelectReciter = onSelectReciter,
            onChangeArabicFont = onChangeArabicFont,
            onChangeFontSizes = onChangeFontSizes,
            onToggleShowTranslation = onToggleShowTranslation,
            onMarkQuranStudyDone = onMarkQuranStudyDone,
            modifier = modifier
        )
        return
    }

    var currentTab by remember { mutableStateOf(QuranBrowserTab.SURAHS) }
    var searchQuery by remember { mutableStateOf("") }
    val arabicFont = LocalArabicFontFamily.current

    Column(modifier = modifier.fillMaxSize()) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                onSearch(it)
            },
            placeholder = { Text("Search Surahs, Arabic text, or downloaded translation") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search Quran") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        searchQuery = ""
                        onSearch("")
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("quran_search_input")
        )

        if (searchQuery.trim().length >= 2) {
            val matchingSurahs = remember(searchQuery, surahs) {
                surahs.filter {
                    it.englishName.contains(searchQuery, ignoreCase = true) ||
                        it.englishTranslation.contains(searchQuery, ignoreCase = true) ||
                        it.number.toString() == searchQuery.trim()
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isSearching) {
                    item {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
                if (matchingSurahs.isNotEmpty()) {
                    item {
                        Text("Matching Surahs", style = MaterialTheme.typography.labelLarge)
                    }
                    items(matchingSurahs, key = { "s_${it.number}" }) { surah ->
                        SurahIndexRow(surah = surah, onClick = { onOpenSurah(surah.number, 1) })
                    }
                }
                item {
                    Text(
                        "Verse Matches (${searchResults.size})",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                items(searchResults) { hit ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSurah(hit.surahNumber, hit.ayahNumber) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${hit.surahName} • Ayah ${hit.ayahNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = hit.arabicText,
                                fontFamily = arabicFont,
                                style = TextStyle(fontSize = 20.sp, textDirection = TextDirection.Rtl),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (hit.translationText != null) {
                                Text(hit.translationText, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            return
        }

        ScrollableTabRow(
            selectedTabIndex = currentTab.ordinal,
            edgePadding = 12.dp
        ) {
            QuranBrowserTab.entries.forEach { tab ->
                Tab(
                    selected = currentTab == tab,
                    onClick = { currentTab = tab },
                    text = { Text(tab.label) }
                )
            }
        }

        when (currentTab) {
            QuranBrowserTab.SURAHS -> {
                val lastSurah = surahs.firstOrNull { it.number == preferences.lastReadSurah }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (lastSurah != null) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSurah(lastSurah.number, preferences.lastReadAyah) }
                                    .testTag("continue_reading_card"),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Continue Reading",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${lastSurah.number}. ${lastSurah.englishName}",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Ayah ${preferences.lastReadAyah} • ${lastSurah.englishTranslation}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Text(
                                        text = lastSurah.arabicName,
                                        fontFamily = arabicFont,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }

                    if (surahs.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    } else {
                        items(surahs, key = { it.number }) { surah ->
                            SurahIndexRow(
                                surah = surah,
                                onClick = { onOpenSurah(surah.number, 1) }
                            )
                        }
                    }
                }
            }

            QuranBrowserTab.JUZ -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(juzList, key = { it.juzNumber }) { juz ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenSurah(juz.startSurah, juz.startAyah) }
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${juz.juzNumber}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Juz ${juz.juzNumber}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Starts at ${juz.startSurahName} : Ayah ${juz.startAyah}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = juz.firstArabicSnippet,
                                    fontFamily = arabicFont,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(120.dp),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }

            QuranBrowserTab.STUDY -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Bookmarks (${bookmarks.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (bookmarks.isEmpty()) {
                        item {
                            Text(
                                "Tap the bookmark icon on any Ayah while reading to save it here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(bookmarks, key = { "bm_${it.id}" }) { bm ->
                            ListItemCard(
                                title = "${bm.surahName} • Ayah ${bm.ayahNumber}",
                                subtitle = "Bookmarked verse",
                                onClick = { onOpenSurah(bm.surahNumber, bm.ayahNumber) }
                            )
                        }
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        Text("Personal Reflection Notes (${notes.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (notes.isEmpty()) {
                        item {
                            Text(
                                "Tap the note icon on any Ayah to record your tadabbur reflections.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(notes, key = { "nt_${it.id}" }) { note ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenSurah(note.surahNumber, note.ayahNumber) }
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${note.surahName} : ${note.ayahNumber}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(note.noteText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    IconButton(onClick = { onDeleteNote(note.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            QuranBrowserTab.DOWNLOADS -> {
                val downloadedMap = remember(downloadedEditions) {
                    downloadedEditions.associateBy { it.editionId }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "Complete Uthmani Arabic Quran (114 Surahs) is bundled 100% offline. Download extra translations & audio reciters below.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    item {
                        Text("Reciter Voice", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(QuranCatalogs.reciters, key = { it.id }) { reciter ->
                        val selected = reciter.id == activeReciterId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectReciter(reciter.id) }
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(reciter.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(reciter.style, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Active reciter", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text("Offline Translations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(QuranCatalogs.availableTranslations, key = { it.editionId }) { tr ->
                        val downloaded = downloadedMap[tr.editionId]
                        val isDownloading = downloadingEdition == tr.editionId
                        val isActive = activeEditionId == tr.editionId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { if (downloaded != null) onSelectEdition(tr.editionId) }
                                .border(
                                    width = if (isActive && downloaded != null) 2.dp else 1.dp,
                                    color = if (isActive && downloaded != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${tr.name} (${tr.language})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (downloaded != null) {
                                            if (isActive) "Active offline • ${downloaded.verseCount} verses" else "Downloaded • Tap to activate"
                                        } else {
                                            "By ${tr.translator} • Tap icon to download"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isDownloading) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                } else if (downloaded != null) {
                                    IconButton(onClick = { onRemoveTranslation(tr.editionId) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove translation")
                                    }
                                } else {
                                    IconButton(onClick = { onDownloadTranslation(tr) }) {
                                        Icon(Icons.Rounded.CloudDownload, contentDescription = "Download ${tr.name}")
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
private fun SurahIndexRow(
    surah: QuranSurah,
    onClick: () -> Unit
) {
    val arabicFont = LocalArabicFontFamily.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .testTag("surah_row_${surah.number}"),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${surah.number}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text(
                        text = surah.englishName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${surah.englishTranslation} • ${surah.ayahs.size} Ayahs • ${surah.revelationType}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = surah.arabicName,
                fontFamily = arabicFont,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@Composable
private fun QuranSurahReader(
    surah: QuranSurah,
    preferences: UserPreferences,
    translations: List<QuranTranslationEntity>,
    bookmarks: List<QuranBookmarkEntity>,
    notes: List<QuranNoteEntity>,
    playbackState: QuranPlaybackState,
    activeReciterId: String,
    audioDownloadProgress: Pair<Int, Int>?,
    isAudioCached: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: (Int, Boolean) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onPlayAyah: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevAyah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSetHifzRange: (Int?, Int?) -> Unit,
    onDownloadAudio: () -> Unit,
    onSelectReciter: (String) -> Unit,
    onChangeArabicFont: (ArabicFontOption) -> Unit,
    onChangeFontSizes: (Float, Float) -> Unit,
    onToggleShowTranslation: (Boolean) -> Unit,
    onMarkQuranStudyDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val arabicFont = LocalArabicFontFamily.current
    val listState = rememberLazyListState()
    val translationMap = remember(translations) { translations.associateBy { it.ayahNumber } }
    val bookmarkSet = remember(bookmarks, surah.number) {
        bookmarks.filter { it.surahNumber == surah.number }.map { it.ayahNumber }.toSet()
    }
    val notesMap = remember(notes, surah.number) {
        notes.filter { it.surahNumber == surah.number }.associateBy { it.ayahNumber }
    }

    var editingNoteAyah by remember { mutableStateOf<QuranAyah?>(null) }
    var showReaderSettings by remember { mutableStateOf(false) }
    var showHifzDialog by remember { mutableStateOf(false) }

    LaunchedEffect(playbackState.currentAyahNumber, playbackState.surahNumber) {
        if (playbackState.isPlaying && playbackState.surahNumber == surah.number) {
            val idx = playbackState.currentAyahNumber.coerceIn(1, surah.ayahs.size)
            listState.animateScrollToItem(idx)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Reader Top Bar
        Surface(tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quran_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Surahs")
                    }
                    Column {
                        Text(
                            text = "${surah.number}. ${surah.englishName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${surah.ayahs.size} Ayahs • ${surah.revelationType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = onMarkQuranStudyDone,
                        label = { Text("Log Study") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    IconButton(onClick = { showReaderSettings = true }) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Reader typography & audio settings")
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Surah Header & Bismillah
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = surah.arabicName,
                            fontFamily = arabicFont,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${surah.englishName} — ${surah.englishTranslation}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (surah.number != 1 && surah.number != 9) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                fontFamily = arabicFont,
                                fontSize = (preferences.arabicFontSizeSp * 0.92f).sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = { showHifzDialog = true }) {
                                Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hifz Loop")
                            }
                            if (audioDownloadProgress != null) {
                                Text(
                                    "Caching ${audioDownloadProgress.first}/${audioDownloadProgress.second}...",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            } else {
                                OutlinedButton(onClick = onDownloadAudio) {
                                    Icon(
                                        if (isAudioCached) Icons.Rounded.CloudDone else Icons.Rounded.CloudDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isAudioCached) "Audio Cached" else "Cache Audio")
                                }
                            }
                        }
                    }
                }
            }

            items(surah.ayahs, key = { it.numberInSurah }) { ayah ->
                val isPlayingThis = playbackState.isPlaying &&
                    playbackState.surahNumber == surah.number &&
                    playbackState.currentAyahNumber == ayah.numberInSurah
                val isBookmarked = bookmarkSet.contains(ayah.numberInSurah)
                val note = notesMap[ayah.numberInSurah]
                val trans = translationMap[ayah.numberInSurah]?.text

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isPlayingThis) 2.dp else 1.dp,
                            color = if (isPlayingThis) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isPlayingThis) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top metadata & actions row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${ayah.numberInSurah}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "Juz ${ayah.juz} • Page ${ayah.page}" + if (ayah.hasSajda) " • Sajdah ۩" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = { onPlayAyah(ayah.numberInSurah) }) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play Ayah ${ayah.numberInSurah}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onToggleBookmark(ayah.numberInSurah, isBookmarked) }) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark Ayah ${ayah.numberInSurah}",
                                        tint = if (isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { editingNoteAyah = ayah }) {
                                    Icon(
                                        imageVector = Icons.Rounded.EditNote,
                                        contentDescription = "Add Note for Ayah ${ayah.numberInSurah}",
                                        tint = if (note != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Arabic Verse
                        Text(
                            text = ayah.arabicText,
                            fontFamily = arabicFont,
                            style = TextStyle(
                                fontSize = preferences.arabicFontSizeSp.sp,
                                lineHeight = (preferences.arabicFontSizeSp * 1.75f).sp,
                                textDirection = TextDirection.Rtl
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Translation if enabled and downloaded
                        if (preferences.showTranslationInReader) {
                            if (trans != null) {
                                Text(
                                    text = trans,
                                    style = TextStyle(
                                        fontSize = preferences.translationFontSizeSp.sp,
                                        lineHeight = (preferences.translationFontSizeSp * 1.45f).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else if (ayah.numberInSurah == 1) {
                                Text(
                                    text = "Tip: Download an English/Urdu/French translation in the Downloads tab to read verses side-by-side offline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }

                        if (note != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = "Note: ${note.noteText}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Audio Player Bar
        Surface(
            tonalElevation = 4.dp,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (playbackState.errorMessage != null) {
                    Text(
                        text = playbackState.errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (playbackState.surahNumber == surah.number) {
                                "${surah.englishName} • Ayah ${playbackState.currentAyahNumber}"
                            } else {
                                "Play ${surah.englishName}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val reciterName = QuranCatalogs.reciters.firstOrNull { it.id == activeReciterId }?.name ?: "Alafasy"
                        Text(
                            text = reciterName + if (playbackState.loopStartAyah != null) {
                                " • Loop ${playbackState.loopStartAyah}-${playbackState.loopEndAyah}"
                            } else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onCycleRepeat) {
                            Text("${playbackState.repeatPerAyah}x")
                        }
                        IconButton(onClick = onPrevAyah) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous Ayah")
                        }
                        IconButton(
                            onClick = {
                                if (playbackState.surahNumber != surah.number && !playbackState.isPlaying) {
                                    onPlayAyah(1)
                                } else {
                                    onTogglePlayPause()
                                }
                            }
                        ) {
                            if (playbackState.isBuffering) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or Pause",
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        IconButton(onClick = onNextAyah) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next Ayah")
                        }
                    }
                }
            }
        }
    }

    if (editingNoteAyah != null) {
        val targetAyah = editingNoteAyah!!
        var noteInput by remember(targetAyah) {
            mutableStateOf(notesMap[targetAyah.numberInSurah]?.noteText ?: "")
        }
        AlertDialog(
            onDismissRequest = { editingNoteAyah = null },
            title = { Text("Reflection Note • ${surah.englishName} ${targetAyah.numberInSurah}") },
            text = {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Your reflection or tafsir note") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNote(targetAyah.numberInSurah, noteInput)
                    editingNoteAyah = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteAyah = null }) { Text("Cancel") }
            }
        )
    }

    if (showReaderSettings) {
        AlertDialog(
            onDismissRequest = { showReaderSettings = false },
            title = { Text("Reader Typography & Display") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Arabic Script Font", style = MaterialTheme.typography.labelLarge)
                    ArabicFontOption.entries.forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onChangeArabicFont(opt) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(opt.label, style = MaterialTheme.typography.bodyMedium)
                            FilterChip(
                                selected = preferences.arabicFont == opt.name,
                                onClick = { onChangeArabicFont(opt) },
                                label = { Text(if (preferences.arabicFont == opt.name) "Active" else "Use") }
                            )
                        }
                    }
                    Text("Arabic Size: ${preferences.arabicFontSizeSp.toInt()}sp")
                    Slider(
                        value = preferences.arabicFontSizeSp,
                        onValueChange = { onChangeFontSizes(it, preferences.translationFontSizeSp) },
                        valueRange = 20f..42f
                    )
                    Text("Translation Size: ${preferences.translationFontSizeSp.toInt()}sp")
                    Slider(
                        value = preferences.translationFontSizeSp,
                        onValueChange = { onChangeFontSizes(preferences.arabicFontSizeSp, it) },
                        valueRange = 12f..22f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Translation")
                        Switch(
                            checked = preferences.showTranslationInReader,
                            onCheckedChange = onToggleShowTranslation
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReaderSettings = false }) { Text("Done") }
            }
        )
    }

    if (showHifzDialog) {
        var startStr by remember { mutableStateOf((playbackState.loopStartAyah ?: 1).toString()) }
        var endStr by remember { mutableStateOf((playbackState.loopEndAyah ?: minOf(5, surah.ayahs.size)).toString()) }
        AlertDialog(
            onDismissRequest = { showHifzDialog = false },
            title = { Text("Hifz Memorization Range Loop") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Loop playback between two Ayahs in ${surah.englishName} (1–${surah.ayahs.size}).")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = startStr,
                            onValueChange = { startStr = it.filter(Char::isDigit) },
                            label = { Text("From Ayah") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endStr,
                            onValueChange = { endStr = it.filter(Char::isDigit) },
                            label = { Text("To Ayah") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val s = (startStr.toIntOrNull() ?: 1).coerceIn(1, surah.ayahs.size)
                    val e = (endStr.toIntOrNull() ?: s).coerceIn(s, surah.ayahs.size)
                    onSetHifzRange(s, e)
                    onPlayAyah(s)
                    showHifzDialog = false
                }) { Text("Start Loop") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onSetHifzRange(null, null)
                    showHifzDialog = false
                }) { Text("Clear Loop") }
            }
        )
    }
}

@Composable
private fun ListItemCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
