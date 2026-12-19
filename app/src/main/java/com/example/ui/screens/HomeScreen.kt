package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PlayerState
import com.example.model.Artist
import com.example.model.ItemType
import com.example.model.MediaSelection
import com.example.model.MusicTrack
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.model.VideoRelease
import com.example.model.formatDuration
import com.example.model.formatLrd
import com.example.model.toSelection
import com.example.ui.components.BrandMarkBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LrdPriceBadge
import com.example.ui.components.RoleChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.resolveArtDrawable
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceElevated

@Composable
fun HomeScreen(
    profile: UserProfile,
    artists: List<Artist>,
    music: List<MusicTrack>,
    videos: List<VideoRelease>,
    playerState: PlayerState,
    isAdmin: Boolean,
    isBusy: Boolean,
    hasEntitlement: (ItemType, String) -> Boolean,
    hasPending: (ItemType, String) -> Boolean,
    onPlay: (MediaSelection) -> Unit,
    onBuy: (MediaSelection) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onExploreCatalog: () -> Unit,
    onSeedCatalog: () -> Unit
) {
    val featuredTrack = music.firstOrNull { it.featured } ?: music.firstOrNull()
    val popularTracks = music.filter { it.popular }.ifEmpty { music.take(4) }
    val latestVideos = videos.take(6)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMarkBadge(size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Grand Kru Ent.",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                        Text(
                            text = "Welcome, ${profile.displayName.substringBefore(" ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                }
                RoleChip(role = if (isAdmin) UserRole.ADMIN else profile.parsedRole)
            }
        }

        // Hero Stage Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable {
                        if (featuredTrack != null) onPlay(featuredTrack.toSelection())
                        else onExploreCatalog()
                    }
                    .testTag("home_hero_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_stage),
                    contentDescription = "Grand Kru Entertainment stage spotlight",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.92f),
                                    ObsidianBlack.copy(alpha = 0.55f),
                                    ObsidianBlack.copy(alpha = 0.15f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = GrandKruGreen
                    ) {
                        Text(
                            text = if (featuredTrack != null) "FEATURED RELEASE" else "GRAND KRU SPOTLIGHT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ObsidianBlack,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = featuredTrack?.title ?: "Liberia's Official Sound",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            maxLines = 2
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (featuredTrack != null)
                                "${featuredTrack.artistName} • ${formatLrd(featuredTrack.priceLrd)}"
                            else
                                "Songs & videos in LRD • Verified MTN MoMo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GrandKruGreen
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    if (featuredTrack != null) onPlay(featuredTrack.toSelection())
                                    else onExploreCatalog()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GrandKruGreen,
                                    contentColor = ObsidianBlack
                                ),
                                shape = RoundedCornerShape(50.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (featuredTrack != null) "Preview" else "Explore", fontWeight = FontWeight.Bold)
                            }
                            if (featuredTrack != null) {
                                val owned = hasEntitlement(ItemType.MUSIC, featuredTrack.id)
                                val pend = hasPending(ItemType.MUSIC, featuredTrack.id)
                                Surface(
                                    onClick = { if (!owned && !pend) onBuy(featuredTrack.toSelection()) },
                                    shape = RoundedCornerShape(50.dp),
                                    color = ObsidianBlack.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.45f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = when {
                                                owned -> "Unlocked"
                                                pend -> "Pending"
                                                else -> "Buy LRD"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Empty catalog helper for Admin
        if (music.isEmpty() && videos.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, GrandKruGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EmptyStatePanel(
                        icon = Icons.Filled.LibraryMusic,
                        title = if (isAdmin) "Catalog Ready to Launch" else "New Releases Coming Soon",
                        message = if (isAdmin)
                            "Publish starter Liberian songs, music videos, featured artists, and your MTN Mobile Money numbers in one tap."
                        else
                            "Official music and videos published by Grand Kru Entertainment will appear here automatically.",
                        action = if (isAdmin) {
                            {
                                Button(
                                    onClick = onSeedCatalog,
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GrandKruGreen,
                                        contentColor = ObsidianBlack
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("seed_catalog_button")
                                ) {
                                    Icon(Icons.Filled.AddCircle, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Seed Starter Catalog", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else null
                    )
                }
            }
        }

        // Featured Artists Carousel
        if (artists.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Featured Artists")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        artists.forEach { artist ->
                            Surface(
                                onClick = { onArtistClick(artist) },
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceElevated,
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.width(142.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(id = resolveArtDrawable(artist.avatarResKey)),
                                        contentDescription = artist.stageName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = artist.stageName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (artist.verified) {
                                            Spacer(Modifier.width(3.dp))
                                            Icon(
                                                Icons.Filled.Verified,
                                                null,
                                                tint = GrandKruGreen,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${artist.genre} • ${artist.county}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Latest Music Releases
        if (music.isNotEmpty()) {
            item {
                SectionHeader(title = "Latest Releases", actionLabel = "See All", onAction = onExploreCatalog)
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(music.take(8), key = { it.id }) { track ->
                        val selection = track.toSelection()
                        val owned = hasEntitlement(ItemType.MUSIC, track.id)
                        val pending = hasPending(ItemType.MUSIC, track.id)
                        val isActive = playerState.activeItem?.itemId == track.id && playerState.isPlaying
                        Surface(
                            onClick = { onPlay(selection) },
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, if (isActive) GrandKruGreen else BorderSubtle),
                            modifier = Modifier.width(166.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(142.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = resolveArtDrawable(track.coverResKey)),
                                        contentDescription = track.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = ObsidianBlack.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isActive) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = "Preview ${track.title}",
                                                tint = GrandKruGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.artistName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    LrdPriceBadge(track.priceLrd, unlocked = owned, pending = pending)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recently Added Videos
        if (latestVideos.isNotEmpty()) {
            item {
                SectionHeader(title = "Recently Added Videos", actionLabel = "Catalog", onAction = onExploreCatalog)
            }
            items(latestVideos, key = { it.id }) { video ->
                val selection = video.toSelection()
                val owned = hasEntitlement(ItemType.VIDEO, video.id)
                val pending = hasPending(ItemType.VIDEO, video.id)
                VideoShowcaseCard(
                    video = video,
                    owned = owned,
                    pending = pending,
                    onPlay = { onPlay(selection) },
                    onBuy = { onBuy(selection) }
                )
            }
        }

        // Popular Songs List
        if (popularTracks.isNotEmpty()) {
            item {
                SectionHeader(title = "Popular Songs")
            }
            items(popularTracks, key = { "pop_${it.id}" }) { track ->
                val selection = track.toSelection()
                val owned = hasEntitlement(ItemType.MUSIC, track.id)
                val pending = hasPending(ItemType.MUSIC, track.id)
                val isActive = playerState.activeItem?.itemId == track.id && playerState.isPlaying
                TrackListRow(
                    track = track,
                    isActivePlaying = isActive,
                    owned = owned,
                    pending = pending,
                    onPlay = { onPlay(selection) },
                    onBuy = { onBuy(selection) }
                )
            }
        }
    }
}

@Composable
fun TrackListRow(
    track: MusicTrack,
    isActivePlaying: Boolean,
    owned: Boolean,
    pending: Boolean,
    onPlay: () -> Unit,
    onBuy: () -> Unit
) {
    Surface(
        onClick = onPlay,
        shape = RoundedCornerShape(14.dp),
        color = if (isActivePlaying) DeepEmeraldContainer else SurfaceElevated,
        border = BorderStroke(1.dp, if (isActivePlaying) GrandKruGreen else BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("track_card_${track.id}")
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Image(
                    painter = painterResource(id = resolveArtDrawable(track.coverResKey)),
                    contentDescription = track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBlack.copy(alpha = if (isActivePlaying) 0.45f else 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isActivePlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = if (isActivePlaying) GrandKruGreen else PureWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artistName} • ${track.genre} • ${formatDuration(track.durationSec)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            if (owned) {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Filled.DownloadDone, "Owned", tint = GrandKruGreen)
                }
            } else {
                Surface(
                    onClick = { if (!pending) onBuy() },
                    shape = RoundedCornerShape(10.dp),
                    color = if (pending) ObsidianBlack else GrandKruGreen,
                    border = if (pending) BorderStroke(1.dp, BorderSubtle) else null,
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = if (pending) "PENDING" else formatLrd(track.priceLrd),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (pending) MutedSilver else ObsidianBlack
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoShowcaseCard(
    video: VideoRelease,
    owned: Boolean,
    pending: Boolean,
    onPlay: () -> Unit,
    onBuy: () -> Unit
) {
    Surface(
        onClick = onPlay,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_card_${video.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                Image(
                    painter = painterResource(id = resolveArtDrawable(video.thumbResKey)),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.05f), ObsidianBlack.copy(alpha = 0.7f))
                            )
                        )
                )
                Surface(
                    shape = CircleShape,
                    color = GrandKruGreen.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = "Preview ${video.title}",
                            tint = ObsidianBlack,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianBlack.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Videocam, null, tint = GrandKruGreen, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(formatDuration(video.durationSec), style = MaterialTheme.typography.labelSmall, color = PureWhite)
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(video.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${video.artistName} • ${video.genre}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    onClick = { if (!owned && !pending) onBuy() else onPlay() },
                    shape = RoundedCornerShape(10.dp),
                    color = if (owned) DeepEmeraldContainer else if (pending) ObsidianBlack else GrandKruGreen,
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = when {
                                owned -> "WATCH"
                                pending -> "PENDING"
                                else -> formatLrd(video.priceLrd)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (owned) GrandKruGreen else if (pending) MutedSilver else ObsidianBlack
                        )
                    }
                }
            }
        }
    }
}
