package com.example.quran

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.prayer.PrayerScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File

data class QuranPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val surahNumber: Int = 1,
    val surahName: String = "Al-Faatiha",
    val currentAyahNumber: Int = 1,
    val repeatPerAyah: Int = 1,
    val currentRepeatCount: Int = 0,
    val loopStartAyah: Int? = null,
    val loopEndAyah: Int? = null,
    val reciterId: String = "ar.alafasy",
    val errorMessage: String? = null
)

class QuranAudioController(private val context: Context) {

    private val _state = MutableStateFlow(QuranPlaybackState())
    val state: StateFlow<QuranPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var currentSurah: QuranSurah? = null

    fun playSurahAyah(surah: QuranSurah, ayahNumber: Int, reciterId: String) {
        currentSurah = surah
        _state.update {
            it.copy(
                surahNumber = surah.number,
                surahName = surah.englishName,
                currentAyahNumber = ayahNumber,
                currentRepeatCount = 0,
                reciterId = reciterId,
                errorMessage = null
            )
        }
        startAyahInternal(surah, ayahNumber, reciterId)
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp != null) {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
                stopForegroundService()
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startForegroundService()
            }
        } else {
            val s = currentSurah ?: return
            startAyahInternal(s, _state.value.currentAyahNumber, _state.value.reciterId)
        }
    }

    fun nextAyah() {
        val s = currentSurah ?: return
        val next = _state.value.currentAyahNumber + 1
        if (next <= s.ayahs.size) {
            playSurahAyah(s, next, _state.value.reciterId)
        }
    }

    fun previousAyah() {
        val s = currentSurah ?: return
        val prev = (_state.value.currentAyahNumber - 1).coerceAtLeast(1)
        playSurahAyah(s, prev, _state.value.reciterId)
    }

    fun cycleRepeatPerAyah() {
        val nextRepeat = when (_state.value.repeatPerAyah) {
            1 -> 3
            3 -> 5
            else -> 1
        }
        _state.update { it.copy(repeatPerAyah = nextRepeat) }
    }

    fun setHifzLoopRange(startAyah: Int?, endAyah: Int?) {
        _state.update { it.copy(loopStartAyah = startAyah, loopEndAyah = endAyah) }
    }

    fun stop() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        _state.update { it.copy(isPlaying = false, isBuffering = false) }
        stopForegroundService()
    }

    private fun startAyahInternal(surah: QuranSurah, ayahNumber: Int, reciterId: String) {
        val ayah = surah.ayahs.getOrNull(ayahNumber - 1) ?: return
        val cachedFile = File(context.filesDir, "quran_audio/$reciterId/${ayah.globalNumber}.mp3")
        val source = if (cachedFile.exists() && cachedFile.length() > 500L) {
            cachedFile.absolutePath
        } else {
            "https://cdn.islamic.network/quran/audio/128/$reciterId/${ayah.globalNumber}.mp3"
        }

        runCatching {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }

        _state.update { it.copy(isBuffering = true, errorMessage = null) }

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { player ->
                player.start()
                _state.update {
                    it.copy(
                        isPlaying = true,
                        isBuffering = false,
                        currentAyahNumber = ayahNumber
                    )
                }
                startForegroundService()
            }
            setOnCompletionListener {
                handleAyahCompleted(surah, ayahNumber, reciterId)
            }
            setOnErrorListener { _, _, _ ->
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Audio unavailable offline. Connect to stream or download Surah audio."
                    )
                }
                stopForegroundService()
                true
            }
            try {
                setDataSource(source)
                prepareAsync()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = e.message ?: "Unable to play recitation"
                    )
                }
            }
        }
        mediaPlayer = mp
    }

    private fun handleAyahCompleted(surah: QuranSurah, ayahNumber: Int, reciterId: String) {
        val st = _state.value
        val nextRepeat = st.currentRepeatCount + 1
        if (nextRepeat < st.repeatPerAyah) {
            _state.update { it.copy(currentRepeatCount = nextRepeat) }
            startAyahInternal(surah, ayahNumber, reciterId)
            return
        }
        _state.update { it.copy(currentRepeatCount = 0) }
        val loopStart = st.loopStartAyah
        val loopEnd = st.loopEndAyah
        val nextAyah = if (loopStart != null && loopEnd != null && ayahNumber >= loopEnd) {
            loopStart
        } else {
            ayahNumber + 1
        }
        if (nextAyah <= surah.ayahs.size) {
            startAyahInternal(surah, nextAyah, reciterId)
        } else {
            _state.update { it.copy(isPlaying = false) }
            stopForegroundService()
        }
    }

    private fun startForegroundService() {
        val st = _state.value
        val intent = Intent(context, QuranAudioService::class.java).apply {
            putExtra(QuranAudioService.EXTRA_TITLE, "${st.surahName} • Ayah ${st.currentAyahNumber}")
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    private fun stopForegroundService() {
        runCatching { context.stopService(Intent(context, QuranAudioService::class.java)) }
    }
}

class QuranAudioService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        PrayerScheduler.ensureNotificationChannels(this)
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Quran Recitation"
        val openIntent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this, 305, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, PrayerScheduler.CHANNEL_QURAN_AUDIO)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("Mihrab Quran Audio")
            .setContentText(title)
            .setOngoing(true)
            .setContentIntent(pi)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(7202, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(7202, notification)
        }
        return START_NOT_STICKY
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
    }
}
