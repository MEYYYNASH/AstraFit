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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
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
import androidx.compose.runtime.mutableStateOf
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
import com.meyastra.astrafit.data.database.WorkoutEntity
import com.meyastra.astrafit.data.models.CustomCategoryTile
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.ui.components.AnimatedIntText
import com.meyastra.astrafit.ui.components.AnimatedProgressRing
import com.meyastra.astrafit.ui.components.LivePulseDot
import com.meyastra.astrafit.ui.components.ShimmerBox
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.components.TrainingFocusEditSheet
import com.meyastra.astrafit.ui.components.WeeklyDistanceAndCaloriesBarChartCard
import com.meyastra.astrafit.ui.components.iconForCategoryKey
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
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

private data class QuickLaunchSport(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val QuickLaunchSports = listOf(
    QuickLaunchSport("Running", "Running", "GPS · Pace", Icons.Outlined.DirectionsRun),
    QuickLaunchSport("Cycling", "Cycling", "Speed · Route", Icons.Outlined.DirectionsBike),
    QuickLaunchSport("Walking", "Walking", "Steps · Distance", Icons.Outlined.DirectionsWalk),
    QuickLaunchSport("Gym", "Gym", "Sets · Rest Timer", Icons.Outlined.FitnessCenter)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    background: Color,
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    workouts: List<WorkoutSession>,
    savedSpeedWorkouts: List<WorkoutEntity> = emptyList(),
    speedSettings: SpeedSettings = SpeedSettings(),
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
    onQuickLaunchActivity: (String) -> Unit = {},
    onStartWorkoutClick: () -> Unit,
    onOpenLiveMapClick: () -> Unit,
    onOpenSavedRoute: (String) -> Unit = {}
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    var showFocusSheet by remember { mutableStateOf(false) }

    val totalDistanceKm = workouts.sumOf { it.distanceKm } + liveSession.distanceKm
    val totalCalories = workouts.sumOf { it.caloriesKcal } + liveSession.caloriesKcal
    val totalDurationMin = workouts.sumOf { it.durationMinutes } + (liveSession.elapsedSeconds / 60L)
    val totalSteps = workouts.sumOf { it.stepsCount } + liveSession.stepsCount

    val topSpeedKmh = remember(savedSpeedWorkouts, liveSession.maxSpeedKmh) {
        maxOf(
            savedSpeedWorkouts.maxOfOrNull { it.maximumSpeed } ?: 0.0,
            liveSession.maxSpeedKmh
        )
    }

    val distanceGoal = (profile?.weeklyDistanceGoalKm ?: 25.0).coerceAtLeast(1.0)
    val calorieGoal = (profile?.weeklyCalorieGoalKcal ?: 2000L).coerceAtLeast(100L)
    val durationGoalMin = 180L
    val sessionsGoal = 5

    val distancePct = ((totalDistanceKm / distanceGoal) * 100).toInt().coerceIn(0, 100)
    val caloriePct = ((totalCalories.toDouble() / calorieGoal.toDouble()) * 100).toInt().coerceIn(0, 100)
    val durationPct = ((totalDurationMin.toDouble() / durationGoalMin.toDouble()) * 100).toInt().coerceIn(0, 100)
    val sessionsPct = ((workouts.size.toDouble() / sessionsGoal.toDouble()) * 100).toInt().coerceIn(0, 100)

    val isLiveActive = liveSession.trackerState != ActiveTrackerState.IDLE
    val isLiveRunning = liveSession.trackerState == ActiveTrackerState.RUNNING
    val athleteFirstName = (profile?.displayName ?: "Athlete").substringBefore(" ")

    val activeDayIndices = remember(workouts, savedSpeedWorkouts) {
        computeActiveWeekDayIndices(workouts, savedSpeedWorkouts)
    }

    if (showFocusSheet) {
        TrainingFocusEditSheet(
            tiles = categoryTiles,
            selectedIds = selectedCategoryIds,
            isEditMode = isCategoryEditMode,
            isDark = isDark,
            onToggleTile = onToggleCategory,
            onToggleEditMode = onToggleCategoryEditMode,
            onAddCustomTile = onAddCustomCategory,
            onRemoveTile = onRemoveCategory,
            onDismiss = { showFocusSheet = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("home_screen_column")
    ) {
        // 1. Header + Activity-Aware Week Strip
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
                            text = "${strings.homeWelcomeBack} $athleteFirstName",
                            color = text,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isLiveRunning) palette.accent else card
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isLiveRunning) {
                                LivePulseDot(
                                    color = palette.onAccent,
                                    isPulsing = true,
                                    dotSize = 7.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.homeLiveBadge,
                                    color = palette.onAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                )
                            } else {
                                Text(
                                    text = "${activeDayIndices.size}${strings.homeActiveDaysSuffix}",
                                    color = text,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                WeekDayCalendarStrip(
                    activeDayIndices = activeDayIndices,
                    text = text,
                    secondary = secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. Hero Performance / Live Session Card
        StaggeredSection(delayMillis = 50) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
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
                                color = palette.accentText,
                                isPulsing = isLiveRunning,
                                dotSize = 7.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isLiveRunning -> "LIVE ${liveSession.activityType.uppercase()}"
                                    isLiveActive -> "PAUSED ${liveSession.activityType.uppercase()}"
                                    else -> strings.homeTrainingOverview
                                },
                                color = secondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                        }

                        if (topSpeedKmh > 0.5) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Speed,
                                        contentDescription = "Top Speed",
                                        tint = palette.accentText,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = SpeedCalculator.formatSpeedWithUnit(topSpeedKmh, speedSettings.speedUnit),
                                        color = text,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "${workouts.size} ${strings.homeSessionsSuffix}",
                                color = secondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isLiveActive) {
                            "${SpeedCalculator.formatSpeedWithUnit(liveSession.currentSpeedKmh, speedSettings.speedUnit)} · ${String.format(Locale.US, "%.2f km", liveSession.distanceKm)}"
                        } else {
                            String.format(Locale.US, "%.2f %s", totalDistanceKm, strings.homeTotalKmSuffix)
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onStartWorkoutClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("start_workout_button")
                        ) {
                            Text(
                                text = if (!isLiveActive) {
                                    strings.homeStartLiveWorkout
                                } else {
                                    strings.homeOpenActiveTracker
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

                        Surface(
                            onClick = onOpenLiveMapClick,
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surfaceVariant,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("home_open_map_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Map,
                                    contentDescription = "Open GPS Map",
                                    tint = text,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 3. Quick-Start Sport Launcher (Replaces the cluttered 19-tile lifestyle grid)
        val localizedQuickSports = remember(strings) {
            listOf(
                QuickLaunchSport("Running", strings.sportRunning, strings.sportRunningSub, Icons.Outlined.DirectionsRun),
                QuickLaunchSport("Cycling", strings.sportCycling, strings.sportCyclingSub, Icons.Outlined.DirectionsBike),
                QuickLaunchSport("Walking", strings.sportWalking, strings.sportWalkingSub, Icons.Outlined.DirectionsWalk),
                QuickLaunchSport("Gym", strings.sportGym, strings.sportGymSub, Icons.Outlined.FitnessCenter)
            )
        }
        StaggeredSection(delayMillis = 90) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.homeQuickStartTitle,
                        color = text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.homeQuickStartSubtitle,
                        color = secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    localizedQuickSports.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { sport ->
                                val isActiveSport = isLiveActive &&
                                    liveSession.activityType.equals(sport.id, ignoreCase = true)
                                QuickStartSportCard(
                                    sport = sport,
                                    isActiveSession = isActiveSport,
                                    card = card,
                                    text = text,
                                    secondary = secondary,
                                    onClick = { onQuickLaunchActivity(sport.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 4. Compact 2x2 Weekly Goals
        StaggeredSection(delayMillis = 130) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.homeWeeklyGoalsTitle,
                    color = text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PastelGoalRingTile(
                        percentage = distancePct,
                        title = strings.goalDistance,
                        subtitle = String.format(Locale.US, "%.1f / %.0f km", totalDistanceKm, distanceGoal),
                        cardBg = if (isDark) PastelMintDark else PastelMintLight,
                        inkColor = if (isDark) PastelMintInkDark else PastelMintInkLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_distance_goal")
                    )
                    PastelGoalRingTile(
                        percentage = caloriePct,
                        title = strings.goalEnergy,
                        subtitle = "$totalCalories / $calorieGoal kcal",
                        cardBg = if (isDark) PastelPeachDark else PastelPeachLight,
                        inkColor = if (isDark) PastelPeachInkDark else PastelPeachInkLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_calories")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PastelGoalRingTile(
                        percentage = durationPct,
                        title = strings.goalActiveTime,
                        subtitle = "$totalDurationMin / $durationGoalMin min",
                        cardBg = if (isDark) PastelLilacDark else PastelLilacLight,
                        inkColor = if (isDark) PastelLilacInkDark else PastelLilacInkLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_steps")
                    )
                    PastelGoalRingTile(
                        percentage = sessionsPct,
                        title = strings.goalConsistency,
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

        Spacer(modifier = Modifier.height(22.dp))

        // 4b. Weekly Distance & Calories Burned Bar Chart
        StaggeredSection(delayMillis = 150) {
            WeeklyDistanceAndCaloriesBarChartCard(
                workouts = workouts,
                savedSpeedWorkouts = savedSpeedWorkouts,
                liveSession = liveSession,
                weeklyDistanceGoalKm = distanceGoal,
                weeklyCalorieGoalKcal = calorieGoal,
                card = card,
                text = text,
                secondary = secondary,
                isDark = isDark
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 5. Recent Sessions
        StaggeredSection(delayMillis = 170) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.homeRecentSessions,
                        color = text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (workouts.isEmpty()) strings.homeNoLogsYet else "Latest ${workouts.take(4).size}",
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
                            shape = RoundedCornerShape(24.dp),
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
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DirectionsRun,
                                        contentDescription = null,
                                        tint = palette.onAccent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.homeReadyFirstSessionTitle,
                                        color = text,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = strings.homeReadyFirstSessionSub,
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

        Spacer(modifier = Modifier.height(22.dp))

        // 6. Compact Training Focus Bar (opens clean Bottom Sheet on Edit — zero Home clutter!)
        StaggeredSection(delayMillis = 210) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = card),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_training_focus_card")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.homeTrainingFocusTitle,
                                color = text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.homeTrainingFocusSub,
                                color = secondary,
                                fontSize = 11.sp
                            )
                        }

                        Surface(
                            onClick = { showFocusSheet = true },
                            shape = RoundedCornerShape(50),
                            color = palette.surfaceVariant,
                            modifier = Modifier.testTag("home_edit_training_focus_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit training focus",
                                    tint = text,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = strings.actionEdit,
                                    color = text,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val selectedTiles = remember(categoryTiles, selectedCategoryIds) {
                        categoryTiles.filter { it.id in selectedCategoryIds }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectedTiles.forEach { tile ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = iconForCategoryKey(tile.iconKey),
                                        contentDescription = tile.title,
                                        tint = palette.accentText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.sportDisplayName(tile.title),
                                        color = text,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(108.dp))
    }
}

@Composable
private fun QuickStartSportCard(
    sport: QuickLaunchSport,
    isActiveSession: Boolean,
    card: Color,
    text: Color,
    secondary: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAstraPalette.current
    val containerColor = if (isActiveSession) palette.selectedTileBg else card
    val titleColor = if (isActiveSession) palette.selectedTileLabel else text
    val subtitleColor = if (isActiveSession) palette.selectedTileLabel.copy(alpha = 0.72f) else secondary
    val iconTint = if (isActiveSession) palette.selectedTileIcon else palette.accentText
    val badgeBg = if (isActiveSession) Color.White.copy(alpha = 0.12f) else palette.surfaceVariant

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        shadowElevation = if (isActiveSession) 3.dp else 0.dp,
        modifier = modifier.testTag("home_quick_start_${sport.id.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = sport.icon,
                    contentDescription = sport.title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sport.title,
                    color = titleColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isActiveSession) "Active now" else sport.subtitle,
                    color = subtitleColor,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun computeActiveWeekDayIndices(
    workouts: List<WorkoutSession>,
    speedWorkouts: List<WorkoutEntity>
): Set<Int> {
    val now = Calendar.getInstance()
    val currentWeek = now.get(Calendar.WEEK_OF_YEAR)
    val currentYear = now.get(Calendar.YEAR)
    val result = mutableSetOf<Int>()
    val cal = Calendar.getInstance()

    workouts.forEach { session ->
        val millis = session.createdAt?.toDate()?.time ?: return@forEach
        cal.timeInMillis = millis
        if (cal.get(Calendar.WEEK_OF_YEAR) == currentWeek && cal.get(Calendar.YEAR) == currentYear) {
            result.add(cal.get(Calendar.DAY_OF_WEEK) - 1)
        }
    }
    speedWorkouts.forEach { entity ->
        if (entity.startTime <= 0L) return@forEach
        cal.timeInMillis = entity.startTime
        if (cal.get(Calendar.WEEK_OF_YEAR) == currentWeek && cal.get(Calendar.YEAR) == currentYear) {
            result.add(cal.get(Calendar.DAY_OF_WEEK) - 1)
        }
    }
    return result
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
    val palette = LocalAstraPalette.current
    val icon = when (session.activityType.lowercase()) {
        "running" -> Icons.Outlined.DirectionsRun
        "gym" -> Icons.Outlined.FitnessCenter
        "cycling" -> Icons.Outlined.DirectionsBike
        else -> Icons.Outlined.DirectionsWalk
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = card),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = session.activityType,
                    tint = palette.accentText,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title.ifBlank { "${session.activityType} Session" },
                    color = text,
                    fontSize = 14.sp,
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
                    color = palette.accent,
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = "View saved map route",
                            tint = palette.onAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Map",
                            color = palette.onAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = palette.surfaceVariant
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
    activeDayIndices: Set<Int>,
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
            val weekPalette = LocalAstraPalette.current
            val isSelected = idx == selectedIndex
            val hasActivity = idx in activeDayIndices
            val colorSpec = if (reducedMotion) snap<Color>() else tween(200)
            val pillBorderColor by animateColorAsState(
                targetValue = if (isSelected) weekPalette.selectedTileBg else Color.Transparent,
                animationSpec = colorSpec,
                label = "dayBorder"
            )
            val circleBg by animateColorAsState(
                targetValue = if (isSelected) weekPalette.selectedTileBg else Color.Transparent,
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
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.2.dp, pillBorderColor, RoundedCornerShape(22.dp))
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
                        color = if (isSelected) weekPalette.selectedTileLabel else text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasActivity) weekPalette.accentText
                            else Color.Transparent
                        )
                )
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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                    color = inkColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                AnimatedProgressRing(
                    progress = percentage / 100f,
                    size = 36.dp,
                    strokeWidth = 4.dp,
                    activeColor = inkColor,
                    trackColor = inkColor.copy(alpha = 0.18f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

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
