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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.theme.AstraLime
import com.meyastra.astrafit.updater.UpdateCheckResult

@Composable
fun ProfileScreen(
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    userEmail: String?,
    profile: UserProfile?,
    updateCheckResult: UpdateCheckResult,
    onThemeChange: (Boolean) -> Unit,
    onSaveProfile: (String, Double, Long, String, String, String) -> Unit,
    onCheckForUpdate: (String, String) -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember { mutableStateOf(profile?.displayName ?: "AstraFit User") }
    var distanceGoal by remember { mutableStateOf((profile?.weeklyDistanceGoalKm ?: 25.0).toString()) }
    var calorieGoal by remember { mutableStateOf((profile?.weeklyCalorieGoalKcal ?: 2000L).toString()) }
    var githubOwner by remember { mutableStateOf(profile?.githubOwner ?: "meyastra") }
    var githubRepo by remember { mutableStateOf(profile?.githubRepo ?: "AstraFit") }
    var releaseChannel by remember { mutableStateOf(profile?.releaseChannel ?: "Stable") }

    LaunchedEffect(profile) {
        if (profile != null) {
            displayName = profile.displayName
            distanceGoal = profile.weeklyDistanceGoalKm.toString()
            calorieGoal = profile.weeklyCalorieGoalKcal.toString()
            githubOwner = profile.githubOwner
            githubRepo = profile.githubRepo
            releaseChannel = profile.releaseChannel
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("profile_screen_column")
    ) {
        StaggeredSection(delayMillis = 0) {
            Column {
                Text(
                    text = "Profile",
                    color = text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = card),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User Profile",
                            tint = AstraLime,
                            modifier = Modifier.size(38.dp)
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                color = text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                            Text(
                                text = userEmail ?: "Your fitness profile",
                                color = secondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Light / Dark Theme Toggle
        StaggeredSection(delayMillis = 60) {
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = "Dark Theme Toggle",
                        tint = AstraLime
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Dark Theme",
                        color = text,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = isDark,
                        onCheckedChange = onThemeChange,
                        modifier = Modifier.testTag("dark_theme_switch")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // GitHub Releases & In-App Automatic APK Update System Card
        StaggeredSection(delayMillis = 120) {
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("github_updater_card")
            ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = "GitHub Update System",
                        tint = AstraLime
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GitHub Releases Update System",
                            color = text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Installed: v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE}) • com.meyastra.astrafit",
                            color = secondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = githubOwner,
                        onValueChange = { githubOwner = it },
                        label = { Text("GitHub Owner") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("github_owner_input")
                    )
                    OutlinedTextField(
                        value = githubRepo,
                        onValueChange = { githubRepo = it },
                        label = { Text("Repository") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("github_repo_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Channel:", color = secondary, fontSize = 12.sp)
                    listOf("Stable", "Beta").forEach { channel ->
                        FilterChip(
                            selected = releaseChannel == channel,
                            onClick = { releaseChannel = channel },
                            label = { Text(channel, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AstraLime.copy(alpha = 0.25f),
                                selectedLabelColor = text
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onCheckForUpdate(githubOwner, githubRepo) },
                    enabled = updateCheckResult !is UpdateCheckResult.Checking,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AstraLime,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("check_github_updates_button")
                ) {
                    if (updateCheckResult is UpdateCheckResult.Checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.Black,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Checking GitHub Releases...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check for Updates", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Athlete Goals & Cloud Profile Card
        StaggeredSection(delayMillis = 180) {
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Fitness Goals & Profile Settings",
                    color = text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = distanceGoal,
                        onValueChange = { distanceGoal = it },
                        label = { Text("Weekly KM Goal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = calorieGoal,
                        onValueChange = { calorieGoal = it },
                        label = { Text("Weekly Kcal Goal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = {
                        onSaveProfile(
                            displayName,
                            distanceGoal.toDoubleOrNull() ?: 25.0,
                            calorieGoal.toLongOrNull() ?: 2000L,
                            githubOwner,
                            githubRepo,
                            releaseChannel
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_button")
                ) {
                    Text("Save Cloud Profile", color = text, fontWeight = FontWeight.Bold)
                }
            }
        }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sign_out_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Sign Out",
                tint = Color(0xFFFF6B6B)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sign Out of AstraFit",
                color = Color(0xFFFF6B6B),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
