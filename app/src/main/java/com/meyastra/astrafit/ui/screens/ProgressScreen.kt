package com.meyastra.astrafit.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.LinearProgressIndicator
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
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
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
    workoutsState: UiState<List<WorkoutSession>>,
    profile: UserProfile?,
    aiCoachState: AiCoachUiState,
    onRequestAiCoach: (String) -> Unit,
    onDeleteWorkout: (String) -> Unit
) {
    var coachQuestionInput by remember { mutableStateOf("") }
    val dateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("progress_screen_column")
    ) {
        Text(
            text = "Your Progress",
            color = text,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Cloud workout analytics & High-Thinking AI Coach",
            color = secondary,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
        val totalDistance = workouts.sumOf { it.distanceKm }
        val distanceGoal = (profile?.weeklyDistanceGoalKm ?: 25.0).coerceAtLeast(1.0)
        val distanceProgress = (totalDistance / distanceGoal).toFloat().coerceIn(0f, 1f)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weekly_activity_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = card)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Weekly Activity Goal",
                        color = text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f / %.1f KM", totalDistance, distanceGoal),
                        color = AstraLime,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { distanceProgress },
                    color = AstraLime,
                    trackColor = secondary.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (workouts.isEmpty()) {
                    Text(
                        text = "No workouts recorded yet. Start a GPS run or log a gym session from the Activity tab.",
                        color = secondary,
                        fontSize = 13.sp
                    )
                } else {
                    val runningCount = workouts.count { it.activityType == "Running" }
                    val gymCount = workouts.count { it.activityType == "Gym" }
                    val walkCycleCount = workouts.count { it.activityType == "Walking" || it.activityType == "Cycling" }
                    Text(
                        text = "$runningCount Runs • $gymCount Gym Sessions • $walkCycleCount Walks/Rides",
                        color = secondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // High-Thinking AI Performance Coach Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_coach_card"),
            shape = RoundedCornerShape(22.dp),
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
                            text = "AstraFit AI Performance Coach",
                            color = text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "High-Thinking training analysis & workout plans",
                            color = secondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = coachQuestionInput,
                    onValueChange = { coachQuestionInput = it },
                    label = { Text("Ask your AI Coach (e.g., 5K pacing or push-day split)") },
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
                        containerColor = AstraLime,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_coach_generate_button")
                ) {
                    if (aiCoachState is AiCoachUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.Black,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Thinking deeply...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Analyze My Training & Recommend Plan", fontWeight = FontWeight.Bold)
                    }
                }

                when (aiCoachState) {
                    is AiCoachUiState.Idle -> {}
                    is AiCoachUiState.Loading -> {}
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

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Workout History (${workouts.size})",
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
        }
    }
}
