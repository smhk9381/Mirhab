package com.example.blocker

import android.app.AppOpsManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Process
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.MihrabDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.LockMode
import com.example.data.model.PrayerType
import com.example.prayer.PrayerScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AppLockForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitorJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        PrayerScheduler.ensureNotificationChannels(this)
        val prayerLabel = intent?.getStringExtra(EXTRA_PRAYER) ?: "Salah"
        val openIntent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this, 201, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, PrayerScheduler.CHANNEL_LOCK_SERVICE)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("Prayer Focus Active ($prayerLabel)")
            .setContentText("Distracting apps are paused until you mark I Prayed.")
            .setOngoing(true)
            .setContentIntent(pi)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        startMonitoring()
        return START_STICKY
    }

    private fun startMonitoring() {
        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            val prefsRepo = UserPreferencesRepository(applicationContext)
            val db = MihrabDatabase.getInstance(applicationContext)
            var lastLaunchedAt = 0L

            while (isActive) {
                val prefs = prefsRepo.getPreferencesOnce()
                val activePrayer = prefs.activeLockPrayer?.let {
                    runCatching { PrayerType.valueOf(it) }.getOrNull()
                }
                if (!prefs.blockerEnabled || activePrayer == null) {
                    stopSelf()
                    break
                }

                // Verify if already logged as prayed
                val log = db.salahLogDao().getLog(prefs.activeLockDateEpochDay, activePrayer.name)
                if (log != null && (log.status == "ON_TIME" || log.status == "LATE")) {
                    prefsRepo.setActiveLock(null, 0L)
                    stopSelf()
                    break
                }

                val now = System.currentTimeMillis()
                val isSnoozed = prefs.lockMode == LockMode.SOFT.name && now < prefs.snoozeUntilMillis

                if (!isSnoozed && hasUsageStatsPermission(applicationContext)) {
                    val fgPkg = queryForegroundPackage(applicationContext)
                    if (fgPkg != null && fgPkg != packageName) {
                        val blocked = db.blockerDao().getBlockedAppsOnce()
                            .any { it.packageName == fgPkg && it.isBlocked }
                        if (blocked && now - lastLaunchedAt > 2500L) {
                            lastLaunchedAt = now
                            val lockIntent = Intent(applicationContext, PrayerLockActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                putExtra(PrayerLockActivity.EXTRA_PRAYER, activePrayer.name)
                                putExtra(PrayerLockActivity.EXTRA_EPOCH_DAY, prefs.activeLockDateEpochDay)
                            }
                            startActivity(lockIntent)
                        }
                    }
                }
                delay(1500L)
            }
        }
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val NOTIFICATION_ID = 7102
        const val EXTRA_PRAYER = "extra_prayer"

        fun start(context: Context, prayerName: String) {
            val intent = Intent(context, AppLockForegroundService::class.java).apply {
                putExtra(EXTRA_PRAYER, prayerName)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, AppLockForegroundService::class.java))
        }

        fun hasUsageStatsPermission(context: Context): Boolean {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            return mode == AppOpsManager.MODE_ALLOWED
        }

        fun hasOverlayPermission(context: Context): Boolean {
            return Settings.canDrawOverlays(context)
        }

        private fun queryForegroundPackage(context: Context): String? {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return null
            val end = System.currentTimeMillis()
            val begin = end - 10_000L
            val events = usm.queryEvents(begin, end)
            val event = UsageEvents.Event()
            var lastPkg: String? = null
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                    lastPkg = event.packageName
                }
            }
            return lastPkg
        }
    }
}
