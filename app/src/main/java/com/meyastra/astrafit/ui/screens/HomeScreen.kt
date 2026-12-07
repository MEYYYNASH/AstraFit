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
import androidx.compose.material.icons.outlined.History
import androidx.compose.ui.graphics.Brush
import com.meyastra.astrafit.ui.components.AnimalStaggerBlock
import com.meyastra.astrafit.ui.components.AnimalStyleCard
import com.meyastra.astrafit.ui.components.AnimalVectorFace
import com.meyastra.astrafit.ui.components.AppTab
import com.meyastra.astrafit.ui.components.AstraGlassCard
import com.meyastra.astrafit.ui.components.AstraIconType
import com.meyastra.astrafit.ui.components.AstraLineIcon
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.theme.GoalCardFill
import com.meyastra.astrafit.ui.theme.LocalAnimalStyle
import com.meyastra.astrafit.ui.theme.LocalAstraMascot
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import java.text.SimpleDateFormat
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
    customNickname: String = "",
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
    val tokens = LocalAnimalStyle.current
    val strings = LocalAstraStrings.current
    val activeMascot = LocalAstraMascot.current
    val isKhmer = strings.language == AstraLanguage.KHMER
    var showFocusSheet by remember { mutableStateOf(false) }

    // 0 = Last 7 days ending Today; 1 = Previous 7 days (100% free)
    var calendarWindowOffset by remember { mutableIntStateOf(0) }
    val sevenDaySlots = remember(calendarWindowOffset) {
        buildRollingSevenDaySlots(windowOffsetWeeks = calendarWindowOffset)
    }
    val todayKey = remember {
        val now = Calendar.getInstance()
        "${now.get(Calendar.YEAR)}-${now.get(Calendar.DAY_OF_YEAR)}"
    }
    var selectedDayKey by remember(calendarWindowOffset) {
        mutableStateOf(sevenDaySlots.lastOrNull()?.dayKey ?: todayKey)
    }
    val selectedDaySlot = remember(sevenDaySlots, selectedDayKey) {
        sevenDaySlots.firstOrNull { it.dayKey == selectedDayKey } ?: sevenDaySlots.last()
    }

    val activeDayKeys = remember(workouts, savedSpeedWorkouts, todayKey) {
        computeActiveDayKeys(workouts, savedSpeedWorkouts, todayKey)
    }
    val activeDaysInLastSevenCount = remember(activeDayKeys) {
        val last7 = buildRollingSevenDaySlots(0).map { it.dayKey }.toSet()
        activeDayKeys.count { it in last7 }
    }

    // Filter workouts to the selected calendar day so clicking another day only shows that day's runs!
    val selectedDayWorkouts = remember(workouts, selectedDaySlot, todayKey) {
        workouts.filter { session ->
            val millis = session.createdAt?.toDate()?.time
            if (millis == null) {
                selectedDaySlot.dayKey == todayKey
            } else {
                dayKeyForMillis(millis) == selectedDaySlot.dayKey
            }
        }
    }
    val selectedDaySpeedWorkouts = remember(savedSpeedWorkouts, selectedDaySlot) {
        savedSpeedWorkouts.filter { entity ->
            entity.startTime > 0L && dayKeyForMillis(entity.startTime) == selectedDaySlot.dayKey
        }
    }

    val includeLiveOnSelectedDay = selectedDaySlot.isToday
    val selectedDayDistanceKm = selectedDayWorkouts.sumOf { it.distanceKm } +
        (if (includeLiveOnSelectedDay) liveSession.distanceKm else 0.0)
    val selectedDayCalories = selectedDayWorkouts.sumOf { it.caloriesKcal } +
        (if (includeLiveOnSelectedDay) liveSession.caloriesKcal else 0L)
    val selectedDayDurationMin = selectedDayWorkouts.sumOf { it.durationMinutes } +
        (if (includeLiveOnSelectedDay) (liveSession.elapsedSeconds / 60L) else 0L)
    val selectedDaySteps = selectedDayWorkouts.sumOf { it.stepsCount } +
        (if (includeLiveOnSelectedDay) liveSession.stepsCount else 0L)

    // Weekly totals for the 2x2 Weekly Goal Ring tiles
    val totalDistanceKm = workouts.sumOf { it.distanceKm } + liveSession.distanceKm
    val totalCalories = workouts.sumOf { it.caloriesKcal } + liveSession.caloriesKcal
    val totalDurationMin = workouts.sumOf { it.durationMinutes } + (liveSession.elapsedSeconds / 60L)

    val topSpeedKmh = remember(selectedDaySpeedWorkouts, liveSession.maxSpeedKmh, includeLiveOnSelectedDay) {
        maxOf(
            selectedDaySpeedWorkouts.maxOfOrNull { it.maximumSpeed } ?: 0.0,
            if (includeLiveOnSelectedDay) liveSession.maxSpeedKmh else 0.0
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
    val resolvedName = customNickname.trim().ifBlank {
        profile?.displayName?.trim().orEmpty().ifBlank { "Athlete" }
    }
    val athleteFirstName = resolvedName.substringBefore(" ")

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
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("home_screen_column")
    ) {
        // 1. Unified Companion Welcome Header + Real 7-Day Rolling Calendar Strip
        AnimalStaggerBlock(index = 0) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("animal_mascot_banner_home"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.tintColor)
                            .then(
                                if (tokens.borderWidth > 0.dp) {
                                    Modifier.border(
                                        1.dp,
                                        tokens.borderColor.copy(alpha = 0.45f),
                                        RoundedCornerShape(16.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimalVectorFace(
                            animal = tokens.id,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.homeWelcomeBack} $athleteFirstName",
                            color = text,
                            fontSize = 22.sp,
                            fontWeight = tokens.headingWeight,
                            fontFamily = tokens.headingFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tokens.homeSpeechLine,
                            color = secondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = tokens.bodyFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isLiveRunning) palette.accent else tokens.tintColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isLiveRunning) {
                                LivePulseDot(
                                    color = palette.onAccent,
                                    isPulsing = true,
                                    dotSize = 7.dp
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = strings.homeLiveBadge,
                                    color = palette.onAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                )
                            } else {
                                Text(
                                    text = "$activeDaysInLastSevenCount${strings.homeActiveDaysSuffix}",
                                    color = text,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = tokens.bodyFont
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Selected Day Indicator + "> 7 Days (ក្រោយ 7 ថ្ងៃ)" PRO History Archive Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (selectedDaySlot.isToday) {
                                if (isKhmer) "ថ្ងៃនេះ · ${selectedDaySlot.fullLabel}" else "TODAY · ${selectedDaySlot.fullLabel.uppercase()}"
                            } else {
                                selectedDaySlot.fullLabel.uppercase()
                            },
                            color = if (selectedDaySlot.isToday) palette.accentText else text,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        )
                        if (!selectedDaySlot.isToday || calendarWindowOffset > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                onClick = {
                                    calendarWindowOffset = 0
                                    selectedDayKey = todayKey
                                },
                                shape = RoundedCornerShape(50),
                                color = palette.accent.copy(alpha = 0.16f),
                                modifier = Modifier.testTag("home_calendar_back_to_today_btn")
                            ) {
                                Text(
                                    text = if (isKhmer) "ត្រឡប់ទៅថ្ងៃនេះ" else "Back to Today",
                                    color = palette.accentText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            calendarWindowOffset = if (calendarWindowOffset == 0) 1 else 0
                        },
                        shape = RoundedCornerShape(50),
                        color = if (calendarWindowOffset > 0) {
                            palette.accent
                        } else {
                            palette.surfaceVariant
                        },
                        modifier = Modifier.testTag("home_older_than_7_days_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "Previous 7 days",
                                tint = if (calendarWindowOffset > 0) palette.onAccent else palette.accentText,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    calendarWindowOffset > 0 -> if (isKhmer) "សប្តាហ៍មុន" else "Previous 7d"
                                    else -> if (isKhmer) "មើលថ្ងៃចាស់ៗ" else "Earlier 7d"
                                },
                                color = if (calendarWindowOffset > 0) palette.onAccent else text,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                WeekDayCalendarStrip(
                    daySlots = sevenDaySlots,
                    selectedDayKey = selectedDaySlot.dayKey,
                    activeDayKeys = activeDayKeys,
                    isKhmer = isKhmer,
                    text = text,
                    secondary = secondary,
                    onSelectDay = { slot -> selectedDayKey = slot.dayKey }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Hero Performance / Live Session Card (styled per Animal)
        AnimalStaggerBlock(index = 2) {
            AnimalStyleCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("todays_activity_card")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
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
                                    includeLiveOnSelectedDay && isLiveRunning -> "LIVE ${liveSession.activityType.uppercase()}"
                                    includeLiveOnSelectedDay && isLiveActive -> "PAUSED ${liveSession.activityType.uppercase()}"
                                    selectedDaySlot.isToday -> strings.homeTrainingOverview
                                    else -> "${strings.homeTrainingOverview} · ${selectedDaySlot.fullLabel.uppercase()}"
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
                                text = "${selectedDayWorkouts.size} ${strings.homeSessionsSuffix}",
                                color = secondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (includeLiveOnSelectedDay && isLiveActive) {
                            "${SpeedCalculator.formatSpeedWithUnit(liveSession.currentSpeedKmh, speedSettings.speedUnit)} · ${String.format(Locale.US, "%.2f km", liveSession.distanceKm)}"
                        } else {
                            String.format(Locale.US, "%.2f %s", selectedDayDistanceKm, strings.homeTotalKmSuffix)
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
                            label = "${selectedDayDurationMin} min",
                            text = text,
                            secondary = secondary
                        )
                        TodayMetricPill(
                            icon = Icons.Outlined.LocalFireDepartment,
                            label = "$selectedDayCalories kcal",
                            text = text,
                            secondary = secondary
                        )
                        TodayMetricPill(
                            icon = Icons.Outlined.Place,
                            label = "$selectedDaySteps steps",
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
                            shape = RoundedCornerShape(tokens.buttonRadius),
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
                            AstraLineIcon(
                                icon = AstraIconType.ARROW,
                                tint = palette.onAccent,
                                size = 18.dp
                            )
                        }

                        Surface(
                            onClick = onOpenLiveMapClick,
                            shape = RoundedCornerShape(tokens.buttonRadius),
                            color = tokens.tintColor,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("home_open_map_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AstraLineIcon(
                                    icon = AstraIconType.MAP,
                                    tint = text,
                                    size = 21.dp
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
        AnimalStaggerBlock(index = 3) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (tokens.uppercaseHeadings) strings.homeQuickStartTitle.uppercase() else strings.homeQuickStartTitle,
                        color = text,
                        fontSize = 19.sp,
                        fontWeight = tokens.headingWeight,
                        fontFamily = tokens.headingFont
                    )
                    Text(
                        text = strings.homeQuickStartSubtitle,
                        color = secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = tokens.bodyFont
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

        Spacer(modifier = Modifier.height(18.dp))

        // 4. Compact 2x2 Weekly Goals (uses per-animal goal card fills & gradients)
        AnimalStaggerBlock(index = 4) {
            val gf = tokens.goalFills
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (tokens.uppercaseHeadings) strings.homeWeeklyGoalsTitle.uppercase() else strings.homeWeeklyGoalsTitle,
                    color = text,
                    fontSize = 19.sp,
                    fontWeight = tokens.headingWeight,
                    fontFamily = tokens.headingFont
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PastelGoalRingTile(
                        percentage = distancePct,
                        title = strings.goalDistance,
                        subtitle = String.format(Locale.US, "%.1f / %.0f km", totalDistanceKm, distanceGoal),
                        goalFill = gf.getOrElse(0) { GoalCardFill(PastelMintLight, textColor = PastelMintInkLight, trackColor = PastelMintInkLight.copy(alpha = 0.18f)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_distance_goal")
                    )
                    PastelGoalRingTile(
                        percentage = caloriePct,
                        title = strings.goalEnergy,
                        subtitle = "$totalCalories / $calorieGoal kcal",
                        goalFill = gf.getOrElse(1) { GoalCardFill(PastelPeachLight, textColor = PastelPeachInkLight, trackColor = PastelPeachInkLight.copy(alpha = 0.18f)) },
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
                        goalFill = gf.getOrElse(2) { GoalCardFill(PastelLilacLight, textColor = PastelLilacInkLight, trackColor = PastelLilacInkLight.copy(alpha = 0.18f)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_steps")
                    )
                    PastelGoalRingTile(
                        percentage = sessionsPct,
                        title = strings.goalConsistency,
                        subtitle = "${workouts.size} / $sessionsGoal sessions",
                        goalFill = gf.getOrElse(3) { GoalCardFill(PastelRoseLight, textColor = PastelRoseInkLight, trackColor = PastelRoseInkLight.copy(alpha = 0.18f)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_workouts")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 5. Recent Sessions (Filtered by Selected Calendar Day — Unlimited & Free)
        StaggeredSection(delayMillis = 170) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedDaySlot.isToday) {
                            strings.homeRecentSessions
                        } else {
                            if (isKhmer) "ការហាត់ថ្ងៃ ${selectedDaySlot.fullLabel}" else "Sessions · ${selectedDaySlot.fullLabel}"
                        },
                        color = text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (selectedDayWorkouts.isEmpty()) {
                            strings.homeNoLogsYet
                        } else {
                            "${selectedDayWorkouts.size} ${strings.homeSessionsSuffix}"
                        },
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

                    selectedDayWorkouts.isEmpty() -> {
                        AstraGlassCard(
                            cornerRadius = 24.dp,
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
                                        text = if (selectedDaySlot.isToday) {
                                            strings.homeReadyFirstSessionTitle
                                        } else {
                                            if (isKhmer) {
                                                "គ្មានកំណត់ត្រាហាត់ប្រាណនៅថ្ងៃ ${selectedDaySlot.fullLabel}"
                                            } else {
                                                "No workout recorded on ${selectedDaySlot.fullLabel}"
                                            }
                                        },
                                        color = text,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = if (selectedDaySlot.isToday) {
                                            strings.homeReadyFirstSessionSub
                                        } else {
                                            if (isKhmer) {
                                                "ចុចលើថ្ងៃដែលមានសញ្ញាចំណុចពណ៌ទឹកក្រូច ឬត្រឡប់ទៅថ្ងៃនេះ (Today)។"
                                            } else {
                                                "Tap a day with an orange activity dot or tap Back to Today above."
                                            }
                                        },
                                        color = secondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        selectedDayWorkouts.forEach { session ->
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

        Spacer(modifier = Modifier.height(132.dp))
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
    val tokens = LocalAnimalStyle.current
    val titleColor = if (isActiveSession) palette.selectedTileLabel else text
    val subtitleColor = if (isActiveSession) palette.selectedTileLabel.copy(alpha = 0.72f) else secondary
    val iconTint = if (isActiveSession) palette.selectedTileIcon else palette.accentText
    val badgeBg = if (isActiveSession) Color.White.copy(alpha = 0.16f) else tokens.tintColor
    val lineIcon = when (sport.id) {
        "Running" -> AstraIconType.RUN
        "Cycling" -> AstraIconType.BIKE
        "Walking" -> AstraIconType.WALK
        else -> AstraIconType.GYM
    }

    AnimalStyleCard(
        backgroundOverride = if (isActiveSession) palette.selectedTileBg else null,
        onClick = onClick,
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
                    .clip(RoundedCornerShape(tokens.iconBoxRadius))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                AstraLineIcon(
                    icon = lineIcon,
                    tint = iconTint,
                    size = 20.dp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sport.title,
                    color = titleColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = tokens.headingFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isActiveSession) "Active now" else sport.subtitle,
                    color = subtitleColor,
                    fontSize = 11.sp,
                    fontFamily = tokens.bodyFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class CalendarDaySlot(
    val year: Int,
    val dayOfYear: Int,
    val dayOfWeekShort: String,
    val dayOfMonth: Int,
    val fullLabel: String,
    val isToday: Boolean
) {
    val dayKey: String
        get() = "$year-$dayOfYear"
}

private fun dayKeyForMillis(timeMillis: Long): String {
    val cal = Calendar.getInstance()
    cal.timeInMillis = timeMillis
    return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
}

private fun buildRollingSevenDaySlots(windowOffsetWeeks: Int = 0): List<CalendarDaySlot> {
    val dayNames = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
    val formatter = SimpleDateFormat("EEE, MMM d", Locale.US)
    val todayCal = Calendar.getInstance()
    val todayYear = todayCal.get(Calendar.YEAR)
    val todayDoy = todayCal.get(Calendar.DAY_OF_YEAR)

    val startDelta = -6 - (windowOffsetWeeks * 7)
    val endDelta = -(windowOffsetWeeks * 7)

    return (startDelta..endDelta).map { deltaDays ->
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, deltaDays)
        val yr = c.get(Calendar.YEAR)
        val doy = c.get(Calendar.DAY_OF_YEAR)
        val dowIndex = (c.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        val dom = c.get(Calendar.DAY_OF_MONTH)
        CalendarDaySlot(
            year = yr,
            dayOfYear = doy,
            dayOfWeekShort = dayNames[dowIndex],
            dayOfMonth = dom,
            fullLabel = formatter.format(c.time),
            isToday = (yr == todayYear && doy == todayDoy)
        )
    }
}

private fun computeActiveDayKeys(
    workouts: List<WorkoutSession>,
    speedWorkouts: List<WorkoutEntity>,
    todayKey: String
): Set<String> {
    val result = mutableSetOf<String>()
    workouts.forEach { session ->
        val millis = session.createdAt?.toDate()?.time
        if (millis != null) {
            result.add(dayKeyForMillis(millis))
        } else {
            result.add(todayKey)
        }
    }
    speedWorkouts.forEach { entity ->
        if (entity.startTime > 0L) {
            result.add(dayKeyForMillis(entity.startTime))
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
    daySlots: List<CalendarDaySlot>,
    selectedDayKey: String,
    activeDayKeys: Set<String>,
    isKhmer: Boolean,
    text: Color,
    secondary: Color,
    onSelectDay: (CalendarDaySlot) -> Unit
) {
    val reducedMotion = rememberReducedMotion()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_week_calendar_strip"),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        daySlots.forEachIndexed { idx, slot ->
            val weekPalette = LocalAstraPalette.current
            val isSelected = slot.dayKey == selectedDayKey
            val hasActivity = slot.dayKey in activeDayKeys
            val colorSpec = if (reducedMotion) snap<Color>() else tween(200)
            val pillBorderColor by animateColorAsState(
                targetValue = when {
                    isSelected -> weekPalette.selectedTileBg
                    slot.isToday -> weekPalette.accent.copy(alpha = 0.45f)
                    else -> Color.Transparent
                },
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
                    .clickable { onSelectDay(slot) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("home_calendar_day_$idx"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (slot.isToday) {
                        if (isKhmer) "ថ្ងៃនេះ" else "TODAY"
                    } else {
                        slot.dayOfWeekShort
                    },
                    color = when {
                        isSelected -> text
                        slot.isToday -> weekPalette.accentText
                        else -> secondary
                    },
                    fontSize = if (slot.isToday) 9.sp else 10.sp,
                    fontWeight = FontWeight.ExtraBold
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
                        text = slot.dayOfMonth.toString(),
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
    goalFill: GoalCardFill,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAnimalStyle.current
    val inkColor = goalFill.textColor
    val hasGradient = goalFill.startColor != goalFill.endColor

    AnimalStyleCard(
        backgroundOverride = if (hasGradient) null else goalFill.startColor,
        gradientOverride = if (hasGradient) Brush.linearGradient(listOf(goalFill.startColor, goalFill.endColor)) else null,
        modifier = modifier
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
                    trackColor = goalFill.trackColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = inkColor,
                fontWeight = FontWeight.Bold,
                fontFamily = tokens.headingFont,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = inkColor.copy(alpha = 0.78f),
                fontFamily = tokens.bodyFont,
                fontSize = 11.sp
            )
        }
    }
}
