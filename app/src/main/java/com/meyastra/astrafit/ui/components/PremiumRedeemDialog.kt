package com.meyastra.astrafit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Redeem
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.meyastra.astrafit.domain.model.PremiumEntitlementState
import com.meyastra.astrafit.domain.model.PremiumFeature
import com.meyastra.astrafit.domain.model.PremiumRedeemManager
import com.meyastra.astrafit.domain.model.RedeemCodeResult
import com.meyastra.astrafit.ui.theme.LocalAstraPalette

@Composable
fun rememberPremiumEntitlementState(): PremiumEntitlementState {
    val context = LocalContext.current
    LaunchedEffect(context) {
        PremiumRedeemManager.ensureLoaded(context)
    }
    val state by PremiumRedeemManager.state.collectAsState()
    return state
}

@Composable
fun PremiumFeatureGateCard(
    feature: PremiumFeature,
    isKhmer: Boolean,
    hiddenCountBadge: String? = null,
    cardColor: Color,
    textColor: Color,
    secondaryColor: Color,
    tag: String = "premium_gate_${feature.id}",
    onOpenRedeemDialog: () -> Unit
) {
    val goldAccent = Color(0xFFF59E0B)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.2.dp, goldAccent.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
            .testTag(tag)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(goldAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "PRO Feature Locked",
                            tint = goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = goldAccent.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = "ASTRAFIT PRO",
                                    color = goldAccent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            if (!hiddenCountBadge.isNullOrBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = hiddenCountBadge,
                                    color = secondaryColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = feature.title(isKhmer),
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = feature.description(isKhmer),
                color = secondaryColor,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onOpenRedeemDialog,
                colors = ButtonDefaults.buttonColors(
                    containerColor = goldAccent,
                    contentColor = Color(0xFF141613)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("${tag}_unlock_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Redeem,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isKhmer) {
                        "បញ្ចូលកូដ Redeem / បើកមុខងារ PRO"
                    } else {
                        "Redeem Code / Unlock PRO Feature"
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
fun PremiumRedeemDialog(
    isKhmer: Boolean,
    isDark: Boolean,
    highlightedFeature: PremiumFeature? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAstraPalette.current
    val entitlementState = rememberPremiumEntitlementState()
    var codeInput by remember { mutableStateOf("") }
    var lastResult by remember { mutableStateOf<RedeemCodeResult?>(null) }
    val scrollState = rememberScrollState()

    val surfaceColor = if (isDark) Color(0xFF161914) else Color.White
    val cardColor = if (isDark) Color(0xFF1F241D) else Color(0xFFF4F7F2)
    val textColor = if (isDark) Color(0xFFF3F6F1) else Color(0xFF181C16)
    val secondaryColor = if (isDark) Color(0xFF9AA396) else Color(0xFF5D6659)
    val goldAccent = Color(0xFFF59E0B)
    val greenSuccess = Color(0xFF10B981)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = surfaceColor,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .testTag("premium_redeem_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(goldAccent.copy(alpha = 0.18f)),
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
                                text = if (isKhmer) "ASTRAFIT PRO & កូដ REDEEM" else "ASTRAFIT PRO & REDEEM VAULT",
                                color = textColor,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (entitlementState.isFullVipUnlocked) {
                                    if (isKhmer) "VIP ពេញលេញត្រូវបានបើក (6/6 មុខងារ)" else "Full VIP Active (6/6 PRO Features Unlocked)"
                                } else {
                                    if (isKhmer) {
                                        "បានបើក ${entitlementState.unlockedCount}/${PremiumFeature.entries.size} មុខងារ PRO"
                                    } else {
                                        "${entitlementState.unlockedCount}/${PremiumFeature.entries.size} PRO Features Unlocked"
                                    }
                                },
                                color = if (entitlementState.isFullVipUnlocked) greenSuccess else secondaryColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("premium_redeem_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = textColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 510.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Highlighted Feature Banner if triggered from a specific lock gate
                    if (highlightedFeature != null && !entitlementState.hasFeature(highlightedFeature)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = goldAccent.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (isKhmer) "មុខងារដែលត្រូវការបើក:" else "REQUIRED PRO FEATURE:",
                                    color = goldAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = highlightedFeature.title(isKhmer),
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = highlightedFeature.description(isKhmer),
                                    color = secondaryColor,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }

                    // Code Input Box + Redeem Button
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isKhmer) {
                                    "បញ្ចូលកូដប្ដូរយកមុខងារ (Redeem Code)"
                                } else {
                                    "Enter Redeem Code (10 Official Codes)"
                                },
                                color = textColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it.uppercase() },
                                placeholder = {
                                    Text(
                                        text = "ASTRA-VIP-UNLIMITED or ASTRA-GIFT-01",
                                        fontSize = 12.sp
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("redeem_code_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    lastResult = PremiumRedeemManager.redeemCode(context, codeInput)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = goldAccent,
                                    contentColor = Color(0xFF141613)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .testTag("redeem_code_submit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Redeem,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isKhmer) "ប្ដូរយកកូដឥឡូវនេះ (Redeem)" else "Redeem Code Now",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }

                            // Feedback Banner on Redeem Result
                            lastResult?.let { result ->
                                Spacer(modifier = Modifier.height(10.dp))
                                val (bgColor, accentTint, message) = when (result) {
                                    is RedeemCodeResult.MasterVipUnlocked -> Triple(
                                        greenSuccess.copy(alpha = 0.16f),
                                        greenSuccess,
                                        if (isKhmer) {
                                            "🎉 បើក VIP ពេញលេញជោគជ័យ! មុខងារ PRO ទាំង 6 ត្រូវបានបើកដោយឥតកំណត់ (ប្រើលើកទី #${result.totalUses})។"
                                        } else {
                                            "🎉 Master VIP Unlocked! All 6 PRO features are now permanently active (Unlimited code use #${result.totalUses})."
                                        }
                                    )
                                    is RedeemCodeResult.SingleFeatureUnlocked -> Triple(
                                        greenSuccess.copy(alpha = 0.16f),
                                        greenSuccess,
                                        if (isKhmer) {
                                            "🎁 កូដ ${result.code} (ប្រើបាន 1/1 ដង) បានបើកមុខងារដោយចៃដន្យ៖ ${result.unlockedFeature.titleKm}"
                                        } else {
                                            "🎁 Code ${result.code} (1/1 use limit) randomly unlocked: ${result.unlockedFeature.titleEn}"
                                        }
                                    )
                                    is RedeemCodeResult.ErrorAlreadyUsed -> Triple(
                                        Color(0xFFEF4444).copy(alpha = 0.16f),
                                        Color(0xFFEF4444),
                                        if (isKhmer) {
                                            "⚠️ កូដ ${result.code} ត្រូវបានប្រើរួចហើយ (កំណត់ប្រើបានតែ 1 ដងគត់ · បានបើក ${result.previouslyUnlocked?.titleKm ?: "មុខងារ PRO"})។"
                                        } else {
                                            "⚠️ Code ${result.code} has already been used (1-use limit reached · previously unlocked ${result.previouslyUnlocked?.titleEn ?: "a PRO feature"})."
                                        }
                                    )
                                    is RedeemCodeResult.ErrorInvalidCode -> Triple(
                                        Color(0xFFEF4444).copy(alpha = 0.16f),
                                        Color(0xFFEF4444),
                                        if (isKhmer) {
                                            "❌ កូដមិនត្រឹមត្រូវទេ។ សូមជ្រើសរើសកូដណាមួយពីបញ្ជីកូដទាំង 10 ខាងក្រោម។"
                                        } else {
                                            "❌ Invalid code. Tap any of the 10 official codes below to auto-fill and redeem."
                                        }
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("redeem_code_result_banner")
                                ) {
                                    Text(
                                        text = message,
                                        color = accentTint,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 17.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Section 1: All 6 AstraFit PRO Features Status
                    Text(
                        text = if (isKhmer) {
                            "មុខងារ ASTRAFIT PRO ទាំង 6 (6 PRO FEATURES)"
                        } else {
                            "6 ASTRAFIT PRO FEATURES"
                        },
                        color = secondaryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )

                    PremiumFeature.entries.forEach { feature ->
                        val isUnlocked = entitlementState.hasFeature(feature)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isUnlocked) greenSuccess.copy(alpha = 0.10f) else cardColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = if (isUnlocked) greenSuccess.copy(alpha = 0.35f) else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isUnlocked) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = if (isUnlocked) greenSuccess else goldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = feature.title(isKhmer),
                                        color = textColor,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = feature.description(isKhmer),
                                        color = secondaryColor,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isUnlocked) greenSuccess else goldAccent.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = if (isUnlocked) "UNLOCKED" else "PRO",
                                        color = if (isUnlocked) Color.White else goldAccent,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Section 2: 10 Official Redeem Codes (Tap any code to fill & redeem!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isKhmer) {
                                "បញ្ជីកូដទាំង 10 (ចុចលើកូដដើម្បីប្រើ)"
                            } else {
                                "10 OFFICIAL CODES (TAP TO REDEEM)"
                            },
                            color = secondaryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.9.sp
                        )

                        if (entitlementState.unlockedCount > 0 || entitlementState.redeemedSingleUseCodes.isNotEmpty()) {
                            Surface(
                                onClick = {
                                    PremiumRedeemManager.resetAllForTesting(context)
                                    lastResult = null
                                    codeInput = ""
                                },
                                shape = RoundedCornerShape(50),
                                color = palette.surfaceVariant,
                                modifier = Modifier.testTag("redeem_reset_demo_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = "Reset codes",
                                        tint = textColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isKhmer) "កំណត់កូដឡើងវិញ" else "Reset Demo",
                                        color = textColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    PremiumRedeemManager.ALL_TEN_CODES.forEach { spec ->
                        val isUsedSingle = !spec.isUnlimitedMaster &&
                            spec.code in entitlementState.redeemedSingleUseCodes
                        val unlockedByThisCode = entitlementState.codeToUnlockedFeatureId[spec.code]
                            ?.let { PremiumFeature.fromId(it) }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                spec.isUnlimitedMaster -> goldAccent.copy(alpha = 0.14f)
                                isUsedSingle -> cardColor.copy(alpha = 0.55f)
                                else -> cardColor
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (spec.isUnlimitedMaster) goldAccent.copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    codeInput = spec.code
                                    lastResult = PremiumRedeemManager.redeemCode(context, spec.code)
                                }
                                .testTag("redeem_code_chip_${spec.code}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (spec.isUnlimitedMaster) {
                                                Icons.Outlined.AutoAwesome
                                            } else {
                                                Icons.Outlined.Redeem
                                            },
                                            contentDescription = null,
                                            tint = if (spec.isUnlimitedMaster) goldAccent else palette.accentText,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = spec.code,
                                            color = textColor,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isUsedSingle && unlockedByThisCode != null) {
                                            if (isKhmer) {
                                                "ប្រើរួចហើយ (1/1) · បានបើក៖ ${unlockedByThisCode.titleKm}"
                                            } else {
                                                "Used (1/1 limit) · Unlocked: ${unlockedByThisCode.titleEn}"
                                            }
                                        } else {
                                            if (isKhmer) spec.labelKm else spec.labelEn
                                        },
                                        color = secondaryColor,
                                        fontSize = 11.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when {
                                        spec.isUnlimitedMaster -> goldAccent
                                        isUsedSingle -> secondaryColor.copy(alpha = 0.22f)
                                        else -> palette.accent
                                    }
                                ) {
                                    Text(
                                        text = when {
                                            spec.isUnlimitedMaster -> "∞ NO LIMIT"
                                            isUsedSingle -> "USED 1/1"
                                            else -> "1 USE"
                                        },
                                        color = when {
                                            spec.isUnlimitedMaster -> Color(0xFF141613)
                                            isUsedSingle -> secondaryColor
                                            else -> palette.onAccent
                                        },
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
