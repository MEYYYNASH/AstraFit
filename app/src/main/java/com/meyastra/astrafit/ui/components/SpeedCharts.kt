package com.meyastra.astrafit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.PaceUnit
import com.meyastra.astrafit.domain.model.SpeedSamplePoint
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.domain.model.SpeedZoneMetrics
import com.meyastra.astrafit.domain.model.SpeedZoneThresholds
import com.meyastra.astrafit.domain.model.SpeedZoneType
import java.util.Locale

val AstraVelocityBlue = Color(0xFF2563EB)

@Composable
fun LiveSpeedGraphCard(
    samples: List<SpeedSamplePoint>,
    speedUnit: SpeedUnit,
    cardColor: Color,
    textColor: Color,
    secondaryColor: Color,
    title: String = "Live Speed Graph",
    accentColor: Color = AstraVelocityBlue,
    modifier: Modifier = Modifier
) {
    val recent = if (samples.size > 80) samples.takeLast(80) else samples
    val peakKmh = recent.maxOfOrNull { it.speedKmh } ?: 0.0
    val chartCeilingKmh = maxOf(peakKmh * 1.2, 12.0)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_speed_graph_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (recent.isNotEmpty()) {
                        "Peak ${SpeedCalculator.formatSpeedWithUnit(peakKmh, speedUnit)}"
                    } else {
                        "Waiting for motion"
                    },
                    color = accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
            ) {
                if (recent.size < 2) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(secondaryColor.copy(alpha = 0.07f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Real-time GPS speed curve plots automatically as you move",
                            color = secondaryColor,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val topPad = 10.dp.toPx()
                        val bottomPad = 10.dp.toPx()
                        val usableH = (h - topPad - bottomPad).coerceAtLeast(10f)

                        // Subtle horizontal gridlines
                        val gridColor = secondaryColor.copy(alpha = 0.16f)
                        for (step in 0..3) {
                            val y = topPad + (usableH * step / 3f)
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        val linePath = Path()
                        val fillPath = Path()
                        val count = recent.size
                        val stepX = w / (count - 1).coerceAtLeast(1)

                        var lastPt = Offset.Zero
                        recent.forEachIndexed { idx, sample ->
                            val x = idx * stepX
                            val ratio = (sample.speedKmh / chartCeilingKmh).toFloat().coerceIn(0f, 1f)
                            val y = topPad + usableH * (1f - ratio)
                            val pt = Offset(x, y)
                            if (idx == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, h - bottomPad)
                                fillPath.lineTo(x, y)
                            } else {
                                val midX = (lastPt.x + x) / 2f
                                linePath.cubicTo(midX, lastPt.y, midX, y, x, y)
                                fillPath.cubicTo(midX, lastPt.y, midX, y, x, y)
                            }
                            lastPt = pt
                        }

                        fillPath.lineTo(lastPt.x, h - bottomPad)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.34f),
                                    accentColor.copy(alpha = 0.02f)
                                )
                            )
                        )

                        drawPath(
                            path = linePath,
                            color = accentColor,
                            style = Stroke(
                                width = 2.8.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        // Live terminal marker dot
                        drawCircle(
                            color = accentColor.copy(alpha = 0.25f),
                            radius = 8.dp.toPx(),
                            center = lastPt
                        )
                        drawCircle(
                            color = accentColor,
                            radius = 4.dp.toPx(),
                            center = lastPt
                        )
                    }
                }
            }

            if (recent.size >= 2) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "0 ${speedUnit.symbol}",
                        color = secondaryColor,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "Scale max ${SpeedCalculator.formatSpeedWithUnit(chartCeilingKmh, speedUnit)}",
                        color = secondaryColor,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SpeedZoneDistributionCard(
    zones: List<SpeedZoneMetrics>,
    activeZone: SpeedZoneType?,
    thresholds: SpeedZoneThresholds,
    speedUnit: SpeedUnit,
    paceUnit: PaceUnit,
    cardColor: Color,
    textColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val norm = thresholds.normalized()
    val hasData = zones.any { it.durationSeconds > 0L }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        modifier = modifier
            .fillMaxWidth()
            .testTag("speed_zone_distribution_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Speed Zones",
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (activeZone != null) {
                    val zoneColor = Color(activeZone.colorHex)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = zoneColor.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "ACTIVE · ${activeZone.displayName.uppercase()}",
                            color = zoneColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stacked horizontal distribution bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(secondaryColor.copy(alpha = 0.14f)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (hasData) {
                    zones.filter { it.percentage > 0.5f }.forEach { item ->
                        Box(
                            modifier = Modifier
                                .weight(item.percentage.coerceAtLeast(1f))
                                .fillMaxHeight()
                                .background(Color(item.zone.colorHex))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            zones.forEach { item ->
                val isCurrent = item.zone == activeZone
                val zColor = Color(item.zone.colorHex)
                val rowBg by animateColorAsState(
                    targetValue = if (isCurrent) zColor.copy(alpha = 0.14f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "zoneRowBg"
                )
                val rangeText = when (item.zone) {
                    SpeedZoneType.WALKING ->
                        "0–${SpeedCalculator.formatSpeedValue(norm.walkingMaxKmh, speedUnit)} ${speedUnit.symbol}"
                    SpeedZoneType.JOGGING ->
                        "${SpeedCalculator.formatSpeedValue(norm.walkingMaxKmh, speedUnit)}–${SpeedCalculator.formatSpeedValue(norm.joggingMaxKmh, speedUnit)} ${speedUnit.symbol}"
                    SpeedZoneType.RUNNING ->
                        "${SpeedCalculator.formatSpeedValue(norm.joggingMaxKmh, speedUnit)}–${SpeedCalculator.formatSpeedValue(norm.runningMaxKmh, speedUnit)} ${speedUnit.symbol}"
                    SpeedZoneType.SPRINT ->
                        "${SpeedCalculator.formatSpeedValue(norm.runningMaxKmh, speedUnit)}+ ${speedUnit.symbol}"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(rowBg)
                        .then(
                            if (isCurrent) {
                                Modifier.border(1.dp, zColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(zColor)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.zone.displayName,
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold
                        )
                        Text(
                            text = rangeText,
                            color = secondaryColor,
                            fontSize = 11.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${SpeedCalculator.formatDuration(item.durationSeconds)} · ${
                                String.format(Locale.US, "%.0f%%", item.percentage)
                            }",
                            color = textColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = SpeedCalculator.formatDistance(item.distanceKm, paceUnit),
                            color = secondaryColor,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
