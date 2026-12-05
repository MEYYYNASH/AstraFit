package com.meyastra.astrafit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.ui.theme.AstraLime
import kotlin.math.roundToLong

private data class QuickActivityOption(
    val type: String,
    val icon: ImageVector,
    val defaultDistanceKm: String,
    val defaultDurationMin: String
)

private val QuickActivityOptions = listOf(
    QuickActivityOption("Running", Icons.Outlined.DirectionsRun, "5.0", "30"),
    QuickActivityOption("Gym", Icons.Outlined.FitnessCenter, "0.0", "45"),
    QuickActivityOption("Walking", Icons.Outlined.DirectionsWalk, "3.2", "35"),
    QuickActivityOption("Cycling", Icons.Outlined.DirectionsBike, "12.0", "40")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogActivitySheet(
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSaveActivity: (
        activityType: String,
        title: String,
        distanceKm: Double,
        durationMinutes: Long,
        caloriesKcal: Long,
        stepsCount: Long,
        notes: String
    ) -> Unit,
    onStartLiveTracker: (activityType: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf("Running") }
    var title by remember { mutableStateOf("") }
    var distanceText by remember { mutableStateOf("5.0") }
    var durationText by remember { mutableStateOf("30") }
    var notes by remember { mutableStateOf("") }

    val surfaceColor = if (isDark) Color(0xFF171A15) else Color(0xFFFFFFFF)
    val primaryText = MaterialTheme.colorScheme.onSurface
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = surfaceColor,
        contentColor = primaryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Log Activity",
                color = primaryText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Record a completed session or jump into live GPS tracking.",
                color = secondaryText,
                fontSize = 13.sp
            )

            // Sport selector row (2x2 clean pill tiles)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActivityOptions.forEach { option ->
                    val selected = selectedType == option.type
                    Surface(
                        onClick = {
                            selectedType = option.type
                            distanceText = option.defaultDistanceKm
                            durationText = option.defaultDurationMin
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) AstraLime else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .testTag("quick_log_type_${option.type.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.type,
                                tint = if (selected) Color(0xFF121411) else primaryText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.type,
                                color = if (selected) Color(0xFF121411) else primaryText,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Session title") },
                placeholder = { Text("Morning $selectedType") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_log_title_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedType != "Gym") {
                    OutlinedTextField(
                        value = distanceText,
                        onValueChange = { distanceText = it },
                        label = { Text("Distance (km)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_log_distance_input")
                    )
                }
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Duration (min)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_log_duration_input")
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_log_notes_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onStartLiveTracker(selectedType)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, secondaryText.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("quick_log_live_gps_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GpsFixed,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Live GPS", fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        val dist = if (selectedType == "Gym") 0.0 else (distanceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                        val mins = (durationText.toLongOrNull() ?: 30L).coerceIn(1L, 600L)
                        val kcalPerMin = when (selectedType) {
                            "Running" -> 11L
                            "Cycling" -> 9L
                            "Gym" -> 7L
                            else -> 5L
                        }
                        val kcal = (mins * kcalPerMin) + (dist * 40.0).roundToLong()
                        val steps = when (selectedType) {
                            "Cycling" -> 0L
                            "Gym" -> mins * 35L
                            else -> (dist * 1312.0).roundToLong()
                        }
                        onSaveActivity(
                            selectedType,
                            title.ifBlank { "$selectedType Session" },
                            dist,
                            mins,
                            kcal,
                            steps,
                            notes.trim()
                        )
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AstraLime,
                        contentColor = Color(0xFF121411)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("quick_log_save_button")
                ) {
                    Text("Save Session", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
