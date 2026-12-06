package com.meyastra.astrafit.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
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
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val points: List<GpsCoordinatePoint> = emptyList(),
    val timestampMs: Long = System.currentTimeMillis()
)

object WorkoutPosterExporter {

    /**
     * Generates a high-resolution (1080x1440) 3D Speed Heatmap Story Poster Bitmap
     * suitable for sharing directly to Telegram, Instagram Stories, or Facebook.
     */
    fun renderPosterBitmap(
        payload: WorkoutPosterPayload,
        accentColor: Color,
        isKhmer: Boolean = false
    ): Bitmap {
        val w = 1080
        val h = 1440
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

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

        // Subtle 3D perspective studio grid lines
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(18, 255, 255, 255)
            strokeWidth = 2f
        }
        for (gx in 90 until w step 120) {
            canvas.drawLine(gx.toFloat(), 0f, gx.toFloat(), h.toFloat(), gridPaint)
        }
        for (gy in 120 until h step 120) {
            canvas.drawLine(0f, gy.toFloat(), w.toFloat(), gy.toFloat(), gridPaint)
        }

        // Top Header Pill ("ASTRAFIT · 3D SPEED STUDIO")
        val headerPillRect = RectF(72f, 72f, 520f, 134f)
        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(38, 255, 255, 255)
        }
        canvas.drawRoundRect(headerPillRect, 31f, 31f, pillBgPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb }
        canvas.drawCircle(108f, 103f, 11f, dotPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.12f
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
            textSize = 58f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cleanTitle = payload.title.ifBlank { "${payload.activityType} Session" }
        canvas.drawText(cleanTitle.take(24), 72f, 224f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subText = if (isKhmer) {
            "${payload.activityType.uppercase()} · ខ្សែផ្លូវ GPS ប្តូរពណ៌តាមល្បឿន 3D"
        } else {
            "${payload.activityType.uppercase()} · 3D 4-ZONE SPEED HEATMAP"
        }
        canvas.drawText(subText, 72f, 270f, subPaint)

        // 2. Central 3D Route Viewport Card (y = 315..925)
        val mapCardRect = RectF(72f, 315f, w - 72f, 925f)
        val mapCardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#141C24")
        }
        val mapCardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(55, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(mapCardRect, 48f, 48f, mapCardBg)
        canvas.drawRoundRect(mapCardRect, 48f, 48f, mapCardBorder)

        // Draw 3D Perspective Route Polyline inside mapCardRect
        val routePoints = if (payload.points.size >= 2) {
            payload.points
        } else {
            // Stylish synthetic 3D loop preview if workout was logged without multi-point GPS polyline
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

        val minLat = routePoints.minOf { it.latitude }
        val maxLat = routePoints.maxOf { it.latitude }
        val minLng = routePoints.minOf { it.longitude }
        val maxLng = routePoints.maxOf { it.longitude }
        val latSpan = (maxLat - minLat).coerceAtLeast(0.0005)
        val lngSpan = (maxLng - minLng).coerceAtLeast(0.0005)

        val padX = 115f
        val padY = 110f
        val innerLeft = mapCardRect.left + padX
        val innerRight = mapCardRect.right - padX
        val innerTop = mapCardRect.top + padY
        val innerBottom = mapCardRect.bottom - padY
        val innerW = (innerRight - innerLeft).coerceAtLeast(10f)
        val innerH = (innerBottom - innerTop).coerceAtLeast(10f)

        val mappedOffsets = routePoints.map { pt ->
            val nx = ((pt.longitude - minLng) / lngSpan).toFloat().coerceIn(0f, 1f)
            val ny = (1.0 - (pt.latitude - minLat) / latSpan).toFloat().coerceIn(0f, 1f)
            // Apply subtle 3D perspective trapezoid foreshortening toward the top horizon
            val perspectiveScale = 0.78f + 0.22f * ny
            val centerX = (innerLeft + innerRight) / 2f
            val rawX = innerLeft + nx * innerW
            val px = centerX + (rawX - centerX) * perspectiveScale
            val py = innerTop + ny * innerH
            px to py
        }

        // 3D Ground Shadow under the route
        val shadowPath = Path().apply {
            moveTo(mappedOffsets.first().first, mappedOffsets.first().second + 22f)
            for (i in 1 until mappedOffsets.size) {
                lineTo(mappedOffsets[i].first, mappedOffsets[i].second + 22f)
            }
        }
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(110, 0, 0, 0)
            style = Paint.Style.STROKE
            strokeWidth = 26f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(shadowPath, shadowPaint)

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

        val totalSegs = (mappedOffsets.size - 1).coerceAtLeast(1)
        var peakIdx = 0
        var peakSpd = 0.0
        for (i in 1 until mappedOffsets.size) {
            val p0 = mappedOffsets[i - 1]
            val p1 = mappedOffsets[i]
            val zoneColor = classifySegmentSpeedZoneColor(
                prev = routePoints[i - 1],
                curr = routePoints[i],
                segmentIndex = i,
                totalSegments = totalSegs,
                activityType = payload.activityType
            )
            val spd = estimatePointSpeedKmh(routePoints[i - 1], routePoints[i], i, totalSegs, payload.activityType)
            if (spd > peakSpd) {
                peakSpd = spd
                peakIdx = i
            }
            wallPaint.color = zoneColor.copy(alpha = 0.32f).toArgb()
            canvas.drawLine(p0.first, p0.second + 11f, p1.first, p1.second + 11f, wallPaint)

            segPaint.color = zoneColor.toArgb()
            canvas.drawLine(p0.first, p0.second, p1.first, p1.second, segPaint)
        }

        // Start & Finish 3D Pins + Peak Speed Trophy Pin
        val startPt = mappedOffsets.first()
        val endPt = mappedOffsets.last()
        val peakPt = mappedOffsets[peakIdx.coerceIn(0, mappedOffsets.lastIndex)]

        val markerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#0E1318")
        }
        canvas.drawCircle(startPt.first, startPt.second, 18f, markerRingPaint)
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
        canvas.drawCircle(startPt.first, startPt.second, 10f, whitePaint)

        canvas.drawCircle(endPt.first, endPt.second, 22f, markerRingPaint)
        canvas.drawCircle(endPt.first, endPt.second, 13f, dotPaint)

        // Peak Speed Trophy Badge on Poster Map
        val displayMaxKmh = maxOf(payload.maxSpeedKmh, peakSpd)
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
        val bx = peakPt.first.coerceIn(mapCardRect.left + bw / 2f + 20f, mapCardRect.right - bw / 2f - 20f)
        val by = (peakPt.second - 54f).coerceAtLeast(mapCardRect.top + 24f)
        canvas.drawRoundRect(RectF(bx - bw / 2f, by, bx + bw / 2f, by + bh), 21f, 21f, badgePaint)
        canvas.drawText(maxBadgeText, bx, by + 29f, badgeTextPaint)

        // 4-Zone Legend Strip at Bottom of Map Viewport
        val legendY = mapCardRect.bottom - 38f
        val legendLabels = listOf(
            "Walk" to HeatmapWalkBlue.toArgb(),
            "Jog" to HeatmapJogGreen.toArgb(),
            "Run" to HeatmapRunOrange.toArgb(),
            "Sprint" to HeatmapSprintRed.toArgb()
        )
        var lx = mapCardRect.left + 44f
        val legendTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#CBD5E1")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        legendLabels.forEach { (lbl, col) ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col }
            canvas.drawCircle(lx, legendY - 7f, 8f, p)
            canvas.drawText(lbl, lx + 16f, legendY, legendTextPaint)
            lx += 16f + legendTextPaint.measureText(lbl) + 34f
        }

        // 3. Telemetry Metrics Grid (2x3 Stat Cards, y = 965..1310)
        val stats = listOf(
            Triple(
                if (isKhmer) "ចម្ងាយសរុប" else "DISTANCE",
                String.format(Locale.US, "%.2f", payload.distanceKm),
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
            Triple(
                if (isKhmer) "ចង្វាក់ជំហាន" else "STEPS / SPM",
                if (payload.cadenceSpm > 0) "${payload.cadenceSpm} SPM" else "${payload.stepsCount}",
                if (payload.cadenceSpm > 0) "${payload.stepsCount} steps" else "steps"
            )
        )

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
            canvas.drawRoundRect(rect, 28f, 28f, mapCardBg)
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
            "Recorded with AstraFit · Ghost Pacer & 3D Speed Heatmap",
            w / 2f,
            1392f,
            footerPaint
        )

        return bmp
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
            val chooser = Intent.createChooser(intent, "Share AstraFit 3D Workout Poster").apply {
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
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAstraPalette.current
    val posterBitmap = remember(payload, palette.accent, isKhmer) {
        WorkoutPosterExporter.renderPosterBitmap(
            payload = payload,
            accentColor = palette.accent,
            isKhmer = isKhmer
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF12161B),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                .testTag("workout_poster_preview_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isKhmer) "កាតរូបភាពសង្ខេបការហាត់ប្រាណ 3D" else "3D Workout Story Poster",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isKhmer) {
                                "ចែករំលែកទៅ Telegram, Instagram Story ឬ Facebook"
                            } else {
                                "Ready for Telegram, Instagram Stories & Facebook"
                            },
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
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

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                ) {
                    Image(
                        bitmap = posterBitmap.asImageBitmap(),
                        contentDescription = "AstraFit 3D Workout Poster Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = if (isKhmer) "បិទ" else "Close",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            WorkoutPosterExporter.sharePosterBitmap(
                                context = context,
                                bitmap = posterBitmap,
                                payload = payload
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF08B4D4),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_poster_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isKhmer) "Share កាតរូបភាព 3D" else "Share Story Poster",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
