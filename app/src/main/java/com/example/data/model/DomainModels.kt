package com.example.data.model

enum class PrayerType(
    val displayName: String,
    val arabicName: String,
    val orderIndex: Int
) {
    FAJR("Fajr", "الفجر", 0),
    DHUHR("Dhuhr", "الظهر", 1),
    ASR("Asr", "العصر", 2),
    MAGHRIB("Maghrib", "المغرب", 3),
    ISHA("Isha", "العشاء", 4);

    companion object {
        val ordered: List<PrayerType> = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
    }
}

enum class SalahStatus(val label: String) {
    PENDING("Pending"),
    ON_TIME("On Time"),
    LATE("Late"),
    MISSED("Missed");

    val isCompleted: Boolean
        get() = this == ON_TIME || this == LATE
}

enum class VerificationMethod {
    TAP,
    PRAYER_MAT
}

enum class LockMode(val label: String, val subtitle: String) {
    SOFT("Soft Lock", "Gentle reminder overlay with 5, 10, 15, or 20 min snooze"),
    HARD("Hard Lock", "Stays locked until you tap I Prayed or verify your prayer mat")
}

enum class AppThemePreset(
    val label: String,
    val subtitle: String,
    val isGlassDefault: Boolean = false,
    val badge: String = "Gradient"
) {
    EMERALD_SANCTUARY("Emerald Sanctuary", "Deep emerald, warm ivory & antique gold", false, "Signature"),
    FROSTED_JADE_GLASS("Frosted Jade Glass", "Translucent seafoam glass & luminous mint", true, "Glass"),
    AURORA_TWILIGHT("Aurora Twilight", "Sapphire-emerald glass & champagne gold", true, "Glass"),
    MADINAH_ROSE("Madinah Rose Gold", "Dusty rose quartz, pearl ivory & brass", false, "Gradient"),
    ROYAL_ANDALUS("Royal Andalus", "Deep lapis indigo, alabaster & burnished gold", false, "Gradient"),
    DESERT_PARCHMENT("Desert Oasis", "Sunlit amber sand, terracotta & olive leaf", false, "Warm"),
    MIDNIGHT_SLATE("Obsidian Gold", "Nocturnal frosted slate & radiant gold", true, "Glass"),
    MINIMAL_PAPER("Pearl Minimal", "Crisp warm alabaster & graphite ink", false, "Minimal")
}

enum class SurfaceFinishMode(val label: String, val subtitle: String) {
    THEME_DEFAULT("Auto", "Follows each palette's native glass or gradient style"),
    SOLID_SANCTUARY("Solid", "Clean opaque surfaces with crisp borders"),
    SOFT_GRADIENT("Gradient", "Multi-stop luminous card & backdrop gradients"),
    FROSTED_GLASS("Glass", "Translucent frosted panels with specular rim borders")
}

enum class AccentOverride(val label: String, val colorHex: Long?) {
    THEME_DEFAULT("Palette", null),
    EMERALD("Emerald", 0xFF0F7A4D),
    ANTIQUE_GOLD("Gold", 0xFFC89328),
    JADE_MINT("Jade", 0xFF149E88),
    SAPPHIRE("Sapphire", 0xFF215CA8),
    ROSE_COPPER("Rose", 0xFFA84C5C),
    AMBER_SUN("Amber", 0xFFC2642B)
}

enum class LockOverlayStyle(val label: String, val subtitle: String) {
    CLASSIC("Classic", "Prayer banner, time progress bar & I Prayed confirmation"),
    TASBIH_COUNTER("Tasbih counter", "Tap through dhikr repetitions right on the lock screen"),
    COUNTDOWN("Countdown", "Large live remaining-time timer for the current prayer"),
    TODAYS_PRAYERS("Today's prayers", "Full 5-prayer daily schedule with active prayer highlight"),
    TYPE_WALLAH("Type \"Wallah\"", "Type WALLAH to pledge before Allah that you have prayed"),
    PLEDGE_RING("Pledge ring", "Press and hold the glowing ring to confirm prayer"),
    QURAN_VERSE("Quran verse", "Reflect on a rotating Ayah before unlocking apps"),
    ISLAMIC_QUIZ("Islamic quiz", "Answer a Seerah or Salah question to confirm & unlock"),
    DUA_FOR_TODAY("Du'a for today", "Read a daily prophetic du'a with Arabic & translation")
}

enum class UiFontOption(val label: String) {
    CLASSIC_SERIF("Editorial Serif (Cormorant + Jakarta)"),
    MODERN_SANS("Modern Clean (Outfit + Inter)"),
    SOFT_GEOMETRIC("Balanced Sans (Plus Jakarta)")
}

enum class ArabicFontOption(val label: String) {
    AMIRI("Amiri (Classical Naskh)"),
    SCHEHERAZADE("Scheherazade New (Mushaf)"),
    NOTO_NASKH("Noto Naskh Arabic (Crisp)")
}

enum class CalculationMethod(
    val label: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutesAfterMaghrib: Int? = null
) {
    MWL("Muslim World League", 18.0, 17.0),
    ISNA("ISNA (North America)", 15.0, 15.0),
    EGYPTIAN("Egyptian General Authority", 19.5, 17.5),
    UMM_AL_QURA("Umm al-Qura (Makkah)", 18.5, 0.0, ishaFixedMinutesAfterMaghrib = 90),
    KARACHI("Univ. of Islamic Sciences, Karachi", 18.0, 18.0),
    TEHRAN("Institute of Geophysics, Tehran", 17.7, 14.0)
}

enum class AsrMadhab(val label: String, val shadowFactor: Double) {
    SHAFI("Standard (Shafi'i, Maliki, Hanbali)", 1.0),
    HANAFI("Hanafi", 2.0)
}

enum class HabitCategory(val label: String) {
    QURAN_STUDY("Quran Study"),
    ZIKR_ADHKAR("Zikr & Adhkar"),
    SELF_RESTRAINT("Refraining from Bad Deeds"),
    SUNNAH("Sunnah & Nafl"),
    CHARITY("Charity & Kindness"),
    FASTING("Voluntary Fasting"),
    CUSTOM("Custom Deed")
}

enum class GardenSourceType {
    SALAH,
    HABIT,
    ZIKR
}

enum class GardenSpecies(
    val label: String,
    val isTree: Boolean
) {
    OLIVE_TREE("Olive Tree", true),
    DATE_PALM("Date Palm", true),
    CYPRESS("Sanctuary Cypress", true),
    FIG_TREE("Fig Tree", true),
    JASMINE("White Jasmine", false),
    ROSE_BUSH("Damask Rose", false),
    POMEGRANATE_BLOOM("Pomegranate Blossom", false),
    WILDFLOWER("Meadow Wildflowers", false)
}

enum class GardenTier(
    val tierName: String,
    val minStreak: Int,
    val plotColumns: Int,
    val description: String
) {
    SPROUT_COURTYARD("Courtyard Sprout", 0, 1, "A quiet beginning — keep praying to expand your sanctuary"),
    FOUNTAIN_TERRACE("Stone Fountain Terrace", 5, 2, "Unlocked an octagonal courtyard fountain at 5+ Salah streak"),
    OLIVE_GROVE("Olive & Jasmine Grove", 15, 3, "Expanded terraced garden beds at 15+ Salah streak"),
    ARCHWAY_PAVILION("Archway Pavilion", 30, 4, "Carved stone Mihrab arches unlocked at 30+ Salah streak"),
    ILLUMINATED_OASIS("Illuminated Oasis", 75, 5, "Full illuminated oasis with golden lanterns at 75+ Salah streak");

    companion object {
        fun forStreak(streak: Int): GardenTier {
            return entries.lastOrNull { streak >= it.minStreak } ?: SPROUT_COURTYARD
        }
    }
}

data class DailyPrayerTimes(
    val dateEpochDay: Long,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
    val hijriDateFormatted: String
) {
    fun timeFor(prayer: PrayerType): Long = when (prayer) {
        PrayerType.FAJR -> fajrMillis
        PrayerType.DHUHR -> dhuhrMillis
        PrayerType.ASR -> asrMillis
        PrayerType.MAGHRIB -> maghribMillis
        PrayerType.ISHA -> ishaMillis
    }
}

data class InstalledAppInfo(
    val packageName: String,
    val appName: String
)

enum class WidgetThemeStyle(val label: String, val subtitle: String) {
    SANCTUARY_EMERALD("Sanctuary Emerald", "Deep emerald card with warm gold accents"),
    WARM_IVORY("Warm Ivory", "Cream parchment card with forest green ink"),
    MIDNIGHT_GOLD("Midnight Gold", "Obsidian slate card with antique gold"),
    DYNAMIC_SYSTEM("System Material", "Follows device wallpaper Material You colors")
}
