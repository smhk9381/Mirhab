package com.example.blocker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.MihrabApplication
import com.example.data.local.UserPreferences
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.LockMode
import com.example.data.model.LockOverlayStyle
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.model.VerificationMethod
import com.example.prayer.PrayerTimeCalculator
import com.example.ui.theme.LocalMihrabVisualStyle
import com.example.ui.theme.MihrabTheme
import com.example.ui.theme.mihrabBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

class PrayerLockActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PRAYER = "extra_prayer"
        const val EXTRA_EPOCH_DAY = "extra_epoch_day"
        const val EXTRA_IS_PREVIEW = "extra_is_preview"
        const val EXTRA_STYLE_OVERRIDE = "extra_style_override"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val prayerArg = intent.getStringExtra(EXTRA_PRAYER) ?: PrayerType.ASR.name
        val prayer = runCatching { PrayerType.valueOf(prayerArg) }.getOrDefault(PrayerType.ASR)
        val epochDay = intent.getLongExtra(EXTRA_EPOCH_DAY, PrayerTimeCalculator.epochDayFor())
        val isPreview = intent.getBooleanExtra(EXTRA_IS_PREVIEW, false)
        val styleOverride = intent.getStringExtra(EXTRA_STYLE_OVERRIDE)?.let { raw ->
            runCatching { LockOverlayStyle.valueOf(raw) }.getOrNull()
        }

        val app = application as MihrabApplication
        val repo = app.container.salahRepository

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isPreview) {
                    finish()
                } else {
                    val home = Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_HOME)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(home)
                }
            }
        })

        setContent {
            val prefs by app.container.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            MihrabTheme(preferences = prefs) {
                PrayerLockScreen(
                    prayer = prayer,
                    prefs = prefs,
                    isPreview = isPreview,
                    styleOverride = styleOverride,
                    onMarkPrayed = { method ->
                        val result = repo.markSalahCompleted(
                            epochDay = epochDay,
                            prayer = prayer,
                            status = SalahStatus.ON_TIME,
                            verificationMethod = method
                        )
                        if (!isPreview) {
                            app.container.preferencesRepository.setActiveLock(null, 0L)
                            AppLockForegroundService.stop(this@PrayerLockActivity)
                        }
                        com.example.widget.MihrabWidgetUpdater.updateAllWidgets(this@PrayerLockActivity)
                        result
                    },
                    onSnooze = { minutes ->
                        if (!isPreview) {
                            app.container.preferencesRepository.snoozeActiveLock(minutes)
                        }
                        finish()
                    },
                    onDismissAfterCelebrate = { finish() }
                )
            }
        }
    }
}

@Composable
private fun PrayerLockScreen(
    prayer: PrayerType,
    prefs: UserPreferences,
    isPreview: Boolean,
    styleOverride: LockOverlayStyle?,
    onMarkPrayed: suspend (VerificationMethod) -> com.example.data.repo.SalahCompletionResult,
    onSnooze: suspend (Int) -> Unit,
    onDismissAfterCelebrate: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val visualStyle = LocalMihrabVisualStyle.current
    val isHardLock = prefs.lockMode == LockMode.HARD.name
    val hasReferenceMat = !prefs.prayerMatSignature.isNullOrBlank()
    val requiresMat = isHardLock && prefs.requireMatForHardLock && hasReferenceMat
    val overlayStyle = styleOverride ?: runCatching {
        LockOverlayStyle.valueOf(prefs.lockOverlayStyle)
    }.getOrDefault(LockOverlayStyle.CLASSIC)

    val prayerTimes = remember(prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrMadhab) {
        val cal = Calendar.getInstance()
        val method = runCatching { CalculationMethod.valueOf(prefs.calculationMethod) }
            .getOrDefault(CalculationMethod.MWL)
        val madhab = runCatching { AsrMadhab.valueOf(prefs.asrMadhab) }
            .getOrDefault(AsrMadhab.SHAFI)
        PrayerTimeCalculator.calculateForDate(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            method = method,
            madhab = madhab
        )
    }

    var showCameraMatcher by remember { mutableStateOf(false) }
    var matchFeedback by remember { mutableStateOf<MatMatchResult?>(null) }
    var celebrationResult by remember { mutableStateOf<com.example.data.repo.SalahCompletionResult?>(null) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .mihrabBackdrop(visualStyle),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (celebrationResult != null) {
                val res = celebrationResult!!
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + scaleIn(animationSpec = spring(dampingRatio = 0.65f))
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Prayer logged",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Taqabbal Allah — ${prayer.displayName} Logged",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Whatshot,
                                            contentDescription = "Salah Streak",
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                        Text(
                                            text = "Salah Streak: ${res.newStreak} (+1)",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (res.plantedSpeciesLabel != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFlorist,
                                        contentDescription = "Garden tree planted",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "+1 ${res.plantedSpeciesLabel} planted in your Garden!",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            Button(
                                onClick = onDismissAfterCelebrate,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lock_continue_button")
                            ) {
                                Text("Return & Unlock Apps")
                            }
                        }
                    }
                }
            } else if (showCameraMatcher) {
                PrayerMatCameraVerifier(
                    referenceSignature = prefs.prayerMatSignature.orEmpty(),
                    matchFeedback = matchFeedback,
                    onMatchResult = { result ->
                        matchFeedback = result
                        if (result.isMatch) {
                            scope.launch {
                                val res = onMarkPrayed(VerificationMethod.PRAYER_MAT)
                                celebrationResult = res
                                delay(2200L)
                            }
                        }
                    },
                    onCancel = { showCameraMatcher = false }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (isPreview) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "Preview • ${overlayStyle.label}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    InteractiveLockOverlayContent(
                        style = overlayStyle,
                        prayer = prayer,
                        prayerTimes = prayerTimes,
                        isHardLock = isHardLock,
                        requiresMat = requiresMat,
                        hasReferenceMat = hasReferenceMat,
                        isPreview = isPreview,
                        onConfirmPrayed = {
                            scope.launch {
                                celebrationResult = onMarkPrayed(VerificationMethod.TAP)
                            }
                        },
                        onOpenMatVerifier = { showCameraMatcher = true },
                        onSnooze = { mins ->
                            scope.launch { onSnooze(mins) }
                        },
                        onExitPreview = onDismissAfterCelebrate
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerMatCameraVerifier(
    referenceSignature: String,
    matchFeedback: MatMatchResult?,
    onMatchResult: (MatMatchResult) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Align Your Prayer Mat",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Point the camera at your uploaded prayer mat to verify and lift restrictions.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (!hasPermission) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Camera permission is needed to verify your prayer mat.")
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Grant Camera Permission")
                    }
                }
            }
        } else {
            val previewView = remember { PreviewView(context) }
            DisposableEffect(lifecycleOwner) {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                val listener = Runnable {
                    val provider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    imageCapture = capture
                    try {
                        provider.unbindAll()
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            capture
                        )
                    } catch (_: Exception) {
                    }
                }
                cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))
                onDispose {
                    runCatching { cameraProviderFuture.get().unbindAll() }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
            ) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (matchFeedback != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (matchFeedback.isMatch) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
            ) {
                Text(
                    text = matchFeedback.message,
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Back")
            }
            if (hasPermission) {
                Button(
                    onClick = {
                        val capture = imageCapture ?: return@Button
                        isCapturing = true
                        capture.takePicture(
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bmp = imageProxyToBitmap(image)
                                    image.close()
                                    isCapturing = false
                                    if (bmp != null) {
                                        onMatchResult(
                                            PrayerMatMatcher.compareBitmapToSignature(bmp, referenceSignature)
                                        )
                                    } else {
                                        onMatchResult(
                                            MatMatchResult(false, 0, "Could not process frame. Retry.")
                                        )
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                    onMatchResult(
                                        MatMatchResult(false, 0, "Capture error: ${exception.message}")
                                    )
                                }
                            }
                        )
                    },
                    enabled = !isCapturing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("capture_prayer_mat_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(if (isCapturing) "Checking..." else "Snap & Verify")
                }
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    val bmp = runCatching { image.toBitmap() }.getOrNull() ?: return null
    val rotation = image.imageInfo.rotationDegrees
    if (rotation == 0) return bmp
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
}
