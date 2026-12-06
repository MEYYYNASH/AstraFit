package com.meyastra.astrafit.ui.components

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.SystemClock
import android.provider.MediaStore
import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.data.database.FavoriteMusicTrackEntity
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.i18n.LocalAstraStrings
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import kotlinx.coroutines.delay

/**
 * Universal Android Workout Music Controller & Room-persisted Favourite Power Songs Hub.
 *
 * Architectural rationale:
 * - Uses Android's `AudioManager.dispatchMediaKeyEvent` (`KEYCODE_MEDIA_PREVIOUS`,
 *   `KEYCODE_MEDIA_PLAY_PAUSE`, `KEYCODE_MEDIA_NEXT`) to control ANY active music app
 *   (Spotify, YouTube Music, Apple Music, Samsung Music, offline MP3 players) with zero OAuth keys
 *   and zero intrusive notification-reading permissions.
 * - Uses `MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH` + music package resolution to launch
 *   or play a saved Workout Power Song directly in the athlete's installed music player.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutMusicHubCard(
    favoriteTracks: List<FavoriteMusicTrackEntity>,
    onAddFavoriteTrack: (title: String, artist: String, category: String, bpm: Int) -> Unit,
    onDeleteFavoriteTrack: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER

    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    var isMusicPlaying by remember { mutableStateOf(audioManager?.isMusicActive == true) }
    var showAddSongDialog by rememberSaveable { mutableStateOf(false) }
    var isFavoritesExpanded by rememberSaveable { mutableStateOf(true) }

    // Poll system audio manager lightly while visible so Play/Pause icon stays accurate
    LaunchedEffect(audioManager) {
        while (true) {
            isMusicPlaying = audioManager?.isMusicActive == true
            delay(900L)
        }
    }

    if (showAddSongDialog) {
        AddPowerSongDialog(
            onDismiss = { showAddSongDialog = false },
            onSave = { title, artist, category, bpm ->
                onAddFavoriteTrack(title, artist, category, bpm)
                showAddSongDialog = false
            }
        )
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = palette.card,
        modifier = modifier
            .fillMaxWidth()
            .testTag("workout_music_hub_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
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
                            .background(palette.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Headphones,
                            contentDescription = null,
                            tint = palette.accentText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.musicHubTitle,
                                color = palette.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isMusicPlaying) {
                                    Color(0xFF10B981).copy(alpha = 0.16f)
                                } else {
                                    palette.surfaceVariant
                                }
                            ) {
                                Text(
                                    text = if (isMusicPlaying) {
                                        if (isKhmer) "កំពុងចាក់" else "PLAYING"
                                    } else {
                                        if (isKhmer) "រួចរាល់" else "READY"
                                    },
                                    color = if (isMusicPlaying) Color(0xFF10B981) else palette.secondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = strings.musicHubSub,
                            color = palette.secondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Universal Media Transport Deck (Prev / Play-Pause / Next + Open Music App)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                dispatchSystemMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(palette.card)
                                .testTag("music_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SkipPrevious,
                                contentDescription = "Previous track",
                                tint = palette.text
                            )
                        }

                        IconButton(
                            onClick = {
                                dispatchSystemMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                                isMusicPlaying = !isMusicPlaying
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(palette.accent)
                                .testTag("music_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isMusicPlaying) Icons.Outlined.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "Play or pause music",
                                tint = palette.onAccent
                            )
                        }

                        IconButton(
                            onClick = {
                                dispatchSystemMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_NEXT)
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(palette.card)
                                .testTag("music_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SkipNext,
                                contentDescription = "Next track",
                                tint = palette.text
                            )
                        }
                    }

                    Button(
                        onClick = { launchInstalledMusicApp(context) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.card,
                            contentColor = palette.text
                        ),
                        modifier = Modifier.testTag("launch_external_music_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInNew,
                            contentDescription = null,
                            tint = palette.accentText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.musicLaunchApp,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Favourite Workout Power Songs Header + Add Button + Show/Hide Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isFavoritesExpanded = !isFavoritesExpanded }
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = "${strings.musicFavoriteTracksTitle} (${favoriteTracks.size})",
                        color = palette.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isFavoritesExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                OutlinedButton(
                    onClick = { showAddSongDialog = true },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("add_favorite_song_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = palette.accentText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.musicLogFavoriteBtn,
                        color = palette.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            AnimatedVisibility(visible = isFavoritesExpanded) {
                if (favoriteTracks.isEmpty()) {
                    Text(
                        text = strings.musicNoFavoritesYet,
                        color = palette.secondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        favoriteTracks.forEach { track ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = palette.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("favorite_song_item_${track.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                playSongInMusicApp(
                                                    context = context,
                                                    title = track.title,
                                                    artist = track.artist
                                                )
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(palette.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayArrow,
                                                contentDescription = "Play ${track.title}",
                                                tint = palette.onAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = track.title,
                                                color = palette.text,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${track.artist} · ${track.workoutCategory} · ${track.bpm} BPM",
                                                color = palette.secondary,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeleteFavoriteTrack(track.id) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Remove song",
                                            tint = palette.secondary,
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
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddPowerSongDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, artist: String, category: String, bpm: Int) -> Unit
) {
    val palette = LocalAstraPalette.current
    val strings = LocalAstraStrings.current
    val isKhmer = strings.language == AstraLanguage.KHMER

    var title by rememberSaveable { mutableStateOf("") }
    var artist by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Gym PR") }
    var bpmInput by rememberSaveable { mutableStateOf("140") }

    val categories = listOf("Gym PR", "Sprint", "Running", "Cycling", "Warm-up")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.MusicNote,
                    contentDescription = null,
                    tint = palette.accentText
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.musicLogFavoriteBtn,
                    color = palette.text,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isKhmer) "ឈ្មោះបទចម្រៀង (Song Title)" else "Song Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("power_song_title_input")
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text(if (isKhmer) "តារាចម្រៀង (Artist)" else "Artist") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("power_song_artist_input")
                )
                OutlinedTextField(
                    value = bpmInput,
                    onValueChange = { bpmInput = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Tempo (BPM)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (isKhmer) "ប្រភេទការហាត់ប្រាណ" else "Workout Tag",
                    color = palette.secondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { tag ->
                        FilterChip(
                            selected = category == tag,
                            onClick = { category = tag },
                            label = { Text(tag, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val bpm = bpmInput.toIntOrNull()?.coerceIn(60, 240) ?: 140
                        onSave(title, artist, category, bpm)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent
                ),
                modifier = Modifier.testTag("confirm_save_power_song")
            ) {
                Text(if (isKhmer) "រក្សាទុក" else "Save Song", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isKhmer) "បោះបង់" else "Cancel", color = palette.secondary)
            }
        }
    )
}

private fun dispatchSystemMediaKey(audioManager: AudioManager?, keyCode: Int) {
    val am = audioManager ?: return
    val eventTime = SystemClock.uptimeMillis()
    val downEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0)
    val upEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0)
    am.dispatchMediaKeyEvent(downEvent)
    am.dispatchMediaKeyEvent(upEvent)
}

private fun launchInstalledMusicApp(context: Context) {
    val knownMusicPackages = listOf(
        "com.spotify.music",
        "com.google.android.apps.youtube.music",
        "com.apple.android.music",
        "com.sec.android.app.music",
        "com.amazon.mp3",
        "deezer.android.app",
        "com.soundcloud.android"
    )
    val pm = context.packageManager
    for (pkg in knownMusicPackages) {
        val launchIntent = pm.getLaunchIntentForPackage(pkg)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launchIntent) }.onSuccess { return }
        }
    }

    // Fallback to generic Android music app category selector
    val selectorIntent = Intent.makeMainSelectorActivity(
        Intent.ACTION_MAIN,
        Intent.CATEGORY_APP_MUSIC
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(selectorIntent)
    }.onFailure {
        // Final fallback: open YouTube Music web player
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://music.youtube.com")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(webIntent) }
    }
}

private fun playSongInMusicApp(context: Context, title: String, artist: String) {
    val query = if (artist.isNotBlank()) "$title $artist" else title
    val playFromSearchIntent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
        putExtra(MediaStore.EXTRA_MEDIA_FOCUS, "vnd.android.cursor.item/*")
        putExtra(SearchManager.QUERY, query)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(playFromSearchIntent)
    }.onFailure {
        val webSearchIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://music.youtube.com/search?q=${Uri.encode(query)}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(webSearchIntent) }
    }
}
