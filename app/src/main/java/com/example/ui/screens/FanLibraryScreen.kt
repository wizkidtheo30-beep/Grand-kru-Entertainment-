package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DownloadEntitlement
import com.example.model.ItemType
import com.example.model.MediaSelection
import com.example.model.MusicTrack
import com.example.model.PaymentSubmission
import com.example.model.VideoRelease
import com.example.model.formatLrd
import com.example.model.formatTimestamp
import com.example.model.toSelection
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceElevated

@Composable
fun FanLibraryScreen(
    entitlements: List<DownloadEntitlement>,
    payments: List<PaymentSubmission>,
    music: List<MusicTrack>,
    videos: List<VideoRelease>,
    onPlayUnlocked: (MediaSelection) -> Unit,
    onDownloadReceipt: (DownloadEntitlement) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("My Library", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                Text(
                    text = "Approved downloads & MTN Mobile Money payment history",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = GrandKruGreen,
                        activeContentColor = ObsidianBlack,
                        inactiveContainerColor = SurfaceElevated,
                        inactiveContentColor = MutedSilver
                    ),
                    modifier = Modifier.testTag("library_tab_downloads")
                ) {
                    Text("Downloads (${entitlements.size})")
                }
                SegmentedButton(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = GrandKruGreen,
                        activeContentColor = ObsidianBlack,
                        inactiveContainerColor = SurfaceElevated,
                        inactiveContentColor = MutedSilver
                    ),
                    modifier = Modifier.testTag("library_tab_payments")
                ) {
                    Text("Payments (${payments.size})")
                }
            }
        }

        if (tab == 0) {
            if (entitlements.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.LibraryMusic,
                        title = "No unlocked downloads yet",
                        message = "Purchase a song or video via MTN Mobile Money. Once the administrator approves your payment, download access unlocks automatically here."
                    )
                }
            } else {
                items(entitlements, key = { it.id }) { ent ->
                    val selection = if (ent.itemType == ItemType.VIDEO.name) {
                        videos.firstOrNull { it.id == ent.itemId }?.toSelection()
                    } else {
                        music.firstOrNull { it.id == ent.itemId }?.toSelection()
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, GrandKruGreen.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.DownloadDone, null, tint = GrandKruGreen, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ent.itemTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text(
                                        "${ent.artistName} • ${ItemType.safeParse(ent.itemType).label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GrandKruGreen
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Unlocked ${formatTimestamp(ent.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (selection != null) {
                                    Button(
                                        onClick = { onPlayUnlocked(selection) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GrandKruGreen,
                                            contentColor = ObsidianBlack
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Play Full", fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    onClick = { onDownloadReceipt(ent) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = DeepEmeraldContainer,
                                    border = BorderStroke(1.dp, GrandKruGreen.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Filled.DownloadDone, null, tint = GrandKruGreen, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Download", style = MaterialTheme.typography.labelLarge, color = GrandKruGreen)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (payments.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.ReceiptLong,
                        title = "No payment submissions",
                        message = "When you submit an MTN Mobile Money reference for a song or video, its verification status appears here."
                    )
                }
            } else {
                items(payments, key = { it.id }) { pay ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(pay.itemTitle, style = MaterialTheme.typography.titleMedium, color = PureWhite, modifier = Modifier.weight(1f))
                                StatusPill(pay.parsedStatus)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${formatLrd(pay.amountLrd)} • Sent to ${pay.momoRecipient}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                color = GrandKruGreen
                            )
                            Text(
                                text = "Ref: ${pay.txReference} • From: ${pay.senderPhone}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                            if (!pay.adminNote.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Admin note: ${pay.adminNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(formatTimestamp(pay.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                        }
                    }
                }
            }
        }
    }
}
