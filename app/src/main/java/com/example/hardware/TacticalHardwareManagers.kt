package com.example.hardware

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.CancellationSignal
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.math.sqrt

sealed interface GpsResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val provider: String,
        val accuracyMeters: Float?
    ) : GpsResult

    data object PermissionDenied : GpsResult
    data object LocationDisabled : GpsResult
    data object Unavailable : GpsResult
}

class OfflineGpsManager(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): GpsResult = withContext(Dispatchers.Main) {
        if (!hasLocationPermission()) {
            return@withContext GpsResult.PermissionDenied
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext GpsResult.Unavailable

        val gpsEnabled = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !networkEnabled) {
            // Try cached last known location even if providers were just toggled off
            val cached = getBestLastKnownLocation(lm)
            if (cached != null) {
                return@withContext GpsResult.Success(
                    latitude = cached.latitude,
                    longitude = cached.longitude,
                    provider = "${cached.provider ?: "cached"} (cached)",
                    accuracyMeters = if (cached.hasAccuracy()) cached.accuracy else null
                )
            }
            return@withContext GpsResult.LocationDisabled
        }

        val preferredProvider = if (gpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
        val freshLocation = awaitSingleFix(lm, preferredProvider) ?: getBestLastKnownLocation(lm)

        if (freshLocation != null) {
            GpsResult.Success(
                latitude = freshLocation.latitude,
                longitude = freshLocation.longitude,
                provider = freshLocation.provider ?: preferredProvider,
                accuracyMeters = if (freshLocation.hasAccuracy()) freshLocation.accuracy else null
            )
        } else {
            GpsResult.Unavailable
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun awaitSingleFix(
        lm: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        val cancellationSignal = CancellationSignal()
        cont.invokeOnCancellation { cancellationSignal.cancel() }

        runCatching {
            LocationManagerCompat.getCurrentLocation(
                lm,
                provider,
                cancellationSignal,
                ContextCompat.getMainExecutor(context)
            ) { location ->
                if (cont.isActive) {
                    cont.resume(location)
                }
            }
        }.onFailure {
            if (cont.isActive) {
                cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || loc.time > best.time) {
                best = loc
            }
        }
        return best
    }
}

class WalkieAudioController(private val context: Context) {

    private var recordJob: Job? = null
    private val _micLevel = MutableStateFlow(0f)
    val micLevel: StateFlow<Float> = _micLevel.asStateFlow()

    fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun startTransmit(scope: CoroutineScope) {
        stopTransmit()
        if (!hasMicPermission()) return

        recordJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) return@launch

            val bufferSize = minBuf.coerceAtLeast(2048)
            var recorder: AudioRecord? = null
            try {
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    return@launch
                }
                recorder.startRecording()
                val samples = ShortArray(bufferSize / 2)
                while (isActive) {
                    val readCount = recorder.read(samples, 0, samples.size)
                    if (readCount > 0) {
                        var sumSquares = 0.0
                        for (i in 0 until readCount) {
                            val s = samples[i].toDouble()
                            sumSquares += s * s
                        }
                        val rms = sqrt(sumSquares / readCount) / 8000.0
                        _micLevel.value = rms.toFloat().coerceIn(0.08f, 1f)
                    } else {
                        delay(40)
                    }
                }
            } catch (_: Throwable) {
                _micLevel.value = 0.2f
            } finally {
                runCatching { recorder?.stop() }
                runCatching { recorder?.release() }
                _micLevel.value = 0f
            }
        }
    }

    fun stopTransmit() {
        recordJob?.cancel()
        recordJob = null
        _micLevel.value = 0f
    }
}

data class MeshCheckResult(
    val wifiEnabled: Boolean,
    val internetConnected: Boolean,
    val nearbyPeersDetected: Int,
    val localNodeActive: Boolean
)

class MeshChainManager(private val context: Context) {

    private var nsdManager: NsdManager? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var registrationListener: NsdManager.RegistrationListener? = null

    suspend fun checkMesh(shieldEnabled: Boolean): MeshCheckResult = withContext(Dispatchers.IO) {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val wifiEnabled = runCatching { wifiManager?.isWifiEnabled ?: false }.getOrDefault(false)

        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = connectivityManager?.activeNetwork
        val caps = activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }
        val hasInternet = !shieldEnabled &&
            (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true)

        val discoveredPeers = probeLocalNsdPeers()

        MeshCheckResult(
            wifiEnabled = wifiEnabled,
            internetConnected = hasInternet,
            nearbyPeersDetected = discoveredPeers,
            localNodeActive = true
        )
    }

    private suspend fun probeLocalNsdPeers(): Int {
        val manager = context.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return 0
        nsdManager = manager
        stopNsd()

        var foundCount = 0
        val nsdServiceType = "_tamilsoul._tcp."
        val localServiceName = "TamilSoulNode_${Build.MODEL.take(8).replace(" ", "")}"

        val regInfo = NsdServiceInfo().apply {
            serviceName = localServiceName
            serviceType = nsdServiceType
            port = 44608
        }

        val regListener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo) {}
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo) {}
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
        }
        registrationListener = regListener

        val discListener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}
            override fun onServiceFound(service: NsdServiceInfo) {
                if (service.serviceName != localServiceName) {
                    foundCount += 1
                }
            }
            override fun onServiceLost(service: NsdServiceInfo) {}
            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
        }
        discoveryListener = discListener

        runCatching {
            manager.registerService(regInfo, NsdManager.PROTOCOL_DNS_SD, regListener)
            manager.discoverServices(nsdServiceType, NsdManager.PROTOCOL_DNS_SD, discListener)
        }

        delay(900)
        stopNsd()
        return foundCount
    }

    fun stopNsd() {
        val manager = nsdManager ?: return
        discoveryListener?.let { listener ->
            runCatching { manager.stopServiceDiscovery(listener) }
        }
        registrationListener?.let { listener ->
            runCatching { manager.unregisterService(listener) }
        }
        discoveryListener = null
        registrationListener = null
    }
}

class HapticFeedbackHelper(private val context: Context) {

    @Suppress("DEPRECATION")
    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun tapPulse(durationMs: Long = 45L) {
        val vibrator = getVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        runCatching {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    fun sosPulse() {
        val vibrator = getVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        runCatching {
            val timings = longArrayOf(0, 100, 80, 100, 80, 100, 160, 220, 80, 220)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
        }
    }
}
