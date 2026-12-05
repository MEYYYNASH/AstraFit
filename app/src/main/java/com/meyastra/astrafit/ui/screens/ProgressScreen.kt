package com.meyastra.astrafit.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.ui.components.AnimatedIntText
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.viewmodel.AiCoachUiState
import com.meyastra.astrafit.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ProgressScreen(
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    workoutsState: UiState<List<WorkoutSession>>,
    profile: UserProfile?,
    selectedCategoryIds: Set<String>,
    aiCoachState: AiCoachUiState,
    onRequestAiCoach: (String) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onEditGoalClick: () -> Unit
) {
    var coachQuestionInput by remember { mutableStateOf("") }
    val dateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }

    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val totalDistance = workouts.sumOf { it.distanceKm }
    val distanceGoal = (profile?.weeklyDistanceGoalKm ?: 25.0).coerceAtLeast(1.0)
    val satisfactionPct = ((totalDistance / distanceGoal) * 100).toInt().coerceIn(0, 100)

    val runningMins = workouts.filter { it.activityType.equals("Running", true) }.sumOf { it.durationMinutes }
    val gymMins = workouts.filter { it.activityType.equals("Gym", true) }.sumOf { it.durationMinutes }
    val walkCycleMins = workouts.filter {
        it.activityType.equals("Walking", true) || it.activityType.equals("Cycling", true)
    }.sumOf { it.durationMinutes }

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
                    text = "JOURNAL & ANALYTICS",
                    color = if (isDark) AstraLime else Color(0xFF141414),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Your Progress",
                    color = text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Animated Journal Goal Satisfaction Card + Pill Bar + EDIT GOAL button
        StaggeredSection(delayMillis = 60) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weekly_activity_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = card)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnimatedIntText(
                                targetValue = satisfactionPct,
                                suffix = "%",
                                color = text,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "WEEKLY GOAL\nSATISFACTION",
                                color = secondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 14.sp
                            )
                        }

                        Surface(
                            onClick = onEditGoalClick,
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            modifier = Modifier.border(
                                1.dp,
                                secondary.copy(alpha = 0.5f),
                                RoundedCornerShape(50)
                            )
                        ) {
                            Text(
                                text = "EDIT GOAL",
                                color = text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Smoothly animated rounded capsule progress bar
                    var barRevealed by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { barRevealed = true }
                    val animatedFill by animateFloatAsState(
                        targetValue = if (barRevealed) (satisfactionPct / 100f).coerceIn(0.06f, 1f) else 0.06f,
                        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                        label = "goalBarFill"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, secondary.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedFill)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(if (isDark) AstraLime else Color(0xFFF39C6B))
                        )
                    }

                Spacer(modifier = Modifier.height(16.dp))

                // 3-Segment Benchmark Bars (Below Average | Average | Above Average) matching Photo 4
                JournalBenchmarkCard(
                    title = "Running & Cardio",
                    durationLabel = "${runningMins}min",
                    levelIndex = when {
                        runningMins == 0L -> 0
                        runningMins < 45L -> 1
                        else -> 2
                    },
                    accentColor = if (isDark) AstraLime else Color(0xFF6AA87B),
                    text = text,
                    secondary = secondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                JournalBenchmarkCard(
                    title = "Strength & Gym",
                    durationLabel = "${gymMins}min",
                    levelIndex = when {
                        gymMins == 0L -> 0
                        gymMins < 45L -> 1
                        else -> 2
                    },
                    accentColor = Color(0xFFE7B85C),
                    text = text,
                    secondary = secondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                JournalBenchmarkCard(
                    title = "Walking & Cycling",
                    durationLabel = "${walkCycleMins}min",
                    levelIndex = when {
                        walkCycleMins == 0L -> 0
                        walkCycleMins < 45L -> 1
                        else -> 2
                    },
                    accentColor = Color(0xFF7FA7E8),
                    text = text,
                    secondary = secondary
                )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // High-Thinking AI Performance Coach Card with smooth expand/collapse
        StaggeredSection(delayMillis = 120) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .testTag("ai_coach_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = card)
            ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Performance Coach",
                        tint = AstraLime,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AstraFit High-Thinking AI Coach",
                            color = text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Tailored to your ${selectedCategoryIds.size} selected focus cards",
                            color = secondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = coachQuestionInput,
                    onValueChange = { coachQuestionInput = it },
                    label = { Text("Ask your AI Coach (e.g., 5K pacing or recovery plan)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_coach_question_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onRequestAiCoach(coachQuestionInput) },
                    enabled = aiCoachState !is AiCoachUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) AstraLime else Color(0xFF141414),
                        contentColor = if (isDark) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_coach_generate_button")
                ) {
                    if (aiCoachState is AiCoachUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = if (isDark) Color.Black else Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Thinking deeply...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Analyze My Training & Focus Balance", fontWeight = FontWeight.Bold)
                    }
                }

                when (aiCoachState) {
                    is AiCoachUiState.Idle, is AiCoachUiState.Loading -> {}
                    is AiCoachUiState.Streaming -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AstraLime.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = aiCoachState.text,
                                color = text,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    is AiCoachUiState.Success -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AstraLime.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = aiCoachState.text,
                                color = text,
                                fontSize = 13.sp,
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
                            color = Color(0xFFFF6B6B),
                            fontSize = 13.sp,
                            modifier = Modifier.testTag("ai_coach_error_text")
                        )
                    }
                }
            }
        }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Recorded Sessions (${workouts.size})",
            color = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (workoutsState) {
            is UiState.Loading -> {
                CircularProgressIndicator(color = AstraLime)
            }
            is UiState.Error -> {
                Text(
                    text = workoutsState.message,
                    color = Color(0xFFFF6B6B),
                    fontSize = 13.sp
                )
            }
            is UiState.Success -> {
                if (workouts.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = card,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No workouts recorded yet. Start a live GPS track or log a session from the Activity tab.",
                            color = secondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    workouts.forEach { workout ->
                        WorkoutHistoryItemCard(
                            workout = workout,
                            card = card,
                            text = text,
                            secondary = secondary,
                            formattedDate = workout.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Just now",
                            onDelete = { onDeleteWorkout(workout.id) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalBenchmarkCard(
    title: String,
    durationLabel: String,
    levelIndex: Int,
    accentColor: Color,
    text: Color,
    secondary: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, secondary.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = durationLabel,
                    color = text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val labels = listOf("Below Average", "Average", "Above Average")
                for (i in 0..2) {
                    val isCurrent = i == levelIndex
                    val barColor by animateColorAsState(
                        targetValue = if (isCurrent) accentColor else secondary.copy(alpha = 0.2f),
                        animationSpec = tween(300),
                        label = "benchBarColor"
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(barColor)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = labels[i],
                            color = if (isCurrent) text else secondary,
                            fontSize = 10.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryItemCard(
    workout: WorkoutSession,
    card: Color,
    text: Color,
    secondary: Color,
    formattedDate: String,
    onDelete: () -> Unit
) {
    val icon = when (workout.activityType) {
        "Gym" -> Icons.Default.FitnessCenter
        "Walking" -> Icons.Default.DirectionsWalk
        "Cycling" -> Icons.Default.DirectionsBike
        else -> Icons.Default.DirectionsRun
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = card)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = workout.activityType,
                    tint = AstraLime,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workout.title,
                        color = text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "${workout.activityType} • $formattedDate",
                        color = secondary,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete workout",
                        tint = secondary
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
                    text = "${workout.caloriesKcal} kcal",
                    color = AstraLime,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Text(
                    text = workout.paceMinPerKm,
                    color = secondary,
                    fontSize = 12.sp
                )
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
