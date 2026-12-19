package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.PlayerState
import com.example.model.Artist
import com.example.model.ItemType
import com.example.model.MUSIC_GENRES
import com.example.model.MediaSelection
import com.example.model.MusicTrack
import com.example.model.VideoRelease
import com.example.model.toSelection
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.resolveArtDrawable
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichSurface
import com.example.ui.theme.SurfaceElevated

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    music: List<MusicTrack>,
    videos: List<VideoRelease>,
    searchQuery: String,
    selectedGenre: String,
    playerState: PlayerState,
    onSearchChange: (String) -> Unit,
    onGenreChange: (String) -> Unit,
    hasEntitlement: (ItemType, String) -> Boolean,
    hasPending: (ItemType, String) -> Boolean,
    onPlay: (MediaSelection) -> Unit,
    onBuy: (MediaSelection) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Songs, 1 = Videos

    val filteredMusic = remember(music, searchQuery, selectedGenre) {
        music.filter { t ->
            val matchGenre = selectedGenre == "All" || t.genre.equals(selectedGenre, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                t.title.contains(searchQuery, ignoreCase = true) ||
                t.artistName.contains(searchQuery, ignoreCase = true) ||
                t.genre.contains(searchQuery, ignoreCase = true)
            matchGenre && matchQuery
        }
    }

    val filteredVideos = remember(videos, searchQuery, selectedGenre) {
        videos.filter { v ->
            val matchGenre = selectedGenre == "All" || v.genre.equals(selectedGenre, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                v.title.contains(searchQuery, ignoreCase = true) ||
                v.artistName.contains(searchQuery, ignoreCase = true) ||
                v.genre.contains(searchQuery, ignoreCase = true)
            matchGenre && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Marketplace", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                Text(
                    text = "Official songs & music videos priced in Liberian Dollars (LRD)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search artists, songs, videos, or genres") },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = GrandKruGreen) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Filled.Close, "Clear search", tint = MutedSilver)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GrandKruGreen,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    cursorColor = GrandKruGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = GrandKruGreen,
                        activeContentColor = ObsidianBlack,
                        inactiveContainerColor = SurfaceElevated,
                        inactiveContentColor = MutedSilver
                    ),
                    icon = { Icon(Icons.Filled.MusicNote, null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("catalog_tab_songs")
                ) {
                    Text("Songs (${filteredMusic.size})", fontWeight = FontWeight.SemiBold)
                }
                SegmentedButton(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = GrandKruGreen,
                        activeContentColor = ObsidianBlack,
                        inactiveContainerColor = SurfaceElevated,
                        inactiveContentColor = MutedSilver
                    ),
                    icon = { Icon(Icons.Filled.Videocam, null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("catalog_tab_videos")
                ) {
                    Text("Videos (${filteredVideos.size})", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MUSIC_GENRES.forEach { genre ->
                    FilterChip(
                        selected = selectedGenre == genre,
                        onClick = { onGenreChange(genre) },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepEmeraldContainer,
                            selectedLabelColor = GrandKruGreen,
                            selectedLeadingIconColor = GrandKruGreen
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedGenre == genre,
                            selectedBorderColor = GrandKruGreen,
                            borderColor = BorderSubtle
                        )
                    )
                }
            }
        }

        if (tabIndex == 0) {
            if (filteredMusic.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.MusicNote,
                        title = "No songs match your filter",
                        message = "Try clearing your search or selecting another Liberian genre."
                    )
                }
            } else {
                items(filteredMusic, key = { it.id }) { track ->
                    val selection = track.toSelection()
                    TrackListRow(
                        track = track,
                        isActivePlaying = playerState.activeItem?.itemId == track.id && playerState.isPlaying,
                        owned = hasEntitlement(ItemType.MUSIC, track.id),
                        pending = hasPending(ItemType.MUSIC, track.id),
                        onPlay = { onPlay(selection) },
                        onBuy = { onBuy(selection) }
                    )
                }
            }
        } else {
            if (filteredVideos.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.Videocam,
                        title = "No videos match your filter",
                        message = "Try clearing your search or selecting another genre."
                    )
                }
            } else {
                items(filteredVideos, key = { it.id }) { video ->
                    val selection = video.toSelection()
                    VideoShowcaseCard(
                        video = video,
                        owned = hasEntitlement(ItemType.VIDEO, video.id),
                        pending = hasPending(ItemType.VIDEO, video.id),
                        onPlay = { onPlay(selection) },
                        onBuy = { onBuy(selection) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistDetailSheet(
    artist: Artist,
    tracks: List<MusicTrack>,
    videos: List<VideoRelease>,
    hasEntitlement: (ItemType, String) -> Boolean,
    hasPending: (ItemType, String) -> Boolean,
    onPlay: (MediaSelection) -> Unit,
    onBuy: (MediaSelection) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = RichSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = resolveArtDrawable(artist.avatarResKey)),
                    contentDescription = artist.stageName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(artist.stageName, style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                        if (artist.verified) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Filled.Verified, "Verified Artist", tint = GrandKruGreen, modifier = Modifier.size(20.dp))
                        }
                    }
                    Text("${artist.genre} • ${artist.county} County, Liberia", style = MaterialTheme.typography.bodySmall, color = GrandKruGreen)
                    Text("${artist.totalSalesCount} verified sales", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                }
            }

            if (artist.bio.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = artist.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            val artistTracks = tracks.filter { it.artistId == artist.id }
            if (artistTracks.isNotEmpty()) {
                Text("Published Songs", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                artistTracks.forEach { t ->
                    TrackListRow(
                        track = t,
                        isActivePlaying = false,
                        owned = hasEntitlement(ItemType.MUSIC, t.id),
                        pending = hasPending(ItemType.MUSIC, t.id),
                        onPlay = { onPlay(t.toSelection()); onDismiss() },
                        onBuy = { onBuy(t.toSelection()); onDismiss() }
                    )
                }
            }

            val artistVideos = videos.filter { it.artistId == artist.id }
            if (artistVideos.isNotEmpty()) {
                Text("Published Music Videos", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                artistVideos.forEach { v ->
                    VideoShowcaseCard(
                        video = v,
                        owned = hasEntitlement(ItemType.VIDEO, v.id),
                        pending = hasPending(ItemType.VIDEO, v.id),
                        onPlay = { onPlay(v.toSelection()); onDismiss() },
                        onBuy = { onBuy(v.toSelection()); onDismiss() }
                    )
                }
            }
        }
    }
}
