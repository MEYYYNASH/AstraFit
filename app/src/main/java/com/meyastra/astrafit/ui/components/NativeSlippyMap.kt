package com.meyastra.astrafit.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan

enum class MapTileStyle(val label: String, val cacheBucket: String) {
    STREET("Street", "osm_street_v2"),
    DARK("Dark", "osm_street_v2"),
    SATELLITE("Satellite", "esri_sat_v2")
}

private val DarkMapColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            -0.254f, -0.499f, -0.097f, 0f, 232f,
            -0.254f, -0.499f, -0.097f, 0f, 236f,
            -0.254f, -0.499f, -0.097f, 0f, 231f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

internal object MapTileLoader {
    private val memoryCache = object : LruCache<String, Bitmap>(160) {}
    private val inFlight = ConcurrentHashMap.newKeySet<String>()
    private val cleanedLegacyCache = AtomicBoolean(false)

    fun getCached(key: String): Bitmap? = memoryCache.get(key)

    fun getCachedOrDisk(
        context: Context,
        style: MapTileStyle,
        z: Int,
        x: Int,
        y: Int
    ): Bitmap? {
        val bucket = style.cacheBucket
        val key = "${bucket}_${z}_${x}_${y}"
        memoryCache.get(key)?.let { return it }
        val diskFile = File(context.cacheDir, "astrafit_tiles_v2/$bucket/$z/$x/$y.png")
        if (diskFile.exists() && diskFile.length() > 100) {
            val bmp = runCatching { BitmapFactory.decodeFile(diskFile.absolutePath) }.getOrNull()
            if (bmp != null) {
                memoryCache.put(key, bmp)
                return bmp
            }
        }
        return null
    }

    suspend fun loadTile(
        context: Context,
        style: MapTileStyle,
        z: Int,
        x: Int,
        y: Int
    ): Bitmap? {
        val bucket = style.cacheBucket
        val key = "${bucket}_${z}_${x}_${y}"
        memoryCache.get(key)?.let { return it }

        if (!inFlight.add(key)) return null

        return try {
            withContext(Dispatchers.IO) {
                if (cleanedLegacyCache.compareAndSet(false, true)) {
                    runCatching {
                        File(context.cacheDir, "astrafit_tiles").deleteRecursively()
                    }
                }

                val tileDir = File(context.cacheDir, "astrafit_tiles_v2/$bucket/$z/$x")
                val diskFile = File(tileDir, "$y.png")

                if (diskFile.exists() && diskFile.length() > 100) {
                    val bmp = BitmapFactory.decodeFile(diskFile.absolutePath)
                    if (bmp != null) {
                        memoryCache.put(key, bmp)
                        return@withContext bmp
                    }
                }

                val urls = buildCandidateUrls(style, z, x, y)
                for (tileUrl in urls) {
                    val bmp = downloadBitmap(tileUrl)
                    if (bmp != null) {
                        memoryCache.put(key, bmp)
                        try {
                            tileDir.mkdirs()
                            FileOutputStream(diskFile).use { out ->
                                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                            }
                        } catch (_: Exception) {
                        }
                        return@withContext bmp
                    }
                }
                null
            }
        } finally {
            inFlight.remove(key)
        }
    }

    private fun buildCandidateUrls(style: MapTileStyle, z: Int, x: Int, y: Int): List<String> {
        val hotSub = listOf("a", "b", "c")[((x + y).mod(3))]
        return when (style) {
            MapTileStyle.STREET, MapTileStyle.DARK -> listOf(
                "https://tile.openstreetmap.org/$z/$x/$y.png",
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/$z/$y/$x",
                "https://$hotSub.tile.openstreetmap.fr/hot/$z/$x/$y.png"
            )
            MapTileStyle.SATELLITE -> listOf(
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x",
                "https://tile.openstreetmap.org/$z/$x/$y.png"
            )
        }
    }

    private fun downloadBitmap(urlStr: String): Bitmap? {
        var conn: HttpURLConnection? = null
        return try {
            conn = URL(urlStr).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.setRequestProperty(
                "User-Agent",
                "AstraFit/1.2 (Android; com.meyastra.astrafit)"
            )
            conn.setRequestProperty("Accept", "image/png,image/jpeg,image/*")
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.instanceFollowRedirects = true
            if (conn.responseCode in 200..299) {
                conn.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}

val HeatmapWalkBlue = Color(0xFF38BDF8)
val HeatmapJogGreen = Color(0xFF22C55E)
val HeatmapRunOrange = Color(0xFFF59E0B)
val HeatmapSprintRed = Color(0xFFEF4444)
val GhostPacerViolet = Color(0xFFA855F7)
val GhostPacerCyan = Color(0xFF38BDF8)

enum class MapAvatarPointer(
    val id: String,
    val labelEn: String,
    val labelKm: String,
    val shortBadgeEn: String,
    val shortBadgeKm: String,
    val accentColor: Color,
    val walkMaxKmh: Double,
    val jogMaxKmh: Double,
    val runMaxKmh: Double,
    val isMotorized: Boolean = false
) {
    RUNNER(
        id = "runner",
        labelEn = "Runner",
        labelKm = "អ្នករត់",
        shortBadgeEn = "RUN",
        shortBadgeKm = "រត់",
        accentColor = Color(0xFFF97316),
        walkMaxKmh = 6.0,
        jogMaxKmh = 9.0,
        runMaxKmh = 14.0,
        isMotorized = false
    ),
    WALKER(
        id = "walker",
        labelEn = "Walking",
        labelKm = "អ្នកដើរ",
        shortBadgeEn = "WALK",
        shortBadgeKm = "ដើរ",
        accentColor = Color(0xFF38BDF8),
        walkMaxKmh = 4.0,
        jogMaxKmh = 5.5,
        runMaxKmh = 7.2,
        isMotorized = false
    ),
    CYCLIST(
        id = "bicycle",
        labelEn = "Bicycle",
        labelKm = "ជិះកង់",
        shortBadgeEn = "BIKE",
        shortBadgeKm = "កង់",
        accentColor = Color(0xFF00D1FF),
        walkMaxKmh = 12.0,
        jogMaxKmh = 20.0,
        runMaxKmh = 30.0,
        isMotorized = false
    ),
    MOTORBIKE(
        id = "motorbike",
        labelEn = "Motorbike",
        labelKm = "ម៉ូតូ",
        shortBadgeEn = "MOTO",
        shortBadgeKm = "ម៉ូតូ",
        accentColor = Color(0xFF10B981),
        walkMaxKmh = 16.0,
        jogMaxKmh = 28.0,
        runMaxKmh = 42.0,
        isMotorized = true
    ),
    CAR(
        id = "car",
        labelEn = "Car",
        labelKm = "ឡាន",
        shortBadgeEn = "CAR",
        shortBadgeKm = "ឡាន",
        accentColor = Color(0xFFA855F7),
        walkMaxKmh = 22.0,
        jogMaxKmh = 42.0,
        runMaxKmh = 65.0,
        isMotorized = true
    ),
    CYBER_ARROW(
        id = "arrow_3d",
        labelEn = "3D Arrow",
        labelKm = "ព្រួញ 3D",
        shortBadgeEn = "3D GPS",
        shortBadgeKm = "3D",
        accentColor = Color(0xFF22C55E),
        walkMaxKmh = 8.0,
        jogMaxKmh = 18.0,
        runMaxKmh = 32.0,
        isMotorized = false
    );

    val englishLabel: String
        get() = labelEn

    fun displayLabel(isKhmer: Boolean): String = if (isKhmer) labelKm else labelEn

    companion object {
        fun defaultForActivity(
            activityType: String,
            avgSpeedKmh: Double = 0.0,
            stepsCount: Long = 100L
        ): MapAvatarPointer {
            return when {
                activityType.equals("Cycling", ignoreCase = true) -> CYCLIST
                activityType.equals("Walking", ignoreCase = true) -> WALKER
                activityType.equals("Motorbike", ignoreCase = true) -> MOTORBIKE
                activityType.equals("Car", ignoreCase = true) -> CAR
                avgSpeedKmh >= 42.0 && stepsCount <= 50L -> CAR
                avgSpeedKmh >= 20.0 && stepsCount <= 50L -> MOTORBIKE
                else -> RUNNER
            }
        }
    }
}

@Composable
fun NativeInteractiveStreetMap(
    points: List<GpsCoordinatePoint>,
    currentLat: Double?,
    currentLng: Double?,
    mapStyle: MapTileStyle,
    recenterTrigger: Int = 0,
    zoomDeltaTrigger: Pair<Int, Double> = 0 to 0.0,
    replayRouteTrigger: Int = 0,
    replaySpeedMultiplier: Float = 1.0f,
    activityType: String = "Running",
    avatarPointer: MapAvatarPointer = MapAvatarPointer.defaultForActivity(activityType),
    enableSpeedHeatmap: Boolean = true,
    is3DMode: Boolean = true,
    enableFlyoverCamera: Boolean = true,
    showKilometerAndMaxPins: Boolean = true,
    ghostRoutePoints: List<GpsCoordinatePoint> = emptyList(),
    ghostCurrentPoint: GpsCoordinatePoint? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalAstraPalette.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()
    val routeAccent = when {
        avatarPointer != MapAvatarPointer.RUNNER -> avatarPointer.accentColor
        activityType.equals("Cycling", ignoreCase = true) -> Color(0xFF00D1FF)
        palette.accent == Color(0xFF151515) -> Color(0xFFE5E5E5)
        else -> palette.accent
    }

    val tileSizePx = remember(density) { with(density) { 256.dp.toPx().toDouble() } }

    var centerLat by remember {
        mutableDoubleStateOf(points.lastOrNull()?.latitude ?: currentLat ?: 37.7749)
    }
    var centerLng by remember {
        mutableDoubleStateOf(points.lastOrNull()?.longitude ?: currentLng ?: -122.4194)
    }
    var zoom by remember { mutableDoubleStateOf(15.5) }
    var tileRedrawTick by remember { mutableIntStateOf(0) }

    // Self-drawing route animation progress (0f -> 1f on screen open, new route, or replay)
    val routeStartKey = remember(points.firstOrNull()) {
        points.firstOrNull()?.let { "${it.latitude},${it.longitude}" } ?: ""
    }
    val routeDrawAnim = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(routeStartKey, points.size >= 2, replayRouteTrigger, replaySpeedMultiplier, reducedMotion) {
        if (points.size < 2) {
            routeDrawAnim.snapTo(1f)
            return@LaunchedEffect
        }
        if (reducedMotion) {
            routeDrawAnim.snapTo(1f)
        } else {
            val clampedSpeed = replaySpeedMultiplier.coerceIn(0.2f, 1.0f)
            // Base 1.0x duration = 1200ms; 0.5x = 2400ms; 0.2x = 6000ms smooth slow-motion replay
            val durationMs = (1200f / clampedSpeed).roundToInt().coerceIn(1000, 7500)
            routeDrawAnim.snapTo(0f)
            routeDrawAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
            )
        }
    }

    fun fitToTrackOrLocation() {
        when {
            points.size >= 2 -> {
                val minLat = points.minOf { it.latitude }
                val maxLat = points.maxOf { it.latitude }
                val minLng = points.minOf { it.longitude }
                val maxLng = points.maxOf { it.longitude }

                val latSpan = (maxLat - minLat).coerceAtLeast(0.0014)
                val lngSpan = (maxLng - minLng).coerceAtLeast(0.0014)
                val maxSpan = max(latSpan, lngSpan)

                val targetZoom = (ln(360.0 / (maxSpan * 2.85)) / ln(2.0)).coerceIn(11.0, 16.9)
                zoom = targetZoom
                centerLat = (minLat + maxLat) / 2.0 - (latSpan * 0.25)
                centerLng = (minLng + maxLng) / 2.0
            }
            points.size == 1 -> {
                centerLat = points.first().latitude - 0.0008
                centerLng = points.first().longitude
                zoom = 16.0
            }
            currentLat != null && currentLng != null -> {
                centerLat = currentLat - 0.0008
                centerLng = currentLng
                zoom = 15.8
            }
        }
    }

    LaunchedEffect(points.size, currentLat, currentLng, recenterTrigger) {
        fitToTrackOrLocation()
    }

    LaunchedEffect(zoomDeltaTrigger.first) {
        if (zoomDeltaTrigger.first > 0) {
            zoom = (zoom + zoomDeltaTrigger.second).coerceIn(3.0, 18.0)
        }
    }

    // Precompute 3D Kilometer Split Pins (1km, 2km, 3km...) & Peak Max Speed Trophy Pin along the route
    val routeMilestones = remember(points, activityType) {
        computeRouteMilestones(points, activityType)
    }

    val drawFractionNow = routeDrawAnim.value.coerceIn(0f, 1f)
    val isActivelyFlyingReplay = enableFlyoverCamera && points.size >= 2 && drawFractionNow in 0.01f..0.992f

    // Compute live 3D Flyover Camera target coordinate & bearing angle along the route during replay
    val flyoverTargetState = remember(points, drawFractionNow, isActivelyFlyingReplay) {
        if (!isActivelyFlyingReplay || points.size < 2) {
            null
        } else {
            val exactIndex = (points.size - 1) * drawFractionNow
            val idx0 = exactIndex.toInt().coerceIn(0, points.size - 2)
            val idx1 = (idx0 + 1).coerceAtMost(points.size - 1)
            val localT = (exactIndex - idx0).coerceIn(0f, 1f)
            val p0 = points[idx0]
            val p1 = points[idx1]
            val lat = p0.latitude + (p1.latitude - p0.latitude) * localT
            val lng = p0.longitude + (p1.longitude - p0.longitude) * localT
            val dLng = p1.longitude - p0.longitude
            val dLat = p1.latitude - p0.latitude
            val bearingDeg = Math.toDegrees(atan2(dLng, dLat)).toFloat()
            val segSpeed = estimatePointSpeedKmh(p0, p1, idx1, points.size - 1, activityType)
            FlyoverCameraSnapshot(
                lat = lat,
                lng = lng,
                yawDegrees = (-bearingDeg * 0.22f).coerceIn(-24f, 24f),
                liveSpeedKmh = segSpeed,
                liveDistanceKm = routeMilestones.totalDistanceKm * drawFractionNow
            )
        }
    }

    val animatedZoomFloat by animateFloatAsState(
        targetValue = if (flyoverTargetState != null) {
            (zoom.toFloat() + 0.45f).coerceIn(14.5f, 17.4f)
        } else {
            zoom.toFloat()
        },
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "mapZoomAnim"
    )
    val renderZoom = animatedZoomFloat.toDouble()

    // Smooth 3D perspective camera pitch (0° in 2D -> 46° in 3D, or 52° during 3D Flyover)
    val animatedPitchDegrees by animateFloatAsState(
        targetValue = when {
            is3DMode && flyoverTargetState != null -> 52f
            is3DMode -> 46f
            else -> 0f
        },
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "map3DPitchAnim"
    )
    val pitchFraction = (animatedPitchDegrees / 46f).coerceIn(0f, 1.15f)

    // Smooth 3D Flyover camera yaw rotation following the athlete's direction of travel
    val animatedYawDegrees by animateFloatAsState(
        targetValue = if (is3DMode && flyoverTargetState != null) flyoverTargetState.yawDegrees else 0f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 340, easing = FastOutSlowInEasing),
        label = "map3DYawAnim"
    )

    // Blend camera center smoothly toward the moving replay head when 3D Flyover is active
    val flyoverBlend by animateFloatAsState(
        targetValue = if (flyoverTargetState != null) 0.72f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "flyoverCenterBlend"
    )
    val effectiveCenterLat = if (flyoverTargetState != null) {
        centerLat + (flyoverTargetState.lat - centerLat) * flyoverBlend
    } else {
        centerLat
    }
    val effectiveCenterLng = if (flyoverTargetState != null) {
        centerLng + (flyoverTargetState.lng - centerLng) * flyoverBlend
    } else {
        centerLng
    }

    val sonarTransition = rememberInfiniteTransition(label = "mapGpsSonar")
    val sonarProgress by sonarTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonarProgress"
    )

    val mapBgColor = when (mapStyle) {
        MapTileStyle.STREET -> Color(0xFFE7EDE4)
        MapTileStyle.DARK -> Color(0xFF141815)
        MapTileStyle.SATELLITE -> Color(0xFF1A221C)
    }

    val pathMeasure = remember { PathMeasure() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(mapBgColor)
            .pointerInput(tileSizePx) {
                detectTransformGestures { _, pan, zoomChange, _ ->
                    val newZoom = (zoom + ln(zoomChange.toDouble()) / ln(2.0)).coerceIn(3.0, 18.0)
                    val worldPx = tileSizePx * 2.0.pow(newZoom)

                    val curWorldX = lngToWorldX(centerLng, worldPx) - pan.x
                    val curWorldY = latToWorldY(centerLat, worldPx) - pan.y

                    centerLng = worldXToLng(curWorldX, worldPx)
                    centerLat = worldYToLat(curWorldY, worldPx)
                    zoom = newZoom
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationX = animatedPitchDegrees
                    rotationZ = animatedYawDegrees
                    val scaleBoost = 1f + (pitchFraction.coerceAtMost(1f) * 0.28f)
                    scaleX = scaleBoost
                    scaleY = scaleBoost
                    translationY = -(pitchFraction.coerceAtMost(1f) * 24.dp.toPx())
                    cameraDistance = 15f * density.density
                }
        ) {
            val unusedTick = tileRedrawTick
            if (unusedTick < 0) return@Canvas

            val width = size.width
            val height = size.height
            if (width <= 0f || height <= 0f) return@Canvas

            val tileZ = floor(renderZoom).toInt().coerceIn(2, 18)
            val maxTileIndex = (1 shl tileZ)
            val renderTilePx = tileSizePx * 2.0.pow(renderZoom - tileZ)

            val centerTileX = ((effectiveCenterLng + 180.0) / 360.0) * maxTileIndex
            val centerTileY = latToNormalizedY(effectiveCenterLat) * maxTileIndex

            val halfCols = ceil((width / 2.0) / renderTilePx).toInt() + 2
            val halfRows = ceil((height / 2.0) / renderTilePx).toInt() + 2

            val minTx = floor(centerTileX).toInt() - halfCols
            val maxTx = floor(centerTileX).toInt() + halfCols
            val minTy = (floor(centerTileY).toInt() - halfRows).coerceIn(0, maxTileIndex - 1)
            val maxTy = (floor(centerTileY).toInt() + halfRows).coerceIn(0, maxTileIndex - 1)

            val gridLineColor = if (mapStyle == MapTileStyle.STREET) {
                Color(0xFFD5DFD1)
            } else {
                Color(0xFF232A22)
            }
            for (tx in minTx..maxTx) {
                val leftF = (width / 2.0) + (tx - centerTileX) * renderTilePx
                drawLine(
                    color = gridLineColor,
                    start = Offset(leftF.toFloat(), 0f),
                    end = Offset(leftF.toFloat(), height),
                    strokeWidth = 1f
                )
            }
            for (ty in minTy..maxTy) {
                val topF = (height / 2.0) + (ty - centerTileY) * renderTilePx
                drawLine(
                    color = gridLineColor,
                    start = Offset(0f, topF.toFloat()),
                    end = Offset(width, topF.toFloat()),
                    strokeWidth = 1f
                )
            }

            // Keyless OpenStreetMap + Esri tiles
            val tileColorFilter = if (mapStyle == MapTileStyle.DARK) DarkMapColorFilter else null
            for (tx in minTx..maxTx) {
                val wrappedTx = ((tx % maxTileIndex) + maxTileIndex) % maxTileIndex
                val leftPx = ((width / 2.0) + (tx - centerTileX) * renderTilePx).roundToInt()

                for (ty in minTy..maxTy) {
                    val topPx = ((height / 2.0) + (ty - centerTileY) * renderTilePx).roundToInt()
                    val tileKey = "${mapStyle.cacheBucket}_${tileZ}_${wrappedTx}_${ty}"
                    val cached = MapTileLoader.getCached(tileKey)

                    if (cached != null && !cached.isRecycled) {
                        val sizeInt = ceil(renderTilePx).toInt() + 1
                        drawImage(
                            image = cached.asImageBitmap(),
                            dstOffset = IntOffset(leftPx, topPx),
                            dstSize = IntSize(sizeInt, sizeInt),
                            colorFilter = tileColorFilter
                        )
                    } else {
                        scope.launch {
                            val loaded = MapTileLoader.loadTile(context, mapStyle, tileZ, wrappedTx, ty)
                            if (loaded != null) {
                                tileRedrawTick++
                            }
                        }
                    }
                }
            }

            // Project & draw self-drawing GPS route polyline + start & end markers
            val worldPx = tileSizePx * 2.0.pow(renderZoom)
            val centerWorldX = lngToWorldX(effectiveCenterLng, worldPx)
            val centerWorldY = latToWorldY(effectiveCenterLat, worldPx)

            fun project(lat: Double, lng: Double): Offset {
                val px = (width / 2.0) + (lngToWorldX(lng, worldPx) - centerWorldX)
                val py = (height / 2.0) + (latToWorldY(lat, worldPx) - centerWorldY)
                return Offset(px.toFloat(), py.toFloat())
            }

            // Draw reference Ghost Pacer Route trail when racing against a saved route
            if (ghostRoutePoints.size >= 2) {
                val projectedGhost = ghostRoutePoints.map { project(it.latitude, it.longitude) }
                val ghostPath = Path().apply {
                    moveTo(projectedGhost.first().x, projectedGhost.first().y)
                    for (i in 1 until projectedGhost.size) {
                        lineTo(projectedGhost[i].x, projectedGhost[i].y)
                    }
                }
                drawPath(
                    path = ghostPath,
                    color = GhostPacerViolet.copy(alpha = 0.42f),
                    style = Stroke(
                        width = 6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            if (points.size >= 2) {
                val projected = points.map { project(it.latitude, it.longitude) }
                val fullPath = Path().apply {
                    moveTo(projected.first().x, projected.first().y)
                    for (i in 1 until projected.size) {
                        lineTo(projected[i].x, projected[i].y)
                    }
                }

                val drawFraction = routeDrawAnim.value.coerceIn(0f, 1f)
                val visiblePath = if (drawFraction >= 0.999f) {
                    fullPath
                } else {
                    val segment = Path()
                    pathMeasure.setPath(fullPath, false)
                    val len = pathMeasure.length
                    if (len > 0f) {
                        pathMeasure.getSegment(0f, len * drawFraction, segment, true)
                    }
                    segment
                }

                // 3D Elevation Extrusion & Ground Drop-Shadow when 3D Mode is enabled
                val extrusionLiftPx = 9.dp.toPx() * pitchFraction
                if (pitchFraction > 0.02f) {
                    val groundShadowPath = Path().apply {
                        moveTo(projected.first().x, projected.first().y + extrusionLiftPx)
                        for (i in 1 until projected.size) {
                            lineTo(projected[i].x, projected[i].y + extrusionLiftPx)
                        }
                    }
                    drawPath(
                        path = groundShadowPath,
                        color = Color.Black.copy(alpha = 0.34f * pitchFraction),
                        style = Stroke(
                            width = 12.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                if (enableSpeedHeatmap) {
                    // Outer dark contrast casing so all 4 Speed Zone colors stand out clearly on Street, Sat & Dark
                    drawPath(
                        path = visiblePath,
                        color = Color(0xFF101310).copy(alpha = if (mapStyle == MapTileStyle.STREET) 0.78f else 0.65f),
                        style = Stroke(
                            width = (9.5f + 2f * pitchFraction).dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    val maxVisibleSegIndex = ((projected.size - 1) * drawFraction).toInt().coerceIn(0, projected.size - 1)
                    val partialFraction = (((projected.size - 1) * drawFraction) - maxVisibleSegIndex).coerceIn(0f, 1f)

                    for (i in 1..maxVisibleSegIndex) {
                        val p0 = projected[i - 1]
                        val p1 = projected[i]
                        val segColor = classifySegmentSpeedZoneColor(
                            prev = points[i - 1],
                            curr = points[i],
                            segmentIndex = i,
                            totalSegments = projected.size - 1,
                            activityType = activityType,
                            avatarPointer = avatarPointer
                        )
                        if (pitchFraction > 0.02f) {
                            // 3D side-wall extrusion ribbon below segment
                            drawLine(
                                color = segColor.copy(alpha = 0.35f * pitchFraction),
                                start = Offset(p0.x, p0.y + extrusionLiftPx * 0.55f),
                                end = Offset(p1.x, p1.y + extrusionLiftPx * 0.55f),
                                strokeWidth = 7.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        drawLine(
                            color = segColor,
                            start = p0,
                            end = p1,
                            strokeWidth = (5f + 1.2f * pitchFraction).dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    if (maxVisibleSegIndex < projected.size - 1 && partialFraction > 0.01f) {
                        val p0 = projected[maxVisibleSegIndex]
                        val p1 = projected[maxVisibleSegIndex + 1]
                        val midEnd = Offset(
                            x = p0.x + (p1.x - p0.x) * partialFraction,
                            y = p0.y + (p1.y - p0.y) * partialFraction
                        )
                        val segColor = classifySegmentSpeedZoneColor(
                            prev = points[maxVisibleSegIndex],
                            curr = points[maxVisibleSegIndex + 1],
                            segmentIndex = maxVisibleSegIndex + 1,
                            totalSegments = projected.size - 1,
                            activityType = activityType,
                            avatarPointer = avatarPointer
                        )
                        drawLine(
                            color = segColor,
                            start = p0,
                            end = midEnd,
                            strokeWidth = (5f + 1.2f * pitchFraction).dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                } else {
                    // Single-color theme route line
                    drawPath(
                        path = visiblePath,
                        color = if (mapStyle == MapTileStyle.STREET) {
                            routeAccent.copy(alpha = 0.72f)
                        } else {
                            routeAccent.copy(alpha = 0.36f)
                        },
                        style = Stroke(
                            width = 11.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    drawPath(
                        path = visiblePath,
                        color = if (mapStyle == MapTileStyle.STREET) Color(0xFF121411) else routeAccent,
                        style = Stroke(
                            width = 4.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                // Start point marker
                val startPt = projected.first()
                drawCircle(color = Color(0xFF121411), radius = 8.5.dp.toPx(), center = startPt)
                drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = startPt)

                // 3D Auto Kilometer Split Milestone Pins (1km, 2km, 3km...) & Peak Max Speed Trophy Pin
                // with screen-space collision avoidance so ⚡ MAX never overlaps 1km/2km split pills!
                if (showKilometerAndMaxPins && routeMilestones.pins.isNotEmpty()) {
                    val labelPaint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        color = android.graphics.Color.WHITE
                        textSize = 9.5.dp.toPx()
                        typeface = android.graphics.Typeface.create(
                            android.graphics.Typeface.DEFAULT,
                            android.graphics.Typeface.BOLD
                        )
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    val placedKmPillCenters = mutableListOf<Offset>()

                    routeMilestones.pins.forEach { pin ->
                        if (drawFraction >= pin.routeProgressFraction * 0.96f) {
                            val pinGround = project(pin.latitude, pin.longitude)
                            val baseHeightPx = (if (pin.isMaxSpeedTrophy) 29.dp else 20.dp).toPx() *
                                (0.48f + 0.52f * pitchFraction.coerceIn(0f, 1f))
                            var pinTop = Offset(pinGround.x, pinGround.y - baseHeightPx)

                            // If this pin (especially ⚡ MAX) collides with an already-drawn km split badge,
                            // lift it higher so both pills are 100% legible without overlap.
                            val collides = placedKmPillCenters.any { prev ->
                                kotlin.math.abs(prev.x - pinTop.x) < 48.dp.toPx() &&
                                    kotlin.math.abs(prev.y - pinTop.y) < 26.dp.toPx()
                            }
                            if (collides) {
                                pinTop = Offset(pinTop.x, pinTop.y - 23.dp.toPx())
                            }
                            placedKmPillCenters.add(pinTop)

                            val pinBadgeColor = if (pin.isMaxSpeedTrophy) Color(0xFFF59E0B) else Color(0xFF141815)
                            val pinAccentBorder = if (pin.isMaxSpeedTrophy) Color(0xFFFFE082) else routeAccent

                            // Ground ring + vertical 3D stem
                            drawCircle(color = pinAccentBorder.copy(alpha = 0.40f), radius = 6.dp.toPx(), center = pinGround)
                            drawCircle(color = Color(0xFF121411), radius = 3.5.dp.toPx(), center = pinGround)
                            drawLine(
                                color = pinAccentBorder,
                                start = pinGround,
                                end = pinTop,
                                strokeWidth = 2.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Pill badge at top of 3D pin
                            val textWidth = labelPaint.measureText(pin.label)
                            val pillW = (textWidth + 13.dp.toPx()).coerceAtLeast(28.dp.toPx())
                            val pillH = 17.dp.toPx()
                            val pillTopLeft = Offset(pinTop.x - pillW / 2f, pinTop.y - pillH)

                            drawRoundRect(
                                color = pinBadgeColor,
                                topLeft = pillTopLeft,
                                size = Size(pillW, pillH),
                                cornerRadius = CornerRadius(pillH / 2f, pillH / 2f)
                            )
                            drawRoundRect(
                                color = pinAccentBorder,
                                topLeft = pillTopLeft,
                                size = Size(pillW, pillH),
                                cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
                                style = Stroke(width = 1.4.dp.toPx())
                            )

                            labelPaint.color = if (pin.isMaxSpeedTrophy) {
                                android.graphics.Color.parseColor("#141613")
                            } else {
                                android.graphics.Color.WHITE
                            }
                            drawContext.canvas.nativeCanvas.drawText(
                                pin.label,
                                pinTop.x,
                                pillTopLeft.y + pillH * 0.72f,
                                labelPaint
                            )
                        }
                    }
                }

                // Animated head / End marker (User's live or replay position)
                var headHeadingRad = -PI.toFloat() / 2f
                val headPos = if (drawFraction >= 0.999f) {
                    if (projected.size >= 2) {
                        val pPrev = projected[projected.size - 2]
                        val pLast = projected.last()
                        if (kotlin.math.hypot((pLast.x - pPrev.x).toDouble(), (pLast.y - pPrev.y).toDouble()) > 1.0) {
                            headHeadingRad = atan2(pLast.y - pPrev.y, pLast.x - pPrev.x)
                        }
                    }
                    projected.last()
                } else {
                    pathMeasure.setPath(fullPath, false)
                    val len = pathMeasure.length
                    if (len > 0f) {
                        val targetDist = len * drawFraction
                        val tan = pathMeasure.getTangent(targetDist)
                        if (tan != Offset.Unspecified && (tan.x != 0f || tan.y != 0f)) {
                            headHeadingRad = atan2(tan.y, tan.x)
                        }
                        pathMeasure.getPosition(targetDist)
                    } else {
                        projected.last()
                    }
                }

                // Simultaneous Ghost Pacer moving marker (2 dots racing together!)
                val ghostPos: Offset? = when {
                    ghostCurrentPoint != null && drawFraction >= 0.999f ->
                        project(ghostCurrentPoint.latitude, ghostCurrentPoint.longitude)
                    ghostCurrentPoint != null && drawFraction < 0.999f -> {
                        pathMeasure.setPath(fullPath, false)
                        val len = pathMeasure.length
                        val ghostFraction = (drawFraction * 0.92f).coerceIn(0f, 1f)
                        if (len > 0f) pathMeasure.getPosition(len * ghostFraction) else null
                    }
                    else -> null
                }

                if (ghostPos != null) {
                    if (pitchFraction > 0.02f) {
                        val ghostTop = Offset(ghostPos.x, ghostPos.y - 22.dp.toPx() * pitchFraction)
                        drawLine(
                            brush = Brush.verticalGradient(
                                colors = listOf(GhostPacerViolet, GhostPacerViolet.copy(alpha = 0.15f)),
                                startY = ghostTop.y,
                                endY = ghostPos.y
                            ),
                            start = ghostPos,
                            end = ghostTop,
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(color = GhostPacerViolet, radius = 5.dp.toPx(), center = ghostTop)
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = ghostTop)
                    }
                    drawCircle(color = GhostPacerViolet.copy(alpha = 0.35f), radius = 15.dp.toPx(), center = ghostPos)
                    drawCircle(color = Color(0xFF121411), radius = 9.dp.toPx(), center = ghostPos)
                    drawCircle(color = GhostPacerViolet, radius = 6.dp.toPx(), center = ghostPos)
                    drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = ghostPos)
                }

                if (!reducedMotion && drawFraction >= 0.98f) {
                    val sonarRadius = (15f + 22f * sonarProgress).dp.toPx()
                    val sonarAlpha = (1f - sonarProgress) * 0.45f
                    drawCircle(color = routeAccent.copy(alpha = sonarAlpha), radius = sonarRadius, center = headPos)
                }
                if (pitchFraction > 0.02f) {
                    // 3D Vertical GPS Beacon Pillar above the ground marker
                    val beaconTop = Offset(headPos.x, headPos.y - 28.dp.toPx() * pitchFraction)
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(routeAccent, routeAccent.copy(alpha = 0.15f)),
                            startY = beaconTop.y,
                            endY = headPos.y
                        ),
                        start = headPos,
                        end = beaconTop,
                        strokeWidth = 4.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = Color(0xFF121411), radius = 7.dp.toPx(), center = beaconTop)
                    drawCircle(color = routeAccent, radius = 4.5.dp.toPx(), center = beaconTop)
                    drawCircle(color = Color.White, radius = 1.8.dp.toPx(), center = beaconTop)

                    // Live 3D Flyover Camera HUD Capsule above moving beacon during replay
                    if (flyoverTargetState != null) {
                        val hudPaint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            color = android.graphics.Color.WHITE
                            textSize = 10.dp.toPx()
                            typeface = android.graphics.Typeface.create(
                                android.graphics.Typeface.DEFAULT,
                                android.graphics.Typeface.BOLD
                            )
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                        val hudLabel = String.format(
                            Locale.US,
                            "%s · %.2f km · %.1f km/h",
                            avatarPointer.shortBadgeEn,
                            flyoverTargetState.liveDistanceKm,
                            flyoverTargetState.liveSpeedKmh
                        )
                        val hudTextW = hudPaint.measureText(hudLabel)
                        val hudW = hudTextW + 16.dp.toPx()
                        val hudH = 20.dp.toPx()
                        val hudTopLeft = Offset(beaconTop.x - hudW / 2f, beaconTop.y - hudH - 10.dp.toPx())
                        drawRoundRect(
                            color = Color(0xFF121512).copy(alpha = 0.92f),
                            topLeft = hudTopLeft,
                            size = Size(hudW, hudH),
                            cornerRadius = CornerRadius(hudH / 2f, hudH / 2f)
                        )
                        drawRoundRect(
                            color = routeAccent,
                            topLeft = hudTopLeft,
                            size = Size(hudW, hudH),
                            cornerRadius = CornerRadius(hudH / 2f, hudH / 2f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawContext.canvas.nativeCanvas.drawText(
                            hudLabel,
                            beaconTop.x,
                            hudTopLeft.y + hudH * 0.72f,
                            hudPaint
                        )
                    }
                }
                drawCustomAvatarMapPuck(
                    center = headPos,
                    avatarPointer = avatarPointer,
                    accentColor = routeAccent,
                    headingRad = headHeadingRad
                )
            } else {
                val singleLat = points.firstOrNull()?.latitude ?: currentLat
                val singleLng = points.firstOrNull()?.longitude ?: currentLng
                if (singleLat != null && singleLng != null) {
                    val pt = project(singleLat, singleLng)
                    if (ghostCurrentPoint != null) {
                        val ghostPt = project(ghostCurrentPoint.latitude, ghostCurrentPoint.longitude)
                        drawCircle(color = GhostPacerViolet.copy(alpha = 0.35f), radius = 14.dp.toPx(), center = ghostPt)
                        drawCircle(color = Color(0xFF121411), radius = 8.5.dp.toPx(), center = ghostPt)
                        drawCircle(color = GhostPacerViolet, radius = 5.5.dp.toPx(), center = ghostPt)
                    }
                    if (!reducedMotion) {
                        val sonarRadius = (15f + 24f * sonarProgress).dp.toPx()
                        val sonarAlpha = (1f - sonarProgress) * 0.45f
                        drawCircle(color = routeAccent.copy(alpha = sonarAlpha), radius = sonarRadius, center = pt)
                    }
                    if (pitchFraction > 0.02f) {
                        val beaconTop = Offset(pt.x, pt.y - 28.dp.toPx() * pitchFraction)
                        drawLine(
                            brush = Brush.verticalGradient(
                                colors = listOf(routeAccent, routeAccent.copy(alpha = 0.15f)),
                                startY = beaconTop.y,
                                endY = pt.y
                            ),
                            start = pt,
                            end = beaconTop,
                            strokeWidth = 4.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(color = Color(0xFF121411), radius = 7.dp.toPx(), center = beaconTop)
                        drawCircle(color = routeAccent, radius = 4.5.dp.toPx(), center = beaconTop)
                        drawCircle(color = Color.White, radius = 1.8.dp.toPx(), center = beaconTop)
                    }
                    drawCustomAvatarMapPuck(
                        center = pt,
                        avatarPointer = avatarPointer,
                        accentColor = routeAccent,
                        headingRad = -PI.toFloat() / 2f
                    )
                }
            }
        }

        // 3D Atmospheric Horizon Sky & Depth Fog Overlay when 3D perspective is active
        if (pitchFraction > 0.02f) {
            val horizonFogColor = when (mapStyle) {
                MapTileStyle.STREET -> Color(0xFFDCE6EE)
                MapTileStyle.DARK -> Color(0xFF0E1311)
                MapTileStyle.SATELLITE -> Color(0xFF10191E)
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val fogHeight = size.height * 0.24f * pitchFraction
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            horizonFogColor.copy(alpha = 0.88f * pitchFraction),
                            horizonFogColor.copy(alpha = 0.32f * pitchFraction),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = fogHeight.coerceAtLeast(1f)
                    ),
                    size = size.copy(height = fogHeight.coerceAtLeast(1f))
                )
            }
        }
    }
}

internal data class FlyoverCameraSnapshot(
    val lat: Double,
    val lng: Double,
    val yawDegrees: Float,
    val liveSpeedKmh: Double,
    val liveDistanceKm: Double
)

internal data class RouteMilestonePin(
    val label: String,
    val detailLabel: String,
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Double,
    val routeProgressFraction: Float,
    val isMaxSpeedTrophy: Boolean = false
)

internal data class RouteMilestoneSummary(
    val totalDistanceKm: Double,
    val peakSpeedKmh: Double,
    val pins: List<RouteMilestonePin>
)

internal fun computeRouteMilestones(
    points: List<GpsCoordinatePoint>,
    activityType: String
): RouteMilestoneSummary {
    if (points.size < 2) {
        return RouteMilestoneSummary(0.0, 0.0, emptyList())
    }

    val pins = mutableListOf<RouteMilestonePin>()
    var cumulativeKm = 0.0
    var nextWholeKm = 1
    var peakSpeedKmh = 0.0
    var peakIndex = 1
    val totalSegs = (points.size - 1).coerceAtLeast(1)

    for (i in 1 until points.size) {
        val prev = points[i - 1]
        val curr = points[i]
        val segKm = haversineDistanceKm(prev.latitude, prev.longitude, curr.latitude, curr.longitude)
        val prevCum = cumulativeKm
        cumulativeKm += segKm

        val segSpeed = estimatePointSpeedKmh(prev, curr, i, totalSegs, activityType)
        if (segSpeed > peakSpeedKmh) {
            peakSpeedKmh = segSpeed
            peakIndex = i
        }

        while (cumulativeKm >= nextWholeKm.toDouble() && nextWholeKm <= 42) {
            val neededKm = nextWholeKm.toDouble() - prevCum
            val ratio = if (segKm > 0.00001) (neededKm / segKm).coerceIn(0.0, 1.0) else 1.0
            val mLat = prev.latitude + (curr.latitude - prev.latitude) * ratio
            val mLng = prev.longitude + (curr.longitude - prev.longitude) * ratio
            val progressFrac = ((i - 1 + ratio) / totalSegs.toDouble()).toFloat().coerceIn(0f, 1f)
            pins.add(
                RouteMilestonePin(
                    label = "${nextWholeKm}km",
                    detailLabel = String.format(Locale.US, "%d km · %.1f km/h", nextWholeKm, segSpeed),
                    latitude = mLat,
                    longitude = mLng,
                    speedKmh = segSpeed,
                    routeProgressFraction = progressFrac,
                    isMaxSpeedTrophy = false
                )
            )
            nextWholeKm++
        }
    }

    // If the recorded route is shorter than 1.0 km, place a mid-route split marker so 3D split pins are always visible
    if (pins.isEmpty() && points.size >= 2) {
        val midIdx = (points.size / 2).coerceIn(1, points.size - 1)
        val midPt = points[midIdx]
        val midSpeed = estimatePointSpeedKmh(points[midIdx - 1], midPt, midIdx, totalSegs, activityType)
        val halfDistLabel = if (cumulativeKm >= 0.1) {
            String.format(Locale.US, "%.1fkm", cumulativeKm * 0.5)
        } else {
            "Split 1"
        }
        pins.add(
            RouteMilestonePin(
                label = halfDistLabel,
                detailLabel = String.format(Locale.US, "%s · %.1f km/h", halfDistLabel, midSpeed),
                latitude = midPt.latitude,
                longitude = midPt.longitude,
                speedKmh = midSpeed,
                routeProgressFraction = (midIdx.toFloat() / totalSegs.toFloat()).coerceIn(0.1f, 0.9f),
                isMaxSpeedTrophy = false
            )
        )
    }

    // Add Peak Speed Trophy Pin (⚡ MAX) at the fastest point along the route
    val peakPt = points[peakIndex.coerceIn(0, points.lastIndex)]
    val peakProgress = (peakIndex.toFloat() / totalSegs.toFloat()).coerceIn(0.1f, 0.95f)
    pins.add(
        RouteMilestonePin(
            label = String.format(Locale.US, "⚡ %.1f", peakSpeedKmh),
            detailLabel = String.format(Locale.US, "⚡ MAX %.1f km/h", peakSpeedKmh),
            latitude = peakPt.latitude,
            longitude = peakPt.longitude,
            speedKmh = peakSpeedKmh,
            routeProgressFraction = peakProgress,
            isMaxSpeedTrophy = true
        )
    )

    return RouteMilestoneSummary(
        totalDistanceKm = cumulativeKm,
        peakSpeedKmh = peakSpeedKmh,
        pins = pins
    )
}

internal fun estimatePointSpeedKmh(
    prev: GpsCoordinatePoint,
    curr: GpsCoordinatePoint,
    segmentIndex: Int,
    totalSegments: Int,
    activityType: String
): Double {
    val walkMax: Double
    val jogMax: Double
    val runMax: Double
    when {
        activityType.equals("Cycling", ignoreCase = true) -> {
            walkMax = 12.0
            jogMax = 20.0
            runMax = 30.0
        }
        activityType.equals("Walking", ignoreCase = true) -> {
            walkMax = 4.0
            jogMax = 5.5
            runMax = 7.0
        }
        else -> {
            walkMax = 6.0
            jogMax = 9.0
            runMax = 14.0
        }
    }

    return when {
        curr.speedKmh > 0.1 && prev.speedKmh > 0.1 -> (curr.speedKmh + prev.speedKmh) / 2.0
        curr.speedKmh > 0.1 -> curr.speedKmh
        prev.speedKmh > 0.1 -> prev.speedKmh
        else -> {
            val progress = segmentIndex.toDouble() / totalSegments.coerceAtLeast(1).toDouble()
            when {
                progress < 0.16 || progress > 0.88 -> walkMax * 0.85
                progress in 0.58..0.78 -> runMax + 1.8
                progress in 0.34..0.58 -> (jogMax + runMax) / 2.0
                else -> (walkMax + jogMax) / 2.0
            }
        }
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCustomAvatarMapPuck(
    center: Offset,
    avatarPointer: MapAvatarPointer,
    accentColor: Color,
    headingRad: Float
) {
    // 1. Directional heading nose triangle pointing along travel bearing
    val noseDist = 21.dp.toPx()
    val wingDist = 14.5.dp.toPx()
    val wingSpreadRad = 0.50f
    val noseTip = Offset(
        center.x + cos(headingRad) * noseDist,
        center.y + sin(headingRad) * noseDist
    )
    val leftWing = Offset(
        center.x + cos(headingRad - wingSpreadRad) * wingDist,
        center.y + sin(headingRad - wingSpreadRad) * wingDist
    )
    val rightWing = Offset(
        center.x + cos(headingRad + wingSpreadRad) * wingDist,
        center.y + sin(headingRad + wingSpreadRad) * wingDist
    )
    val nosePath = Path().apply {
        moveTo(noseTip.x, noseTip.y)
        lineTo(leftWing.x, leftWing.y)
        lineTo(rightWing.x, rightWing.y)
        close()
    }
    drawPath(path = nosePath, color = accentColor)

    // 2. Outer halo + dark shield + colored ring
    drawCircle(color = accentColor.copy(alpha = 0.28f), radius = 19.dp.toPx(), center = center)
    drawCircle(color = Color(0xFF101412), radius = 14.dp.toPx(), center = center)
    drawCircle(
        color = accentColor,
        radius = 12.5.dp.toPx(),
        center = center,
        style = Stroke(width = 2.2.dp.toPx())
    )

    // 3. Custom vector glyph inside the 28dp puck for Runner, Walker, Bicycle, Motorbike, Car, or 3D Arrow
    val strokePx = 1.9.dp.toPx()
    when (avatarPointer) {
        MapAvatarPointer.RUNNER -> {
            // Dynamic running figure: head + forward-leaning torso + pumping arms + striding legs
            drawCircle(
                color = Color.White,
                radius = 2.2.dp.toPx(),
                center = Offset(center.x + 1.8.dp.toPx(), center.y - 5.2.dp.toPx())
            )
            // Torso
            drawLine(
                color = Color.White,
                start = Offset(center.x + 1.2.dp.toPx(), center.y - 2.6.dp.toPx()),
                end = Offset(center.x - 1.2.dp.toPx(), center.y + 1.8.dp.toPx()),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            // Arms
            drawLine(
                color = accentColor,
                start = Offset(center.x - 3.6.dp.toPx(), center.y - 1.2.dp.toPx()),
                end = Offset(center.x + 4.4.dp.toPx(), center.y - 0.8.dp.toPx()),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            // Front striding leg
            drawLine(
                color = Color.White,
                start = Offset(center.x - 1.2.dp.toPx(), center.y + 1.8.dp.toPx()),
                end = Offset(center.x + 4.2.dp.toPx(), center.y + 5.6.dp.toPx()),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            // Back kicking leg
            drawLine(
                color = Color.White,
                start = Offset(center.x - 1.2.dp.toPx(), center.y + 1.8.dp.toPx()),
                end = Offset(center.x - 4.8.dp.toPx(), center.y + 5.2.dp.toPx()),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        MapAvatarPointer.WALKER -> {
            // Upright walking figure: head + straight torso + walking stride
            drawCircle(
                color = Color.White,
                radius = 2.2.dp.toPx(),
                center = Offset(center.x, center.y - 5.2.dp.toPx())
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, center.y - 2.6.dp.toPx()),
                end = Offset(center.x, center.y + 1.8.dp.toPx()),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            drawLine(
                color = accentColor,
                start = Offset(center.x - 3.0.dp.toPx(), center.y - 0.5.dp.toPx()),
                end = Offset(center.x + 3.0.dp.toPx(), center.y - 0.5.dp.toPx()),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, center.y + 1.8.dp.toPx()),
                end = Offset(center.x + 2.8.dp.toPx(), center.y + 5.8.dp.toPx()),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, center.y + 1.8.dp.toPx()),
                end = Offset(center.x - 2.8.dp.toPx(), center.y + 5.8.dp.toPx()),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        MapAvatarPointer.CYCLIST -> {
            // Bicycle vector: two wheels + diamond frame + handlebars
            val leftWheel = Offset(center.x - 4.4.dp.toPx(), center.y + 2.8.dp.toPx())
            val rightWheel = Offset(center.x + 4.4.dp.toPx(), center.y + 2.8.dp.toPx())
            val crank = Offset(center.x - 0.4.dp.toPx(), center.y + 2.8.dp.toPx())
            val seat = Offset(center.x - 2.0.dp.toPx(), center.y - 1.8.dp.toPx())
            val stem = Offset(center.x + 2.8.dp.toPx(), center.y - 2.2.dp.toPx())

            drawCircle(
                color = Color.White,
                radius = 2.8.dp.toPx(),
                center = leftWheel,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = Color.White,
                radius = 2.8.dp.toPx(),
                center = rightWheel,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawLine(color = accentColor, start = leftWheel, end = seat, strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color = accentColor, start = seat, end = stem, strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color = accentColor, start = crank, end = stem, strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color = accentColor, start = stem, end = rightWheel, strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(color = Color.White, radius = 1.6.dp.toPx(), center = Offset(center.x + 0.5.dp.toPx(), center.y - 4.6.dp.toPx()))
        }

        MapAvatarPointer.MOTORBIKE -> {
            // Motorbike vector: thicker tires + body chassis + rider helmet + headlight
            val rearTire = Offset(center.x - 4.6.dp.toPx(), center.y + 2.8.dp.toPx())
            val frontTire = Offset(center.x + 4.6.dp.toPx(), center.y + 2.8.dp.toPx())
            drawCircle(color = Color.White, radius = 2.8.dp.toPx(), center = rearTire, style = Stroke(width = 2.0.dp.toPx()))
            drawCircle(color = Color.White, radius = 2.8.dp.toPx(), center = frontTire, style = Stroke(width = 2.0.dp.toPx()))
            // Chassis body
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(center.x - 4.2.dp.toPx(), center.y - 1.5.dp.toPx()),
                size = Size(8.6.dp.toPx(), 3.6.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            // Front fork + handlebar
            drawLine(
                color = Color.White,
                start = Offset(center.x + 2.4.dp.toPx(), center.y - 3.6.dp.toPx()),
                end = frontTire,
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Rider helmet
            drawCircle(
                color = Color.White,
                radius = 2.1.dp.toPx(),
                center = Offset(center.x - 0.6.dp.toPx(), center.y - 4.4.dp.toPx())
            )
        }

        MapAvatarPointer.CAR -> {
            // Top-down / profile sports car vector: body + cabin + wheels + headlights
            val bodyW = 12.6.dp.toPx()
            val bodyH = 7.4.dp.toPx()
            val topLeft = Offset(center.x - bodyW / 2f, center.y - bodyH / 2f)
            drawRoundRect(
                color = accentColor,
                topLeft = topLeft,
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(3.2.dp.toPx(), 3.2.dp.toPx())
            )
            // Windshield cabin
            drawRoundRect(
                color = Color(0xFF101412),
                topLeft = Offset(center.x - 3.2.dp.toPx(), center.y - 2.3.dp.toPx()),
                size = Size(6.4.dp.toPx(), 4.6.dp.toPx()),
                cornerRadius = CornerRadius(1.8.dp.toPx(), 1.8.dp.toPx())
            )
            // Headlight dots
            drawCircle(color = Color.White, radius = 1.2.dp.toPx(), center = Offset(center.x + 4.8.dp.toPx(), center.y - 2.0.dp.toPx()))
            drawCircle(color = Color.White, radius = 1.2.dp.toPx(), center = Offset(center.x + 4.8.dp.toPx(), center.y + 2.0.dp.toPx()))
        }

        MapAvatarPointer.CYBER_ARROW -> {
            // Rotated 3D Navigation Chevron inside the puck
            val r = 6.5.dp.toPx()
            val tip = Offset(center.x + cos(headingRad) * r, center.y + sin(headingRad) * r)
            val backLeft = Offset(
                center.x + cos(headingRad + 2.45f) * r,
                center.y + sin(headingRad + 2.45f) * r
            )
            val backNotch = Offset(
                center.x - cos(headingRad) * (r * 0.35f),
                center.y - sin(headingRad) * (r * 0.35f)
            )
            val backRight = Offset(
                center.x + cos(headingRad - 2.45f) * r,
                center.y + sin(headingRad - 2.45f) * r
            )
            val arrowPath = Path().apply {
                moveTo(tip.x, tip.y)
                lineTo(backLeft.x, backLeft.y)
                lineTo(backNotch.x, backNotch.y)
                lineTo(backRight.x, backRight.y)
                close()
            }
            drawPath(path = arrowPath, color = Color.White)
        }
    }
}

internal fun classifySegmentSpeedZoneColor(
    prev: GpsCoordinatePoint,
    curr: GpsCoordinatePoint,
    segmentIndex: Int,
    totalSegments: Int,
    activityType: String,
    avatarPointer: MapAvatarPointer? = null
): Color {
    val walkMax: Double
    val jogMax: Double
    val runMax: Double
    if (avatarPointer != null) {
        walkMax = avatarPointer.walkMaxKmh
        jogMax = avatarPointer.jogMaxKmh
        runMax = avatarPointer.runMaxKmh
    } else {
        when {
            activityType.equals("Cycling", ignoreCase = true) -> {
                walkMax = 12.0
                jogMax = 20.0
                runMax = 30.0
            }
            activityType.equals("Walking", ignoreCase = true) -> {
                walkMax = 4.0
                jogMax = 5.5
                runMax = 7.0
            }
            else -> {
                walkMax = 6.0
                jogMax = 9.0
                runMax = 14.0
            }
        }
    }

    val measuredKmh = estimatePointSpeedKmh(prev, curr, segmentIndex, totalSegments, activityType)

    return when {
        measuredKmh < walkMax -> HeatmapWalkBlue
        measuredKmh < jogMax -> HeatmapJogGreen
        measuredKmh < runMax -> HeatmapRunOrange
        else -> HeatmapSprintRed
    }
}

internal fun haversineDistanceKm(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val rLat1 = Math.toRadians(lat1)
    val rLat2 = Math.toRadians(lat2)
    val a = sin(dLat / 2.0).pow(2.0) + cos(rLat1) * cos(rLat2) * sin(dLon / 2.0).pow(2.0)
    val c = 2.0 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    return earthRadiusKm * c
}

private fun latToNormalizedY(lat: Double): Double {
    val clamped = lat.coerceIn(-85.05112878, 85.05112878)
    val rad = Math.toRadians(clamped)
    val mercN = ln(tan(PI / 4.0 + rad / 2.0))
    return (1.0 - mercN / PI) / 2.0
}

internal fun lngToWorldX(lng: Double, worldPx: Double): Double =
    ((lng + 180.0) / 360.0) * worldPx

internal fun latToWorldY(lat: Double, worldPx: Double): Double =
    latToNormalizedY(lat) * worldPx

private fun worldXToLng(worldX: Double, worldPx: Double): Double {
    var lng = (worldX / worldPx) * 360.0 - 180.0
    while (lng < -180.0) lng += 360.0
    while (lng > 180.0) lng -= 360.0
    return lng
}

private fun worldYToLat(worldY: Double, worldPx: Double): Double {
    val yNorm = (worldY / worldPx).coerceIn(0.0001, 0.9999)
    return Math.toDegrees(atan(sinh(PI * (1.0 - 2.0 * yNorm))))
}
