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
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Pool
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.meyastra.astrafit.data.models.CustomCategoryTile
import com.meyastra.astrafit.ui.theme.LocalAstraPalette

fun iconForCategoryKey(key: String): ImageVector {
    return when (key.lowercase()) {
        "running" -> Icons.Outlined.DirectionsRun
        "walking" -> Icons.Outlined.DirectionsWalk
        "cycling" -> Icons.Outlined.DirectionsBike
        "fitness", "gym" -> Icons.Outlined.FitnessCenter
        "sprint", "speed" -> Icons.Outlined.Speed
        "trail", "nature" -> Icons.Outlined.Terrain
        "hiit", "cardio" -> Icons.Outlined.Bolt
        "mobility", "spirituality" -> Icons.Outlined.SelfImprovement
        "recovery", "rest" -> Icons.Outlined.Bedtime
        "swim", "swimming" -> Icons.Outlined.Pool
        "heart", "self_care", "health" -> Icons.Outlined.FavoriteBorder
        else -> Icons.Outlined.StarOutline
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingFocusEditSheet(
    tiles: List<CustomCategoryTile>,
    selectedIds: Set<String>,
    isEditMode: Boolean,
    isDark: Boolean,
    onToggleTile: (String) -> Unit,
    onToggleEditMode: () -> Unit,
    onAddCustomTile: (String, String) -> Unit,
    onRemoveTile: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Training Focus",
                color = palette.text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select the sports and training habits that guide your dashboard and AI Coach.",
                color = palette.secondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(18.dp))

            PersonalizeCategoryGrid(
                tiles = tiles,
                selectedIds = selectedIds,
                isEditMode = isEditMode,
                isDark = isDark,
                onToggleTile = onToggleTile,
                onToggleEditMode = onToggleEditMode,
                onAddCustomTile = onAddCustomTile,
                onRemoveTile = onRemoveTile,
                onContinueAction = onDismiss,
                showBottomControls = true
            )
        }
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
    showBottomControls: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = LocalAstraPalette.current
    val reducedMotion = rememberReducedMotion()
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

    val allItemsCount = tiles.size + 1
    val rows = (allItemsCount + 2) / 3

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = if (reducedMotion) snap() else spring(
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
                                    reducedMotion = reducedMotion,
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

        if (showBottomControls) {
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onToggleEditMode,
                    shape = RoundedCornerShape(50),
                    color = if (isEditMode) palette.accent else palette.card,
                    shadowElevation = 2.dp,
                    modifier = Modifier.testTag("personalize_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Personalize",
                            tint = if (isEditMode) palette.onAccent else palette.text,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEditMode) "Done" else "Personalize",
                            color = if (isEditMode) palette.onAccent else palette.text,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }

                if (onContinueAction != null) {
                    Surface(
                        onClick = onContinueAction,
                        shape = CircleShape,
                        color = palette.accent,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("category_continue_fab")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Start with selected categories",
                                tint = palette.onAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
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
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalAstraPalette.current
    val targetBg = if (isSelected) palette.selectedTileBg else palette.card
    val targetContent = if (isSelected) palette.selectedTileIcon else palette.text
    val targetLabelColor = if (isSelected) palette.selectedTileLabel else palette.secondary

    val colorSpec = if (reducedMotion) snap<Color>() else tween(200)
    val bgColor by animateColorAsState(targetValue = targetBg, animationSpec = colorSpec, label = "tileBg")
    val contentColor by animateColorAsState(targetValue = targetContent, animationSpec = colorSpec, label = "tileContent")
    val labelColor by animateColorAsState(targetValue = targetLabelColor, animationSpec = colorSpec, label = "tileLabel")

    val tileScale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 0.99f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tileScale"
    )

    val wiggleTransition = rememberInfiniteTransition(label = "editWiggle")
    val wiggleAngle by wiggleTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 160, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wiggleAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.96f)
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
                rotationZ = if (isEditMode && !reducedMotion) wiggleAngle else 0f
            }
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = bgColor,
            shadowElevation = if (isSelected) 3.dp else 0.dp,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(26.dp))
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
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = tile.title,
                    color = labelColor,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        AnimatedVisibility(
            visible = isEditMode,
            enter = if (reducedMotion) fadeIn(snap()) else scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(150)),
            exit = if (reducedMotion) fadeOut(snap()) else scaleOut(tween(120)) + fadeOut(tween(120)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 4.dp, y = (-4).dp)
        ) {
            Surface(
                onClick = onDelete,
                shape = CircleShape,
                color = if (isDark) Color(0xFF2D332A) else Color(0xFFE5E8E2),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(26.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                    .testTag("remove_tile_${tile.id.lowercase()}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Remove ${tile.title}",
                        tint = if (isDark) Color.White else Color(0xFF121411),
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
    val strokeColor = if (isDark) Color(0xFF3A4136) else Color(0xFFD0D5CC)
    val plusColor = if (isDark) Color.White else Color(0xFF121411)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.96f)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("add_custom_category_tile"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(
                width = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
            )
            drawRoundRect(
                color = strokeColor,
                cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx()),
                style = stroke
            )
        }

        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = "Add Custom Activity or Focus Card",
            tint = plusColor,
            modifier = Modifier.size(26.dp)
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
        "running" to "Running",
        "cycling" to "Cycling",
        "fitness" to "Strength",
        "sprint" to "Speed",
        "trail" to "Trail",
        "hiit" to "HIIT",
        "mobility" to "Mobility",
        "recovery" to "Recovery",
        "swim" to "Swim",
        "heart" to "Cardio"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Create Training Pillar",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Add a custom sport or athletic focus tile.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Card Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_category_name_input")
                )

                Text(
                    text = "Icon",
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
                                selectedContainerColor = LocalAstraPalette.current.accent,
                                selectedLabelColor = LocalAstraPalette.current.onAccent,
                                selectedLeadingIconColor = LocalAstraPalette.current.onAccent
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            val palette = LocalAstraPalette.current
            Button(
                onClick = {
                    val clean = titleInput.trim()
                    if (clean.isNotBlank()) {
                        onConfirm(clean, selectedIconKey)
                    }
                },
                enabled = titleInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent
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
