package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PlaybackState
import com.example.data.PlaylistEntity
import com.example.data.TrackEntity
import com.example.ui.components.AiBadgeChip
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.AnimatedEqualizerBars
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDuration
import com.example.ui.theme.BorderGlass
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceGlassStrong
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AiMusicUiState

@Composable
fun MusicScreen(
    tracks: List<TrackEntity>,
    playlists: List<PlaylistEntity>,
    playback: PlaybackState,
    aiState: AiMusicUiState,
    onPlayTrack: (TrackEntity) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleFavorite: (TrackEntity) -> Unit,
    onUploadTrack: (title: String, artist: String, album: String, genre: String, uri: String?) -> Unit,
    onCreatePlaylist: (name: String, description: String, trackIds: List<Int>) -> Unit,
    onDiscoverMusic: (mood: String) -> Unit,
    onExpandPlayer: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var moodPrompt by remember { mutableStateOf("") }
    var showUploadDialog by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var pickedAudioUri by remember { mutableStateOf<String?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {}
            pickedAudioUri = uri.toString()
            showUploadDialog = true
        }
    }

    val filters = listOf("All", "Favorites", "Licensed Global", "Uploads", "Synthwave", "Electronic", "Ambient")
    val filteredTracks = remember(tracks, searchQuery, selectedFilter) {
        tracks.filter { track ->
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                track.title.lowercase().contains(q) ||
                track.artist.lowercase().contains(q) ||
                track.album.lowercase().contains(q) ||
                track.genre.lowercase().contains(q)
            val matchesFilter = when (selectedFilter) {
                "All" -> true
                "Favorites" -> track.isFavorite
                "Licensed Global" -> track.licenseType == "Licensed Global"
                "Uploads" -> track.isUserUploaded
                else -> track.genre.equals(selectedFilter, ignoreCase = true)
            }
            matchesQuery && matchesFilter
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Music Player",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Licensed global streaming & creator uploads",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    NeonGradientButton(
                        text = "Upload",
                        icon = Icons.Rounded.UploadFile,
                        onClick = { showUploadDialog = true },
                        testTag = "music_upload_button"
                    )
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().testTag("music_search_input"),
                    placeholder = { Text("Search songs, artists, albums...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ElectricViolet) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
            }

            // Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.28f),
                                selectedLabelColor = TextPrimary,
                                containerColor = SurfaceDark,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }

            // AI Music Discovery Card (with honest Firebase-required placeholder notice)
            item {
                GlassCard(accentGlow = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "AI Music Discovery",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        AiBadgeChip("Sample AI")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AiNoticeBanner()
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = moodPrompt,
                            onValueChange = { moodPrompt = it },
                            modifier = Modifier.weight(1f).testTag("ai_music_mood_input"),
                            placeholder = { Text("Mood: cyber focus, gym...", color = TextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        NeonGradientButton(
                            text = if (aiState.isLoading) "..." else "Discover",
                            icon = Icons.Rounded.AutoAwesome,
                            enabled = !aiState.isLoading,
                            onClick = { onDiscoverMusic(moodPrompt) },
                            testTag = "ai_music_discover_button"
                        )
                    }
                    if (aiState.isLoading) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = PlasmaMagenta, strokeWidth = 2.dp)
                            Text("Generating sample recommendations...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    if (aiState.recommendations.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            aiState.recommendations.forEach { rec ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(0.75.dp, BorderGlass)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rec.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                            Text("${rec.artist} • ${rec.genre}", style = MaterialTheme.typography.bodySmall, color = ElectricViolet)
                                            Text(rec.moodReason, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        }
                                        StatusPill(label = "${rec.matchPercent}% Match", color = EmeraldSignal)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Playlists Row
            item {
                SectionHeader(
                    title = "Playlists & Library",
                    subtitle = "${playlists.size} curated collections",
                    actionLabel = "New Playlist",
                    onActionClick = { showPlaylistDialog = true }
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(playlists, key = { it.id }) { pl ->
                        GlassCard(
                            modifier = Modifier.size(width = 210.dp, height = 104.dp),
                            contentPadding = 14.dp,
                            onClick = {
                                val firstId = pl.trackIdsCsv.split(",").firstOrNull()?.toIntOrNull()
                                tracks.firstOrNull { it.id == firstId }?.let(onPlayTrack)
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = PlasmaMagenta, modifier = Modifier.size(18.dp))
                                Text(
                                    text = pl.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pl.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Track List
            item {
                SectionHeader(
                    title = "International Catalog",
                    subtitle = "Tap any track for live audio preview"
                )
            }

            if (filteredTracks.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No tracks match your filter.", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Try clearing search or upload your own audio file.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            } else {
                items(filteredTracks, key = { it.id }) { track ->
                    val isCurrent = playback.currentTrack?.id == track.id
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().testTag("track_card_${track.id}"),
                        accentGlow = isCurrent,
                        contentPadding = 12.dp,
                        onClick = {
                            if (isCurrent) onExpandPlayer() else onPlayTrack(track)
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DeepPurple)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_album_cosmic_1798047570677),
                                    contentDescription = stringResource(R.string.cd_album_art),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                if (isCurrent) {
                                    Box(
                                        modifier = Modifier.fillMaxSize().background(ObsidianBlack.copy(alpha = 0.52f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AnimatedEqualizerBars(isPlaying = playback.isPlaying, barColor = PlasmaMagenta)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isCurrent) ElectricViolet else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.artist} • ${track.album}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusPill(label = track.licenseType, color = if (track.isUserUploaded) PlasmaMagenta else CyberCyan)
                                    Text(
                                        text = "${formatDuration(track.durationSec)} • ${track.playCount} plays",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                            IconButton(onClick = { onToggleFavorite(track) }) {
                                Icon(
                                    imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_favorite),
                                    tint = if (track.isFavorite) PlasmaMagenta else TextSecondary
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (isCurrent) onTogglePlayPause() else onPlayTrack(track)
                                }
                            ) {
                                Icon(
                                    imageVector = if (isCurrent && playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(if (isCurrent && playback.isPlaying) R.string.cd_pause else R.string.cd_play),
                                    tint = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        var title by remember { mutableStateOf("") }
        var artist by remember { mutableStateOf("") }
        var album by remember { mutableStateOf("") }
        var genre by remember { mutableStateOf("Electronic") }
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("Upload Music Track", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGradientButton(
                        text = if (pickedAudioUri == null) "Pick Audio File (Optional)" else "Audio File Attached",
                        icon = Icons.Rounded.UploadFile,
                        onClick = { audioPicker.launch(arrayOf("audio/*")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Track Title") }, singleLine = true)
                    OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Artist Name") }, singleLine = true)
                    OutlinedTextField(value = album, onValueChange = { album = it }, label = { Text("Album") }, singleLine = true)
                    OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUploadTrack(title, artist, album, genre, pickedAudioUri)
                    pickedAudioUri = null
                    showUploadDialog = false
                }) { Text("Upload", color = ElectricViolet) }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    if (showPlaylistDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPlaylistDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("Create Playlist", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Playlist Name") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onCreatePlaylist(name, desc, tracks.take(3).map { it.id })
                    showPlaylistDialog = false
                }) {
                    Icon(Icons.Rounded.PlaylistAdd, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Create", color = ElectricViolet)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlaylistDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullMusicPlayerSheet(
    playback: PlaybackState,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: (TrackEntity) -> Unit
) {
    val track = playback.currentTrack ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceGlassStrong,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 44.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(BorderGlass)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusPill(
                label = if (playback.usingLocalAudioUri) "LOCAL AUDIO STREAM" else "SYNTH PREVIEW • ${track.licenseType}",
                color = CyberCyan
            )
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(NeonPurple, PlasmaMagenta, CyberCyan)),
                        shape = RoundedCornerShape(28.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_album_cosmic_1798047570677),
                    contentDescription = stringResource(R.string.cd_album_art),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(track.title, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text("${track.artist} • ${track.album}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = playback.positionSec.toFloat(),
                    onValueChange = { onSeek(it.toInt()) },
                    valueRange = 0f..playback.durationSec.coerceAtLeast(1).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = PlasmaMagenta,
                        activeTrackColor = NeonPurple,
                        inactiveTrackColor = Color.White.copy(alpha = 0.14f)
                    )
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatDuration(playback.positionSec), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(formatDuration(playback.durationSec), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playback.shuffleEnabled) PlasmaMagenta else TextMuted
                    )
                }
                IconButton(onClick = onPrevious) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = TextPrimary, modifier = Modifier.size(34.dp))
                }
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(DeepPurple, NeonPurple, PlasmaMagenta)))
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(if (playback.isPlaying) R.string.cd_pause else R.string.cd_play),
                        tint = ObsidianBlack,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = TextPrimary, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = onToggleRepeat) {
                    Icon(
                        Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = if (playback.repeatEnabled) PlasmaMagenta else TextMuted
                    )
                }
            }
            IconButton(onClick = { onToggleFavorite(track) }) {
                Icon(
                    imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorite),
                    tint = if (track.isFavorite) PlasmaMagenta else TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
