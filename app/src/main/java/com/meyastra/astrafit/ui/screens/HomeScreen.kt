package com.meyastra.astrafit.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.ui.components.ActivityTile
import com.meyastra.astrafit.ui.components.StatCard
import com.meyastra.astrafit.ui.theme.AstraDarkCard
import com.meyastra.astrafit.ui.theme.AstraDarkHighlightCard
import com.meyastra.astrafit.ui.theme.AstraLightHighlightCard
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.viewmodel.ActiveTrackerState
import com.meyastra.astrafit.viewmodel.LiveGpsSessionState
import java.util.Locale

@Composable
fun HomeScreen(
    background: Color,
    card: Color,
    text: Color,
    secondary: Color,
    workouts: List<WorkoutSession>,
    liveSession: LiveGpsSessionState,
    onStartWorkoutClick: () -> Unit,
    onSelectActivityType: (String) -> Unit
) {
    val totalDistanceKm = workouts.sumOf { it.distanceKm } + liveSession.distanceKm
    val totalCalories = workouts.sumOf { it.caloriesKcal } + liveSession.caloriesKcal
    val totalDurationMin = workouts.sumOf { it.durationMinutes } + (liveSession.elapsedSeconds / 60L)
    val totalSteps = workouts.sumOf { it.stepsCount } + liveSession.stepsCount
    val totalWorkouts = workouts.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("home_screen_column")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ASTRAFIT",
                color = AstraLime,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )

            if (liveSession.trackerState != ActiveTrackerState.IDLE) {
                Surface(
                    color = AstraLime.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "LIVE ${liveSession.activityType.uppercase()} • ${liveSession.formattedDuration}",
                        color = AstraLime,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Let's get moving.",
            color = text,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Your fitness journey starts today.",
            color = secondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("todays_activity_card"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (card == AstraDarkCard) AstraDarkHighlightCard else AstraLightHighlightCard
            )
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_fitness_1796476063680),
                    contentDescription = "AstraFit athletic background",
                    contentScale = ContentScale.Crop,
                    alpha = if (card == AstraDarkCard) 0.22f else 0.12f,
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(26.dp))
                )

                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = "TODAY'S ACTIVITY",
                        color = secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = String.format(Locale.US, "%.2f KM", totalDistanceKm),
                        color = text,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("total_distance_text")
                    )

                    Text(
                        text = "Distance covered",
                        color = secondary,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onStartWorkoutClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AstraLime,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("start_workout_button")
                    ) {
                        Text(
                            text = if (liveSession.trackerState == ActiveTrackerState.IDLE) {
                                "Start Workout"
                            } else {
                                "View Active Workout"
                            },
                            fontWeight = FontWeight.Bold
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

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Your Overview",
            color = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                title = "Calories",
                value = totalCalories.toString(),
                unit = "kcal",
                icon = Icons.Default.LocalFireDepartment,
                cardColor = card,
                textColor = text,
                secondaryColor = secondary,
                modifier = Modifier
                    .weight(1f)
                    .testTag("stat_card_calories")
            )
            StatCard(
                title = "Duration",
                value = totalDurationMin.toString(),
                unit = "min",
                icon = Icons.Default.Timer,
                cardColor = card,
                textColor = text,
                secondaryColor = secondary,
                modifier = Modifier
                    .weight(1f)
                    .testTag("stat_card_duration")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                title = "Steps",
                value = totalSteps.toString(),
                unit = "steps",
                icon = Icons.Default.DirectionsWalk,
                cardColor = card,
                textColor = text,
                secondaryColor = secondary,
                modifier = Modifier
                    .weight(1f)
                    .testTag("stat_card_steps")
            )
            StatCard(
                title = "Workouts",
                value = totalWorkouts.toString(),
                unit = "sessions",
                icon = Icons.Default.FitnessCenter,
                cardColor = card,
                textColor = text,
                secondaryColor = secondary,
                modifier = Modifier
                    .weight(1f)
                    .testTag("stat_card_workouts")
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Choose Your Activity",
            color = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        ActivityTile(
            title = "Running",
            subtitle = "Track distance and pace",
            icon = Icons.Default.DirectionsRun,
            cardColor = card,
            textColor = text,
            secondaryColor = secondary,
            badgeText = "GPS",
            modifier = Modifier.testTag("home_activity_running")
        ) {
            onSelectActivityType("Running")
        }

        ActivityTile(
            title = "Gym Workout",
            subtitle = "Sets, reps and weights",
            icon = Icons.Default.FitnessCenter,
            cardColor = card,
            textColor = text,
            secondaryColor = secondary,
            badgeText = "STRENGTH",
            modifier = Modifier.testTag("home_activity_gym")
        ) {
            onSelectActivityType("Gym")
        }

        ActivityTile(
            title = "Walking",
            subtitle = "Track your daily walks",
            icon = Icons.Default.DirectionsWalk,
            cardColor = card,
            textColor = text,
            secondaryColor = secondary,
            badgeText = "STEPS",
            modifier = Modifier.testTag("home_activity_walking")
        ) {
            onSelectActivityType("Walking")
        }

        ActivityTile(
            title = "Cycling",
            subtitle = "Track your cycling sessions",
            icon = Icons.Default.DirectionsBike,
            cardColor = card,
            textColor = text,
            secondaryColor = secondary,
            badgeText = "SPEED",
            modifier = Modifier.testTag("home_activity_cycling")
        ) {
            onSelectActivityType("Cycling")
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
