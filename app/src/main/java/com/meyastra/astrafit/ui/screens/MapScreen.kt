package com.meyastra.astrafit.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.ui.components.LivePulseDot
import com.meyastra.astrafit.ui.components.MapTileStyle
import com.meyastra.astrafit.ui.components.NativeInteractiveStreetMap
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import java.util.Locale

@Composable
fun MapScreen(
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    liveSession: LiveGpsSessionState,
    recentWorkouts: List<WorkoutSession>,
    onStartGps: (Boolean) -> Unit,
    onPauseGps: () -> Unit,
    onResumeGps: (Boolean) -> Unit,
    onFinishGps: () -> Unit,
    onRefreshCurrentLocation: () -> Unit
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

    var mapStyle by remember(isDark) {
        mutableStateOf(if (isDark) MapTileStyle.DARK else MapTileStyle.STREET)
    }
    var recenterTrigger by remember { mutableIntStateOf(0) }
    var replayRouteTrigger by remember { mutableIntStateOf(0) }
    var zoomDeltaTrigger by remember { mutableStateOf(0 to 0.0) }

    val latestSavedWorkout = remember(recentWorkouts) {
        recentWorkouts.firstOrNull { it.routeSummary.isNotBlank() }
    }

    val latestSavedRoutePoints = remember(latestSavedWorkout) {
        parseRoutePoints(latestSavedWorkout?.routeSummary.orEmpty())
    }

    val isShowingLive = liveSession.trackerState != ActiveTrackerState.IDLE ||
        liveSession.routePoints.isNotEmpty()

    val activePoints = if (liveSession.routePoints.isNotEmpty()) {
        liveSession.routePoints
    } else {
        latestSavedRoutePoints
    }

    val displayDuration = if (isShowingLive) {
        liveSession.formattedDuration
    } else if (latestSavedWorkout != null) {
        "${latestSavedWorkout.durationMinutes} min"
    } else {
        "00:00"
    }

    val displayDistanceKm = if (isShowingLive) {
        liveSession.distanceKm
    } else {
        latestSavedWorkout?.distanceKm ?: 0.0
    }

    val displayPace = if (isShowingLive) {
        liveSession.formattedPace
    } else {
        latestSavedWorkout?.paceMinPerKm?.takeIf { it.isNotBlank() && it != "--" } ?: "--:-- /km"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .testTag("map_screen_column")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    width = 1.dp,
                    color = if (isDark) Color(0xFF2B3228) else Color(0xFFD5DCD0),
                    shape = RoundedCornerShape(28.dp)
                )
                .testTag("native_street_map_container")
        ) {
            NativeInteractiveStreetMap(
                points = activePoints,
                currentLat = liveSession.lastKnownLat,
                currentLng = liveSession.lastKnownLng,
                mapStyle = mapStyle,
                recenterTrigger = recenterTrigger,
                zoomDeltaTrigger = zoomDeltaTrigger,
                replayRouteTrigger = replayRouteTrigger,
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
                                color = if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                                    AstraLime
                                } else if (activePoints.isNotEmpty()) {
                                    AstraLime.copy(alpha = 0.8f)
                                } else {
                                    Color(0xFF969D90)
                                },
                                isPulsing = liveSession.trackerState == ActiveTrackerState.RUNNING,
                                dotSize = 7.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                                    "LIVE GPS · ${liveSession.activityType.uppercase()}"
                                } else if (activePoints.isNotEmpty()) {
                                    "LAST TRACK · ${activePoints.size} PTS"
                                } else {
                                    liveSession.locationStatusMessage
                                },
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Street / Sat / Dark keyless layer switcher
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
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("recenter_gps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = "Center on GPS location",
                                tint = AstraLime,
                                modifier = Modifier.size(20.dp)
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
                                onClick = { replayRouteTrigger++ },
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

            // Bottom Last Track Summary Card (28dp)
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF171A15).copy(alpha = 0.96f) else Color.White.copy(alpha = 0.96f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .testTag("live_map_telemetry_sheet")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(secondary.copy(alpha = 0.35f))
                            .align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AstraLime),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DirectionsRun,
                                contentDescription = null,
                                tint = Color(0xFF121411),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                                    "LIVE TRACKING"
                                } else if (latestSavedWorkout != null) {
                                    "LAST ${latestSavedWorkout.activityType.uppercase()} SUMMARY"
                                } else {
                                    "ROUTE SUMMARY"
                                },
                                color = secondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )

                            Text(
                                text = when (liveSession.trackerState) {
                                    ActiveTrackerState.RUNNING -> "Tracking ${liveSession.activityType}"
                                    ActiveTrackerState.PAUSED -> "${liveSession.activityType} paused"
                                    ActiveTrackerState.IDLE -> {
                                        latestSavedWorkout?.title?.ifBlank { "Last recorded route" }
                                            ?: "Ready for GPS route"
                                    }
                                },
                                color = text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = displayDuration,
                                        color = secondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Place,
                                        contentDescription = null,
                                        tint = secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "%.2f km · %s",
                                            displayDistanceKm,
                                            displayPace
                                        ),
                                        color = text,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = liveSession.trackerState,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(snap()) togetherWith fadeOut(snap())
                            } else {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                            }
                        },
                        label = "mapTrackerButtons"
                    ) { trackerState ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            when (trackerState) {
                                ActiveTrackerState.IDLE -> {
                                    Button(
                                        onClick = {
                                            if (hasLocationPermission) {
                                                onStartGps(true)
                                            } else {
                                                permissionLauncher.launch(
                                                    arrayOf(
                                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                                    )
                                                )
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AstraLime,
                                            contentColor = Color(0xFF121411)
                                        ),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("map_start_gps_button")
                                    ) {
                                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Start GPS Track", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }

                                ActiveTrackerState.RUNNING -> {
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
                                        Text("Pause", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    }
                                    Button(
                                        onClick = onFinishGps,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AstraLime,
                                            contentColor = Color(0xFF121411)
                                        ),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("map_finish_gps_button")
                                    ) {
                                        Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Finish", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    }
                                }

                                ActiveTrackerState.PAUSED -> {
                                    OutlinedButton(
                                        onClick = { onResumeGps(hasLocationPermission) },
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Resume", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Button(
                                        onClick = onFinishGps,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AstraLime,
                                            contentColor = Color(0xFF121411)
                                        ),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Save", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    val targetLat = activePoints.lastOrNull()?.latitude ?: liveSession.lastKnownLat
                                    val targetLng = activePoints.lastOrNull()?.longitude ?: liveSession.lastKnownLng
                                    val uri = if (targetLat != null && targetLng != null) {
                                        Uri.parse("geo:$targetLat,$targetLng?q=$targetLat,$targetLng(AstraFit+GPS+Track)")
                                    } else {
                                        Uri.parse("geo:0,0?q=running+track")
                                    }
                                    val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                    try {
                                        context.startActivity(mapIntent)
                                    } catch (_: Exception) {
                                        val browserIntent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://www.google.com/maps")
                                        )
                                        context.startActivity(browserIntent)
                                    }
                                },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("launch_google_maps_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.OpenInNew,
                                    contentDescription = "Open external maps",
                                    tint = text,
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

@Composable
private fun MapStyleChip(
    label: String,
    selected: Boolean,
    reducedMotion: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val spec = if (reducedMotion) snap<Color>() else tween(200)
    val bgColor by animateColorAsState(
        targetValue = if (selected) AstraLime else Color.Transparent,
        animationSpec = spec,
        label = "mapStyleBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color(0xFF121411) else Color.White.copy(alpha = 0.85f),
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

private fun parseRoutePoints(encoded: String): List<GpsCoordinatePoint> {
    if (encoded.isBlank()) return emptyList()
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
