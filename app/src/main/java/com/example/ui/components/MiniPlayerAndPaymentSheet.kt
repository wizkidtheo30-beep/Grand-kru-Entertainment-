package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.PlayerState
import com.example.model.ARTIST_SHARE_PERCENT
import com.example.model.ItemType
import com.example.model.MediaSelection
import com.example.model.PLATFORM_SHARE_PERCENT
import com.example.model.PlatformSettings
import com.example.model.formatDuration
import com.example.model.formatLrd
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OrangeDisabled
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichSurface
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHigh

@Composable
fun MiniPlayerBar(
    state: PlayerState,
    onExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = state.activeItem ?: return
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onExpand)
            .testTag("mini_player_bar"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceHigh,
        border = BorderStroke(1.dp, GrandKruGreen.copy(alpha = 0.45f)),
        tonalElevation = 8.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = resolveArtDrawable(item.artKey)),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EqualizerBars(isPlaying = state.isPlaying, modifier = Modifier.padding(end = 6.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${item.artistName} • ${if (state.isUnlockedFullMode) "FULL ACCESS" else "PREVIEW"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isUnlockedFullMode) GrandKruGreen else MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePlay, modifier = Modifier.testTag("mini_player_toggle")) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = GrandKruGreen
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("mini_player_close")) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close player",
                        tint = MutedSilver,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = GrandKruGreen,
                trackColor = ObsidianBlack
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayerSheet(
    state: PlayerState,
    unlocked: Boolean,
    pending: Boolean,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onBuy: () -> Unit,
    onDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    val item = state.activeItem ?: return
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (item.itemType == ItemType.VIDEO) 16f / 9f else 1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianBlack)
            ) {
                Image(
                    painter = painterResource(id = resolveArtDrawable(item.artKey)),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.08f), ObsidianBlack.copy(alpha = 0.7f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = if (unlocked) DeepEmeraldContainer else ObsidianBlack.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, if (unlocked) GrandKruGreen else AmberPending.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                unlocked -> Icons.Filled.DownloadDone
                                item.itemType == ItemType.VIDEO -> Icons.Filled.Videocam
                                else -> Icons.Filled.Lock
                            },
                            contentDescription = null,
                            tint = if (unlocked) GrandKruGreen else AmberPending,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when {
                                unlocked -> "UNLOCKED FULL ${item.itemType.label.uppercase()}"
                                pending -> "AWAITING ADMIN APPROVAL"
                                else -> "25s ${item.itemType.label.uppercase()} PREVIEW"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (unlocked) GrandKruGreen else AmberPending
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${item.artistName} • ${item.genre}",
                style = MaterialTheme.typography.bodyMedium,
                color = GrandKruGreen
            )
            if (item.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }

            Spacer(Modifier.height(16.dp))
            Slider(
                value = state.progress,
                onValueChange = onSeek,
                colors = SliderDefaults.colors(
                    thumbColor = GrandKruGreen,
                    activeTrackColor = GrandKruGreen,
                    inactiveTrackColor = SurfaceHigh
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(state.elapsedSec.toLong()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver
                )
                Text(
                    text = formatDuration(state.maxPreviewSec.toLong()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    onClick = onTogglePlay,
                    shape = CircleShape,
                    color = GrandKruGreen,
                    modifier = Modifier
                        .size(64.dp)
                        .testTag("full_player_play_pause")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = ObsidianBlack,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            if (unlocked) {
                Button(
                    onClick = onDownload,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GrandKruGreen,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("download_unlocked_button")
                ) {
                    Icon(Icons.Filled.DownloadDone, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Download Full ${item.itemType.label}", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onBuy,
                    enabled = !pending,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (pending) AmberContainer else GrandKruGreen,
                        contentColor = if (pending) AmberPending else ObsidianBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("buy_item_button")
                ) {
                    Icon(
                        if (pending) Icons.Filled.ReceiptLong else Icons.Filled.ShoppingBag,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (pending) "Payment Pending Admin Review" else "Buy with MTN MoMo • ${formatLrd(item.priceLrd)}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MtnPaymentSheet(
    item: MediaSelection,
    settings: PlatformSettings,
    buyerName: String,
    isBusy: Boolean,
    onCopied: (String) -> Unit,
    onSubmit: (momoRecipient: String, senderPhone: String, txReference: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedRecipient by remember { mutableStateOf(settings.mtnNumberOne) }
    var senderPhone by remember { mutableStateOf("") }
    var txReference by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val artistShare = (item.priceLrd * ARTIST_SHARE_PERCENT) / 100L
    val platformShare = item.priceLrd - artistShare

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
                .padding(bottom = 30.dp)
        ) {
            val isVerification = item.itemType == ItemType.VERIFICATION
            Text(
                text = if (isVerification) "Verified Artist Badge Checkout" else "MTN Mobile Money Checkout",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isVerification) {
                    "One-time badge verification fee • Currency: Liberian Dollars (LRD)"
                } else {
                    "Manual verification required • Currency: Liberian Dollars (LRD)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver
            )

            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = resolveArtDrawable(item.artKey)),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text("${item.artistName} • ${item.itemType.label}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                    Text(
                        text = formatLrd(item.priceLrd),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = GrandKruGreen
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DeepEmeraldContainer,
                border = BorderStroke(1.dp, GrandKruGreen.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.VerifiedUser, null, tint = GrandKruGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isVerification) {
                            "100% platform verification fee (${formatLrd(item.priceLrd)}). Your green verified check mark activates after admin approval."
                        } else {
                            "Revenue split on approval: Artist gets ${formatLrd(artistShare)} ($ARTIST_SHARE_PERCENT%) • Platform gets ${formatLrd(platformShare)} ($PLATFORM_SHARE_PERCENT%)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "1. Select & Send EXACT amount to MTN MoMo",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite
            )
            Spacer(Modifier.height(8.dp))
            CopyablePhoneRow(
                label = "MTN Mobile Money Number 1",
                phoneNumber = settings.mtnNumberOne,
                selected = selectedRecipient == settings.mtnNumberOne,
                onSelect = { selectedRecipient = settings.mtnNumberOne },
                onCopied = onCopied
            )
            Spacer(Modifier.height(8.dp))
            CopyablePhoneRow(
                label = "MTN Mobile Money Number 2",
                phoneNumber = settings.mtnNumberTwo,
                selected = selectedRecipient == settings.mtnNumberTwo,
                onSelect = { selectedRecipient = settings.mtnNumberTwo },
                onCopied = onCopied
            )

            Spacer(Modifier.height(10.dp))
            // Orange Money prepared for future integration — strictly disabled
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceElevated.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, null, tint = OrangeDisabled, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Orange Money (Coming Soon)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MutedSilver
                        )
                        Text(
                            text = "Prepared for future integration — disabled until configured.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSilver
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = ObsidianBlack
                    ) {
                        Text(
                            text = "DISABLED",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrangeDisabled,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "2. Submit your MTN transfer details",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite
            )
            Spacer(Modifier.height(8.dp))
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GrandKruGreen,
                unfocusedBorderColor = BorderSubtle,
                focusedLabelColor = GrandKruGreen,
                cursorColor = GrandKruGreen
            )
            OutlinedTextField(
                value = senderPhone,
                onValueChange = { senderPhone = it; errorMsg = null },
                label = { Text("Sender MTN Phone Number") },
                placeholder = { Text("+231 88X XXX XXX") },
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, null, tint = GrandKruGreen) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sender_phone_input")
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = txReference,
                onValueChange = { txReference = it; errorMsg = null },
                label = { Text("MTN Transaction Reference / ID") },
                placeholder = { Text("e.g. MP241219.1234.A5678") },
                leadingIcon = { Icon(Icons.Filled.ReceiptLong, null, tint = GrandKruGreen) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_reference_input")
            )

            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AmberContainer,
                border = BorderStroke(1.dp, AmberPending.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isVerification) {
                        "Important: Manual verification only. No MTN API is connected. Your green Verified Artist mark activates ONLY after the Grand Kru Entertainment administrator verifies and approves your payment."
                    } else {
                        "Important: Manual verification only. No MTN API is connected. Your download unlocks ONLY after the Grand Kru Entertainment administrator verifies and approves your payment."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberPending,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (errorMsg != null) {
                Spacer(Modifier.height(8.dp))
                Text(text = errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    when {
                        senderPhone.trim().length < 6 -> errorMsg = "Enter a valid sender MTN phone number."
                        txReference.trim().length < 4 -> errorMsg = "Enter the transaction reference (at least 4 chars)."
                        else -> onSubmit(selectedRecipient, senderPhone.trim(), txReference.trim())
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GrandKruGreen,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_momo_payment_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(Modifier.size(22.dp), ObsidianBlack, strokeWidth = 2.dp)
                } else {
                    Text(
                        if (isVerification) "Submit Verification Payment" else "Submit Payment for Verification",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
