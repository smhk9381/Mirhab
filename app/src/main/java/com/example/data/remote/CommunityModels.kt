package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CircleType(val label: String, val prefix: String) {
    FAMILY("Family", "FAM"),
    COMMUNITY("Community", "COM");

    companion object {
        fun fromRaw(raw: String?): CircleType =
            entries.firstOrNull { it.name == raw } ?: FAMILY
    }
}

@Keep
@IgnoreExtraProperties
data class CircleMemberStats(
    val uid: String = "",
    val displayName: String = "Member",
    val salahStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val todaySalahCount: Long = 0L,
    val totalPrayersLogged: Long = 0L,
    val todayDeedsCount: Long = 0L,
    val zikrTodayCount: Long = 0L,
    val gardenPlantCount: Long = 0L,
    val gardenTierLabel: String = "Sprout Courtyard",
    val syncedEpochDay: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CircleDocument(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val circleType: String = CircleType.FAMILY.name,
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val memberStats: Map<String, CircleMemberStats> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedType: CircleType
        get() = CircleType.fromRaw(circleType)
}

data class LocalWorshipStatsSnapshot(
    val displayName: String,
    val salahStreak: Int,
    val bestStreak: Int,
    val todaySalahCount: Int,
    val totalPrayersLogged: Int,
    val todayDeedsCount: Int,
    val zikrTodayCount: Int,
    val gardenPlantCount: Int,
    val gardenTierLabel: String,
    val syncedEpochDay: Long
)
