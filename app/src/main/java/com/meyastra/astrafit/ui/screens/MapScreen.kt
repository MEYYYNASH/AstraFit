package com.meyastra.astrafit.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.tracking.RouteCodec
import com.meyastra.astrafit.ui.components.AnimalMascotBanner
import com.meyastra.astrafit.ui.components.AnimalStaggerBlock
import com.meyastra.astrafit.ui.components.AnimalVectorFace
import com.meyastra.astrafit.ui.components.AppTab
import com.meyastra.astrafit.ui.components.LivePulseDot
import com.meyastra.astrafit.ui.components.MapAvatarPointer
import com.meyastra.astrafit.ui.components.MapTileStyle
import com.meyastra.astrafit.ui.components.NativeInteractiveStreetMap
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAnimalStyle
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import com.meyastra.astrafit.domain.model.GhostPacerConfig
import com.meyastra.astrafit.domain.model.GhostPacerMode
import com.meyastra.astrafit.ui.components.GhostPacerViolet
import com.meyastra.astrafit.ui.components.HeatmapJogGreen
import com.meyastra.astrafit.ui.components.HeatmapRunOrange
import com.meyastra.astrafit.ui.components.HeatmapSprintRed
import com.meyastra.astrafit.ui.components.HeatmapWalkBlue
import com.meyastra.astrafit.ui.components.WorkoutPosterPayload
import com.meyastra.astrafit.ui.components.WorkoutPosterPreviewDialog
import com.meyastra.astrafit.ui.components.computeRouteMilestones
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.mutableFloatStateOf
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val RouteReplaySpeedPresets = listOf(0.2f, 0.5f, 0.6f, 0.8f, 1.0f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    liveSession: LiveGpsSessionState,
    recentWorkouts: List<WorkoutSession>,
    selectedHistoryWorkoutId: String? = null,
    onSelectHistoryWorkout: (String?) -> Unit = {},
    onShareWorkoutGpx: (WorkoutSession) -> Unit = {},
    onConfigureGhostPacer: (GhostPacerConfig) -> Unit = {},
    onStartGps: (Boolean) -> Unit,
    onPauseGps: () -> Unit,
    onResumeGps: (Boolean) -> Unit,
    onFinishGps: () -> Unit,
    onRefreshCurrentLocation: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAstraPalette.current
    val darkOverlayAccent = if (palette.accent == Color(0xFF151515)) Color(0xFFE6E6E6) else palette.accent
    val darkOverlayOnAccent = if (palette.accent == Color(0xFF151515)) Color(0xFF121212) else palette.onAccent
    val reducedMotion = rememberReducedMotion()
    val dateFormatter = remember { SimpleDateFormat("MMM d · HH:mm", Locale.US) }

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
        if (granted) {
            onRefreshCurrentLocation()
            onStartGps(true)
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            onRefreshCurrentLocation()
        }
    }

    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER
    var mapStyle by remember(isDark) {
        mutableStateOf(if (isDark) MapTileStyle.DARK else MapTileStyle.STREET)
    }
    var enableSpeedHeatmap by remember { mutableStateOf(true) }
    var is3DMapMode by remember { mutableStateOf(false) }
    var enableFlyoverCamera by remember { mutableStateOf(true) }
    var showMilestonePins by remember { mutableStateOf(true) }
    var showPosterDialog by remember { mutableStateOf(false) }
    var recenterTrigger by remember { mutableIntStateOf(0) }
    var replayRouteTrigger by remember { mutableIntStateOf(0) }
    var replaySpeedMultiplier by remember { mutableFloatStateOf(0.6f) }
    var showCustomSpeedSlider by remember { mutableStateOf(false) }
    var zoomDeltaTrigger by remember { mutableStateOf(0 to 0.0) }
    var showHistorySheet by remember { mutableStateOf(false) }

    val savedRouteWorkouts = remember(recentWorkouts) {
        recentWorkouts.filter { it.routeSummary.isNotBlank() }
    }

    val selectedHistoryWorkout = remember(savedRouteWorkouts, selectedHistoryWorkoutId) {
        if (selectedHistoryWorkoutId != null) {
            savedRouteWorkouts.firstOrNull { it.id == selectedHistoryWorkoutId }
        } else {
            null
        }
    }

    val fallbackLatestSavedWorkout = remember(savedRouteWorkouts) {
        savedRouteWorkouts.firstOrNull()
    }

    val isLiveActive = liveSession.trackerState != ActiveTrackerState.IDLE ||
        liveSession.routePoints.isNotEmpty()

    val inspectingHistory = selectedHistoryWorkout != null
    val displayedSavedWorkout = selectedHistoryWorkout ?: if (!isLiveActive) fallbackLatestSavedWorkout else null

    val displayedSavedPoints = remember(displayedSavedWorkout) {
        RouteCodec.decodeRoute(displayedSavedWorkout?.routeSummary.orEmpty())
    }

    val activePoints = when {
        inspectingHistory -> displayedSavedPoints
        liveSession.routePoints.isNotEmpty() -> liveSession.routePoints
        else -> displayedSavedPoints
    }

    // Recenter & replay route draw in 3D when user selects a different historical workout
    LaunchedEffect(selectedHistoryWorkoutId) {
        if (selectedHistoryWorkoutId != null) {
            is3DMapMode = true
            recenterTrigger++
            replayRouteTrigger++
        }
    }

    val displayDuration = if (!inspectingHistory && isLiveActive) {
        liveSession.formattedDuration
    } else if (displayedSavedWorkout != null) {
        "${displayedSavedWorkout.durationMinutes} min"
    } else {
        "00:00"
    }

    val displayDistanceKm = if (!inspectingHistory && isLiveActive) {
        liveSession.distanceKm
    } else {
        displayedSavedWorkout?.distanceKm ?: 0.0
    }

    val displayPace = if (!inspectingHistory && isLiveActive) {
        liveSession.formattedPace
    } else {
        displayedSavedWorkout?.paceMinPerKm?.takeIf { it.isNotBlank() && it != "--" } ?: "--:-- /km"
    }

    val displaySteps = if (!inspectingHistory && isLiveActive) {
        liveSession.stepsCount
    } else {
        displayedSavedWorkout?.stepsCount ?: 0L
    }

    val displayAvgSpeedKmh = if (!inspectingHistory && isLiveActive) {
        liveSession.averageSpeedKmh
    } else if (displayedSavedWorkout != null && displayedSavedWorkout.durationMinutes > 0L) {
        (displayedSavedWorkout.distanceKm / (displayedSavedWorkout.durationMinutes / 60.0)).coerceIn(0.0, 90.0)
    } else {
        0.0
    }

    if (showHistorySheet) {
        SavedRoutesHistorySheet(
            isDark = isDark,
            savedRoutes = savedRouteWorkouts,
            selectedWorkoutId = displayedSavedWorkout?.id,
            dateFormatter = dateFormatter,
            onDismiss = { showHistorySheet = false },
            onSelectRoute = { workout ->
                onSelectHistoryWorkout(workout.id)
                showHistorySheet = false
            },
            onExportPhotoOrVideo = { workout ->
                onSelectHistoryWorkout(workout.id)
                showHistorySheet = false
                showPosterDialog = true
            },
            onShareRoute = { workout ->
                onShareWorkoutGpx(workout)
            }
        )
    }

    val tokens = LocalAnimalStyle.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp)
            .testTag("map_screen_column")
    ) {
        AnimalStaggerBlock(index = 0) {
            AnimalMascotBanner(tab = AppTab.MAP, compact = true)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(tokens.cardRadius))
                .border(
                    width = 1.dp,
                    color = if (isDark) Color(0xFF2B3228) else Color(0xFFD5DCD0),
                    shape = RoundedCornerShape(28.dp)
                )
                .testTag("native_street_map_container")
        ) {
            val activeMapActivity = displayedSavedWorkout?.activityType ?: liveSession.activityType
            val defaultPointer = remember(activeMapActivity, displayAvgSpeedKmh, displaySteps) {
                MapAvatarPointer.defaultForActivity(activeMapActivity, displayAvgSpeedKmh, displaySteps)
            }
            var customAvatarOverride by remember(selectedHistoryWorkoutId, displayedSavedWorkout?.id) {
                mutableStateOf<MapAvatarPointer?>(null)
            }
            val activeAvatarPointer = customAvatarOverride ?: defaultPointer
            val routeMilestones = remember(activePoints, activeMapActivity) {
                computeRouteMilestones(activePoints, activeMapActivity)
            }

            if (showPosterDialog && activePoints.isNotEmpty()) {
                val posterWorkout = selectedHistoryWorkout ?: displayedSavedWorkout
                val posterTimestamp = posterWorkout?.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                val posterTitle = when {
                    posterWorkout != null && posterWorkout.title.isNotBlank() -> posterWorkout.title
                    else -> "$activeMapActivity Session"
                }
                val posterMaxSpeed = maxOf(
                    routeMilestones.peakSpeedKmh,
                    if (!inspectingHistory && isLiveActive) liveSession.maxSpeedKmh else displayAvgSpeedKmh * 1.18
                )
                val posterSteps = if (displaySteps > 0L) {
                    displaySteps
                } else {
                    (routeMilestones.totalDistanceKm * 1312).roundToInt().toLong()
                }
                WorkoutPosterPreviewDialog(
                    payload = WorkoutPosterPayload(
                        title = posterTitle,
                        activityType = activeMapActivity,
                        distanceKm = displayDistanceKm,
                        durationLabel = displayDuration,
                        avgSpeedKmh = displayAvgSpeedKmh,
                        maxSpeedKmh = posterMaxSpeed,
                        paceLabel = displayPace,
                        stepsCount = posterSteps,
                        cadenceSpm = liveSession.currentCadenceSpm,
                        points = activePoints,
                        timestampMs = posterTimestamp,
                        avatarPointer = activeAvatarPointer
                    ),
                    isKhmer = isKhmer,
                    initialVideoSpeedMultiplier = replaySpeedMultiplier,
                    onDismiss = { showPosterDialog = false }
                )
            }

            NativeInteractiveStreetMap(
                points = activePoints,
                currentLat = liveSession.lastKnownLat,
                currentLng = liveSession.lastKnownLng,
                mapStyle = mapStyle,
                recenterTrigger = recenterTrigger,
                zoomDeltaTrigger = zoomDeltaTrigger,
                replayRouteTrigger = replayRouteTrigger,
                replaySpeedMultiplier = replaySpeedMultiplier,
                activityType = activeMapActivity,
                avatarPointer = activeAvatarPointer,
                enableSpeedHeatmap = enableSpeedHeatmap,
                is3DMode = is3DMapMode,
                enableFlyoverCamera = enableFlyoverCamera,
                showKilometerAndMaxPins = showMilestonePins,
                ghostRoutePoints = if (!inspectingHistory && liveSession.ghostConfig.isActive) {
                    liveSession.ghostConfig.savedRoutePoints
                } else {
                    emptyList()
                },
                ghostCurrentPoint = if (!inspectingHistory && liveSession.ghostConfig.isActive) {
                    liveSession.ghostCurrentPoint
                } else {
                    null
                },
                modifier = Modifier.fillMaxSize()
            )

            // Top Overlays
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF141613).copy(alpha = 0.90f),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LivePulseDot(
                                color = if (!inspectingHistory && liveSession.trackerState == ActiveTrackerState.RUNNING) {
                                    darkOverlayAccent
                                } else if (activePoints.isNotEmpty()) {
                                    darkOverlayAccent.copy(alpha = 0.85f)
                                } else {
                                    Color(0xFF969D90)
                                },
                                isPulsing = !inspectingHistory && liveSession.trackerState == ActiveTrackerState.RUNNING,
                                dotSize = 7.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    inspectingHistory && selectedHistoryWorkout != null -> {
                                        val dateStr = selectedHistoryWorkout.createdAt?.toDate()
                                            ?.let { dateFormatter.format(it) } ?: "Saved"
                                        "HISTORY · $dateStr"
                                    }
                                    liveSession.trackerState == ActiveTrackerState.RUNNING -> {
                                        if (liveSession.isBackgroundServiceActive) {
                                            "BG GPS · ${liveSession.activityType.uppercase()}"
                                        } else {
                                            "LIVE GPS · ${liveSession.activityType.uppercase()}"
                                        }
                                    }
                                    activePoints.isNotEmpty() -> "SAVED TRACK · ${activePoints.size} PTS"
                                    else -> liveSession.locationStatusMessage
                                },
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Street / Sat / Dark layer switcher + inline Saved Routes pill (only when routes exist)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF141613).copy(alpha = 0.88f),
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MapStyleChip(
                                    label = "Street",
                                    selected = mapStyle == MapTileStyle.STREET,
                                    reducedMotion = reducedMotion,
                                    tag = "map_style_street",
                                    onClick = { mapStyle = MapTileStyle.STREET }
                                )
                                MapStyleChip(
                                    label = "Sat",
                                    selected = mapStyle == MapTileStyle.SATELLITE,
                                    reducedMotion = reducedMotion,
                                    tag = "map_style_satellite",
                                    onClick = { mapStyle = MapTileStyle.SATELLITE }
                                )
                                MapStyleChip(
                                    label = "Dark",
                                    selected = mapStyle == MapTileStyle.DARK,
                                    reducedMotion = reducedMotion,
                                    tag = "map_style_dark",
                                    onClick = { mapStyle = MapTileStyle.DARK }
                                )
                            }
                        }

                        if (savedRouteWorkouts.isNotEmpty() || inspectingHistory) {
                            Surface(
                                onClick = { showHistorySheet = true },
                                shape = RoundedCornerShape(50),
                                color = if (inspectingHistory) darkOverlayAccent else Color(0xFF141613).copy(alpha = 0.88f),
                                shadowElevation = 4.dp,
                                modifier = Modifier.testTag("map_saved_routes_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.History,
                                        contentDescription = "Saved Map History",
                                        tint = if (inspectingHistory) darkOverlayOnAccent else darkOverlayAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${strings.mapRoutesBtnPrefix} (${savedRouteWorkouts.size})",
                                        color = if (inspectingHistory) darkOverlayOnAccent else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (inspectingHistory) {
                        Surface(
                            onClick = {
                                onSelectHistoryWorkout(null)
                                recenterTrigger++
                            },
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF141613).copy(alpha = 0.88f),
                            shadowElevation = 4.dp,
                            modifier = Modifier.testTag("map_back_to_live_button")
                        ) {
                            Text(
                                text = strings.mapBackToLiveBtn,
                                color = darkOverlayAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Right map controls
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF141613).copy(alpha = 0.90f),
                        shadowElevation = 6.dp
                    ) {
                        IconButton(
                            onClick = {
                                recenterTrigger++
                                if (hasLocationPermission) {
                                    onRefreshCurrentLocation()
                                } else {
                                    permissionLauncher.launch(requiredTrackingPermissions)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("recenter_gps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = "Center on GPS location",
                                tint = darkOverlayAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // 3D / 2D Perspective Map Mode Toggle Button
                    Surface(
                        onClick = { is3DMapMode = !is3DMapMode },
                        shape = CircleShape,
                        color = if (is3DMapMode) {
                            darkOverlayAccent
                        } else {
                            Color(0xFF141613).copy(alpha = 0.90f)
                        },
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_3d_toggle_button")
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (is3DMapMode) "3D" else "2D",
                                color = if (is3DMapMode) darkOverlayOnAccent else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    if (activePoints.size >= 2) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF141613).copy(alpha = 0.90f),
                            shadowElevation = 6.dp
                        ) {
                            IconButton(
                                onClick = {
                                    is3DMapMode = true
                                    replayRouteTrigger++
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("replay_route_animation_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Replay,
                                    contentDescription = "Replay route animation",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF141613).copy(alpha = 0.90f),
                        shadowElevation = 6.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    zoomDeltaTrigger = (zoomDeltaTrigger.first + 1) to 1.0
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("map_zoom_in_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Zoom in map",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            HorizontalDivider(
                                modifier = Modifier.width(24.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            )
                            IconButton(
                                onClick = {
                                    zoomDeltaTrigger = (zoomDeltaTrigger.first + 1) to -1.0
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("map_zoom_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Remove,
                                    contentDescription = "Zoom out map",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Route Summary / Live Control Card (Scrollable & Swipe-Down Collapsible)
            val canReplaySavedRoute = activePoints.size >= 2 &&
                (inspectingHistory || liveSession.trackerState == ActiveTrackerState.IDLE)
            var isSheetCollapsed by remember { mutableStateOf(false) }
            val sheetScrollState = rememberScrollState()

            // When at the top of the inner scroll view, pulling down collapses the sheet smoothly
            val pullDownToCollapseConnection = remember(sheetScrollState) {
                object : NestedScrollConnection {
                    var downwardPull = 0f
                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                        if (available.y < 0f) {
                            downwardPull = 0f
                        }
                        return Offset.Zero
                    }

                    override fun onPostScroll(
                        consumed: Offset,
                        available: Offset,
                        source: NestedScrollSource
                    ): Offset {
                        if (source == NestedScrollSource.UserInput && sheetScrollState.value == 0 && available.y > 0f) {
                            downwardPull += available.y
                            if (downwardPull > 28f) {
                                isSheetCollapsed = true
                                downwardPull = 0f
                            }
                        } else if (available.y <= 0f) {
                            downwardPull = 0f
                        }
                        return Offset.Zero
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF171A15) else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        width = 1.dp,
                        color = if (isDark) Color(0xFF2B3228) else Color(0xFFE2E8DD),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .animateContentSize(
                        animationSpec = if (reducedMotion) snap() else spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .testTag("live_map_telemetry_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Clean centered drag handle pill (tap or swipe down/up to collapse/expand)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { isSheetCollapsed = !isSheetCollapsed }
                            .pointerInput(isSheetCollapsed) {
                                var totalDragY = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { totalDragY = 0f },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        totalDragY += dragAmount
                                        if (totalDragY > 22f && !isSheetCollapsed) {
                                            isSheetCollapsed = true
                                            totalDragY = 0f
                                        } else if (totalDragY < -22f && isSheetCollapsed) {
                                            isSheetCollapsed = false
                                            totalDragY = 0f
                                        }
                                    }
                                )
                            }
                            .padding(vertical = 4.dp)
                            .testTag("map_sheet_collapse_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(38.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(secondary.copy(alpha = 0.36f))
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(isSheetCollapsed) {
                                var totalDragY = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { totalDragY = 0f },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        totalDragY += dragAmount
                                        if (totalDragY > 24f && !isSheetCollapsed) {
                                            isSheetCollapsed = true
                                            totalDragY = 0f
                                        } else if (totalDragY < -24f && isSheetCollapsed) {
                                            isSheetCollapsed = false
                                            totalDragY = 0f
                                        }
                                    }
                                )
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val routeIcon = when (activeAvatarPointer) {
                            MapAvatarPointer.RUNNER -> Icons.Outlined.DirectionsRun
                            MapAvatarPointer.WALKER -> Icons.Outlined.DirectionsWalk
                            MapAvatarPointer.CYCLIST -> Icons.Outlined.DirectionsBike
                            MapAvatarPointer.MOTORBIKE -> Icons.Outlined.TwoWheeler
                            MapAvatarPointer.CAR -> Icons.Outlined.DirectionsCar
                            MapAvatarPointer.CYBER_ARROW -> Icons.Outlined.Navigation
                        }
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(tokens.tintColor)
                                .border(2.5.dp, Color.White, CircleShape)
                                .clickable {
                                    val entries = MapAvatarPointer.entries
                                    val nextIdx = (entries.indexOf(activeAvatarPointer) + 1) % entries.size
                                    customAvatarOverride = entries[nextIdx]
                                }
                                .testTag("map_cycle_avatar_badge"),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimalVectorFace(
                                animal = tokens.id,
                                modifier = Modifier.size(36.dp),
                                animateIdle = false
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    inspectingHistory && selectedHistoryWorkout != null ->
                                        "SAVED ${activeAvatarPointer.englishLabel.uppercase()} ROUTE"
                                    liveSession.trackerState == ActiveTrackerState.RUNNING ->
                                        if (liveSession.isAutoPaused) "AUTO-PAUSED" else "LIVE GPS · ${activeAvatarPointer.englishLabel.uppercase()}"
                                    displayedSavedWorkout != null ->
                                        "LAST ${activeAvatarPointer.englishLabel.uppercase()} ROUTE"
                                    else -> strings.mapRouteSummaryTitle
                                },
                                color = secondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            )

                            Text(
                                text = when {
                                    inspectingHistory && selectedHistoryWorkout != null ->
                                        selectedHistoryWorkout.title.ifBlank { "Saved Route" }
                                    liveSession.trackerState == ActiveTrackerState.RUNNING ->
                                        "Tracking ${liveSession.activityType}"
                                    liveSession.trackerState == ActiveTrackerState.PAUSED ->
                                        "${liveSession.activityType} paused"
                                    else ->
                                        displayedSavedWorkout?.title?.ifBlank {
                                            if (isKhmer) "ផ្លូវដែលបានកត់ត្រាចុងក្រោយ" else "Last recorded route"
                                        } ?: if (isKhmer) "ត្រៀមរួចរាល់សម្រាប់ផ្លូវ GPS" else "Ready for GPS route"
                                },
                                color = text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            if (isLiveActive || displayedSavedWorkout != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = secondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = displayDuration,
                                            color = secondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Place,
                                            contentDescription = null,
                                            tint = secondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        val telemetrySummaryLine = if (
                                            activeAvatarPointer.isMotorized ||
                                            displaySteps == 0L ||
                                            (displaySteps <= 40L && displayAvgSpeedKmh >= 15.0)
                                        ) {
                                            val peakKmh = maxOf(routeMilestones.peakSpeedKmh, displayAvgSpeedKmh)
                                            String.format(
                                                Locale.US,
                                                "%.2f km · %.1f km/h · Max %.1f km/h",
                                                displayDistanceKm,
                                                displayAvgSpeedKmh,
                                                peakKmh
                                            )
                                        } else {
                                            String.format(
                                                Locale.US,
                                                "%.2f km · %.1f km/h · %d steps",
                                                displayDistanceKm,
                                                displayAvgSpeedKmh,
                                                displaySteps
                                            )
                                        }
                                        Text(
                                            text = telemetrySummaryLine,
                                            color = text,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = if (isKhmer) {
                                        "ចុចចាប់ផ្តើមដើម្បីកត់ត្រាល្បឿន និងខ្សែផ្លូវ GPS ផ្ទាល់"
                                    } else {
                                        "Start tracking to record live speed, pace, and route polyline"
                                    },
                                    color = secondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Always-visible Custom Self-Pointer Selector (Walking, Bicycle, Runner, Motorbike, Car, 3D Arrow)
                    Spacer(modifier = Modifier.height(8.dp))
                    MapAvatarPointerSelectorBar(
                        selectedPointer = activeAvatarPointer,
                        isKhmer = isKhmer,
                        textColor = text,
                        secondaryColor = secondary,
                        onSelectPointer = { chosen ->
                            customAvatarOverride = chosen
                            if (activePoints.size >= 2 && (inspectingHistory || liveSession.trackerState == ActiveTrackerState.IDLE)) {
                                replayRouteTrigger++
                            }
                        }
                    )

                    // Collapsible + Vertically Scrollable Options Drawer (Heatmap, Ghost Pacer, Replay Speed)
                    AnimatedVisibility(
                        visible = !isSheetCollapsed,
                        enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 152.dp)
                                .nestedScroll(pullDownToCollapseConnection)
                                .verticalScroll(sheetScrollState)
                                .testTag("map_sheet_scrollable_body")
                        ) {

                            // 4-Zone Speed Heatmap Legend & Toggle (visible whenever a route polyline is on the map)
                            if (activePoints.size >= 2) {
                                Spacer(modifier = Modifier.height(8.dp))
                                SpeedHeatmapLegendBar(
                                    enabled = enableSpeedHeatmap,
                                    avatarPointer = activeAvatarPointer,
                                    isKhmer = isKhmer,
                                    textColor = text,
                                    secondaryColor = secondary,
                                    onToggle = { enableSpeedHeatmap = !enableSpeedHeatmap }
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Route3DFlyoverAndMilestonesRow(
                                    is3DMode = is3DMapMode,
                                    flyoverEnabled = enableFlyoverCamera,
                                    milestonePinsEnabled = showMilestonePins,
                                    milestoneSummary = routeMilestones,
                                    isKhmer = isKhmer,
                                    textColor = text,
                                    onToggleFlyover = {
                                        val next = !enableFlyoverCamera
                                        enableFlyoverCamera = next
                                        if (next) {
                                            is3DMapMode = true
                                            replayRouteTrigger++
                                        }
                                    },
                                    onToggleMilestones = {
                                        showMilestonePins = !showMilestonePins
                                    },
                                    onTapMilestoneReplay = {
                                        is3DMapMode = true
                                        replayRouteTrigger++
                                    }
                                )
                            }

                            // Live Ghost Pacer Delta Banner when actively tracking with Ghost Pacer enabled
                            if (!inspectingHistory && liveSession.trackerState != ActiveTrackerState.IDLE && liveSession.ghostConfig.isActive) {
                                Spacer(modifier = Modifier.height(8.dp))
                                LiveGhostPacerDeltaBanner(
                                    liveSession = liveSession,
                                    isKhmer = isKhmer
                                )
                            }

                            // Pre-Workout Ghost Pacer Selector ("Race Yourself" on Saved Route or Target Pace)
                            if (!inspectingHistory && liveSession.trackerState == ActiveTrackerState.IDLE) {
                                Spacer(modifier = Modifier.height(8.dp))
                                GhostPacerSelectorBar(
                                    currentConfig = liveSession.ghostConfig,
                                    latestSavedRoute = fallbackLatestSavedWorkout,
                                    latestSavedRoutePoints = remember(fallbackLatestSavedWorkout) {
                                        RouteCodec.decodeRoute(fallbackLatestSavedWorkout?.routeSummary.orEmpty())
                                    },
                                    textColor = text,
                                    secondaryColor = secondary,
                                    onConfigureGhost = onConfigureGhostPacer
                                )
                            }

                            // Route Replay Speed Selector ONLY appears when a recorded route actually exists on the map!
                            if (canReplaySavedRoute) {
                                Spacer(modifier = Modifier.height(8.dp))
                                RouteReplaySpeedSelector(
                                    speedMultiplier = replaySpeedMultiplier,
                                    showCustomSlider = showCustomSpeedSlider,
                                    textColor = text,
                                    secondaryColor = secondary,
                                    onSelectSpeed = { newSpeed ->
                                        replaySpeedMultiplier = newSpeed.coerceIn(0.2f, 1.0f)
                                        is3DMapMode = true
                                        replayRouteTrigger++
                                    },
                                    onToggleCustomSlider = {
                                        showCustomSpeedSlider = !showCustomSpeedSlider
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AnimatedContent(
                        targetState = if (inspectingHistory) "HISTORY" else liveSession.trackerState.name,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(snap()) togetherWith fadeOut(snap())
                            } else {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                            }
                        },
                        label = "mapTrackerButtons"
                    ) { mode ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when (mode) {
                                "HISTORY" -> {
                                    Button(
                                        onClick = {
                                            is3DMapMode = true
                                            replayRouteTrigger++
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = palette.onAccent
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("map_replay_track_button")
                                    ) {
                                        Icon(Icons.Outlined.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${strings.mapReplayTrackBtn} (${String.format(Locale.US, "%.1fx", replaySpeedMultiplier)})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (selectedHistoryWorkout != null) {
                                        MapCompactActionIconButton(
                                            icon = Icons.Outlined.PhotoCamera,
                                            contentDescription = "3D Photo or Video MP4",
                                            tint = text,
                                            borderColor = secondary.copy(alpha = 0.35f),
                                            tag = "map_share_poster_button",
                                            onClick = { showPosterDialog = true }
                                        )
                                        MapCompactActionIconButton(
                                            icon = Icons.Outlined.Share,
                                            contentDescription = "Share GPX",
                                            tint = text,
                                            borderColor = secondary.copy(alpha = 0.35f),
                                            tag = "map_share_gpx_button",
                                            onClick = { onShareWorkoutGpx(selectedHistoryWorkout) }
                                        )
                                    }
                                }

                                ActiveTrackerState.IDLE.name -> {
                                    val hasSavedActions = displayedSavedWorkout != null && activePoints.size >= 2
                                    val primaryStartLabel = if (hasSavedActions && isKhmer) {
                                        "ចាប់ផ្តើម GPS"
                                    } else {
                                        strings.mapStartGpsBtn
                                    }
                                    Button(
                                        onClick = {
                                            if (hasLocationPermission) {
                                                onStartGps(true)
                                            } else {
                                                permissionLauncher.launch(requiredTrackingPermissions)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = palette.onAccent
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("map_start_gps_button")
                                    ) {
                                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = primaryStartLabel,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (hasSavedActions && displayedSavedWorkout != null) {
                                        MapCompactActionIconButton(
                                            icon = Icons.Outlined.Replay,
                                            contentDescription = "Replay route",
                                            tint = text,
                                            borderColor = secondary.copy(alpha = 0.35f),
                                            tag = "map_replay_last_route_button",
                                            onClick = {
                                                is3DMapMode = true
                                                replayRouteTrigger++
                                            }
                                        )
                                        MapCompactActionIconButton(
                                            icon = Icons.Outlined.PhotoCamera,
                                            contentDescription = "3D Photo or Video MP4",
                                            tint = text,
                                            borderColor = secondary.copy(alpha = 0.35f),
                                            tag = "map_share_poster_button",
                                            onClick = { showPosterDialog = true }
                                        )
                                        MapCompactActionIconButton(
                                            icon = Icons.Outlined.Share,
                                            contentDescription = "Share GPX route",
                                            tint = text,
                                            borderColor = secondary.copy(alpha = 0.35f),
                                            tag = "map_share_last_gpx_button",
                                            onClick = { onShareWorkoutGpx(displayedSavedWorkout) }
                                        )
                                    }
                                }

                                ActiveTrackerState.RUNNING.name -> {
                                    OutlinedButton(
                                        onClick = onPauseGps,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("map_pause_gps_button")
                                    ) {
                                        Icon(Icons.Outlined.Pause, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.speedPause, color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    }
                                    Button(
                                        onClick = onFinishGps,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = palette.onAccent
                                        ),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("map_finish_gps_button")
                                    ) {
                                        Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.speedFinish, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    }
                                }

                                else -> {
                                    OutlinedButton(
                                        onClick = { onResumeGps(hasLocationPermission) },
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.speedResume, color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Button(
                                        onClick = onFinishGps,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = palette.onAccent
                                        ),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.speedFinish, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedRoutesHistorySheet(
    isDark: Boolean,
    savedRoutes: List<WorkoutSession>,
    selectedWorkoutId: String?,
    dateFormatter: SimpleDateFormat,
    onDismiss: () -> Unit,
    onSelectRoute: (WorkoutSession) -> Unit,
    onExportPhotoOrVideo: (WorkoutSession) -> Unit,
    onShareRoute: (WorkoutSession) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val surfaceColor = if (isDark) Color(0xFF171A15) else Color.White
    val primaryText = MaterialTheme.colorScheme.onSurface
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = surfaceColor,
        contentColor = primaryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp)
        ) {
            Text(
                text = "Saved Map History",
                color = primaryText,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Select any past GPS track to replay in 3D or save as Photo / Video MP4.",
                color = secondaryText,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (savedRoutes.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No saved GPS routes yet. Start a GPS track and tap Finish to save your route history.",
                        color = secondaryText,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(savedRoutes, key = { it.id.ifBlank { it.title + it.durationMinutes } }) { route ->
                        val isSelected = route.id == selectedWorkoutId
                        val icon = when (route.activityType.lowercase()) {
                            "cycling" -> Icons.Outlined.DirectionsBike
                            "walking" -> Icons.Outlined.DirectionsWalk
                            else -> Icons.Outlined.DirectionsRun
                        }
                        val formattedDate = route.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Saved"
                        val ptsCount = remember(route.routeSummary) {
                            RouteCodec.decodeRoute(route.routeSummary).size
                        }

                        val sheetPalette = LocalAstraPalette.current
                        Surface(
                            onClick = { onSelectRoute(route) },
                            shape = RoundedCornerShape(22.dp),
                            color = if (isSelected) {
                                sheetPalette.accent.copy(alpha = if (isDark) 0.22f else 0.25f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("saved_route_item_${route.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) sheetPalette.accent else surfaceColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = route.activityType,
                                        tint = if (isSelected) sheetPalette.onAccent else primaryText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = route.title.ifBlank { "${route.activityType} Route" },
                                        color = primaryText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "%s · %.2f km · %d min · %d steps · %d pts",
                                            formattedDate,
                                            route.distanceKm,
                                            route.durationMinutes,
                                            route.stepsCount,
                                            ptsCount
                                        ),
                                        color = secondaryText,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = { onExportPhotoOrVideo(route) },
                                    modifier = Modifier.testTag("saved_route_export_media_${route.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoCamera,
                                        contentDescription = "Save Photo or Video MP4",
                                        tint = Color(0xFF08B4D4),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(onClick = { onShareRoute(route) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = "Share GPX",
                                        tint = secondaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapStyleChip(
    label: String,
    selected: Boolean,
    reducedMotion: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val chipAccent = if (palette.accent == Color(0xFF151515)) Color(0xFFE6E6E6) else palette.accent
    val chipOnAccent = if (palette.accent == Color(0xFF151515)) Color(0xFF121212) else palette.onAccent
    val spec = if (reducedMotion) snap<Color>() else tween(200)
    val bgColor by animateColorAsState(
        targetValue = if (selected) chipAccent else Color.Transparent,
        animationSpec = spec,
        label = "mapStyleBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) chipOnAccent else Color.White.copy(alpha = 0.85f),
        animationSpec = spec,
        label = "mapStyleText"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RouteReplaySpeedSelector(
    speedMultiplier: Float,
    showCustomSlider: Boolean,
    textColor: Color,
    secondaryColor: Color,
    onSelectSpeed: (Float) -> Unit,
    onToggleCustomSlider: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("map_replay_speed_selector")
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
                    tint = palette.accentText,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${strings.mapReplaySpeedLabel} · ${String.format(Locale.US, "%.1fx", speedMultiplier)}",
                    color = secondaryColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            Surface(
                onClick = onToggleCustomSlider,
                shape = RoundedCornerShape(50),
                color = if (showCustomSlider) palette.accent else palette.surfaceVariant,
                modifier = Modifier.testTag("map_custom_speed_toggle")
            ) {
                Text(
                    text = strings.mapCustomSpeedLabel,
                    color = if (showCustomSlider) palette.onAccent else textColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            RouteReplaySpeedPresets.forEach { preset ->
                val isSelected = abs(speedMultiplier - preset) < 0.04f
                Surface(
                    onClick = { onSelectSpeed(preset) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) palette.accent else palette.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("map_replay_speed_${String.format(Locale.US, "%.1f", preset).replace(".", "_")}")
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1fx", preset),
                            color = if (isSelected) palette.onAccent else textColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (showCustomSlider) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "0.2x",
                    color = secondaryColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = speedMultiplier.coerceIn(0.2f, 1.0f),
                    onValueChange = { raw ->
                        val stepped = ((raw * 10f).roundToInt() / 10f).coerceIn(0.2f, 1.0f)
                        onSelectSpeed(stepped)
                    },
                    valueRange = 0.2f..1.0f,
                    steps = 7,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accentText,
                        activeTrackColor = palette.accentText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .testTag("map_custom_speed_slider")
                )
                Text(
                    text = "1.0x",
                    color = secondaryColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SpeedHeatmapLegendBar(
    enabled: Boolean,
    avatarPointer: MapAvatarPointer = MapAvatarPointer.RUNNER,
    isKhmer: Boolean = false,
    textColor: Color,
    secondaryColor: Color,
    onToggle: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current

    val (zone1Label, zone2Label, zone3Label, zone4Label) = when {
        avatarPointer.isMotorized -> if (isKhmer) {
            listOf("យឺត", "ធម្មតា", "លឿន", "លឿនបំផុត")
        } else {
            listOf("Slow", "Cruise", "Fast", "Max")
        }
        avatarPointer == MapAvatarPointer.CYCLIST -> if (isKhmer) {
            listOf("ធាក់ស្រាល", "ធម្មតា", "លឿន", "ស្ព្រីន")
        } else {
            listOf("Easy", "Cruise", "Tempo", "Sprint")
        }
        else -> listOf(
            strings.mapZoneWalk,
            strings.mapZoneJog,
            strings.mapZoneRun,
            strings.mapZoneSprint
        )
    }

    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("map_speed_heatmap_legend")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeatmapZoneLegendChip(color = HeatmapWalkBlue, label = zone1Label, textColor = textColor)
                HeatmapZoneLegendChip(color = HeatmapJogGreen, label = zone2Label, textColor = textColor)
                HeatmapZoneLegendChip(color = HeatmapRunOrange, label = zone3Label, textColor = textColor)
                HeatmapZoneLegendChip(color = HeatmapSprintRed, label = zone4Label, textColor = textColor)
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (enabled) palette.accent else secondaryColor.copy(alpha = 0.16f)
            ) {
                Text(
                    text = if (enabled) "Heatmap ON" else "Solid",
                    color = if (enabled) palette.onAccent else textColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun HeatmapZoneLegendChip(
    color: Color,
    label: String,
    textColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MapCompactActionIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    borderColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = Modifier
            .size(width = 44.dp, height = 48.dp)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MapAvatarPointerSelectorBar(
    selectedPointer: MapAvatarPointer,
    isKhmer: Boolean,
    textColor: Color,
    secondaryColor: Color,
    onSelectPointer: (MapAvatarPointer) -> Unit
) {
    val palette = LocalAstraPalette.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("map_avatar_pointer_selector_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(selectedPointer.accentColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isKhmer) "រូបសញ្ញាទីតាំង GPS · SELF POINTER" else "CUSTOM GPS POINTER · AVATAR",
                    color = secondaryColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            Text(
                text = if (selectedPointer.isMotorized) {
                    if (isKhmer) "តំបន់ល្បឿនយានយន្តស្វ័យប្រវត្តិ" else "Vehicle Speed Zones"
                } else {
                    selectedPointer.displayLabel(isKhmer)
                },
                color = selectedPointer.accentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MapAvatarPointer.entries.forEach { pointer ->
                val isSelected = pointer == selectedPointer
                val icon = when (pointer) {
                    MapAvatarPointer.RUNNER -> Icons.Outlined.DirectionsRun
                    MapAvatarPointer.WALKER -> Icons.Outlined.DirectionsWalk
                    MapAvatarPointer.CYCLIST -> Icons.Outlined.DirectionsBike
                    MapAvatarPointer.MOTORBIKE -> Icons.Outlined.TwoWheeler
                    MapAvatarPointer.CAR -> Icons.Outlined.DirectionsCar
                    MapAvatarPointer.CYBER_ARROW -> Icons.Outlined.Navigation
                }
                Surface(
                    onClick = { onSelectPointer(pointer) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) pointer.accentColor else palette.surfaceVariant,
                    modifier = Modifier.testTag("map_avatar_chip_${pointer.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = pointer.displayLabel(isKhmer),
                            tint = if (isSelected) Color.White else pointer.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = pointer.displayLabel(isKhmer),
                            color = if (isSelected) Color.White else textColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GhostPacerSelectorBar(
    currentConfig: GhostPacerConfig,
    latestSavedRoute: WorkoutSession?,
    latestSavedRoutePoints: List<com.meyastra.astrafit.data.models.GpsCoordinatePoint>,
    textColor: Color,
    secondaryColor: Color,
    onConfigureGhost: (GhostPacerConfig) -> Unit
) {
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ghost_pacer_selector_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GhostPacerViolet)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.ghostPacerTitle,
                    color = secondaryColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            if (currentConfig.isActive) {
                Text(
                    text = currentConfig.summaryLabel(isKhmer),
                    color = GhostPacerViolet,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // 1. OFF Chip
            val isOff = !currentConfig.isActive
            GhostModeChip(
                label = strings.ghostPacerOff,
                selected = isOff,
                textColor = textColor,
                tag = "ghost_pacer_chip_off",
                modifier = Modifier.weight(0.8f),
                onClick = {
                    onConfigureGhost(GhostPacerConfig(mode = GhostPacerMode.OFF))
                }
            )

            // 2. Race Saved Route Chip (when a saved route with >= 2 points exists)
            if (latestSavedRoute != null && latestSavedRoutePoints.size >= 2) {
                val isSavedSelected = currentConfig.mode == GhostPacerMode.SAVED_ROUTE
                GhostModeChip(
                    label = strings.ghostPacerSavedRouteChip,
                    selected = isSavedSelected,
                    textColor = textColor,
                    tag = "ghost_pacer_chip_saved_route",
                    modifier = Modifier.weight(1.25f),
                    onClick = {
                        onConfigureGhost(
                            GhostPacerConfig(
                                mode = GhostPacerMode.SAVED_ROUTE,
                                savedRouteId = latestSavedRoute.id,
                                savedRouteTitle = latestSavedRoute.title.ifBlank { "Saved Route" },
                                savedRoutePoints = latestSavedRoutePoints,
                                savedRouteDistanceKm = latestSavedRoute.distanceKm.coerceAtLeast(0.2),
                                savedRouteDurationSeconds = (latestSavedRoute.durationMinutes * 60L).coerceAtLeast(60L)
                            )
                        )
                    }
                )
            }

            // 3. Target Pace Presets: 4:30 /km (270s), 5:00 /km (300s), 6:00 /km (360s)
            listOf(
                270L to "4:30/km",
                300L to "5:00/km",
                360L to "6:00/km"
            ).forEach { (paceSec, label) ->
                val isSelected = currentConfig.mode == GhostPacerMode.TARGET_PACE &&
                    currentConfig.targetPaceSecondsPerKm == paceSec
                GhostModeChip(
                    label = label,
                    selected = isSelected,
                    textColor = textColor,
                    tag = "ghost_pacer_chip_${paceSec}",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onConfigureGhost(
                            GhostPacerConfig(
                                mode = GhostPacerMode.TARGET_PACE,
                                targetPaceSecondsPerKm = paceSec
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun GhostModeChip(
    label: String,
    selected: Boolean,
    textColor: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalAstraPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) GhostPacerViolet else palette.surfaceVariant,
        modifier = modifier.testTag(tag)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) Color.White else textColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LiveGhostPacerDeltaBanner(
    liveSession: LiveGpsSessionState,
    isKhmer: Boolean
) {
    val isAhead = liveSession.ghostDeltaMeters >= 0
    val deltaColor = if (isAhead) Color(0xFF22C55E) else Color(0xFFF59E0B)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = deltaColor.copy(alpha = 0.14f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_ghost_pacer_delta_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(GhostPacerViolet)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "GHOST · ${liveSession.ghostConfig.summaryLabel(isKhmer)}",
                    color = GhostPacerViolet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Text(
                text = liveSession.formattedGhostDelta(isKhmer),
                color = deltaColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.testTag("live_ghost_pacer_delta_value")
            )
        }
    }
}

@Composable
private fun Route3DFlyoverAndMilestonesRow(
    is3DMode: Boolean,
    flyoverEnabled: Boolean,
    milestonePinsEnabled: Boolean,
    milestoneSummary: com.meyastra.astrafit.ui.components.RouteMilestoneSummary,
    isKhmer: Boolean,
    textColor: Color,
    onToggleFlyover: () -> Unit,
    onToggleMilestones: () -> Unit,
    onTapMilestoneReplay: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val horizontalScroll = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(horizontalScroll)
            .testTag("map_3d_flyover_milestones_row"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. 3D Flyover Camera Toggle Chip
        val flyoverActive = is3DMode && flyoverEnabled
        Surface(
            onClick = onToggleFlyover,
            shape = RoundedCornerShape(50),
            color = if (flyoverActive) palette.accent else palette.surfaceVariant,
            modifier = Modifier.testTag("map_flyover_toggle_chip")
        ) {
            Text(
                text = if (isKhmer) {
                    if (flyoverActive) "កាមេរ៉ាហោះ 3D ON" else "កាមេរ៉ាហោះ 3D"
                } else {
                    if (flyoverActive) "3D Flyover ON" else "3D Flyover"
                },
                color = if (flyoverActive) palette.onAccent else textColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        // 2. 1km + ⚡ MAX 3D Pins Toggle Chip
        Surface(
            onClick = onToggleMilestones,
            shape = RoundedCornerShape(50),
            color = if (milestonePinsEnabled) Color(0xFF0EA5E9).copy(alpha = 0.18f) else palette.surfaceVariant,
            modifier = Modifier.testTag("map_milestones_toggle_chip")
        ) {
            Text(
                text = if (isKhmer) {
                    if (milestonePinsEnabled) "បង្គោលគីឡូម៉ែត្រ ON" else "បង្គោលគីឡូម៉ែត្រ"
                } else {
                    if (milestonePinsEnabled) "1km + ⚡ MAX Pins" else "Pins OFF"
                },
                color = if (milestonePinsEnabled) Color(0xFF0EA5E9) else textColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        // 3. Individual Kilometer & Max Speed Milestone Badges
        milestoneSummary.pins.forEachIndexed { idx, pin ->
            val chipColor = if (pin.isMaxSpeedTrophy) Color(0xFFF59E0B) else Color(0xFF38BDF8)
            Surface(
                onClick = onTapMilestoneReplay,
                shape = RoundedCornerShape(50),
                color = chipColor.copy(alpha = 0.15f),
                modifier = Modifier.testTag("map_milestone_pin_chip_$idx")
            ) {
                Text(
                    text = pin.detailLabel,
                    color = chipColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}



