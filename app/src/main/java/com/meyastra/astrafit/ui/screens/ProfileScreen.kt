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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudSync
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
import com.meyastra.astrafit.ui.components.AnimalStaggerBlock
import com.meyastra.astrafit.ui.components.AnimalStyleCard
import com.meyastra.astrafit.ui.components.AnimalStylePickerGrid
import com.meyastra.astrafit.ui.components.AnimalVectorFace
import com.meyastra.astrafit.ui.components.AstraIconType
import com.meyastra.astrafit.ui.components.AstraLineIcon
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.AnimalStyleId
import com.meyastra.astrafit.ui.theme.AstraMascotSticker
import com.meyastra.astrafit.ui.theme.AstraThemePreset
import com.meyastra.astrafit.ui.theme.CustomAstraThemeConfig
import com.meyastra.astrafit.ui.theme.LocalAnimalStyle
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
    selectedAnimalStyle: AnimalStyleId = AnimalStyleId.PANDA,
    customNickname: String = "",
    userEmail: String?,
    profile: UserProfile?,
    onSaveNickname: (String) -> Unit = {},
    onSelectMascot: (AstraMascotSticker) -> Unit = {},
    onSelectAnimalStyle: (AnimalStyleId) -> Unit = {},
    onOpenFullSettings: () -> Unit = {},
    onSignOut: (() -> Unit)? = null
) {
    val palette = LocalAstraPalette.current
    val tokens = LocalAnimalStyle.current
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

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("profile_screen_column")
        ) {
            // 1. Unified Athlete Identity & Companion Hero Card (no duplicate animal face)
            AnimalStaggerBlock(index = 0) {
                AnimalStyleCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_identity_hero_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(tokens.mascotFrameRadius))
                                    .background(tokens.tintColor)
                                    .then(
                                        if (tokens.borderWidth > 0.dp) {
                                            Modifier.border(
                                                1.dp,
                                                tokens.borderColor.copy(alpha = 0.45f),
                                                RoundedCornerShape(tokens.mascotFrameRadius)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("profile_mascot_avatar"),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimalVectorFace(
                                    animal = selectedAnimalStyle,
                                    modifier = Modifier.size(66.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentResolvedNickname,
                                        color = text,
                                        fontWeight = tokens.headingWeight,
                                        fontFamily = tokens.headingFont,
                                        fontSize = 21.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("profile_display_nickname_text")
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.accent.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "v${BuildConfig.VERSION_NAME}",
                                            color = palette.accentText,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = userEmail ?: if (isKhmer) "ឧបករណ៍ផ្ទាល់ខ្លួន (Local Mode)" else "Local Device Mode",
                                    color = secondary,
                                    fontSize = 12.sp,
                                    fontFamily = tokens.bodyFont,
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
                                            text = tokens.styleName,
                                            color = palette.accentText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = tokens.bodyFont,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = tokens.tintColor
                                    ) {
                                        Text(
                                            text = if (isGlassEnabled) tokens.chipTagLabel else "Minimal UI",
                                            color = text,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = tokens.bodyFont,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = tokens.tintColor.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("animal_mascot_banner_profile")
                        ) {
                            Text(
                                text = "${tokens.id.displayName}: Pick your buddy — the whole app adapts cleanly with it.",
                                color = text,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = tokens.bodyFont,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Cute Companion Stickers — 5x2 Animal Style Picker Grid (Transforms whole app!)
            AnimalStaggerBlock(index = 2) {
                AnimalStyleCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_mascot_picker_card")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isKhmer) "ស្ទីគ័រសត្វទាំង ១០ រចនាប័ទ្ម" else "Cute Companion Stickers",
                                    color = text,
                                    fontWeight = tokens.headingWeight,
                                    fontFamily = tokens.headingFont,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = if (isKhmer) {
                                        "ជ្រើសសត្វមួយដើម្បីផ្លាស់ប្តូរពណ៌ ពុម្ពអក្សរ និងចលនាកម្មវិធីទាំងមូល"
                                    } else {
                                        "10 distinct styles · Re-themes colors, font, cards, motion & nav"
                                    },
                                    color = secondary,
                                    fontSize = 12.sp,
                                    fontFamily = tokens.bodyFont
                                )
                            }
                            AstraLineIcon(
                                icon = AstraIconType.SPARK,
                                tint = palette.accent,
                                size = 20.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        AnimalStylePickerGrid(
                            selectedAnimal = selectedAnimalStyle,
                            onSelectAnimal = onSelectAnimalStyle
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Custom Nickname Card
            AnimalStaggerBlock(index = 3) {
                AnimalStyleCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_custom_nickname_card")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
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
                                        fontFamily = tokens.headingFont,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = if (isKhmer) {
                                            "កំណត់ឈ្មោះបង្ហាញលើទំព័រដើមភ្លាមៗ"
                                        } else {
                                            "Personalize your greeting across AstraFit right now"
                                        },
                                        color = secondary,
                                        fontSize = 12.sp,
                                        fontFamily = tokens.bodyFont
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
                            shape = RoundedCornerShape(tokens.buttonRadius.coerceAtMost(20.dp)),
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
                            shape = RoundedCornerShape(tokens.buttonRadius),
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

            // 4. Account Login & Sign Up — Coming Soon Card
            AnimalStaggerBlock(index = 4) {
                AnimalStyleCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_account_coming_soon_card")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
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
                                        .background(tokens.tintColor),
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
                                        fontFamily = tokens.headingFont,
                                        fontSize = 15.5.sp
                                    )
                                    Text(
                                        text = if (isKhmer) "រក្សាទុកលើ Cloud ឆ្លងឧបករណ៍" else "Cloud backup & multi-device sync",
                                        color = secondary,
                                        fontSize = 12.sp,
                                        fontFamily = tokens.bodyFont
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.accent.copy(alpha = 0.16f),
                                modifier = Modifier.border(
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

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (isKhmer) {
                                "ប្រព័ន្ធចូលគណនី (Login) និងបង្កើតគណនីថ្មី (Sign Up) កំពុងអភិវឌ្ឍន៍។ ឥឡូវនេះអ្នកអាចកំណត់ឈ្មោះហៅក្រៅ និងប្រើមុខងារទាំងអស់ដោយឥតគិតថ្លៃ!"
                            } else {
                                "Account Login and Sign Up with cloud sync are coming in a future update. Right now you can set your Custom Nickname above and enjoy all AstraFit features 100% free."
                            },
                            color = secondary,
                            fontSize = 12.5.sp,
                            fontFamily = tokens.bodyFont,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Dedicated Full Settings Button
            AnimalStaggerBlock(index = 5) {
                AnimalStyleCard(
                    onClick = onOpenFullSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_open_full_settings_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(tokens.iconBoxRadius))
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
                                fontFamily = tokens.headingFont,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isKhmer) {
                                    "10 Animal Styles, 21+ Themes, ភាសា, GPS, គោលដៅ & អាប់ដេត"
                                } else {
                                    "10 Animal Styles, 21+ Themes, Language, GPS, Goals & Updates"
                                },
                                color = secondary,
                                fontSize = 12.sp,
                                fontFamily = tokens.bodyFont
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
                    shape = RoundedCornerShape(tokens.buttonRadius),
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
                    .height(132.dp)
                    .testTag("profile_bottom_spacer")
            )
        }
    }
}
