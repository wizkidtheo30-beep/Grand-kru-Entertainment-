package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

const val ADMIN_EMAIL = "wizkidtheo30@gmail.com"
const val DEFAULT_MTN_NUMBER_1 = "+231 889 684 515"
const val DEFAULT_MTN_NUMBER_2 = "+231 773 521 675"
const val MIN_WITHDRAWAL_LRD = 500L
const val ARTIST_SHARE_PERCENT = 60L
const val PLATFORM_SHARE_PERCENT = 40L
const val DEFAULT_VERIFICATION_FEE_LRD = 1000L

val LIBERIA_COUNTIES = listOf(
    "Grand Kru", "Montserrado", "Maryland", "Sinoe", "Nimba",
    "Bong", "Grand Bassa", "Margibi", "Lofa", "Grand Gedeh",
    "River Gee", "River Cess", "Grand Cape Mount", "Bomi", "Gbarpolu"
)

val MUSIC_GENRES = listOf(
    "All", "Afrobeats", "Hipco", "Gbema", "Gospel", "Afropop", "R&B", "Dancehall", "Highlife"
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class UserRole(val label: String) {
    FAN("Fan / Listener"),
    ARTIST("Artist"),
    PROMOTER("Promoter"),
    ADMIN("Administrator");

    companion object {
        fun safeParse(raw: String?): UserRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FAN
    }
}

enum class ItemType(val label: String) {
    MUSIC("Song"),
    VIDEO("Music Video"),
    VERIFICATION("Verified Badge");

    companion object {
        fun safeParse(raw: String?): ItemType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MUSIC
    }
}

enum class PaymentStatus(val label: String) {
    PENDING("Pending Review"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun safeParse(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class PayoutMethod(val label: String) {
    MTN_MOMO("MTN Mobile Money"),
    ORANGE_MONEY("Orange Money");

    companion object {
        fun safeParse(raw: String?): PayoutMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MTN_MOMO
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val role: String = UserRole.FAN.name,
    val phone: String? = null,
    val bio: String? = null,
    val county: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedRole: UserRole get() = UserRole.safeParse(role)
}

@Keep
@IgnoreExtraProperties
data class Artist(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val stageName: String = "",
    val county: String = "Grand Kru",
    val genre: String = "Afrobeats",
    val bio: String = "",
    val avatarResKey: String? = null,
    val avatarUrl: String? = null,
    val featured: Boolean = false,
    val verified: Boolean = false,
    val momoPhone: String? = null,
    val orangePhone: String? = null,
    val totalSalesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Promoter(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val displayName: String = "",
    val organization: String = "",
    val region: String = "Grand Kru",
    val bio: String? = null,
    val approved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MusicTrack(
    @DocumentId val id: String = "",
    val title: String = "",
    val artistId: String = "",
    val artistOwnerId: String = "",
    val artistName: String = "",
    val genre: String = "Afrobeats",
    val description: String? = null,
    val priceLrd: Long = 100L,
    val durationSec: Long = 180L,
    val coverResKey: String? = "kru_roots",
    val coverUrl: String? = null,
    val previewToneHz: Long = 262L,
    val featured: Boolean = false,
    val popular: Boolean = false,
    val published: Boolean = true,
    val playCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VideoRelease(
    @DocumentId val id: String = "",
    val title: String = "",
    val artistId: String = "",
    val artistOwnerId: String = "",
    val artistName: String = "",
    val genre: String = "Afrobeats",
    val description: String? = null,
    val priceLrd: Long = 200L,
    val durationSec: Long = 240L,
    val thumbResKey: String? = "coastal_vibe",
    val thumbUrl: String? = null,
    val featured: Boolean = false,
    val published: Boolean = true,
    val viewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentSubmission(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val itemType: String = ItemType.MUSIC.name,
    val itemId: String = "",
    val itemTitle: String = "",
    val artistId: String = "",
    val artistOwnerId: String = "",
    val artistName: String = "",
    val amountLrd: Long = 0L,
    val paymentMethod: String = PayoutMethod.MTN_MOMO.name,
    val momoRecipient: String = DEFAULT_MTN_NUMBER_1,
    val senderPhone: String = "",
    val txReference: String = "",
    val status: String = PaymentStatus.PENDING.name,
    val adminNote: String? = null,
    val artistShareLrd: Long = 0L,
    val platformShareLrd: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: PaymentStatus get() = PaymentStatus.safeParse(status)
    val parsedType: ItemType get() = ItemType.safeParse(itemType)
}

@Keep
@IgnoreExtraProperties
data class Purchase(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val submissionId: String = "",
    val itemType: String = ItemType.MUSIC.name,
    val itemId: String = "",
    val itemTitle: String = "",
    val artistId: String = "",
    val artistOwnerId: String = "",
    val artistName: String = "",
    val grossLrd: Long = 0L,
    val artistShareLrd: Long = 0L,
    val platformShareLrd: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DownloadEntitlement(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val purchaseId: String = "",
    val itemType: String = ItemType.MUSIC.name,
    val itemId: String = "",
    val itemTitle: String = "",
    val artistName: String = "",
    val grantedByAdminId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ArtistWallet(
    @DocumentId val id: String = "",
    val artistOwnerId: String = "",
    val artistName: String = "",
    val totalEarnedLrd: Long = 0L,
    val availableBalanceLrd: Long = 0L,
    val pendingWithdrawalsLrd: Long = 0L,
    val withdrawnLrd: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val artistOwnerId: String = "",
    val type: String = "SALE_CREDIT",
    val amountLrd: Long = 0L,
    val description: String = "",
    val referenceId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val artistOwnerId: String = "",
    val artistName: String = "",
    val amountLrd: Long = 0L,
    val payoutMethod: String = PayoutMethod.MTN_MOMO.name,
    val payoutPhone: String = "",
    val status: String = PaymentStatus.PENDING.name,
    val settlementRef: String? = null,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: PaymentStatus get() = PaymentStatus.safeParse(status)
    val parsedMethod: PayoutMethod get() = PayoutMethod.safeParse(payoutMethod)
}

@Keep
@IgnoreExtraProperties
data class PromoOpportunity(
    @DocumentId val id: String = "",
    val title: String = "",
    val artistName: String = "",
    val itemTitle: String = "",
    val itemType: String = ItemType.MUSIC.name,
    val description: String = "",
    val budgetLrd: Long = 0L,
    val region: String = "Grand Kru & Monrovia",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromoActivity(
    @DocumentId val id: String = "",
    val promoterId: String = "",
    val promoterName: String = "",
    val opportunityId: String = "",
    val opportunityTitle: String = "",
    val channel: String = "",
    val note: String = "",
    val reachCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformSettings(
    @DocumentId val id: String = "",
    val mtnNumberOne: String = DEFAULT_MTN_NUMBER_1,
    val mtnNumberTwo: String = DEFAULT_MTN_NUMBER_2,
    val orangeEnabled: Boolean = false,
    val artistSharePercent: Long = ARTIST_SHARE_PERCENT,
    val platformSharePercent: Long = PLATFORM_SHARE_PERCENT,
    val minWithdrawalLrd: Long = MIN_WITHDRAWAL_LRD,
    val verificationFeeLrd: Long = DEFAULT_VERIFICATION_FEE_LRD,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MediaSelection(
    val itemType: ItemType,
    val itemId: String,
    val title: String,
    val artistId: String,
    val artistOwnerId: String,
    val artistName: String,
    val genre: String,
    val description: String,
    val priceLrd: Long,
    val durationSec: Long,
    val artKey: String?,
    val previewToneHz: Long = 262L
)

fun MusicTrack.toSelection() = MediaSelection(
    itemType = ItemType.MUSIC,
    itemId = id,
    title = title,
    artistId = artistId,
    artistOwnerId = artistOwnerId,
    artistName = artistName,
    genre = genre,
    description = description.orEmpty(),
    priceLrd = priceLrd,
    durationSec = durationSec,
    artKey = coverResKey,
    previewToneHz = previewToneHz
)

fun VideoRelease.toSelection() = MediaSelection(
    itemType = ItemType.VIDEO,
    itemId = id,
    title = title,
    artistId = artistId,
    artistOwnerId = artistOwnerId,
    artistName = artistName,
    genre = genre,
    description = description.orEmpty(),
    priceLrd = priceLrd,
    durationSec = durationSec,
    artKey = thumbResKey,
    previewToneHz = 220L
)

fun artistVerificationSelection(artist: Artist, feeLrd: Long) = MediaSelection(
    itemType = ItemType.VERIFICATION,
    itemId = artist.id,
    title = "Verified Artist Mark",
    artistId = artist.id,
    artistOwnerId = artist.ownerId,
    artistName = artist.stageName.ifBlank { "Artist" },
    genre = artist.genre,
    description = "One-time fee to activate the official green verified badge across Grand Kru Entertainment after administrator review.",
    priceLrd = feeLrd.coerceIn(100L, 500000L),
    durationSec = 0L,
    artKey = artist.avatarResKey ?: "kru_roots",
    previewToneHz = 262L
)

fun formatLrd(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "${formatter.format(amount)} LRD"
}

fun formatDuration(seconds: Long): String {
    val mins = (seconds / 60).coerceAtLeast(0)
    val secs = (seconds % 60).coerceAtLeast(0)
    return "%d:%02d".format(mins, secs)
}

fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val fmt = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US)
    return fmt.format(ts.toDate())
}

fun sanitizeDocId(raw: String): String =
    raw.trim().uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_-]"), "_")
        .replace(Regex("_+"), "_")
        .trim('_')
        .take(120)

fun entitlementDocId(buyerId: String, itemType: ItemType, itemId: String): String =
    "${buyerId}_${itemType.name}_${itemId}"
        .replace(Regex("[^a-zA-Z0-9_-]"), "_")
        .take(128)
