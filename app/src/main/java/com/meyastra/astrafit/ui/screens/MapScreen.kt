package com.meyastra.astrafit.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import java.util.Locale

@Composable
fun MapScreen(
    card: Color,
    text: Color,
    secondary: Color,
    liveSession: LiveGpsSessionState,
    recentWorkouts: List<WorkoutSession>,
    onStartGps: (Boolean) -> Unit,
    onFinishGps: () -> Unit
) {
    val context = LocalContext.current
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
        onStartGps(granted)
    }

    val latestSavedRoutePoints = remember(recentWorkouts) {
        val routeStr = recentWorkouts.firstOrNull { it.routeSummary.isNotBlank() }?.routeSummary.orEmpty()
        parseRoutePoints(routeStr)
    }

    val activePoints = if (liveSession.routePoints.isNotEmpty()) {
        liveSession.routePoints
    } else {
        latestSavedRoutePoints
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("map_screen_column")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Your Activity Map",
                    color = text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Live GPS Telemetry & Google Maps Route Canvas",
                    color = secondary,
                    fontSize = 13.sp
                )
            }

            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = "Activity Map",
                tint = AstraLime,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive GPS Route Vector Canvas
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .testTag("gps_route_canvas_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = card)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                GpsRouteVectorCanvas(
                    points = activePoints,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    color = Color.Black.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = AstraLime,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = liveSession.locationStatusMessage,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("DISTANCE", color = Color(0xFF9BA294), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = String.format(Locale.US, "%.2f KM", liveSession.distanceKm),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Column {
                            Text("SPEED", color = Color(0xFF9BA294), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = String.format(Locale.US, "%.1f km/h", liveSession.currentSpeedKmh),
                                color = AstraLime,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Column {
                            Text("DURATION", color = Color(0xFF9BA294), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = liveSession.formattedDuration,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (liveSession.trackerState == ActiveTrackerState.IDLE) {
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
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("map_start_gps_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start GPS Run", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onFinishGps,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AstraLime,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("map_finish_gps_button")
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Finish & Save Route", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = {
                    val lastPoint = activePoints.lastOrNull()
                    val uri = if (lastPoint != null) {
                        Uri.parse("geo:${lastPoint.latitude},${lastPoint.longitude}?q=${lastPoint.latitude},${lastPoint.longitude}(AstraFit+GPS+Point)")
                    } else {
                        Uri.parse("geo:0,0?q=running+trails+near+me")
                    }
                    val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                    try {
                        context.startActivity(mapIntent)
                    } catch (_: Exception) {
                        val browserIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/maps/search/?api=1&query=running+trails")
                        )
                        context.startActivity(browserIntent)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("launch_google_maps_button")
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AstraLime)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Google Maps", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = card)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "GPS & Google Maps Status",
                    color = text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (hasLocationPermission) {
                        "High-accuracy FusedLocationProviderClient GPS is authorized. Start any outdoor activity to plot live coordinates or open external Google Maps navigation."
                    } else {
                        "Location permission is not yet granted. Tap 'Start GPS Run' to authorize real-time GPS route tracking."
                    },
                    color = secondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun GpsRouteVectorCanvas(
    points: List<GpsCoordinatePoint>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF151A13))
    ) {
        val w = size.width
        val h = size.height

        // Subtle topographic telemetry grid lines
        val gridCols = 8
        val gridRows = 6
        val gridColor = Color(0xFF283223)
        for (c in 1 until gridCols) {
            val x = (w / gridCols) * c
            drawLine(
                color = gridColor,
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1.dp.toPx()
            )
        }
        for (r in 1 until gridRows) {
            val y = (h / gridRows) * r
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (points.size >= 2) {
            val minLat = points.minOf { it.latitude }
            val maxLat = points.maxOf { it.latitude }
            val minLng = points.minOf { it.longitude }
            val maxLng = points.maxOf { it.longitude }

            val latSpan = (maxLat - minLat).coerceAtLeast(0.0005)
            val lngSpan = (maxLng - minLng).coerceAtLeast(0.0005)
            val padX = w * 0.15f
            val padY = h * 0.22f
            val drawW = (w - padX * 2).coerceAtLeast(10f)
            val drawH = (h - padY * 2).coerceAtLeast(10f)

            val mappedOffsets = points.map { pt ->
                val nx = ((pt.longitude - minLng) / lngSpan).toFloat()
                val ny = 1f - ((pt.latitude - minLat) / latSpan).toFloat()
                Offset(padX + nx * drawW, padY + ny * drawH)
            }

            val path = Path().apply {
                moveTo(mappedOffsets.first().x, mappedOffsets.first().y)
                for (i in 1 until mappedOffsets.size) {
                    lineTo(mappedOffsets[i].x, mappedOffsets[i].y)
                }
            }

            drawPath(
                path = path,
                color = AstraLime.copy(alpha = 0.28f),
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                color = AstraLime,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = mappedOffsets.first()
            )
            drawCircle(
                color = AstraLime,
                radius = 8.dp.toPx(),
                center = mappedOffsets.last()
            )
        } else {
            // Default stylized preview route curve when waiting for GPS movement
            val demoPath = Path().apply {
                moveTo(w * 0.18f, h * 0.65f)
                cubicTo(
                    w * 0.35f, h * 0.25f,
                    w * 0.62f, h * 0.78f,
                    w * 0.82f, h * 0.32f
                )
            }
            drawPath(
                path = demoPath,
                color = AstraLime.copy(alpha = 0.22f),
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = demoPath,
                color = AstraLime,
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = Offset(w * 0.18f, h * 0.65f)
            )
            drawCircle(
                color = AstraLime,
                radius = 7.dp.toPx(),
                center = Offset(w * 0.82f, h * 0.32f)
            )
        }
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
