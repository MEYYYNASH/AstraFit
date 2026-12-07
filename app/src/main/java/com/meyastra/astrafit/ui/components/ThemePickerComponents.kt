package com.meyastra.astrafit.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.AstraMascotSticker
import com.meyastra.astrafit.ui.theme.AstraPalette
import com.meyastra.astrafit.ui.theme.AstraThemePreset
import com.meyastra.astrafit.ui.theme.CustomAstraThemeConfig
import com.meyastra.astrafit.ui.theme.LocalAstraPalette

private val CustomAccentSwatches = listOf(
    0xFFC6F24EL to "Electric Lime",
    0xFF22A06BL to "Panda Mint",
    0xFFEA7C24L to "Shiba Gold",
    0xFFFF6D28L to "Fox Ember",
    0xFFFF6B57L to "Calico Coral",
    0xFFD96BC6L to "Bunny Rose",
    0xFF2563EBL to "Velocity Blue",
    0xFF10B981L to "Khmer Emerald",
    0xFFFACC15L to "Angkor Gold",
    0xFFF97316L to "Track Orange",
    0xFFFF3B5CL to "Nitro Crimson",
    0xFFEC4899L to "Laser Pink",
    0xFFA78BFAL to "Ultraviolet",
    0xFF38E8D0L to "Aqua Cyan",
    0xFF0284C7L to "Penguin Ice",
    0xFFE2E8F0L to "Titanium Mono"
)

private enum class ThemeFilterTab {
    ALL,
    CUTE_NATURE,
    LIGHT,
    DARK
}

/**
 * Interactive 2-column gallery of all 27 curated AstraFit themes (including Panda, Shiba Dog,
 * Swift Fox, Calico Cat, Cloud Bunny, Polar Penguin, Lucky Frog) + Custom Studio card.
 */
@Composable
fun ThemePresetGalleryGrid(
    selectedPreset: AstraThemePreset,
    customConfig: CustomAstraThemeConfig = CustomAstraThemeConfig(),
    initiallyExpanded: Boolean = false,
    onSelectPreset: (AstraThemePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER

    var isExpanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    var activeFilter by rememberSaveable { mutableStateOf(ThemeFilterTab.ALL) }

    val allEntries = AstraThemePreset.entries
    val filteredEntries = remember(activeFilter, customConfig.isDark) {
        when (activeFilter) {
            ThemeFilterTab.ALL -> allEntries
            ThemeFilterTab.CUTE_NATURE -> allEntries.filter { it.isCuteNatureTheme }
            ThemeFilterTab.LIGHT -> allEntries.filter { preset ->
                if (preset == AstraThemePreset.CUSTOM_STUDIO) !customConfig.isDark else !preset.isDark
            }
            ThemeFilterTab.DARK -> allEntries.filter { preset ->
                if (preset == AstraThemePreset.CUSTOM_STUDIO) customConfig.isDark else preset.isDark
            }
        }
    }

    // In compact mode, show 4 featured presets (keeping selected + Panda, Shiba Dog, Swift Fox & Cat front and center)
    val visiblePresets = remember(isExpanded, filteredEntries, selectedPreset) {
        if (isExpanded) {
            filteredEntries
        } else {
            val defaultFeatured = listOf(
                selectedPreset,
                AstraThemePreset.PANDA_BAMBOO,
                AstraThemePreset.SHIBA_SUNSET,
                AstraThemePreset.SWIFT_FOX_EMBER,
                AstraThemePreset.CALICO_CAT,
                AstraThemePreset.CLOUD_BUNNY_PASTEL,
                AstraThemePreset.LIME_STUDIO,
                AstraThemePreset.CUSTOM_STUDIO
            ).distinct().take(4)
            defaultFeatured
        }
    }

    val rows = visiblePresets.chunked(2)
    val hiddenCount = (allEntries.size - visiblePresets.size).coerceAtLeast(0)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header bar: Filter chips (when expanded) + Show/Hide Themes button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isExpanded) {
                    if (isKhmer) "បង្ហាញទាំង ${visiblePresets.size} Theme" else "Showing ${visiblePresets.size} themes"
                } else {
                    if (isKhmer) "បង្ហាញ ៤ Theme ពេញនិយម (លាក់ $hiddenCount)" else "Showing 4 featured ($hiddenCount hidden)"
                },
                color = palette.secondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = palette.surfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { isExpanded = !isExpanded }
                    .testTag("toggle_theme_gallery_expand")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = palette.accentText,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isExpanded) {
                            if (isKhmer) "លាក់ Theme បន្ថែម" else "Hide Themes"
                        } else {
                            if (isKhmer) "បង្ហាញទាំងអស់ (${allEntries.size})" else "Show All (${allEntries.size})"
                        },
                        color = palette.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Category Filter Tabs when expanded (All / Cute & Nature / Light / Dark)
        AnimatedVisibility(visible = isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeFilter == ThemeFilterTab.ALL,
                    onClick = { activeFilter = ThemeFilterTab.ALL },
                    label = {
                        Text(
                            text = if (isKhmer) "ទាំងអស់ (${allEntries.size})" else "All (${allEntries.size})",
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = palette.onAccent
                    ),
                    modifier = Modifier.testTag("theme_filter_all")
                )
                FilterChip(
                    selected = activeFilter == ThemeFilterTab.CUTE_NATURE,
                    onClick = { activeFilter = ThemeFilterTab.CUTE_NATURE },
                    label = {
                        Text(
                            text = if (isKhmer) "Panda · ឆ្កែ · កញ្ជ្រោង" else "Panda, Dog & Fox",
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = palette.onAccent
                    ),
                    modifier = Modifier.testTag("theme_filter_cute_nature")
                )
                FilterChip(
                    selected = activeFilter == ThemeFilterTab.LIGHT,
                    onClick = { activeFilter = ThemeFilterTab.LIGHT },
                    label = {
                        Text(
                            text = if (isKhmer) "ផ្ទៃភ្លឺ (Light)" else "Light",
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = palette.onAccent
                    ),
                    modifier = Modifier.testTag("theme_filter_light")
                )
                FilterChip(
                    selected = activeFilter == ThemeFilterTab.DARK,
                    onClick = { activeFilter = ThemeFilterTab.DARK },
                    label = {
                        Text(
                            text = if (isKhmer) "ផ្ទៃងងឹត (Dark)" else "Dark",
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = palette.onAccent
                    ),
                    modifier = Modifier.testTag("theme_filter_dark")
                )
            }
        }

        rows.forEach { rowPresets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowPresets.forEach { preset ->
                    val effectivePreview = if (preset == AstraThemePreset.CUSTOM_STUDIO) {
                        customConfig.toPalette()
                    } else {
                        preset.palette
                    }
                    val effectiveTitle = if (preset == AstraThemePreset.CUSTOM_STUDIO) {
                        customConfig.name.ifBlank { preset.displayName }
                    } else {
                        preset.displayName
                    }
                    ThemePreviewCard(
                        preset = preset,
                        previewPalette = effectivePreview,
                        titleOverride = effectiveTitle,
                        isSelected = preset == selectedPreset,
                        onClick = { onSelectPreset(preset) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowPresets.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Bottom Expand/Collapse button for quick reach after scrolling
        OutlinedButton(
            onClick = { isExpanded = !isExpanded },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("theme_gallery_bottom_toggle")
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = palette.text,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isExpanded) {
                    if (isKhmer) "បង្រួមបញ្ជី Theme (បង្ហាញតែ ៤)" else "Collapse Theme List (Show 4)"
                } else {
                    if (isKhmer) "បង្ហាញ Theme ទាំង ${allEntries.size} (+$hiddenCount ទៀត)" else "Show All ${allEntries.size} Themes (+$hiddenCount more)"
                },
                color = palette.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomThemeStudioBuilder(
    customConfig: CustomAstraThemeConfig,
    isCustomSelected: Boolean,
    onApplyCustomTheme: (CustomAstraThemeConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER

    var isBuilderExpanded by rememberSaveable(isCustomSelected) { mutableStateOf(isCustomSelected) }
    var themeName by remember(customConfig.name) { mutableStateOf(customConfig.name) }
    var accentHex by remember(customConfig.accentHex) { mutableLongStateOf(customConfig.accentHex) }
    var isDark by remember(customConfig.isDark) { mutableStateOf(customConfig.isDark) }
    var isOled by remember(customConfig.isPureOled) { mutableStateOf(customConfig.isPureOled) }
    var tintedGlass by remember(customConfig.tintedGlass) { mutableStateOf(customConfig.tintedGlass) }
    var customHexInput by remember(customConfig.accentHex) {
        mutableStateOf(String.format("#%06X", (customConfig.accentHex and 0xFFFFFF)))
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.surfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .testTag("custom_theme_builder_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isBuilderExpanded = !isBuilderExpanded }
                    .testTag("toggle_custom_theme_builder"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = palette.accentText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.profileCustomThemeBuilderTitle,
                            color = palette.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.profileCustomThemeBuilderSub,
                            color = palette.secondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isCustomSelected) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.accent
                        ) {
                            Text(
                                text = "ACTIVE",
                                color = palette.onAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.card
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBuilderExpanded) {
                                    if (isKhmer) "លាក់" else "Hide"
                                } else {
                                    if (isKhmer) "បើកកែ" else "Customize"
                                },
                                color = palette.text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = if (isBuilderExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isBuilderExpanded) {
                val draftConfig = CustomAstraThemeConfig(
                    name = themeName.trim().ifBlank { "My Astra Studio" },
                    accentHex = accentHex,
                    isDark = isDark,
                    isPureOled = isOled,
                    tintedGlass = tintedGlass
                )
                val draftPreview = draftConfig.toPalette()

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Live Liquid Glass Mini-Preview of user's custom theme
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(draftPreview.background)
                            .border(
                                1.dp,
                                draftPreview.accent.copy(alpha = 0.35f),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = draftConfig.name,
                                    color = draftPreview.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${if (isDark) if (isOled) "OLED" else "Carbon Dark" else "Light"} · ${if (tintedGlass) "Tinted Glass" else "Clean Glass"}",
                                    color = draftPreview.secondary,
                                    fontSize = 11.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = draftPreview.accent
                            ) {
                                Text(
                                    text = "LIVE PREVIEW",
                                    color = draftPreview.onAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Surface Mode: Light / Carbon Dark / True OLED Black + Tinted Glass
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !isDark,
                            onClick = {
                                isDark = false
                                isOled = false
                            },
                            label = { Text("Light Glass", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            )
                        )
                        FilterChip(
                            selected = isDark && !isOled,
                            onClick = {
                                isDark = true
                                isOled = false
                            },
                            label = { Text("Carbon Dark", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            )
                        )
                        FilterChip(
                            selected = isDark && isOled,
                            onClick = {
                                isDark = true
                                isOled = true
                            },
                            label = { Text("OLED Black", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            )
                        )
                        FilterChip(
                            selected = tintedGlass,
                            onClick = { tintedGlass = !tintedGlass },
                            label = { Text(if (tintedGlass) "Glass Tint: On" else "Glass Tint: Off", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            )
                        )
                    }

                    // 16 Curated Accent Color Swatches (including Panda Mint, Shiba Gold, Fox Ember, Bunny Rose)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CustomAccentSwatches.forEach { (hex, label) ->
                            val swatchColor = Color(hex.toInt() or (0xFF shl 24))
                            val selected = (accentHex and 0xFFFFFF) == (hex and 0xFFFFFF)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.text else Color.Black.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        accentHex = hex
                                        customHexInput = String.format("#%06X", (hex and 0xFFFFFF))
                                    }
                                    .testTag("custom_theme_swatch_${label.lowercase().replace(" ", "_")}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = label,
                                        tint = if (swatchColor.luminance() > 0.48f) {
                                            Color(0xFF10120F)
                                        } else {
                                            Color.White
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = themeName,
                            onValueChange = { themeName = it },
                            label = { Text("Theme Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = customHexInput,
                            onValueChange = { raw ->
                                customHexInput = raw
                                val cleanHex = raw.trim().removePrefix("#")
                                if (cleanHex.length == 6) {
                                    cleanHex.toLongOrNull(16)?.let { parsed ->
                                        accentHex = 0xFF000000L or parsed
                                    }
                                }
                            },
                            label = { Text("Hex (#RRGGBB)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_theme_hex_input")
                        )
                    }

                    val applyAccentColor = Color(accentHex.toInt() or (0xFF shl 24))
                    Button(
                        onClick = { onApplyCustomTheme(draftConfig) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = applyAccentColor,
                            contentColor = if (applyAccentColor.luminance() > 0.42f) {
                                Color(0xFF10120F)
                            } else {
                                Color.White
                            }
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("apply_custom_theme_button")
                    ) {
                        Text(
                            text = strings.profileApplyCustomThemeBtn,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    preset: AstraThemePreset,
    previewPalette: AstraPalette,
    titleOverride: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val currentPalette = LocalAstraPalette.current
    val preview = previewPalette

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 0.99f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "themeCardScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) currentPalette.accent else currentPalette.secondary.copy(alpha = 0.16f),
        animationSpec = if (reducedMotion) snap() else tween(220),
        label = "themeCardBorder"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = currentPalette.card,
        shadowElevation = if (isSelected) 4.dp else 0.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .testTag("theme_preset_${preset.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Miniature live app preview canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(preview.background)
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Mini header bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(preview.text.copy(alpha = 0.85f))
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(preview.accent)
                        )
                    }

                    // Mini dual stat cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(preview.card)
                                .padding(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(preview.accent)
                                    .align(Alignment.BottomStart)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(preview.highlightCard)
                                .padding(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(preview.text.copy(alpha = 0.55f))
                                    .align(Alignment.BottomStart)
                            )
                        }
                    }

                    // Mini floating bottom pill nav
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(50))
                                .background(preview.capsuleBg)
                                .padding(horizontal = 3.dp, vertical = 2.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(preview.accent)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(preview.accent)
                        )
                    }
                }

                // Mini cute mascot sticker badge on themed presets (Panda, Cat, Bunny, Shiba, Fox)
                val themeStickerRes = preset.suggestedSticker?.drawableRes
                if (themeStickerRes != null) {
                    Image(
                        painter = painterResource(id = themeStickerRes),
                        contentDescription = preset.suggestedSticker?.labelEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }

                // Selected check badge
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(currentPalette.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected theme",
                            tint = currentPalette.onAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleOverride,
                        color = currentPalette.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (preset == AstraThemePreset.CUSTOM_STUDIO) {
                            "Custom · ${if (preview.isDark) "Dark" else "Light"}"
                        } else if (preview.isDark) {
                            "Dark"
                        } else {
                            "Light"
                        },
                        color = currentPalette.secondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Dual accent + surface swatch dot
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(preview.accent)
                        .border(1.5.dp, preview.background, CircleShape)
                )
            }
        }
    }
}

/**
 * Independent Cute Mascot Sticker picker (Panda, Cat, Bunny, Shiba, Fox, Minimal) so users
 * can mix & match any cute sticker with any of the 21+ themes or Custom Studio.
 */
@Composable
fun MascotStickerPickerBar(
    selectedSticker: AstraMascotSticker,
    onSelectSticker: (AstraMascotSticker) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER
    val reducedMotion = rememberReducedMotion()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mascot_sticker_picker_bar"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AstraMascotSticker.entries.forEach { sticker ->
                val isSelected = sticker == selectedSticker
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 0.96f,
                    animationSpec = if (reducedMotion) snap() else spring(
                        dampingRatio = 0.65f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "stickerScale_${sticker.id}"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) palette.accent else palette.secondary.copy(alpha = 0.2f),
                    animationSpec = if (reducedMotion) snap() else tween(200),
                    label = "stickerBorder_${sticker.id}"
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isSelected) {
                        sticker.tintAccent.copy(alpha = if (palette.isDark) 0.24f else 0.14f)
                    } else {
                        palette.surfaceVariant.copy(alpha = 0.72f)
                    },
                    modifier = Modifier
                        .width(86.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(22.dp)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onSelectSticker(sticker) }
                        .testTag("mascot_sticker_${sticker.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (sticker.drawableRes != null) {
                                Image(
                                    painter = painterResource(id = sticker.drawableRes),
                                    contentDescription = sticker.labelEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .border(
                                            1.5.dp,
                                            if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                                            CircleShape
                                        )
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(palette.card),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DoNotDisturbOn,
                                        contentDescription = "Minimal no sticker",
                                        tint = palette.secondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "Selected sticker",
                                        tint = palette.onAccent,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isKhmer) sticker.labelKm else sticker.labelEn,
                            color = palette.text,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Live companion tagline pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = palette.accentText,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isKhmer) {
                    "${selectedSticker.labelKm} · ${selectedSticker.taglineKm}"
                } else {
                    "${selectedSticker.labelEn} · ${selectedSticker.taglineEn}"
                },
                color = palette.secondary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
