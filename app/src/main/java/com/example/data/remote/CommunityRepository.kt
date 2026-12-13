package com.example.data.remote

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.security.SecureRandom

class CommunityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val random = SecureRandom()

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Circles.")
    }

    fun observeCirclesForUser(userId: String): Flow<List<CircleDocument>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return flow {
            val path = "circles"
            emitAll(
                db.collection(path)
                    .whereArrayContains("memberUids", userId)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            CircleDocument::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val exceptionToLog = firestoreError ?: (error as? Exception)
                        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                        }
                        throw error
                    }
            )
        }
    }

    suspend fun createCircle(
        rawName: String,
        circleType: CircleType,
        localStats: LocalWorshipStatsSnapshot
    ): Result<String> {
        var docPath = "circles"
        return try {
            val uid = requireUserId()
            val cleanName = rawName.trim().take(40)
            require(cleanName.length in 2..40) { "Circle name must be between 2 and 40 characters." }

            val code = generateUniqueCode(circleType.prefix)
            val docRef = db.collection("circles").document(code)
            docPath = docRef.path

            val statsPayload = buildStatsMap(uid, localStats)
            val payload = mapOf(
                "code" to code,
                "name" to cleanName,
                "circleType" to circleType.name,
                "ownerId" to uid,
                "memberUids" to listOf(uid),
                "memberStats" to mapOf(uid to statsPayload),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).awaitResult()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinCircle(
        rawCode: String,
        existingCircleCodes: Set<String>,
        localStats: LocalWorshipStatsSnapshot
    ): Result<String> {
        val code = rawCode.trim().uppercase()
        var docPath = "circles/$code"
        return try {
            val uid = requireUserId()
            require(code.length in 5..20 && code.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                "Enter a valid code (5–20 letters, numbers, or dashes)."
            }
            if (existingCircleCodes.contains(code)) {
                return Result.failure(IllegalStateException("You are already a member of $code."))
            }

            val docRef = db.collection("circles").document(code)
            docPath = docRef.path
            val statsPayload = buildStatsMap(uid, localStats)
            docRef.update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "memberStats.$uid" to statsPayload,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitResult()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            val friendly = when (e.code) {
                FirebaseFirestoreException.Code.NOT_FOUND ->
                    IllegalStateException("No circle found with code \"$code\". Check the code and try again.", e)
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    IllegalStateException("Could not join \"$code\". The circle may be full or you are already a member.", e)
                else -> e
            }
            Result.failure(friendly)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncStatsToCircles(
        circleCodes: List<String>,
        localStats: LocalWorshipStatsSnapshot
    ): Result<Int> {
        if (circleCodes.isEmpty()) return Result.success(0)
        return try {
            val uid = requireUserId()
            val statsPayload = buildStatsMap(uid, localStats)
            var synced = 0
            for (code in circleCodes) {
                val docRef = db.collection("circles").document(code)
                try {
                    docRef.update(
                        mapOf(
                            "memberStats.$uid" to statsPayload,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).awaitResult()
                    synced++
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.UPDATE, docRef.path)
                }
            }
            Result.success(synced)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "circles")
            Result.failure(e)
        }
    }

    suspend fun renameCircle(circleCode: String, rawNewName: String): Result<Unit> {
        val docPath = "circles/$circleCode"
        return try {
            requireUserId()
            val cleanName = rawNewName.trim().take(40)
            require(cleanName.length in 2..40) { "Circle name must be between 2 and 40 characters." }
            db.collection("circles").document(circleCode).update(
                mapOf(
                    "name" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitResult()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun leaveOrDeleteCircle(circle: CircleDocument): Result<Boolean> {
        val docPath = "circles/${circle.code}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("circles").document(circle.code)
            if (circle.ownerId == uid) {
                docRef.delete().awaitResult()
                Result.success(true)
            } else {
                docRef.update(
                    mapOf(
                        "memberUids" to FieldValue.arrayRemove(uid),
                        "memberStats.$uid" to FieldValue.delete(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).awaitResult()
                Result.success(false)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun buildStatsMap(uid: String, stats: LocalWorshipStatsSnapshot): Map<String, Any> {
        val cleanName = stats.displayName.trim().ifBlank { "Member" }.take(40)
        val cleanTier = stats.gardenTierLabel.trim().ifBlank { "Sprout Courtyard" }.take(40)
        return mapOf(
            "uid" to uid,
            "displayName" to cleanName,
            "salahStreak" to stats.salahStreak.coerceAtLeast(0).toLong(),
            "bestStreak" to stats.bestStreak.coerceAtLeast(0).toLong(),
            "todaySalahCount" to stats.todaySalahCount.coerceIn(0, 5).toLong(),
            "totalPrayersLogged" to stats.totalPrayersLogged.coerceAtLeast(0).toLong(),
            "todayDeedsCount" to stats.todayDeedsCount.coerceAtLeast(0).toLong(),
            "zikrTodayCount" to stats.zikrTodayCount.coerceAtLeast(0).toLong(),
            "gardenPlantCount" to stats.gardenPlantCount.coerceAtLeast(0).toLong(),
            "gardenTierLabel" to cleanTier,
            "syncedEpochDay" to stats.syncedEpochDay.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    private fun generateUniqueCode(prefix: String): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = buildString {
            repeat(6) {
                append(alphabet[random.nextInt(alphabet.length)])
            }
        }
        return "$prefix-$suffix"
    }
}
