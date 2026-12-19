package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.model.LIBERIA_COUNTIES
import com.example.model.MUSIC_GENRES
import com.example.model.UserRole
import com.example.ui.components.BrandMarkBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceElevated

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        // Let the initial SurfaceSyncGroup window transaction finish cleanly before Play Services IPC
        withFrameNanos { }
        delay(600L)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        AsyncImage(
            model = R.drawable.img_hero_stage,
            contentDescription = "Grand Kru concert stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianBlack.copy(alpha = 0.52f),
                            0.42f to ObsidianBlack.copy(alpha = 0.72f),
                            0.72f to ObsidianBlack.copy(alpha = 0.94f),
                            1.0f to ObsidianBlack
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                BrandMarkBadge(size = 42.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "GRAND KRU",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Text(
                        text = "ENTERTAINMENT • LIBERIA",
                        style = MaterialTheme.typography.labelSmall,
                        color = GrandKruGreen
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = DeepEmeraldContainer.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, GrandKruGreen.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = GrandKruGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "MUSIC • VIDEOS • LRD MARKETPLACE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GrandKruGreen
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Liberia's Home for Music & Video",
                    style = MaterialTheme.typography.displaySmall,
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Stream previews, support Liberian artists with 60% revenue sharing, and purchase official releases with verified MTN Mobile Money in LRD.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedSilver,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeaturePill(Icons.Filled.Verified, "60% Artist Share", Modifier.weight(1f))
                    FeaturePill(Icons.Filled.Shield, "Admin Verified", Modifier.weight(1f))
                }

                Spacer(Modifier.height(24.dp))
                if (errorMsg != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ErrorContainer,
                        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorCrimson,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        isLoading = true
                        errorMsg = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMsg = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GrandKruGreen,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = ObsidianBlack,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "Sign in with Google",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Secure sign-in for Fans, Artists, Promoters & Platform Owner",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FeaturePill(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceElevated.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = GrandKruGreen, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.labelLarge, color = PureWhite, maxLines = 1)
        }
    }
}

@Composable
fun OnboardingScreen(
    isOwnerAdmin: Boolean,
    initialName: String,
    isBusy: Boolean,
    onComplete: (
        role: UserRole,
        displayName: String,
        county: String,
        phone: String,
        bio: String,
        genre: String,
        organization: String
    ) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedRole by remember { mutableStateOf(if (isOwnerAdmin) UserRole.ADMIN else UserRole.FAN) }
    var displayName by remember { mutableStateOf(initialName) }
    var selectedCounty by remember { mutableStateOf("Grand Kru") }
    var phone by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("Afrobeats") }
    var organization by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GrandKruGreen,
        unfocusedBorderColor = BorderSubtle,
        focusedLabelColor = GrandKruGreen,
        cursorColor = GrandKruGreen
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
            .widthIn(max = 600.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandMarkBadge(size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Complete Your Account", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                Text("Grand Kru Entertainment • Liberia", style = MaterialTheme.typography.bodySmall, color = GrandKruGreen)
            }
        }

        Spacer(Modifier.height(20.dp))
        if (isOwnerAdmin) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DeepEmeraldContainer,
                border = BorderStroke(1.dp, GrandKruGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Verified, null, tint = GrandKruGreen, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Platform Owner Verified", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text(
                            "Your verified Google account is assigned as the sole Administrator.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                }
            }
        } else {
            Text("Choose your account type", style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Spacer(Modifier.height(4.dp))
            Text(
                "Administrator access is strictly reserved for the platform owner.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver
            )
            Spacer(Modifier.height(10.dp))
            val publicRoles = listOf(
                Triple(UserRole.FAN, Icons.Filled.Headphones, "Browse, preview, purchase & download songs/videos"),
                Triple(UserRole.ARTIST, Icons.Filled.Mic, "Showcase profile, track 60% earnings & request payouts"),
                Triple(UserRole.PROMOTER, Icons.Filled.Campaign, "Discover artists & track promotional campaigns")
            )
            publicRoles.forEach { (role, icon, desc) ->
                val active = selectedRole == role
                Surface(
                    onClick = { selectedRole = role },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) DeepEmeraldContainer else SurfaceElevated,
                    border = BorderStroke(1.dp, if (active) GrandKruGreen else BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .testTag("role_option_${role.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, null, tint = if (active) GrandKruGreen else MutedSilver, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(role.label, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        }
                        if (active) {
                            Icon(Icons.Filled.CheckCircle, null, tint = GrandKruGreen)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it; errorMsg = null },
            label = { Text(if (selectedRole == UserRole.ARTIST) "Stage / Artist Name" else "Full Name") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_name_input")
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("MTN / Orange Phone (Optional)") },
            placeholder = { Text("+231 88X XXX XXX") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        Text("County in Liberia", style = MaterialTheme.typography.titleSmall, color = PureWhite)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LIBERIA_COUNTIES.forEach { county ->
                FilterChip(
                    selected = selectedCounty == county,
                    onClick = { selectedCounty = county },
                    label = { Text(county) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GrandKruGreen,
                        selectedLabelColor = ObsidianBlack
                    )
                )
            }
        }

        if (selectedRole == UserRole.ARTIST) {
            Spacer(Modifier.height(12.dp))
            Text("Primary Genre", style = MaterialTheme.typography.titleSmall, color = PureWhite)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MUSIC_GENRES.filter { it != "All" }.forEach { genre ->
                    FilterChip(
                        selected = selectedGenre == genre,
                        onClick = { selectedGenre = genre },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GrandKruGreen,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }
        }

        if (selectedRole == UserRole.PROMOTER) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = organization,
                onValueChange = { organization = it },
                label = { Text("Brand / Media Organization") },
                placeholder = { Text("e.g. Grand Kru Vibes Media") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("Short Bio (Optional)") },
            minLines = 2,
            maxLines = 4,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg != null) {
            Spacer(Modifier.height(8.dp))
            Text(errorMsg!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = {
                if (displayName.trim().length < 2) {
                    errorMsg = "Please enter your name (at least 2 characters)."
                } else {
                    onComplete(selectedRole, displayName, selectedCounty, phone, bio, selectedGenre, organization)
                }
            },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = GrandKruGreen, contentColor = ObsidianBlack),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("onboarding_continue_button")
        ) {
            if (isBusy) CircularProgressIndicator(Modifier.size(22.dp), ObsidianBlack, strokeWidth = 2.dp)
            else Text("Enter Grand Kru Entertainment", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))
        Surface(
            onClick = onSignOut,
            shape = RoundedCornerShape(12.dp),
            color = ObsidianBlack,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("Use a different Google account", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
            }
        }
    }
}
