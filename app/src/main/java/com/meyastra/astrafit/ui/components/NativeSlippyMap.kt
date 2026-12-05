package com.meyastra.astrafit.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.ui.theme.AstraLime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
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

private object MapTileLoader {
    private val memoryCache = object : LruCache<String, Bitmap>(160) {}
    private val inFlight = ConcurrentHashMap.newKeySet<String>()
    private val cleanedLegacyCache = AtomicBoolean(false)

    fun getCached(key: String): Bitmap? = memoryCache.get(key)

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
                "AstraFit/1.0 (Android; com.meyastra.astrafit)"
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

@Composable
fun NativeInteractiveStreetMap(
    points: List<GpsCoordinatePoint>,
    currentLat: Double?,
    currentLng: Double?,
    mapStyle: MapTileStyle,
    recenterTrigger: Int,
    zoomDeltaTrigger: Pair<Int, Double>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val tileSizePx = remember(density) { with(density) { 256.dp.toPx().toDouble() } }

    var centerLat by remember {
        mutableDoubleStateOf(points.lastOrNull()?.latitude ?: currentLat ?: 37.7749)
    }
    var centerLng by remember {
        mutableDoubleStateOf(points.lastOrNull()?.longitude ?: currentLng ?: -122.4194)
    }
    var zoom by remember { mutableDoubleStateOf(15.5) }
    var tileRedrawTick by remember { mutableIntStateOf(0) }

    fun fitToTrackOrLocation() {
        when {
            points.size >= 2 -> {
                val minLat = points.minOf { it.latitude }
                val maxLat = points.maxOf { it.latitude }
                val minLng = points.minOf { it.longitude }
                val maxLng = points.maxOf { it.longitude }

                val latSpan = (maxLat - minLat).coerceAtLeast(0.0012)
                val lngSpan = (maxLng - minLng).coerceAtLeast(0.0012)
                val maxSpan = max(latSpan, lngSpan)

                val targetZoom = (ln(360.0 / (maxSpan * 2.4)) / ln(2.0)).coerceIn(11.0, 17.2)
                zoom = targetZoom
                // Offset center slightly south so the track stays visible above the bottom telemetry card
                centerLat = (minLat + maxLat) / 2.0 - (latSpan * 0.22)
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

    // Auto-center when track points arrive or recenter button is pressed
    LaunchedEffect(points.size, currentLat, currentLng, recenterTrigger) {
        fitToTrackOrLocation()
    }

    // Handle +/- zoom buttons
    LaunchedEffect(zoomDeltaTrigger.first) {
        if (zoomDeltaTrigger.first > 0) {
            zoom = (zoom + zoomDeltaTrigger.second).coerceIn(3.0, 18.0)
        }
    }

    val animatedZoomFloat by animateFloatAsState(
        targetValue = zoom.toFloat(),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "mapZoomAnim"
    )
    val renderZoom = animatedZoomFloat.toDouble()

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
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read tick so Compose redraws when async tiles finish loading
            val unusedTick = tileRedrawTick
            if (unusedTick < 0) return@Canvas

            val width = size.width
            val height = size.height
            if (width <= 0f || height <= 0f) return@Canvas

            val tileZ = floor(renderZoom).toInt().coerceIn(2, 18)
            val maxTileIndex = (1 shl tileZ)
            val renderTilePx = tileSizePx * 2.0.pow(renderZoom - tileZ)

            val centerTileX = ((centerLng + 180.0) / 360.0) * maxTileIndex
            val centerTileY = latToNormalizedY(centerLat) * maxTileIndex

            val halfCols = ceil((width / 2.0) / renderTilePx).toInt() + 1
            val halfRows = ceil((height / 2.0) / renderTilePx).toInt() + 1

            val minTx = floor(centerTileX).toInt() - halfCols
            val maxTx = floor(centerTileX).toInt() + halfCols
            val minTy = (floor(centerTileY).toInt() - halfRows).coerceIn(0, maxTileIndex - 1)
            val maxTy = (floor(centerTileY).toInt() + halfRows).coerceIn(0, maxTileIndex - 1)

            // Draw subtle grid while tiles stream in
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

            // Draw real keyless map tiles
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

            // Project & draw real GPS route polyline + start & athlete markers
            val worldPx = tileSizePx * 2.0.pow(renderZoom)
            val centerWorldX = lngToWorldX(centerLng, worldPx)
            val centerWorldY = latToWorldY(centerLat, worldPx)

            fun project(lat: Double, lng: Double): Offset {
                val px = (width / 2.0) + (lngToWorldX(lng, worldPx) - centerWorldX)
                val py = (height / 2.0) + (latToWorldY(lat, worldPx) - centerWorldY)
                return Offset(px.toFloat(), py.toFloat())
            }

            if (points.size >= 2) {
                val projected = points.map { project(it.latitude, it.longitude) }
                val trackPath = Path().apply {
                    moveTo(projected.first().x, projected.first().y)
                    for (i in 1 until projected.size) {
                        lineTo(projected[i].x, projected[i].y)
                    }
                }

                // Soft outer track glow
                drawPath(
                    path = trackPath,
                    color = if (mapStyle == MapTileStyle.STREET) {
                        AstraLime.copy(alpha = 0.65f)
                    } else {
                        AstraLime.copy(alpha = 0.35f)
                    },
                    style = Stroke(
                        width = 11.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Crisp high-contrast dashed track line
                drawPath(
                    path = trackPath,
                    color = if (mapStyle == MapTileStyle.STREET) Color(0xFF141414) else AstraLime,
                    style = Stroke(
                        width = 3.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), 0f)
                    )
                )

                // Start point marker
                val startPt = projected.first()
                drawCircle(color = Color(0xFF141414), radius = 8.dp.toPx(), center = startPt)
                drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = startPt)

                // End / live current position marker with animated sonar halo
                val endPt = projected.last()
                val sonarRadius = (12f + 22f * sonarProgress).dp.toPx()
                val sonarAlpha = (1f - sonarProgress) * 0.45f
                drawCircle(color = AstraLime.copy(alpha = sonarAlpha), radius = sonarRadius, center = endPt)
                drawCircle(color = AstraLime.copy(alpha = 0.28f), radius = 16.dp.toPx(), center = endPt)
                drawCircle(color = Color(0xFF141414), radius = 10.dp.toPx(), center = endPt)
                drawCircle(color = AstraLime, radius = 6.dp.toPx(), center = endPt)
            } else {
                val singleLat = points.firstOrNull()?.latitude ?: currentLat
                val singleLng = points.firstOrNull()?.longitude ?: currentLng
                if (singleLat != null && singleLng != null) {
                    val pt = project(singleLat, singleLng)
                    val sonarRadius = (12f + 24f * sonarProgress).dp.toPx()
                    val sonarAlpha = (1f - sonarProgress) * 0.45f
                    drawCircle(color = AstraLime.copy(alpha = sonarAlpha), radius = sonarRadius, center = pt)
                    drawCircle(color = AstraLime.copy(alpha = 0.25f), radius = 18.dp.toPx(), center = pt)
                    drawCircle(color = Color(0xFF141414), radius = 10.dp.toPx(), center = pt)
                    drawCircle(color = AstraLime, radius = 6.dp.toPx(), center = pt)
                }
            }
        }
    }
}

private fun latToNormalizedY(lat: Double): Double {
    val clamped = lat.coerceIn(-85.05112878, 85.05112878)
    val rad = Math.toRadians(clamped)
    val mercN = ln(tan(PI / 4.0 + rad / 2.0))
    return (1.0 - mercN / PI) / 2.0
}

private fun lngToWorldX(lng: Double, worldPx: Double): Double =
    ((lng + 180.0) / 360.0) * worldPx

private fun latToWorldY(lat: Double, worldPx: Double): Double =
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
