package com.meyastra.astrafit.tracking

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.meyastra.astrafit.MainActivity
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.GpsAccuracyMode
import com.meyastra.astrafit.domain.model.KilometerSplit
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.domain.model.SpeedZoneType
import com.meyastra.astrafit.tracking.coach.VoiceCoachManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Foreground Service (foregroundServiceType="location") that keeps GPS speed/route recording,
 * speed zone analytics, voice coaching, elapsed timer, and hardware step counting alive
 * when AstraFit is backgrounded or the screen is locked.
 */
class WorkoutTrackingService : Service(), SensorEventListener, WorkoutVoiceCallback {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null
    private var sensorManager: SensorManager? = null
    private var voiceCoach: VoiceCoachManager? = null
    private var hasStepSensorRegistered = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        voiceCoach = VoiceCoachManager(applicationContext)
        WorkoutTrackingEngine.setVoiceCallback(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_OR_RESUME -> {
                val activityType = intent.getStringExtra(EXTRA_ACTIVITY_TYPE)
                    ?: WorkoutTrackingEngine.sessionState.value.activityType
                startTrackingInForeground(activityType)
            }
            ACTION_PAUSE -> {
                pauseTracking()
            }
            ACTION_STOP -> {
                stopTrackingService()
            }
        }
        return START_STICKY
    }

    private fun startTrackingInForeground(activityType: String) {
        val isGym = activityType.equals("Gym", ignoreCase = true)
        val hasLoc = !isGym && hasLocationPermission()
        val gpsEnabled = !isGym && isGpsProviderEnabled()
        val hasStep = !isGym && registerStepSensorIfAvailable(activityType)

        if (WorkoutTrackingEngine.sessionState.value.trackerState == ActiveTrackerState.IDLE) {
            voiceCoach?.resetSession()
        }

        WorkoutTrackingEngine.markStarted(
            activityType = activityType,
            hasLocationPermission = hasLoc,
            hasHardwareStepSensor = hasStep,
            backgroundServiceActive = true,
            isGpsProviderEnabled = gpsEnabled
        )

        val notification = buildTrackingNotification(WorkoutTrackingEngine.sessionState.value)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val fgsType = if (hasLoc) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                } else {
                    0
                }
                ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unable to promote WorkoutTrackingService to foreground", e)
            stopSelf()
            return
        }

        if (hasLoc && !isGym) {
            attachLocationUpdates()
        }
        startTicker()
    }

    private fun pauseTracking() {
        detachLocationUpdates()
        unregisterStepSensor()
        WorkoutTrackingEngine.markPaused()
        updateNotification(WorkoutTrackingEngine.sessionState.value)
    }

    private fun stopTrackingService() {
        timerJob?.cancel()
        detachLocationUpdates()
        unregisterStepSensor()
        WorkoutTrackingEngine.markServiceStopped()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                val currentActivity = WorkoutTrackingEngine.sessionState.value.activityType
                if (!currentActivity.equals("Gym", ignoreCase = true)) {
                    WorkoutTrackingEngine.updateGpsProviderState(isGpsProviderEnabled())
                }
                WorkoutTrackingEngine.onTickSecond()
                val state = WorkoutTrackingEngine.sessionState.value
                if (state.totalWallSeconds % 2L == 0L || state.isAutoPaused) {
                    updateNotification(state)
                }
            }
        }
    }

    override fun onKilometerSplit(
        split: KilometerSplit,
        avgSpeedKmh: Double,
        avgPaceSecPerKm: Long,
        settings: SpeedSettings
    ) {
        val currentSession = WorkoutTrackingEngine.sessionState.value
        voiceCoach?.onKilometerCompleted(
            kilometerNumber = split.kilometerNumber,
            averageSpeedKmh = avgSpeedKmh,
            averagePaceSecPerKm = avgPaceSecPerKm,
            settings = settings,
            ghostActive = currentSession.ghostConfig.isActive,
            ghostDeltaMeters = currentSession.ghostDeltaMeters
        )
    }

    override fun onHalfKilometerAndGhostCue(
        halfKmMark: Double,
        avgSpeedKmh: Double,
        avgPaceSecPerKm: Long,
        ghostActive: Boolean,
        ghostDeltaMeters: Int,
        settings: SpeedSettings
    ) {
        voiceCoach?.onHalfKilometerAndGhostCue(
            halfKmMark = halfKmMark,
            averageSpeedKmh = avgSpeedKmh,
            averagePaceSecPerKm = avgPaceSecPerKm,
            ghostActive = ghostActive,
            ghostDeltaMeters = ghostDeltaMeters,
            settings = settings
        )
    }

    override fun onZoneEntered(zone: SpeedZoneType, nowMs: Long, settings: SpeedSettings) {
        voiceCoach?.onZoneChanged(zone, nowMs, settings)
    }

    override fun onPeriodicCue(
        currentSpeedKmh: Double,
        avgPaceSecPerKm: Long,
        nowMs: Long,
        settings: SpeedSettings
    ) {
        voiceCoach?.onPeriodicSpeedCue(currentSpeedKmh, avgPaceSecPerKm, nowMs, settings)
    }

    private fun isGpsProviderEnabled(): Boolean {
        val lm = getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return true
        return runCatching {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(true)
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private fun hasActivityRecognitionPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return true
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun registerStepSensorIfAvailable(activityType: String): Boolean {
        unregisterStepSensor()
        if (activityType.equals("Cycling", ignoreCase = true)) return false
        if (!hasActivityRecognitionPermission()) return false

        val mgr = sensorManager ?: return false
        val stepCounter = mgr.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (stepCounter != null) {
            val ok = mgr.registerListener(this, stepCounter, SensorManager.SENSOR_DELAY_UI)
            if (ok) {
                hasStepSensorRegistered = true
                return true
            }
        }

        val stepDetector = mgr.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        if (stepDetector != null) {
            val ok = mgr.registerListener(this, stepDetector, SensorManager.SENSOR_DELAY_UI)
            if (ok) {
                hasStepSensorRegistered = true
                return true
            }
        }
        return false
    }

    private fun unregisterStepSensor() {
        if (hasStepSensorRegistered) {
            runCatching { sensorManager?.unregisterListener(this) }
            hasStepSensorRegistered = false
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val sensorEvent = event ?: return
        when (sensorEvent.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val totalSteps = sensorEvent.values.firstOrNull()?.toLong() ?: return
                WorkoutTrackingEngine.onHardwareCumulativeSteps(totalSteps)
            }
            Sensor.TYPE_STEP_DETECTOR -> {
                WorkoutTrackingEngine.onHardwareSingleStepDetected()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    @SuppressLint("MissingPermission")
    private fun attachLocationUpdates() {
        try {
            detachLocationUpdates()
            val client = LocationServices.getFusedLocationProviderClient(applicationContext)
            fusedLocationClient = client

            val accuracyMode = WorkoutTrackingEngine.settings.value.gpsAccuracyMode
            val priority = when (accuracyMode) {
                GpsAccuracyMode.HIGH_ACCURACY -> Priority.PRIORITY_HIGH_ACCURACY
                GpsAccuracyMode.BALANCED -> Priority.PRIORITY_BALANCED_POWER_ACCURACY
                GpsAccuracyMode.BATTERY_SAVER -> Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }

            val request = LocationRequest.Builder(priority, accuracyMode.intervalMs)
                .setMinUpdateIntervalMillis(accuracyMode.minIntervalMs)
                .setMinUpdateDistanceMeters(accuracyMode.minDistanceMeters)
                .build()

            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.locations.forEach { loc ->
                        dispatchLocation(loc)
                    }
                }
            }
            locationCallback = callback
            client.requestLocationUpdates(request, callback, Looper.getMainLooper())

            client.lastLocation.addOnSuccessListener { lastLoc ->
                if (lastLoc != null) {
                    dispatchLocation(lastLoc)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to attach location updates in service", e)
        }
    }

    private fun dispatchLocation(loc: Location) {
        val speedAcc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && loc.hasSpeedAccuracy()) {
            loc.speedAccuracyMetersPerSecond
        } else {
            null
        }
        WorkoutTrackingEngine.onNewGpsLocation(
            lat = loc.latitude,
            lng = loc.longitude,
            speedMetersPerSec = if (loc.hasSpeed()) loc.speed else 0f,
            accuracyMeters = if (loc.hasAccuracy()) loc.accuracy else 15f,
            altitudeMeters = if (loc.hasAltitude()) loc.altitude else 0.0,
            hasAltitude = loc.hasAltitude(),
            hasSpeed = loc.hasSpeed(),
            speedAccuracyMetersPerSec = speedAcc,
            timestampMs = if (loc.time > 0L) loc.time else System.currentTimeMillis()
        )
    }

    private fun detachLocationUpdates() {
        val client = fusedLocationClient
        val callback = locationCallback
        if (client != null && callback != null) {
            runCatching { client.removeLocationUpdates(callback) }
        }
        locationCallback = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Active Workout Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live GPS speed, zone, distance, and duration while tracking in the background."
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(state: LiveGpsSessionState) {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        nm.notify(NOTIFICATION_ID, buildTrackingNotification(state))
    }

    private fun buildTrackingNotification(state: LiveGpsSessionState): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isPaused = state.trackerState == ActiveTrackerState.PAUSED
        val toggleActionIntent = Intent(this, WorkoutTrackingService::class.java).apply {
            action = if (isPaused) ACTION_START_OR_RESUME else ACTION_PAUSE
            putExtra(EXTRA_ACTIVITY_TYPE, state.activityType)
        }
        val togglePendingIntent = PendingIntent.getService(
            this,
            101,
            toggleActionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val speedUnit = WorkoutTrackingEngine.settings.value.speedUnit
        val paceUnit = WorkoutTrackingEngine.settings.value.paceUnit
        val formattedSpeed = SpeedCalculator.formatSpeedWithUnit(state.currentSpeedKmh, speedUnit)

        val title = when {
            isPaused -> "${state.activityType} Paused · ${state.formattedDuration}"
            state.isAutoPaused -> "${state.activityType} Auto-Paused · ${state.formattedDuration}"
            else -> "${state.activityType} · $formattedSpeed · ${state.currentSpeedZone.displayName}"
        }

        val contentText = String.format(
            Locale.US,
            "%s · %s · %s",
            SpeedCalculator.formatDistance(state.distanceKm, paceUnit),
            state.formattedDuration,
            state.formattedAveragePace(paceUnit)
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_astrafit)
            .setContentTitle(title)
            .setContentText(contentText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .setContentIntent(contentPendingIntent)
            .addAction(
                0,
                if (isPaused) "Resume" else "Pause",
                togglePendingIntent
            )
            .build()
    }

    override fun onDestroy() {
        timerJob?.cancel()
        detachLocationUpdates()
        unregisterStepSensor()
        WorkoutTrackingEngine.setVoiceCallback(null)
        WorkoutTrackingEngine.markServiceStopped()
        voiceCoach?.shutdown()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "WorkoutTrackingSvc"
        private const val CHANNEL_ID = "astrafit_live_tracking"
        private const val NOTIFICATION_ID = 4201

        const val ACTION_START_OR_RESUME = "com.meyastra.astrafit.action.START_TRACKING"
        const val ACTION_PAUSE = "com.meyastra.astrafit.action.PAUSE_TRACKING"
        const val ACTION_STOP = "com.meyastra.astrafit.action.STOP_TRACKING"
        const val EXTRA_ACTIVITY_TYPE = "extra_activity_type"

        fun startOrResume(context: Context, activityType: String) {
            val intent = Intent(context, WorkoutTrackingService::class.java).apply {
                action = ACTION_START_OR_RESUME
                putExtra(EXTRA_ACTIVITY_TYPE, activityType)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun pause(context: Context) {
            val intent = Intent(context, WorkoutTrackingService::class.java).apply {
                action = ACTION_PAUSE
            }
            runCatching { context.startService(intent) }
        }

        fun stop(context: Context) {
            val intent = Intent(context, WorkoutTrackingService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }
}
