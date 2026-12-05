package com.meyastra.astrafit.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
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
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .testTag("map_screen_column")
    ) {
        // Real Street Map Container + Floating Overlays (No fake demo curves)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    width = 1.5.dp,
                    color = if (isDark) Color(0xFF2B3228) else Color(0xFFD5DCD0),
                    shape = RoundedCornerShape(28.dp)
                )
                .testTag("real_leaflet_map_container")
        ) {
            RealInteractiveLeafletMapView(
                points = activePoints,
                currentLat = liveSession.lastKnownLat,
                currentLng = liveSession.lastKnownLng,
                modifier = Modifier.fillMaxSize()
            )

            // Top Live GPS Pill Badge & Recenter Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF141712).copy(alpha = 0.88f),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                                        AstraLime
                                    } else {
                                        Color(0xFF9BA294)
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                                "((•)) LIVE GPS TRACK • ${liveSession.activityType.uppercase()}"
                            } else if (activePoints.isNotEmpty()) {
                                "RECORDED GPS TRACK (${activePoints.size} PTS)"
                            } else {
                                liveSession.locationStatusMessage
                            },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF141712).copy(alpha = 0.88f),
                    shadowElevation = 6.dp
                ) {
                    IconButton(
                        onClick = {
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
                            .size(42.dp)
                            .testTag("recenter_gps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Center on my real GPS location",
                            tint = AstraLime,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Bottom Sheet Card overlay inside Map matching Photo 4 ("((•)) LIVE • Athlete is on a run/walk")
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF161914).copy(alpha = 0.96f) else Color.White.copy(alpha = 0.96f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .testTag("live_map_telemetry_sheet")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Sheet handle pill
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(secondary.copy(alpha = 0.4f))
                            .align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) Color(0xFF252B21) else Color(0xFFE9F2DF),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsRun,
                                    contentDescription = null,
                                    tint = if (isDark) AstraLime else Color(0xFF2E5710),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (liveSession.trackerState == ActiveTrackerState.RUNNING) {
                                        "((•)) LIVE"
                                    } else {
                                        "GPS TELEMETRY"
                                    },
                                    color = if (isDark) AstraLime else Color(0xFF3E7017),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (hasLocationPermission) "GPS READY" else "NO GPS PERM",
                                        color = secondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.BatteryChargingFull,
                                        contentDescription = null,
                                        tint = secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Text(
                                text = when (liveSession.trackerState) {
                                    ActiveTrackerState.RUNNING -> "Active on a ${liveSession.activityType} track."
                                    ActiveTrackerState.PAUSED -> "${liveSession.activityType} session paused."
                                    ActiveTrackerState.IDLE -> {
                                        if (activePoints.isNotEmpty()) {
                                            "Showing last recorded GPS track."
                                        } else {
                                            "Ready to record real GPS route."
                                        }
                                    }
                                },
                                color = text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "⏱ ${liveSession.formattedDuration}",
                                    color = secondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = String.format(Locale.US, "📍 %.2f km • %s", liveSession.distanceKm, liveSession.formattedPace),
                                    color = text,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        when (liveSession.trackerState) {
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
                                        containerColor = if (isDark) AstraLime else Color(0xFF141414),
                                        contentColor = if (isDark) Color.Black else Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("map_start_gps_button")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Start Real GPS Track", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }

                            ActiveTrackerState.RUNNING -> {
                                OutlinedButton(
                                    onClick = onPauseGps,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("map_pause_gps_button")
                                ) {
                                    Icon(Icons.Default.Pause, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Pause", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Button(
                                    onClick = onFinishGps,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AstraLime,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("map_finish_gps_button")
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Finish & Save", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }

                            ActiveTrackerState.PAUSED -> {
                                OutlinedButton(
                                    onClick = { onResumeGps(hasLocationPermission) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Resume", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Button(
                                    onClick = onFinishGps,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AstraLime,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save Track", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("launch_google_maps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Open Google Maps App",
                                tint = if (isDark) AstraLime else Color(0xFF141414),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun RealInteractiveLeafletMapView(
    points: List<GpsCoordinatePoint>,
    currentLat: Double?,
    currentLng: Double?,
    modifier: Modifier = Modifier
) {
    val jsPointsJson = remember(points, currentLat, currentLng) {
        val list = if (points.isNotEmpty()) {
            points
        } else if (currentLat != null && currentLng != null) {
            listOf(GpsCoordinatePoint(currentLat, currentLng))
        } else {
            emptyList()
        }
        list.joinToString(prefix = "[", postfix = "]") { pt ->
            String.format(Locale.US, "[%.6f,%.6f]", pt.latitude, pt.longitude)
        }
    }

    val initialLat = points.lastOrNull()?.latitude ?: currentLat ?: 37.7749
    val initialLng = points.lastOrNull()?.longitude ?: currentLng ?: -122.4194

    val mapHtml = remember {
        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>
                html, body, #map {
                    margin: 0;
                    padding: 0;
                    width: 100%;
                    height: 100%;
                    background: #d8ead3;
                    font-family: sans-serif;
                }
                .leaflet-control-attribution {
                    font-size: 9px !important;
                    opacity: 0.7;
                }
                .athlete-marker {
                    width: 22px;
                    height: 22px;
                    border-radius: 50%;
                    background: #141414;
                    border: 3px solid #B7F36B;
                    box-shadow: 0 2px 8px rgba(0,0,0,0.45);
                }
                .start-marker {
                    width: 14px;
                    height: 14px;
                    border-radius: 50%;
                    background: #FFFFFF;
                    border: 3px solid #141414;
                }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map = L.map('map', {
                    zoomControl: false,
                    attributionControl: true
                }).setView([$initialLat, $initialLng], 15);

                L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                    maxZoom: 19,
                    attribution: '© OpenStreetMap'
                }).addTo(map);

                var solidLine = L.polyline([], {
                    color: '#141414',
                    weight: 6,
                    opacity: 0.25
                }).addTo(map);

                var dashedTrack = L.polyline([], {
                    color: '#141414',
                    weight: 3.5,
                    dashArray: '8, 8',
                    lineCap: 'round'
                }).addTo(map);

                var startMarker = null;
                var currentMarker = null;

                var startIcon = L.divIcon({
                    className: 'start-marker',
                    iconSize: [14, 14],
                    iconAnchor: [7, 7]
                });

                var athleteIcon = L.divIcon({
                    className: 'athlete-marker',
                    iconSize: [22, 22],
                    iconAnchor: [11, 11]
                });

                function updateAstraFitTrack(coordsArray) {
                    if (!coordsArray || coordsArray.length === 0) return;

                    solidLine.setLatLngs(coordsArray);
                    dashedTrack.setLatLngs(coordsArray);

                    var firstPt = coordsArray[0];
                    var lastPt = coordsArray[coordsArray.length - 1];

                    if (!startMarker) {
                        startMarker = L.marker(firstPt, { icon: startIcon }).addTo(map);
                    } else {
                        startMarker.setLatLng(firstPt);
                    }

                    if (!currentMarker) {
                        currentMarker = L.marker(lastPt, { icon: athleteIcon }).addTo(map);
                    } else {
                        currentMarker.setLatLng(lastPt);
                    }

                    if (coordsArray.length > 1) {
                        map.fitBounds(dashedTrack.getBounds(), { padding: [45, 45], maxZoom: 17 });
                    } else {
                        map.setView(lastPt, 16);
                    }
                }
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.evaluateJavascript("updateAstraFitTrack($jsPointsJson);", null)
                    }
                }
                loadDataWithBaseURL(
                    "https://openstreetmap.org",
                    mapHtml,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        update = { webView ->
            webView.evaluateJavascript("if (typeof updateAstraFitTrack === 'function') { updateAstraFitTrack($jsPointsJson); }", null)
        }
    )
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
