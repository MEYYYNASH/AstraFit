package com.meyastra.astrafit.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.database.WorkoutEntity
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.tracking.RouteCodec
import com.meyastra.astrafit.ui.components.AnimatedIntText
import com.meyastra.astrafit.ui.components.AnimatedProgressBar
import com.meyastra.astrafit.ui.components.ShimmerBox
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.components.WeeklyDistanceAndCaloriesBarChartCard
import com.meyastra.astrafit.ui.components.WorkoutPosterPayload
import com.meyastra.astrafit.ui.components.WorkoutPosterPreviewDialog
import com.meyastra.astrafit.ui.components.computeRouteMilestones
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import com.meyastra.astrafit.ui.theme.PastelLilacInkDark
import com.meyastra.astrafit.ui.theme.PastelLilacLight
import com.meyastra.astrafit.ui.theme.PastelMintInkDark
import com.meyastra.astrafit.ui.theme.PastelMintLight
import com.meyastra.astrafit.ui.theme.PastelPeachInkDark
import com.meyastra.astrafit.ui.theme.PastelPeachLight
import com.meyastra.astrafit.ui.theme.PastelRoseInkDark
import com.meyastra.astrafit.ui.theme.PastelRoseLight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.WorkspacePremium
import com.meyastra.astrafit.domain.model.PremiumFeature
import com.meyastra.astrafit.domain.model.PremiumRedeemManager
import com.meyastra.astrafit.ui.components.PremiumFeatureGateCard
import com.meyastra.astrafit.ui.components.PremiumRedeemDialog
import com.meyastra.astrafit.ui.components.rememberPremiumEntitlementState
import com.meyastra.astrafit.viewmodel.AiCoachUiState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import com.meyastra.astrafit.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

private val SuggestedCoachQuestions = listOf(
    "5K pacing plan",
    "Recovery check",
    "Strength split",
    "Weekly summary"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    workoutsState: UiState<List<WorkoutSession>>,
    savedSpeedWorkouts: List<WorkoutEntity> = emptyList(),
    liveSession: LiveGpsSessionState? = null,
    profile: UserProfile?,
    selectedCategoryIds: Set<String>,
    aiCoachState: AiCoachUiState,
    onRequestAiCoach: (String) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onEditGoalClick: () -> Unit,
    onOpenSavedRoute: (String) -> Unit = {},
    onShareWorkoutGpx: (WorkoutSession) -> Unit = {}
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER
    val reducedMotion = rememberReducedMotion()
    val entitlementState = rememberPremiumEntitlementState()
    val hasUnlimitedHistoryPro = entitlementState.hasFeature(PremiumFeature.UNLIMITED_HISTORY)
    var showRedeemDialog by remember { mutableStateOf(false) }
    var highlightedProFeature by remember { mutableStateOf<PremiumFeature?>(null) }
    var coachQuestionInput by remember { mutableStateOf("") }
    var posterTargetWorkout by remember { mutableStateOf<WorkoutSession?>(null) }
    val dateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }

    if (showRedeemDialog) {
        PremiumRedeemDialog(
            isKhmer = isKhmer,
            isDark = isDark,
            highlightedFeature = highlightedProFeature,
            onDismiss = {
                showRedeemDialog = false
                highlightedProFeature = null
            }
        )
    }

    posterTargetWorkout?.let { target ->
        val decodedPoints = remember(target.id, target.routeSummary) {
            RouteCodec.decodeRoute(target.routeSummary)
        }
        val milestones = remember(decodedPoints, target.activityType) {
            computeRouteMilestones(decodedPoints, target.activityType)
        }
        val durationSec = (target.durationMinutes * 60L).coerceAtLeast(60L)
        val avgSpeedKmh = if (target.durationMinutes > 0L) {
            (target.distanceKm / (target.durationMinutes / 60.0)).coerceIn(0.0, 90.0)
        } else {
            0.0
        }
        val maxSpeedKmh = maxOf(milestones.peakSpeedKmh, avgSpeedKmh * 1.18)
        val rawSpm = if (target.stepsCount > 0L && durationSec > 0L) {
            ((target.stepsCount * 60.0) / durationSec.toDouble()).roundToInt()
        } else {
            0
        }
        val validCadenceSpm = if (rawSpm in 55..220) rawSpm else 0
        WorkoutPosterPreviewDialog(
            payload = WorkoutPosterPayload(
                title = target.title.ifBlank { "${target.activityType} Session" },
                activityType = target.activityType,
                distanceKm = target.distanceKm,
                durationLabel = "${target.durationMinutes} min",
                avgSpeedKmh = avgSpeedKmh,
                maxSpeedKmh = maxSpeedKmh,
                paceLabel = target.paceMinPerKm.ifBlank { "--:-- /km" },
                stepsCount = target.stepsCount,
                cadenceSpm = validCadenceSpm,
                caloriesKcal = target.caloriesKcal,
                points = decodedPoints,
                timestampMs = target.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            ),
            isKhmer = isKhmer,
            onDismiss = { posterTargetWorkout = null }
        )
    }

    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val totalDistance = workouts.sumOf { it.distanceKm }
    val distanceGoal = (profile?.weeklyDistanceGoalKm ?: 25.0).coerceAtLeast(1.0)
    val goalPct = ((totalDistance / distanceGoal) * 100).toInt().coerceIn(0, 100)

    val runningMins = workouts.filter { it.activityType.equals("Running", true) }.sumOf { it.durationMinutes }
    val gymMins = workouts.filter { it.activityType.equals("Gym", true) }.sumOf { it.durationMinutes }
    val walkingMins = workouts.filter { it.activityType.equals("Walking", true) }.sumOf { it.durationMinutes }
    val cyclingMins = workouts.filter { it.activityType.equals("Cycling", true) }.sumOf { it.durationMinutes }
    val maxCategoryMins = maxOf(runningMins, gymMins, walkingMins, cyclingMins, 60L).toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("progress_screen_column")
    ) {
        StaggeredSection(delayMillis = 0) {
            Column {
                Text(
                    text = strings.progressHeaderTag,
                    color = secondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = strings.progressWeeklyAnalytics,
                    color = text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Interactive 7-Day Weekly Distance (km) & Calories Burned (kcal) Compose Bar Chart
        StaggeredSection(delayMillis = 40) {
            WeeklyDistanceAndCaloriesBarChartCard(
                workouts = workouts,
                savedSpeedWorkouts = savedSpeedWorkouts,
                liveSession = liveSession,
                weeklyDistanceGoalKm = distanceGoal,
                weeklyCalorieGoalKcal = (profile?.weeklyCalorieGoalKcal ?: 2000L).coerceAtLeast(100L),
                card = card,
                text = text,
                secondary = secondary,
                isDark = isDark
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Weekly Goal Bar + Category Bars Card (28dp)
        StaggeredSection(delayMillis = 60) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weekly_activity_card"),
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
                        Column {
                            Text(
                                text = "WEEKLY DISTANCE GOAL",
                                color = secondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                AnimatedIntText(
                                    targetValue = goalPct,
                                    suffix = "%",
                                    color = text,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = String.format(Locale.US, "%.1f / %.0f km", totalDistance, distanceGoal),
                                    color = secondary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = onEditGoalClick,
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            modifier = Modifier.border(
                                1.dp,
                                secondary.copy(alpha = 0.4f),
                                RoundedCornerShape(50)
                            )
                        ) {
                            Text(
                                text = "Edit Goal",
                                color = text,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedProgressBar(
                        progress = (goalPct / 100f).coerceIn(0f, 1f),
                        activeColor = palette.accent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        height = 14.dp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "Category Breakdown",
                        color = text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CategoryProgressRow(
                            label = "Running",
                            minutes = runningMins,
                            fraction = runningMins / maxCategoryMins,
                            barColor = if (isDark) PastelMintInkDark else Color(0xFF499B70),
                            trackColor = if (isDark) Color(0xFF232820) else PastelMintLight.copy(alpha = 0.45f),
                            text = text,
                            secondary = secondary
                        )
                        CategoryProgressRow(
                            label = "Gym",
                            minutes = gymMins,
                            fraction = gymMins / maxCategoryMins,
                            barColor = if (isDark) PastelPeachInkDark else Color(0xFFD9804C),
                            trackColor = if (isDark) Color(0xFF232820) else PastelPeachLight.copy(alpha = 0.45f),
                            text = text,
                            secondary = secondary
                        )
                        CategoryProgressRow(
                            label = "Walking",
                            minutes = walkingMins,
                            fraction = walkingMins / maxCategoryMins,
                            barColor = if (isDark) PastelLilacInkDark else Color(0xFF7B63C9),
                            trackColor = if (isDark) Color(0xFF232820) else PastelLilacLight.copy(alpha = 0.45f),
                            text = text,
                            secondary = secondary
                        )
                        CategoryProgressRow(
                            label = "Cycling",
                            minutes = cyclingMins,
                            fraction = cyclingMins / maxCategoryMins,
                            barColor = if (isDark) PastelRoseInkDark else Color(0xFFC9607A),
                            trackColor = if (isDark) Color(0xFF232820) else PastelRoseLight.copy(alpha = 0.45f),
                            text = text,
                            secondary = secondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // AI Coach Card with Suggested Questions & Shimmer Loading (28dp)
        StaggeredSection(delayMillis = 120) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = if (reducedMotion) snap() else spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .testTag("ai_coach_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = card),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(palette.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = "AI Coach",
                                tint = palette.onAccent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "AI Coach",
                                color = text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Insights tuned to your ${selectedCategoryIds.size} focus areas",
                                color = secondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Suggested question chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SuggestedCoachQuestions.forEach { suggestion ->
                            Surface(
                                onClick = {
                                    coachQuestionInput = suggestion
                                    onRequestAiCoach(suggestion)
                                },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.testTag(
                                    "ai_suggestion_${suggestion.lowercase().replace(" ", "_")}"
                                )
                            ) {
                                Text(
                                    text = suggestion,
                                    color = text,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = coachQuestionInput,
                        onValueChange = { coachQuestionInput = it },
                        label = { Text("Ask your coach") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_coach_question_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onRequestAiCoach(coachQuestionInput) },
                        enabled = aiCoachState !is AiCoachUiState.Loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_coach_generate_button")
                    ) {
                        Text(
                            text = if (aiCoachState is AiCoachUiState.Loading) {
                                "Analyzing training..."
                            } else {
                                "Get Coaching Insights"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    when (aiCoachState) {
                        is AiCoachUiState.Idle -> {}
                        is AiCoachUiState.Loading -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ShimmerBox(
                                    isDark = isDark,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp)
                                )
                                ShimmerBox(
                                    isDark = isDark,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .height(14.dp)
                                )
                                ShimmerBox(
                                    isDark = isDark,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .height(14.dp)
                                )
                            }
                        }
                        is AiCoachUiState.Streaming -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = aiCoachState.text,
                                    color = text,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                        is AiCoachUiState.Success -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = aiCoachState.text,
                                    color = text,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .testTag("ai_coach_response_text")
                                )
                            }
                        }
                        is AiCoachUiState.Error -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = aiCoachState.message,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp,
                                modifier = Modifier.testTag("ai_coach_error_text")
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val maxFreeSessions = PremiumRedeemManager.FREE_MAX_VISIBLE_SESSIONS
        val visibleHistoryWorkouts = if (hasUnlimitedHistoryPro) {
            workouts
        } else {
            workouts.take(maxFreeSessions)
        }
        val lockedHistoryCount = (workouts.size - maxFreeSessions).coerceAtLeast(0)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (hasUnlimitedHistoryPro) {
                    "Recorded Sessions (${workouts.size})"
                } else {
                    "Recorded Sessions (${visibleHistoryWorkouts.size}/$maxFreeSessions)"
                },
                color = text,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Surface(
                onClick = {
                    highlightedProFeature = PremiumFeature.UNLIMITED_HISTORY
                    showRedeemDialog = true
                },
                shape = RoundedCornerShape(50),
                color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                modifier = Modifier.testTag("progress_history_pro_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (hasUnlimitedHistoryPro) {
                            Icons.Outlined.WorkspacePremium
                        } else {
                            Icons.Outlined.Lock
                        },
                        contentDescription = "PRO History Limit",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasUnlimitedHistoryPro) {
                            if (isKhmer) "ប្រវត្តិ PRO មិនកំណត់" else "PRO Unlimited"
                        } else {
                            if (isKhmer) "ឥតគិតថ្លៃ 3 វគ្គ · PRO" else "Free max 3 · PRO"
                        },
                        color = Color(0xFFF59E0B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (workoutsState) {
            is UiState.Loading -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(3) {
                        ShimmerBox(
                            isDark = isDark,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(82.dp)
                        )
                    }
                }
            }
            is UiState.Error -> {
                Text(
                    text = workoutsState.message,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
            is UiState.Success -> {
                if (workouts.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = card),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No workouts recorded yet. Tap the + button below to log your first session.",
                            color = secondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    visibleHistoryWorkouts.forEach { workout ->
                        WorkoutHistoryItemCard(
                            workout = workout,
                            card = card,
                            text = text,
                            secondary = secondary,
                            isDark = isDark,
                            isKhmer = isKhmer,
                            formattedDate = workout.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Just now",
                            onDelete = { onDeleteWorkout(workout.id) },
                            onViewRoute = { onOpenSavedRoute(workout.id) },
                            onExportPhotoOrVideo = { posterTargetWorkout = workout },
                            onShareGpx = { onShareWorkoutGpx(workout) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                if (!hasUnlimitedHistoryPro) {
                    PremiumFeatureGateCard(
                        feature = PremiumFeature.UNLIMITED_HISTORY,
                        isKhmer = isKhmer,
                        hiddenCountBadge = if (lockedHistoryCount > 0) {
                            if (isKhmer) "+$lockedHistoryCount វគ្គទៀតត្រូវបានចាក់សោក្នុង PRO" else "+$lockedHistoryCount older sessions locked in PRO Vault"
                        } else {
                            if (isKhmer) "កំណត់រក្សាទុកការបង្ហាញឥតគិតថ្លៃ 3 វគ្គ" else "Free tier shows up to 3 saved sessions"
                        },
                        cardColor = card,
                        textColor = text,
                        secondaryColor = secondary,
                        tag = "progress_unlimited_history_pro_gate",
                        onOpenRedeemDialog = {
                            highlightedProFeature = PremiumFeature.UNLIMITED_HISTORY
                            showRedeemDialog = true
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(108.dp))
    }
}

@Composable
private fun CategoryProgressRow(
    label: String,
    minutes: Long,
    fraction: Float,
    barColor: Color,
    trackColor: Color,
    text: Color,
    secondary: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${minutes} min",
                color = secondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        AnimatedProgressBar(
            progress = fraction.coerceIn(0f, 1f),
            activeColor = barColor,
            trackColor = trackColor,
            height = 9.dp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutHistoryItemCard(
    workout: WorkoutSession,
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    isKhmer: Boolean,
    formattedDate: String,
    onDelete: () -> Unit,
    onViewRoute: () -> Unit,
    onExportPhotoOrVideo: () -> Unit,
    onShareGpx: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val icon = when (workout.activityType) {
        "Gym" -> Icons.Outlined.FitnessCenter
        "Walking" -> Icons.Outlined.DirectionsWalk
        "Cycling" -> Icons.Outlined.DirectionsBike
        else -> Icons.Outlined.DirectionsRun
    }
    val hasSavedRoute = workout.routeSummary.isNotBlank()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = card),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = workout.activityType,
                        tint = if (isDark) palette.accent else palette.text,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workout.title,
                        color = text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "${workout.activityType} · $formattedDate",
                        color = secondary,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete workout",
                        tint = secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = String.format(Locale.US, "%.2f km", workout.distanceKm),
                    color = text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Text(
                    text = "${workout.durationMinutes} min",
                    color = text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Text(
                    text = "${workout.stepsCount} steps",
                    color = text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Text(
                    text = "${workout.caloriesKcal} kcal",
                    color = secondary,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasSavedRoute) {
                    Surface(
                        onClick = onViewRoute,
                        shape = RoundedCornerShape(50),
                        color = palette.accent,
                        modifier = Modifier.testTag("history_view_map_${workout.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Map,
                                contentDescription = "View Route on Map",
                                tint = palette.onAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isKhmer) "មើលផែនទី" else "View Map Route",
                                color = palette.onAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Surface(
                    onClick = onExportPhotoOrVideo,
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF08B4D4).copy(alpha = 0.16f),
                    modifier = Modifier.testTag("history_export_media_${workout.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = "Save Photo or Video MP4",
                            tint = Color(0xFF08B4D4),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isKhmer) "រូបភាព / វីដេអូ MP4" else "Photo / Video MP4",
                            color = Color(0xFF08B4D4),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (hasSavedRoute) {
                    Surface(
                        onClick = onShareGpx,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.testTag("history_share_gpx_${workout.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share GPX",
                                tint = text,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Export GPX",
                                color = text,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (workout.gymSetsSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = workout.gymSetsSummary,
                    color = secondary,
                    fontSize = 12.sp
                )
            }

            if (workout.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = workout.notes,
                    color = secondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
