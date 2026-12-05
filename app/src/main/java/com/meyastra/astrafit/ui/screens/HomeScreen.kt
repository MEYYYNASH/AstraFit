package com.meyastra.astrafit.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.models.CustomCategoryTile
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.ui.components.AnimatedIntText
import com.meyastra.astrafit.ui.components.AnimatedProgressRing
import com.meyastra.astrafit.ui.components.LivePulseDot
import com.meyastra.astrafit.ui.components.PersonalizeCategoryGrid
import com.meyastra.astrafit.ui.components.ShimmerBox
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.ui.theme.PastelLilacDark
import com.meyastra.astrafit.ui.theme.PastelLilacInkDark
import com.meyastra.astrafit.ui.theme.PastelLilacInkLight
import com.meyastra.astrafit.ui.theme.PastelLilacLight
import com.meyastra.astrafit.ui.theme.PastelMintDark
import com.meyastra.astrafit.ui.theme.PastelMintInkDark
import com.meyastra.astrafit.ui.theme.PastelMintInkLight
import com.meyastra.astrafit.ui.theme.PastelMintLight
import com.meyastra.astrafit.ui.theme.PastelPeachDark
import com.meyastra.astrafit.ui.theme.PastelPeachInkDark
import com.meyastra.astrafit.ui.theme.PastelPeachInkLight
import com.meyastra.astrafit.ui.theme.PastelPeachLight
import com.meyastra.astrafit.ui.theme.PastelRoseDark
import com.meyastra.astrafit.ui.theme.PastelRoseInkDark
import com.meyastra.astrafit.ui.theme.PastelRoseInkLight
import com.meyastra.astrafit.ui.theme.PastelRoseLight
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
    isWorkoutsLoading: Boolean = false,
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
    onOpenLiveMapClick: () -> Unit,
    onOpenSavedRoute: (String) -> Unit = {}
) {
    val totalDistanceKm = workouts.sumOf { it.distanceKm } + liveSession.distanceKm
    val totalCalories = workouts.sumOf { it.caloriesKcal } + liveSession.caloriesKcal
    val totalDurationMin = workouts.sumOf { it.durationMinutes } + (liveSession.elapsedSeconds / 60L)
    val totalSteps = workouts.sumOf { it.stepsCount } + liveSession.stepsCount

    val distanceGoal = (profile?.weeklyDistanceGoalKm ?: 25.0).coerceAtLeast(1.0)
    val calorieGoal = (profile?.weeklyCalorieGoalKcal ?: 2000L).coerceAtLeast(100L)
    val durationGoalMin = 180L
    val sessionsGoal = 5

    val distancePct = ((totalDistanceKm / distanceGoal) * 100).toInt().coerceIn(0, 100)
    val caloriePct = ((totalCalories.toDouble() / calorieGoal.toDouble()) * 100).toInt().coerceIn(0, 100)
    val durationPct = ((totalDurationMin.toDouble() / durationGoalMin.toDouble()) * 100).toInt().coerceIn(0, 100)
    val sessionsPct = ((workouts.size.toDouble() / sessionsGoal.toDouble()) * 100).toInt().coerceIn(0, 100)

    val isLiveRunning = liveSession.trackerState == ActiveTrackerState.RUNNING
    val athleteFirstName = (profile?.displayName ?: "Athlete").substringBefore(" ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("home_screen_column")
    ) {
        // Header + Week Strip
        StaggeredSection(delayMillis = 0) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ASTRAFIT",
                            color = secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Welcome back, $athleteFirstName",
                            color = text,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isDark) Color(0xFF171A15) else Color.White
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f km", totalDistanceKm),
                            color = text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                WeekDayCalendarStrip(
                    isDark = isDark,
                    text = text,
                    secondary = secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Today Summary Card (28dp)
        StaggeredSection(delayMillis = 60) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenLiveMapClick)
                    .testTag("todays_activity_card"),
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LivePulseDot(
                                color = if (isDark) AstraLime else Color(0xFF4F7313),
                                isPulsing = isLiveRunning,
                                dotSize = 7.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isLiveRunning) "LIVE GPS TRACK" else "TODAY SUMMARY",
                                color = secondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                        }

                        Text(
                            text = "${workouts.size} sessions",
                            color = secondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isLiveRunning) {
                            "${liveSession.activityType} in progress"
                        } else {
                            String.format(Locale.US, "%.2f km covered", totalDistanceKm)
                        },
                        color = text,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("total_distance_text")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TodayMetricPill(
                            icon = Icons.Outlined.Schedule,
                            label = "${totalDurationMin} min",
                            text = text,
                            secondary = secondary
                        )
                        TodayMetricPill(
                            icon = Icons.Outlined.LocalFireDepartment,
                            label = "$totalCalories kcal",
                            text = text,
                            secondary = secondary
                        )
                        TodayMetricPill(
                            icon = Icons.Outlined.Place,
                            label = "$totalSteps steps",
                            text = text,
                            secondary = secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onStartWorkoutClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AstraLime,
                            contentColor = Color(0xFF121411)
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_workout_button")
                    ) {
                        Text(
                            text = if (liveSession.trackerState == ActiveTrackerState.IDLE) {
                                "Start Activity"
                            } else {
                                "Open Active ${liveSession.activityType}"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Start Activity",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4 Pastel Goal Tiles (Mint, Peach, Lilac, Rose) with Animated Progress Rings
        StaggeredSection(delayMillis = 110) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PastelGoalRingTile(
                        percentage = distancePct,
                        title = "Distance Goal",
                        subtitle = String.format(Locale.US, "%.1f / %.0f km", totalDistanceKm, distanceGoal),
                        cardBg = if (isDark) PastelMintDark else PastelMintLight,
                        inkColor = if (isDark) PastelMintInkDark else PastelMintInkLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_distance_goal")
                    )
                    PastelGoalRingTile(
                        percentage = caloriePct,
                        title = "Energy Burn",
                        subtitle = "$totalCalories / $calorieGoal kcal",
                        cardBg = if (isDark) PastelPeachDark else PastelPeachLight,
                        inkColor = if (isDark) PastelPeachInkDark else PastelPeachInkLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_calories")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PastelGoalRingTile(
                        percentage = durationPct,
                        title = "Active Time",
                        subtitle = "$totalDurationMin / $durationGoalMin min",
                        cardBg = if (isDark) PastelLilacDark else PastelLilacLight,
                        inkColor = if (isDark) PastelLilacInkDark else PastelLilacInkLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_steps")
                    )
                    PastelGoalRingTile(
                        percentage = sessionsPct,
                        title = "Weekly Rhythm",
                        subtitle = "${workouts.size} / $sessionsGoal sessions",
                        cardBg = if (isDark) PastelRoseDark else PastelRoseLight,
                        inkColor = if (isDark) PastelRoseInkDark else PastelRoseInkLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_workouts")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recent Sessions
        StaggeredSection(delayMillis = 160) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Sessions",
                        color = text,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (workouts.isEmpty()) "No logs yet" else "Latest ${workouts.take(4).size}",
                        color = secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                when {
                    isWorkoutsLoading -> {
                        repeat(2) {
                            ShimmerBox(
                                isDark = isDark,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                            )
                        }
                    }

                    workouts.isEmpty() -> {
                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = card),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(AstraLime),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DirectionsRun,
                                        contentDescription = null,
                                        tint = Color(0xFF121411),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "No sessions recorded yet",
                                        color = text,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Tap the + button below or start a live GPS track.",
                                        color = secondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        workouts.take(4).forEach { session ->
                            RecentSessionRowCard(
                                session = session,
                                card = card,
                                text = text,
                                secondary = secondary,
                                isDark = isDark,
                                onClick = {
                                    if (session.routeSummary.isNotBlank()) {
                                        onOpenSavedRoute(session.id)
                                    } else {
                                        onStartWorkoutClick()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Focus Pillars Grid
        StaggeredSection(delayMillis = 200) {
            Column {
                Text(
                    text = "Focus & Activities",
                    color = text,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select tiles to tailor your training and coaching.",
                    color = secondary,
                    fontSize = 12.sp
                )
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
private fun TodayMetricPill(
    icon: ImageVector,
    label: String,
    text: Color,
    secondary: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = secondary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun RecentSessionRowCard(
    session: WorkoutSession,
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val icon = when (session.activityType.lowercase()) {
        "running" -> Icons.Outlined.DirectionsRun
        "gym" -> Icons.Outlined.FitnessCenter
        "cycling" -> Icons.Outlined.DirectionsBike
        else -> Icons.Outlined.DirectionsWalk
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = card),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF232820) else Color(0xFFF1F4EC)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = session.activityType,
                    tint = if (isDark) AstraLime else Color(0xFF121411),
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title.ifBlank { "${session.activityType} Session" },
                    color = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(session.activityType)
                        if (session.distanceKm > 0.0) {
                            append(String.format(Locale.US, " · %.2f km", session.distanceKm))
                        }
                        append(" · ${session.durationMinutes} min")
                        if (session.stepsCount > 0L) {
                            append(" · ${session.stepsCount} steps")
                        }
                    },
                    color = secondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (session.routeSummary.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AstraLime,
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = "View saved map route",
                            tint = Color(0xFF121411),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Map",
                            color = Color(0xFF121411),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (isDark) Color(0xFF232820) else Color(0xFFF2F5ED)
            ) {
                Text(
                    text = "${session.caloriesKcal} kcal",
                    color = text,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun WeekDayCalendarStrip(
    isDark: Boolean,
    text: Color,
    secondary: Color
) {
    val reducedMotion = rememberReducedMotion()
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
            val colorSpec = if (reducedMotion) snap<Color>() else tween(200)
            val pillBorderColor by animateColorAsState(
                targetValue = if (isSelected) {
                    if (isDark) AstraLime else Color(0xFF121411)
                } else {
                    Color.Transparent
                },
                animationSpec = colorSpec,
                label = "dayBorder"
            )
            val circleBg by animateColorAsState(
                targetValue = if (isSelected) {
                    if (isDark) AstraLime else Color(0xFF121411)
                } else {
                    Color.Transparent
                },
                animationSpec = colorSpec,
                label = "dayBg"
            )
            val pillScale by animateFloatAsState(
                targetValue = if (isSelected) 1.04f else 1f,
                animationSpec = if (reducedMotion) snap() else spring(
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
                    .border(1.2.dp, pillBorderColor, RoundedCornerShape(24.dp))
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
                            if (isDark) Color(0xFF121411) else Color.White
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
private fun PastelGoalRingTile(
    percentage: Int,
    title: String,
    subtitle: String,
    cardBg: Color,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedIntText(
                    targetValue = percentage,
                    suffix = "%",
                    color = inkColor,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                AnimatedProgressRing(
                    progress = percentage / 100f,
                    size = 38.dp,
                    strokeWidth = 4.5.dp,
                    activeColor = inkColor,
                    trackColor = inkColor.copy(alpha = 0.18f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                color = inkColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = inkColor.copy(alpha = 0.76f),
                fontSize = 11.sp
            )
        }
    }
}
