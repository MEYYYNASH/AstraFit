package com.meyastra.astrafit.analytics

import com.meyastra.astrafit.analytics.speed.SpeedAnalyticsTracker
import com.meyastra.astrafit.analytics.sprint.SprintDetector
import com.meyastra.astrafit.analytics.zones.SpeedZoneAnalyzer
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.GpsAccuracyMode
import com.meyastra.astrafit.domain.model.PaceUnit
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.domain.model.SpeedZoneThresholds
import com.meyastra.astrafit.domain.model.SpeedZoneType
import com.meyastra.astrafit.tracking.filter.GpsFilterEngine
import com.meyastra.astrafit.tracking.filter.RawGpsFix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedTrackingEngineTest {

    @Test
    fun speedCalculator_convertsUnitsAndFormatsPaceAccurately() {
        assertEquals("10.0", SpeedCalculator.formatSpeedValue(10.0, SpeedUnit.KMH))
        assertEquals("6.2", SpeedCalculator.formatSpeedValue(10.0, SpeedUnit.MPH))
        assertEquals("2.8", SpeedCalculator.formatSpeedValue(10.0, SpeedUnit.MS))

        assertEquals("5:00 /km", SpeedCalculator.formatPaceFromSpeedKmh(12.0, PaceUnit.MIN_PER_KM))
        assertEquals("8:03 /mi", SpeedCalculator.formatPaceFromSpeedKmh(12.0, PaceUnit.MIN_PER_MILE))
        assertEquals("--:-- /km", SpeedCalculator.formatPaceFromSpeedKmh(0.2, PaceUnit.MIN_PER_KM))
    }

    @Test
    fun gpsFilterEngine_rejectsInaccurateAndTeleportJumps_andPreventsSingleSpikeMaxSpeed() {
        val filter = GpsFilterEngine()
        val t0 = 1_700_000_000_000L

        // Initial good fix
        val f1 = filter.processFix(
            RawGpsFix(37.7749, -122.4194, 15.0, true, 3.0f, true, 0.5f, 6f, t0),
            "Running",
            GpsAccuracyMode.HIGH_ACCURACY
        )
        assertTrue(f1.accepted)
        assertEquals(0.0, f1.confirmedMaxCandidateKmh, 0.01)

        // Poor accuracy fix rejected
        val noisy = filter.processFix(
            RawGpsFix(37.7750, -122.4194, 15.0, true, 5.0f, true, 0.5f, 80f, t0 + 2000L),
            "Running",
            GpsAccuracyMode.HIGH_ACCURACY
        )
        assertFalse(noisy.accepted)

        // Unrealistic teleportation jump (~5 km in 2s) rejected
        val teleport = filter.processFix(
            RawGpsFix(37.8200, -122.4194, 15.0, true, 4.0f, true, 0.5f, 6f, t0 + 4000L),
            "Running",
            GpsAccuracyMode.HIGH_ACCURACY
        )
        assertFalse(teleport.accepted)

        // Normal running step (~7m in 2s -> ~12.6 km/h) accepted
        val f2 = filter.processFix(
            RawGpsFix(37.774963, -122.4194, 16.0, true, 3.5f, true, 0.5f, 6f, t0 + 6000L),
            "Running",
            GpsAccuracyMode.HIGH_ACCURACY
        )
        assertTrue(f2.accepted)
        assertTrue(f2.deltaDistanceKm > 0.005)
        assertTrue(f2.smoothedSpeedKmh in 9.0..14.0)
    }

    @Test
    fun speedZoneAnalyzer_classifiesRunningAndCyclingZones() {
        val analyzer = SpeedZoneAnalyzer()
        val runThresholds = SpeedZoneThresholds.RUNNING_DEFAULT
        assertEquals(SpeedZoneType.WALKING, analyzer.detectZone(4.5, runThresholds))
        assertEquals(SpeedZoneType.JOGGING, analyzer.detectZone(7.5, runThresholds))
        assertEquals(SpeedZoneType.RUNNING, analyzer.detectZone(11.5, runThresholds))
        assertEquals(SpeedZoneType.SPRINT, analyzer.detectZone(16.0, runThresholds))

        repeat(6) { analyzer.recordSecond(7.5, runThresholds) }
        repeat(4) { analyzer.recordSecond(15.0, runThresholds) }
        val snap = analyzer.snapshot()
        val jog = snap.first { it.zone == SpeedZoneType.JOGGING }
        val sprint = snap.first { it.zone == SpeedZoneType.SPRINT }
        assertEquals(60f, jog.percentage, 0.5f)
        assertEquals(40f, sprint.percentage, 0.5f)
    }

    @Test
    fun sprintDetector_capturesSustainedSprintAndIgnoresShortBlip() {
        val detector = SprintDetector()
        // Short 2s blip (minDuration = 5s) -> ignored
        detector.onSpeedSample(16.0, 10L, 8.0, 14.0, 5)
        detector.onSpeedSample(16.5, 11L, 8.0, 14.0, 5)
        detector.onSpeedSample(8.0, 12L, 4.0, 14.0, 5)
        assertNull(detector.onSpeedSample(8.0, 13L, 4.0, 14.0, 5))
        assertTrue(detector.getSprints().isEmpty())

        // Sustained 6s sprint -> captured
        for (sec in 20L..26L) {
            detector.onSpeedSample(17.2, sec, 4.8, 14.0, 5)
        }
        detector.onSpeedSample(9.0, 27L, 2.5, 14.0, 5)
        val captured = detector.onSpeedSample(9.0, 28L, 2.5, 14.0, 5)
        assertNotNull(captured)
        assertEquals(1, detector.getSprints().size)
        assertTrue(captured!!.peakSpeedKmh >= 17.0)
    }

    @Test
    fun speedAnalyticsTracker_detectsKilometerSplit() {
        val tracker = SpeedAnalyticsTracker()
        val splitNone = tracker.recordSample(1000L, 120L, 0.45, 12.0, 100.0, 5f)
        assertNull(splitNone)
        val split1 = tracker.recordSample(2000L, 300L, 1.02, 12.2, 108.0, 5f)
        assertNotNull(split1)
        assertEquals(1, split1!!.kilometerNumber)
        assertEquals(1, tracker.getKilometerSplits().size)
    }
}
