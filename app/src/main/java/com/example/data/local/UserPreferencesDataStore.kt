package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppThemePreset
import com.example.data.model.ArabicFontOption
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.LockMode
import com.example.data.model.PrayerType
import com.example.data.model.UiFontOption
import com.example.data.model.WidgetThemeStyle
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mihrab_preferences")

@JsonClass(generateAdapter = true)
data class UserPreferences(
    val themePreset: String = AppThemePreset.EMERALD_SANCTUARY.name,
    val darkModeOverride: Boolean? = null,
    val uiFont: String = UiFontOption.CLASSIC_SERIF.name,
    val arabicFont: String = ArabicFontOption.AMIRI.name,
    val arabicFontSizeSp: Float = 28f,
    val translationFontSizeSp: Float = 15f,
    val showTranslationInReader: Boolean = true,
    val showTransliterationInZikr: Boolean = true,
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val cityName: String = "Makkah (Set Location)",
    val locationConfigured: Boolean = false,
    val calculationMethod: String = CalculationMethod.MWL.name,
    val asrMadhab: String = AsrMadhab.SHAFI.name,
    val reminderMinutesBefore: Int = 0,
    val notificationsEnabled: Boolean = true,
    val blockerEnabled: Boolean = true,
    val lockMode: String = LockMode.SOFT.name,
    val lockedPrayers: Set<String> = PrayerType.ordered.map { it.name }.toSet(),
    val lockWindowMinutes: Int = 45,
    val requireMatForHardLock: Boolean = false,
    val snoozeUntilMillis: Long = 0L,
    val activeLockPrayer: String? = null,
    val activeLockDateEpochDay: Long = 0L,
    val prayerMatImagePath: String? = null,
    val prayerMatSignature: String? = null,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val activeTranslationEdition: String = "en.sahih",
    val activeReciterId: String = "ar.alafasy",
    val bestSalahStreak: Int = 0,
    val widgetThemeStyle: String = WidgetThemeStyle.SANCTUARY_EMERALD.name,
    val selectedWidgetZikrId: Long = 0L,
    val widgetShowHijriDate: Boolean = true,
    val widgetShowArabicNames: Boolean = true,
    val widgetShowStreakBadge: Boolean = true,
    val widgetShowZikrTransliteration: Boolean = true,
    val widgetDailyAyahIndex: Int = 0,
    val circleDisplayName: String = "",
    val surfaceFinishMode: String = com.example.data.model.SurfaceFinishMode.THEME_DEFAULT.name,
    val accentOverride: String = com.example.data.model.AccentOverride.THEME_DEFAULT.name,
    val gradientIntensity: Float = 0.72f,
    val cardCornerRadiusDp: Float = 22f,
    val lockOverlayStyle: String = com.example.data.model.LockOverlayStyle.CLASSIC.name
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val DARK_MODE = stringPreferencesKey("dark_mode_override")
        val UI_FONT = stringPreferencesKey("ui_font")
        val ARABIC_FONT = stringPreferencesKey("arabic_font")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val TRANSLATION_FONT_SIZE = floatPreferencesKey("translation_font_size")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_TRANSLITERATION_ZIKR = booleanPreferencesKey("show_transliteration_zikr")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LOCATION_CONFIGURED = booleanPreferencesKey("location_configured")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val ASR_MADHAB = stringPreferencesKey("asr_madhab")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BLOCKER_ENABLED = booleanPreferencesKey("blocker_enabled")
        val LOCK_MODE = stringPreferencesKey("lock_mode")
        val LOCKED_PRAYERS = stringSetPreferencesKey("locked_prayers")
        val LOCK_WINDOW_MINUTES = intPreferencesKey("lock_window_minutes")
        val REQUIRE_MAT_HARD_LOCK = booleanPreferencesKey("require_mat_hard_lock")
        val SNOOZE_UNTIL = longPreferencesKey("snooze_until")
        val ACTIVE_LOCK_PRAYER = stringPreferencesKey("active_lock_prayer")
        val ACTIVE_LOCK_EPOCH_DAY = longPreferencesKey("active_lock_epoch_day")
        val PRAYER_MAT_PATH = stringPreferencesKey("prayer_mat_path")
        val PRAYER_MAT_SIGNATURE = stringPreferencesKey("prayer_mat_signature")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val ACTIVE_TRANSLATION_EDITION = stringPreferencesKey("active_translation_edition")
        val ACTIVE_RECITER_ID = stringPreferencesKey("active_reciter_id")
        val BEST_SALAH_STREAK = intPreferencesKey("best_salah_streak")
        val WIDGET_THEME_STYLE = stringPreferencesKey("widget_theme_style")
        val SELECTED_WIDGET_ZIKR_ID = longPreferencesKey("selected_widget_zikr_id")
        val WIDGET_SHOW_HIJRI = booleanPreferencesKey("widget_show_hijri")
        val WIDGET_SHOW_ARABIC = booleanPreferencesKey("widget_show_arabic")
        val WIDGET_SHOW_STREAK = booleanPreferencesKey("widget_show_streak")
        val WIDGET_SHOW_ZIKR_TRANSLIT = booleanPreferencesKey("widget_show_zikr_translit")
        val WIDGET_DAILY_AYAH_INDEX = intPreferencesKey("widget_daily_ayah_index")
        val CIRCLE_DISPLAY_NAME = stringPreferencesKey("circle_display_name")
        val SURFACE_FINISH_MODE = stringPreferencesKey("surface_finish_mode")
        val ACCENT_OVERRIDE = stringPreferencesKey("accent_override")
        val GRADIENT_INTENSITY = floatPreferencesKey("gradient_intensity")
        val CARD_CORNER_RADIUS_DP = floatPreferencesKey("card_corner_radius_dp")
        val LOCK_OVERLAY_STYLE = stringPreferencesKey("lock_overlay_style")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        mapPreferences(prefs)
    }

    suspend fun getPreferencesOnce(): UserPreferences = mapPreferences(context.dataStore.data.first())

    private fun mapPreferences(prefs: Preferences): UserPreferences {
        val darkOverride = when (prefs[Keys.DARK_MODE]) {
            "DARK" -> true
            "LIGHT" -> false
            else -> null
        }
        return UserPreferences(
            themePreset = prefs[Keys.THEME_PRESET] ?: AppThemePreset.EMERALD_SANCTUARY.name,
            darkModeOverride = darkOverride,
            uiFont = prefs[Keys.UI_FONT] ?: UiFontOption.CLASSIC_SERIF.name,
            arabicFont = prefs[Keys.ARABIC_FONT] ?: ArabicFontOption.AMIRI.name,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            translationFontSizeSp = prefs[Keys.TRANSLATION_FONT_SIZE] ?: 15f,
            showTranslationInReader = prefs[Keys.SHOW_TRANSLATION] ?: true,
            showTransliterationInZikr = prefs[Keys.SHOW_TRANSLITERATION_ZIKR] ?: true,
            latitude = prefs[Keys.LATITUDE] ?: 21.4225,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8262,
            cityName = prefs[Keys.CITY_NAME] ?: "Makkah (Default)",
            locationConfigured = prefs[Keys.LOCATION_CONFIGURED] ?: false,
            calculationMethod = prefs[Keys.CALCULATION_METHOD] ?: CalculationMethod.MWL.name,
            asrMadhab = prefs[Keys.ASR_MADHAB] ?: AsrMadhab.SHAFI.name,
            reminderMinutesBefore = prefs[Keys.REMINDER_MINUTES] ?: 0,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            blockerEnabled = prefs[Keys.BLOCKER_ENABLED] ?: true,
            lockMode = prefs[Keys.LOCK_MODE] ?: LockMode.SOFT.name,
            lockedPrayers = prefs[Keys.LOCKED_PRAYERS] ?: PrayerType.ordered.map { it.name }.toSet(),
            lockWindowMinutes = prefs[Keys.LOCK_WINDOW_MINUTES] ?: 45,
            requireMatForHardLock = prefs[Keys.REQUIRE_MAT_HARD_LOCK] ?: false,
            snoozeUntilMillis = prefs[Keys.SNOOZE_UNTIL] ?: 0L,
            activeLockPrayer = prefs[Keys.ACTIVE_LOCK_PRAYER],
            activeLockDateEpochDay = prefs[Keys.ACTIVE_LOCK_EPOCH_DAY] ?: 0L,
            prayerMatImagePath = prefs[Keys.PRAYER_MAT_PATH],
            prayerMatSignature = prefs[Keys.PRAYER_MAT_SIGNATURE],
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            activeTranslationEdition = prefs[Keys.ACTIVE_TRANSLATION_EDITION] ?: "en.sahih",
            activeReciterId = prefs[Keys.ACTIVE_RECITER_ID] ?: "ar.alafasy",
            bestSalahStreak = prefs[Keys.BEST_SALAH_STREAK] ?: 0,
            widgetThemeStyle = prefs[Keys.WIDGET_THEME_STYLE] ?: WidgetThemeStyle.SANCTUARY_EMERALD.name,
            selectedWidgetZikrId = prefs[Keys.SELECTED_WIDGET_ZIKR_ID] ?: 0L,
            widgetShowHijriDate = prefs[Keys.WIDGET_SHOW_HIJRI] ?: true,
            widgetShowArabicNames = prefs[Keys.WIDGET_SHOW_ARABIC] ?: true,
            widgetShowStreakBadge = prefs[Keys.WIDGET_SHOW_STREAK] ?: true,
            widgetShowZikrTransliteration = prefs[Keys.WIDGET_SHOW_ZIKR_TRANSLIT] ?: true,
            widgetDailyAyahIndex = prefs[Keys.WIDGET_DAILY_AYAH_INDEX] ?: 0,
            circleDisplayName = prefs[Keys.CIRCLE_DISPLAY_NAME] ?: "",
            surfaceFinishMode = prefs[Keys.SURFACE_FINISH_MODE] ?: com.example.data.model.SurfaceFinishMode.THEME_DEFAULT.name,
            accentOverride = prefs[Keys.ACCENT_OVERRIDE] ?: com.example.data.model.AccentOverride.THEME_DEFAULT.name,
            gradientIntensity = prefs[Keys.GRADIENT_INTENSITY] ?: 0.72f,
            cardCornerRadiusDp = prefs[Keys.CARD_CORNER_RADIUS_DP] ?: 22f,
            lockOverlayStyle = prefs[Keys.LOCK_OVERLAY_STYLE] ?: com.example.data.model.LockOverlayStyle.CLASSIC.name
        )
    }

    suspend fun setThemePreset(preset: AppThemePreset) {
        context.dataStore.edit { it[Keys.THEME_PRESET] = preset.name }
    }

    suspend fun setDarkModeOverride(override: Boolean?) {
        context.dataStore.edit {
            when (override) {
                true -> it[Keys.DARK_MODE] = "DARK"
                false -> it[Keys.DARK_MODE] = "LIGHT"
                null -> it.remove(Keys.DARK_MODE)
            }
        }
    }

    suspend fun setUiFont(font: UiFontOption) {
        context.dataStore.edit { it[Keys.UI_FONT] = font.name }
    }

    suspend fun setArabicFont(font: ArabicFontOption) {
        context.dataStore.edit { it[Keys.ARABIC_FONT] = font.name }
    }

    suspend fun setFontSizes(arabicSp: Float, translationSp: Float) {
        context.dataStore.edit {
            it[Keys.ARABIC_FONT_SIZE] = arabicSp.coerceIn(18f, 44f)
            it[Keys.TRANSLATION_FONT_SIZE] = translationSp.coerceIn(12f, 24f)
        }
    }

    suspend fun setShowTranslationInReader(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun updateLocation(lat: Double, lon: Double, city: String) {
        context.dataStore.edit {
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.CITY_NAME] = city
            it[Keys.LOCATION_CONFIGURED] = true
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALCULATION_METHOD] = method.name }
    }

    suspend fun setAsrMadhab(madhab: AsrMadhab) {
        context.dataStore.edit { it[Keys.ASR_MADHAB] = madhab.name }
    }

    suspend fun setNotifications(enabled: Boolean, minutesBefore: Int) {
        context.dataStore.edit {
            it[Keys.NOTIFICATIONS_ENABLED] = enabled
            it[Keys.REMINDER_MINUTES] = minutesBefore.coerceIn(0, 30)
        }
    }

    suspend fun setBlockerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BLOCKER_ENABLED] = enabled }
    }

    suspend fun setLockMode(mode: LockMode) {
        context.dataStore.edit { it[Keys.LOCK_MODE] = mode.name }
    }

    suspend fun toggleLockedPrayer(prayer: PrayerType) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.LOCKED_PRAYERS] ?: PrayerType.ordered.map { it.name }.toSet()).toMutableSet()
            if (current.contains(prayer.name)) {
                current.remove(prayer.name)
            } else {
                current.add(prayer.name)
            }
            prefs[Keys.LOCKED_PRAYERS] = current
        }
    }

    suspend fun setRequireMatForHardLock(requireMat: Boolean) {
        context.dataStore.edit { it[Keys.REQUIRE_MAT_HARD_LOCK] = requireMat }
    }

    suspend fun setLockWindowMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.LOCK_WINDOW_MINUTES] = minutes.coerceIn(10, 120) }
    }

    suspend fun setActiveLock(prayer: PrayerType?, epochDay: Long) {
        context.dataStore.edit {
            if (prayer == null) {
                it.remove(Keys.ACTIVE_LOCK_PRAYER)
                it[Keys.ACTIVE_LOCK_EPOCH_DAY] = 0L
                it[Keys.SNOOZE_UNTIL] = 0L
            } else {
                it[Keys.ACTIVE_LOCK_PRAYER] = prayer.name
                it[Keys.ACTIVE_LOCK_EPOCH_DAY] = epochDay
                it[Keys.SNOOZE_UNTIL] = 0L
            }
        }
    }

    suspend fun snoozeActiveLock(minutes: Int) {
        context.dataStore.edit {
            it[Keys.SNOOZE_UNTIL] = System.currentTimeMillis() + minutes * 60_000L
        }
    }

    suspend fun setPrayerMatReference(imagePath: String?, signature: String?) {
        context.dataStore.edit {
            if (imagePath == null) it.remove(Keys.PRAYER_MAT_PATH) else it[Keys.PRAYER_MAT_PATH] = imagePath
            if (signature == null) it.remove(Keys.PRAYER_MAT_SIGNATURE) else it[Keys.PRAYER_MAT_SIGNATURE] = signature
        }
    }

    suspend fun setLastReadQuran(surah: Int, ayah: Int) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = surah
            it[Keys.LAST_READ_AYAH] = ayah
        }
    }

    suspend fun setActiveTranslationEdition(editionId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_TRANSLATION_EDITION] = editionId }
    }

    suspend fun setActiveReciterId(reciterId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_RECITER_ID] = reciterId }
    }

    suspend fun updateBestSalahStreakIfHigher(streak: Int) {
        context.dataStore.edit {
            val current = it[Keys.BEST_SALAH_STREAK] ?: 0
            if (streak > current) {
                it[Keys.BEST_SALAH_STREAK] = streak
            }
        }
    }

    suspend fun restoreFromBackup(snapshot: UserPreferences) {
        context.dataStore.edit {
            it[Keys.THEME_PRESET] = snapshot.themePreset
            when (snapshot.darkModeOverride) {
                true -> it[Keys.DARK_MODE] = "DARK"
                false -> it[Keys.DARK_MODE] = "LIGHT"
                null -> it.remove(Keys.DARK_MODE)
            }
            it[Keys.UI_FONT] = snapshot.uiFont
            it[Keys.ARABIC_FONT] = snapshot.arabicFont
            it[Keys.ARABIC_FONT_SIZE] = snapshot.arabicFontSizeSp
            it[Keys.TRANSLATION_FONT_SIZE] = snapshot.translationFontSizeSp
            it[Keys.SHOW_TRANSLATION] = snapshot.showTranslationInReader
            it[Keys.SHOW_TRANSLITERATION_ZIKR] = snapshot.showTransliterationInZikr
            it[Keys.LATITUDE] = snapshot.latitude
            it[Keys.LONGITUDE] = snapshot.longitude
            it[Keys.CITY_NAME] = snapshot.cityName
            it[Keys.LOCATION_CONFIGURED] = snapshot.locationConfigured
            it[Keys.CALCULATION_METHOD] = snapshot.calculationMethod
            it[Keys.ASR_MADHAB] = snapshot.asrMadhab
            it[Keys.REMINDER_MINUTES] = snapshot.reminderMinutesBefore
            it[Keys.NOTIFICATIONS_ENABLED] = snapshot.notificationsEnabled
            it[Keys.BLOCKER_ENABLED] = snapshot.blockerEnabled
            it[Keys.LOCK_MODE] = snapshot.lockMode
            it[Keys.LOCKED_PRAYERS] = snapshot.lockedPrayers
            it[Keys.LOCK_WINDOW_MINUTES] = snapshot.lockWindowMinutes
            it[Keys.REQUIRE_MAT_HARD_LOCK] = snapshot.requireMatForHardLock
            it[Keys.LAST_READ_SURAH] = snapshot.lastReadSurah
            it[Keys.LAST_READ_AYAH] = snapshot.lastReadAyah
            it[Keys.ACTIVE_TRANSLATION_EDITION] = snapshot.activeTranslationEdition
            it[Keys.ACTIVE_RECITER_ID] = snapshot.activeReciterId
            it[Keys.BEST_SALAH_STREAK] = snapshot.bestSalahStreak
            it[Keys.WIDGET_THEME_STYLE] = snapshot.widgetThemeStyle
            it[Keys.SELECTED_WIDGET_ZIKR_ID] = snapshot.selectedWidgetZikrId
            it[Keys.WIDGET_SHOW_HIJRI] = snapshot.widgetShowHijriDate
            it[Keys.WIDGET_SHOW_ARABIC] = snapshot.widgetShowArabicNames
            it[Keys.WIDGET_SHOW_STREAK] = snapshot.widgetShowStreakBadge
            it[Keys.WIDGET_SHOW_ZIKR_TRANSLIT] = snapshot.widgetShowZikrTransliteration
            it[Keys.WIDGET_DAILY_AYAH_INDEX] = snapshot.widgetDailyAyahIndex
            it[Keys.CIRCLE_DISPLAY_NAME] = snapshot.circleDisplayName
            it[Keys.SURFACE_FINISH_MODE] = snapshot.surfaceFinishMode
            it[Keys.ACCENT_OVERRIDE] = snapshot.accentOverride
            it[Keys.GRADIENT_INTENSITY] = snapshot.gradientIntensity
            it[Keys.CARD_CORNER_RADIUS_DP] = snapshot.cardCornerRadiusDp
            it[Keys.LOCK_OVERLAY_STYLE] = snapshot.lockOverlayStyle
        }
    }

    suspend fun setWidgetThemeStyle(style: WidgetThemeStyle) {
        context.dataStore.edit { it[Keys.WIDGET_THEME_STYLE] = style.name }
    }

    suspend fun setSelectedWidgetZikrId(azkaarId: Long) {
        context.dataStore.edit { it[Keys.SELECTED_WIDGET_ZIKR_ID] = azkaarId }
    }

    suspend fun setWidgetDisplayOptions(
        showHijri: Boolean,
        showArabic: Boolean,
        showStreak: Boolean,
        showZikrTranslit: Boolean
    ) {
        context.dataStore.edit {
            it[Keys.WIDGET_SHOW_HIJRI] = showHijri
            it[Keys.WIDGET_SHOW_ARABIC] = showArabic
            it[Keys.WIDGET_SHOW_STREAK] = showStreak
            it[Keys.WIDGET_SHOW_ZIKR_TRANSLIT] = showZikrTranslit
        }
    }

    suspend fun advanceWidgetDailyAyah(totalOptions: Int) {
        context.dataStore.edit {
            val cur = it[Keys.WIDGET_DAILY_AYAH_INDEX] ?: 0
            it[Keys.WIDGET_DAILY_AYAH_INDEX] = if (totalOptions > 0) (cur + 1) % totalOptions else 0
        }
    }

    suspend fun setCircleDisplayName(name: String) {
        context.dataStore.edit {
            it[Keys.CIRCLE_DISPLAY_NAME] = name.trim().take(40)
        }
    }

    suspend fun setSurfaceFinishMode(mode: com.example.data.model.SurfaceFinishMode) {
        context.dataStore.edit { it[Keys.SURFACE_FINISH_MODE] = mode.name }
    }

    suspend fun setAccentOverride(accent: com.example.data.model.AccentOverride) {
        context.dataStore.edit { it[Keys.ACCENT_OVERRIDE] = accent.name }
    }

    suspend fun setGradientIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.GRADIENT_INTENSITY] = intensity.coerceIn(0f, 1f) }
    }

    suspend fun setCardCornerRadiusDp(radiusDp: Float) {
        context.dataStore.edit { it[Keys.CARD_CORNER_RADIUS_DP] = radiusDp.coerceIn(10f, 30f) }
    }

    suspend fun setLockOverlayStyle(style: com.example.data.model.LockOverlayStyle) {
        context.dataStore.edit { it[Keys.LOCK_OVERLAY_STYLE] = style.name }
    }
}
