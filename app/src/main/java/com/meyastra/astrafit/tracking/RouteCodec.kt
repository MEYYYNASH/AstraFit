package com.meyastra.astrafit.tracking

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.data.models.WorkoutSession
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * High-density GPS route codec using Ramer-Douglas-Peucker simplification + Google Encoded Polyline
 * (prefixed with "poly:") to fit multi-hour rides within Firestore's 8,000-character routeSummary limit,
 * while maintaining full backwards compatibility with legacy "lat,lng;lat,lng" strings.
 */
object RouteCodec {

    private const val POLYLINE_PREFIX = "poly:"
    const val MAX_ROUTE_SUMMARY_CHARS = 7800

    fun encodeRoute(points: List<GpsCoordinatePoint>, maxChars: Int = MAX_ROUTE_SUMMARY_CHARS): String {
        if (points.isEmpty()) return ""
        if (points.size == 1) {
            return POLYLINE_PREFIX + encodePolyline(points)
        }

        // First try full-resolution encoded polyline
        val fullEncoded = POLYLINE_PREFIX + encodePolyline(points)
        if (fullEncoded.length <= maxChars) return fullEncoded

        // Iteratively simplify with Ramer-Douglas-Peucker to preserve turns, start, and end
        var epsilon = 0.00003 // ~3 meters
        var simplified = points
        repeat(8) {
            simplified = simplifyDouglasPeucker(points, epsilon)
            val candidate = POLYLINE_PREFIX + encodePolyline(simplified)
            if (candidate.length <= maxChars) return candidate
            epsilon *= 1.8
        }

        // Final uniform stride fallback preserving exact first and last points without mid-char truncation
        var targetCount = (maxChars / 8).coerceAtLeast(2)
        while (targetCount >= 2) {
            val stride = (simplified.size - 1).toDouble() / (targetCount - 1)
            val sampled = ArrayList<GpsCoordinatePoint>(targetCount)
            for (i in 0 until targetCount - 1) {
                sampled.add(simplified[(i * stride).toInt()])
            }
            sampled.add(simplified.last())
            val candidate = POLYLINE_PREFIX + encodePolyline(sampled)
            if (candidate.length <= maxChars || targetCount == 2) {
                return candidate
            }
            targetCount = (targetCount * 3 / 4).coerceAtLeast(2)
        }
        return POLYLINE_PREFIX + encodePolyline(listOf(points.first(), points.last()))
    }

    fun decodeRoute(encoded: String): List<GpsCoordinatePoint> {
        val trimmed = encoded.trim()
        if (trimmed.isBlank()) return emptyList()
        return if (trimmed.startsWith(POLYLINE_PREFIX)) {
            decodePolyline(trimmed.removePrefix(POLYLINE_PREFIX))
        } else {
            decodeLegacySemicolon(trimmed)
        }
    }

    private fun decodeLegacySemicolon(encoded: String): List<GpsCoordinatePoint> {
        return encoded.split(";").mapNotNull { pair ->
            val parts = pair.split(",")
            if (parts.size == 2) {
                val lat = parts[0].toDoubleOrNull()
                val lng = parts[1].toDoubleOrNull()
                if (lat != null && lng != null) {
                    GpsCoordinatePoint(lat, lng)
                } else null
            } else null
        }
    }

    fun encodePolyline(points: List<GpsCoordinatePoint>): String {
        val result = StringBuilder(points.size * 6)
        var lastLat = 0
        var lastLng = 0

        for (pt in points) {
            val lat = (pt.latitude * 1e5).roundToInt()
            val lng = (pt.longitude * 1e5).roundToInt()
            encodeSignedValue(lat - lastLat, result)
            encodeSignedValue(lng - lastLng, result)
            lastLat = lat
            lastLng = lng
        }
        return result.toString()
    }

    fun decodePolyline(encoded: String): List<GpsCoordinatePoint> {
        val points = ArrayList<GpsCoordinatePoint>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            val latDelta = decodeSignedValue(encoded, index) ?: break
            lat += latDelta.first
            index = latDelta.second

            if (index >= len) break
            val lngDelta = decodeSignedValue(encoded, index) ?: break
            lng += lngDelta.first
            index = lngDelta.second

            points.add(GpsCoordinatePoint(latitude = lat / 1e5, longitude = lng / 1e5))
        }
        return points
    }

    private fun encodeSignedValue(value: Int, out: StringBuilder) {
        var v = if (value < 0) (value shl 1).inv() else (value shl 1)
        while (v >= 0x20) {
            out.append(((0x20 or (v and 0x1f)) + 63).toChar())
            v = v ushr 5
        }
        out.append((v + 63).toChar())
    }

    private fun decodeSignedValue(encoded: String, startIndex: Int): Pair<Int, Int>? {
        var index = startIndex
        var shift = 0
        var result = 0
        while (index < encoded.length) {
            val b = encoded[index++].code - 63
            if (b < 0) return null
            result = result or ((b and 0x1f) shl shift)
            shift += 5
            if (b < 0x20) {
                val delta = if ((result and 1) != 0) (result ushr 1).inv() else (result ushr 1)
                return delta to index
            }
        }
        return null
    }

    internal fun simplifyDouglasPeucker(
        points: List<GpsCoordinatePoint>,
        epsilon: Double
    ): List<GpsCoordinatePoint> {
        if (points.size <= 2) return points

        var maxDist = 0.0
        var maxIndex = 0
        val first = points.first()
        val last = points.last()

        for (i in 1 until points.lastIndex) {
            val dist = perpendicularDistance(points[i], first, last)
            if (dist > maxDist) {
                maxDist = dist
                maxIndex = i
            }
        }

        return if (maxDist > epsilon) {
            val left = simplifyDouglasPeucker(points.subList(0, maxIndex + 1), epsilon)
            val right = simplifyDouglasPeucker(points.subList(maxIndex, points.size), epsilon)
            left.dropLast(1) + right
        } else {
            listOf(first, last)
        }
    }

    private fun perpendicularDistance(
        pt: GpsCoordinatePoint,
        lineStart: GpsCoordinatePoint,
        lineEnd: GpsCoordinatePoint
    ): Double {
        val dx = lineEnd.longitude - lineStart.longitude
        val dy = lineEnd.latitude - lineStart.latitude
        val denom = sqrt(dx * dx + dy * dy)
        if (denom < 1e-12) {
            val px = pt.longitude - lineStart.longitude
            val py = pt.latitude - lineStart.latitude
            return sqrt(px * px + py * py)
        }
        val num = abs(
            dy * pt.longitude - dx * pt.latitude +
                lineEnd.longitude * lineStart.latitude -
                lineEnd.latitude * lineStart.longitude
        )
        return num / denom
    }

    fun buildGpxXml(workout: WorkoutSession, points: List<GpsCoordinatePoint>): String {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val baseTimeMs = workout.createdAt?.toDate()?.time ?: System.currentTimeMillis()
        val escapedTitle = workout.title
            .ifBlank { "${workout.activityType} Track" }
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")

        return buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<gpx version="1.1" creator="AstraFit Android" xmlns="http://www.topografix.com/GPX/1/1">""")
            appendLine("  <metadata>")
            appendLine("    <name>$escapedTitle</name>")
            appendLine("    <time>${isoFormat.format(Date(baseTimeMs))}</time>")
            appendLine("  </metadata>")
            appendLine("  <trk>")
            appendLine("    <name>$escapedTitle</name>")
            appendLine("    <type>${workout.activityType}</type>")
            appendLine("    <trkseg>")
            points.forEachIndexed { idx, pt ->
                val pointTime = isoFormat.format(Date(baseTimeMs + idx * 2000L))
                appendLine(
                    String.format(
                        Locale.US,
                        """      <trkpt lat="%.6f" lon="%.6f"><time>%s</time></trkpt>""",
                        pt.latitude,
                        pt.longitude,
                        pointTime
                    )
                )
            }
            appendLine("    </trkseg>")
            appendLine("  </trk>")
            appendLine("</gpx>")
        }
    }

    fun shareWorkoutGpx(context: Context, workout: WorkoutSession, points: List<GpsCoordinatePoint>): Result<Unit> {
        return try {
            if (points.isEmpty()) {
                return Result.failure(IllegalStateException("This session has no GPS route points to export."))
            }
            val routesDir = File(context.cacheDir, "routes").apply { mkdirs() }
            val safeName = workout.title
                .ifBlank { workout.activityType }
                .replace(Regex("[^A-Za-z0-9._-]"), "_")
                .take(40)
            val gpxFile = File(routesDir, "AstraFit_${safeName}.gpx")
            gpxFile.writeText(buildGpxXml(workout, points))

            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, gpxFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/gpx+xml"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "AstraFit Route: ${workout.title}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    String.format(
                        Locale.US,
                        "%s — %.2f km, %d min, %d steps",
                        workout.title,
                        workout.distanceKm,
                        workout.durationMinutes,
                        workout.stepsCount
                    )
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share GPX Route").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
