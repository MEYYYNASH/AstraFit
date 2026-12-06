package com.meyastra.astrafit.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.meyastra.astrafit.data.models.GymExerciseSet
import com.meyastra.astrafit.ui.components.ActivityTile
import com.meyastra.astrafit.ui.components.LivePulseDot
import com.meyastra.astrafit.ui.components.MapTileStyle
import com.meyastra.astrafit.ui.components.NativeInteractiveStreetMap
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityScreen(
    card: Color,
    text: Color,
    secondary: Color,
    selectedActivityType: String,
    liveSession: LiveGpsSessionState,
    gymDraftSets: List<GymExerciseSet>,
    onSelectActivityType: (String) -> Unit,
    onStartGps: (Boolean) -> Unit,
    onPauseGps: () -> Unit,
    onResumeGps: (Boolean) -> Unit,
    onFinishGps: (String) -> Unit,
    onToggleAutoPause: (Boolean) -> Unit = {},
    onOpenMapScreen: () -> Unit,
    onAddGymSet: (String, Int, Int, Double) -> Unit,
    onRemoveGymSet: (Int) -> Unit,
    onSaveGymWorkout: (String, Long, String) -> Unit,
    onLogQuickSession: (String, String, Double, Long, Long, Long, String) -> Unit
) {
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val requiredTrackingPermissions = remember {
        buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(Manifest.permission.ACTIVITY_RECOGNITION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        onStartGps(granted)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("activity_screen_column")
    ) {
        StaggeredSection(delayMillis = 0) {
            Column {
                Text(
                    text = "ACTIVITIES",
                    color = secondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Train & Track",
                    color = text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        StaggeredSection(delayMillis = 60) {
            Column {
                ActivityTile(
                    title = "Running",
                    subtitle = "Live GPS distance & pace",
                    icon = Icons.Outlined.DirectionsRun,
                    cardColor = card,
                    textColor = text,
                    secondaryColor = secondary,
                    badgeText = if (selectedActivityType == "Running") "Active" else null,
                    modifier = Modifier.testTag("activity_tile_running")
                ) {
                    onSelectActivityType("Running")
                }

                ActivityTile(
                    title = "Gym",
                    subtitle = "Strength sets, reps & load",
                    icon = Icons.Outlined.FitnessCenter,
                    cardColor = card,
                    textColor = text,
                    secondaryColor = secondary,
                    badgeText = if (selectedActivityType == "Gym") "Active" else null,
                    modifier = Modifier.testTag("activity_tile_gym")
                ) {
                    onSelectActivityType("Gym")
                }

                ActivityTile(
                    title = "Walking",
                    subtitle = "Outdoor stride & steps",
                    icon = Icons.Outlined.DirectionsWalk,
                    cardColor = card,
                    textColor = text,
                    secondaryColor = secondary,
                    badgeText = if (selectedActivityType == "Walking") "Active" else null,
                    modifier = Modifier.testTag("activity_tile_walking")
                ) {
                    onSelectActivityType("Walking")
                }

                ActivityTile(
                    title = "Cycling",
                    subtitle = "Road & trail speed telemetry",
                    icon = Icons.Outlined.DirectionsBike,
                    cardColor = card,
                    textColor = text,
                    secondaryColor = secondary,
                    badgeText = if (selectedActivityType == "Cycling") "Active" else null,
                    modifier = Modifier.testTag("activity_tile_cycling")
                ) {
                    onSelectActivityType("Cycling")
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        StaggeredSection(delayMillis = 120) {
            AnimatedContent(
                targetState = selectedActivityType == "Gym",
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else {
                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 12 })
                            .togetherWith(fadeOut(tween(150)))
                    }
                },
                label = "activityTrackerMode"
            ) { isGymMode ->
                if (isGymMode) {
                    GymWorkoutLoggerCard(
                        card = card,
                        text = text,
                        secondary = secondary,
                        reducedMotion = reducedMotion,
                        gymDraftSets = gymDraftSets,
                        onAddGymSet = onAddGymSet,
                        onRemoveGymSet = onRemoveGymSet,
                        onSaveGymWorkout = onSaveGymWorkout
                    )
                } else {
                    GpsOutdoorTrackerCard(
                        card = card,
                        text = text,
                        secondary = secondary,
                        activityType = selectedActivityType,
                        liveSession = liveSession,
                        hasLocationPermission = hasLocationPermission,
                        onStartClick = {
                            val needsExtraPerms = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) ||
                                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                            if (hasLocationPermission && !needsExtraPerms) {
                                onStartGps(true)
                            } else {
                                permissionLauncher.launch(requiredTrackingPermissions)
                            }
                        },
                        onPauseClick = onPauseGps,
                        onResumeClick = { onResumeGps(hasLocationPermission) },
                        onFinishClick = onFinishGps,
                        onToggleAutoPause = onToggleAutoPause,
                        onOpenMapScreen = onOpenMapScreen,
                        onLogQuickSession = onLogQuickSession
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun GpsOutdoorTrackerCard(
    card: Color,
    text: Color,
    secondary: Color,
    activityType: String,
    liveSession: LiveGpsSessionState,
    hasLocationPermission: Boolean,
    onStartClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onFinishClick: (String) -> Unit,
    onToggleAutoPause: (Boolean) -> Unit,
    onOpenMapScreen: () -> Unit,
    onLogQuickSession: (String, String, Double, Long, Long, Long, String) -> Unit
) {
    val palette = LocalAstraPalette.current
    var workoutTitleInput by remember(activityType) {
        mutableStateOf("$activityType Session")
    }
    var quickDistanceInput by remember(activityType) {
        mutableStateOf(
            when (activityType) {
                "Running" -> "5.0"
                "Cycling" -> "15.0"
                else -> "3.2"
            }
        )
    }
    var quickDurationInput by remember(activityType) {
        mutableStateOf("30")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gps_outdoor_tracker_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = card),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LivePulseDot(
                            color = MaterialTheme.colorScheme.primary,
                            isPulsing = liveSession.trackerState == ActiveTrackerState.RUNNING,
                            dotSize = 7.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$activityType Background GPS",
                            color = text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = liveSession.locationStatusMessage,
                        color = secondary,
                        fontSize = 12.sp
                    )
                }

                IconButton(
                    onClick = onOpenMapScreen,
                    modifier = Modifier.testTag("open_live_map_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = "Open Live Route Map",
                        tint = text
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Background service + Auto-pause status pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (liveSession.isBackgroundServiceActive) palette.accent else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (liveSession.isBackgroundServiceActive) "Background Active" else "Screen-Off Ready",
                        color = if (liveSession.isBackgroundServiceActive) palette.onAccent else secondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    onClick = { onToggleAutoPause(!liveSession.autoPauseEnabled) },
                    shape = RoundedCornerShape(50),
                    color = if (liveSession.autoPauseEnabled) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.testTag("auto_pause_toggle_chip")
                ) {
                    Text(
                        text = if (liveSession.autoPauseEnabled) "Auto-Pause On" else "Auto-Pause Off",
                        color = text,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live GPS Route Map Preview for Running / Cycling / Walking
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.dp,
                        color = palette.secondary.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable(onClick = onOpenMapScreen)
                    .testTag("activity_live_gps_map_preview")
            ) {
                NativeInteractiveStreetMap(
                    points = liveSession.routePoints,
                    currentLat = liveSession.lastKnownLat,
                    currentLng = liveSession.lastKnownLng,
                    mapStyle = if (palette.isDark) MapTileStyle.DARK else MapTileStyle.STREET,
                    activityType = activityType,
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
                            "${liveSession.routePoints.size} GPS pts · Expand"
                        } else {
                            "Live Route · Expand"
                        },
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TelemetryMetric(
                    label = "DISTANCE",
                    value = String.format(Locale.US, "%.2f", liveSession.distanceKm),
                    unit = "KM",
                    text = text,
                    secondary = secondary
                )
                TelemetryMetric(
                    label = "TIME",
                    value = liveSession.formattedDuration,
                    unit = "ELAPSED",
                    text = text,
                    secondary = secondary
                )
                TelemetryMetric(
                    label = "STEPS",
                    value = liveSession.stepsCount.toString(),
                    unit = liveSession.stepSource.label.uppercase(),
                    text = text,
                    secondary = secondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pace: ${liveSession.formattedPace}",
                    color = secondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = String.format(Locale.US, "Avg %.1f km/h", liveSession.averageSpeedKmh),
                    color = secondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = workoutTitleInput,
                onValueChange = { workoutTitleInput = it },
                label = { Text("Session Title") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gps_session_title_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (liveSession.trackerState) {
                ActiveTrackerState.IDLE -> {
                    Button(
                        onClick = onStartClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("gps_start_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasLocationPermission) {
                                "Start Live $activityType"
                            } else {
                                "Enable GPS & Start"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                ActiveTrackerState.RUNNING -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = onPauseClick,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("gps_pause_button")
                        ) {
                            Icon(Icons.Outlined.Pause, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pause", color = text, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { onFinishClick(workoutTitleInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            shape = RoundedCornerShape(18.dp),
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
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = onResumeClick,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("gps_resume_button")
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Resume", color = text, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { onFinishClick(workoutTitleInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("gps_finish_paused_button")
                        ) {
                            Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Finish", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Log Completed $activityType",
                color = text,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = quickDistanceInput,
                    onValueChange = { quickDistanceInput = it },
                    label = { Text("Distance (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_distance_input")
                )

                OutlinedTextField(
                    value = quickDurationInput,
                    onValueChange = { quickDurationInput = it },
                    label = { Text("Duration (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_duration_input")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    val dist = quickDistanceInput.toDoubleOrNull()?.coerceIn(0.1, 500.0) ?: 3.0
                    val dur = quickDurationInput.toLongOrNull()?.coerceIn(1L, 1440L) ?: 25L
                    val kcal = (dist * 64.0).toLong().coerceAtLeast(dur * 6L)
                    val steps = if (activityType == "Cycling") 0L else (dist * 1310.0).toLong()
                    onLogQuickSession(
                        activityType,
                        workoutTitleInput,
                        dist,
                        dur,
                        kcal,
                        steps,
                        "Logged completed $activityType session"
                    )
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_quick_session_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save $activityType Session", color = text, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GymWorkoutLoggerCard(
    card: Color,
    text: Color,
    secondary: Color,
    reducedMotion: Boolean,
    gymDraftSets: List<GymExerciseSet>,
    onAddGymSet: (String, Int, Int, Double) -> Unit,
    onRemoveGymSet: (Int) -> Unit,
    onSaveGymWorkout: (String, Long, String) -> Unit
) {
    val palette = LocalAstraPalette.current
    val presetExercises = listOf("Bench Press", "Barbell Squat", "Deadlift", "Overhead Press", "Pull-Ups", "Dumbbell Row")
    var sessionTitle by remember { mutableStateOf("Strength Session") }
    var exerciseName by remember { mutableStateOf("Bench Press") }
    var setsInput by remember { mutableStateOf("3") }
    var repsInput by remember { mutableStateOf("10") }
    var weightInput by remember { mutableStateOf("60") }
    var durationInput by remember { mutableStateOf("45") }
    var notesInput by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = if (reducedMotion) snap() else spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("gym_workout_logger_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = card),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Gym Strength Logger",
                color = text,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Add exercises, sets, reps, and load to record your session.",
                color = secondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = sessionTitle,
                onValueChange = { sessionTitle = it },
                label = { Text("Workout Title") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gym_session_title_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presetExercises.forEach { preset ->
                    FilterChip(
                        selected = exerciseName == preset,
                        onClick = { exerciseName = preset },
                        label = { Text(preset, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accent,
                            selectedLabelColor = palette.onAccent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = exerciseName,
                onValueChange = { exerciseName = it },
                label = { Text("Exercise") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gym_exercise_name_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = setsInput,
                    onValueChange = { setsInput = it },
                    label = { Text("Sets") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gym_sets_input")
                )
                OutlinedTextField(
                    value = repsInput,
                    onValueChange = { repsInput = it },
                    label = { Text("Reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gym_reps_input")
                )
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gym_weight_input")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    onAddGymSet(
                        exerciseName,
                        setsInput.toIntOrNull() ?: 3,
                        repsInput.toIntOrNull() ?: 10,
                        weightInput.toDoubleOrNull() ?: 40.0
                    )
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("gym_add_set_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Exercise Set", color = text, fontWeight = FontWeight.SemiBold)
            }

            if (gymDraftSets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Exercises (${gymDraftSets.size})",
                    color = text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                gymDraftSets.forEachIndexed { idx, item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.formatLine(),
                                color = text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onRemoveGymSet(idx) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove set",
                                    tint = secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = durationInput,
                    onValueChange = { durationInput = it },
                    label = { Text("Duration (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Notes") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1.4f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val dur = durationInput.toLongOrNull() ?: 45L
                    onSaveGymWorkout(sessionTitle, dur, notesInput)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("gym_save_workout_button")
            ) {
                Text("Save Gym Workout", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TelemetryMetric(
    label: String,
    value: String,
    unit: String,
    text: Color,
    secondary: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = secondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = text,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = unit,
            color = secondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
