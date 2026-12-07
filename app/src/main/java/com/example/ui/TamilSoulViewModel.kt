package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.EmergencyMessage
import com.example.data.EmergencyMessageRepository
import com.example.hardware.GpsResult
import com.example.hardware.HapticFeedbackHelper
import com.example.hardware.MeshChainManager
import com.example.hardware.MeshCheckResult
import com.example.hardware.OfflineGpsManager
import com.example.hardware.WalkieAudioController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WalkieUiState {
    data object Ready : WalkieUiState
    data class Talking(val channel: Int) : WalkieUiState
    data class Sent(val channel: Int) : WalkieUiState
    data object MicPermissionRequired : WalkieUiState
}

sealed interface GpsUiState {
    data object NotYet : GpsUiState
    data object Loading : GpsUiState
    data class Fixed(
        val latitude: Double,
        val longitude: Double,
        val provider: String,
        val accuracyMeters: Float?
    ) : GpsUiState

    data object PermissionDenied : GpsUiState
    data object LocationDisabled : GpsUiState
    data object Unavailable : GpsUiState
}

sealed interface MeshUiState {
    data object Checking : MeshUiState
    data class Active(val result: MeshCheckResult) : MeshUiState
}

data class TamilSoulUiState(
    val isShieldOn: Boolean = false,
    val selectedChannel: Int = 8,
    val walkieState: WalkieUiState = WalkieUiState.Ready,
    val micLevel: Float = 0f,
    val gpsState: GpsUiState = GpsUiState.NotYet,
    val meshState: MeshUiState = MeshUiState.Checking,
    val sosActive: Boolean = false,
    val sosMessageText: String? = null,
    val messageDraft: String = "",
    val savedMessages: List<EmergencyMessage> = emptyList(),
    val snackbarEvent: String? = null
)

class TamilSoulViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = EmergencyMessageRepository(appContext)
    private val gpsManager = OfflineGpsManager(appContext)
    private val walkieAudio = WalkieAudioController(appContext)
    private val meshManager = MeshChainManager(appContext)
    private val haptics = HapticFeedbackHelper(appContext)

    private val _walkieState = MutableStateFlow<WalkieUiState>(WalkieUiState.Ready)
    private val _gpsState = MutableStateFlow<GpsUiState>(GpsUiState.NotYet)
    private val _meshState = MutableStateFlow<MeshUiState>(MeshUiState.Checking)
    private val _sosActive = MutableStateFlow(false)
    private val _sosMessageText = MutableStateFlow<String?>(null)
    private val _messageDraft = MutableStateFlow("")
    private val _snackbarEvent = MutableStateFlow<String?>(null)

    private var timedWalkieJob: Job? = null

    val uiState: StateFlow<TamilSoulUiState> = combine(
        repository.shieldEnabledFlow,
        repository.selectedChannelFlow,
        _walkieState,
        walkieAudio.micLevel,
        _gpsState,
        _meshState,
        _sosActive,
        _sosMessageText,
        _messageDraft,
        repository.messagesFlow,
        _snackbarEvent
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        TamilSoulUiState(
            isShieldOn = values[0] as Boolean,
            selectedChannel = values[1] as Int,
            walkieState = values[2] as WalkieUiState,
            micLevel = values[3] as Float,
            gpsState = values[4] as GpsUiState,
            meshState = values[5] as MeshUiState,
            sosActive = values[6] as Boolean,
            sosMessageText = values[7] as String?,
            messageDraft = values[8] as String,
            savedMessages = values[9] as List<EmergencyMessage>,
            snackbarEvent = values[10] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TamilSoulUiState()
    )

    init {
        checkMesh()
    }

    fun hasMicPermission(): Boolean = walkieAudio.hasMicPermission()
    fun hasLocationPermission(): Boolean = gpsManager.hasLocationPermission()

    fun selectChannel(channel: Int) {
        haptics.tapPulse(25L)
        viewModelScope.launch {
            repository.setSelectedChannel(channel)
        }
    }

    fun startHoldToTalk() {
        if (!walkieAudio.hasMicPermission()) {
            _walkieState.value = WalkieUiState.MicPermissionRequired
            return
        }
        timedWalkieJob?.cancel()
        haptics.tapPulse(40L)
        val ch = uiState.value.selectedChannel
        _walkieState.value = WalkieUiState.Talking(ch)
        walkieAudio.startTransmit(viewModelScope)
    }

    fun releaseHoldToTalk() {
        val current = _walkieState.value
        if (current !is WalkieUiState.Talking) return
        walkieAudio.stopTransmit()
        haptics.tapPulse(30L)
        _walkieState.value = WalkieUiState.Sent(current.channel)
    }

    fun triggerQuickTalk() {
        if (!walkieAudio.hasMicPermission()) {
            _walkieState.value = WalkieUiState.MicPermissionRequired
            return
        }
        timedWalkieJob?.cancel()
        val ch = uiState.value.selectedChannel
        haptics.tapPulse(45L)
        _walkieState.value = WalkieUiState.Talking(ch)
        walkieAudio.startTransmit(viewModelScope)
        timedWalkieJob = viewModelScope.launch {
            delay(1500L)
            walkieAudio.stopTransmit()
            _walkieState.value = WalkieUiState.Sent(ch)
        }
    }

    fun onMicPermissionResult(granted: Boolean) {
        if (granted) {
            triggerQuickTalk()
        } else {
            _walkieState.value = WalkieUiState.MicPermissionRequired
        }
    }

    fun fetchOfflineLocation() {
        if (!gpsManager.hasLocationPermission()) {
            _gpsState.value = GpsUiState.PermissionDenied
            return
        }
        haptics.tapPulse(35L)
        _gpsState.value = GpsUiState.Loading
        viewModelScope.launch {
            when (val result = gpsManager.fetchCurrentLocation()) {
                is GpsResult.Success -> {
                    _gpsState.value = GpsUiState.Fixed(
                        latitude = result.latitude,
                        longitude = result.longitude,
                        provider = result.provider,
                        accuracyMeters = result.accuracyMeters
                    )
                }
                GpsResult.PermissionDenied -> _gpsState.value = GpsUiState.PermissionDenied
                GpsResult.LocationDisabled -> _gpsState.value = GpsUiState.LocationDisabled
                GpsResult.Unavailable -> _gpsState.value = GpsUiState.Unavailable
            }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            fetchOfflineLocation()
        } else {
            _gpsState.value = GpsUiState.PermissionDenied
        }
    }

    fun checkMesh() {
        haptics.tapPulse(35L)
        _meshState.value = MeshUiState.Checking
        viewModelScope.launch {
            val result = meshManager.checkMesh(shieldEnabled = uiState.value.isShieldOn)
            _meshState.value = MeshUiState.Active(result)
        }
    }

    fun setShieldEnabled(enabled: Boolean) {
        haptics.tapPulse(if (enabled) 70L else 35L)
        viewModelScope.launch {
            repository.setShieldEnabled(enabled)
            checkMesh()
        }
    }

    fun triggerSos(customNote: String? = null) {
        haptics.sosPulse()
        _sosActive.value = true
        val noteToAttach = customNote ?: uiState.value.savedMessages.firstOrNull()?.text
        _sosMessageText.value = noteToAttach
    }

    fun clearSos() {
        haptics.tapPulse(30L)
        _sosActive.value = false
        _sosMessageText.value = null
    }

    fun buildSosSharePayload(): String {
        val state = uiState.value
        val coordsPart = when (val gps = state.gpsState) {
            is GpsUiState.Fixed -> "Location: https://maps.google.com/?q=${gps.latitude},${gps.longitude} (${
                String.format("%.4f", gps.latitude)
            }, ${String.format("%.4f", gps.longitude)})"
            else -> "Location: Offline / Pending"
        }
        val notePart = state.sosMessageText?.let { "\nMessage: $it" } ?: ""
        val modePart = if (state.isShieldOn) "Mode: ROBOT SHIELD ON (100% Offline)" else "Mode: MANITHAN"
        return "🆘 TAMIL SOUL OS - SOS EMERGENCY!\n$coordsPart\n$modePart$notePart"
    }

    fun updateMessageDraft(value: String) {
        _messageDraft.value = value
    }

    fun saveEmergencyMessage() {
        val trimmed = _messageDraft.value.trim()
        if (trimmed.isEmpty()) {
            haptics.tapPulse(60L)
            _snackbarEvent.value = appContext.getString(R.string.msg_blank_error)
            return
        }
        haptics.tapPulse(40L)
        viewModelScope.launch {
            repository.saveMessage(trimmed)
            _messageDraft.value = ""
            _snackbarEvent.value = appContext.getString(R.string.msg_saved_toast)
        }
    }

    fun deleteEmergencyMessage(id: String) {
        haptics.tapPulse(25L)
        viewModelScope.launch {
            repository.deleteMessage(id)
        }
    }

    fun consumeSnackbar() {
        _snackbarEvent.value = null
    }

    override fun onCleared() {
        walkieAudio.stopTransmit()
        meshManager.stopNsd()
        super.onCleared()
    }
}
