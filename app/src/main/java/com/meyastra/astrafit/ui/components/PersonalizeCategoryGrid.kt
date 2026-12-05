package com.meyastra.astrafit.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.models.CustomCategoryTile
import com.meyastra.astrafit.ui.theme.AstraLime

fun iconForCategoryKey(key: String): ImageVector {
    return when (key.lowercase()) {
        "running" -> Icons.Default.DirectionsRun
        "walking" -> Icons.Default.DirectionsWalk
        "cycling" -> Icons.Default.DirectionsBike
        "fitness", "gym" -> Icons.Default.FitnessCenter
        "work" -> Icons.Default.Work
        "self_care" -> Icons.Default.Favorite
        "people", "family" -> Icons.Default.Groups
        "hobbies" -> Icons.Default.Palette
        "chores" -> Icons.Default.Home
        "learning" -> Icons.Default.MenuBook
        "fun" -> Icons.Default.Celebration
        "rest" -> Icons.Default.Bedtime
        "nature" -> Icons.Default.Eco
        "health" -> Icons.Default.LocalHospital
        "productivity" -> Icons.Default.Assignment
        "finances" -> Icons.Default.Payments
        "spirituality" -> Icons.Default.SelfImprovement
        else -> Icons.Default.Star
    }
}

@Composable
fun PersonalizeCategoryGrid(
    tiles: List<CustomCategoryTile>,
    selectedIds: Set<String>,
    isEditMode: Boolean,
    isDark: Boolean,
    onToggleTile: (String) -> Unit,
    onToggleEditMode: () -> Unit,
    onAddCustomTile: (String, String) -> Unit,
    onRemoveTile: (String) -> Unit,
    onContinueAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddCustomCategoryDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, iconKey ->
                onAddCustomTile(name, iconKey)
                showAddDialog = false
            }
        )
    }

    val allItemsCount = tiles.size + 1 // +1 for the dashed "+" tile
    val rows = (allItemsCount + 2) / 3

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (rowIndex in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (colIndex in 0 until 3) {
                    val itemIndex = rowIndex * 3 + colIndex
                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            itemIndex < tiles.size -> {
                                val tile = tiles[itemIndex]
                                val isSelected = tile.id in selectedIds
                                SelectableSquircleTile(
                                    tile = tile,
                                    isSelected = isSelected,
                                    isEditMode = isEditMode,
                                    isDark = isDark,
                                    onClick = { onToggleTile(tile.id) },
                                    onDelete = { onRemoveTile(tile.id) }
                                )
                            }
                            itemIndex == tiles.size -> {
                                DashedAddTile(
                                    isDark = isDark,
                                    onClick = { showAddDialog = true }
                                )
                            }
                            else -> {
                                Spacer(modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom Personalize pill bar & circular ">" action button matching the Stoic reference UI
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onToggleEditMode,
                shape = RoundedCornerShape(50),
                color = if (isEditMode) {
                    if (isDark) AstraLime else Color(0xFF141414)
                } else {
                    if (isDark) Color(0xFF1E221C) else Color.White
                },
                shadowElevation = 2.dp,
                modifier = Modifier.testTag("personalize_toggle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Personalize",
                        tint = if (isEditMode) {
                            if (isDark) Color.Black else Color.White
                        } else {
                            if (isDark) Color.White else Color(0xFF141414)
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEditMode) "Done Personalizing" else "Personalize",
                        color = if (isEditMode) {
                            if (isDark) Color.Black else Color.White
                        } else {
                            if (isDark) Color.White else Color(0xFF141414)
                        },
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            if (onContinueAction != null) {
                Surface(
                    onClick = onContinueAction,
                    shape = CircleShape,
                    color = if (isDark) AstraLime else Color(0xFF141414),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("category_continue_fab")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Start with selected categories",
                            tint = if (isDark) Color.Black else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableSquircleTile(
    tile: CustomCategoryTile,
    isSelected: Boolean,
    isEditMode: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    // High-contrast monochrome Stoic aesthetic:
    // Light mode: Selected = Pure Dark Charcoal (#141414) with White text/icon; Unselected = Pure White (#FFFFFF) with grey/black text.
    // Dark mode: Selected = Pure Crisp White (#FFFFFF) with Black text/icon; Unselected = Soft Charcoal (#1C201A) with muted light text.
    val targetBg = when {
        isSelected && !isDark -> Color(0xFF141414)
        isSelected && isDark -> Color(0xFFFFFFFF)
        !isSelected && !isDark -> Color(0xFFFFFFFF)
        else -> Color(0xFF1C201A)
    }

    val targetContent = when {
        isSelected && !isDark -> Color.White
        isSelected && isDark -> Color(0xFF121411)
        !isSelected && !isDark -> Color(0xFF2B2E29)
        else -> Color(0xFFD5DBD0)
    }

    val targetLabelColor = when {
        isSelected && !isDark -> Color.White
        isSelected && isDark -> Color(0xFF121411)
        !isSelected && !isDark -> Color(0xFF757A71)
        else -> Color(0xFF9BA294)
    }

    val bgColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(durationMillis = 200),
        label = "tileBg"
    )
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = tween(durationMillis = 200),
        label = "tileContent"
    )
    val labelColor by animateColorAsState(
        targetValue = targetLabelColor,
        animationSpec = tween(durationMillis = 200),
        label = "tileLabel"
    )
    val tileScale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 0.99f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tileScale"
    )

    val wiggleTransition = rememberInfiniteTransition(label = "editWiggle")
    val wiggleAngle by wiggleTransition.animateFloat(
        initialValue = -1.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wiggleAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
                rotationZ = if (isEditMode) wiggleAngle else 0f
            }
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = bgColor,
            shadowElevation = if (isSelected) 5.dp else 1.dp,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onClick)
                .testTag("category_tile_${tile.id.lowercase().replace(" ", "_")}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = iconForCategoryKey(tile.iconKey),
                    contentDescription = tile.title,
                    tint = contentColor,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = tile.title,
                    color = labelColor,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        AnimatedVisibility(
            visible = isEditMode,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(150)),
            exit = scaleOut(tween(120)) + fadeOut(tween(120)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 4.dp, y = (-4).dp)
        ) {
            Surface(
                onClick = onDelete,
                shape = CircleShape,
                color = if (isDark) Color(0xFF2D332A) else Color(0xFFE5E8E2),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(26.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                    .testTag("remove_tile_${tile.id.lowercase()}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove ${tile.title}",
                        tint = if (isDark) Color.White else Color(0xFF141414),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DashedAddTile(
    isDark: Boolean,
    onClick: () -> Unit
) {
    val strokeColor = if (isDark) Color(0xFF3E453B) else Color(0xFFD0D5CC)
    val plusColor = if (isDark) Color.White else Color(0xFF141414)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("add_custom_category_tile"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(
                width = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
            )
            drawRoundRect(
                color = strokeColor,
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                style = stroke
            )
        }

        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add Custom Activity or Focus Card",
            tint = plusColor,
            modifier = Modifier.size(28.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCustomCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf("fitness") }

    val iconOptions = listOf(
        "fitness" to "Fitness",
        "running" to "Running",
        "nature" to "Nature",
        "self_care" to "Self-care",
        "health" to "Health",
        "learning" to "Learning",
        "work" to "Work",
        "rest" to "Rest",
        "fun" to "Fun",
        "spirituality" to "Mind"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create Custom Card",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Add a personalized activity, workout type, or daily focus tile to your grid.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Card Name (e.g., Trail Run, Boxing, Yoga)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_category_name_input")
                )

                Text(
                    text = "Choose Icon:",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    iconOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedIconKey == key,
                            onClick = { selectedIconKey = key },
                            leadingIcon = {
                                Icon(
                                    imageVector = iconForCategoryKey(key),
                                    contentDescription = label,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AstraLime.copy(alpha = 0.25f)
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = titleInput.trim()
                    if (clean.isNotBlank()) {
                        onConfirm(clean, selectedIconKey)
                    }
                },
                enabled = titleInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AstraLime,
                    contentColor = Color.Black
                ),
                modifier = Modifier.testTag("confirm_add_custom_category_button")
            ) {
                Text("Add Card", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
