package com.meyastra.astrafit.tracking

import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.data.models.WorkoutSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.sin

class RouteCodecAndEngineTest {

    @Before
    fun resetEngine() {
        WorkoutTrackingEngine.resetAfterSave()
    }

    @Test
    fun encodeAndDecodePolyline_preservesCoordinatesWithinPrecision() {
        val original = listOf(
            GpsCoordinatePoint(11.55640, 104.92820),
            GpsCoordinatePoint(11.55712, 104.92905),
            GpsCoordinatePoint(11.55888, 104.92791),
            GpsCoordinatePoint(11.56004, 104.93112)
        )

        val encoded = RouteCodec.encodeRoute(original)
        assertTrue("Encoded route should use poly: prefix", encoded.startsWith("poly:"))

        val decoded = RouteCodec.decodeRoute(encoded)
        assertEquals(original.size, decoded.size)
        original.zip(decoded).forEach { (expected, actual) ->
            assertEquals(expected.latitude, actual.latitude, 1e-4)
            assertEquals(expected.longitude, actual.longitude, 1e-4)
        }
    }

    @Test
    fun encodeRoute_long2500PointRideCompressesUnderFirestoreLimitAndKeepsEndpoints() {
        val points = (0 until 2500).map { i ->
            val lat = 11.5500 + i * 0.00012 + sin(i * 0.15) * 0.00045
            val lng = 104.9200 + i * 0.00009 + sin(i * 0.07) * 0.00035
            GpsCoordinatePoint(lat, lng)
        }

        val encoded = RouteCodec.encodeRoute(points)
        assertTrue(
            "Encoded polyline (${encoded.length} chars) must fit inside Firestore 8000-char limit",
            encoded.length <= RouteCodec.MAX_ROUTE_SUMMARY_CHARS
        )

        val decoded = RouteCodec.decodeRoute(encoded)
        assertTrue("Simplified route should retain meaningful geometry", decoded.size >= 10)
        assertEquals(points.first().latitude, decoded.first().latitude, 1e-4)
        assertEquals(points.first().longitude, decoded.first().longitude, 1e-4)
        assertEquals(points.last().latitude, decoded.last().latitude, 1e-4)
        assertEquals(points.last().longitude, decoded.last().longitude, 1e-4)
    }

    @Test
    fun decodeRoute_supportsLegacySemicolonFormat() {
        val legacy = "11.556400,104.928200;11.557000,104.929000;11.558000,104.930000"
        val decoded = RouteCodec.decodeRoute(legacy)
        assertEquals(3, decoded.size)
        assertEquals(11.5564, decoded[0].latitude, 1e-6)
        assertEquals(104.9300, decoded[2].longitude, 1e-6)
    }

    @Test
    fun buildGpxXml_containsValidTrackPointsAndEscapedTitle() {
        val workout = WorkoutSession(
            id = "w1",
            activityType = "Cycling",
            title = "Riverside <Evening> & Loop",
            distanceKm = 8.4,
            durationMinutes = 26,
            stepsCount = 0L
        )
        val points = listOf(
            GpsCoordinatePoint(11.5564, 104.9282),
            GpsCoordinatePoint(11.5601, 104.9315)
        )

        val gpx = RouteCodec.buildGpxXml(workout, points)
        assertTrue(gpx.contains("<gpx version=\"1.1\""))
        assertTrue(gpx.contains("Riverside &lt;Evening&gt; &amp; Loop"))
        assertTrue(gpx.contains("<trkpt lat=\"11.556400\" lon=\"104.928200\">"))
        assertTrue(gpx.contains("<trkpt lat=\"11.560100\" lon=\"104.931500\">"))
        assertTrue(gpx.contains("</gpx>"))
    }

    @Test
    fun hardwareStepCounter_usesBaselineDeltaAndPreservesCountAcrossPause() {
        WorkoutTrackingEngine.markStarted(
            activityType = "Walking",
            hasLocationPermission = true,
            hasHardwareStepSensor = true,
            backgroundServiceActive = true
        )

        // First sensor reading establishes boot baseline (does not add historical boot steps)
        WorkoutTrackingEngine.onHardwareCumulativeSteps(totalStepsSinceBoot = 10_000L)
        assertEquals(0L, WorkoutTrackingEngine.sessionState.value.stepsCount)
        assertEquals(StepSource.HARDWARE_SENSOR, WorkoutTrackingEngine.sessionState.value.stepSource)

        WorkoutTrackingEngine.onHardwareCumulativeSteps(totalStepsSinceBoot = 10_045L)
        assertEquals(45L, WorkoutTrackingEngine.sessionState.value.stepsCount)

        // Pause, walk while paused (steps should not count), then resume
        WorkoutTrackingEngine.markPaused()
        WorkoutTrackingEngine.onHardwareCumulativeSteps(totalStepsSinceBoot = 10_100L)
        assertEquals(45L, WorkoutTrackingEngine.sessionState.value.stepsCount)

        WorkoutTrackingEngine.markStarted(
            activityType = "Walking",
            hasLocationPermission = true,
            hasHardwareStepSensor = true,
            backgroundServiceActive = true
        )
        WorkoutTrackingEngine.onHardwareCumulativeSteps(totalStepsSinceBoot = 10_100L) // new baseline
        WorkoutTrackingEngine.onHardwareCumulativeSteps(totalStepsSinceBoot = 10_130L)
        assertEquals(75L, WorkoutTrackingEngine.sessionState.value.stepsCount)
    }

    @Test
    fun cyclingSession_suppressesFalseVibrationSteps() {
        WorkoutTrackingEngine.markStarted(
            activityType = "Cycling",
            hasLocationPermission = true,
            hasHardwareStepSensor = true,
            backgroundServiceActive = true
        )

        assertEquals(StepSource.NOT_APPLICABLE, WorkoutTrackingEngine.sessionState.value.stepSource)
        WorkoutTrackingEngine.onHardwareCumulativeSteps(5_000L)
        WorkoutTrackingEngine.onHardwareCumulativeSteps(5_250L)
        WorkoutTrackingEngine.onHardwareSingleStepDetected()
        assertEquals(0L, WorkoutTrackingEngine.sessionState.value.stepsCount)
    }

    @Test
    fun gpsFilter_rejectsNoisyAccuracyAndMicroJitter() {
        WorkoutTrackingEngine.markStarted(
            activityType = "Running",
            hasLocationPermission = true,
            hasHardwareStepSensor = false,
            backgroundServiceActive = true
        )

        val t0 = 1_700_000_000_000L

        // First lock accepted
        WorkoutTrackingEngine.onNewGpsLocation(
            11.55640, 104.92820,
            speedMetersPerSec = 2.5f, accuracyMeters = 8f, timestampMs = t0
        )
        assertEquals(1, WorkoutTrackingEngine.sessionState.value.routePoints.size)

        // Noisy indoor reading (> 45m accuracy) rejected
        WorkoutTrackingEngine.onNewGpsLocation(
            11.55900, 104.93100,
            speedMetersPerSec = 3.0f, accuracyMeters = 80f, timestampMs = t0 + 5_000L
        )
        assertEquals(1, WorkoutTrackingEngine.sessionState.value.routePoints.size)

        // Micro jitter (< 3m) rejected
        WorkoutTrackingEngine.onNewGpsLocation(
            11.556405, 104.928205,
            speedMetersPerSec = 0.1f, accuracyMeters = 6f, timestampMs = t0 + 10_000L
        )
        assertEquals(1, WorkoutTrackingEngine.sessionState.value.routePoints.size)
        assertEquals(0.0, WorkoutTrackingEngine.sessionState.value.distanceKm, 1e-6)

        // Real movement (~55m over 15s -> ~13.2 km/h) accepted
        WorkoutTrackingEngine.onNewGpsLocation(
            11.55690, 104.92820,
            speedMetersPerSec = 3.2f, accuracyMeters = 7f, timestampMs = t0 + 25_000L
        )
        assertEquals(2, WorkoutTrackingEngine.sessionState.value.routePoints.size)
        assertTrue(WorkoutTrackingEngine.sessionState.value.distanceKm > 0.04)
        assertFalse(WorkoutTrackingEngine.sessionState.value.isAutoPaused)
    }
}
