package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MihrabApplication
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.QuranNoteEntity
import com.example.data.local.QuranTranslationEntity
import com.example.data.local.TranslationEditionEntity
import com.example.prayer.PrayerTimeCalculator
import com.example.quran.AvailableTranslation
import com.example.quran.JuzEntry
import com.example.quran.QuranCatalogs
import com.example.quran.QuranPlaybackState
import com.example.quran.QuranSearchHit
import com.example.quran.QuranSurah
import com.example.quran.ReciterProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QuranViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MihrabApplication
    private val quranRepo = app.container.quranRepository
    private val prefsRepo = app.container.preferencesRepository
    private val salahRepo = app.container.salahRepository
    private val audioController = app.container.quranAudioController

    private val _surahs = MutableStateFlow<List<QuranSurah>>(emptyList())
    val surahs: StateFlow<List<QuranSurah>> = _surahs.asStateFlow()

    private val _juzList = MutableStateFlow<List<JuzEntry>>(emptyList())
    val juzList: StateFlow<List<JuzEntry>> = _juzList.asStateFlow()

    private val _selectedSurah = MutableStateFlow<QuranSurah?>(null)
    val selectedSurah: StateFlow<QuranSurah?> = _selectedSurah.asStateFlow()

    private val _activeEditionId = MutableStateFlow("en.sahih")
    val activeEditionId: StateFlow<String> = _activeEditionId.asStateFlow()

    private val _activeReciterId = MutableStateFlow("ar.alafasy")
    val activeReciterId: StateFlow<String> = _activeReciterId.asStateFlow()

    private val _searchResults = MutableStateFlow<List<QuranSearchHit>>(emptyList())
    val searchResults: StateFlow<List<QuranSearchHit>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _downloadingEdition = MutableStateFlow<String?>(null)
    val downloadingEdition: StateFlow<String?> = _downloadingEdition.asStateFlow()

    private val _audioDownloadProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val audioDownloadProgress: StateFlow<Pair<Int, Int>?> = _audioDownloadProgress.asStateFlow()

    private val _quranMessage = MutableStateFlow<String?>(null)
    val quranMessage: StateFlow<String?> = _quranMessage.asStateFlow()

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> = quranRepo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<QuranNoteEntity>> = quranRepo.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedEditions: StateFlow<List<TranslationEditionEntity>> = quranRepo.downloadedEditions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playbackState: StateFlow<QuranPlaybackState> = audioController.state

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentSurahTranslations: StateFlow<List<QuranTranslationEntity>> =
        selectedSurah.flatMapLatest { surah ->
            activeEditionId.flatMapLatest { edition ->
                if (surah == null) {
                    kotlinx.coroutines.flow.flowOf(emptyList())
                } else {
                    quranRepo.observeSurahTranslations(edition, surah.number)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val loaded = quranRepo.getAllSurahs()
            _surahs.value = loaded
            _juzList.value = quranRepo.getJuzIndex()
            val prefs = prefsRepo.getPreferencesOnce()
            _activeEditionId.value = prefs.activeTranslationEdition
            _activeReciterId.value = prefs.activeReciterId
        }
    }

    fun openSurah(surahNumber: Int, ayahNumber: Int = 1) {
        viewModelScope.launch {
            val surah = quranRepo.getSurah(surahNumber)
            _selectedSurah.value = surah
            prefsRepo.setLastReadQuran(surahNumber, ayahNumber)
        }
    }

    fun closeSurah() {
        _selectedSurah.value = null
    }

    fun updateLastReadAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            prefsRepo.setLastReadQuran(surahNumber, ayahNumber)
        }
    }

    fun markQuranStudyCompleted() {
        viewModelScope.launch {
            salahRepo.incrementHabitByCatalogKey(PrayerTimeCalculator.epochDayFor(), "quran_study")
            _quranMessage.value = "Quran study logged for today (+1 Garden bloom if goal met)"
        }
    }

    fun toggleBookmark(surah: QuranSurah, ayahNumber: Int, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            quranRepo.toggleBookmark(surah, ayahNumber, currentlyBookmarked)
        }
    }

    fun saveNote(surah: QuranSurah, ayahNumber: Int, text: String) {
        viewModelScope.launch {
            quranRepo.saveNote(surah, ayahNumber, text)
            _quranMessage.value = "Note saved for ${surah.englishName} $ayahNumber"
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { quranRepo.deleteNote(id) }
    }

    fun search(query: String) {
        viewModelScope.launch {
            if (query.trim().length < 2) {
                _searchResults.value = emptyList()
                return@launch
            }
            _isSearching.value = true
            _searchResults.value = quranRepo.searchQuran(query, _activeEditionId.value)
            _isSearching.value = false
        }
    }

    fun selectEdition(editionId: String) {
        _activeEditionId.value = editionId
        viewModelScope.launch { prefsRepo.setActiveTranslationEdition(editionId) }
    }

    fun selectReciter(reciterId: String) {
        _activeReciterId.value = reciterId
        viewModelScope.launch { prefsRepo.setActiveReciterId(reciterId) }
    }

    fun downloadTranslation(info: AvailableTranslation) {
        viewModelScope.launch {
            _downloadingEdition.value = info.editionId
            quranRepo.downloadTranslation(info).fold(
                onSuccess = { count ->
                    _activeEditionId.value = info.editionId
                    prefsRepo.setActiveTranslationEdition(info.editionId)
                    _quranMessage.value = "Downloaded ${info.name} ($count verses) for offline reading"
                },
                onFailure = { e ->
                    _quranMessage.value = "Download failed: ${e.message ?: "Check internet connection"}"
                }
            )
            _downloadingEdition.value = null
        }
    }

    fun removeTranslation(editionId: String) {
        viewModelScope.launch {
            quranRepo.removeTranslation(editionId)
            _quranMessage.value = "Translation removed"
        }
    }

    fun playAyah(surah: QuranSurah, ayahNumber: Int) {
        audioController.playSurahAyah(surah, ayahNumber, _activeReciterId.value)
    }

    fun togglePlayPause() = audioController.togglePlayPause()
    fun nextAyah() = audioController.nextAyah()
    fun previousAyah() = audioController.previousAyah()
    fun cycleRepeat() = audioController.cycleRepeatPerAyah()
    fun setHifzRange(start: Int?, end: Int?) = audioController.setHifzLoopRange(start, end)
    fun stopAudio() = audioController.stop()

    fun isSurahAudioCached(surah: QuranSurah): Boolean {
        return quranRepo.isSurahAudioCached(surah, _activeReciterId.value)
    }

    fun downloadSurahAudio(surah: QuranSurah) {
        val reciter = QuranCatalogs.reciters.firstOrNull { it.id == _activeReciterId.value }
            ?: QuranCatalogs.reciters.first()
        viewModelScope.launch {
            _audioDownloadProgress.value = 0 to surah.ayahs.size
            quranRepo.downloadSurahAudio(surah, reciter) { done, total ->
                _audioDownloadProgress.value = done to total
            }.fold(
                onSuccess = {
                    _quranMessage.value = "${surah.englishName} audio cached offline (${reciter.name})"
                },
                onFailure = { e ->
                    _quranMessage.value = "Audio download failed: ${e.message}"
                }
            )
            _audioDownloadProgress.value = null
        }
    }

    fun clearMessage() {
        _quranMessage.value = null
    }
}
