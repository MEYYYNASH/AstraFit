package com.meyastra.astrafit.ui.summary

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.CompletedWorkoutSummary
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.ui.components.AstraVelocityBlue
import com.meyastra.astrafit.ui.components.LiveSpeedGraphCard
import com.meyastra.astrafit.ui.components.MapTileStyle
import com.meyastra.astrafit.ui.components.NativeInteractiveStreetMap
import com.meyastra.astrafit.ui.components.SpeedZoneDistributionCard
import com.meyastra.astrafit.ui.components.WorkoutPosterPayload
import com.meyastra.astrafit.ui.components.WorkoutPosterPreviewDialog
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutSummaryScreen(
    summary: CompletedWorkoutSummary,
    settings: SpeedSettings,
    isDark: Boolean,
    background: Color,
    card: Color,
    text: Color,
    secondary: Color,
    onDone: () -> Unit
) {
    BackHandler(onBack = onDone)
    val context = LocalContext.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER
    val dateLabel = SimpleDateFormat("EEE, MMM d · HH:mm", Locale.US).format(Date(summary.endTimeMs))
    var showPosterModal by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var summaryReplayTrigger by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var summaryReplaySpeed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.6f) }

    if (showPosterModal) {
        val rawSpm = if (summary.activeDurationSeconds >= 10L && summary.stepsCount > 0L) {
            ((summary.stepsCount * 60.0) / summary.activeDurationSeconds.toDouble()).toInt()
        } else {
            0
        }
        val avgSpm = if (rawSpm in 55..220) rawSpm else 0
        WorkoutPosterPreviewDialog(
            payload = WorkoutPosterPayload(
                title = summary.title,
                activityType = summary.activityType,
                distanceKm = summary.distanceKm,
                durationLabel = SpeedCalculator.formatDuration(summary.activeDurationSeconds),
                avgSpeedKmh = summary.averageSpeedKmh,
                maxSpeedKmh = summary.maximumSpeedKmh,
                paceLabel = SpeedCalculator.formatPaceSeconds(summary.averagePaceSecondsPerKm, settings.paceUnit),
                stepsCount = summary.stepsCount,
                cadenceSpm = avgSpm,
                caloriesKcal = summary.caloriesKcal,
                points = summary.routePoints,
                timestampMs = summary.endTimeMs
            ),
            isKhmer = isKhmer,
            initialVideoSpeedMultiplier = summaryReplaySpeed,
            onDismiss = { showPosterModal = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("workout_summary_screen")
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDone,
                modifier = Modifier.testTag("summary_back_button")
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Close summary", tint = text)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WORKOUT SUMMARY",
                    color = AstraVelocityBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                )
                Text(
                    text = summary.title,
                    color = text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${summary.activityType} · $dateLabel",
                    color = secondary,
                    fontSize = 12.sp
                )
            }
            IconButton(
                onClick = { showPosterModal = true },
                modifier = Modifier.testTag("summary_share_poster_button")
            ) {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = "3D Workout Poster", tint = AstraVelocityBlue)
            }
            IconButton(
                onClick = {
                    val shareBody = buildShareText(summary, settings)
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "AstraFit ${summary.title}")
                        putExtra(Intent.EXTRA_TEXT, shareBody)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(sendIntent, "Share Workout Summary"))
                    }
                },
                modifier = Modifier.testTag("share_workout_summary_button")
            ) {
                Icon(Icons.Outlined.Share, contentDescription = "Share summary", tint = AstraVelocityBlue)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Distance + Active Duration Card
        Card(
            colors = CardDefaults.cardColors(containerColor = AstraVelocityBlue),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "TOTAL DISTANCE",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                        Text(
                            text = SpeedCalculator.formatDistance(summary.distanceKm, settings.paceUnit),
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "ACTIVE TIME",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = SpeedCalculator.formatDuration(summary.activeDurationSeconds),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (summary.totalDurationSeconds > summary.activeDurationSeconds + 2L) {
                            Text(
                                text = "Total ${SpeedCalculator.formatDuration(summary.totalDurationSeconds)}",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Core Speed & Pace Metrics Grid
        Card(
            colors = CardDefaults.cardColors(containerColor = card),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryStatCell(
                        label = "AVG SPEED",
                        value = SpeedCalculator.formatSpeedWithUnit(summary.averageSpeedKmh, settings.speedUnit),
                        text = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCell(
                        label = "MAX SPEED",
                        value = SpeedCalculator.formatSpeedWithUnit(summary.maximumSpeedKmh, settings.speedUnit),
                        text = AstraVelocityBlue,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryStatCell(
                        label = "AVG PACE",
                        value = SpeedCalculator.formatPaceSeconds(summary.averagePaceSecondsPerKm, settings.paceUnit),
                        text = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCell(
                        label = "BEST PACE",
                        value = SpeedCalculator.formatPaceSeconds(summary.bestPaceSecondsPerKm, settings.paceUnit),
                        text = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryStatCell(
                        label = "CALORIES",
                        value = "${summary.caloriesKcal} kcal",
                        text = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCell(
                        label = "ELEVATION GAIN",
                        value = String.format(Locale.US, "+%.0f m", summary.elevationGainMeters),
                        text = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryStatCell(
                        label = "CONSISTENCY",
                        value = if (summary.consistencyScore > 0) "${summary.consistencyScore}%" else "--",
                        text = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCell(
                        label = "MIN MOVING",
                        value = if (summary.minimumMovingSpeedKmh > 0.0) {
                            SpeedCalculator.formatSpeedWithUnit(summary.minimumMovingSpeedKmh, settings.speedUnit)
                        } else {
                            "--"
                        },
                        text = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Route Map (if GPS points recorded) with 0.2x - 1.0x Replay Speed Control
        if (summary.routePoints.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, secondary.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                    ) {
                        NativeInteractiveStreetMap(
                            points = summary.routePoints,
                            currentLat = summary.routePoints.last().latitude,
                            currentLng = summary.routePoints.last().longitude,
                            mapStyle = if (isDark) MapTileStyle.DARK else MapTileStyle.STREET,
                            replayRouteTrigger = summaryReplayTrigger,
                            replaySpeedMultiplier = summaryReplaySpeed,
                            activityType = summary.activityType,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0.2f, 0.5f, 0.6f, 0.8f, 1.0f).forEach { speed ->
                            val selected = kotlin.math.abs(summaryReplaySpeed - speed) < 0.04f
                            Surface(
                                onClick = {
                                    summaryReplaySpeed = speed
                                    summaryReplayTrigger++
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) AstraVelocityBlue else secondary.copy(alpha = 0.12f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.1fx", speed),
                                        color = if (selected) Color.White else text,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Speed History Graph
        Spacer(modifier = Modifier.height(14.dp))
        LiveSpeedGraphCard(
            samples = summary.speedHistory,
            speedUnit = settings.speedUnit,
            cardColor = card,
            textColor = text,
            secondaryColor = secondary,
            title = "Speed History Graph"
        )

        // Speed Zone Distribution
        Spacer(modifier = Modifier.height(14.dp))
        SpeedZoneDistributionCard(
            zones = summary.zoneBreakdown,
            activeZone = null,
            thresholds = settings.zonesForActivity(summary.activityType),
            speedUnit = settings.speedUnit,
            paceUnit = settings.paceUnit,
            cardColor = card,
            textColor = text,
            secondaryColor = secondary
        )

        // Detected Sprints
        if (summary.sprints.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Detected Sprints (${summary.sprints.size})",
                            color = text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    summary.sprints.forEach { sprint ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Sprint #${sprint.index} · ${sprint.durationSeconds}s",
                                color = text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Peak ${SpeedCalculator.formatSpeedWithUnit(sprint.peakSpeedKmh, settings.speedUnit)} · ${sprint.distanceMeters.toInt()}m",
                                color = Color(0xFFEF4444),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Kilometer Splits
        if (summary.kilometerSplits.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Kilometer Splits",
                        color = text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    summary.kilometerSplits.forEach { split ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = secondary.copy(alpha = 0.08f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "KM ${split.kilometerNumber}",
                                    color = AstraVelocityBlue,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = SpeedCalculator.formatPaceSeconds(split.paceSecondsPerKm, settings.paceUnit),
                                    color = text,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = SpeedCalculator.formatSpeedWithUnit(split.averageSpeedKmh, settings.speedUnit),
                                    color = secondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onDone,
            colors = ButtonDefaults.buttonColors(
                containerColor = AstraVelocityBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("summary_done_button")
        ) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Done & Saved Locally", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SummaryStatCell(
    label: String,
    value: String,
    text: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = secondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            color = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun buildShareText(summary: CompletedWorkoutSummary, settings: SpeedSettings): String {
    return buildString {
        appendLine("AstraFit · ${summary.title} (${summary.activityType})")
        appendLine("Distance: ${SpeedCalculator.formatDistance(summary.distanceKm, settings.paceUnit)}")
        appendLine("Active Time: ${SpeedCalculator.formatDuration(summary.activeDurationSeconds)}")
        appendLine("Avg Speed: ${SpeedCalculator.formatSpeedWithUnit(summary.averageSpeedKmh, settings.speedUnit)}")
        appendLine("Max Speed: ${SpeedCalculator.formatSpeedWithUnit(summary.maximumSpeedKmh, settings.speedUnit)}")
        appendLine("Avg Pace: ${SpeedCalculator.formatPaceSeconds(summary.averagePaceSecondsPerKm, settings.paceUnit)}")
        appendLine("Calories: ${summary.caloriesKcal} kcal · Elevation: +${summary.elevationGainMeters.toInt()} m")
        if (summary.sprints.isNotEmpty()) {
            appendLine("Sprints detected: ${summary.sprints.size}")
        }
    }
}
