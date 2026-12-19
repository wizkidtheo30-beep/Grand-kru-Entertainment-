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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.Artist
import com.example.model.PromoActivity
import com.example.model.PromoOpportunity
import com.example.model.formatLrd
import com.example.model.formatTimestamp
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichSurface
import com.example.ui.theme.SurfaceElevated

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromoterHubScreen(
    artists: List<Artist>,
    opportunities: List<PromoOpportunity>,
    activities: List<PromoActivity>,
    isBusy: Boolean,
    onLogActivity: (opp: PromoOpportunity, channel: String, note: String, reach: Long) -> Unit,
    onArtistClick: (Artist) -> Unit
) {
    var selectedOppForLog by remember { mutableStateOf<PromoOpportunity?>(null) }
    val totalReach = activities.sumOf { it.reachCount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Promoter Hub", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                Text(
                    text = "Discover Liberian artists & track approved promotional campaigns",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard("Open Campaigns", "${opportunities.size}", "Admin approved", GrandKruGreen, Modifier.weight(1f))
                KpiMetricCard("Total Reach", "$totalReach", "${activities.size} logged drops", AmberPending, Modifier.weight(1f))
            }
        }

        item { SectionHeader("Approved Promo Opportunities") }
        if (opportunities.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Filled.Campaign,
                    title = "No active opportunities yet",
                    message = "Administrator-approved promotional campaigns across Liberia will appear here."
                )
            }
        } else {
            items(opportunities, key = { it.id }) { opp ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(opp.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, modifier = Modifier.weight(1f))
                            Surface(shape = RoundedCornerShape(50.dp), color = DeepEmeraldContainer) {
                                Text(
                                    opp.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GrandKruGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text("${opp.artistName} • ${opp.itemTitle} • ${opp.region}", style = MaterialTheme.typography.bodySmall, color = GrandKruGreen)
                        Text(opp.description, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Budget: ${formatLrd(opp.budgetLrd)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                color = AmberPending
                            )
                            Button(
                                onClick = { selectedOppForLog = opp },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GrandKruGreen,
                                    contentColor = ObsidianBlack
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Log Activity", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item { SectionHeader("Discover Artists") }
        items(artists, key = { it.id }) { artist ->
            Surface(
                onClick = { onArtistClick(artist) },
                shape = RoundedCornerShape(14.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(artist.stageName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            if (artist.verified) {
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Filled.Verified, null, tint = GrandKruGreen)
                            }
                        }
                        Text("${artist.genre} • ${artist.county} County", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                    Surface(shape = RoundedCornerShape(50.dp), color = AmberContainer) {
                        Text(
                            "${artist.totalSalesCount} sales",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberPending,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        item { SectionHeader("My Logged Activities") }
        if (activities.isEmpty()) {
            item {
                Text("Log radio spins, DJ sets, social posts, or street promos above.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
            }
        } else {
            items(activities, key = { it.id }) { act ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(act.channel, style = MaterialTheme.typography.titleSmall, color = GrandKruGreen)
                            Text("${act.reachCount} reach", style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily), color = PureWhite)
                        }
                        Text(act.opportunityTitle, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                        if (act.note.isNotBlank()) Text(act.note, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        Text(formatTimestamp(act.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                    }
                }
            }
        }
    }

    selectedOppForLog?.let { opp ->
        var channel by remember { mutableStateOf("Radio Spin") }
        var note by remember { mutableStateOf("") }
        var reachStr by remember { mutableStateOf("250") }

        ModalBottomSheet(
            onDismissRequest = { selectedOppForLog = null },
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
                Text("Log Promotion Activity", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                Text(opp.title, style = MaterialTheme.typography.bodySmall, color = GrandKruGreen)
                val colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GrandKruGreen,
                    unfocusedBorderColor = BorderSubtle,
                    focusedLabelColor = GrandKruGreen
                )
                OutlinedTextField(value = channel, onValueChange = { channel = it }, label = { Text("Channel (Radio, Club, WhatsApp, TikTok)") }, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reachStr, onValueChange = { reachStr = it }, label = { Text("Estimated Reach") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Notes / Location") }, minLines = 2, colors = colors, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onLogActivity(opp, channel, note, reachStr.toLongOrNull() ?: 0L)
                        selectedOppForLog = null
                    },
                    enabled = !isBusy && channel.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save Promo Activity", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
