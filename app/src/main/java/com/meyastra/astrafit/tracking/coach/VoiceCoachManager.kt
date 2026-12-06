package com.meyastra.astrafit.tracking.coach

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.PaceUnit
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.domain.model.SpeedZoneType
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Optional TextToSpeech Voice Coach for live workout cues.
 * Respects per-category user preferences and rate-limits spoken cues.
 */
class VoiceCoachManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var lastZoneCueMs = 0L
    private var lastSpeedCueMs = 0L
    private var lastAnnouncedZone: SpeedZoneType? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }.onFailure {
            Log.w(TAG, "TextToSpeech unavailable on device", it)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val langRes = tts?.setLanguage(Locale.US)
            isReady = langRes != TextToSpeech.LANG_MISSING_DATA &&
                langRes != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    fun resetSession() {
        lastZoneCueMs = 0L
        lastSpeedCueMs = 0L
        lastAnnouncedZone = null
    }

    fun onKilometerCompleted(
        kilometerNumber: Int,
        averageSpeedKmh: Double,
        averagePaceSecPerKm: Long,
        settings: SpeedSettings
    ) {
        if (!settings.voiceCoachEnabled || !settings.announceKilometers) return
        val unitLabel = if (kilometerNumber == 1) "one kilometer" else "$kilometerNumber kilometers"
        val parts = mutableListOf("You have completed $unitLabel.")

        if (settings.announcePace && averagePaceSecPerKm > 0L) {
            val paceText = formatSpokenPace(averagePaceSecPerKm, settings.paceUnit)
            parts.add("Your average pace is $paceText.")
        }
        if (settings.announceSpeed && averageSpeedKmh >= 1.0) {
            parts.add("Your current speed is ${formatSpokenSpeed(averageSpeedKmh, settings.speedUnit)}.")
        }
        speak(parts.joinToString(" "))
    }

    fun onZoneChanged(newZone: SpeedZoneType, nowMs: Long, settings: SpeedSettings) {
        if (!settings.voiceCoachEnabled || !settings.announceZones) return
        if (newZone == lastAnnouncedZone) return
        if (nowMs - lastZoneCueMs < 20_000L) return
        lastZoneCueMs = nowMs
        lastAnnouncedZone = newZone
        val zonePhrase = when (newZone) {
            SpeedZoneType.WALKING -> "walking zone"
            SpeedZoneType.JOGGING -> "jogging zone"
            SpeedZoneType.RUNNING -> "running zone"
            SpeedZoneType.SPRINT -> "sprint zone"
        }
        speak("You are entering the $zonePhrase.")
    }

    fun onPeriodicSpeedCue(
        currentSpeedKmh: Double,
        averagePaceSecPerKm: Long,
        nowMs: Long,
        settings: SpeedSettings
    ) {
        if (!settings.voiceCoachEnabled) return
        if (!settings.announceSpeed && !settings.announcePace) return
        if (currentSpeedKmh < 1.5) return
        if (nowMs - lastSpeedCueMs < 120_000L) return
        lastSpeedCueMs = nowMs

        val segments = mutableListOf<String>()
        if (settings.announceSpeed) {
            segments.add("Your current speed is ${formatSpokenSpeed(currentSpeedKmh, settings.speedUnit)}.")
        }
        if (settings.announcePace && averagePaceSecPerKm > 0L) {
            segments.add("Your average pace is ${formatSpokenPace(averagePaceSecPerKm, settings.paceUnit)}.")
        }
        if (segments.isNotEmpty()) {
            speak(segments.joinToString(" "))
        }
    }

    private fun formatSpokenSpeed(speedKmh: Double, unit: SpeedUnit): String {
        val converted = SpeedCalculator.convertSpeedFromKmh(speedKmh, unit)
        val rounded = converted.roundToInt()
        return when (unit) {
            SpeedUnit.KMH -> "$rounded kilometers per hour"
            SpeedUnit.MPH -> "$rounded miles per hour"
            SpeedUnit.MS -> String.format(Locale.US, "%.1f meters per second", converted)
        }
    }

    private fun formatSpokenPace(secondsPerKm: Long, paceUnit: PaceUnit): String {
        val adjusted = if (paceUnit == PaceUnit.MIN_PER_MILE) {
            (secondsPerKm * 1.609344).toLong()
        } else {
            secondsPerKm
        }
        val mins = adjusted / 60L
        val secs = adjusted % 60L
        val unitWord = if (paceUnit == PaceUnit.MIN_PER_MILE) "per mile" else "per kilometer"
        return if (secs >= 5L) {
            "$mins minutes and $secs seconds $unitWord"
        } else {
            "$mins minutes $unitWord"
        }
    }

    private fun speak(message: String) {
        if (!isReady) return
        runCatching {
            tts?.speak(message, TextToSpeech.QUEUE_ADD, null, "astrafit_${System.currentTimeMillis()}")
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isReady = false
    }

    companion object {
        private const val TAG = "VoiceCoachManager"
    }
}
