package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PlayerState
import com.example.audio.PreviewAudioPlayer
import com.example.data.GrandKruAdminRepository
import com.example.data.GrandKruRepository
import com.example.data.unwrapFirestoreError
import com.example.model.Artist
import com.example.model.ArtistWallet
import com.example.model.DownloadEntitlement
import com.example.model.ItemType
import com.example.model.MediaSelection
import com.example.model.MusicTrack
import com.example.model.PaymentSubmission
import com.example.model.PayoutMethod
import com.example.model.PlatformSettings
import com.example.model.PromoActivity
import com.example.model.PromoOpportunity
import com.example.model.Promoter
import com.example.model.Purchase
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.model.VideoRelease
import com.example.model.WalletTransaction
import com.example.model.WithdrawalRequest
import com.example.model.entitlementDocId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileGateState {
    data object Loading : ProfileGateState
    data object NeedsOnboarding : ProfileGateState
    data class Ready(val profile: UserProfile) : ProfileGateState
    data class Error(val message: String) : ProfileGateState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: GrandKruRepository,
    private val adminRepository: GrandKruAdminRepository,
    val currentUserId: String
) : ViewModel() {

    val isAdminAccount: Boolean = repository.isCurrentUserAdmin()
    private val audioPlayer = PreviewAudioPlayer()
    val playerState: StateFlow<PlayerState> = audioPlayer.state

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGenre = MutableStateFlow("All")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    val profileState: StateFlow<ProfileGateState> = repository.observeProfile(currentUserId)
        .combine(flowOf(Unit)) { profile, _ ->
            if (profile == null) ProfileGateState.NeedsOnboarding
            else ProfileGateState.Ready(profile)
        }
        .catch { err ->
            val root = unwrapFirestoreError(err) ?: throw err
            emit(ProfileGateState.Error(root.message ?: "Unable to load account profile."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ProfileGateState.Loading)

    val settings: StateFlow<PlatformSettings> = repository.observePlatformSettings()
        .catch { emit(PlatformSettings()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlatformSettings())

    val artists: StateFlow<List<Artist>> = repository.observeArtists()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val music: StateFlow<List<MusicTrack>> = repository.observeMusic(includeUnpublished = isAdminAccount)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val videos: StateFlow<List<VideoRelease>> = repository.observeVideos(includeUnpublished = isAdminAccount)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myEntitlements: StateFlow<List<DownloadEntitlement>> = repository.observeMyEntitlements(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myPayments: StateFlow<List<PaymentSubmission>> = repository.observeMyPayments(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myPurchases: StateFlow<List<Purchase>> = repository.observeMyPurchases(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myWallet: StateFlow<ArtistWallet?> = repository.observeMyWallet(currentUserId)
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val myWalletTransactions: StateFlow<List<WalletTransaction>> =
        repository.observeMyWalletTransactions(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myWithdrawals: StateFlow<List<WithdrawalRequest>> =
        repository.observeMyWithdrawals(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val artistPurchases: StateFlow<List<Purchase>> =
        repository.observeArtistPurchases(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val promoOpportunities: StateFlow<List<PromoOpportunity>> =
        repository.observePromoOpportunities()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val promoActivities: StateFlow<List<PromoActivity>> =
        repository.observePromoActivities(isAdminAccount, currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val promoters: StateFlow<List<Promoter>> =
        repository.observePromoters(isAdminAccount, currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- Admin-only live streams ---
    val adminProfiles: StateFlow<List<UserProfile>> =
        if (isAdminAccount) {
            repository.observeAllProfiles()
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val adminPayments: StateFlow<List<PaymentSubmission>> =
        if (isAdminAccount) {
            repository.observeAllPayments()
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val adminPurchases: StateFlow<List<Purchase>> =
        if (isAdminAccount) {
            repository.observeAllPurchases()
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    val adminWithdrawals: StateFlow<List<WithdrawalRequest>> =
        if (isAdminAccount) {
            repository.observeAllWithdrawals()
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else MutableStateFlow(emptyList())

    // Active purchase/payment sheet item
    private val _checkoutItem = MutableStateFlow<MediaSelection?>(null)
    val checkoutItem: StateFlow<MediaSelection?> = _checkoutItem.asStateFlow()

    private val _showFullPlayer = MutableStateFlow(false)
    val showFullPlayer: StateFlow<Boolean> = _showFullPlayer.asStateFlow()

    private val _selectedArtist = MutableStateFlow<Artist?>(null)
    val selectedArtist: StateFlow<Artist?> = _selectedArtist.asStateFlow()

    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setSelectedGenre(genre: String) { _selectedGenre.value = genre }
    fun openCheckout(item: MediaSelection) { _checkoutItem.value = item }
    fun closeCheckout() { _checkoutItem.value = null }
    fun openFullPlayer() { _showFullPlayer.value = true }
    fun closeFullPlayer() { _showFullPlayer.value = false }
    fun openArtist(artist: Artist) { _selectedArtist.value = artist }
    fun closeArtist() { _selectedArtist.value = null }

    fun hasEntitlement(itemType: ItemType, itemId: String): Boolean {
        val expectedId = entitlementDocId(currentUserId, itemType, itemId)
        return myEntitlements.value.any {
            it.id == expectedId || (it.itemType == itemType.name && it.itemId == itemId)
        }
    }

    fun hasPendingPayment(itemType: ItemType, itemId: String): Boolean =
        myPayments.value.any {
            it.itemType == itemType.name && it.itemId == itemId && it.status == "PENDING"
        }

    fun playPreview(item: MediaSelection) {
        audioPlayer.play(item, isUnlocked = hasEntitlement(item.itemType, item.itemId))
    }

    fun togglePlayPause() = audioPlayer.togglePlayPause()
    fun seekPlayer(fraction: Float) = audioPlayer.seekTo(fraction)
    fun dismissPlayer() {
        _showFullPlayer.value = false
        audioPlayer.dismiss()
    }

    fun emitMessage(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    fun completeOnboarding(
        role: UserRole,
        displayName: String,
        county: String,
        phone: String,
        bio: String,
        genre: String,
        organization: String
    ) {
        launchBusy("Profile created! Welcome to Grand Kru Entertainment.") {
            repository.createOrCompleteProfile(role, displayName, county, phone, bio, genre, organization)
        }
    }

    fun updateProfile(
        displayName: String,
        county: String,
        phone: String,
        bio: String,
        role: UserRole,
        genre: String = "Afrobeats",
        organization: String = ""
    ) {
        launchBusy("Profile updated.") {
            repository.updateProfile(displayName, county, phone, bio, role, genre, organization)
        }
    }

    fun submitMtnPayment(
        selection: MediaSelection,
        buyerName: String,
        momoRecipient: String,
        senderPhone: String,
        txReference: String
    ) {
        viewModelScope.launch {
            _busy.value = true
            val res = repository.submitMtnPayment(selection, buyerName, momoRecipient, senderPhone, txReference)
            _busy.value = false
            res.onSuccess {
                _checkoutItem.value = null
                val msg = if (selection.itemType == ItemType.VERIFICATION) {
                    "Verification fee submitted! Your green badge activates after admin approval."
                } else {
                    "Payment submitted for admin verification. Access unlocks after approval."
                }
                _toastMessage.tryEmit(msg)
            }.onFailure { err ->
                _toastMessage.tryEmit(err.message ?: "Payment submission failed.")
            }
        }
    }

    fun requestWithdrawal(
        artistName: String,
        amountLrd: Long,
        method: PayoutMethod,
        phone: String
    ) {
        launchBusy("Withdrawal request submitted for administrator review.") {
            repository.requestWithdrawal(artistName, amountLrd, method, phone)
        }
    }

    fun logPromoActivity(
        promoterName: String,
        opportunity: PromoOpportunity,
        channel: String,
        note: String,
        reachCount: Long
    ) {
        launchBusy("Promotional activity recorded.") {
            repository.logPromoActivity(promoterName, opportunity, channel, note, reachCount)
        }
    }

    // --- Admin Actions ---
    fun approvePayment(submission: PaymentSubmission, note: String) {
        val msg = if (submission.parsedType == ItemType.VERIFICATION) {
            "Verified badge activated for ${submission.artistName}!"
        } else {
            "Approved! 60% credited to artist wallet and download unlocked."
        }
        launchBusy(msg) {
            adminRepository.approvePayment(submission, note)
        }
    }

    fun rejectPayment(submission: PaymentSubmission, reason: String) {
        launchBusy("Payment submission rejected.") {
            adminRepository.rejectPayment(submission, reason)
        }
    }

    fun approveWithdrawal(request: WithdrawalRequest, settlementRef: String, note: String) {
        launchBusy("Withdrawal approved and wallet balance updated.") {
            adminRepository.approveWithdrawal(request, settlementRef, note)
        }
    }

    fun rejectWithdrawal(request: WithdrawalRequest, reason: String) {
        launchBusy("Withdrawal request rejected.") {
            adminRepository.rejectWithdrawal(request, reason)
        }
    }

    fun publishMusic(
        title: String,
        artist: Artist,
        genre: String,
        description: String,
        priceLrd: Long,
        durationSec: Long,
        coverResKey: String,
        featured: Boolean,
        popular: Boolean
    ) {
        launchBusy("Official song published to marketplace.") {
            adminRepository.publishMusic(
                title = title,
                artistId = artist.id,
                artistOwnerId = artist.ownerId,
                artistName = artist.stageName,
                genre = genre,
                description = description,
                priceLrd = priceLrd,
                durationSec = durationSec,
                coverResKey = coverResKey,
                featured = featured,
                popular = popular
            )
        }
    }

    fun deleteMusic(trackId: String) {
        launchBusy("Song removed from catalog.") { adminRepository.deleteMusic(trackId) }
    }

    fun publishVideo(
        title: String,
        artist: Artist,
        genre: String,
        description: String,
        priceLrd: Long,
        durationSec: Long,
        thumbResKey: String,
        featured: Boolean
    ) {
        launchBusy("Official music video published.") {
            adminRepository.publishVideo(
                title = title,
                artistId = artist.id,
                artistOwnerId = artist.ownerId,
                artistName = artist.stageName,
                genre = genre,
                description = description,
                priceLrd = priceLrd,
                durationSec = durationSec,
                thumbResKey = thumbResKey,
                featured = featured
            )
        }
    }

    fun deleteVideo(videoId: String) {
        launchBusy("Video removed from catalog.") { adminRepository.deleteVideo(videoId) }
    }

    fun toggleArtistVerified(artistId: String, verified: Boolean) {
        launchBusy(if (verified) "Artist verified." else "Artist verification removed.") {
            adminRepository.toggleArtistVerified(artistId, verified)
        }
    }

    fun updateVerificationFee(feeLrd: Long) {
        launchBusy("Verification badge fee updated.") {
            adminRepository.updateVerificationFee(feeLrd)
        }
    }

    fun createPromoOpportunity(
        title: String,
        artistName: String,
        itemTitle: String,
        itemType: ItemType,
        description: String,
        budgetLrd: Long,
        region: String
    ) {
        launchBusy("Promotional opportunity posted.") {
            adminRepository.createPromoOpportunity(title, artistName, itemTitle, itemType, description, budgetLrd, region)
        }
    }

    fun seedStarterCatalog() {
        launchBusy("Grand Kru starter catalog & MTN settings published!") {
            adminRepository.seedInitialCatalog()
        }
    }

    private fun launchBusy(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _busy.value = true
            val res = block()
            _busy.value = false
            res.onSuccess {
                _toastMessage.tryEmit(successMsg)
            }.onFailure { err ->
                _toastMessage.tryEmit(err.message ?: "Operation failed. Please check permissions and retry.")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
