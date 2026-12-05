package com.meyastra.astrafit.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.models.CustomCategoryTile
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.ui.components.AnimatedIntText
import com.meyastra.astrafit.ui.components.LivePulseDot
import com.meyastra.astrafit.ui.components.PersonalizeCategoryGrid
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    background: Color,
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    workouts: List<WorkoutSession>,
    profile: UserProfile?,
    liveSession: LiveGpsSessionState,
    categoryTiles: List<CustomCategoryTile>,
    selectedCategoryIds: Set<String>,
    isCategoryEditMode: Boolean,
    onToggleCategory: (String) -> Unit,
    onToggleCategoryEditMode: () -> Unit,
    onAddCustomCategory: (String, String) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onStartWorkoutClick: () -> Unit,
    onOpenLiveMapClick: () -> Unit
) {
    val totalDistanceKm = workouts.sumOf { it.distanceKm } + liveSession.distanceKm
    val totalCalories = workouts.sumOf { it.caloriesKcal } + liveSession.caloriesKcal
    val totalDurationMin = workouts.sumOf { it.durationMinutes } + (liveSession.elapsedSeconds / 60L)
    val totalSteps = workouts.sumOf { it.stepsCount } + liveSession.stepsCount

    val distanceGoal = (profile?.weeklyDistanceGoalKm ?: 25.0).coerceAtLeast(1.0)
    val calorieGoal = (profile?.weeklyCalorieGoalKcal ?: 2000L).coerceAtLeast(100L)

    val distancePct = ((totalDistanceKm / distanceGoal) * 100).toInt().coerceIn(0, 100)
    val caloriePct = ((totalCalories.toDouble() / calorieGoal.toDouble()) * 100).toInt().coerceIn(0, 100)
    val focusSatisfactionPct = ((selectedCategoryIds.size.coerceAtMost(8) / 6.0) * 100).toInt().coerceIn(20, 100)
    val wellnessIndexPct = if (workouts.isEmpty() && liveSession.elapsedSeconds == 0L) {
        50
    } else {
        ((distancePct + caloriePct + focusSatisfactionPct) / 3).coerceIn(35, 100)
    }

    val isLiveRunning = liveSession.trackerState == ActiveTrackerState.RUNNING

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("home_screen_column")
    ) {
        // Staggered Top Header + Calendar Week Strip
        StaggeredSection(delayMillis = 0) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ASTRAFIT • TODAY",
                        color = if (isDark) AstraLime else Color(0xFF141414),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isDark) Color(0xFF1E231B) else Color(0xFFE6ECE0)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.2f KM • %d KCAL", totalDistanceKm, totalCalories),
                            color = text,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                WeekDayCalendarStrip(
                    isDark = isDark,
                    text = text,
                    secondary = secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live GPS Status Banner Card with sonar pulse indicator
        StaggeredSection(delayMillis = 60) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenLiveMapClick)
                    .testTag("todays_activity_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF191D17) else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) Color(0xFF283122) else Color(0xFF141414),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsRun,
                                    contentDescription = null,
                                    tint = AstraLime,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LivePulseDot(
                                        color = if (isDark) AstraLime else Color(0xFF3E7017),
                                        isPulsing = isLiveRunning,
                                        dotSize = 7.dp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isLiveRunning) {
                                            "LIVE GPS TRACK"
                                        } else {
                                            "GPS TRACKER READY"
                                        },
                                        color = if (isDark) AstraLime else Color(0xFF3E7017),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${workouts.size} Sessions",
                                        color = secondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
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

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = if (isLiveRunning) {
                                    "${profile?.displayName ?: "Athlete"} is on a ${liveSession.activityType}."
                                } else {
                                    "Let's get moving • ${String.format(Locale.US, "%.2f KM", totalDistanceKm)} covered"
                                },
                                color = text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("total_distance_text")
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = secondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${totalDurationMin}m total",
                                        color = secondary,
                                        fontSize = 12.sp
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = if (isDark) AstraLime else Color(0xFF3E7017),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "$totalSteps steps • Real Map",
                                        color = secondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onStartWorkoutClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) AstraLime else Color(0xFF141414),
                            contentColor = if (isDark) Color.Black else Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_workout_button")
                    ) {
                        Text(
                            text = if (liveSession.trackerState == ActiveTrackerState.IDLE) {
                                "Start Workout or Log Activity"
                            } else {
                                "Open Active ${liveSession.activityType} Tracker"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Start Workout",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2x2 Animated Segmented Ring Metric Cards
        StaggeredSection(delayMillis = 120) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SegmentedRingMetricCard(
                        percentage = distancePct,
                        title = "Activity Goal",
                        subtitle = String.format(Locale.US, "%.1f / %.0f km", totalDistanceKm, distanceGoal),
                        cardBg = if (isDark) Color(0xFF1E2D24) else Color(0xFFB5DEC8),
                        contentColor = if (isDark) Color(0xFFB8F3D2) else Color(0xFF14281D),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_distance_goal")
                    )
                    SegmentedRingMetricCard(
                        percentage = caloriePct,
                        title = "Energy Burn",
                        subtitle = "$totalCalories / $calorieGoal kcal",
                        cardBg = if (isDark) Color(0xFF31231C) else Color(0xFFF7B186),
                        contentColor = if (isDark) Color(0xFFFFC9A8) else Color(0xFF2B170C),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_calories")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SegmentedRingMetricCard(
                        percentage = focusSatisfactionPct,
                        title = "Focus Balance",
                        subtitle = "${selectedCategoryIds.size} active cards",
                        cardBg = if (isDark) Color(0xFF262235) else Color(0xFFCBBDF2),
                        contentColor = if (isDark) Color(0xFFDCD2FF) else Color(0xFF1E1733),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_steps")
                    )
                    SegmentedRingMetricCard(
                        percentage = wellnessIndexPct,
                        title = "Wellness Index",
                        subtitle = "${workouts.size} workouts • ${totalDurationMin}m",
                        cardBg = if (isDark) Color(0xFF332026) else Color(0xFFF3A7B8),
                        contentColor = if (isDark) Color(0xFFFFC4D1) else Color(0xFF2E1219),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_workouts")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Stoic-style 3-column Monochrome Personalizable Focus & Activity Selector Grid
        StaggeredSection(delayMillis = 180) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Personalize Your Focus & Activities",
                            color = text,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap cards to select • Tap + to create your own • Tap Personalize to edit",
                            color = secondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                PersonalizeCategoryGrid(
                    tiles = categoryTiles,
                    selectedIds = selectedCategoryIds,
                    isEditMode = isCategoryEditMode,
                    isDark = isDark,
                    onToggleTile = onToggleCategory,
                    onToggleEditMode = onToggleCategoryEditMode,
                    onAddCustomTile = onAddCustomCategory,
                    onRemoveTile = onRemoveCategory,
                    onContinueAction = onStartWorkoutClick
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun WeekDayCalendarStrip(
    isDark: Boolean,
    text: Color,
    secondary: Color
) {
    val calendar = remember { Calendar.getInstance() }
    val todayDayOfWeek = remember { calendar.get(Calendar.DAY_OF_WEEK) }
    val dayNames = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")

    val weekDays = remember {
        val tempCal = Calendar.getInstance()
        tempCal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        (0..6).map { idx ->
            val dayNum = tempCal.get(Calendar.DAY_OF_MONTH)
            val dow = idx + 1
            tempCal.add(Calendar.DAY_OF_MONTH, 1)
            Triple(dayNames[idx], dayNum, dow == todayDayOfWeek)
        }
    }

    var selectedIndex by remember {
        mutableIntStateOf(weekDays.indexOfFirst { it.third }.coerceAtLeast(0))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        weekDays.forEachIndexed { idx, (label, dateNum, _) ->
            val isSelected = idx == selectedIndex
            val pillBorderColor by animateColorAsState(
                targetValue = if (isSelected) {
                    if (isDark) AstraLime else Color(0xFF141414)
                } else {
                    Color.Transparent
                },
                animationSpec = tween(220),
                label = "dayBorder"
            )
            val circleBg by animateColorAsState(
                targetValue = if (isSelected) {
                    if (isDark) AstraLime else Color(0xFF141414)
                } else {
                    Color.Transparent
                },
                animationSpec = tween(220),
                label = "dayBg"
            )
            val pillScale by animateFloatAsState(
                targetValue = if (isSelected) 1.06f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "dayScale"
            )

            Column(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = pillScale
                        scaleY = pillScale
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, pillBorderColor, RoundedCornerShape(24.dp))
                    .clickable { selectedIndex = idx }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = label,
                    color = if (isSelected) text else secondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(circleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dateNum.toString(),
                        color = if (isSelected) {
                            if (isDark) Color.Black else Color.White
                        } else {
                            text
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentedRingMetricCard(
    percentage: Int,
    title: String,
    subtitle: String,
    cardBg: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    val animatedProgress by animateFloatAsState(
        targetValue = if (revealed) (percentage / 100f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "ringProgress"
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedIntText(
                    targetValue = percentage,
                    suffix = "%",
                    color = contentColor,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                // Animated Segmented Circular Ring Gauge
                Canvas(modifier = Modifier.size(34.dp)) {
                    val strokeW = 4.5.dp.toPx()
                    val segments = 8
                    val sweepPerSeg = 360f / segments - 10f
                    val activeFloat = animatedProgress * segments

                    for (i in 0 until segments) {
                        val startAngle = -90f + i * (360f / segments)
                        drawArc(
                            color = contentColor.copy(alpha = 0.22f),
                            startAngle = startAngle,
                            sweepAngle = sweepPerSeg,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                        val segFill = (activeFloat - i).coerceIn(0f, 1f)
                        if (segFill > 0.02f) {
                            drawArc(
                                color = contentColor,
                                startAngle = startAngle,
                                sweepAngle = sweepPerSeg * segFill,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = contentColor.copy(alpha = 0.78f),
                fontSize = 11.sp
            )
        }
    }
}
