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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.model.LIBERIA_COUNTIES
import com.example.model.MUSIC_GENRES
import com.example.model.PlatformSettings
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.BrandMarkBadge
import com.example.ui.components.CopyablePhoneRow
import com.example.ui.components.RoleChip
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OrangeDisabled
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceElevated

@Composable
fun ProfileScreen(
    profile: UserProfile,
    settings: PlatformSettings,
    isAdmin: Boolean,
    isBusy: Boolean,
    onCopied: (String) -> Unit,
    onSave: (displayName: String, county: String, phone: String, bio: String, genre: String, org: String) -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember(profile.uid) { mutableStateOf(profile.displayName) }
    var county by remember(profile.uid) { mutableStateOf(profile.county ?: "Grand Kru") }
    var phone by remember(profile.uid) { mutableStateOf(profile.phone.orEmpty()) }
    var bio by remember(profile.uid) { mutableStateOf(profile.bio.orEmpty()) }
    var genre by remember { mutableStateOf("Afrobeats") }
    var org by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GrandKruGreen,
        unfocusedBorderColor = BorderSubtle,
        focusedLabelColor = GrandKruGreen,
        cursorColor = GrandKruGreen
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandMarkBadge(size = 54.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.displayName, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        Spacer(Modifier.height(6.dp))
                        RoleChip(if (isAdmin) UserRole.ADMIN else profile.parsedRole)
                    }
                }
            }
        }

        item { SectionHeader("Edit Profile") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text(if (profile.parsedRole == UserRole.ARTIST) "Stage Name" else "Display Name") },
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("MTN / Orange Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("County", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LIBERIA_COUNTIES.forEach { c ->
                        FilterChip(
                            selected = county == c,
                            onClick = { county = c },
                            label = { Text(c) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GrandKruGreen,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
                if (profile.parsedRole == UserRole.ARTIST) {
                    Text("Primary Genre", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MUSIC_GENRES.filter { it != "All" }.forEach { g ->
                            FilterChip(
                                selected = genre == g,
                                onClick = { genre = g },
                                label = { Text(g) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GrandKruGreen,
                                    selectedLabelColor = ObsidianBlack
                                )
                            )
                        }
                    }
                }
                if (profile.parsedRole == UserRole.PROMOTER) {
                    OutlinedTextField(
                        value = org,
                        onValueChange = { org = it },
                        label = { Text("Media / Brand Organization") },
                        colors = fieldColors,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Biography") },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSave(displayName, county, phone, bio, genre, org) },
                    enabled = !isBusy && displayName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_button")
                ) {
                    Icon(Icons.Filled.Save, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            }
        }

        item { SectionHeader("Official Payment Numbers (LRD)") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CopyablePhoneRow(
                    label = "MTN Mobile Money Number 1",
                    phoneNumber = settings.mtnNumberOne,
                    onCopied = onCopied
                )
                CopyablePhoneRow(
                    label = "MTN Mobile Money Number 2",
                    phoneNumber = settings.mtnNumberTwo,
                    onCopied = onCopied
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, null, tint = OrangeDisabled, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Orange Money is prepared for future integration and remains disabled until configured.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, ErrorCrimson),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = ErrorCrimson)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = ErrorCrimson, fontWeight = FontWeight.Bold)
            }
        }
    }
}
