package com.example.prayer

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.blocker.AppLockForegroundService
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object PrayerScheduler {
    const val CHANNEL_SALAH_REMINDERS = "mihrab_salah_reminders"
    const val CHANNEL_LOCK_SERVICE = "mihrab_lock_service"
    const val CHANNEL_QURAN_AUDIO = "mihrab_quran_audio"

    const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
    const val EXTRA_EPOCH_DAY = "extra_epoch_day"

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_SALAH_REMINDERS,
                    "Salah Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when prayer time begins"
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_LOCK_SERVICE,
                    "Prayer Focus Lock",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shows when prayer-time app focus lock is active"
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_QURAN_AUDIO,
                    "Quran Recitation",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Playback controls for Quran audio recitation"
                }
            )
        }
    }

    suspend fun scheduleUpcomingPrayers(context: Context) {
        ensureNotificationChannels(context)
        val prefsRepo = UserPreferencesRepository(context)
        val prefs = prefsRepo.getPreferencesOnce()
        val method = runCatching { CalculationMethod.valueOf(prefs.calculationMethod) }
            .getOrDefault(CalculationMethod.MWL)
        val madhab = runCatching { AsrMadhab.valueOf(prefs.asrMadhab) }
            .getOrDefault(AsrMadhab.SHAFI)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val offsetMillis = prefs.reminderMinutesBefore * 60_000L

        for (dayOffset in 0..1) {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
            val schedule = PrayerTimeCalculator.calculateForDate(
                year = cal.get(Calendar.YEAR),
                monthZeroBased = cal.get(Calendar.MONTH),
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                method = method,
                madhab = madhab
            )

            PrayerType.ordered.forEach { prayer ->
                val triggerAt = schedule.timeFor(prayer) - offsetMillis
                if (triggerAt > now + 5_000L) {
                    val requestCode = dayOffset * 10 + prayer.orderIndex
                    val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        putExtra(EXTRA_PRAYER_TYPE, prayer.name)
                        putExtra(EXTRA_EPOCH_DAY, schedule.dateEpochDay)
                    }
                    val pi = PendingIntent.getBroadcast(
                        context,
                        requestCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        runCatching { alarmManager.canScheduleExactAlarms() }.getOrDefault(false)
                    } else true
                    runCatching {
                        if (canExact) {
                            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                        } else {
                            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                        }
                    }
                }
            }
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val prayerName = intent.getStringExtra(PrayerScheduler.EXTRA_PRAYER_TYPE) ?: return
        val prayer = runCatching { PrayerType.valueOf(prayerName) }.getOrNull() ?: return
        val epochDay = intent.getLongExtra(PrayerScheduler.EXTRA_EPOCH_DAY, PrayerTimeCalculator.epochDayFor())

        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerScheduler.ensureNotificationChannels(context)
                val prefsRepo = UserPreferencesRepository(context)
                val prefs = prefsRepo.getPreferencesOnce()

                if (prefs.notificationsEnabled) {
                    val openAppIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    val pi = PendingIntent.getActivity(
                        context,
                        prayer.orderIndex + 100,
                        openAppIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    val notification = NotificationCompat.Builder(context, PrayerScheduler.CHANNEL_SALAH_REMINDERS)
                        .setSmallIcon(R.mipmap.ic_launcher_round)
                        .setContentTitle("${prayer.displayName} (${prayer.arabicName}) Prayer Time")
                        .setContentText("Take a quiet pause for Salah and grow your streak & garden.")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(pi)
                        .build()
                    nm.notify(4000 + prayer.orderIndex, notification)
                }

                if (prefs.blockerEnabled && prefs.lockedPrayers.contains(prayer.name)) {
                    prefsRepo.setActiveLock(prayer, epochDay)
                    AppLockForegroundService.start(context, prayer.name)
                }

                PrayerScheduler.scheduleUpcomingPrayers(context)
                com.example.widget.MihrabWidgetUpdater.updateAllWidgets(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    PrayerScheduler.scheduleUpcomingPrayers(context)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
