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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.ArtistWallet
import com.example.model.MIN_WITHDRAWAL_LRD
import com.example.model.MusicTrack
import com.example.model.PaymentStatus
import com.example.model.PaymentSubmission
import com.example.model.PayoutMethod
import com.example.model.Purchase
import com.example.model.UserProfile
import com.example.model.VideoRelease
import com.example.model.WalletTransaction
import com.example.model.WithdrawalRequest
import com.example.model.formatLrd
import com.example.model.formatTimestamp
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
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
fun ArtistStudioScreen(
    profile: UserProfile,
    artist: Artist?,
    verificationFeeLrd: Long,
    latestVerificationPayment: PaymentSubmission?,
    wallet: ArtistWallet?,
    transactions: List<WalletTransaction>,
    withdrawals: List<WithdrawalRequest>,
    sales: List<Purchase>,
    myTracks: List<MusicTrack>,
    myVideos: List<VideoRelease>,
    isBusy: Boolean,
    onPayForVerification: (Artist) -> Unit,
    onRequestWithdrawal: (amountLrd: Long, method: PayoutMethod, phone: String) -> Unit
) {
    var showWithdrawSheet by remember { mutableStateOf(false) }
    val isVerified = artist?.verified == true
    val isVerificationPending = latestVerificationPayment?.status == PaymentStatus.PENDING.name
    val isVerificationRejected = latestVerificationPayment?.status == PaymentStatus.REJECTED.name

    val available = wallet?.availableBalanceLrd ?: 0L
    val totalEarned = wallet?.totalEarnedLrd ?: 0L
    val withdrawn = wallet?.withdrawnLrd ?: 0L
    val pendingWd = withdrawals.filter { it.status == "PENDING" }.sumOf { it.amountLrd }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Artist Studio", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                Text(
                    text = "60% artist revenue share • Minimum withdrawal: ${formatLrd(MIN_WITHDRAWAL_LRD)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrandKruGreen
                )
            }
        }

        // Wallet Balance Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DeepEmeraldContainer,
                border = BorderStroke(1.dp, GrandKruGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalanceWallet, null, tint = GrandKruGreen, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AVAILABLE WALLET BALANCE", style = MaterialTheme.typography.labelSmall, color = GrandKruGreen)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = formatLrd(available),
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                        color = PureWhite
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { showWithdrawSheet = true },
                        enabled = available >= MIN_WITHDRAWAL_LRD && !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GrandKruGreen,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("request_withdrawal_button")
                    ) {
                        Icon(Icons.Filled.ArrowDownward, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (available >= MIN_WITHDRAWAL_LRD)
                                "Request Withdrawal (MTN / Orange)"
                            else
                                "Need ${formatLrd(MIN_WITHDRAWAL_LRD)} min to withdraw",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard("Total Earned", formatLrd(totalEarned), "60% share", GrandKruGreen, Modifier.weight(1f))
                KpiMetricCard("Withdrawn", formatLrd(withdrawn), "Paid out", PureWhite, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard("Pending Payouts", formatLrd(pendingWd), "In review", AmberPending, Modifier.weight(1f))
                KpiMetricCard("Approved Sales", "${sales.size}", "${myTracks.size} songs • ${myVideos.size} vids", GrandKruGreen, Modifier.weight(1f))
            }
        }

        // Verified Artist Badge Card
        if (artist != null) {
            item {
                val borderColor = when {
                    isVerified -> GrandKruGreen.copy(alpha = 0.65f)
                    isVerificationPending -> AmberPending.copy(alpha = 0.55f)
                    else -> BorderSubtle
                }
                val bgColor = when {
                    isVerified -> DeepEmeraldContainer
                    isVerificationPending -> AmberContainer
                    else -> SurfaceElevated
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verified_badge_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified Artist Badge",
                                tint = when {
                                    isVerified -> GrandKruGreen
                                    isVerificationPending -> AmberPending
                                    else -> MutedSilver
                                },
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        isVerified -> "Verified Artist"
                                        isVerificationPending -> "Verification Under Review"
                                        else -> "Get Verified Mark"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = when {
                                        isVerified -> "Your green check mark is active across the marketplace."
                                        isVerificationPending -> "TX Ref: ${latestVerificationPayment?.txReference.orEmpty()} • Awaiting admin approval"
                                        else -> "Stand out to fans & promoters with the official green check mark."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isVerificationPending) AmberPending else MutedSilver
                                )
                            }
                        }

                        if (!isVerified && !isVerificationPending) {
                            if (isVerificationRejected && !latestVerificationPayment?.adminNote.isNullOrBlank()) {
                                Text(
                                    text = "Last request declined: ${latestVerificationPayment?.adminNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ErrorCrimson
                                )
                            }
                            Button(
                                onClick = { onPayForVerification(artist) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GrandKruGreen,
                                    contentColor = ObsidianBlack
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pay_verified_badge_button")
                            ) {
                                Icon(Icons.Filled.Verified, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Pay ${formatLrd(verificationFeeLrd)} for Verified Badge",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "One-time MTN Mobile Money payment • Manually verified by admin.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, null, tint = GrandKruGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Official songs and music videos are uploaded and published exclusively by the Grand Kru Entertainment administrator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
            }
        }

        // Withdrawal History
        item { SectionHeader("Withdrawal History") }
        if (withdrawals.isEmpty()) {
            item {
                Text(
                    "No withdrawal requests submitted yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(withdrawals, key = { it.id }) { wd ->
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
                            Text(
                                formatLrd(wd.amountLrd),
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                color = PureWhite
                            )
                            StatusPill(wd.parsedStatus)
                        }
                        Text("${wd.parsedMethod.label} • ${wd.payoutPhone}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        if (!wd.settlementRef.isNullOrBlank()) {
                            Text("Settlement Ref: ${wd.settlementRef}", style = MaterialTheme.typography.labelSmall, color = GrandKruGreen)
                        }
                        if (!wd.adminNote.isNullOrBlank()) {
                            Text("Note: ${wd.adminNote}", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                        }
                        Text(formatTimestamp(wd.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                    }
                }
            }
        }

        // Wallet Ledger
        item { SectionHeader("Wallet Transactions") }
        if (transactions.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Filled.Paid,
                    title = "No earnings recorded yet",
                    message = "Pending or rejected payments never credit your wallet. Approved purchases automatically credit 60% of the listed LRD price."
                )
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                val isCredit = tx.type == "SALE_CREDIT" || tx.type == "WITHDRAWAL_REFUND"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.description, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                            Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                        }
                        Text(
                            text = "${if (isCredit) "+" else "-"}${formatLrd(tx.amountLrd)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                            color = if (isCredit) GrandKruGreen else ErrorCrimson
                        )
                    }
                }
            }
        }
    }

    if (showWithdrawSheet) {
        var amountStr by remember { mutableStateOf(MIN_WITHDRAWAL_LRD.toString()) }
        var method by remember { mutableStateOf(PayoutMethod.MTN_MOMO) }
        var phone by remember { mutableStateOf(profile.phone.orEmpty()) }
        var error by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showWithdrawSheet = false },
            containerColor = RichSurface,
            contentColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Request Artist Withdrawal", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                Text("Available: ${formatLrd(available)} • Min: ${formatLrd(MIN_WITHDRAWAL_LRD)}", style = MaterialTheme.typography.bodySmall, color = GrandKruGreen)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PayoutMethod.entries.forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandKruGreen,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                val colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GrandKruGreen,
                    unfocusedBorderColor = BorderSubtle,
                    focusedLabelColor = GrandKruGreen
                )
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it; error = null },
                    label = { Text("Amount (LRD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    label = { Text("Your ${method.label} Number") },
                    placeholder = { Text("+231 88X XXX XXX") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (error != null) {
                    Text(error!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        val amt = amountStr.trim().toLongOrNull() ?: 0L
                        when {
                            amt < MIN_WITHDRAWAL_LRD -> error = "Minimum withdrawal is $MIN_WITHDRAWAL_LRD LRD."
                            amt > available -> error = "Amount exceeds your available balance (${formatLrd(available)})."
                            phone.trim().length < 6 -> error = "Enter a valid payout phone number."
                            else -> {
                                onRequestWithdrawal(amt, method, phone.trim())
                                showWithdrawSheet = false
                            }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Submit Withdrawal Request", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
