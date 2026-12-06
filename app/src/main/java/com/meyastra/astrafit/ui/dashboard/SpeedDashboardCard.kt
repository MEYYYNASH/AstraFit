package com.meyastra.astrafit.ui.dashboard

import android.app.Activity
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.GpsNotFixed
import androidx.compose.material.icons.outlined.GpsOff
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.database.WorkoutEntity
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.GhostPacerConfig
import com.meyastra.astrafit.domain.model.GpsSignalStatus
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.tracking.RouteCodec
import com.meyastra.astrafit.tracking.coach.VoiceCoachManager
import com.meyastra.astrafit.ui.components.AstraVelocityBlue
import com.meyastra.astrafit.ui.components.LivePulseDot
import com.meyastra.astrafit.ui.components.LiveSpeedGraphCard
import com.meyastra.astrafit.ui.components.MapTileStyle
import com.meyastra.astrafit.ui.components.NativeInteractiveStreetMap
import com.meyastra.astrafit.ui.components.SpeedZoneDistributionCard
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.screens.GhostPacerSelectorBar
import com.meyastra.astrafit.ui.screens.LiveGhostPacerDeltaBanner
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun SpeedDashboardTopHeader(
    gpsStatus: GpsSignalStatus,
    accuracyMeters: Float?,
    text: Color,
    secondary: Color,
    onOpenSettings: () -> Unit
) {
    val (dotColor, statusIcon, statusText) = when (gpsStatus) {
        GpsSignalStatus.EXCELLENT -> Triple(
            Color(0xFF22C55E),
            Icons.Outlined.GpsFixed,
            accuracyMeters?.let { "GPS ±${it.toInt()}m" } ?: "GPS Locked"
        )
        GpsSignalStatus.GOOD -> Triple(
            Color(0xFF38BDF8),
            Icons.Outlined.GpsFixed,
            accuracyMeters?.let { "GPS ±${it.toInt()}m" } ?: "GPS Good"
        )
        GpsSignalStatus.WEAK -> Triple(
            Color(0xFFF59E0B),
            Icons.Outlined.GpsNotFixed,
            accuracyMeters?.let { "Weak ±${it.toInt()}m" } ?: "GPS Weak"
        )
        GpsSignalStatus.WAITING -> Triple(
            Color(0xFFF59E0B),
            Icons.Outlined.GpsNotFixed,
            "Waiting GPS"
        )
        GpsSignalStatus.INDOOR_MODE -> Triple(
            AstraVelocityBlue,
            Icons.Outlined.FitnessCenter,
            "Indoor Mode"
        )
        GpsSignalStatus.SIGNAL_LOST, GpsSignalStatus.GPS_DISABLED, GpsSignalStatus.PERMISSION_DENIED -> Triple(
            Color(0xFFEF4444),
            Icons.Outlined.GpsOff,
            gpsStatus.label
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("speed_dashboard_top_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(AstraVelocityBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Speed,
                contentDescription = "AstraFit Speed",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ASTRAFIT SPEED",
                color = AstraVelocityBlue,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp
            )
            Text(
                text = "Live Speed Studio",
                color = text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = dotColor.copy(alpha = 0.14f),
            modifier = Modifier.testTag("gps_status_indicator")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = statusText,
                    tint = dotColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = statusText,
                    color = dotColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("speed_settings_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "GPS and Speed Settings",
                tint = text
            )
        }
    }
}

private data class StartWorkoutOption(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun StartWorkoutActivityGrid(
    selectedActivity: String,
    card: Color,
    text: Color,
    secondary: Color,
    onSelectActivity: (String) -> Unit
) {
    val options = remember {
        listOf(
            StartWorkoutOption("Running", "Running", "Speed, pace, splits & sprints", Icons.Outlined.DirectionsRun),
            StartWorkoutOption("Walking", "Walking", "Steps, distance & cadence", Icons.Outlined.DirectionsWalk),
            StartWorkoutOption("Cycling", "Cycling", "Max speed, climbs & distance", Icons.Outlined.DirectionsBike),
            StartWorkoutOption("Gym", "Gym", "Strength sets, weight & rest", Icons.Outlined.FitnessCenter)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { option ->
                    val selected = selectedActivity.equals(option.id, ignoreCase = true)
                    val borderColor by animateColorAsState(
                        targetValue = if (selected) AstraVelocityBlue else secondary.copy(alpha = 0.18f),
                        animationSpec = tween(200),
                        label = "actBorder"
                    )
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) AstraVelocityBlue.copy(alpha = 0.12f) else card,
                        animationSpec = tween(200),
                        label = "actBg"
                    )

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = bgColor,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onSelectActivity(option.id) }
                            .testTag("activity_tile_${option.id.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) AstraVelocityBlue else secondary.copy(alpha = 0.14f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = option.title,
                                        tint = if (selected) Color.White else text,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (selected) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AstraVelocityBlue
                                    ) {
                                        Text(
                                            text = "SELECTED",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = option.title,
                                color = text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.description,
                                color = secondary,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdvancedLiveSpeedDashboard(
    activityType: String,
    liveSession: LiveGpsSessionState,
    speedSettings: SpeedSettings,
    hasLocationPermission: Boolean,
    card: Color,
    text: Color,
    secondary: Color,
    recentWorkouts: List<WorkoutSession> = emptyList(),
    onConfigureGhostPacer: (GhostPacerConfig) -> Unit = {},
    onCycleSpeedUnit: () -> Unit,
    onStartClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onFinishClick: (String) -> Unit,
    onDiscardClick: () -> Unit,
    onOpenMapScreen: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER
    var showDiscardDialog by remember { mutableStateOf(false) }
    val latestSavedRoute = remember(recentWorkouts) {
        recentWorkouts.firstOrNull { it.routeSummary.isNotBlank() }
    }
    val latestSavedRoutePoints = remember(latestSavedRoute) {
        RouteCodec.decodeRoute(latestSavedRoute?.routeSummary.orEmpty())
    }

    // Keep screen always on during active workout if enabled in settings
    val keepOn = speedSettings.keepScreenOn && liveSession.trackerState != ActiveTrackerState.IDLE
    DisposableEffect(keepOn) {
        val window = (context as? Activity)?.window
        if (keepOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            if (keepOn) {
                window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard Workout?") },
            text = { Text("This will stop tracking and discard the current GPS route and speed records.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onDiscardClick()
                    }
                ) {
                    Text("Discard", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Keep Tracking")
                }
            }
        )
    }

    val convertedCurrentSpeed = SpeedCalculator.convertSpeedFromKmh(
        liveSession.currentSpeedKmh,
        speedSettings.speedUnit
    ).toFloat()
    val animatedSpeed by animateFloatAsState(
        targetValue = convertedCurrentSpeed,
        animationSpec = tween(durationMillis = 320),
        label = "liveSpeedAnim"
    )

    val zoneColor = Color(liveSession.currentSpeedZone.colorHex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gps_outdoor_tracker_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Primary Speedometer Hero Card
        Card(
            colors = CardDefaults.cardColors(containerColor = card),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LivePulseDot(
                            color = if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                                AstraVelocityBlue
                            } else {
                                secondary
                            },
                            isPulsing = liveSession.trackerState == ActiveTrackerState.RUNNING,
                            dotSize = 8.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                liveSession.isAutoPaused -> "AUTO-PAUSED"
                                liveSession.trackerState == ActiveTrackerState.RUNNING -> "TRACKING · ${activityType.uppercase()}"
                                liveSession.trackerState == ActiveTrackerState.PAUSED -> "PAUSED · ${activityType.uppercase()}"
                                else -> "READY · ${activityType.uppercase()}"
                            },
                            color = secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }

                    // Tap to switch unit: km/h -> mph -> m/s
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AstraVelocityBlue.copy(alpha = 0.14f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onCycleSpeedUnit)
                            .testTag("speed_unit_cycle_chip")
                    ) {
                        Text(
                            text = "${speedSettings.speedUnit.symbol} ⇄",
                            color = AstraVelocityBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Giant Animated Current Speed Number
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f", animatedSpeed),
                        color = text,
                        fontSize = 68.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-2).sp,
                        modifier = Modifier.testTag("live_current_speed_value")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = speedSettings.speedUnit.symbol,
                        color = secondary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                }

                // Active Speed Zone + Sprint Alert + Acceleration row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = zoneColor.copy(alpha = 0.18f),
                        modifier = Modifier.testTag("active_speed_zone_badge")
                    ) {
                        Text(
                            text = "${liveSession.currentSpeedZone.displayName.uppercase()} ZONE",
                            color = zoneColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    if (liveSession.isCurrentlySprinting) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFEF4444)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Bolt,
                                    contentDescription = "Sprinting",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "SPRINTING",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                        Text(
                            text = String.format(Locale.US, "%+.2f m/s²", liveSession.currentAccelerationMs2),
                            color = secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (liveSession.trackerState != ActiveTrackerState.IDLE && liveSession.ghostConfig.isActive) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LiveGhostPacerDeltaBanner(
                        liveSession = liveSession,
                        isKhmer = isKhmer
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Max Speed | Avg Speed | Current Pace
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PrimaryMetricTile(
                        label = "MAX SPEED",
                        value = SpeedCalculator.formatSpeedValue(liveSession.maxSpeedKmh, speedSettings.speedUnit),
                        unit = speedSettings.speedUnit.symbol,
                        valueColor = AstraVelocityBlue,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryMetricTile(
                        label = "AVG SPEED",
                        value = SpeedCalculator.formatSpeedValue(liveSession.averageSpeedKmh, speedSettings.speedUnit),
                        unit = speedSettings.speedUnit.symbol,
                        valueColor = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryMetricTile(
                        label = "PACE",
                        value = liveSession.formattedCurrentPace(speedSettings.paceUnit)
                            .substringBefore(" "),
                        unit = speedSettings.paceUnit.symbol,
                        valueColor = text,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Secondary metrics: Duration, Distance, Calories, Elevation / Steps
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = secondary.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CompactStat("TIME", liveSession.formattedDuration, text, secondary)
                        CompactStat(
                            "DIST",
                            SpeedCalculator.formatDistance(liveSession.distanceKm, speedSettings.paceUnit),
                            text,
                            secondary
                        )
                        CompactStat("KCAL", "${liveSession.caloriesKcal}", text, secondary)
                        if (activityType.equals("Cycling", ignoreCase = true)) {
                            CompactStat("CLIMB", "+${liveSession.elevationGainMeters.toInt()}m", text, secondary)
                        } else if (activityType.equals("Walking", ignoreCase = true)) {
                            CompactStat("STEPS", "${liveSession.stepsCount}", text, secondary)
                        } else {
                            CompactStat("SPRINTS", "${liveSession.sprints.size}", text, secondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Pre-workout Ghost Pacer Selector on Speed Dashboard when IDLE
                if (liveSession.trackerState == ActiveTrackerState.IDLE) {
                    GhostPacerSelectorBar(
                        currentConfig = liveSession.ghostConfig,
                        latestSavedRoute = latestSavedRoute,
                        latestSavedRoutePoints = latestSavedRoutePoints,
                        textColor = text,
                        secondaryColor = secondary,
                        onConfigureGhost = onConfigureGhostPacer
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Workout Control Buttons
                when (liveSession.trackerState) {
                    ActiveTrackerState.IDLE -> {
                        Button(
                            onClick = onStartClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AstraVelocityBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("gps_start_button")
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasLocationPermission) {
                                    "START WORKOUT"
                                } else {
                                    "ENABLE GPS & START"
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    ActiveTrackerState.RUNNING -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onPauseClick,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("gps_pause_button")
                            ) {
                                Icon(Icons.Outlined.Pause, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pause", color = text, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { onFinishClick("$activityType Session") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AstraVelocityBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("gps_finish_button")
                            ) {
                                Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Finish", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    ActiveTrackerState.PAUSED -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onResumeClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AstraVelocityBlue,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("gps_resume_button")
                                ) {
                                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Resume", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { onFinishClick("$activityType Session") },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("gps_finish_paused_button")
                                ) {
                                    Icon(Icons.Outlined.Stop, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Finish", color = text, fontWeight = FontWeight.Bold)
                                }
                            }

                            TextButton(
                                onClick = { showDiscardDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gps_discard_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Discard workout",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Discard Workout",
                                    color = Color(0xFFEF4444),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Step Cadence (SPM), Metronome Pacer (160-180 BPM) & Bilingual Khmer/English Voice Coach Card
        if (!activityType.equals("Gym", ignoreCase = true)) {
            CadenceAndMetronomeVoiceCard(
                activityType = activityType,
                liveSession = liveSession,
                speedSettings = speedSettings,
                isKhmer = isKhmer,
                card = card,
                text = text,
                secondary = secondary
            )
        }

        // Live Speed Graph
        LiveSpeedGraphCard(
            samples = liveSession.speedHistory,
            speedUnit = speedSettings.speedUnit,
            cardColor = card,
            textColor = text,
            secondaryColor = secondary
        )

        // Speed Zone Distribution
        SpeedZoneDistributionCard(
            zones = liveSession.zoneBreakdown,
            activeZone = if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                liveSession.currentSpeedZone
            } else {
                null
            },
            thresholds = speedSettings.zonesForActivity(activityType),
            speedUnit = speedSettings.speedUnit,
            paceUnit = speedSettings.paceUnit,
            cardColor = card,
            textColor = text,
            secondaryColor = secondary
        )

        // Live Interactive GPS Route Map Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, secondary.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenMapScreen)
                .testTag("activity_live_gps_map_preview")
        ) {
            NativeInteractiveStreetMap(
                points = liveSession.routePoints,
                currentLat = liveSession.lastKnownLat,
                currentLng = liveSession.lastKnownLng,
                mapStyle = if (palette.isDark) MapTileStyle.DARK else MapTileStyle.STREET,
                activityType = activityType,
                enableSpeedHeatmap = true,
                ghostRoutePoints = if (liveSession.ghostConfig.isActive) liveSession.ghostConfig.savedRoutePoints else emptyList(),
                ghostCurrentPoint = if (liveSession.ghostConfig.isActive) liveSession.ghostCurrentPoint else null,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF141613).copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = if (liveSession.routePoints.isNotEmpty()) {
                        "${liveSession.routePoints.size} GPS pts · Expand Map"
                    } else {
                        "Live GPS Route · Expand"
                    },
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun GymRestTimerCard(
    card: Color,
    text: Color,
    secondary: Color
) {
    var restRemainingSec by remember { mutableLongStateOf(0L) }
    var workoutElapsedSec by remember { mutableLongStateOf(0L) }
    var isTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning) {
            delay(1000L)
            workoutElapsedSec++
        }
    }

    LaunchedEffect(restRemainingSec) {
        if (restRemainingSec > 0L) {
            delay(1000L)
            restRemainingSec = (restRemainingSec - 1L).coerceAtLeast(0L)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gym_rest_timer_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Timer, contentDescription = null, tint = AstraVelocityBlue, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Indoor Gym Timer", color = text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("GPS disabled for indoor workouts", color = secondary, fontSize = 11.sp)
                    }
                }
                Button(
                    onClick = { isTimerRunning = !isTimerRunning },
                    colors = ButtonDefaults.buttonColors(containerColor = AstraVelocityBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (isTimerRunning) "Pause" else "Start", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("WORKOUT DURATION", color = secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = SpeedCalculator.formatDuration(workoutElapsedSec),
                        color = text,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("REST TIMER", color = secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (restRemainingSec > 0L) SpeedCalculator.formatDuration(restRemainingSec) else "Ready",
                        color = if (restRemainingSec > 0L) AstraVelocityBlue else secondary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(30L, 60L, 90L, 120L).forEach { seconds ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AstraVelocityBlue.copy(alpha = 0.12f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable { restRemainingSec = seconds }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${seconds}s",
                                color = AstraVelocityBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecentLocalSpeedWorkoutsCard(
    workouts: List<WorkoutEntity>,
    speedSettings: SpeedSettings,
    card: Color,
    text: Color,
    secondary: Color,
    onOpenSummary: (Long) -> Unit
) {
    if (workouts.isEmpty()) return

    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_speed_history_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.History, contentDescription = null, tint = AstraVelocityBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Saved Speed Sessions (${workouts.size})",
                    color = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            workouts.take(5).forEach { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = secondary.copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenSummary(item.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                color = text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${item.activityType} · ${
                                    SpeedCalculator.formatDistance(item.distance, speedSettings.paceUnit)
                                } · ${SpeedCalculator.formatDuration(item.activeDuration)}",
                                color = secondary,
                                fontSize = 11.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Max ${SpeedCalculator.formatSpeedWithUnit(item.maximumSpeed, speedSettings.speedUnit)}",
                                color = AstraVelocityBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Avg ${SpeedCalculator.formatSpeedWithUnit(item.averageSpeed, speedSettings.speedUnit)}",
                                color = secondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryMetricTile(
    label: String,
    value: String,
    unit: String,
    valueColor: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
            color = valueColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = unit,
            color = secondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CompactStat(
    label: String,
    value: String,
    text: Color,
    secondary: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CadenceAndMetronomeVoiceCard(
    activityType: String,
    liveSession: LiveGpsSessionState,
    speedSettings: SpeedSettings,
    isKhmer: Boolean,
    card: Color,
    text: Color,
    secondary: Color
) {
    val context = LocalContext.current
    var selectedMetronomeBpm by remember { mutableIntStateOf(0) }
    var beatPulseToggle by remember { mutableStateOf(false) }
    var spokenPreviewBanner by remember { mutableStateOf<String?>(null) }

    val previewVoiceCoach = remember(context) {
        VoiceCoachManager(context)
    }

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { previewVoiceCoach.shutdown() }
            runCatching { toneGenerator?.release() }
        }
    }

    LaunchedEffect(selectedMetronomeBpm) {
        if (selectedMetronomeBpm <= 0) {
            beatPulseToggle = false
            return@LaunchedEffect
        }
        val intervalMs = (60_000L / selectedMetronomeBpm.toLong()).coerceIn(280L, 600L)
        while (selectedMetronomeBpm > 0) {
            beatPulseToggle = !beatPulseToggle
            runCatching {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
            }
            delay(intervalMs)
        }
    }

    val liveSpm = if (selectedMetronomeBpm > 0 && liveSession.currentCadenceSpm == 0) {
        selectedMetronomeBpm
    } else {
        liveSession.currentCadenceSpm
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cadence_metronome_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Live Cadence (SPM) + Voice Coach Preview Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AstraVelocityBlue.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DirectionsRun,
                            contentDescription = "Step Cadence SPM",
                            tint = AstraVelocityBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isKhmer) "ចង្វាក់ជំហានរត់ (CADENCE · SPM)" else "STEP CADENCE · METRONOME PACER",
                            color = secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (activityType.equals("Cycling", ignoreCase = true)) {
                                    "--"
                                } else {
                                    "$liveSpm"
                                },
                                color = text,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.testTag("live_cadence_spm_value")
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isKhmer) "SPM (ជំហាន/នាទី)" else "SPM (steps/min)",
                                color = AstraVelocityBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                }

                // 1-Tap Bilingual Voice Coach 0.5km + Ghost Pacer Alert Preview Button
                Surface(
                    onClick = {
                        spokenPreviewBanner = previewVoiceCoach.buildAndSpeakPreviewCue(
                            isKhmer = isKhmer,
                            distanceKm = liveSession.distanceKm,
                            currentSpeedKmh = liveSession.currentSpeedKmh,
                            averagePaceSecPerKm = liveSession.averagePaceSecondsPerKm,
                            cadenceSpm = liveSpm,
                            ghostActive = liveSession.ghostConfig.isActive,
                            ghostDeltaMeters = liveSession.ghostDeltaMeters,
                            settings = speedSettings
                        )
                    },
                    shape = RoundedCornerShape(50),
                    color = AstraVelocityBlue.copy(alpha = 0.14f),
                    modifier = Modifier.testTag("voice_coach_preview_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VolumeUp,
                            contentDescription = "Voice Coach Preview",
                            tint = AstraVelocityBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isKhmer) "សំឡេងគ្រូបង្វឹក" else "Voice Coach",
                            color = AstraVelocityBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Metronome Pacer Selector (Off / 160 / 170 / 180 SPM)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    0 to (if (isKhmer) "បិទ" else "Off"),
                    160 to "160 SPM",
                    170 to "170 SPM",
                    180 to "180 SPM"
                ).forEach { (bpm, label) ->
                    val selected = selectedMetronomeBpm == bpm
                    val chipTag = if (bpm == 0) "metronome_chip_off" else "metronome_chip_$bpm"
                    Surface(
                        onClick = {
                            selectedMetronomeBpm = if (selected && bpm > 0) 0 else bpm
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) AstraVelocityBlue else secondary.copy(alpha = 0.10f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag(chipTag)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selected && bpm > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(if (beatPulseToggle) 7.dp else 5.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = label,
                                color = if (selected) Color.White else text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Spoken Bilingual Voice Coach Transcript Banner (when tapped or active)
            val bannerText = spokenPreviewBanner
            if (!bannerText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AstraVelocityBlue.copy(alpha = 0.10f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_coach_preview_banner")
                ) {
                    Text(
                        text = bannerText,
                        color = text,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

