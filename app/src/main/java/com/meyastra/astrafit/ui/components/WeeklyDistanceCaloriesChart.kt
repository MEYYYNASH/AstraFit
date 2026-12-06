package com.meyastra.astrafit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.database.WorkoutEntity
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

enum class WeeklyBarChartMode {
    BOTH,
    DISTANCE,
    CALORIES
}

data class DailyWorkoutBarPoint(
    val dayIndex: Int, // 0 = Sun .. 6 = Sat
    val shortDayLabel: String,
    val fullDayLabel: String,
    val dayOfMonth: Int,
    val isToday: Boolean,
    val distanceKm: Double,
    val caloriesKcal: Long,
    val durationMinutes: Long,
    val sessionsCount: Int
)

private val ChartDistanceCyan = Color(0xFF08B4D4)
private val ChartDistanceCyanTop = Color(0xFF38BDF8)
private val ChartCaloriesCoral = Color(0xFFF97316)
private val ChartCaloriesCoralTop = Color(0xFFFB923C)

/**
 * Computes the 7-day (Sun–Sat) weekly distance and calories dataset by combining
 * cloud/session WorkoutSessions, local Room WorkoutEntities (deduplicated within 90s window),
 * and any currently active LiveGpsSessionState for today.
 */
fun buildWeeklyDistanceAndCaloriesPoints(
    workouts: List<WorkoutSession>,
    savedSpeedWorkouts: List<WorkoutEntity> = emptyList(),
    liveSession: LiveGpsSessionState? = null,
    isKhmer: Boolean = false
): List<DailyWorkoutBarPoint> {
    val nowCal = Calendar.getInstance()
    val currentYear = nowCal.get(Calendar.YEAR)
    val currentWeek = nowCal.get(Calendar.WEEK_OF_YEAR)
    val todayDow = nowCal.get(Calendar.DAY_OF_WEEK) // 1 = Sun .. 7 = Sat

    val enShort = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
    val enFull = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val kmShort = listOf("អាទិត្យ", "ចន្ទ", "អង្គារ", "ពុធ", "ព្រហ", "សុក្រ", "សៅរ៍")
    val kmFull = listOf("ថ្ងៃអាទិត្យ", "ថ្ងៃចន្ទ", "ថ្ងៃអង្គារ", "ថ្ងៃពុធ", "ថ្ងៃព្រហស្បតិ៍", "ថ្ងៃសុក្រ", "ថ្ងៃសៅរ៍")

    val distByDay = DoubleArray(7)
    val kcalByDay = LongArray(7)
    val minsByDay = LongArray(7)
    val countByDay = IntArray(7)

    val recordedTimestamps = mutableListOf<Long>()
    val scratchCal = Calendar.getInstance()

    workouts.forEach { session ->
        val ts = session.createdAt?.toDate()?.time ?: System.currentTimeMillis()
        scratchCal.timeInMillis = ts
        if (scratchCal.get(Calendar.YEAR) == currentYear &&
            scratchCal.get(Calendar.WEEK_OF_YEAR) == currentWeek
        ) {
            val dayIdx = (scratchCal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
            distByDay[dayIdx] += session.distanceKm.coerceAtLeast(0.0)
            kcalByDay[dayIdx] += session.caloriesKcal.coerceAtLeast(0L)
            minsByDay[dayIdx] += session.durationMinutes.coerceAtLeast(0L)
            countByDay[dayIdx] += 1
            recordedTimestamps.add(ts)
        }
    }

    savedSpeedWorkouts.forEach { entity ->
        val ts = if (entity.endTime > 0L) entity.endTime else entity.startTime
        if (ts <= 0L) return@forEach
        val alreadyCounted = recordedTimestamps.any { abs(it - ts) < 90_000L }
        if (alreadyCounted) return@forEach

        scratchCal.timeInMillis = ts
        if (scratchCal.get(Calendar.YEAR) == currentYear &&
            scratchCal.get(Calendar.WEEK_OF_YEAR) == currentWeek
        ) {
            val dayIdx = (scratchCal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
            distByDay[dayIdx] += entity.distance.coerceAtLeast(0.0)
            kcalByDay[dayIdx] += entity.calories.toLong().coerceAtLeast(0L)
            minsByDay[dayIdx] += (entity.activeDuration / 60L).coerceAtLeast(0L)
            countByDay[dayIdx] += 1
            recordedTimestamps.add(ts)
        }
    }

    if (liveSession != null && liveSession.trackerState != ActiveTrackerState.IDLE) {
        val todayIdx = (todayDow - 1).coerceIn(0, 6)
        distByDay[todayIdx] += liveSession.distanceKm.coerceAtLeast(0.0)
        kcalByDay[todayIdx] += liveSession.caloriesKcal.coerceAtLeast(0L)
        minsByDay[todayIdx] += (liveSession.elapsedSeconds / 60L).coerceAtLeast(0L)
    }

    val weekStartCal = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
    }

    return (0..6).map { idx ->
        val dayOfMonth = weekStartCal.get(Calendar.DAY_OF_MONTH)
        weekStartCal.add(Calendar.DAY_OF_MONTH, 1)
        val isToday = (idx + 1) == todayDow
        DailyWorkoutBarPoint(
            dayIndex = idx,
            shortDayLabel = if (isKhmer) kmShort[idx] else enShort[idx],
            fullDayLabel = if (isKhmer) kmFull[idx] else enFull[idx],
            dayOfMonth = dayOfMonth,
            isToday = isToday,
            distanceKm = distByDay[idx],
            caloriesKcal = kcalByDay[idx],
            durationMinutes = minsByDay[idx],
            sessionsCount = countByDay[idx]
        )
    }
}

@Composable
fun WeeklyDistanceAndCaloriesBarChartCard(
    workouts: List<WorkoutSession>,
    savedSpeedWorkouts: List<WorkoutEntity> = emptyList(),
    liveSession: LiveGpsSessionState? = null,
    weeklyDistanceGoalKm: Double = 25.0,
    weeklyCalorieGoalKcal: Long = 2000L,
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER
    val reducedMotion = rememberReducedMotion()

    val points = remember(workouts, savedSpeedWorkouts, liveSession, isKhmer) {
        buildWeeklyDistanceAndCaloriesPoints(
            workouts = workouts,
            savedSpeedWorkouts = savedSpeedWorkouts,
            liveSession = liveSession,
            isKhmer = isKhmer
        )
    }

    var chartMode by remember { mutableStateOf(WeeklyBarChartMode.DISTANCE) }
    val todayDefaultIndex = remember(points) {
        points.indexOfFirst { it.isToday }.coerceAtLeast(0)
    }
    var selectedDayIndex by remember(todayDefaultIndex) {
        mutableIntStateOf(todayDefaultIndex)
    }

    val selectedPoint = points.getOrElse(selectedDayIndex.coerceIn(0, 6)) { points.first() }
    val totalWeeklyDistanceKm = remember(points) { points.sumOf { it.distanceKm } }
    val totalWeeklyCalories = remember(points) { points.sumOf { it.caloriesKcal } }

    val dailyDistanceTargetKm = (weeklyDistanceGoalKm / 7.0).coerceAtLeast(1.0)
    val dailyCalorieTargetKcal = (weeklyCalorieGoalKcal / 7.0).coerceAtLeast(150.0)

    val maxDistanceAxisKm = remember(points, dailyDistanceTargetKm) {
        max(points.maxOfOrNull { it.distanceKm } ?: 0.0, dailyDistanceTargetKm * 1.25).coerceAtLeast(2.0)
    }
    val maxCaloriesAxisKcal = remember(points, dailyCalorieTargetKcal) {
        max((points.maxOfOrNull { it.caloriesKcal } ?: 0L).toDouble(), dailyCalorieTargetKcal * 1.25).coerceAtLeast(250.0)
    }

    val distanceAccent = if (palette.accent == Color(0xFF151515)) ChartDistanceCyan else palette.accent
    val distanceTopColor = if (palette.accent == Color(0xFF151515)) ChartDistanceCyanTop else palette.accent.copy(alpha = 0.82f)

    // Animate each day's normalized bar heights smoothly
    val animatedDistanceFractions = points.map { pt ->
        val raw = (pt.distanceKm / maxDistanceAxisKm).toFloat().coerceIn(0f, 1f)
        val target = if (pt.distanceKm > 0.01) raw.coerceAtLeast(0.08f) else 0.03f
        animateFloatAsState(
            targetValue = target,
            animationSpec = if (reducedMotion) snap() else spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "distBar_${pt.dayIndex}"
        ).value
    }

    val animatedCalorieFractions = points.map { pt ->
        val raw = (pt.caloriesKcal.toDouble() / maxCaloriesAxisKcal).toFloat().coerceIn(0f, 1f)
        val target = if (pt.caloriesKcal > 0L) raw.coerceAtLeast(0.08f) else 0.03f
        animateFloatAsState(
            targetValue = target,
            animationSpec = if (reducedMotion) snap() else spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "kcalBar_${pt.dayIndex}"
        ).value
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_distance_calories_chart_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = card),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 1. Header & Mode Switcher (Both | Distance | Calories)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(distanceAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = "Weekly Distance and Calories Bar Chart",
                            tint = distanceAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isKhmer) "ក្រាហ្វប្រចាំសប្តាហ៍ · ចម្ងាយ និងកាឡូរី" else "WEEKLY DISTANCE & CALORIES",
                            color = secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        )
                        Text(
                            text = if (isKhmer) "ចម្ងាយផ្លូវ & កាឡូរីប្រចាំថ្ងៃ" else "Weekly Distance & Calories",
                            color = text,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mode Filter Chips + Weekly Totals Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChartModeFilterChip(
                        label = if (isKhmer) "ទាំងពីរ" else "Both",
                        selected = chartMode == WeeklyBarChartMode.BOTH,
                        activeColor = distanceAccent,
                        textColor = text,
                        tag = "weekly_chart_mode_both",
                        onClick = { chartMode = WeeklyBarChartMode.BOTH }
                    )
                    ChartModeFilterChip(
                        label = if (isKhmer) "ចម្ងាយ (km)" else "Distance",
                        selected = chartMode == WeeklyBarChartMode.DISTANCE,
                        activeColor = distanceAccent,
                        textColor = text,
                        tag = "weekly_chart_mode_distance",
                        onClick = { chartMode = WeeklyBarChartMode.DISTANCE }
                    )
                    ChartModeFilterChip(
                        label = if (isKhmer) "កាឡូរី (kcal)" else "Calories",
                        selected = chartMode == WeeklyBarChartMode.CALORIES,
                        activeColor = ChartCaloriesCoral,
                        textColor = text,
                        tag = "weekly_chart_mode_calories",
                        onClick = { chartMode = WeeklyBarChartMode.CALORIES }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weekly Totals Legend Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (chartMode != WeeklyBarChartMode.CALORIES) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(distanceAccent)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = String.format(Locale.US, "%.2f km", totalWeeklyDistanceKm),
                                color = text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("weekly_chart_total_distance_value")
                            )
                        }
                    }

                    if (chartMode != WeeklyBarChartMode.DISTANCE) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(ChartCaloriesCoral)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$totalWeeklyCalories kcal",
                                color = text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("weekly_chart_total_calories_value")
                            )
                        }
                    }
                }

                Text(
                    text = if (isKhmer) {
                        "គោលដៅថ្ងៃ៖ ${String.format(Locale.US, "%.1f km", dailyDistanceTargetKm)} · ${dailyCalorieTargetKcal.roundToInt()} kcal"
                    } else {
                        "Daily target: ${String.format(Locale.US, "%.1f km", dailyDistanceTargetKm)} · ${dailyCalorieTargetKcal.roundToInt()} kcal"
                    },
                    color = secondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Compose Canvas Bar Chart Area with Y-axis Grid & Interactive Day Tap
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isDark) Color(0xFF141813) else Color(0xFFF4F7F2))
                    .border(
                        width = 1.dp,
                        color = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 14.dp)
                    .testTag("weekly_distance_calories_canvas_box")
            ) {
                // Y-axis reference labels on left (km) and right (kcal)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (chartMode == WeeklyBarChartMode.CALORIES) {
                                "${maxCaloriesAxisKcal.roundToInt()} kcal"
                            } else {
                                String.format(Locale.US, "%.1f km", maxDistanceAxisKm)
                            },
                            color = distanceAccent.copy(alpha = 0.78f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (chartMode == WeeklyBarChartMode.BOTH) {
                            Text(
                                text = "${maxCaloriesAxisKcal.roundToInt()} kcal",
                                color = ChartCaloriesCoral.copy(alpha = 0.85f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (chartMode == WeeklyBarChartMode.CALORIES) {
                                "${(maxCaloriesAxisKcal * 0.5).roundToInt()} kcal"
                            } else {
                                String.format(Locale.US, "%.1f km", maxDistanceAxisKm * 0.5)
                            },
                            color = secondary.copy(alpha = 0.65f),
                            fontSize = 9.sp
                        )
                        if (chartMode == WeeklyBarChartMode.BOTH) {
                            Text(
                                text = "${(maxCaloriesAxisKcal * 0.5).roundToInt()} kcal",
                                color = secondary.copy(alpha = 0.65f),
                                fontSize = 9.sp
                            )
                        }
                    }

                    Text(
                        text = "0",
                        color = secondary.copy(alpha = 0.55f),
                        fontSize = 9.sp
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 12.dp, bottom = 6.dp)
                        .pointerInput(points.size) {
                            detectTapGestures { tapOffset ->
                                if (size.width > 0) {
                                    val slotWidth = size.width.toFloat() / 7f
                                    val tappedIdx = (tapOffset.x / slotWidth).toInt().coerceIn(0, 6)
                                    selectedDayIndex = tappedIdx
                                }
                            }
                        }
                        .testTag("weekly_distance_calories_bar_canvas")
                ) {
                    val chartW = size.width
                    val chartH = size.height
                    val gridColor = secondary.copy(alpha = 0.16f)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                    // Horizontal grid lines (top, mid, baseline)
                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val y = chartH * frac
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(chartW, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Daily goal reference dashed line
                    val targetRatio = when (chartMode) {
                        WeeklyBarChartMode.CALORIES ->
                            (dailyCalorieTargetKcal / maxCaloriesAxisKcal).toFloat().coerceIn(0.08f, 0.92f)
                        else ->
                            (dailyDistanceTargetKm / maxDistanceAxisKm).toFloat().coerceIn(0.08f, 0.92f)
                    }
                    val goalLineY = chartH * (1f - targetRatio)
                    drawLine(
                        color = if (chartMode == WeeklyBarChartMode.CALORIES) {
                            ChartCaloriesCoral.copy(alpha = 0.55f)
                        } else {
                            distanceAccent.copy(alpha = 0.55f)
                        },
                        start = Offset(0f, goalLineY),
                        end = Offset(chartW, goalLineY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = dashEffect
                    )

                    val slotW = chartW / 7f
                    for (i in 0..6) {
                        val slotCenterX = slotW * i + slotW * 0.5f
                        val isSelected = i == selectedDayIndex

                        // Selected day column highlight backdrop
                        if (isSelected) {
                            val highlightW = slotW * 0.82f
                            drawRoundRect(
                                color = distanceAccent.copy(alpha = if (isDark) 0.12f else 0.10f),
                                topLeft = Offset(slotCenterX - highlightW / 2f, 0f),
                                size = Size(highlightW, chartH),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                            )
                        }

                        val distFrac = animatedDistanceFractions[i]
                        val kcalFrac = animatedCalorieFractions[i]

                        when (chartMode) {
                            WeeklyBarChartMode.BOTH -> {
                                val barW = (slotW * 0.24f).coerceIn(6.dp.toPx(), 14.dp.toPx())
                                val gap = 3.dp.toPx()

                                // Left bar: Distance (km)
                                val distBarH = (chartH * distFrac).coerceAtLeast(4.dp.toPx())
                                val distLeft = slotCenterX - gap / 2f - barW
                                val distTop = chartH - distBarH
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(distanceTopColor, distanceAccent),
                                        startY = distTop,
                                        endY = chartH
                                    ),
                                    topLeft = Offset(distLeft, distTop),
                                    size = Size(barW, distBarH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )

                                // Right bar: Calories (kcal)
                                val kcalBarH = (chartH * kcalFrac).coerceAtLeast(4.dp.toPx())
                                val kcalLeft = slotCenterX + gap / 2f
                                val kcalTop = chartH - kcalBarH
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(ChartCaloriesCoralTop, ChartCaloriesCoral),
                                        startY = kcalTop,
                                        endY = chartH
                                    ),
                                    topLeft = Offset(kcalLeft, kcalTop),
                                    size = Size(barW, kcalBarH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }

                            WeeklyBarChartMode.DISTANCE -> {
                                val barW = (slotW * 0.42f).coerceIn(10.dp.toPx(), 22.dp.toPx())
                                val distBarH = (chartH * distFrac).coerceAtLeast(5.dp.toPx())
                                val distLeft = slotCenterX - barW / 2f
                                val distTop = chartH - distBarH
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(distanceTopColor, distanceAccent),
                                        startY = distTop,
                                        endY = chartH
                                    ),
                                    topLeft = Offset(distLeft, distTop),
                                    size = Size(barW, distBarH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }

                            WeeklyBarChartMode.CALORIES -> {
                                val barW = (slotW * 0.42f).coerceIn(10.dp.toPx(), 22.dp.toPx())
                                val kcalBarH = (chartH * kcalFrac).coerceAtLeast(5.dp.toPx())
                                val kcalLeft = slotCenterX - barW / 2f
                                val kcalTop = chartH - kcalBarH
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(ChartCaloriesCoralTop, ChartCaloriesCoral),
                                        startY = kcalTop,
                                        endY = chartH
                                    ),
                                    topLeft = Offset(kcalLeft, kcalTop),
                                    size = Size(barW, kcalBarH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Interactive 7-Day X-Axis Selector Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { pt ->
                    val isSelected = pt.dayIndex == selectedDayIndex
                    val pillBg by animateColorAsState(
                        targetValue = when {
                            isSelected -> distanceAccent
                            pt.isToday -> distanceAccent.copy(alpha = 0.14f)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(180),
                        label = "chartDayBg_${pt.dayIndex}"
                    )
                    val labelColor = when {
                        isSelected -> if (distanceAccent == ChartDistanceCyan) Color.White else palette.onAccent
                        pt.isToday -> distanceAccent
                        else -> secondary
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(pillBg)
                            .clickable { selectedDayIndex = pt.dayIndex }
                            .padding(vertical = 6.dp)
                            .testTag("weekly_chart_day_${pt.dayIndex}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = pt.shortDayLabel,
                            color = labelColor,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected || pt.isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Text(
                            text = "${pt.dayOfMonth}",
                            color = labelColor.copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Selected Day Interactive Telemetry Detail Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isDark) Color(0xFF1B2019) else Color(0xFFF1F5EE),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weekly_chart_selected_day_summary")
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
                            text = buildString {
                                append(selectedPoint.fullDayLabel)
                                if (selectedPoint.isToday) {
                                    append(if (isKhmer) " · ថ្ងៃនេះ" else " · TODAY")
                                }
                            },
                            color = text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (selectedPoint.sessionsCount > 0 || selectedPoint.distanceKm > 0.0 || selectedPoint.caloriesKcal > 0L) {
                                if (isKhmer) {
                                    "${selectedPoint.sessionsCount} វគ្គ · ${selectedPoint.durationMinutes} នាទីសកម្ម"
                                } else {
                                    "${selectedPoint.sessionsCount} session(s) · ${selectedPoint.durationMinutes} min active"
                                }
                            } else {
                                if (isKhmer) "មិនទាន់មានកំណត់ត្រាហាត់ប្រាណថ្ងៃនេះ" else "No workouts logged on this day"
                            },
                            color = secondary,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Selected Day Distance Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = distanceAccent.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DirectionsRun,
                                    contentDescription = null,
                                    tint = distanceAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%.2f km", selectedPoint.distanceKm),
                                    color = distanceAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        // Selected Day Calories Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ChartCaloriesCoral.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = ChartCaloriesCoral,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${selectedPoint.caloriesKcal} kcal",
                                    color = ChartCaloriesCoral,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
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
private fun ChartModeFilterChip(
    label: String,
    selected: Boolean,
    activeColor: Color,
    textColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    val palette = LocalAstraPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) activeColor else palette.surfaceVariant,
        modifier = Modifier.testTag(tag)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
