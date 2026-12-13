package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.CircleDocument
import com.example.data.remote.CircleType
import com.example.data.remote.CommunityRepository
import com.example.data.remote.LocalWorshipStatsSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CirclesUiState {
    data object Loading : CirclesUiState
    data class Success(val circles: List<CircleDocument>) : CirclesUiState
    data class Error(val message: String) : CirclesUiState
}

class CommunityViewModel(
    private val repository: CommunityRepository,
    private val currentUserId: String
) : ViewModel() {

    val circlesState: StateFlow<CirclesUiState> = repository.observeCirclesForUser(currentUserId)
        .map<List<CircleDocument>, CirclesUiState> { CirclesUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing circles", rootError)
            emit(CirclesUiState.Error(rootError.localizedMessage ?: "Failed to load circles"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CirclesUiState.Loading
        )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private var lastSyncedSignature: String? = null

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun createCircle(
        name: String,
        circleType: CircleType,
        localStats: LocalWorshipStatsSnapshot
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createCircle(name, circleType, localStats).fold(
                onSuccess = { code ->
                    _feedbackMessage.value = "${circleType.label} circle created • Share code: $code"
                },
                onFailure = { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Could not create circle"
                }
            )
            _isBusy.value = false
        }
    }

    fun joinCircle(
        code: String,
        localStats: LocalWorshipStatsSnapshot
    ) {
        val currentCodes = (circlesState.value as? CirclesUiState.Success)
            ?.circles?.map { it.code }?.toSet() ?: emptySet()
        viewModelScope.launch {
            _isBusy.value = true
            repository.joinCircle(code, currentCodes, localStats).fold(
                onSuccess = { joinedCode ->
                    _feedbackMessage.value = "Joined circle $joinedCode"
                },
                onFailure = { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Could not join circle"
                }
            )
            _isBusy.value = false
        }
    }

    fun syncStatsManually(localStats: LocalWorshipStatsSnapshot) {
        val circles = (circlesState.value as? CirclesUiState.Success)?.circles.orEmpty()
        if (circles.isEmpty()) {
            _feedbackMessage.value = "Create or join a Family or Community circle first"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.syncStatsToCircles(circles.map { it.code }, localStats).fold(
                onSuccess = { count ->
                    lastSyncedSignature = signatureFor(circles.map { it.code }, localStats)
                    _feedbackMessage.value = "Stats synced to $count circle${if (count == 1) "" else "s"}"
                },
                onFailure = { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Failed to sync stats"
                }
            )
            _isBusy.value = false
        }
    }

    fun autoSyncIfNeeded(localStats: LocalWorshipStatsSnapshot) {
        val circles = (circlesState.value as? CirclesUiState.Success)?.circles.orEmpty()
        if (circles.isEmpty()) return
        val codes = circles.map { it.code }
        val sig = signatureFor(codes, localStats)
        if (sig == lastSyncedSignature) return
        lastSyncedSignature = sig
        viewModelScope.launch {
            repository.syncStatsToCircles(codes, localStats)
        }
    }

    fun renameCircle(circleCode: String, newName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.renameCircle(circleCode, newName).fold(
                onSuccess = { _feedbackMessage.value = "Circle renamed" },
                onFailure = { e -> _feedbackMessage.value = e.localizedMessage ?: "Rename failed" }
            )
            _isBusy.value = false
        }
    }

    fun leaveOrDeleteCircle(circle: CircleDocument) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.leaveOrDeleteCircle(circle).fold(
                onSuccess = { deleted ->
                    _feedbackMessage.value = if (deleted) {
                        "Deleted circle \"${circle.name}\""
                    } else {
                        "Left circle \"${circle.name}\""
                    }
                },
                onFailure = { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Action failed"
                }
            )
            _isBusy.value = false
        }
    }

    private fun signatureFor(codes: List<String>, s: LocalWorshipStatsSnapshot): String {
        return "${codes.sorted().joinToString(",")}|${s.displayName}|${s.salahStreak}|${s.bestStreak}|${s.todaySalahCount}|${s.totalPrayersLogged}|${s.todayDeedsCount}|${s.zikrTodayCount}|${s.gardenPlantCount}|${s.syncedEpochDay}"
    }

    private companion object {
        const val TAG = "CommunityVM"
    }
}
