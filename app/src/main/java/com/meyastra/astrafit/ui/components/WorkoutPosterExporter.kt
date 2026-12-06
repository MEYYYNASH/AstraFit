package com.meyastra.astrafit.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

private val PosterVideoSpeedPresets = listOf(0.2f, 0.5f, 0.6f, 0.8f, 1.0f, 1.5f, 2.0f)

enum class PosterExportMediaMode {
    PHOTO_PNG,
    VIDEO_MP4
}

data class WorkoutPosterPayload(
    val title: String,
    val activityType: String,
    val distanceKm: Double,
    val durationLabel: String,
    val avgSpeedKmh: Double,
    val maxSpeedKmh: Double,
    val paceLabel: String,
    val stepsCount: Long,
    val cadenceSpm: Int = 0,
    val caloriesKcal: Long = 0L,
    val avatarPointer: MapAvatarPointer? = null,
    val points: List<GpsCoordinatePoint> = emptyList(),
    val timestampMs: Long = System.currentTimeMillis()
)

private data class MapViewportProjection(
    val zoom: Int,
    val worldPx: Double,
    val centerWorldX: Double,
    val centerWorldY: Double,
    val scaleFactor: Float
)

object WorkoutPosterExporter {

    private val DarkTileColorFilter = ColorMatrixColorFilter(
        ColorMatrix(
            floatArrayOf(
                -0.254f, -0.499f, -0.097f, 0f, 232f,
                -0.254f, -0.499f, -0.097f, 0f, 236f,
                -0.254f, -0.499f, -0.097f, 0f, 231f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    internal fun effectiveRoutePoints(payload: WorkoutPosterPayload): List<GpsCoordinatePoint> {
        return if (payload.points.size >= 2) {
            payload.points
        } else if (payload.points.size == 1) {
            val p = payload.points.first()
            listOf(
                GpsCoordinatePoint(p.latitude - 0.0012, p.longitude - 0.0012, speedKmh = max(6.0, payload.avgSpeedKmh * 0.8)),
                p,
                GpsCoordinatePoint(p.latitude + 0.0012, p.longitude + 0.0014, speedKmh = max(9.0, payload.maxSpeedKmh))
            )
        } else {
            listOf(
                GpsCoordinatePoint(11.5564, 104.9282, speedKmh = 5.2),
                GpsCoordinatePoint(11.5581, 104.9304, speedKmh = 8.4),
                GpsCoordinatePoint(11.5605, 104.9321, speedKmh = 12.6),
                GpsCoordinatePoint(11.5622, 104.9301, speedKmh = 15.4),
                GpsCoordinatePoint(11.5610, 104.9272, speedKmh = 11.2),
                GpsCoordinatePoint(11.5582, 104.9265, speedKmh = 7.6),
                GpsCoordinatePoint(11.5566, 104.9280, speedKmh = 6.1)
            )
        }
    }

    private fun computeViewportProjection(
        routePoints: List<GpsCoordinatePoint>,
        mapWidthPx: Float,
        mapHeightPx: Float
    ): MapViewportProjection {
        val minLat = routePoints.minOf { it.latitude }
        val maxLat = routePoints.maxOf { it.latitude }
        val minLng = routePoints.minOf { it.longitude }
        val maxLng = routePoints.maxOf { it.longitude }

        val centerLat = ((minLat + maxLat) / 2.0).coerceIn(-84.0, 84.0)
        val centerLng = ((minLng + maxLng) / 2.0).coerceIn(-179.9, 179.9)
        val latSpan = (maxLat - minLat).coerceAtLeast(0.0018)
        val lngSpan = (maxLng - minLng).coerceAtLeast(0.0018)
        val maxDegSpan = max(latSpan * 1.45, lngSpan * 1.45)

        val rawZoom = (ln(360.0 / maxDegSpan) / ln(2.0)).roundToInt()
        val zoom = rawZoom.coerceIn(13, 16)
        val tileSize = 256.0
        val worldPx = tileSize * 2.0.pow(zoom.toDouble())

        val minWX = lngToWorldX(minLng, worldPx)
        val maxWX = lngToWorldX(maxLng, worldPx)
        val minWY = latToWorldY(maxLat, worldPx)
        val maxWY = latToWorldY(minLat, worldPx)

        val routeSpanWX = (maxWX - minWX).coerceAtLeast(32.0)
        val routeSpanWY = (maxWY - minWY).coerceAtLeast(32.0)
        val usableW = (mapWidthPx * 0.68f).coerceAtLeast(120f)
        val usableH = (mapHeightPx * 0.64f).coerceAtLeast(120f)

        val fitScale = minOf(usableW / routeSpanWX.toFloat(), usableH / routeSpanWY.toFloat())
            .coerceIn(0.85f, 2.35f)

        val centerWorldX = (minWX + maxWX) / 2.0
        val centerWorldY = (minWY + maxWY) / 2.0

        return MapViewportProjection(
            zoom = zoom,
            worldPx = worldPx,
            centerWorldX = centerWorldX,
            centerWorldY = centerWorldY,
            scaleFactor = fitScale
        )
    }

    /**
     * Preloads real OpenStreetMap / Satellite Web Mercator tiles covering the route bounding box
     * so both the static Poster PNG and animated MP4 Video render real streets & landmarks.
     */
    suspend fun preloadMapTilesForPayload(
        context: Context,
        payload: WorkoutPosterPayload,
        mapStyle: MapTileStyle
    ): Int = withContext(Dispatchers.IO) {
        val routePoints = effectiveRoutePoints(payload)
        val proj = computeViewportProjection(routePoints, mapWidthPx = 936f, mapHeightPx = 610f)
        val tileSize = 256.0
        val halfSpanWorldX = (936.0 / proj.scaleFactor) / 2.0 + tileSize
        val halfSpanWorldY = (610.0 / proj.scaleFactor) / 2.0 + tileSize

        val minTileX = floor((proj.centerWorldX - halfSpanWorldX) / tileSize).toInt()
        val maxTileX = ceil((proj.centerWorldX + halfSpanWorldX) / tileSize).toInt()
        val minTileY = floor((proj.centerWorldY - halfSpanWorldY) / tileSize).toInt()
        val maxTileY = ceil((proj.centerWorldY + halfSpanWorldY) / tileSize).toInt()
        val maxTileIndex = (1 shl proj.zoom) - 1

        val coords = mutableListOf<Pair<Int, Int>>()
        for (tx in minTileX..maxTileX) {
            for (ty in minTileY..maxTileY) {
                val wrappedX = ((tx % (maxTileIndex + 1)) + (maxTileIndex + 1)) % (maxTileIndex + 1)
                val clampedY = ty.coerceIn(0, maxTileIndex)
                coords.add(wrappedX to clampedY)
            }
        }

        coroutineScope {
            coords.distinct().take(24).map { (wx, cy) ->
                async {
                    MapTileLoader.loadTile(context, mapStyle, proj.zoom, wx, cy) != null
                }
            }.awaitAll().count { it }
        }
    }

    /**
     * Generates a high-resolution 3D Speed Heatmap Story Poster or Video Frame Bitmap
     * with real Web Mercator map tiles under the 3D route polyline.
     */
    fun renderPosterBitmap(
        context: Context?,
        payload: WorkoutPosterPayload,
        accentColor: Color,
        isKhmer: Boolean = false,
        mapStyle: MapTileStyle = MapTileStyle.STREET,
        routeProgress: Float = 1.0f,
        targetWidth: Int = 1080,
        targetHeight: Int = 1440
    ): Bitmap {
        val baseW = 1080f
        val baseH = 1440f
        val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        if (targetWidth != 1080 || targetHeight != 1440) {
            canvas.scale(targetWidth / baseW, targetHeight / baseH)
        }

        val w = 1080
        val h = 1440
        val clampedProgress = routeProgress.coerceIn(0.04f, 1.0f)

        val accentArgb = if (accentColor == Color(0xFF151515)) {
            android.graphics.Color.parseColor("#08B4D4")
        } else {
            accentColor.toArgb()
        }

        // 1. Deep Obsidian + Theme Accent Studio Backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                w.toFloat(),
                h.toFloat(),
                intArrayOf(
                    android.graphics.Color.parseColor("#0B0F14"),
                    android.graphics.Color.parseColor("#131B24"),
                    android.graphics.Color.parseColor("#0B0E12")
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Subtle studio grid lines
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(16, 255, 255, 255)
            strokeWidth = 2f
        }
        for (gx in 90 until w step 120) {
            canvas.drawLine(gx.toFloat(), 0f, gx.toFloat(), h.toFloat(), gridPaint)
        }
        for (gy in 120 until h step 120) {
            canvas.drawLine(0f, gy.toFloat(), w.toFloat(), gy.toFloat(), gridPaint)
        }

        // Top Header Pill ("ASTRAFIT 3D TELEMETRY")
        val headerPillRect = RectF(72f, 72f, 540f, 134f)
        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(38, 255, 255, 255)
        }
        canvas.drawRoundRect(headerPillRect, 31f, 31f, pillBgPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb }
        canvas.drawCircle(108f, 103f, 11f, dotPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.11f
        }
        canvas.drawText("ASTRAFIT 3D TELEMETRY", 134f, 112f, brandPaint)

        // Date stamp on top right
        val dateStr = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(payload.timestampMs))
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#98A4B3")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(dateStr, w - 72f, 112f, datePaint)

        // Workout Title & Activity Badge
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 56f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cleanTitle = payload.title.ifBlank { "${payload.activityType} Session" }
        canvas.drawText(cleanTitle.take(24), 72f, 222f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subText = if (isKhmer) {
            "${payload.activityType.uppercase()} · ផែនទី GPS & ខ្សែផ្លូវប្តូរពណ៌តាមល្បឿន 3D"
        } else {
            "${payload.activityType.uppercase()} · LIVE GPS MAP & 3D SPEED HEATMAP"
        }
        canvas.drawText(subText, 72f, 268f, subPaint)

        // 2. Central Real Map + 3D Route Viewport Card (y = 310..930)
        val mapCardRect = RectF(72f, 310f, w - 72f, 930f)
        val mapCardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (mapStyle) {
                MapTileStyle.STREET -> android.graphics.Color.parseColor("#E8ECE4")
                MapTileStyle.SATELLITE -> android.graphics.Color.parseColor("#15221B")
                MapTileStyle.DARK -> android.graphics.Color.parseColor("#141C24")
            }
        }
        canvas.drawRoundRect(mapCardRect, 48f, 48f, mapCardBg)

        val routePoints = effectiveRoutePoints(payload)
        val proj = computeViewportProjection(
            routePoints = routePoints,
            mapWidthPx = mapCardRect.width(),
            mapHeightPx = mapCardRect.height()
        )
        val mapCenterX = mapCardRect.centerX()
        val mapCenterY = mapCardRect.centerY() - 8f

        // Clip inside rounded map card to render real Web Mercator map tiles
        val saveCount = canvas.save()
        val clipPath = Path().apply {
            addRoundRect(mapCardRect, 48f, 48f, Path.Direction.CW)
        }
        canvas.clipPath(clipPath)

        // Render Real Web Mercator Map Tiles (Street / Satellite / Dark)
        val tileSize = 256.0
        val scaledTileSize = (tileSize * proj.scaleFactor).toFloat()
        val halfSpanWorldX = (mapCardRect.width() / proj.scaleFactor) / 2.0 + tileSize
        val halfSpanWorldY = (mapCardRect.height() / proj.scaleFactor) / 2.0 + tileSize
        val minTileX = floor((proj.centerWorldX - halfSpanWorldX) / tileSize).toInt()
        val maxTileX = ceil((proj.centerWorldX + halfSpanWorldX) / tileSize).toInt()
        val minTileY = floor((proj.centerWorldY - halfSpanWorldY) / tileSize).toInt()
        val maxTileY = ceil((proj.centerWorldY + halfSpanWorldY) / tileSize).toInt()
        val maxTileIndex = (1 shl proj.zoom) - 1

        val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            if (mapStyle == MapTileStyle.DARK) {
                colorFilter = DarkTileColorFilter
            }
        }

        var drawnTileCount = 0
        if (context != null) {
            for (tx in minTileX..maxTileX) {
                for (ty in minTileY..maxTileY) {
                    val wrappedX = ((tx % (maxTileIndex + 1)) + (maxTileIndex + 1)) % (maxTileIndex + 1)
                    val clampedY = ty.coerceIn(0, maxTileIndex)
                    val tileBmp = MapTileLoader.getCachedOrDisk(context, mapStyle, proj.zoom, wrappedX, clampedY)
                    if (tileBmp != null) {
                        val tileWorldX = tx * tileSize
                        val tileWorldY = ty * tileSize
                        val left = (mapCenterX + (tileWorldX - proj.centerWorldX) * proj.scaleFactor).toFloat()
                        val top = (mapCenterY + (tileWorldY - proj.centerWorldY) * proj.scaleFactor).toFloat()
                        val dstRect = RectF(left, top, left + scaledTileSize + 1.5f, top + scaledTileSize + 1.5f)
                        canvas.drawBitmap(tileBmp, null, dstRect, tilePaint)
                        drawnTileCount++
                    }
                }
            }
        }

        // Fallback topographic road & river mesh if device is offline or tiles haven't cached yet
        if (drawnTileCount == 0) {
            drawOfflineVectorMapBackdrop(canvas, mapCardRect, mapStyle)
        } else {
            // Subtle readability scrim at top & bottom of map so badges and 4-zone legend pop cleanly
            val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f,
                    mapCardRect.top,
                    0f,
                    mapCardRect.bottom,
                    intArrayOf(
                        android.graphics.Color.argb(115, 10, 14, 18),
                        android.graphics.Color.argb(18, 10, 14, 18),
                        android.graphics.Color.argb(150, 10, 14, 18)
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(mapCardRect, scrimPaint)
        }

        // Map GPS coordinates to exact pixel positions on the Web Mercator tiles
        val mappedOffsets = routePoints.map { pt ->
            val wx = lngToWorldX(pt.longitude, proj.worldPx)
            val wy = latToWorldY(pt.latitude, proj.worldPx)
            val px = (mapCenterX + (wx - proj.centerWorldX) * proj.scaleFactor).toFloat()
            val py = (mapCenterY + (wy - proj.centerWorldY) * proj.scaleFactor).toFloat()
            px to py
        }

        // If animating a video frame (clampedProgress < 1f), draw subtle upcoming ghost path first
        if (clampedProgress < 0.999f && mappedOffsets.size >= 2) {
            val fullGhostPath = Path().apply {
                moveTo(mappedOffsets.first().first, mappedOffsets.first().second)
                for (i in 1 until mappedOffsets.size) {
                    lineTo(mappedOffsets[i].first, mappedOffsets[i].second)
                }
            }
            val ghostPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.argb(110, 255, 255, 255)
                style = Paint.Style.STROKE
                strokeWidth = 8f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                pathEffect = DashPathEffect(floatArrayOf(14f, 12f), 0f)
            }
            canvas.drawPath(fullGhostPath, ghostPaint)
        }

        val totalSegs = (mappedOffsets.size - 1).coerceAtLeast(1)
        val exactSegFloat = clampedProgress * totalSegs.toFloat()
        val fullSegCount = exactSegFloat.toInt().coerceIn(0, totalSegs)
        val partialSegFraction = (exactSegFloat - fullSegCount).coerceIn(0f, 1f)

        // 3D Ground Shadow under the active route
        val shadowPath = Path().apply {
            moveTo(mappedOffsets.first().first, mappedOffsets.first().second + 18f)
            for (i in 1..fullSegCount) {
                lineTo(mappedOffsets[i].first, mappedOffsets[i].second + 18f)
            }
            if (fullSegCount < totalSegs && partialSegFraction > 0f) {
                val p0 = mappedOffsets[fullSegCount]
                val p1 = mappedOffsets[fullSegCount + 1]
                val ix = p0.first + (p1.first - p0.first) * partialSegFraction
                val iy = p0.second + (p1.second - p0.second) * partialSegFraction
                lineTo(ix, iy + 18f)
            }
        }
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(125, 0, 0, 0)
            style = Paint.Style.STROKE
            strokeWidth = 24f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(shadowPath, shadowPaint)

        // Outer casing so route stands out crisply over bright street tiles AND dark satellite tiles
        val casingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(215, 12, 16, 22)
            style = Paint.Style.STROKE
            strokeWidth = 22f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val activeCasingPath = Path().apply {
            moveTo(mappedOffsets.first().first, mappedOffsets.first().second)
            for (i in 1..fullSegCount) {
                lineTo(mappedOffsets[i].first, mappedOffsets[i].second)
            }
            if (fullSegCount < totalSegs && partialSegFraction > 0f) {
                val p0 = mappedOffsets[fullSegCount]
                val p1 = mappedOffsets[fullSegCount + 1]
                val ix = p0.first + (p1.first - p0.first) * partialSegFraction
                val iy = p0.second + (p1.second - p0.second) * partialSegFraction
                lineTo(ix, iy)
            }
        }
        canvas.drawPath(activeCasingPath, casingPaint)

        // 4-Zone Speed Heatmap Segments + 3D Extrusion Wall
        val segPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 14f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 18f
            strokeCap = Paint.Cap.ROUND
        }

        val effectiveAvatar = payload.avatarPointer ?: MapAvatarPointer.defaultForActivity(
            activityType = payload.activityType,
            avgSpeedKmh = payload.avgSpeedKmh,
            stepsCount = payload.stepsCount
        )

        var peakIdx = 0
        var peakSpd = 0.0
        var headX = mappedOffsets.first().first
        var headY = mappedOffsets.first().second
        var currentHeadSpeedKmh = payload.avgSpeedKmh

        for (i in 1..fullSegCount) {
            val p0 = mappedOffsets[i - 1]
            val p1 = mappedOffsets[i]
            val zoneColor = classifySegmentSpeedZoneColor(
                prev = routePoints[i - 1],
                curr = routePoints[i],
                segmentIndex = i,
                totalSegments = totalSegs,
                activityType = payload.activityType,
                avatarPointer = effectiveAvatar
            )
            val spd = estimatePointSpeedKmh(routePoints[i - 1], routePoints[i], i, totalSegs, payload.activityType)
            if (spd > peakSpd) {
                peakSpd = spd
                peakIdx = i
            }
            currentHeadSpeedKmh = spd
            headX = p1.first
            headY = p1.second

            wallPaint.color = zoneColor.copy(alpha = 0.36f).toArgb()
            canvas.drawLine(p0.first, p0.second + 10f, p1.first, p1.second + 10f, wallPaint)

            segPaint.color = zoneColor.toArgb()
            canvas.drawLine(p0.first, p0.second, p1.first, p1.second, segPaint)
        }

        if (fullSegCount < totalSegs && partialSegFraction > 0f) {
            val idx = fullSegCount + 1
            val p0 = mappedOffsets[idx - 1]
            val p1 = mappedOffsets[idx]
            val ix = p0.first + (p1.first - p0.first) * partialSegFraction
            val iy = p0.second + (p1.second - p0.second) * partialSegFraction
            val zoneColor = classifySegmentSpeedZoneColor(
                prev = routePoints[idx - 1],
                curr = routePoints[idx],
                segmentIndex = idx,
                totalSegments = totalSegs,
                activityType = payload.activityType,
                avatarPointer = effectiveAvatar
            )
            val spd = estimatePointSpeedKmh(routePoints[idx - 1], routePoints[idx], idx, totalSegs, payload.activityType)
            if (spd > peakSpd) {
                peakSpd = spd
                peakIdx = idx
            }
            currentHeadSpeedKmh = spd
            headX = ix
            headY = iy

            wallPaint.color = zoneColor.copy(alpha = 0.36f).toArgb()
            canvas.drawLine(p0.first, p0.second + 10f, ix, iy + 10f, wallPaint)

            segPaint.color = zoneColor.toArgb()
            canvas.drawLine(p0.first, p0.second, ix, iy, segPaint)
        }

        // Start & Current/Finish 3D Avatar Puck + Peak Speed Trophy Pin
        val startPt = mappedOffsets.first()
        val markerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#0E1318")
        }
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }

        canvas.drawCircle(startPt.first, startPt.second, 18f, markerRingPaint)
        canvas.drawCircle(startPt.first, startPt.second, 10f, whitePaint)

        // Pulsing halo + 3D Avatar Marker Puck at current moving head or finish pin
        val avatarColorInt = effectiveAvatar.accentColor.toArgb()
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = effectiveAvatar.accentColor.copy(alpha = 0.34f).toArgb()
        }
        val avatarRingStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = avatarColorInt
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        val avatarTagTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawCircle(headX, headY, 38f, haloPaint)
        canvas.drawCircle(headX, headY, 26f, markerRingPaint)
        canvas.drawCircle(headX, headY, 23f, avatarRingStrokePaint)
        canvas.drawText(
            if (isKhmer) effectiveAvatar.shortBadgeKm else effectiveAvatar.shortBadgeEn,
            headX,
            headY + 5f,
            avatarTagTextPaint
        )

        // Peak Speed Trophy Badge on Map
        val displayMaxKmh = maxOf(payload.maxSpeedKmh, peakSpd)
        val peakPt = mappedOffsets[peakIdx.coerceIn(0, mappedOffsets.lastIndex)]
        val maxBadgeText = String.format(Locale.US, "⚡ MAX %.1f km/h", displayMaxKmh)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#F59E0B")
        }
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#111518")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val bw = badgeTextPaint.measureText(maxBadgeText) + 36f
        val bh = 42f
        val bx = peakPt.first.coerceIn(mapCardRect.left + bw / 2f + 24f, mapCardRect.right - bw / 2f - 24f)
        val by = (peakPt.second - 56f).coerceIn(mapCardRect.top + 74f, mapCardRect.bottom - 110f)
        canvas.drawRoundRect(RectF(bx - bw / 2f, by, bx + bw / 2f, by + bh), 21f, 21f, badgePaint)
        canvas.drawText(maxBadgeText, bx, by + 29f, badgeTextPaint)

        // Floating Live Telemetry HUD above moving beacon during video replay frames
        if (clampedProgress < 0.98f) {
            val currentDist = payload.distanceKm * clampedProgress
            val hudText = String.format(
                Locale.US,
                "%s · %.2f km · %.1f km/h",
                if (isKhmer) effectiveAvatar.labelKm else effectiveAvatar.labelEn,
                currentDist,
                currentHeadSpeedKmh
            )
            val hudTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 21f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val hudW = hudTextPaint.measureText(hudText) + 34f
            val hudH = 40f
            val hudX = headX.coerceIn(mapCardRect.left + hudW / 2f + 20f, mapCardRect.right - hudW / 2f - 20f)
            val hudY = (headY + 34f).coerceIn(mapCardRect.top + 70f, mapCardRect.bottom - 95f)
            val hudBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.argb(225, 15, 20, 26)
            }
            canvas.drawRoundRect(RectF(hudX - hudW / 2f, hudY, hudX + hudW / 2f, hudY + hudH), 20f, 20f, hudBgPaint)
            canvas.drawText(hudText, hudX, hudY + 27f, hudTextPaint)
        }

        // Top-left Map Layer Badge inside Map Viewport
        val mapLayerLabel = when (mapStyle) {
            MapTileStyle.STREET -> "OSM STREET MAP · 3D"
            MapTileStyle.SATELLITE -> "SATELLITE IMAGERY · 3D"
            MapTileStyle.DARK -> "DARK TACTICAL MAP · 3D"
        }
        val layerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(205, 16, 21, 27)
        }
        val layerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val layerW = layerTextPaint.measureText(mapLayerLabel) + 34f
        val layerRect = RectF(mapCardRect.left + 24f, mapCardRect.top + 22f, mapCardRect.left + 24f + layerW, mapCardRect.top + 60f)
        canvas.drawRoundRect(layerRect, 19f, 19f, layerBgPaint)
        canvas.drawText(mapLayerLabel, layerRect.left + 17f, layerRect.top + 26f, layerTextPaint)

        // 4-Zone Legend Pill at Bottom of Map Viewport
        val legendRect = RectF(mapCardRect.left + 24f, mapCardRect.bottom - 66f, mapCardRect.left + 490f, mapCardRect.bottom - 20f)
        canvas.drawRoundRect(legendRect, 23f, 23f, layerBgPaint)

        val legendY = legendRect.centerY() + 7f
        val legendLabels = listOf(
            "Walk" to HeatmapWalkBlue.toArgb(),
            "Jog" to HeatmapJogGreen.toArgb(),
            "Run" to HeatmapRunOrange.toArgb(),
            "Sprint" to HeatmapSprintRed.toArgb()
        )
        var lx = legendRect.left + 24f
        val legendTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#E2E8F0")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        legendLabels.forEach { (lbl, col) ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col }
            canvas.drawCircle(lx, legendY - 7f, 7.5f, p)
            canvas.drawText(lbl, lx + 14f, legendY, legendTextPaint)
            lx += 14f + legendTextPaint.measureText(lbl) + 26f
        }

        canvas.restoreToCount(saveCount)

        // Draw crisp rounded border around the map card
        val mapCardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(65, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(mapCardRect, 48f, 48f, mapCardBorder)

        // 3. Telemetry Metrics Grid (2x3 Stat Cards, y = 965..1310)
        // Smart 6th stat cell: Never show broken "2 SPM / 20 steps" when step sensor wasn't actively stepping!
        val hasValidHumanCadence = payload.cadenceSpm in 55..220
        val minPlausibleStepsForDist = (payload.distanceKm * 450.0).toLong().coerceAtLeast(40L)
        val hasPlausibleStepCount = payload.stepsCount >= minPlausibleStepsForDist

        val sixthStatTriple = when {
            hasValidHumanCadence -> Triple(
                if (isKhmer) "ចង្វាក់ជំហាន" else "CADENCE / STEPS",
                "${payload.cadenceSpm} SPM",
                if (hasPlausibleStepCount) "${payload.stepsCount} steps" else "verified sensor"
            )
            hasPlausibleStepCount -> Triple(
                if (isKhmer) "ជំហានសរុប" else "TOTAL STEPS",
                "${payload.stepsCount}",
                "steps"
            )
            else -> {
                val estKcal = if (payload.caloriesKcal > 0L) {
                    payload.caloriesKcal.toInt()
                } else {
                    max(25, (payload.distanceKm * 64.0).roundToInt())
                }
                Triple(
                    if (isKhmer) "ថាមពលដុត" else "ENERGY BURNED",
                    "$estKcal",
                    "kcal burned"
                )
            }
        }

        val animatedDistVal = payload.distanceKm * clampedProgress
        val stats = listOf(
            Triple(
                if (isKhmer) "ចម្ងាយសរុប" else "DISTANCE",
                String.format(Locale.US, "%.2f", animatedDistVal),
                "km"
            ),
            Triple(
                if (isKhmer) "រយៈពេលហាត់" else "DURATION",
                payload.durationLabel,
                ""
            ),
            Triple(
                if (isKhmer) "ល្បឿនមធ្យម" else "AVG SPEED",
                String.format(Locale.US, "%.1f", payload.avgSpeedKmh),
                "km/h"
            ),
            Triple(
                if (isKhmer) "ល្បឿនខ្ពស់បំផុត" else "MAX SPEED",
                String.format(Locale.US, "%.1f", displayMaxKmh),
                "km/h"
            ),
            Triple(
                if (isKhmer) "ល្បឿន Pace" else "PACE",
                payload.paceLabel.replace("/km", "").trim(),
                "/km"
            ),
            sixthStatTriple
        )

        val statCardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#141C24")
        }
        val colW = (w - 144f - 36f) / 3f
        val rowH = 152f
        val labelP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#94A3B8")
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val unitP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        stats.forEachIndexed { idx, (label, valueStr, unitStr) ->
            val col = idx % 3
            val row = idx / 3
            val left = 72f + col * (colW + 18f)
            val top = 965f + row * (rowH + 18f)
            val rect = RectF(left, top, left + colW, top + rowH)
            canvas.drawRoundRect(rect, 28f, 28f, statCardBg)
            canvas.drawRoundRect(rect, 28f, 28f, mapCardBorder)

            canvas.drawText(label, left + 24f, top + 42f, labelP)
            canvas.drawText(valueStr, left + 24f, top + 102f, valP)
            if (unitStr.isNotBlank()) {
                canvas.drawText(unitStr, left + 24f, top + 134f, unitP)
            }
        }

        // Bottom watermark
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#64748B")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Recorded with AstraFit · Live GPS Map & 3D Speed Heatmap",
            w / 2f,
            1392f,
            footerPaint
        )

        return bmp
    }

    private fun drawOfflineVectorMapBackdrop(
        canvas: Canvas,
        rect: RectF,
        mapStyle: MapTileStyle
    ) {
        val landColor = when (mapStyle) {
            MapTileStyle.STREET -> android.graphics.Color.parseColor("#E9EFE6")
            MapTileStyle.SATELLITE -> android.graphics.Color.parseColor("#182820")
            MapTileStyle.DARK -> android.graphics.Color.parseColor("#161F28")
        }
        val parkColor = when (mapStyle) {
            MapTileStyle.STREET -> android.graphics.Color.parseColor("#C8E3C4")
            MapTileStyle.SATELLITE -> android.graphics.Color.parseColor("#1F3829")
            MapTileStyle.DARK -> android.graphics.Color.parseColor("#1B2B24")
        }
        val riverColor = when (mapStyle) {
            MapTileStyle.STREET -> android.graphics.Color.parseColor("#93C5FD")
            MapTileStyle.SATELLITE -> android.graphics.Color.parseColor("#0F2942")
            MapTileStyle.DARK -> android.graphics.Color.parseColor("#15304B")
        }
        val minorRoadColor = when (mapStyle) {
            MapTileStyle.STREET -> android.graphics.Color.parseColor("#FFFFFF")
            MapTileStyle.SATELLITE -> android.graphics.Color.argb(65, 255, 255, 255)
            MapTileStyle.DARK -> android.graphics.Color.parseColor("#24303D")
        }
        val majorRoadColor = when (mapStyle) {
            MapTileStyle.STREET -> android.graphics.Color.parseColor("#FDE047")
            MapTileStyle.SATELLITE -> android.graphics.Color.parseColor("#F59E0B")
            MapTileStyle.DARK -> android.graphics.Color.parseColor("#334155")
        }

        canvas.drawRect(rect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = landColor })

        // Park polygons
        val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = parkColor }
        canvas.drawRoundRect(
            RectF(rect.left + 40f, rect.top + 60f, rect.left + 320f, rect.top + 250f),
            28f,
            28f,
            parkPaint
        )
        canvas.drawRoundRect(
            RectF(rect.right - 340f, rect.bottom - 260f, rect.right - 50f, rect.bottom - 60f),
            28f,
            28f,
            parkPaint
        )

        // Winding river channel across the map
        val riverPath = Path().apply {
            moveTo(rect.left + rect.width() * 0.72f, rect.top)
            cubicTo(
                rect.left + rect.width() * 0.62f,
                rect.top + rect.height() * 0.35f,
                rect.left + rect.width() * 0.86f,
                rect.top + rect.height() * 0.65f,
                rect.left + rect.width() * 0.76f,
                rect.bottom
            )
        }
        val riverPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = riverColor
            style = Paint.Style.STROKE
            strokeWidth = 68f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawPath(riverPath, riverPaint)

        // Street grid blocks
        val minorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = minorRoadColor
            style = Paint.Style.STROKE
            strokeWidth = 7f
        }
        var x = rect.left + 70f
        while (x < rect.right) {
            canvas.drawLine(x, rect.top, x - 35f, rect.bottom, minorPaint)
            x += 95f
        }
        var y = rect.top + 70f
        while (y < rect.bottom) {
            canvas.drawLine(rect.left, y, rect.right, y + 25f, minorPaint)
            y += 88f
        }

        // Major arterial boulevards
        val majorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = majorRoadColor
            style = Paint.Style.STROKE
            strokeWidth = 13f
        }
        canvas.drawLine(rect.left, rect.top + rect.height() * 0.42f, rect.right, rect.top + rect.height() * 0.36f, majorPaint)
        canvas.drawLine(rect.left + rect.width() * 0.38f, rect.top, rect.left + rect.width() * 0.44f, rect.bottom, majorPaint)
    }

    /**
     * Encodes an animated H.264 MP4 Video (720x960 @ 24fps) of the 3D Route Replay
     * over the real map tiles using Android's built-in MediaCodec + MediaMuxer,
     * scaled to the user's chosen [speedMultiplier] (0.2x slow-mo up to 2.0x fast replay)
     * with exact deterministic frame presentation timestamps.
     */
    suspend fun encodeWorkoutReplayVideoMp4(
        context: Context,
        payload: WorkoutPosterPayload,
        accentColor: Color,
        isKhmer: Boolean,
        mapStyle: MapTileStyle,
        speedMultiplier: Float = 1.0f,
        onProgress: (Int) -> Unit = {}
    ): File? = withContext(Dispatchers.Default) {
        runCatching {
            preloadMapTilesForPayload(context, payload, mapStyle)

            val clampedSpeed = speedMultiplier.coerceIn(0.2f, 2.0f)
            val speedTag = String.format(Locale.US, "%.1fx", clampedSpeed).replace(".", "_")
            val postersDir = File(context.cacheDir, "posters").apply { mkdirs() }
            val safeName = payload.title.ifBlank { payload.activityType }
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .take(24)
            val mp4File = File(postersDir, "AstraFit_3D_Replay_${safeName}_${speedTag}.mp4")
            if (mp4File.exists()) mp4File.delete()

            val videoW = 720
            val videoH = 960
            val fps = 24
            val frameDurationUs = 1_000_000L / fps
            // Base 1.0x duration = 4.0s (96 frames); 0.5x = 8.0s (192 frames); 0.2x = 12.0s (288 frames); 2.0x = 2.0s (48 frames)
            val targetDurationSec = (4.0f / clampedSpeed).coerceIn(2.0f, 12.0f)
            val totalFrames = (targetDurationSec * fps).roundToInt().coerceIn(48, 288)

            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, videoW, videoH).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, 4_000_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            encoder.start()

            val muxer = MediaMuxer(mp4File.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val bufferInfo = MediaCodec.BufferInfo()
            var trackIndex = -1
            var muxerStarted = false
            var encodedSampleIndex = 0L

            fun drainEncoder(endOfStream: Boolean) {
                if (endOfStream) {
                    encoder.signalEndOfInputStream()
                }
                while (true) {
                    val outIndex = encoder.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
                    if (outIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
                        if (!endOfStream) break
                    } else if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(encoder.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                    } else if (outIndex >= 0) {
                        val encodedData = encoder.getOutputBuffer(outIndex)
                        if (encodedData != null && bufferInfo.size > 0 && muxerStarted) {
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                // Enforce exact monotonic presentation timestamps at 24fps so the exported MP4
                                // plays back at the exact selected speedMultiplier rather than CPU render speed.
                                bufferInfo.presentationTimeUs = encodedSampleIndex * frameDurationUs
                                encodedSampleIndex++
                                encodedData.position(bufferInfo.offset)
                                encodedData.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                            }
                        }
                        encoder.releaseOutputBuffer(outIndex, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            break
                        }
                    }
                }
            }

            try {
                // First 82% of frames draw the route progressively 0..100%; final 18% holds on 100% completion
                val activeDrawFrames = (totalFrames * 0.82f).roundToInt().coerceAtLeast(24)
                for (frameIdx in 0 until totalFrames) {
                    val progress = (frameIdx.toFloat() / activeDrawFrames.toFloat()).coerceIn(0.04f, 1.0f)
                    val frameBmp = renderPosterBitmap(
                        context = context,
                        payload = payload,
                        accentColor = accentColor,
                        isKhmer = isKhmer,
                        mapStyle = mapStyle,
                        routeProgress = progress,
                        targetWidth = videoW,
                        targetHeight = videoH
                    )

                    val surfaceCanvas = inputSurface.lockCanvas(Rect(0, 0, videoW, videoH))
                    surfaceCanvas.drawBitmap(frameBmp, 0f, 0f, null)
                    inputSurface.unlockCanvasAndPost(surfaceCanvas)
                    frameBmp.recycle()

                    drainEncoder(endOfStream = false)
                    onProgress(((frameIdx + 1) * 100) / totalFrames)
                }
                drainEncoder(endOfStream = true)
            } finally {
                runCatching { encoder.stop() }
                runCatching { encoder.release() }
                runCatching { inputSurface.release() }
                if (muxerStarted) {
                    runCatching { muxer.stop() }
                }
                runCatching { muxer.release() }
            }

            mp4File.takeIf { it.exists() && it.length() > 1024L }
        }.getOrNull()
    }

    /**
     * Saves the 1080x1440 PNG Poster directly to the user's device Gallery (Pictures/AstraFit).
     */
    suspend fun savePhotoToGallery(
        context: Context,
        bitmap: Bitmap,
        payload: WorkoutPosterPayload
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = payload.title.ifBlank { payload.activityType }
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .take(24)
            val fileName = "AstraFit_${safeName}_${System.currentTimeMillis()}.png"
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AstraFit")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }

    /**
     * Saves the encoded MP4 3D Route Replay Video directly to the user's device Gallery (Movies/AstraFit).
     */
    suspend fun saveVideoToGallery(
        context: Context,
        mp4File: File,
        payload: WorkoutPosterPayload
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = payload.title.ifBlank { payload.activityType }
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .take(24)
            val fileName = "AstraFit_Replay_${safeName}_${System.currentTimeMillis()}.mp4"
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AstraFit")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(mp4File).use { input ->
                    input.copyTo(out)
                }
                out.flush()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }

    fun sharePosterBitmap(
        context: Context,
        bitmap: Bitmap,
        payload: WorkoutPosterPayload
    ) {
        runCatching {
            val postersDir = File(context.cacheDir, "posters").apply { mkdirs() }
            val safeName = payload.title.ifBlank { payload.activityType }
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .take(24)
            val outFile = File(postersDir, "AstraFit_Poster_${safeName}.png")
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )

            val shareText = String.format(
                Locale.US,
                "AstraFit %s · %.2f km in %s (Avg %.1f km/h · Max %.1f km/h)",
                payload.title.ifBlank { payload.activityType },
                payload.distanceKm,
                payload.durationLabel,
                payload.avgSpeedKmh,
                payload.maxSpeedKmh
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share AstraFit 3D Workout Photo").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    fun shareVideoMp4(
        context: Context,
        mp4File: File,
        payload: WorkoutPosterPayload
    ) {
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                mp4File
            )
            val shareText = String.format(
                Locale.US,
                "AstraFit 3D Route Replay Video · %s (%.2f km in %s · Max %.1f km/h)",
                payload.title.ifBlank { payload.activityType },
                payload.distanceKm,
                payload.durationLabel,
                payload.maxSpeedKmh
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share AstraFit 3D Workout Video (MP4)").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}

@Composable
fun WorkoutPosterPreviewDialog(
    payload: WorkoutPosterPayload,
    isKhmer: Boolean,
    initialVideoSpeedMultiplier: Float = 1.0f,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAstraPalette.current
    val scope = rememberCoroutineScope()

    var exportMode by remember { mutableStateOf(PosterExportMediaMode.PHOTO_PNG) }
    var selectedMapStyle by remember { mutableStateOf(MapTileStyle.STREET) }
    var videoSpeedMultiplier by remember(initialVideoSpeedMultiplier) {
        mutableFloatStateOf(initialVideoSpeedMultiplier.coerceIn(0.2f, 2.0f))
    }
    var showCustomVideoSpeedSlider by remember { mutableStateOf(false) }
    var loadedTileRevision by remember { mutableIntStateOf(0) }
    var isEncodingVideo by remember { mutableStateOf(false) }
    var encodingProgressPct by remember { mutableIntStateOf(0) }
    var statusBannerMessage by remember { mutableStateOf<String?>(null) }

    // Preload real Web Mercator map tiles for the route bounding box whenever map style changes
    LaunchedEffect(payload, selectedMapStyle) {
        val loaded = WorkoutPosterExporter.preloadMapTilesForPayload(
            context = context,
            payload = payload,
            mapStyle = selectedMapStyle
        )
        if (loaded > 0) {
            loadedTileRevision++
        }
    }

    // Live speed-responsive progress loop when previewing Video (MP4) mode
    var liveVideoProgress by remember { mutableFloatStateOf(0.06f) }
    LaunchedEffect(exportMode, videoSpeedMultiplier) {
        if (exportMode == PosterExportMediaMode.VIDEO_MP4) {
            val tickMs = 70L
            while (isActive) {
                val clampedSpeed = videoSpeedMultiplier.coerceIn(0.2f, 2.0f)
                val loopDurationSec = (4.0f / clampedSpeed).coerceIn(2.0f, 12.0f)
                val stepDelta = (tickMs / 1000f) / (loopDurationSec * 0.84f)
                val next = liveVideoProgress + stepDelta
                if (next >= 1.16f) {
                    liveVideoProgress = 0.06f
                } else {
                    liveVideoProgress = next
                }
                delay(tickMs)
            }
        } else {
            liveVideoProgress = 1.0f
        }
    }

    val effectiveProgress = if (exportMode == PosterExportMediaMode.VIDEO_MP4) {
        liveVideoProgress.coerceIn(0.06f, 1.0f)
    } else {
        1.0f
    }

    val estimatedVideoDurationSec = remember(videoSpeedMultiplier) {
        (4.0f / videoSpeedMultiplier.coerceIn(0.2f, 2.0f)).coerceIn(2.0f, 12.0f)
    }

    val posterBitmap = remember(
        payload,
        palette.accent,
        isKhmer,
        selectedMapStyle,
        loadedTileRevision,
        ((effectiveProgress * 28f).roundToInt())
    ) {
        WorkoutPosterExporter.renderPosterBitmap(
            context = context,
            payload = payload,
            accentColor = palette.accent,
            isKhmer = isKhmer,
            mapStyle = selectedMapStyle,
            routeProgress = effectiveProgress,
            targetWidth = 720,
            targetHeight = 960
        )
    }

    Dialog(
        onDismissRequest = { if (!isEncodingVideo) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF12161B),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                .testTag("workout_poster_preview_dialog")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isKhmer) {
                                "រក្សាទុកជា រូបភាព 3D ឬ វីដេអូ MP4"
                            } else {
                                "3D Map Photo & Video (MP4) Export"
                            },
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isKhmer) {
                                "បង្ហាញផែនទី GPS ពិតប្រាកដ · កំណត់ល្បឿនវីដេអូ 0.2x–2.0x"
                            } else {
                                "Real GPS map · Custom 0.2x–2.0x video speed · Save or Share"
                            },
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }

                    IconButton(
                        onClick = { if (!isEncodingVideo) onDismiss() },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .testTag("close_poster_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close poster preview",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Format Switcher (Photo PNG vs Video MP4) + Map Layer Switcher (Street / Sat / Dark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Photo vs Video MP4 Selector
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PosterChipButton(
                            label = if (isKhmer) "រូបភាព (PNG)" else "Photo (PNG)",
                            selected = exportMode == PosterExportMediaMode.PHOTO_PNG,
                            activeColor = Color(0xFF08B4D4),
                            tag = "poster_mode_photo_tab",
                            onClick = {
                                exportMode = PosterExportMediaMode.PHOTO_PNG
                                statusBannerMessage = null
                            }
                        )
                        PosterChipButton(
                            label = if (isKhmer) "វីដេអូ (MP4)" else "Video (MP4)",
                            selected = exportMode == PosterExportMediaMode.VIDEO_MP4,
                            activeColor = Color(0xFFF59E0B),
                            tag = "poster_mode_video_tab",
                            onClick = {
                                exportMode = PosterExportMediaMode.VIDEO_MP4
                                statusBannerMessage = null
                            }
                        )
                    }

                    // Street / Sat / Dark Map Layer Selector
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            MapTileStyle.STREET to "Street",
                            MapTileStyle.SATELLITE to "Sat",
                            MapTileStyle.DARK to "Dark"
                        ).forEach { (style, label) ->
                            PosterChipButton(
                                label = label,
                                selected = selectedMapStyle == style,
                                activeColor = Color(0xFF22C55E),
                                tag = "poster_map_style_${style.name.lowercase()}",
                                onClick = { selectedMapStyle = style }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Video Replay Speed Control Bar (always accessible; tapping any speed activates Video MP4 mode!)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("poster_video_speed_selector_bar")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Speed,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isKhmer) {
                                        String.format(
                                            Locale.US,
                                            "ល្បឿនវីដេអូ · %.1fx (%.1fs)",
                                            videoSpeedMultiplier,
                                            estimatedVideoDurationSec
                                        )
                                    } else {
                                        String.format(
                                            Locale.US,
                                            "VIDEO SPEED · %.1fx (%.1fs MP4)",
                                            videoSpeedMultiplier,
                                            estimatedVideoDurationSec
                                        )
                                    },
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                )
                            }

                            PosterChipButton(
                                label = if (isKhmer) "កំណត់ផ្ទាល់ 0.2x–2.0x" else "Custom 0.2x–2.0x",
                                selected = showCustomVideoSpeedSlider,
                                activeColor = Color(0xFFF59E0B),
                                tag = "poster_video_custom_speed_toggle",
                                onClick = {
                                    exportMode = PosterExportMediaMode.VIDEO_MP4
                                    showCustomVideoSpeedSlider = !showCustomVideoSpeedSlider
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PosterVideoSpeedPresets.forEach { preset ->
                                val isSelected = abs(videoSpeedMultiplier - preset) < 0.04f
                                Surface(
                                    onClick = {
                                        exportMode = PosterExportMediaMode.VIDEO_MP4
                                        videoSpeedMultiplier = preset
                                        statusBannerMessage = null
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.10f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag(
                                            "poster_video_speed_${
                                                String.format(Locale.US, "%.1f", preset).replace(".", "_")
                                            }"
                                        )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = String.format(Locale.US, "%.1fx", preset),
                                            color = if (isSelected) Color(0xFF111518) else Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (showCustomVideoSpeedSlider) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "0.2x",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Slider(
                                    value = videoSpeedMultiplier.coerceIn(0.2f, 2.0f),
                                    onValueChange = { raw ->
                                        exportMode = PosterExportMediaMode.VIDEO_MP4
                                        videoSpeedMultiplier = ((raw * 10f).roundToInt() / 10f).coerceIn(0.2f, 2.0f)
                                    },
                                    valueRange = 0.2f..2.0f,
                                    steps = 17,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFFF59E0B),
                                        activeTrackColor = Color(0xFFF59E0B)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                        .testTag("poster_video_custom_speed_slider")
                                )
                                Text(
                                    text = "2.0x",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3:4 Poster / Live Video Replay Preview Viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                ) {
                    Image(
                        bitmap = posterBitmap.asImageBitmap(),
                        contentDescription = "AstraFit 3D Workout Photo and Video Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (exportMode == PosterExportMediaMode.VIDEO_MP4) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFF59E0B),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Movie,
                                    contentDescription = null,
                                    tint = Color(0xFF111518),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        if (isKhmer) "វីដេអូ 3D · %.1fx (%.1fs)" else "3D VIDEO · %.1fx (%.1fs)",
                                        videoSpeedMultiplier,
                                        estimatedVideoDurationSec
                                    ),
                                    color = Color(0xFF111518),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Encoding Progress or Saved Confirmation Banner
                if (isEncodingVideo) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFFF59E0B),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isKhmer) {
                                    String.format(
                                        Locale.US,
                                        "កំពុងបង្កើតវីដេអូ 3D MP4 (%.1fx)... %d%%",
                                        videoSpeedMultiplier,
                                        encodingProgressPct
                                    )
                                } else {
                                    String.format(
                                        Locale.US,
                                        "Rendering 3D Replay MP4 Video (%.1fx)... %d%%",
                                        videoSpeedMultiplier,
                                        encodingProgressPct
                                    )
                                },
                                color = Color(0xFFF59E0B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (!statusBannerMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF22C55E).copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("poster_saved_status_banner")
                    ) {
                        Text(
                            text = statusBannerMessage.orEmpty(),
                            color = Color(0xFF4ADE80),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Action Buttons: Save to Gallery (Photo or Video MP4) + Share (Photo or Video MP4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. Save to Gallery Button
                    OutlinedButton(
                        onClick = {
                            if (isEncodingVideo) return@OutlinedButton
                            scope.launch {
                                if (exportMode == PosterExportMediaMode.PHOTO_PNG) {
                                    val hiResBmp = withContext(Dispatchers.Default) {
                                        WorkoutPosterExporter.renderPosterBitmap(
                                            context = context,
                                            payload = payload,
                                            accentColor = palette.accent,
                                            isKhmer = isKhmer,
                                            mapStyle = selectedMapStyle,
                                            routeProgress = 1.0f,
                                            targetWidth = 1080,
                                            targetHeight = 1440
                                        )
                                    }
                                    val ok = WorkoutPosterExporter.savePhotoToGallery(context, hiResBmp, payload)
                                    statusBannerMessage = if (ok) {
                                        if (isKhmer) "បានរក្សាទុករូបភាព 3D ចូលក្នុង Gallery!" else "Saved 3D Map Photo to Gallery (Pictures/AstraFit)"
                                    } else {
                                        if (isKhmer) "មិនអាចរក្សាទុករូបភាពបានទេ" else "Unable to save photo to Gallery"
                                    }
                                } else {
                                    isEncodingVideo = true
                                    encodingProgressPct = 0
                                    val mp4File = WorkoutPosterExporter.encodeWorkoutReplayVideoMp4(
                                        context = context,
                                        payload = payload,
                                        accentColor = palette.accent,
                                        isKhmer = isKhmer,
                                        mapStyle = selectedMapStyle,
                                        speedMultiplier = videoSpeedMultiplier,
                                        onProgress = { pct -> encodingProgressPct = pct }
                                    )
                                    isEncodingVideo = false
                                    if (mp4File != null) {
                                        val ok = WorkoutPosterExporter.saveVideoToGallery(context, mp4File, payload)
                                        statusBannerMessage = if (ok) {
                                            if (isKhmer) {
                                                String.format(Locale.US, "បានរក្សាទុកវីដេអូ 3D MP4 (%.1fx) ចូលក្នុង Gallery!", videoSpeedMultiplier)
                                            } else {
                                                String.format(Locale.US, "Saved 3D Replay Video (%.1fx MP4) to Gallery (Movies/AstraFit)", videoSpeedMultiplier)
                                            }
                                        } else {
                                            if (isKhmer) "បានបង្កើតវីដេអូ MP4 រួចរាល់" else "MP4 Video ready to share"
                                        }
                                    } else {
                                        statusBannerMessage = if (isKhmer) "បរាជ័យក្នុងការបង្កើតវីដេអូ MP4" else "MP4 video encoding failed on this device"
                                    }
                                }
                            }
                        },
                        enabled = !isEncodingVideo,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_poster_media_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (exportMode) {
                                PosterExportMediaMode.PHOTO_PNG -> if (isKhmer) "រក្សាទុករូប" else "Save Photo"
                                PosterExportMediaMode.VIDEO_MP4 -> if (isKhmer) "រក្សាទុកវីដេអូ" else "Save Video"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    // 2. Share Photo or Share Video MP4 Button
                    Button(
                        onClick = {
                            if (isEncodingVideo) return@Button
                            scope.launch {
                                if (exportMode == PosterExportMediaMode.PHOTO_PNG) {
                                    val hiResBmp = withContext(Dispatchers.Default) {
                                        WorkoutPosterExporter.renderPosterBitmap(
                                            context = context,
                                            payload = payload,
                                            accentColor = palette.accent,
                                            isKhmer = isKhmer,
                                            mapStyle = selectedMapStyle,
                                            routeProgress = 1.0f,
                                            targetWidth = 1080,
                                            targetHeight = 1440
                                        )
                                    }
                                    WorkoutPosterExporter.sharePosterBitmap(
                                        context = context,
                                        bitmap = hiResBmp,
                                        payload = payload
                                    )
                                } else {
                                    isEncodingVideo = true
                                    encodingProgressPct = 0
                                    val mp4File = WorkoutPosterExporter.encodeWorkoutReplayVideoMp4(
                                        context = context,
                                        payload = payload,
                                        accentColor = palette.accent,
                                        isKhmer = isKhmer,
                                        mapStyle = selectedMapStyle,
                                        speedMultiplier = videoSpeedMultiplier,
                                        onProgress = { pct -> encodingProgressPct = pct }
                                    )
                                    isEncodingVideo = false
                                    if (mp4File != null) {
                                        WorkoutPosterExporter.shareVideoMp4(
                                            context = context,
                                            mp4File = mp4File,
                                            payload = payload
                                        )
                                    } else {
                                        statusBannerMessage = if (isKhmer) "បរាជ័យក្នុងការបង្កើតវីដេអូ MP4" else "MP4 video encoding failed on this device"
                                    }
                                }
                            }
                        },
                        enabled = !isEncodingVideo,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (exportMode == PosterExportMediaMode.VIDEO_MP4) {
                                Color(0xFFF59E0B)
                            } else {
                                Color(0xFF08B4D4)
                            },
                            contentColor = if (exportMode == PosterExportMediaMode.VIDEO_MP4) {
                                Color(0xFF111518)
                            } else {
                                Color.White
                            }
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1.15f)
                            .height(48.dp)
                            .testTag("share_poster_now_button")
                    ) {
                        Icon(
                            imageVector = if (exportMode == PosterExportMediaMode.VIDEO_MP4) {
                                Icons.Outlined.Movie
                            } else {
                                Icons.Outlined.Share
                            },
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (exportMode) {
                                PosterExportMediaMode.PHOTO_PNG -> if (isKhmer) "Share រូបភាព 3D" else "Share Photo"
                                PosterExportMediaMode.VIDEO_MP4 -> if (isKhmer) "Share វីដេអូ MP4" else "Share Video MP4"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterChipButton(
    label: String,
    selected: Boolean,
    activeColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) activeColor else Color.White.copy(alpha = 0.10f),
        modifier = Modifier.testTag(tag)
    ) {
        Text(
            text = label,
            color = if (selected && activeColor == Color(0xFFF59E0B)) Color(0xFF111518) else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
