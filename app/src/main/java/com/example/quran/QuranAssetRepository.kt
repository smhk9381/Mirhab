package com.example.quran

import android.content.Context
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.QuranNoteEntity
import com.example.data.local.QuranStudyDao
import com.example.data.local.QuranTranslationEntity
import com.example.data.local.TranslationEditionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

class QuranAssetRepository(
    private val context: Context,
    private val studyDao: QuranStudyDao,
    private val apiService: QuranApiService
) {
    private val loadMutex = Mutex()
    @Volatile
    private var cachedSurahs: List<QuranSurah>? = null
    @Volatile
    private var cachedJuzIndex: List<JuzEntry>? = null

    val bookmarks: Flow<List<QuranBookmarkEntity>> = studyDao.observeBookmarks()
    val notes: Flow<List<QuranNoteEntity>> = studyDao.observeNotes()
    val downloadedEditions: Flow<List<TranslationEditionEntity>> = studyDao.observeDownloadedEditions()

    suspend fun getAllSurahs(): List<QuranSurah> = withContext(Dispatchers.IO) {
        cachedSurahs?.let { return@withContext it }
        loadMutex.withLock {
            cachedSurahs?.let { return@withContext it }
            val jsonStr = context.assets.open("quran_uthmani.json").bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val root = JSONObject(jsonStr)
            val surahArray = root.getJSONArray("surahs")
            val list = ArrayList<QuranSurah>(surahArray.length())
            val juzSeen = HashSet<Int>()
            val juzList = ArrayList<JuzEntry>(30)

            for (i in 0 until surahArray.length()) {
                val sObj = surahArray.getJSONObject(i)
                val sNum = sObj.getInt("number")
                val sName = sObj.getString("name")
                val sEng = sObj.getString("englishName")
                val sEngTrans = sObj.getString("englishNameTranslation")
                val revType = sObj.getString("revelationType")
                val ayahArr = sObj.getJSONArray("ayahs")
                val ayahs = ArrayList<QuranAyah>(ayahArr.length())
                for (j in 0 until ayahArr.length()) {
                    val aObj = ayahArr.getJSONObject(j)
                    val ayah = QuranAyah(
                        numberInSurah = aObj.getInt("n"),
                        globalNumber = aObj.getInt("g"),
                        arabicText = aObj.getString("t"),
                        juz = aObj.getInt("j"),
                        page = aObj.getInt("p"),
                        hizbQuarter = aObj.getInt("h"),
                        hasSajda = aObj.optBoolean("s", false)
                    )
                    ayahs.add(ayah)
                    if (juzSeen.add(ayah.juz)) {
                        juzList.add(
                            JuzEntry(
                                juzNumber = ayah.juz,
                                startSurah = sNum,
                                startSurahName = sEng,
                                startAyah = ayah.numberInSurah,
                                firstArabicSnippet = ayah.arabicText.take(48)
                            )
                        )
                    }
                }
                list.add(
                    QuranSurah(
                        number = sNum,
                        arabicName = sName,
                        englishName = sEng,
                        englishTranslation = sEngTrans,
                        revelationType = revType,
                        ayahs = ayahs
                    )
                )
            }
            cachedSurahs = list
            cachedJuzIndex = juzList.sortedBy { it.juzNumber }
            list
        }
    }

    suspend fun getJuzIndex(): List<JuzEntry> {
        if (cachedJuzIndex == null) getAllSurahs()
        return cachedJuzIndex ?: emptyList()
    }

    suspend fun getSurah(surahNumber: Int): QuranSurah? {
        return getAllSurahs().firstOrNull { it.number == surahNumber }
    }

    fun observeSurahTranslations(editionId: String, surahNumber: Int): Flow<List<QuranTranslationEntity>> {
        return studyDao.observeSurahTranslations(editionId, surahNumber)
    }

    suspend fun downloadTranslation(info: AvailableTranslation): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val response = apiService.fetchFullTranslation(info.editionId)
            val data = response.data ?: error("Translation unavailable")
            val verses = ArrayList<QuranTranslationEntity>(6236)
            for (s in data.surahs) {
                for (a in s.ayahs) {
                    verses.add(
                        QuranTranslationEntity(
                            editionId = info.editionId,
                            surahNumber = s.number,
                            ayahNumber = a.numberInSurah,
                            text = a.text
                        )
                    )
                }
            }
            studyDao.insertTranslations(verses)
            studyDao.insertEdition(
                TranslationEditionEntity(
                    editionId = info.editionId,
                    name = info.name,
                    language = info.language,
                    translator = info.translator,
                    downloadedAtMillis = System.currentTimeMillis(),
                    verseCount = verses.size
                )
            )
            verses.size
        }
    }

    suspend fun removeTranslation(editionId: String) = withContext(Dispatchers.IO) {
        studyDao.deleteTranslationsForEdition(editionId)
        studyDao.deleteEdition(editionId)
    }

    suspend fun downloadSurahAudio(
        surah: QuranSurah,
        reciter: ReciterProfile,
        onProgress: (Int, Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "quran_audio/${reciter.id}").apply { mkdirs() }
            var downloaded = 0
            val total = surah.ayahs.size
            for ((idx, ayah) in surah.ayahs.withIndex()) {
                val target = File(dir, "${ayah.globalNumber}.mp3")
                if (!target.exists() || target.length() < 500L) {
                    val url = "https://cdn.islamic.network/quran/audio/128/${reciter.cdnSlug}/${ayah.globalNumber}.mp3"
                    val body = apiService.downloadAudioFile(url)
                    target.outputStream().use { out ->
                        body.byteStream().use { inp -> inp.copyTo(out) }
                    }
                }
                downloaded++
                onProgress(idx + 1, total)
            }
            downloaded
        }
    }

    fun isSurahAudioCached(surah: QuranSurah, reciterId: String): Boolean {
        val dir = File(context.filesDir, "quran_audio/$reciterId")
        if (!dir.exists()) return false
        return surah.ayahs.all { File(dir, "${it.globalNumber}.mp3").exists() }
    }

    suspend fun searchQuran(query: String, activeEditionId: String): List<QuranSearchHit> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@withContext emptyList()
            val surahs = getAllSurahs()
            val normalizedQuery = normalizeArabic(trimmed)
            val hits = ArrayList<QuranSearchHit>(40)

            // Search Arabic text
            for (surah in surahs) {
                for (ayah in surah.ayahs) {
                    if (normalizeArabic(ayah.arabicText).contains(normalizedQuery, ignoreCase = true)) {
                        hits.add(
                            QuranSearchHit(
                                surahNumber = surah.number,
                                surahName = surah.englishName,
                                ayahNumber = ayah.numberInSurah,
                                arabicText = ayah.arabicText,
                                translationText = null
                            )
                        )
                        if (hits.size >= 40) return@withContext hits
                    }
                }
            }

            // Search downloaded translation if Arabic had few/no hits
            if (hits.size < 40) {
                val transHits = studyDao.searchTranslations(activeEditionId, trimmed)
                val surahMap = surahs.associateBy { it.number }
                for (t in transHits) {
                    val surah = surahMap[t.surahNumber] ?: continue
                    val ayah = surah.ayahs.getOrNull(t.ayahNumber - 1) ?: continue
                    if (hits.none { it.surahNumber == t.surahNumber && it.ayahNumber == t.ayahNumber }) {
                        hits.add(
                            QuranSearchHit(
                                surahNumber = t.surahNumber,
                                surahName = surah.englishName,
                                ayahNumber = t.ayahNumber,
                                arabicText = ayah.arabicText,
                                translationText = t.text
                            )
                        )
                        if (hits.size >= 40) break
                    }
                }
            }
            hits
        }

    suspend fun toggleBookmark(surah: QuranSurah, ayahNumber: Int, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            studyDao.deleteBookmark(surah.number, ayahNumber)
        } else {
            studyDao.insertBookmark(
                QuranBookmarkEntity(
                    surahNumber = surah.number,
                    ayahNumber = ayahNumber,
                    surahName = surah.englishName,
                    label = "${surah.englishName} $ayahNumber"
                )
            )
        }
    }

    suspend fun saveNote(surah: QuranSurah, ayahNumber: Int, noteText: String) {
        val clean = noteText.trim()
        if (clean.isEmpty()) return
        studyDao.upsertNote(
            QuranNoteEntity(
                surahNumber = surah.number,
                ayahNumber = ayahNumber,
                surahName = surah.englishName,
                noteText = clean
            )
        )
    }

    suspend fun deleteNote(id: Long) {
        studyDao.deleteNoteById(id)
    }

    companion object {
        private val ARABIC_DIACRITICS = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")
        fun normalizeArabic(input: String): String {
            return input
                .replace(ARABIC_DIACRITICS, "")
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ٱ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
        }
    }
}
