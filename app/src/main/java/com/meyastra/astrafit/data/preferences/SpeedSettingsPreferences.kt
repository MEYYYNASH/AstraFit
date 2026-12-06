package com.meyastra.astrafit.data.preferences

import android.content.Context
import com.meyastra.astrafit.domain.model.GpsAccuracyMode
import com.meyastra.astrafit.domain.model.PaceUnit
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.domain.model.SpeedZoneThresholds

object SpeedSettingsPreferences {

    private const val PREFS_NAME = "astrafit_speed_settings"

    fun load(context: Context): SpeedSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val speedUnit = runCatching {
            SpeedUnit.valueOf(prefs.getString("speed_unit", SpeedUnit.KMH.name) ?: SpeedUnit.KMH.name)
        }.getOrDefault(SpeedUnit.KMH)
        val paceUnit = runCatching {
            PaceUnit.valueOf(prefs.getString("pace_unit", PaceUnit.MIN_PER_KM.name) ?: PaceUnit.MIN_PER_KM.name)
        }.getOrDefault(PaceUnit.MIN_PER_KM)
        val gpsMode = runCatching {
            GpsAccuracyMode.valueOf(
                prefs.getString("gps_accuracy_mode", GpsAccuracyMode.HIGH_ACCURACY.name)
                    ?: GpsAccuracyMode.HIGH_ACCURACY.name
            )
        }.getOrDefault(GpsAccuracyMode.HIGH_ACCURACY)

        return SpeedSettings(
            speedUnit = speedUnit,
            paceUnit = paceUnit,
            gpsAccuracyMode = gpsMode,
            autoPauseEnabled = prefs.getBoolean("auto_pause", true),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            voiceCoachEnabled = prefs.getBoolean("voice_coach_enabled", true),
            announceKilometers = prefs.getBoolean("announce_km", true),
            announceSpeed = prefs.getBoolean("announce_speed", false),
            announceZones = prefs.getBoolean("announce_zones", true),
            announcePace = prefs.getBoolean("announce_pace", true),
            sprintThresholdKmh = prefs.getFloat("sprint_threshold_kmh", 14.0f).toDouble(),
            sprintMinDurationSeconds = prefs.getInt("sprint_min_duration_sec", 5),
            runningZones = loadZones(prefs, "run", SpeedZoneThresholds.RUNNING_DEFAULT),
            walkingZones = loadZones(prefs, "walk", SpeedZoneThresholds.WALKING_DEFAULT),
            cyclingZones = loadZones(prefs, "cycle", SpeedZoneThresholds.CYCLING_DEFAULT)
        )
    }

    fun save(context: Context, settings: SpeedSettings) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val runZ = settings.runningZones.normalized()
        val walkZ = settings.walkingZones.normalized()
        val cycleZ = settings.cyclingZones.normalized()
        prefs.edit()
            .putString("speed_unit", settings.speedUnit.name)
            .putString("pace_unit", settings.paceUnit.name)
            .putString("gps_accuracy_mode", settings.gpsAccuracyMode.name)
            .putBoolean("auto_pause", settings.autoPauseEnabled)
            .putBoolean("keep_screen_on", settings.keepScreenOn)
            .putBoolean("voice_coach_enabled", settings.voiceCoachEnabled)
            .putBoolean("announce_km", settings.announceKilometers)
            .putBoolean("announce_speed", settings.announceSpeed)
            .putBoolean("announce_zones", settings.announceZones)
            .putBoolean("announce_pace", settings.announcePace)
            .putFloat("sprint_threshold_kmh", settings.sprintThresholdKmh.toFloat())
            .putInt("sprint_min_duration_sec", settings.sprintMinDurationSeconds)
            .putFloat("run_walk_max", runZ.walkingMaxKmh.toFloat())
            .putFloat("run_jog_max", runZ.joggingMaxKmh.toFloat())
            .putFloat("run_run_max", runZ.runningMaxKmh.toFloat())
            .putFloat("walk_walk_max", walkZ.walkingMaxKmh.toFloat())
            .putFloat("walk_jog_max", walkZ.joggingMaxKmh.toFloat())
            .putFloat("walk_run_max", walkZ.runningMaxKmh.toFloat())
            .putFloat("cycle_walk_max", cycleZ.walkingMaxKmh.toFloat())
            .putFloat("cycle_jog_max", cycleZ.joggingMaxKmh.toFloat())
            .putFloat("cycle_run_max", cycleZ.runningMaxKmh.toFloat())
            .apply()
    }

    private fun loadZones(
        prefs: android.content.SharedPreferences,
        prefix: String,
        defaults: SpeedZoneThresholds
    ): SpeedZoneThresholds {
        return SpeedZoneThresholds(
            walkingMaxKmh = prefs.getFloat("${prefix}_walk_max", defaults.walkingMaxKmh.toFloat()).toDouble(),
            joggingMaxKmh = prefs.getFloat("${prefix}_jog_max", defaults.joggingMaxKmh.toFloat()).toDouble(),
            runningMaxKmh = prefs.getFloat("${prefix}_run_max", defaults.runningMaxKmh.toFloat()).toDouble()
        ).normalized()
    }
}
