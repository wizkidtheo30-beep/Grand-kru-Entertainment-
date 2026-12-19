package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.Artist
import com.example.model.ItemType
import com.example.model.MUSIC_GENRES
import com.example.model.MusicTrack
import com.example.model.PaymentStatus
import com.example.model.PaymentSubmission
import com.example.model.Purchase
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.model.VideoRelease
import com.example.model.WithdrawalRequest
import com.example.model.formatLrd
import com.example.model.formatTimestamp
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.RoleChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichSurface
import com.example.ui.theme.SurfaceElevated

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    profiles: List<UserProfile>,
    artists: List<Artist>,
    music: List<MusicTrack>,
    videos: List<VideoRelease>,
    payments: List<PaymentSubmission>,
    purchases: List<Purchase>,
    withdrawals: List<WithdrawalRequest>,
    verificationFeeLrd: Long,
    isBusy: Boolean,
    onSeedCatalog: () -> Unit,
    onUpdateVerificationFee: (Long) -> Unit,
    onApprovePayment: (PaymentSubmission, String) -> Unit,
    onRejectPayment: (PaymentSubmission, String) -> Unit,
    onApproveWithdrawal: (WithdrawalRequest, String, String) -> Unit,
    onRejectWithdrawal: (WithdrawalRequest, String) -> Unit,
    onPublishMusic: (String, Artist, String, String, Long, Long, String, Boolean, Boolean) -> Unit,
    onDeleteMusic: (String) -> Unit,
    onPublishVideo: (String, Artist, String, String, Long, Long, String, Boolean) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onToggleArtistVerified: (String, Boolean) -> Unit,
    onCreatePromo: (String, String, String, ItemType, String, Long, String) -> Unit
) {
    var section by remember { mutableIntStateOf(0) }
    val sections = listOf("Overview", "Payments", "Withdrawals", "Catalog", "Users")

    var reviewPayment by remember { mutableStateOf<Pair<PaymentSubmission, Boolean>?>(null) } // true=approve
    var reviewWithdrawal by remember { mutableStateOf<Pair<WithdrawalRequest, Boolean>?>(null) }
    var showPublishSong by remember { mutableStateOf(false) }
    var showPublishVideo by remember { mutableStateOf(false) }
    var showCreatePromo by remember { mutableStateOf(false) }
    var showFeeDialog by remember { mutableStateOf(false) }

    val pendingPayments = payments.filter { it.status == PaymentStatus.PENDING.name }
    val approvedPayments = payments.filter { it.status == PaymentStatus.APPROVED.name }
    val rejectedPayments = payments.filter { it.status == PaymentStatus.REJECTED.name }
    val pendingWd = withdrawals.filter { it.status == PaymentStatus.PENDING.name }
    val completedWd = withdrawals.filter { it.status == PaymentStatus.APPROVED.name }

    val grossSales = purchases.sumOf { it.grossLrd }
    val platformEarn = purchases.sumOf { it.platformShareLrd }
    val artistEarn = purchases.sumOf { it.artistShareLrd }

    val totalArtists = profiles.count { it.role == UserRole.ARTIST.name }.coerceAtLeast(artists.size)
    val totalFans = profiles.count { it.role == UserRole.FAN.name }
    val totalPromoters = profiles.count { it.role == UserRole.PROMOTER.name }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Admin Dashboard", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                Text(
                    "Sole Platform Owner Console • Grand Kru Entertainment",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrandKruGreen
                )
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sections.forEachIndexed { idx, label ->
                    val badge = when (idx) {
                        1 -> if (pendingPayments.isNotEmpty()) " (${pendingPayments.size})" else ""
                        2 -> if (pendingWd.isNotEmpty()) " (${pendingWd.size})" else ""
                        else -> ""
                    }
                    FilterChip(
                        selected = section == idx,
                        onClick = { section = idx },
                        label = { Text("$label$badge", fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GrandKruGreen,
                            selectedLabelColor = ObsidianBlack
                        ),
                        modifier = Modifier.testTag("admin_tab_${label.lowercase()}")
                    )
                }
            }
        }

        when (section) {
            0 -> {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiMetricCard("Total Sales", formatLrd(grossSales), "${purchases.size} approved", GrandKruGreen, Modifier.weight(1f))
                        KpiMetricCard("Platform (40%)", formatLrd(platformEarn), "Owner share", PureWhite, Modifier.weight(1f))
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiMetricCard("Artist Share (60%)", formatLrd(artistEarn), "Credited", GrandKruGreen, Modifier.weight(1f))
                        KpiMetricCard("Pending Payments", "${pendingPayments.size}", "${approvedPayments.size} ok • ${rejectedPayments.size} rej", AmberPending, Modifier.weight(1f))
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiMetricCard("Withdrawals", "${pendingWd.size} pending", "${completedWd.size} paid", AmberPending, Modifier.weight(1f))
                        KpiMetricCard("Published Media", "${music.size + videos.size}", "${music.size} songs • ${videos.size} vids", PureWhite, Modifier.weight(1f))
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiMetricCard("Registered Users", "${profiles.size}", "$totalFans fans • $totalPromoters promo", PureWhite, Modifier.weight(1f))
                        KpiMetricCard("Total Artists", "$totalArtists", "${artists.count { it.verified }} verified", GrandKruGreen, Modifier.weight(1f))
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DeepEmeraldContainer,
                        border = BorderStroke(1.dp, GrandKruGreen.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Quick Setup & Actions", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Button(
                                onClick = onSeedCatalog,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Filled.AddCircle, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Seed Starter Catalog & MTN Numbers", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { showCreatePromo = true },
                                border = BorderStroke(1.dp, GrandKruGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Create Promo Opportunity", color = GrandKruGreen)
                            }
                            OutlinedButton(
                                onClick = { showFeeDialog = true },
                                border = BorderStroke(1.dp, BorderSubtle),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_verification_fee_button")
                            ) {
                                Icon(Icons.Filled.Verified, null, tint = GrandKruGreen, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Verified Badge Fee: ${formatLrd(verificationFeeLrd)}", color = PureWhite)
                            }
                        }
                    }
                }
            }

            1 -> {
                item { SectionHeader("Payment Verification Queue (${pendingPayments.size} Pending)") }
                if (payments.isEmpty()) {
                    item { Text("No payment submissions yet.", style = MaterialTheme.typography.bodySmall, color = MutedSilver) }
                } else {
                    items(payments, key = { it.id }) { pay ->
                        val isVerificationPay = pay.parsedType == ItemType.VERIFICATION
                        val artist60 = if (isVerificationPay) 0L else (pay.amountLrd * 60L) / 100L
                        val plat40 = pay.amountLrd - artist60
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (pay.status == "PENDING") AmberPending.copy(alpha = 0.6f) else BorderSubtle
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (isVerificationPay) {
                                            Icon(Icons.Filled.Verified, null, tint = GrandKruGreen, modifier = Modifier.size(18.dp))
                                        }
                                        Text(
                                            if (isVerificationPay) "Verified Badge • ${pay.artistName}" else pay.itemTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite
                                        )
                                    }
                                    StatusPill(pay.parsedStatus)
                                }
                                Text("${pay.buyerName} • ${formatLrd(pay.amountLrd)}", style = MaterialTheme.typography.bodyMedium, color = GrandKruGreen)
                                Text("TX Ref: ${pay.txReference} • Sender: ${pay.senderPhone}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily), color = PureWhite)
                                Text("Recipient: ${pay.momoRecipient}", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                Text(
                                    if (isVerificationPay) {
                                        "Badge fee: 100% Platform (${formatLrd(plat40)})"
                                    } else {
                                        "Split: Artist ${formatLrd(artist60)} (60%) • Admin ${formatLrd(plat40)} (40%)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSilver
                                )
                                Text(formatTimestamp(pay.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSilver)

                                if (pay.status == PaymentStatus.PENDING.name) {
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { reviewPayment = pay to true },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("approve_payment_${pay.id}")
                                        ) {
                                            Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Approve", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { reviewPayment = pay to false },
                                            enabled = !isBusy,
                                            border = BorderStroke(1.dp, ErrorCrimson),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("reject_payment_${pay.id}")
                                        ) {
                                            Icon(Icons.Filled.Close, null, tint = ErrorCrimson, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Reject", color = ErrorCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                item { SectionHeader("Artist Withdrawal Requests (${pendingWd.size} Pending)") }
                if (withdrawals.isEmpty()) {
                    item { Text("No withdrawal requests submitted yet.", style = MaterialTheme.typography.bodySmall, color = MutedSilver) }
                } else {
                    items(withdrawals, key = { it.id }) { wd ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, if (wd.status == "PENDING") AmberPending.copy(alpha = 0.6f) else BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${wd.artistName} • ${formatLrd(wd.amountLrd)}", style = MaterialTheme.typography.titleMedium, color = PureWhite, modifier = Modifier.weight(1f))
                                    StatusPill(wd.parsedStatus)
                                }
                                Text("${wd.parsedMethod.label} • ${wd.payoutPhone}", style = MaterialTheme.typography.bodySmall, color = GrandKruGreen)
                                Text(formatTimestamp(wd.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                if (wd.status == PaymentStatus.PENDING.name) {
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { reviewWithdrawal = wd to true },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) {
                                            Text("Mark Paid", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { reviewWithdrawal = wd to false },
                                            enabled = !isBusy,
                                            border = BorderStroke(1.dp, ErrorCrimson),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) {
                                            Text("Reject", color = ErrorCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showPublishSong = true },
                            enabled = artists.isNotEmpty() && !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("+ Publish Song", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showPublishVideo = true },
                            enabled = artists.isNotEmpty() && !isBusy,
                            border = BorderStroke(1.dp, GrandKruGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("+ Publish Video", color = GrandKruGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item { SectionHeader("Songs (${music.size})") }
                items(music, key = { it.id }) { t ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                Text("${t.artistName} • ${formatLrd(t.priceLrd)} • ${t.genre}", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                            }
                            IconButton(onClick = { onDeleteMusic(t.id) }) {
                                Icon(Icons.Filled.Delete, "Remove song", tint = ErrorCrimson)
                            }
                        }
                    }
                }
                item { SectionHeader("Music Videos (${videos.size})") }
                items(videos, key = { it.id }) { v ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(v.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                Text("${v.artistName} • ${formatLrd(v.priceLrd)} • ${v.genre}", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                            }
                            IconButton(onClick = { onDeleteVideo(v.id) }) {
                                Icon(Icons.Filled.Delete, "Remove video", tint = ErrorCrimson)
                            }
                        }
                    }
                }
            }

            4 -> {
                item { SectionHeader("Artists (${artists.size})") }
                items(artists, key = { it.id }) { artist ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(artist.stageName, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                Text("${artist.county} • ${artist.genre} • ${artist.totalSalesCount} sales", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                            }
                            IconButton(onClick = { onToggleArtistVerified(artist.id, !artist.verified) }) {
                                Icon(
                                    Icons.Filled.Verified,
                                    "Toggle verified",
                                    tint = if (artist.verified) GrandKruGreen else MutedSilver
                                )
                            }
                        }
                    }
                }
                item { SectionHeader("Registered Users (${profiles.size})") }
                items(profiles, key = { it.uid }) { user ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.displayName, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                Text(user.email, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                            }
                            RoleChip(user.parsedRole)
                        }
                    }
                }
            }
        }
    }

    // Payment Approve / Reject Dialog
    reviewPayment?.let { (pay, approve) ->
        var note by remember { mutableStateOf(if (approve) "MTN MoMo transfer verified." else "Reference not found in incoming MoMo history.") }
        AlertDialog(
            onDismissRequest = { reviewPayment = null },
            containerColor = RichSurface,
            title = { Text(if (approve) "Approve Payment?" else "Reject Payment?", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${pay.buyerName} • ${pay.itemTitle} (${formatLrd(pay.amountLrd)})", color = MutedSilver, style = MaterialTheme.typography.bodySmall)
                    Text("TX Ref: ${pay.txReference}", color = GrandKruGreen, style = MaterialTheme.typography.labelMedium)
                    if (approve) {
                        if (pay.parsedType == ItemType.VERIFICATION) {
                            Text(
                                "This atomically activates the green Verified Mark on ${pay.artistName}'s profile and records ${formatLrd(pay.amountLrd)} platform revenue.",
                                color = PureWhite,
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            val a60 = (pay.amountLrd * 60L) / 100L
                            Text("This atomically unlocks the download, credits ${formatLrd(a60)} to the artist wallet, and records ${formatLrd(pay.amountLrd - a60)} platform revenue.", color = PureWhite, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Admin Note") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (approve) onApprovePayment(pay, note) else onRejectPayment(pay, note)
                        reviewPayment = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (approve) GrandKruGreen else ErrorCrimson,
                        contentColor = if (approve) ObsidianBlack else PureWhite
                    )
                ) { Text(if (approve) "Confirm Approve" else "Confirm Reject", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { reviewPayment = null }) { Text("Cancel", color = MutedSilver) } }
        )
    }

    // Withdrawal Approve / Reject Dialog
    reviewWithdrawal?.let { (wd, approve) ->
        var settlementRef by remember { mutableStateOf("") }
        var note by remember { mutableStateOf(if (approve) "Settled via mobile money transfer." else "Unable to process payout.") }
        AlertDialog(
            onDismissRequest = { reviewWithdrawal = null },
            containerColor = RichSurface,
            title = { Text(if (approve) "Approve & Settle Payout?" else "Reject Withdrawal?", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${wd.artistName} • ${formatLrd(wd.amountLrd)} to ${wd.payoutPhone}", color = GrandKruGreen, style = MaterialTheme.typography.bodySmall)
                    if (approve) {
                        OutlinedTextField(value = settlementRef, onValueChange = { settlementRef = it }, label = { Text("Settlement Transaction Ref") }, modifier = Modifier.fillMaxWidth())
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Admin Note") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (approve) onApproveWithdrawal(wd, settlementRef, note) else onRejectWithdrawal(wd, note)
                        reviewWithdrawal = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (approve) GrandKruGreen else ErrorCrimson,
                        contentColor = if (approve) ObsidianBlack else PureWhite
                    )
                ) { Text(if (approve) "Confirm Paid" else "Confirm Reject", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { reviewWithdrawal = null }) { Text("Cancel", color = MutedSilver) } }
        )
    }

    if (showPublishSong && artists.isNotEmpty()) {
        PublishMediaSheet(
            isVideo = false,
            artists = artists,
            onDismiss = { showPublishSong = false },
            onPublish = { title, artist, genre, desc, price, duration, artKey, feat, pop ->
                onPublishMusic(title, artist, genre, desc, price, duration, artKey, feat, pop)
                showPublishSong = false
            }
        )
    }

    if (showPublishVideo && artists.isNotEmpty()) {
        PublishMediaSheet(
            isVideo = true,
            artists = artists,
            onDismiss = { showPublishVideo = false },
            onPublish = { title, artist, genre, desc, price, duration, artKey, feat, _ ->
                onPublishVideo(title, artist, genre, desc, price, duration, artKey, feat)
                showPublishVideo = false
            }
        )
    }

    if (showCreatePromo) {
        var title by remember { mutableStateOf("") }
        var artistName by remember { mutableStateOf(artists.firstOrNull()?.stageName ?: "Kru Prince") }
        var itemTitle by remember { mutableStateOf("") }
        var itemType by remember { mutableStateOf(ItemType.MUSIC) }
        var desc by remember { mutableStateOf("") }
        var budget by remember { mutableStateOf("2000") }
        var region by remember { mutableStateOf("Grand Kru & Monrovia") }
        val isPromoFormValid = title.isNotBlank() &&
            artistName.isNotBlank() &&
            itemTitle.isNotBlank() &&
            region.isNotBlank()
        ModalBottomSheet(onDismissRequest = { showCreatePromo = false }, containerColor = RichSurface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("New Promo Opportunity", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ItemType.MUSIC, ItemType.VIDEO).forEach { type ->
                        FilterChip(
                            selected = itemType == type,
                            onClick = { itemType = type },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandKruGreen,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Campaign Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = artistName, onValueChange = { artistName = it }, label = { Text("Artist Name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = itemTitle, onValueChange = { itemTitle = it }, label = { Text("Release Title *") }, placeholder = { Text("e.g. Barclayville Sunrise") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Target Region *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget (LRD)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Instructions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                if (!isPromoFormValid) {
                    Text(
                        "Enter campaign title, artist name, release title, and target region to post.",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberPending
                    )
                }
                Button(
                    onClick = {
                        onCreatePromo(
                            title.trim(),
                            artistName.trim(),
                            itemTitle.trim(),
                            itemType,
                            desc.trim(),
                            budget.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
                            region.trim()
                        )
                        showCreatePromo = false
                    },
                    enabled = isPromoFormValid && !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("post_promo_opportunity_button")
                ) { Text("Post Opportunity", fontWeight = FontWeight.Bold) }
            }
        }
    }

    if (showFeeDialog) {
        var feeStr by remember { mutableStateOf(verificationFeeLrd.toString()) }
        var feeError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showFeeDialog = false },
            containerColor = RichSurface,
            title = { Text("Set Verified Badge Fee", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "One-time MTN Mobile Money fee paid by artists to earn the green Verified Mark (100% platform revenue).",
                        color = MutedSilver,
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = feeStr,
                        onValueChange = { feeStr = it; feeError = null },
                        label = { Text("Fee (LRD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (feeError != null) {
                        Text(feeError!!, color = ErrorCrimson, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = feeStr.trim().toLongOrNull()
                        if (parsed == null || parsed !in 100L..500000L) {
                            feeError = "Enter an amount between 100 and 500,000 LRD."
                        } else {
                            onUpdateVerificationFee(parsed)
                            showFeeDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack)
                ) { Text("Save Fee", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showFeeDialog = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PublishMediaSheet(
    isVideo: Boolean,
    artists: List<Artist>,
    onDismiss: () -> Unit,
    onPublish: (String, Artist, String, String, Long, Long, String, Boolean, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedArtist by remember { mutableStateOf(artists.first()) }
    var genre by remember { mutableStateOf("Afrobeats") }
    var desc by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf(if (isVideo) "250" else "100") }
    var artKey by remember { mutableStateOf(if (isVideo) "coastal_vibe" else "kru_roots") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = RichSurface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (isVideo) "Publish Official Music Video" else "Publish Official Song", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
            val colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GrandKruGreen, unfocusedBorderColor = BorderSubtle, focusedLabelColor = GrandKruGreen)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, colors = colors, modifier = Modifier.fillMaxWidth())
            Text("Artist", style = MaterialTheme.typography.labelLarge, color = PureWhite)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                artists.forEach { a ->
                    FilterChip(
                        selected = selectedArtist.id == a.id,
                        onClick = { selectedArtist = a },
                        label = { Text(a.stageName) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GrandKruGreen, selectedLabelColor = ObsidianBlack)
                    )
                }
            }
            Text("Genre", style = MaterialTheme.typography.labelLarge, color = PureWhite)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MUSIC_GENRES.filter { it != "All" }.forEach { g ->
                    FilterChip(
                        selected = genre == g,
                        onClick = { genre = g },
                        label = { Text(g) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GrandKruGreen, selectedLabelColor = ObsidianBlack)
                    )
                }
            }
            Text("Artwork Style", style = MaterialTheme.typography.labelLarge, color = PureWhite)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("kru_roots" to "Kru Roots", "monrovia_nights" to "Monrovia Nights", "coastal_vibe" to "Coastal Fire", "hero_stage" to "Live Stage").forEach { (k, lbl) ->
                    FilterChip(selected = artKey == k, onClick = { artKey = k }, label = { Text(lbl) })
                }
            }
            OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Price (LRD)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = colors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, colors = colors, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onPublish(
                        title,
                        selectedArtist,
                        genre,
                        desc,
                        priceStr.trim().toLongOrNull()?.coerceIn(1L, 500000L) ?: 100L,
                        if (isVideo) 240L else 195L,
                        artKey,
                        true,
                        true
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(if (isVideo) "Publish Video" else "Publish Song", fontWeight = FontWeight.Bold)
            }
        }
    }
}
