package com.meyastra.astrafit.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.ui.components.AnimatedProgressRing
import com.meyastra.astrafit.ui.components.CustomThemeStudioBuilder
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.components.ThemePresetGalleryGrid
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.AstraThemePreset
import com.meyastra.astrafit.ui.theme.CustomAstraThemeConfig
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import androidx.compose.foundation.border
import androidx.compose.material.icons.outlined.Redeem
import androidx.compose.material.icons.outlined.WorkspacePremium
import com.meyastra.astrafit.domain.model.PremiumFeature
import com.meyastra.astrafit.ui.components.PremiumRedeemDialog
import com.meyastra.astrafit.ui.components.rememberPremiumEntitlementState
import com.meyastra.astrafit.updater.ApkVerificationReport
import com.meyastra.astrafit.updater.ReleaseInfo
import com.meyastra.astrafit.updater.UpdateCheckResult
import com.meyastra.astrafit.updater.UpdateDownloadState
import com.meyastra.astrafit.updater.VerificationStatus
import java.util.Locale

@Composable
fun ProfileScreen(
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    selectedTheme: AstraThemePreset = AstraThemePreset.LIME_STUDIO,
    customThemeConfig: CustomAstraThemeConfig = CustomAstraThemeConfig(),
    selectedLanguage: AstraLanguage = AstraLanguage.ENGLISH,
    userEmail: String?,
    profile: UserProfile?,
    updateCheckResult: UpdateCheckResult,
    updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    onSelectTheme: (AstraThemePreset) -> Unit = {},
    onApplyCustomTheme: (CustomAstraThemeConfig) -> Unit = {},
    onSelectLanguage: (AstraLanguage) -> Unit = {},
    onThemeChange: (Boolean) -> Unit,
    onReplaySetup: () -> Unit = {},
    onSaveProfile: (String, Double, Long, String, String, String) -> Unit,
    onChannelChange: (String) -> Unit = {},
    onCheckForUpdate: (String, String, String) -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit = {},
    onInstallUpdate: () -> Unit = {},
    onSignOut: (() -> Unit)? = null
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = selectedLanguage == AstraLanguage.KHMER
    val reducedMotion = rememberReducedMotion()
    val entitlementState = rememberPremiumEntitlementState()
    var showRedeemDialog by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf(profile?.displayName ?: "AstraFit Athlete") }
    var distanceGoal by remember { mutableStateOf((profile?.weeklyDistanceGoalKm ?: 25.0).toString()) }
    var calorieGoal by remember { mutableStateOf((profile?.weeklyCalorieGoalKcal ?: 2000L).toString()) }
    var releaseChannel by remember { mutableStateOf(profile?.releaseChannel ?: "Stable") }

    if (showRedeemDialog) {
        PremiumRedeemDialog(
            isKhmer = isKhmer,
            isDark = isDark,
            onDismiss = { showRedeemDialog = false }
        )
    }

    val githubOwner = profile?.githubOwner
        ?.takeIf { it.isNotBlank() && !it.equals("meyastra", ignoreCase = true) }
        ?: "MEYYYNASH"
    val githubRepo = profile?.githubRepo?.ifBlank { "AstraFit" } ?: "AstraFit"

    LaunchedEffect(profile) {
        if (profile != null) {
            displayName = profile.displayName
            distanceGoal = profile.weeklyDistanceGoalKm.toString()
            calorieGoal = profile.weeklyCalorieGoalKcal.toString()
            releaseChannel = profile.releaseChannel.ifBlank { "Stable" }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("profile_screen_column")
    ) {
        // Header + Athlete Card
        StaggeredSection(delayMillis = 0) {
            Column {
                Text(
                    text = strings.profileHeaderTag,
                    color = secondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = strings.profileSettingsAndUpdates,
                    color = text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = card),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(palette.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "User Profile",
                                tint = palette.onAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                color = text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = userEmail ?: "Synced with AstraFit Cloud",
                                color = secondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // AstraFit PRO & 10 Redeem Codes Vault Card
        StaggeredSection(delayMillis = 25) {
            val goldAccent = Color(0xFFF59E0B)
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, goldAccent.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                    .testTag("profile_pro_redeem_card")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(goldAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WorkspacePremium,
                                    contentDescription = "AstraFit PRO",
                                    tint = goldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isKhmer) "AstraFit PRO & កូដប្ដូរយកមុខងារ" else "AstraFit PRO & Redeem Codes",
                                    color = text,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = if (entitlementState.isFullVipUnlocked) {
                                        if (isKhmer) "VIP ពេញលេញ (6/6 មុខងារ PRO បានបើក)" else "Full VIP Active (6/6 PRO Features Unlocked)"
                                    } else {
                                        if (isKhmer) {
                                            "បានបើក ${entitlementState.unlockedCount}/${PremiumFeature.entries.size} មុខងារ PRO · 10 កូដផ្លូវការ"
                                        } else {
                                            "${entitlementState.unlockedCount}/${PremiumFeature.entries.size} PRO Features Unlocked · 10 Official Codes"
                                        }
                                    },
                                    color = secondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isKhmer) {
                            "បើកមើលប្រតិទិនចាស់ៗក្រោយ 7 ថ្ងៃ (>7d), រក្សាទុកប្រវត្តិលើសពី 3 វគ្គ, រូបសញ្ញា ម៉ូតូ/ឡាន និងវីដេអូ 3D MP4។"
                        } else {
                            "Unlock >7 Days calendar history, >3 saved sessions, Motorbike/Car pointers, and 3D MP4 video export."
                        },
                        color = secondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { showRedeemDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = goldAccent,
                            contentColor = Color(0xFF141613)
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_open_redeem_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Redeem,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isKhmer) "បញ្ចូលកូដ Redeem (10 កូដ)" else "Enter Redeem Code (10 Official Codes)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // App System Language Card (English / ភាសាខ្មែរ)
        StaggeredSection(delayMillis = 40) {
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_language_card")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = strings.profileLanguageTitle,
                        color = text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = strings.profileLanguageSub,
                        color = secondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AstraLanguage.entries.forEach { lang ->
                            val isSelected = selectedLanguage == lang
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) palette.accent else palette.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onSelectLanguage(lang) }
                                    .testTag("language_option_${lang.code}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = lang.nativeLabel,
                                            color = if (isSelected) palette.onAccent else text,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = lang.subtitle,
                                            color = if (isSelected) palette.onAccent.copy(alpha = 0.8f) else secondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected language",
                                            tint = palette.onAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Appearance & 18-Theme Studio + Custom Theme Builder Card (28dp)
        StaggeredSection(delayMillis = 60) {
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_theme_studio_card")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                imageVector = if (isDark) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                                contentDescription = "Appearance theme",
                                tint = text,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.profileThemeStudioTitle,
                                color = text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            val activeThemeLabel = if (selectedTheme == AstraThemePreset.CUSTOM_STUDIO) {
                                "${customThemeConfig.name} · Custom"
                            } else {
                                "${selectedTheme.displayName} · ${selectedTheme.subtitle}"
                            }
                            Text(
                                text = activeThemeLabel,
                                color = secondary,
                                fontSize = 12.sp
                            )
                        }

                        Switch(
                            checked = isDark,
                            onCheckedChange = onThemeChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.onAccent,
                                checkedTrackColor = palette.accent
                            ),
                            modifier = Modifier.testTag("dark_theme_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ThemePresetGalleryGrid(
                        selectedPreset = selectedTheme,
                        customConfig = customThemeConfig,
                        onSelectPreset = onSelectTheme
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    CustomThemeStudioBuilder(
                        customConfig = customThemeConfig,
                        isCustomSelected = selectedTheme == AstraThemePreset.CUSTOM_STUDIO,
                        onApplyCustomTheme = onApplyCustomTheme
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = onReplaySetup,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("replay_onboarding_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = strings.profileReopenSetupBtn,
                            tint = text,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.profileReopenSetupBtn,
                            color = text,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Dark Updates Card (meyastra/AstraFit, circular version / download percent ring, Stable & Beta, Download & Install)
        StaggeredSection(delayMillis = 120) {
            DarkUpdatesCard(
                releaseChannel = releaseChannel,
                repoSlug = "$githubOwner/$githubRepo",
                updateCheckResult = updateCheckResult,
                updateDownloadState = updateDownloadState,
                reducedMotion = reducedMotion,
                onSelectChannel = { newChannel ->
                    releaseChannel = newChannel
                    onChannelChange(newChannel)
                },
                onCheckForUpdate = {
                    onCheckForUpdate(githubOwner, githubRepo, releaseChannel)
                },
                onDownloadUpdate = onDownloadUpdate,
                onInstallUpdate = onInstallUpdate
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Goals Card (28dp)
        StaggeredSection(delayMillis = 180) {
            Card(
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = strings.profileWeeklyGoalsCardTitle,
                        color = text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "Customize your name and weekly training targets.",
                        color = secondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = distanceGoal,
                            onValueChange = { distanceGoal = it },
                            label = { Text("Distance (km)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = calorieGoal,
                            onValueChange = { calorieGoal = it },
                            label = { Text("Energy (kcal)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_profile_button")
                    ) {
                        Text(strings.profileSaveGoalsBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (onSignOut != null) {
            Spacer(modifier = Modifier.height(18.dp))

            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = strings.profileSignOutBtn,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.profileSignOutBtn,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(108.dp))
    }
}

@Composable
private fun DarkUpdatesCard(
    releaseChannel: String,
    repoSlug: String,
    updateCheckResult: UpdateCheckResult,
    updateDownloadState: UpdateDownloadState,
    reducedMotion: Boolean,
    onSelectChannel: (String) -> Unit,
    onCheckForUpdate: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onInstallUpdate: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val darkAccent = if (palette.accent == Color(0xFF151515)) Color(0xFFE6E6E6) else palette.accent
    val darkOnAccent = if (palette.accent == Color(0xFF151515)) Color(0xFF121212) else palette.onAccent
    val cardBg = palette.capsuleBg
    val cardInnerSurface = Color.White.copy(alpha = 0.08f)
    val primaryWhite = Color(0xFFF6F8F3)
    val mutedText = Color(0xFF969D90)

    val ringProgress = when (updateDownloadState) {
        is UpdateDownloadState.Downloading -> updateDownloadState.progress.coerceIn(0.02f, 1f)
        is UpdateDownloadState.Verifying -> 0.96f
        is UpdateDownloadState.ReadyToInstall -> 1f
        else -> when (updateCheckResult) {
            is UpdateCheckResult.UpdateAvailable -> 0.72f
            is UpdateCheckResult.UpToDate -> 1f
            else -> 0.85f
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = if (reducedMotion) snap() else spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("github_updater_card")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Top row: Circular Progress Ring + Title / Repo info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular ring showing installed version or live download percent
                Box(contentAlignment = Alignment.Center) {
                    if (updateCheckResult is UpdateCheckResult.Checking) {
                        Box(
                            modifier = Modifier.size(78.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = darkAccent,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                strokeWidth = 5.dp,
                                modifier = Modifier.size(72.dp)
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                color = primaryWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        AnimatedProgressRing(
                            progress = ringProgress,
                            size = 78.dp,
                            strokeWidth = 5.5.dp,
                            activeColor = darkAccent,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            durationMillis = if (updateDownloadState is UpdateDownloadState.Downloading) 180 else 720
                        ) {
                            when (updateDownloadState) {
                                is UpdateDownloadState.Downloading -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${updateDownloadState.percent}%",
                                            color = darkAccent,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "APK",
                                            color = mutedText,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                is UpdateDownloadState.Verifying -> {
                                    CircularProgressIndicator(
                                        color = darkAccent,
                                        trackColor = Color.White.copy(alpha = 0.14f),
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                is UpdateDownloadState.ReadyToInstall -> {
                                    val verifiedOk = !updateDownloadState.hasSignatureMismatch &&
                                        !updateDownloadState.verification.hasIntegrityFailure
                                    Icon(
                                        imageVector = if (verifiedOk) Icons.Outlined.Check else Icons.Outlined.ErrorOutline,
                                        contentDescription = if (verifiedOk) "Verified and ready to install" else "Verification warning",
                                        tint = if (verifiedOk) Color(0xFF00C48C) else Color(0xFFFFCA6B),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                else -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "v${BuildConfig.VERSION_NAME}",
                                            color = primaryWhite,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = releaseChannel,
                                            color = mutedText,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UPDATES",
                        color = darkAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            updateDownloadState is UpdateDownloadState.Verifying ->
                                "Verifying Package..."
                            updateDownloadState is UpdateDownloadState.ReadyToInstall ->
                                "Ready to Install"
                            updateDownloadState is UpdateDownloadState.Downloading ->
                                "Downloading Update..."
                            updateCheckResult is UpdateCheckResult.UpdateAvailable ->
                                "Update Available"
                            updateCheckResult is UpdateCheckResult.UpToDate ->
                                "Up to Date"
                            else ->
                                "AstraFit v${BuildConfig.VERSION_NAME}"
                        },
                        color = primaryWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "GitHub · $repoSlug",
                        color = mutedText,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stable / Beta channel switch
            Surface(
                shape = RoundedCornerShape(50),
                color = cardInnerSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Stable", "Beta").forEach { channel ->
                        val selected = releaseChannel.equals(channel, ignoreCase = true)
                        val spec = if (reducedMotion) snap<Color>() else tween(200)
                        val bg by animateColorAsState(
                            targetValue = if (selected) darkAccent else Color.Transparent,
                            animationSpec = spec,
                            label = "channelBg"
                        )
                        val labelColor by animateColorAsState(
                            targetValue = if (selected) darkOnAccent else primaryWhite.copy(alpha = 0.8f),
                            animationSpec = spec,
                            label = "channelText"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(bg)
                                .clickable { onSelectChannel(channel) }
                                .padding(vertical = 10.dp)
                                .testTag("update_channel_${channel.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = channel,
                                color = labelColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Inline release details (version, APK size, changelog, Download -> Install flow)
            when (updateCheckResult) {
                is UpdateCheckResult.UpdateAvailable -> {
                    val info = updateCheckResult.releaseInfo
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardInnerSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "v${info.versionName}",
                                        color = darkAccent,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (info.isPrerelease) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = darkAccent.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "BETA",
                                                color = darkAccent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = info.formattedApkSize,
                                    color = mutedText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(
                                text = info.formattedReleaseNotes.ifBlank {
                                    "Performance upgrades, map improvements, and latest fixes."
                                },
                                color = primaryWhite.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )

                            if (updateDownloadState is UpdateDownloadState.Downloading) {
                                val dlMb = updateDownloadState.downloadedBytes / 1_048_576.0
                                val totMb = updateDownloadState.totalBytes / 1_048_576.0
                                val sizeProgress = if (totMb > 0.05) {
                                    String.format(Locale.US, "%.1f / %.1f MB", dlMb, totMb)
                                } else {
                                    "${updateDownloadState.percent}%"
                                }
                                Text(
                                    text = "Downloading APK · $sizeProgress",
                                    color = darkAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (updateDownloadState is UpdateDownloadState.Verifying) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = darkAccent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Verifying file size, SHA-256, package & signature...",
                                        color = primaryWhite.copy(alpha = 0.85f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            if (updateDownloadState is UpdateDownloadState.ReadyToInstall) {
                                Spacer(modifier = Modifier.height(4.dp))
                                ApkVerificationChecklist(
                                    report = updateDownloadState.verification,
                                    textColor = primaryWhite
                                )
                            }

                            if (updateDownloadState is UpdateDownloadState.Error) {
                                Text(
                                    text = updateDownloadState.message,
                                    color = Color(0xFFFF7B7B),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val cardContext = LocalContext.current
                    when (updateDownloadState) {
                        is UpdateDownloadState.Verifying -> {
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = cardInnerSurface,
                                    disabledContentColor = darkAccent
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Text(
                                    text = "Verifying update...",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        is UpdateDownloadState.ReadyToInstall -> {
                            when {
                                updateDownloadState.verification.hasIntegrityFailure -> {
                                    Button(
                                        onClick = { onDownloadUpdate(info) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = darkAccent,
                                            contentColor = darkOnAccent
                                        ),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("redownload_update_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Redownload update",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                updateDownloadState.hasSignatureMismatch -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                val url = info.apkUrl.ifBlank { info.htmlReleaseUrl }
                                                runCatching {
                                                    cardContext.startActivity(
                                                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    )
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = darkAccent,
                                                contentColor = darkOnAccent
                                            ),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                                .testTag("download_in_browser_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.OpenInNew,
                                                contentDescription = null,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Save v${info.versionName} in Browser",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                runCatching {
                                                    cardContext.startActivity(
                                                        Intent(
                                                            Intent.ACTION_DELETE,
                                                            Uri.parse("package:${cardContext.packageName}")
                                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    )
                                                }
                                            },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("uninstall_old_app_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = null,
                                                tint = Color(0xFFFFCA6B),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Uninstall Old Version First",
                                                color = Color(0xFFFFCA6B),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    Button(
                                        onClick = onInstallUpdate,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = darkAccent,
                                            contentColor = darkOnAccent
                                        ),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("install_apk_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.InstallMobile,
                                            contentDescription = null,
                                            modifier = Modifier.size(21.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Install update",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        is UpdateDownloadState.Downloading -> {
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = cardInnerSurface,
                                    disabledContentColor = darkAccent
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Text(
                                    text = "Downloading ${updateDownloadState.percent}%...",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        else -> {
                            Button(
                                onClick = { onDownloadUpdate(info) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = darkAccent,
                                    contentColor = darkOnAccent
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("download_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Download (${info.formattedApkSize})",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                is UpdateCheckResult.UpToDate -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "You are on the latest ${updateCheckResult.channel} release (v${updateCheckResult.currentVersionName}).",
                        color = mutedText,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BuiltInV230ReleaseNotesBox(
                        accentColor = darkAccent,
                        cardInnerSurface = cardInnerSurface,
                        primaryWhite = primaryWhite
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CheckUpdatesActionButton(
                        isChecking = false,
                        onClick = onCheckForUpdate
                    )
                }

                is UpdateCheckResult.NoReleasesFound -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = updateCheckResult.message,
                        color = Color(0xFFFF9B85),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BuiltInV230ReleaseNotesBox(
                        accentColor = darkAccent,
                        cardInnerSurface = cardInnerSurface,
                        primaryWhite = primaryWhite
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CheckUpdatesActionButton(
                        isChecking = false,
                        onClick = onCheckForUpdate
                    )
                }

                is UpdateCheckResult.Checking -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    BuiltInV230ReleaseNotesBox(
                        accentColor = darkAccent,
                        cardInnerSurface = cardInnerSurface,
                        primaryWhite = primaryWhite
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    CheckUpdatesActionButton(
                        isChecking = true,
                        onClick = onCheckForUpdate
                    )
                }

                is UpdateCheckResult.Idle -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    BuiltInV230ReleaseNotesBox(
                        accentColor = darkAccent,
                        cardInnerSurface = cardInnerSurface,
                        primaryWhite = primaryWhite
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    CheckUpdatesActionButton(
                        isChecking = false,
                        onClick = onCheckForUpdate
                    )
                }
            }
        }
    }
}

@Composable
private fun BuiltInV230ReleaseNotesBox(
    accentColor: Color,
    cardInnerSurface: Color,
    primaryWhite: Color
) {
    val strings = LocalAstraStrings.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardInnerSurface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("release_notes_v230_box")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.releaseNotesV230Title,
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "v2.9.5",
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            listOf(
                strings.releaseNotesV230Bullet1,
                strings.releaseNotesV230Bullet2,
                strings.releaseNotesV230Bullet3
            ).forEach { note ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = note,
                        color = primaryWhite.copy(alpha = 0.88f),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ApkVerificationChecklist(
    report: ApkVerificationReport,
    textColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp)
            .testTag("apk_verification_checklist"),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        VerificationCheckRow(
            status = report.fileSizeStatus,
            label = report.fileSizeLabel,
            textColor = textColor,
            tag = "verify_row_file_size"
        )
        VerificationCheckRow(
            status = report.sha256Status,
            label = report.sha256Label,
            textColor = textColor,
            tag = "verify_row_sha256"
        )
        VerificationCheckRow(
            status = report.packageStatus,
            label = report.packageLabel,
            textColor = textColor,
            tag = "verify_row_package"
        )
        VerificationCheckRow(
            status = report.signatureStatus,
            label = report.signatureLabel,
            textColor = textColor,
            tag = "verify_row_signature"
        )
    }
}

@Composable
private fun VerificationCheckRow(
    status: VerificationStatus,
    label: String,
    textColor: Color,
    tag: String
) {
    val (icon, iconTint, labelTint) = when (status) {
        VerificationStatus.PASSED -> Triple(
            Icons.Outlined.CheckCircle,
            Color(0xFF00C48C),
            textColor
        )
        VerificationStatus.WARNING -> Triple(
            Icons.Outlined.ErrorOutline,
            Color(0xFFFFCA6B),
            Color(0xFFFFDF9E)
        )
        VerificationStatus.FAILED -> Triple(
            Icons.Outlined.Cancel,
            Color(0xFFFF6B6B),
            Color(0xFFFFA5A5)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = status.name,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            color = labelTint,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 19.sp
        )
    }
}

@Composable
private fun CheckUpdatesActionButton(
    isChecking: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val darkAccent = if (palette.accent == Color(0xFF151515)) Color(0xFFE6E6E6) else palette.accent
    val darkOnAccent = if (palette.accent == Color(0xFF151515)) Color(0xFF121212) else palette.onAccent

    Button(
        onClick = onClick,
        enabled = !isChecking,
        colors = ButtonDefaults.buttonColors(
            containerColor = darkAccent,
            contentColor = darkOnAccent,
            disabledContainerColor = Color.White.copy(alpha = 0.08f),
            disabledContentColor = Color(0xFF969D90)
        ),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("check_github_updates_button")
    ) {
        if (isChecking) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = darkAccent,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Checking GitHub Releases...", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        } else {
            Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Check for Updates", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
