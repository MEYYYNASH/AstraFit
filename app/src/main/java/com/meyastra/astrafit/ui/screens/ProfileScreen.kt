package com.meyastra.astrafit.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.ui.components.AstraGlassCard
import com.meyastra.astrafit.ui.components.FloatingMascotSticker
import com.meyastra.astrafit.ui.components.MascotStickerPickerBar
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.AstraMascotSticker
import com.meyastra.astrafit.ui.theme.AstraThemePreset
import com.meyastra.astrafit.ui.theme.CustomAstraThemeConfig
import com.meyastra.astrafit.ui.theme.LocalAstraGlassEnabled
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import kotlinx.coroutines.delay

@Composable
fun ProfileScreen(
    card: Color,
    text: Color,
    secondary: Color,
    isDark: Boolean,
    selectedTheme: AstraThemePreset = AstraThemePreset.LIME_STUDIO,
    customThemeConfig: CustomAstraThemeConfig = CustomAstraThemeConfig(),
    selectedLanguage: AstraLanguage = AstraLanguage.ENGLISH,
    selectedMascot: AstraMascotSticker = AstraMascotSticker.PANDA,
    customNickname: String = "",
    userEmail: String?,
    profile: UserProfile?,
    onSaveNickname: (String) -> Unit = {},
    onSelectMascot: (AstraMascotSticker) -> Unit = {},
    onOpenFullSettings: () -> Unit = {},
    onSignOut: (() -> Unit)? = null
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isGlassEnabled = LocalAstraGlassEnabled.current
    val isKhmer = selectedLanguage == AstraLanguage.KHMER

    val currentResolvedNickname = customNickname.ifBlank {
        profile?.displayName?.ifBlank { "AstraFit Athlete" } ?: "AstraFit Athlete"
    }
    var nicknameInput by remember(currentResolvedNickname) {
        mutableStateOf(currentResolvedNickname)
    }
    var showSavedBadge by remember { mutableStateOf(false) }

    LaunchedEffect(showSavedBadge) {
        if (showSavedBadge) {
            delay(2000)
            showSavedBadge = false
        }
    }

    val activeThemeLabel = if (selectedTheme == AstraThemePreset.CUSTOM_STUDIO) {
        customThemeConfig.name.ifBlank { "Custom Studio" }
    } else {
        selectedTheme.displayName
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("profile_screen_column")
    ) {
        // 1. Header + Liquid Glass Athlete Identity Hero Card
        StaggeredSection(delayMillis = 0) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.profileHeaderTag,
                            color = secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = if (isKhmer) "ប្រវត្តិរូបរបស់អ្នក" else "Athlete Profile",
                            color = text,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.accent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            color = palette.accentText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AstraGlassCard(
                    cornerRadius = 30.dp,
                    accentTint = selectedMascot.tintAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_identity_hero_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedMascot.drawableRes != null) {
                            FloatingMascotSticker(
                                sticker = selectedMascot,
                                size = 70.dp,
                                showGlassRing = true,
                                modifier = Modifier.testTag("profile_mascot_avatar")
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "User Profile",
                                    tint = palette.onAccent,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentResolvedNickname,
                                color = text,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("profile_display_nickname_text")
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = userEmail ?: if (isKhmer) "ឧបករណ៍ផ្ទាល់ខ្លួន (Local Mode)" else "Local Device Mode",
                                color = secondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = palette.accent.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = activeThemeLabel,
                                        color = palette.accentText,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                if (isGlassEnabled) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.surfaceVariant
                                    ) {
                                        Text(
                                            text = "Glass UI",
                                            color = secondary,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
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

        // 2. Custom Nickname Card (Works immediately right now!)
        StaggeredSection(delayMillis = 45) {
            AstraGlassCard(
                cornerRadius = 28.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_custom_nickname_card")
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
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Badge,
                                    contentDescription = "Custom Nickname",
                                    tint = palette.accentText,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isKhmer) "ឈ្មោះហៅក្រៅ (Custom Nickname)" else "Custom Nickname",
                                    color = text,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = if (isKhmer) {
                                        "កំណត់ឈ្មោះបង្ហាញលើទំព័រដើមភ្លាមៗ"
                                    } else {
                                        "Personalize your greeting across AstraFit right now"
                                    },
                                    color = secondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        AnimatedVisibility(visible = showSavedBadge) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF10B981).copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "Saved",
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = if (isKhmer) "បានរក្សាទុក" else "Saved",
                                        color = Color(0xFF10B981),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = nicknameInput,
                        onValueChange = { if (it.length <= 28) nicknameInput = it },
                        label = {
                            Text(if (isKhmer) "បញ្ចូលឈ្មោះហៅក្រៅរបស់អ្នក" else "Enter your nickname")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_nickname_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val trimmed = nicknameInput.trim().ifBlank { "AstraFit Athlete" }
                            nicknameInput = trimmed
                            onSaveNickname(trimmed)
                            showSavedBadge = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_save_nickname_button")
                    ) {
                        Text(
                            text = if (isKhmer) "រក្សាទុកឈ្មោះហៅក្រៅ" else "Save Nickname",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Cute Mascot Sticker Companion Strip (Panda, Cat, Bunny, Shiba, Fox)
        StaggeredSection(delayMillis = 90) {
            AstraGlassCard(
                cornerRadius = 28.dp,
                accentTint = selectedMascot.tintAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_mascot_picker_card")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isKhmer) "ស្ទីគ័រសត្វគួរឱ្យស្រលាញ់" else "Cute Companion Stickers",
                                color = text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isKhmer) {
                                    "Panda · Cat · Bunny · Shiba · Fox"
                                } else {
                                    "Panda · Cat · Bunny · Shiba · Fox"
                                },
                                color = secondary,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = palette.accentText,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    MascotStickerPickerBar(
                        selectedSticker = selectedMascot,
                        onSelectSticker = onSelectMascot
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Account Login & Sign Up — Coming Soon Preview Card (No dead-end buttons)
        StaggeredSection(delayMillis = 130) {
            AstraGlassCard(
                cornerRadius = 28.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_account_coming_soon_card")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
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
                                    imageVector = Icons.Outlined.CloudSync,
                                    contentDescription = "Account Cloud Sync Coming Soon",
                                    tint = palette.accentText,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isKhmer) "ចូលគណនី & បង្កើតគណនី" else "Login & Sign Up Account",
                                    color = text,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = if (isKhmer) "រក្សាទុកលើ Cloud ឆ្លងឧបករណ៍" else "Cloud backup & multi-device sync",
                                    color = secondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.accent.copy(alpha = 0.16f),
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = palette.accent.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(50)
                                )
                        ) {
                            Text(
                                text = if (isKhmer) "មកដល់ឆាប់ៗនេះ" else "COMING SOON",
                                color = palette.accentText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isKhmer) {
                            "ប្រព័ន្ធចូលគណនី (Login) និងបង្កើតគណនីថ្មី (Sign Up) កំពុងអភិវឌ្ឍន៍។ ឥឡូវនេះអ្នកអាចកំណត់ឈ្មោះហៅក្រៅ និងប្រើមុខងារទាំងអស់ដោយឥតគិតថ្លៃ!"
                        } else {
                            "Account Login and Sign Up with cloud sync are coming in a future update. Right now you can set your Custom Nickname above and enjoy all AstraFit features 100% free."
                        },
                        color = secondary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 5. Dedicated Full Settings Button at the bottom/under Profile
        StaggeredSection(delayMillis = 170) {
            AstraGlassCard(
                cornerRadius = 26.dp,
                accentTint = palette.accent,
                onClick = onOpenFullSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_open_full_settings_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(palette.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Open Full Settings",
                            tint = palette.onAccent,
                            modifier = Modifier.size(23.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isKhmer) "ការកំណត់ពេញលេញ (Settings)" else "Full Settings",
                            color = text,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp
                        )
                        Text(
                            text = if (isKhmer) {
                                "21+ Theme, Liquid Glass, ភាសា, GPS, គោលដៅ & អាប់ដេត"
                            } else {
                                "21+ Themes, Liquid Glass, Language, GPS, Goals & Updates"
                            },
                            color = secondary,
                            fontSize = 12.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = "Go to Full Settings",
                        tint = palette.accentText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        if (onSignOut != null) {
            Spacer(modifier = Modifier.height(16.dp))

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

        Spacer(
            modifier = Modifier
                .height(116.dp)
                .testTag("profile_bottom_spacer")
        )
    }
}
