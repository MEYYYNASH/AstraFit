package com.meyastra.astrafit.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.meyastra.astrafit.domain.model.GpsAccuracyMode
import com.meyastra.astrafit.domain.model.PaceUnit
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.domain.model.SpeedZoneThresholds
import com.meyastra.astrafit.ui.components.AstraVelocityBlue
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SpeedSettingsScreen(
    settings: SpeedSettings,
    background: Color,
    card: Color,
    text: Color,
    secondary: Color,
    onUpdateSettings: (SpeedSettings) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedZoneActivity by remember { mutableStateOf("Running") }
    val activeThresholds = settings.zonesForActivity(selectedZoneActivity)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("speed_settings_screen")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("speed_settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = text
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "GPS & SPEED ENGINE",
                    color = AstraVelocityBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                )
                Text(
                    text = "Tracking Settings",
                    color = text,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Units Card
        SettingsSectionCard(title = "Units", card = card, text = text) {
            Text("Speed Unit", color = secondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            SegmentedOptionRow(
                options = SpeedUnit.entries.map { it.symbol },
                selectedIndex = SpeedUnit.entries.indexOf(settings.speedUnit),
                text = text,
                secondary = secondary,
                onSelect = { idx ->
                    onUpdateSettings(settings.copy(speedUnit = SpeedUnit.entries[idx]))
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Pace Unit", color = secondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            SegmentedOptionRow(
                options = PaceUnit.entries.map { it.label },
                selectedIndex = PaceUnit.entries.indexOf(settings.paceUnit),
                text = text,
                secondary = secondary,
                onSelect = { idx ->
                    onUpdateSettings(settings.copy(paceUnit = PaceUnit.entries[idx]))
                }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // GPS Accuracy & Tracking Controls
        SettingsSectionCard(title = "GPS & Workout Behavior", card = card, text = text) {
            GpsAccuracyMode.entries.forEach { mode ->
                val selected = settings.gpsAccuracyMode == mode
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) AstraVelocityBlue.copy(alpha = 0.14f) else secondary.copy(alpha = 0.07f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onUpdateSettings(settings.copy(gpsAccuracyMode = mode)) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                color = if (selected) AstraVelocityBlue else text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = mode.description,
                                color = secondary,
                                fontSize = 11.sp
                            )
                        }
                        if (selected) {
                            Text(
                                text = "ACTIVE",
                                color = AstraVelocityBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            SettingsSwitchRow(
                title = "Auto-Pause",
                subtitle = "Pause active timer automatically when stationary",
                checked = settings.autoPauseEnabled,
                text = text,
                secondary = secondary,
                onCheckedChange = { onUpdateSettings(settings.copy(autoPauseEnabled = it)) }
            )

            SettingsSwitchRow(
                title = "Keep Screen Always On",
                subtitle = "Prevent screen sleep during live speed tracking",
                checked = settings.keepScreenOn,
                text = text,
                secondary = secondary,
                onCheckedChange = { onUpdateSettings(settings.copy(keepScreenOn = it)) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Voice Coach (Android TextToSpeech)
        SettingsSectionCard(title = "Voice Coach (Text-to-Speech)", card = card, text = text) {
            SettingsSwitchRow(
                title = "Voice Announcements",
                subtitle = "Spoken audio cues during outdoor workouts",
                checked = settings.voiceCoachEnabled,
                text = text,
                secondary = secondary,
                onCheckedChange = { onUpdateSettings(settings.copy(voiceCoachEnabled = it)) }
            )

            if (settings.voiceCoachEnabled) {
                SettingsSwitchRow(
                    title = "Kilometer Split Alerts",
                    subtitle = "\"You have completed one kilometer.\"",
                    checked = settings.announceKilometers,
                    text = text,
                    secondary = secondary,
                    onCheckedChange = { onUpdateSettings(settings.copy(announceKilometers = it)) }
                )
                SettingsSwitchRow(
                    title = "Speed Zone Transitions",
                    subtitle = "\"You are entering the sprint zone.\"",
                    checked = settings.announceZones,
                    text = text,
                    secondary = secondary,
                    onCheckedChange = { onUpdateSettings(settings.copy(announceZones = it)) }
                )
                SettingsSwitchRow(
                    title = "Current Speed Cues",
                    subtitle = "\"Your current speed is 12 kilometers per hour.\"",
                    checked = settings.announceSpeed,
                    text = text,
                    secondary = secondary,
                    onCheckedChange = { onUpdateSettings(settings.copy(announceSpeed = it)) }
                )
                SettingsSwitchRow(
                    title = "Average Pace Cues",
                    subtitle = "\"Your average pace is 5 minutes per kilometer.\"",
                    checked = settings.announcePace,
                    text = text,
                    secondary = secondary,
                    onCheckedChange = { onUpdateSettings(settings.copy(announcePace = it)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Sprint Detection Thresholds
        SettingsSectionCard(title = "Sprint Detection", card = card, text = text) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sprint Speed Threshold", color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = String.format(Locale.US, "%.1f km/h", settings.sprintThresholdKmh),
                    color = AstraVelocityBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = settings.sprintThresholdKmh.toFloat().coerceIn(10f, 35f),
                onValueChange = {
                    val rounded = (it * 2f).roundToInt() / 2.0
                    onUpdateSettings(settings.copy(sprintThresholdKmh = rounded))
                },
                valueRange = 10f..35f,
                colors = SliderDefaults.colors(
                    thumbColor = AstraVelocityBlue,
                    activeTrackColor = AstraVelocityBlue
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Minimum Sprint Duration", color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${settings.sprintMinDurationSeconds} sec",
                    color = AstraVelocityBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = settings.sprintMinDurationSeconds.toFloat().coerceIn(3f, 20f),
                onValueChange = {
                    onUpdateSettings(settings.copy(sprintMinDurationSeconds = it.roundToInt()))
                },
                valueRange = 3f..20f,
                colors = SliderDefaults.colors(
                    thumbColor = AstraVelocityBlue,
                    activeTrackColor = AstraVelocityBlue
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Speed Zone Threshold Customization per Activity
        SettingsSectionCard(title = "Customize Speed Zones", card = card, text = text) {
            val zoneActivities = listOf("Running", "Walking", "Cycling")
            SegmentedOptionRow(
                options = zoneActivities,
                selectedIndex = zoneActivities.indexOf(selectedZoneActivity).coerceAtLeast(0),
                text = text,
                secondary = secondary,
                onSelect = { selectedZoneActivity = zoneActivities[it] }
            )

            Spacer(modifier = Modifier.height(14.dp))

            val maxSlider = if (selectedZoneActivity == "Cycling") 45f else 22f
            val updateCurrentZones: (SpeedZoneThresholds) -> Unit = { updated ->
                val norm = updated.normalized()
                when (selectedZoneActivity) {
                    "Cycling" -> onUpdateSettings(settings.copy(cyclingZones = norm))
                    "Walking" -> onUpdateSettings(settings.copy(walkingZones = norm))
                    else -> onUpdateSettings(settings.copy(runningZones = norm))
                }
            }

            ZoneThresholdSlider(
                label = "Walking max (Zone 1 → 2)",
                valueKmh = activeThresholds.walkingMaxKmh,
                range = 2f..(maxSlider * 0.5f),
                text = text,
                onChange = { v -> updateCurrentZones(activeThresholds.copy(walkingMaxKmh = v)) }
            )

            ZoneThresholdSlider(
                label = "Jogging max (Zone 2 → 3)",
                valueKmh = activeThresholds.joggingMaxKmh,
                range = (activeThresholds.walkingMaxKmh.toFloat() + 1f)..(maxSlider * 0.78f),
                text = text,
                onChange = { v -> updateCurrentZones(activeThresholds.copy(joggingMaxKmh = v)) }
            )

            ZoneThresholdSlider(
                label = "Running max / Sprint start (Zone 3 → 4)",
                valueKmh = activeThresholds.runningMaxKmh,
                range = (activeThresholds.joggingMaxKmh.toFloat() + 1.5f)..maxSlider,
                text = text,
                onChange = { v -> updateCurrentZones(activeThresholds.copy(runningMaxKmh = v)) }
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = {
                    onUpdateSettings(
                        settings.copy(
                            runningZones = SpeedZoneThresholds.RUNNING_DEFAULT,
                            walkingZones = SpeedZoneThresholds.WALKING_DEFAULT,
                            cyclingZones = SpeedZoneThresholds.CYCLING_DEFAULT,
                            sprintThresholdKmh = 14.0,
                            sprintMinDurationSeconds = 5
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Outlined.RestartAlt, contentDescription = null, tint = text, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset Speed Zones to Defaults", color = text, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    card: Color,
    text: Color,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                color = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SegmentedOptionRow(
    options: List<String>,
    selectedIndex: Int,
    text: Color,
    secondary: Color,
    onSelect: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = secondary.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) AstraVelocityBlue else Color.Transparent)
                        .clickable { onSelect(index) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    text: Color,
    secondary: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = secondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AstraVelocityBlue
            )
        )
    }
}

@Composable
private fun ZoneThresholdSlider(
    label: String,
    valueKmh: Double,
    range: ClosedFloatingPointRange<Float>,
    text: Color,
    onChange: (Double) -> Unit
) {
    val safeEnd = maxOf(range.endInclusive, range.start + 1f)
    val safeVal = valueKmh.toFloat().coerceIn(range.start, safeEnd)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(
            text = String.format(Locale.US, "%.1f km/h", safeVal),
            color = AstraVelocityBlue,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
    Slider(
        value = safeVal,
        onValueChange = { onChange((it * 2f).roundToInt() / 2.0) },
        valueRange = range.start..safeEnd,
        colors = SliderDefaults.colors(
            thumbColor = AstraVelocityBlue,
            activeTrackColor = AstraVelocityBlue
        )
    )
}
