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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.LaunchedEffect
import com.meyastra.astrafit.data.database.FavoriteMusicTrackEntity
import com.meyastra.astrafit.data.database.GymRoutineTemplateEntity
import com.meyastra.astrafit.data.database.WorkoutEntity
import com.meyastra.astrafit.data.models.GymExerciseSet
import com.meyastra.astrafit.domain.model.GpsSignalStatus
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.ui.components.AstraGlassCard
import com.meyastra.astrafit.ui.components.GymTemplateManagerCard
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.components.WorkoutMusicHubCard
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.dashboard.AdvancedLiveSpeedDashboard
import com.meyastra.astrafit.ui.dashboard.GymRestTimerCard
import com.meyastra.astrafit.ui.dashboard.RecentLocalSpeedWorkoutsCard
import com.meyastra.astrafit.ui.dashboard.SpeedDashboardTopHeader
import com.meyastra.astrafit.ui.dashboard.StartWorkoutActivityGrid
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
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
    speedSettings: SpeedSettings = SpeedSettings(),
    savedSpeedWorkouts: List<WorkoutEntity> = emptyList(),
    recentWorkouts: List<com.meyastra.astrafit.data.models.WorkoutSession> = emptyList(),
    favoriteMusicTracks: List<FavoriteMusicTrackEntity> = emptyList(),
    gymDraftSets: List<GymExerciseSet>,
    gymRoutineTemplates: List<GymRoutineTemplateEntity> = emptyList(),
    loadedGymTemplateTitle: String? = null,
    loadedGymDurationMinutes: Long? = null,
    gymTemplateLoadVersion: Int = 0,
    onSelectActivityType: (String) -> Unit,
    onConfigureGhostPacer: (com.meyastra.astrafit.domain.model.GhostPacerConfig) -> Unit = {},
    onCycleSpeedUnit: () -> Unit = {},
    onOpenSpeedSettings: () -> Unit = {},
    onOpenSavedSummary: (Long) -> Unit = {},
    onStartGps: (Boolean) -> Unit,
    onPauseGps: () -> Unit,
    onResumeGps: (Boolean) -> Unit,
    onFinishGps: (String) -> Unit,
    onDiscardGps: () -> Unit = {},
    onToggleAutoPause: (Boolean) -> Unit = {},
    onOpenMapScreen: () -> Unit,
    onAddGymSet: (String, Int, Int, Double) -> Unit,
    onRemoveGymSet: (Int) -> Unit,
    onSaveGymWorkout: (String, Long, String) -> Unit,
    onSaveGymTemplate: (String, String, Long) -> Unit = { _, _, _ -> },
    onLoadGymTemplate: (GymRoutineTemplateEntity, Boolean) -> Unit = { _, _ -> },
    onDeleteGymTemplate: (Long) -> Unit = {},
    onAddFavoriteTrack: (String, String, String, Int) -> Unit = { _, _, _, _ -> },
    onDeleteFavoriteTrack: (Long) -> Unit = {},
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

    val displayGpsStatus = if (selectedActivityType.equals("Gym", ignoreCase = true)) {
        GpsSignalStatus.INDOOR_MODE
    } else if (!hasLocationPermission && liveSession.trackerState == ActiveTrackerState.IDLE) {
        GpsSignalStatus.PERMISSION_DENIED
    } else {
        liveSession.gpsSignalStatus
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("activity_screen_column")
    ) {
        StaggeredSection(delayMillis = 0) {
            SpeedDashboardTopHeader(
                gpsStatus = displayGpsStatus,
                accuracyMeters = liveSession.gpsAccuracyMeters,
                text = text,
                secondary = secondary,
                onOpenSettings = onOpenSpeedSettings
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Activity Selector Grid (Running, Walking, Cycling, Gym)
        if (liveSession.trackerState == ActiveTrackerState.IDLE) {
            StaggeredSection(delayMillis = 45) {
                StartWorkoutActivityGrid(
                    selectedActivity = selectedActivityType,
                    card = card,
                    text = text,
                    secondary = secondary,
                    onSelectActivity = onSelectActivityType
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        StaggeredSection(delayMillis = 90) {
            AnimatedContent(
                targetState = selectedActivityType.equals("Gym", ignoreCase = true),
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
                    var gymSessionTitle by remember { mutableStateOf("Strength Session") }
                    var gymDurationInput by remember { mutableStateOf("45") }

                    LaunchedEffect(gymTemplateLoadVersion) {
                        if (gymTemplateLoadVersion > 0) {
                            loadedGymTemplateTitle?.takeIf { it.isNotBlank() }?.let {
                                gymSessionTitle = it
                            }
                            loadedGymDurationMinutes?.let {
                                gymDurationInput = it.toString()
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        GymTemplateManagerCard(
                            templates = gymRoutineTemplates,
                            currentDraftSets = gymDraftSets,
                            currentSessionTitle = gymSessionTitle,
                            currentDurationMinutes = (gymDurationInput.toLongOrNull() ?: 45L).coerceIn(10L, 240L),
                            onSaveTemplate = onSaveGymTemplate,
                            onLoadTemplate = onLoadGymTemplate,
                            onDeleteTemplate = onDeleteGymTemplate
                        )
                        GymWorkoutLoggerCard(
                            card = card,
                            text = text,
                            secondary = secondary,
                            reducedMotion = reducedMotion,
                            gymDraftSets = gymDraftSets,
                            sessionTitle = gymSessionTitle,
                            onSessionTitleChange = { gymSessionTitle = it },
                            durationInput = gymDurationInput,
                            onDurationInputChange = { gymDurationInput = it },
                            onAddGymSet = onAddGymSet,
                            onRemoveGymSet = onRemoveGymSet,
                            onSaveGymWorkout = onSaveGymWorkout
                        )
                        GymRestTimerCard(
                            card = card,
                            text = text,
                            secondary = secondary
                        )
                        WorkoutMusicHubCard(
                            favoriteTracks = favoriteMusicTracks,
                            onAddFavoriteTrack = onAddFavoriteTrack,
                            onDeleteFavoriteTrack = onDeleteFavoriteTrack
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        AdvancedLiveSpeedDashboard(
                            activityType = selectedActivityType,
                            liveSession = liveSession,
                            speedSettings = speedSettings,
                            hasLocationPermission = hasLocationPermission,
                            card = card,
                            text = text,
                            secondary = secondary,
                            recentWorkouts = recentWorkouts,
                            onConfigureGhostPacer = onConfigureGhostPacer,
                            onCycleSpeedUnit = onCycleSpeedUnit,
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
                            onDiscardClick = onDiscardGps,
                            onOpenMapScreen = onOpenMapScreen
                        )

                        WorkoutMusicHubCard(
                            favoriteTracks = favoriteMusicTracks,
                            onAddFavoriteTrack = onAddFavoriteTrack,
                            onDeleteFavoriteTrack = onDeleteFavoriteTrack
                        )

                        if (liveSession.trackerState == ActiveTrackerState.IDLE) {
                            RecentLocalSpeedWorkoutsCard(
                                workouts = savedSpeedWorkouts,
                                speedSettings = speedSettings,
                                card = card,
                                text = text,
                                secondary = secondary,
                                onOpenSummary = onOpenSavedSummary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(108.dp))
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
    sessionTitle: String,
    onSessionTitleChange: (String) -> Unit,
    durationInput: String,
    onDurationInputChange: (String) -> Unit,
    onAddGymSet: (String, Int, Int, Double) -> Unit,
    onRemoveGymSet: (Int) -> Unit,
    onSaveGymWorkout: (String, Long, String) -> Unit
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val presetExercises = listOf("Bench Press", "Barbell Squat", "Deadlift", "Overhead Press", "Pull-Ups", "Dumbbell Row")
    var exerciseName by remember { mutableStateOf("Bench Press") }
    var setsInput by remember { mutableStateOf("3") }
    var repsInput by remember { mutableStateOf("10") }
    var weightInput by remember { mutableStateOf("60") }
    var notesInput by remember { mutableStateOf("") }

    // Live Strength Analytics: Total Tonnage Volume (kg) & Estimated 1RM (Epley formula)
    val parsedSets = (setsInput.toIntOrNull() ?: 3).coerceIn(1, 50)
    val parsedReps = (repsInput.toIntOrNull() ?: 10).coerceIn(1, 100)
    val parsedWeight = (weightInput.toDoubleOrNull() ?: 60.0).coerceIn(0.0, 1000.0)
    val currentEst1Rm = if (parsedWeight > 0.0) {
        parsedWeight * (1.0 + parsedReps / 30.0)
    } else {
        0.0
    }
    val totalSessionVolumeKg = gymDraftSets.sumOf { it.sets * it.reps * it.weightKg } +
        (parsedSets * parsedReps * parsedWeight)

    AstraGlassCard(
        cornerRadius = 28.dp,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = if (reducedMotion) snap() else spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("gym_workout_logger_card")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = strings.gymLoggerTitle,
                color = text,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = strings.gymLoggerSub,
                color = secondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Live Volume & 1RM Telemetry Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = strings.gymTotalVolumeLabel,
                            color = secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.US, "%,.0f kg", totalSessionVolumeKg),
                            color = text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("gym_total_volume_value")
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = strings.gymEstimated1RmLabel,
                            color = secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f kg", currentEst1Rm),
                            color = palette.accentText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("gym_est_1rm_value")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = sessionTitle,
                onValueChange = onSessionTitleChange,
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

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Plate Adjustment Chips (-5kg, -2.5kg, +2.5kg, +5kg, +10kg)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(-5.0, -2.5, 2.5, 5.0, 10.0).forEach { delta ->
                    val label = if (delta > 0) "+${if (delta % 1.0 == 0.0) delta.toInt() else delta}kg" else "${if (delta % 1.0 == 0.0) delta.toInt() else delta}kg"
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                val nextWeight = (parsedWeight + delta).coerceAtLeast(0.0)
                                weightInput = if (nextWeight % 1.0 == 0.0) {
                                    nextWeight.toInt().toString()
                                } else {
                                    String.format(Locale.US, "%.1f", nextWeight)
                                }
                            }
                    ) {
                        androidx.compose.foundation.layout.Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp)
                        ) {
                            Text(
                                text = label,
                                color = text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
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
                    val set1Rm = item.weightKg * (1.0 + item.reps / 30.0)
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.formatLine(),
                                    color = text,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Volume: %.0f kg · Est. 1RM: %.1f kg",
                                        item.sets * item.reps * item.weightKg,
                                        set1Rm
                                    ),
                                    color = secondary,
                                    fontSize = 11.sp
                                )
                            }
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
                    onValueChange = onDurationInputChange,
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
                Text(strings.gymSaveWorkout, fontWeight = FontWeight.Bold)
            }
        }
    }
}
