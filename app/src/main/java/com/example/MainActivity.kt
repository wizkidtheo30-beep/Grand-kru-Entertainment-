package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GrandKruAdminRepository
import com.example.data.GrandKruRepository
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.model.DownloadEntitlement
import com.example.model.ItemType
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.model.artistVerificationSelection
import com.example.ui.MainViewModel
import com.example.ui.ProfileGateState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FullPlayerSheet
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.MtnPaymentSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ArtistDetailSheet
import com.example.ui.screens.ArtistStudioScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.FanLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PromoterHubScreen
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.GrandKruGreen
import com.example.ui.theme.GrandKruTheme
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichSurface
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(RichSurface.toArgb())
        )
        setContent {
            GrandKruTheme {
                AppNavigation()
            }
        }
    }
}

private enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    CATALOG("catalog", "Market", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    LIBRARY("library", "Library", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic),
    STUDIO("studio", "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    PROMO("promo", "Promo", Icons.Filled.Campaign, Icons.Outlined.Campaign),
    ADMIN("admin", "Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
    PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedRoot(
                currentUserId = user.uid,
                googleDisplayName = user.displayName.orEmpty()
            )
        }
    }
}

@Composable
private fun AuthenticatedRoot(
    currentUserId: String,
    googleDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val vm: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = GrandKruRepository(db),
                    adminRepository = GrandKruAdminRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.toastMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val doSignOut: () -> Unit = {
        vm.dismissPlayer()
        signOutUser(credentialManager, scope)
    }

    when (val state = profileState) {
        ProfileGateState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GrandKruGreen)
            }
        }

        is ProfileGateState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                EmptyStatePanel(
                    icon = Icons.Filled.AdminPanelSettings,
                    title = "Account Load Error",
                    message = state.message
                )
            }
        }

        ProfileGateState.NeedsOnboarding -> {
            Scaffold(
                containerColor = ObsidianBlack,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { inner ->
                Box(modifier = Modifier.padding(inner)) {
                    OnboardingScreen(
                        isOwnerAdmin = vm.isAdminAccount,
                        initialName = googleDisplayName,
                        isBusy = busy,
                        onComplete = vm::completeOnboarding,
                        onSignOut = doSignOut
                    )
                }
            }
        }

        is ProfileGateState.Ready -> {
            GrandKruMainShell(
                profile = state.profile,
                vm = vm,
                snackbarHostState = snackbarHostState,
                onSignOut = doSignOut
            )
        }
    }
}

@Composable
private fun GrandKruMainShell(
    profile: UserProfile,
    vm: MainViewModel,
    snackbarHostState: SnackbarHostState,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val artists by vm.artists.collectAsStateWithLifecycle()
    val music by vm.music.collectAsStateWithLifecycle()
    val videos by vm.videos.collectAsStateWithLifecycle()
    val entitlements by vm.myEntitlements.collectAsStateWithLifecycle()
    val myPayments by vm.myPayments.collectAsStateWithLifecycle()
    val myWallet by vm.myWallet.collectAsStateWithLifecycle()
    val walletTx by vm.myWalletTransactions.collectAsStateWithLifecycle()
    val myWithdrawals by vm.myWithdrawals.collectAsStateWithLifecycle()
    val artistPurchases by vm.artistPurchases.collectAsStateWithLifecycle()
    val promoOpps by vm.promoOpportunities.collectAsStateWithLifecycle()
    val promoActs by vm.promoActivities.collectAsStateWithLifecycle()
    val adminProfiles by vm.adminProfiles.collectAsStateWithLifecycle()
    val adminPayments by vm.adminPayments.collectAsStateWithLifecycle()
    val adminPurchases by vm.adminPurchases.collectAsStateWithLifecycle()
    val adminWithdrawals by vm.adminWithdrawals.collectAsStateWithLifecycle()

    val playerState by vm.playerState.collectAsStateWithLifecycle()
    val checkoutItem by vm.checkoutItem.collectAsStateWithLifecycle()
    val showFullPlayer by vm.showFullPlayer.collectAsStateWithLifecycle()
    val selectedArtist by vm.selectedArtist.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedGenre by vm.selectedGenre.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()

    val role = if (vm.isAdminAccount) UserRole.ADMIN else profile.parsedRole
    val tabs = remember(role) {
        buildList {
            add(MainTab.HOME)
            add(MainTab.CATALOG)
            when (role) {
                UserRole.ARTIST -> add(MainTab.STUDIO)
                UserRole.PROMOTER -> add(MainTab.PROMO)
                UserRole.ADMIN -> add(MainTab.ADMIN)
                UserRole.FAN -> add(MainTab.LIBRARY)
            }
            add(MainTab.PROFILE)
        }
    }

    var activeTabName by rememberSaveable { mutableStateOf(MainTab.HOME.name) }
    val activeTab = tabs.firstOrNull { it.name == activeTabName } ?: MainTab.HOME

    BackHandler(enabled = activeTab != MainTab.HOME) {
        activeTabName = MainTab.HOME.name
    }

    val hasEntitlement: (ItemType, String) -> Boolean = remember(entitlements) {
        { type, id -> entitlements.any { it.itemType == type.name && it.itemId == id } }
    }
    val hasPending: (ItemType, String) -> Boolean = remember(myPayments) {
        { type, id -> myPayments.any { it.itemType == type.name && it.itemId == id && it.status == "PENDING" } }
    }

    val shareEntitlementReceipt: (DownloadEntitlement) -> Unit = { ent ->
        val receipt = "Grand Kru Entertainment — Verified Download License\n" +
            "Item: ${ent.itemTitle} (${ent.itemType})\n" +
            "Artist: ${ent.artistName}\n" +
            "Entitlement ID: ${ent.id}\n" +
            "Purchase ID: ${ent.purchaseId}\n" +
            "Status: Admin Verified & Unlocked"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Grand Kru Download License - ${ent.itemTitle}")
            putExtra(Intent.EXTRA_TEXT, receipt)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Export Verified License"))
        vm.emitMessage("Verified download license ready for \"${ent.itemTitle}\".")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        val isExpanded = maxWidth >= 600.dp

        val mainContent: @Composable (Modifier) -> Unit = { mod ->
            Column(modifier = mod.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        MainTab.HOME -> HomeScreen(
                            profile = profile,
                            artists = artists,
                            music = music,
                            videos = videos,
                            playerState = playerState,
                            isAdmin = vm.isAdminAccount,
                            isBusy = busy,
                            hasEntitlement = hasEntitlement,
                            hasPending = hasPending,
                            onPlay = vm::playPreview,
                            onBuy = vm::openCheckout,
                            onArtistClick = vm::openArtist,
                            onExploreCatalog = { activeTabName = MainTab.CATALOG.name },
                            onSeedCatalog = vm::seedStarterCatalog
                        )

                        MainTab.CATALOG -> CatalogScreen(
                            music = music,
                            videos = videos,
                            searchQuery = searchQuery,
                            selectedGenre = selectedGenre,
                            playerState = playerState,
                            onSearchChange = vm::setSearchQuery,
                            onGenreChange = vm::setSelectedGenre,
                            hasEntitlement = hasEntitlement,
                            hasPending = hasPending,
                            onPlay = vm::playPreview,
                            onBuy = vm::openCheckout
                        )

                        MainTab.LIBRARY -> FanLibraryScreen(
                            entitlements = entitlements,
                            payments = myPayments,
                            music = music,
                            videos = videos,
                            onPlayUnlocked = { item ->
                                vm.playPreview(item)
                                vm.openFullPlayer()
                            },
                            onDownloadReceipt = shareEntitlementReceipt
                        )

                        MainTab.STUDIO -> {
                            val myArtist = artists.firstOrNull { it.ownerId == profile.uid || it.id == profile.uid }
                            val latestVerification = myPayments.firstOrNull {
                                it.itemType == ItemType.VERIFICATION.name &&
                                    (myArtist == null || it.artistId == myArtist.id)
                            }
                            ArtistStudioScreen(
                                profile = profile,
                                artist = myArtist,
                                verificationFeeLrd = settings.verificationFeeLrd,
                                latestVerificationPayment = latestVerification,
                                wallet = myWallet,
                                transactions = walletTx,
                                withdrawals = myWithdrawals,
                                sales = artistPurchases,
                                myTracks = music.filter { it.artistOwnerId == profile.uid },
                                myVideos = videos.filter { it.artistOwnerId == profile.uid },
                                isBusy = busy,
                                onPayForVerification = { a ->
                                    vm.openCheckout(artistVerificationSelection(a, settings.verificationFeeLrd))
                                },
                                onRequestWithdrawal = { amt, method, phone ->
                                    vm.requestWithdrawal(profile.displayName, amt, method, phone)
                                }
                            )
                        }

                        MainTab.PROMO -> PromoterHubScreen(
                            artists = artists,
                            opportunities = promoOpps,
                            activities = promoActs,
                            isBusy = busy,
                            onLogActivity = { opp, channel, note, reach ->
                                vm.logPromoActivity(profile.displayName, opp, channel, note, reach)
                            },
                            onArtistClick = vm::openArtist
                        )

                        MainTab.ADMIN -> AdminDashboardScreen(
                            profiles = adminProfiles,
                            artists = artists,
                            music = music,
                            videos = videos,
                            payments = adminPayments,
                            purchases = adminPurchases,
                            withdrawals = adminWithdrawals,
                            verificationFeeLrd = settings.verificationFeeLrd,
                            isBusy = busy,
                            onSeedCatalog = vm::seedStarterCatalog,
                            onUpdateVerificationFee = vm::updateVerificationFee,
                            onApprovePayment = vm::approvePayment,
                            onRejectPayment = vm::rejectPayment,
                            onApproveWithdrawal = vm::approveWithdrawal,
                            onRejectWithdrawal = vm::rejectWithdrawal,
                            onPublishMusic = vm::publishMusic,
                            onDeleteMusic = vm::deleteMusic,
                            onPublishVideo = vm::publishVideo,
                            onDeleteVideo = vm::deleteVideo,
                            onToggleArtistVerified = vm::toggleArtistVerified,
                            onCreatePromo = vm::createPromoOpportunity
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            profile = profile,
                            settings = settings,
                            isAdmin = vm.isAdminAccount,
                            isBusy = busy,
                            onCopied = vm::emitMessage,
                            onSave = { name, county, phone, bio, genre, org ->
                                vm.updateProfile(name, county, phone, bio, role, genre, org)
                            },
                            onSignOut = onSignOut
                        )
                    }
                }
                if (playerState.activeItem != null) {
                    MiniPlayerBar(
                        state = playerState,
                        onExpand = vm::openFullPlayer,
                        onTogglePlay = vm::togglePlayPause,
                        onDismiss = vm::dismissPlayer
                    )
                }
            }
        }

        if (isExpanded) {
            Scaffold(
                containerColor = ObsidianBlack,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { inner ->
                Row(modifier = Modifier.fillMaxSize().padding(inner)) {
                    NavigationRail(containerColor = RichSurface, contentColor = PureWhite) {
                        tabs.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTabName = tab.name },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GrandKruGreen,
                                    selectedTextColor = GrandKruGreen,
                                    indicatorColor = DeepEmeraldContainer,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                    mainContent(Modifier.weight(1f))
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianBlack,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = RichSurface, tonalElevation = 0.dp) {
                        tabs.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTabName = tab.name },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = GrandKruGreen,
                                    selectedTextColor = GrandKruGreen,
                                    indicatorColor = DeepEmeraldContainer,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            ) { inner ->
                mainContent(Modifier.padding(inner))
            }
        }
    }

    // Active modals
    if (showFullPlayer && playerState.activeItem != null) {
        val active = playerState.activeItem!!
        val owned = hasEntitlement(active.itemType, active.itemId)
        val pending = hasPending(active.itemType, active.itemId)
        FullPlayerSheet(
            state = playerState,
            unlocked = owned,
            pending = pending,
            onTogglePlay = vm::togglePlayPause,
            onSeek = vm::seekPlayer,
            onBuy = {
                vm.closeFullPlayer()
                vm.openCheckout(active)
            },
            onDownload = {
                val ent = entitlements.firstOrNull { it.itemType == active.itemType.name && it.itemId == active.itemId }
                if (ent != null) shareEntitlementReceipt(ent)
                else vm.emitMessage("Download requires an approved entitlement.")
            },
            onDismiss = vm::closeFullPlayer
        )
    }

    checkoutItem?.let { item ->
        MtnPaymentSheet(
            item = item,
            settings = settings,
            buyerName = profile.displayName,
            isBusy = busy,
            onCopied = vm::emitMessage,
            onSubmit = { recipient, senderPhone, txRef ->
                vm.submitMtnPayment(item, profile.displayName, recipient, senderPhone, txRef)
            },
            onDismiss = vm::closeCheckout
        )
    }

    selectedArtist?.let { artist ->
        ArtistDetailSheet(
            artist = artist,
            tracks = music,
            videos = videos,
            hasEntitlement = hasEntitlement,
            hasPending = hasPending,
            onPlay = vm::playPreview,
            onBuy = vm::openCheckout,
            onDismiss = vm::closeArtist
        )
    }
}
