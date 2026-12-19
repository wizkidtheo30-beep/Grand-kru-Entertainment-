package com.example.data

import com.example.model.ADMIN_EMAIL
import com.example.model.ARTIST_SHARE_PERCENT
import com.example.model.Artist
import com.example.model.ArtistWallet
import com.example.model.DEFAULT_MTN_NUMBER_1
import com.example.model.DEFAULT_MTN_NUMBER_2
import com.example.model.DEFAULT_VERIFICATION_FEE_LRD
import com.example.model.DownloadEntitlement
import com.example.model.MIN_WITHDRAWAL_LRD
import com.example.model.MediaSelection
import com.example.model.MusicTrack
import com.example.model.PLATFORM_SHARE_PERCENT
import com.example.model.PaymentStatus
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
import com.example.model.sanitizeDocId
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GrandKruRepository(val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    // --- Real-time Streams ---

    fun observeProfile(uid: String): Flow<UserProfile?> =
        db.collection("profiles").document(uid).snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.GET, "profiles/$uid")
                throw unwrapped
            }

    fun observeAllProfiles(): Flow<List<UserProfile>> =
        db.collection("profiles").snapshots()
            .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "profiles")
                throw unwrapped
            }

    fun observeArtists(): Flow<List<Artist>> =
        db.collection("artists").snapshots()
            .map { snap -> snap.toObjects(Artist::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "artists")
                throw unwrapped
            }

    fun observeMusic(includeUnpublished: Boolean): Flow<List<MusicTrack>> {
        val query = if (includeUnpublished) db.collection("music")
        else db.collection("music").whereEqualTo("published", true)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(MusicTrack::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "music")
                throw unwrapped
            }
    }

    fun observeVideos(includeUnpublished: Boolean): Flow<List<VideoRelease>> {
        val query = if (includeUnpublished) db.collection("videos")
        else db.collection("videos").whereEqualTo("published", true)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(VideoRelease::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "videos")
                throw unwrapped
            }
    }

    fun observePlatformSettings(): Flow<PlatformSettings> =
        db.collection("platform_settings").document("config").snapshots()
            .map { snap ->
                snap.toObject(PlatformSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: PlatformSettings(
                        mtnNumberOne = DEFAULT_MTN_NUMBER_1,
                        mtnNumberTwo = DEFAULT_MTN_NUMBER_2,
                        orangeEnabled = false,
                        artistSharePercent = ARTIST_SHARE_PERCENT,
                        platformSharePercent = PLATFORM_SHARE_PERCENT,
                        minWithdrawalLrd = MIN_WITHDRAWAL_LRD,
                        verificationFeeLrd = DEFAULT_VERIFICATION_FEE_LRD
                    )
            }
            .catch {
                emit(PlatformSettings())
            }

    fun observeMyPayments(uid: String): Flow<List<PaymentSubmission>> =
        db.collection("payment_submissions").whereEqualTo("buyerId", uid).snapshots()
            .map { snap ->
                snap.toObjects(PaymentSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "payment_submissions")
                throw unwrapped
            }

    fun observeAllPayments(): Flow<List<PaymentSubmission>> =
        db.collection("payment_submissions").snapshots()
            .map { snap ->
                snap.toObjects(PaymentSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "payment_submissions")
                throw unwrapped
            }

    fun observeMyEntitlements(uid: String): Flow<List<DownloadEntitlement>> =
        db.collection("download_entitlements").whereEqualTo("buyerId", uid).snapshots()
            .map { snap ->
                snap.toObjects(DownloadEntitlement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "download_entitlements")
                throw unwrapped
            }

    fun observeMyPurchases(uid: String): Flow<List<Purchase>> =
        db.collection("purchases").whereEqualTo("buyerId", uid).snapshots()
            .map { snap ->
                snap.toObjects(Purchase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "purchases")
                throw unwrapped
            }

    fun observeArtistPurchases(artistOwnerId: String): Flow<List<Purchase>> =
        db.collection("purchases").whereEqualTo("artistOwnerId", artistOwnerId).snapshots()
            .map { snap ->
                snap.toObjects(Purchase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "purchases")
                throw unwrapped
            }

    fun observeAllPurchases(): Flow<List<Purchase>> =
        db.collection("purchases").snapshots()
            .map { snap ->
                snap.toObjects(Purchase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "purchases")
                throw unwrapped
            }

    fun observeMyWallet(uid: String): Flow<ArtistWallet?> =
        db.collection("wallets").document(uid).snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(ArtistWallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.GET, "wallets/$uid")
                throw unwrapped
            }

    fun observeMyWalletTransactions(uid: String): Flow<List<WalletTransaction>> =
        db.collection("wallet_transactions").whereEqualTo("artistOwnerId", uid).snapshots()
            .map { snap ->
                snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "wallet_transactions")
                throw unwrapped
            }

    fun observeMyWithdrawals(uid: String): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawal_requests").whereEqualTo("artistOwnerId", uid).snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "withdrawal_requests")
                throw unwrapped
            }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawal_requests").snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "withdrawal_requests")
                throw unwrapped
            }

    fun observePromoters(isAdmin: Boolean, uid: String): Flow<List<Promoter>> {
        val query = if (isAdmin) db.collection("promoters")
        else db.collection("promoters").whereEqualTo("ownerId", uid)
        return query.snapshots()
            .map { snap -> snap.toObjects(Promoter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "promoters")
                throw unwrapped
            }
    }

    fun observePromoOpportunities(): Flow<List<PromoOpportunity>> =
        db.collection("promo_opportunities").snapshots()
            .map { snap ->
                snap.toObjects(PromoOpportunity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "promo_opportunities")
                throw unwrapped
            }

    fun observePromoActivities(isAdmin: Boolean, uid: String): Flow<List<PromoActivity>> {
        val query = if (isAdmin) db.collection("promo_activities")
        else db.collection("promo_activities").whereEqualTo("promoterId", uid)
        return query.snapshots()
            .map { snap ->
                snap.toObjects(PromoActivity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error) ?: throw error
                handleFirestoreError(unwrapped, OperationType.LIST, "promo_activities")
                throw unwrapped
            }
    }

    // --- Account & Profile Mutations ---

    suspend fun createOrCompleteProfile(
        role: UserRole,
        displayName: String,
        county: String,
        phone: String,
        bio: String,
        genre: String = "Afrobeats",
        organization: String = ""
    ): Result<Unit> = try {
        val user = auth.currentUser ?: error("Sign in required.")
        val uid = user.uid
        val effectiveRole = if (isCurrentUserAdmin()) UserRole.ADMIN else {
            if (role == UserRole.ADMIN) UserRole.FAN else role
        }
        val cleanName = displayName.trim().take(80).ifBlank { user.displayName ?: "Grand Kru Member" }
        val cleanEmail = user.email?.trim().orEmpty().ifBlank { "member@grandkru.lr" }

        val profilePayload = mapOf(
            "uid" to uid,
            "displayName" to cleanName,
            "email" to cleanEmail,
            "photoUrl" to user.photoUrl?.toString()?.take(500),
            "role" to effectiveRole.name,
            "phone" to phone.trim().take(30).ifBlank { null },
            "bio" to bio.trim().take(400).ifBlank { null },
            "county" to county.trim().take(60).ifBlank { "Grand Kru" },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }

        val batch = db.batch()
        batch.set(db.collection("profiles").document(uid), profilePayload)

        if (effectiveRole == UserRole.ARTIST) {
            val artistPayload = mapOf(
                "ownerId" to uid,
                "stageName" to cleanName,
                "county" to county.trim().take(60).ifBlank { "Grand Kru" },
                "genre" to genre.trim().take(40).ifBlank { "Afrobeats" },
                "bio" to bio.trim().take(600).ifBlank { "Official artist from $county, Liberia." },
                "avatarResKey" to "kru_roots",
                "featured" to false,
                "verified" to false,
                "momoPhone" to phone.trim().take(30).ifBlank { null },
                "totalSalesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            batch.set(db.collection("artists").document(uid), artistPayload)
        } else if (effectiveRole == UserRole.PROMOTER) {
            val promoterPayload = mapOf(
                "ownerId" to uid,
                "displayName" to cleanName,
                "organization" to organization.trim().take(100).ifBlank { "Independent Promoter" },
                "region" to county.trim().take(60).ifBlank { "Grand Kru" },
                "bio" to bio.trim().take(400).ifBlank { null },
                "approved" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            batch.set(db.collection("promoters").document(uid), promoterPayload)
        }

        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "profiles")
        Result.failure(e)
    }

    suspend fun updateProfile(
        displayName: String,
        county: String,
        phone: String,
        bio: String,
        role: UserRole,
        genre: String = "Afrobeats",
        organization: String = ""
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanName = displayName.trim().take(80)
        require(cleanName.isNotEmpty()) { "Display name is required." }

        val profileUpdates = mapOf(
            "displayName" to cleanName,
            "county" to county.trim().take(60).ifBlank { "Grand Kru" },
            "phone" to phone.trim().take(30),
            "bio" to bio.trim().take(400),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("profiles").document(uid).update(profileUpdates).await()

        if (role == UserRole.ARTIST) {
            val artistRef = db.collection("artists").document(uid)
            val snap = artistRef.get().await()
            if (snap.exists()) {
                artistRef.update(
                    mapOf(
                        "stageName" to cleanName,
                        "county" to county.trim().take(60).ifBlank { "Grand Kru" },
                        "genre" to genre.trim().take(40).ifBlank { "Afrobeats" },
                        "bio" to bio.trim().take(600),
                        "momoPhone" to phone.trim().take(30),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } else if (role == UserRole.PROMOTER) {
            val promoterRef = db.collection("promoters").document(uid)
            val snap = promoterRef.get().await()
            if (snap.exists()) {
                promoterRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "organization" to organization.trim().take(100),
                        "region" to county.trim().take(60).ifBlank { "Grand Kru" },
                        "bio" to bio.trim().take(400),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "profiles")
        Result.failure(e)
    }

    // --- Manual MTN Mobile Money Payment Submission (Duplicate Ref Guard) ---

    suspend fun submitMtnPayment(
        selection: MediaSelection,
        buyerName: String,
        momoRecipient: String,
        senderPhone: String,
        txReference: String
    ): Result<String> = try {
        val uid = requireUserId()
        val cleanPhone = senderPhone.trim()
        val cleanRef = txReference.trim().uppercase()
        require(cleanPhone.length >= 6) { "Enter a valid sender MTN Mobile Money number." }
        require(cleanRef.length >= 4) { "Enter the MTN transaction reference (min 4 characters)." }
        val refKey = sanitizeDocId(cleanRef)
        require(refKey.length >= 4) { "Transaction reference must contain letters or digits." }

        val refLockDoc = db.collection("tx_references").document(refKey)
        val submissionDoc = db.collection("payment_submissions").document()

        db.runTransaction { tx ->
            val existingRef = tx.get(refLockDoc)
            if (existingRef.exists()) {
                throw IllegalStateException("Duplicate transaction reference rejected. This MTN reference was already submitted.")
            }

            tx.set(
                refLockDoc,
                mapOf(
                    "buyerId" to uid,
                    "submissionId" to submissionDoc.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            tx.set(
                submissionDoc,
                mapOf(
                    "buyerId" to uid,
                    "buyerName" to buyerName.trim().take(80).ifBlank { "Listener" },
                    "itemType" to selection.itemType.name,
                    "itemId" to selection.itemId,
                    "itemTitle" to selection.title.take(120),
                    "artistId" to selection.artistId,
                    "artistOwnerId" to selection.artistOwnerId,
                    "artistName" to selection.artistName.take(80),
                    "amountLrd" to selection.priceLrd,
                    "paymentMethod" to PayoutMethod.MTN_MOMO.name,
                    "momoRecipient" to momoRecipient.trim().take(30),
                    "senderPhone" to cleanPhone.take(30),
                    "txReference" to cleanRef.take(64),
                    "status" to PaymentStatus.PENDING.name,
                    "artistShareLrd" to 0L,
                    "platformShareLrd" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()

        Result.success(submissionDoc.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "payment_submissions")
        Result.failure(e)
    }

    // --- Artist Withdrawal Request (Min 500 LRD, <= Available Balance) ---

    suspend fun requestWithdrawal(
        artistName: String,
        amountLrd: Long,
        payoutMethod: PayoutMethod,
        payoutPhone: String
    ): Result<Unit> = try {
        val uid = requireUserId()
        require(amountLrd >= MIN_WITHDRAWAL_LRD) { "Minimum withdrawal is $MIN_WITHDRAWAL_LRD LRD." }
        val cleanPhone = payoutPhone.trim()
        require(cleanPhone.length >= 6) { "Enter a valid mobile money number." }

        val walletSnap = db.collection("wallets").document(uid).get().await()
        val available = walletSnap.getLong("availableBalanceLrd") ?: 0L
        require(walletSnap.exists() && available >= amountLrd) {
            "Insufficient available wallet balance ($available LRD available)."
        }

        val docRef = db.collection("withdrawal_requests").document()
        docRef.set(
            mapOf(
                "artistOwnerId" to uid,
                "artistName" to artistName.trim().take(80).ifBlank { "Artist" },
                "amountLrd" to amountLrd,
                "payoutMethod" to payoutMethod.name,
                "payoutPhone" to cleanPhone.take(30),
                "status" to PaymentStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "withdrawal_requests")
        Result.failure(e)
    }

    // --- Promoter Activity Logging ---

    suspend fun logPromoActivity(
        promoterName: String,
        opportunity: PromoOpportunity,
        channel: String,
        note: String,
        reachCount: Long
    ): Result<Unit> = try {
        val uid = requireUserId()
        require(channel.isNotBlank()) { "Promotion channel is required." }
        val docRef = db.collection("promo_activities").document()
        docRef.set(
            mapOf(
                "promoterId" to uid,
                "promoterName" to promoterName.trim().take(80).ifBlank { "Promoter" },
                "opportunityId" to opportunity.id,
                "opportunityTitle" to opportunity.title.take(120),
                "channel" to channel.trim().take(60),
                "note" to note.trim().take(400),
                "reachCount" to reachCount.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "promo_activities")
        Result.failure(e)
    }
}
