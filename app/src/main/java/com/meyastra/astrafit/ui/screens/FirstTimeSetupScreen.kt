package com.meyastra.astrafit.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.models.CustomCategoryTile
import com.meyastra.astrafit.ui.components.PersonalizeCategoryGrid
import com.meyastra.astrafit.ui.components.StaggeredSection
import com.meyastra.astrafit.ui.components.ThemePresetGalleryGrid
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.theme.AstraThemePreset
import com.meyastra.astrafit.ui.theme.LocalAstraPalette

/**
 * First-time onboarding selector shown on initial launch:
 * - Step 0: Focus & Activities squircle grid (modeled on clean Stoic editorial layout) with
 *   bottom-left Personalize pill and bottom-right circular Next arrow.
 * - Step 1: 8-Theme visual gallery with live instant app-wide color morphing.
 */
@Composable
fun FirstTimeSetupScreen(
    selectedTheme: AstraThemePreset,
    categoryTiles: List<CustomCategoryTile>,
    selectedCategoryIds: Set<String>,
    isCategoryEditMode: Boolean,
    onSelectTheme: (AstraThemePreset) -> Unit,
    onToggleCategory: (String) -> Unit,
    onToggleCategoryEditMode: () -> Unit,
    onAddCustomCategory: (String, String) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onFinishSetup: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val reducedMotion = rememberReducedMotion()
    var step by remember { mutableIntStateOf(0) } // 0 = Focus Grid, 1 = 8-Theme Picker
    var introVisible by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        introVisible = true
    }

    BackHandler(enabled = step > 0) {
        step = 0
    }

    val headerScale by animateFloatAsState(
        targetValue = if (introVisible) 1f else 0.94f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = 0.8f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "onboardingIntroScale"
    )

    Scaffold(
        containerColor = palette.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .graphicsLayer {
                    scaleX = headerScale
                    scaleY = headerScale
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
            ) {
                // Top step indicator & Skip control
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.card
                        ) {
                            Text(
                                text = "STEP ${step + 1} OF 2",
                                color = palette.secondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        // Dual progress dots
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(2) { idx ->
                                Box(
                                    modifier = Modifier
                                        .width(if (idx == step) 20.dp else 7.dp)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (idx == step) palette.accent
                                            else palette.secondary.copy(alpha = 0.25f)
                                        )
                                )
                            }
                        }
                    }

                    TextButton(
                        onClick = onFinishSetup,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = "Skip",
                            color = palette.secondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Animated directional step content
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(snap()) togetherWith fadeOut(snap())
                        } else {
                            val forward = targetState > initialState
                            val enterOffset = { fullWidth: Int ->
                                if (forward) (fullWidth * 0.16f).toInt() else -(fullWidth * 0.16f).toInt()
                            }
                            val exitOffset = { fullWidth: Int ->
                                if (forward) -(fullWidth * 0.10f).toInt() else (fullWidth * 0.10f).toInt()
                            }
                            (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(300, easing = FastOutSlowInEasing), enterOffset) +
                                scaleIn(tween(300, easing = FastOutSlowInEasing), initialScale = 0.97f))
                                .togetherWith(
                                    fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                                        slideOutHorizontally(tween(240, easing = FastOutSlowInEasing), exitOffset) +
                                        scaleOut(tween(240, easing = FastOutSlowInEasing), targetScale = 0.98f)
                                )
                        }
                    },
                    label = "onboardingStepTransition",
                    modifier = Modifier.weight(1f)
                ) { currentStep ->
                    if (currentStep == 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp)
                                .testTag("onboarding_focus_step")
                        ) {
                            StaggeredSection(delayMillis = 0) {
                                Column {
                                    Text(
                                        text = "Set your training focus",
                                        color = palette.text,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Pick the sports and habits you train to tailor your AI Coach. (${selectedCategoryIds.size} selected)",
                                        color = palette.secondary,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            PersonalizeCategoryGrid(
                                tiles = categoryTiles,
                                selectedIds = selectedCategoryIds,
                                isEditMode = isCategoryEditMode,
                                isDark = palette.isDark,
                                onToggleTile = onToggleCategory,
                                onToggleEditMode = onToggleCategoryEditMode,
                                onAddCustomTile = onAddCustomCategory,
                                onRemoveTile = onRemoveCategory,
                                onContinueAction = null,
                                showBottomControls = false
                            )

                            Spacer(modifier = Modifier.height(104.dp))
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp)
                                .testTag("onboarding_theme_step")
                        ) {
                            StaggeredSection(delayMillis = 0) {
                                Column {
                                    Text(
                                        text = "Choose your theme",
                                        color = palette.text,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "8 clean light & dark themes. Tap any card to preview live.",
                                        color = palette.secondary,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            ThemePresetGalleryGrid(
                                selectedPreset = selectedTheme,
                                onSelectPreset = onSelectTheme
                            )

                            Spacer(modifier = Modifier.height(104.dp))
                        }
                    }
                }
            }

            // Floating bottom bar with subtle gradient fade (matches reference photo!)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                palette.background.copy(alpha = 0.92f),
                                palette.background
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                if (step == 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .align(Alignment.Center),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onToggleCategoryEditMode,
                            shape = RoundedCornerShape(50),
                            color = if (isCategoryEditMode) palette.accent else palette.card,
                            shadowElevation = 4.dp,
                            modifier = Modifier.testTag("onboarding_personalize_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Personalize cards",
                                    tint = if (isCategoryEditMode) palette.onAccent else palette.text,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isCategoryEditMode) "Done" else "Personalize",
                                    color = if (isCategoryEditMode) palette.onAccent else palette.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Surface(
                            onClick = { step = 1 },
                            shape = CircleShape,
                            color = palette.selectedTileBg,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("onboarding_next_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = "Continue to theme picker",
                                    tint = palette.selectedTileIcon,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .align(Alignment.Center),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { step = 0 },
                            shape = RoundedCornerShape(50),
                            color = palette.card,
                            shadowElevation = 3.dp,
                            modifier = Modifier.testTag("onboarding_back_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Back",
                                    tint = palette.text,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Back",
                                    color = palette.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Button(
                            onClick = onFinishSetup,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("onboarding_finish_button")
                        ) {
                            Text(
                                text = "Start AstraFit",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
