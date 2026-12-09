package com.meyastra.astrafit.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.meyastra.astrafit.data.database.GymRoutineTemplateEntity
import com.meyastra.astrafit.data.models.GymExerciseSet
import com.meyastra.astrafit.data.models.GymExerciseSetCodec
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import java.util.Locale

private val RoutineCategoryOptions = listOf("Custom", "Push", "Pull", "Legs", "Full Body")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GymTemplateManagerCard(
    templates: List<GymRoutineTemplateEntity>,
    currentDraftSets: List<GymExerciseSet>,
    currentSessionTitle: String,
    currentDurationMinutes: Long,
    onSaveTemplate: (name: String, categoryTag: String, durationMinutes: Long) -> Unit,
    onLoadTemplate: (template: GymRoutineTemplateEntity, replaceDraft: Boolean) -> Unit,
    onDeleteTemplate: (templateId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER
    val reducedMotion = rememberReducedMotion()

    var showSaveComposer by rememberSaveable { mutableStateOf(false) }
    var templateNameInput by rememberSaveable { mutableStateOf("") }
    var selectedSaveCategory by rememberSaveable { mutableStateOf("Custom") }
    var activeFilter by rememberSaveable { mutableStateOf("All") }

    val filteredTemplates = remember(templates, activeFilter) {
        when (activeFilter) {
            "All" -> templates
            "Custom" -> templates.filter { !it.isStarterPreset || it.categoryTag.equals("Custom", ignoreCase = true) }
            else -> templates.filter { it.categoryTag.equals(activeFilter, ignoreCase = true) }
        }
    }

    val draftTotalSets = remember(currentDraftSets) { currentDraftSets.sumOf { it.sets } }
    val draftTotalVolume = remember(currentDraftSets) {
        currentDraftSets.sumOf { it.sets * it.reps * it.weightKg }
    }

    AstraGlassCard(
        cornerRadius = 28.dp,
        accentTint = palette.accent,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = if (reducedMotion) snap() else spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("gym_template_manager_card")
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
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FitnessCenter,
                            contentDescription = strings.gymTemplatesTitle,
                            tint = palette.accentText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = strings.gymTemplatesTitle,
                            color = palette.text,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.gymTemplatesSub,
                            color = palette.secondary,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = {
                        if (!showSaveComposer) {
                            templateNameInput = currentSessionTitle
                                .takeIf { it.isNotBlank() && it != "Strength Session" }
                                ?: "My Custom Routine"
                        }
                        showSaveComposer = !showSaveComposer
                    },
                    shape = RoundedCornerShape(50),
                    color = if (showSaveComposer) palette.surfaceVariant else palette.accent.copy(alpha = 0.16f),
                    modifier = Modifier.testTag("gym_open_save_template_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (showSaveComposer) Icons.Outlined.Close else Icons.Outlined.BookmarkAdd,
                            contentDescription = strings.gymSavePresetBtn,
                            tint = if (showSaveComposer) palette.text else palette.accentText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (showSaveComposer) {
                                if (isKhmer) "បិទ" else "Close"
                            } else {
                                strings.gymSavePresetBtn
                            },
                            color = if (showSaveComposer) palette.text else palette.accentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Expandable Save Current Routine Composer
            AnimatedVisibility(
                visible = showSaveComposer,
                enter = if (reducedMotion) fadeIn(snap()) else (fadeIn() + expandVertically()),
                exit = if (reducedMotion) fadeOut(snap()) else (fadeOut() + shrinkVertically())
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceVariant.copy(alpha = if (palette.isDark) 0.72f else 0.82f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .border(
                            width = 1.dp,
                            color = palette.accent.copy(alpha = 0.30f),
                            shape = RoundedCornerShape(22.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isKhmer) "រក្សាទុកកម្មវិធីហាត់បច្ចុប្បន្នជាគំរូ" else "Save Active Routine as Template",
                            color = palette.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = templateNameInput,
                            onValueChange = { if (it.length <= 40) templateNameInput = it },
                            label = {
                                Text(if (isKhmer) "ឈ្មោះគំរូហាត់ (ឧ. Upper Power)" else "Template name (e.g. Upper Body Power)")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gym_template_name_input")
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RoutineCategoryOptions.forEach { cat ->
                                val selected = selectedSaveCategory == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedSaveCategory = cat },
                                    label = { Text(cat, fontSize = 11.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = palette.onAccent
                                    ),
                                    modifier = Modifier.testTag(
                                        "gym_template_cat_${cat.lowercase().replace(" ", "_")}"
                                    )
                                )
                            }
                        }

                        Text(
                            text = if (currentDraftSets.isEmpty()) {
                                if (isKhmer) {
                                    "សូមបន្ថែមលំហាត់យ៉ាងតិច ១ ក្នុងតារាងខាងក្រោមជាមុនសិន។"
                                } else {
                                    "Add at least 1 exercise set in the Gym Logger below before saving."
                                }
                            } else {
                                String.format(
                                    Locale.US,
                                    "%d exercises · %d sets · %,.0f kg · ~%d min",
                                    currentDraftSets.size,
                                    draftTotalSets,
                                    draftTotalVolume,
                                    currentDurationMinutes
                                )
                            },
                            color = if (currentDraftSets.isEmpty()) palette.accentText else palette.secondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Button(
                            onClick = {
                                onSaveTemplate(
                                    templateNameInput,
                                    selectedSaveCategory,
                                    currentDurationMinutes
                                )
                                if (currentDraftSets.isNotEmpty()) {
                                    showSaveComposer = false
                                }
                            },
                            enabled = currentDraftSets.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("gym_confirm_save_template_button")
                        ) {
                            Text(
                                text = strings.gymSavePresetBtn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Custom", "Push", "Pull", "Legs").forEach { filter ->
                    val isSelected = activeFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { activeFilter = filter },
                        label = {
                            Text(
                                text = filter,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accent,
                            selectedLabelColor = palette.onAccent
                        ),
                        modifier = Modifier.testTag("gym_template_filter_${filter.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredTemplates.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isKhmer) {
                            "មិនទាន់មានគំរូហាត់ក្នុងប្រភេទនេះទេ។ ចុច 'Save Preset' ដើម្បីរក្សាទុកកម្មវិធីផ្ទាល់ខ្លួន!"
                        } else {
                            "No routines in this category yet. Build a set list below and tap Save Preset!"
                        },
                        color = palette.secondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredTemplates.forEach { template ->
                        val exercises = remember(template.exercisesJson) {
                            GymExerciseSetCodec.decode(template.exercisesJson)
                        }
                        val totalSets = remember(exercises) { exercises.sumOf { it.sets } }
                        val totalVolumeKg = remember(exercises) {
                            exercises.sumOf { it.sets * it.reps * it.weightKg }
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = palette.surfaceVariant.copy(alpha = if (palette.isDark) 0.58f else 0.72f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = if (!template.isStarterPreset) {
                                        palette.accent.copy(alpha = 0.35f)
                                    } else {
                                        palette.secondary.copy(alpha = 0.22f)
                                    },
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .testTag("gym_template_card_${template.id}")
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = template.name,
                                                color = palette.text,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (!template.isStarterPreset) {
                                                    palette.accent.copy(alpha = 0.18f)
                                                } else {
                                                    palette.card.copy(alpha = 0.7f)
                                                }
                                            ) {
                                                Text(
                                                    text = if (!template.isStarterPreset) "CUSTOM" else template.categoryTag.uppercase(),
                                                    color = if (!template.isStarterPreset) palette.accentText else palette.secondary,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = String.format(
                                                Locale.US,
                                                "%d exercises · %d sets · ~%d min · %,.0f kg",
                                                exercises.size,
                                                totalSets,
                                                template.estimatedDurationMinutes,
                                                totalVolumeKg
                                            ),
                                            color = palette.secondary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDeleteTemplate(template.id) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("gym_delete_template_${template.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Delete ${template.name}",
                                            tint = palette.secondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                if (exercises.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        exercises.take(3).forEach { ex ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = palette.card.copy(alpha = if (palette.isDark) 0.55f else 0.78f)
                                            ) {
                                                Text(
                                                    text = ex.formatLine(),
                                                    color = palette.text,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        if (exercises.size > 3) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = palette.card.copy(alpha = 0.5f)
                                            ) {
                                                Text(
                                                    text = "+${exercises.size - 3} more",
                                                    color = palette.secondary,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onLoadTemplate(template, true) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = palette.onAccent
                                        ),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("gym_load_template_${template.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.gymLoadRoutineBtn,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { onLoadTemplate(template, false) },
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("gym_append_template_${template.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = "Append routine",
                                            tint = palette.text,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (isKhmer) "បន្ថែម" else "Append",
                                            color = palette.text,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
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
}
