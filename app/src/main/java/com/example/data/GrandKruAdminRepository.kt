package com.example.data

import com.example.model.ARTIST_SHARE_PERCENT
import com.example.model.DEFAULT_MTN_NUMBER_1
import com.example.model.DEFAULT_MTN_NUMBER_2
import com.example.model.DEFAULT_VERIFICATION_FEE_LRD
import com.example.model.ItemType
import com.example.model.MIN_WITHDRAWAL_LRD
import com.example.model.PLATFORM_SHARE_PERCENT
import com.example.model.PaymentStatus
import com.example.model.PaymentSubmission
import com.example.model.WithdrawalRequest
import com.example.model.entitlementDocId
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Administrator-only atomic operations for Grand Kru Entertainment:
 * - Approving/rejecting MTN MoMo payment submissions with atomic 60/40 split & entitlement unlock
 * - Approving/rejecting artist withdrawals with safe wallet balance ledger updates
 * - Publishing/removing official Music & Video releases
 * - Creating promo opportunities and seeding starter Liberian catalog
 */
class GrandKruAdminRepository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private fun requireAdminUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Administrator sign-in required.")

    suspend fun approvePayment(
        submission: PaymentSubmission,
        adminNote: String = "Verified incoming MTN Mobile Money transfer."
    ): Result<Unit> = try {
        val adminUid = requireAdminUid()
        require(submission.id.isNotBlank()) { "Submission ID missing." }

        val submissionRef = db.collection("payment_submissions").document(submission.id)
        val purchaseRef = db.collection("purchases").document("pur_${submission.id}")
        val entitlementRef = db.collection("download_entitlements").document(
            entitlementDocId(submission.buyerId, submission.parsedType, submission.itemId)
        )
        val walletRef = db.collection("wallets").document(submission.artistOwnerId)
        val walletTxRef = db.collection("wallet_transactions").document("tx_sale_${submission.id}")
        val artistRef = db.collection("artists").document(submission.artistId)

        db.runTransaction { tx ->
            val subSnap = tx.get(submissionRef)
            check(subSnap.exists()) { "Payment submission not found." }
            val currentStatus = subSnap.getString("status") ?: ""
            check(currentStatus == PaymentStatus.PENDING.name) {
                "Submission is already $currentStatus and cannot be approved again."
            }

            val grossLrd = subSnap.getLong("amountLrd") ?: submission.amountLrd
            val isVerification = submission.parsedType == ItemType.VERIFICATION
            val artistShareLrd = if (isVerification) 0L else (grossLrd * ARTIST_SHARE_PERCENT) / 100L
            val platformShareLrd = grossLrd - artistShareLrd // Exact sum == grossLrd (no rounding loss)

            val artistSnap = tx.get(artistRef)
            val prevSalesCount = artistSnap.getLong("totalSalesCount") ?: 0L

            if (isVerification) {
                check(artistSnap.exists()) { "Artist profile not found." }
            }

            val walletSnap = if (isVerification) null else tx.get(walletRef)
            val prevTotal = walletSnap?.getLong("totalEarnedLrd") ?: 0L
            val prevAvail = walletSnap?.getLong("availableBalanceLrd") ?: 0L
            val prevPending = walletSnap?.getLong("pendingWithdrawalsLrd") ?: 0L
            val prevWithdrawn = walletSnap?.getLong("withdrawnLrd") ?: 0L

            // 1. Mark submission APPROVED (0/100 for verification fee, 60/40 for media)
            tx.update(
                submissionRef,
                mapOf(
                    "status" to PaymentStatus.APPROVED.name,
                    "adminNote" to adminNote.trim().take(300).ifBlank { "Verified & approved." },
                    "artistShareLrd" to artistShareLrd,
                    "platformShareLrd" to platformShareLrd,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // 2. Record immutable Purchase ledger entry
            tx.set(
                purchaseRef,
                mapOf(
                    "buyerId" to submission.buyerId,
                    "submissionId" to submission.id,
                    "itemType" to submission.itemType,
                    "itemId" to submission.itemId,
                    "itemTitle" to submission.itemTitle,
                    "artistId" to submission.artistId,
                    "artistOwnerId" to submission.artistOwnerId,
                    "artistName" to submission.artistName,
                    "grossLrd" to grossLrd,
                    "artistShareLrd" to artistShareLrd,
                    "platformShareLrd" to platformShareLrd,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            if (isVerification) {
                // 3a. Activate official green verified mark on artist profile
                tx.update(
                    artistRef,
                    mapOf(
                        "verified" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                // 3b. Grant per-item Download Entitlement
                tx.set(
                    entitlementRef,
                    mapOf(
                        "buyerId" to submission.buyerId,
                        "purchaseId" to purchaseRef.id,
                        "itemType" to submission.itemType,
                        "itemId" to submission.itemId,
                        "itemTitle" to submission.itemTitle,
                        "artistName" to submission.artistName,
                        "grantedByAdminId" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                // 4. Credit Artist Wallet (60%)
                tx.set(
                    walletRef,
                    mapOf(
                        "artistOwnerId" to submission.artistOwnerId,
                        "artistName" to submission.artistName,
                        "totalEarnedLrd" to (prevTotal + artistShareLrd),
                        "availableBalanceLrd" to (prevAvail + artistShareLrd),
                        "pendingWithdrawalsLrd" to prevPending,
                        "withdrawnLrd" to prevWithdrawn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // 5. Wallet Transaction Ledger Entry
                tx.set(
                    walletTxRef,
                    mapOf(
                        "artistOwnerId" to submission.artistOwnerId,
                        "type" to "SALE_CREDIT",
                        "amountLrd" to artistShareLrd,
                        "description" to "60% share from \"${submission.itemTitle}\" ($grossLrd LRD)",
                        "referenceId" to purchaseRef.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                // 6. Increment artist sales count if doc exists
                if (artistSnap.exists()) {
                    tx.update(
                        artistRef,
                        mapOf(
                            "totalSalesCount" to (prevSalesCount + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
        }.await()

        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "payment_submissions/${submission.id}")
        Result.failure(e)
    }

    suspend fun rejectPayment(
        submission: PaymentSubmission,
        reason: String
    ): Result<Unit> = try {
        requireAdminUid()
        val ref = db.collection("payment_submissions").document(submission.id)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            check(snap.getString("status") == PaymentStatus.PENDING.name) {
                "Only pending submissions can be rejected."
            }
            tx.update(
                ref,
                mapOf(
                    "status" to PaymentStatus.REJECTED.name,
                    "adminNote" to reason.trim().take(300).ifBlank { "Payment could not be verified." },
                    "artistShareLrd" to 0L,
                    "platformShareLrd" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "payment_submissions/${submission.id}")
        Result.failure(e)
    }

    suspend fun approveWithdrawal(
        request: WithdrawalRequest,
        settlementRef: String,
        adminNote: String
    ): Result<Unit> = try {
        requireAdminUid()
        val reqRef = db.collection("withdrawal_requests").document(request.id)
        val walletRef = db.collection("wallets").document(request.artistOwnerId)
        val txLogRef = db.collection("wallet_transactions").document("tx_wd_${request.id}")

        db.runTransaction { tx ->
            val reqSnap = tx.get(reqRef)
            check(reqSnap.getString("status") == PaymentStatus.PENDING.name) {
                "Withdrawal is already processed."
            }
            val walletSnap = tx.get(walletRef)
            check(walletSnap.exists()) { "Artist wallet not found." }
            val avail = walletSnap.getLong("availableBalanceLrd") ?: 0L
            val total = walletSnap.getLong("totalEarnedLrd") ?: 0L
            val pending = walletSnap.getLong("pendingWithdrawalsLrd") ?: 0L
            val withdrawn = walletSnap.getLong("withdrawnLrd") ?: 0L
            val amount = reqSnap.getLong("amountLrd") ?: request.amountLrd
            check(avail >= amount) { "Artist available balance ($avail LRD) is lower than requested ($amount LRD)." }

            tx.update(
                reqRef,
                mapOf(
                    "status" to PaymentStatus.APPROVED.name,
                    "settlementRef" to settlementRef.trim().take(80).ifBlank { "MOMO-SETTLED" },
                    "adminNote" to adminNote.trim().take(300).ifBlank { "Paid via ${request.parsedMethod.label}." },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            tx.set(
                walletRef,
                mapOf(
                    "artistOwnerId" to request.artistOwnerId,
                    "artistName" to request.artistName,
                    "totalEarnedLrd" to total,
                    "availableBalanceLrd" to (avail - amount),
                    "pendingWithdrawalsLrd" to pending,
                    "withdrawnLrd" to (withdrawn + amount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            tx.set(
                txLogRef,
                mapOf(
                    "artistOwnerId" to request.artistOwnerId,
                    "type" to "WITHDRAWAL_PAID",
                    "amountLrd" to amount,
                    "description" to "Payout to ${request.payoutPhone} (${settlementRef.ifBlank { "Verified" }})",
                    "referenceId" to request.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()

        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "withdrawal_requests/${request.id}")
        Result.failure(e)
    }

    suspend fun rejectWithdrawal(
        request: WithdrawalRequest,
        reason: String
    ): Result<Unit> = try {
        requireAdminUid()
        val reqRef = db.collection("withdrawal_requests").document(request.id)
        db.runTransaction { tx ->
            val snap = tx.get(reqRef)
            check(snap.getString("status") == PaymentStatus.PENDING.name) {
                "Withdrawal is already processed."
            }
            tx.update(
                reqRef,
                mapOf(
                    "status" to PaymentStatus.REJECTED.name,
                    "adminNote" to reason.trim().take(300).ifBlank { "Withdrawal declined by admin." },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "withdrawal_requests/${request.id}")
        Result.failure(e)
    }

    suspend fun publishMusic(
        title: String,
        artistId: String,
        artistOwnerId: String,
        artistName: String,
        genre: String,
        description: String,
        priceLrd: Long,
        durationSec: Long,
        coverResKey: String,
        featured: Boolean,
        popular: Boolean
    ): Result<Unit> = try {
        requireAdminUid()
        require(title.isNotBlank() && priceLrd in 1L..500000L) { "Valid title and price (1 - 500,000 LRD) required." }
        val docRef = db.collection("music").document()
        docRef.set(
            mapOf(
                "title" to title.trim().take(120),
                "artistId" to artistId,
                "artistOwnerId" to artistOwnerId,
                "artistName" to artistName.trim().take(80),
                "genre" to genre.trim().take(40),
                "description" to description.trim().take(600),
                "priceLrd" to priceLrd,
                "durationSec" to durationSec.coerceIn(30L, 3600L),
                "coverResKey" to coverResKey,
                "previewToneHz" to 262L,
                "featured" to featured,
                "popular" to popular,
                "published" to true,
                "playCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "music")
        Result.failure(e)
    }

    suspend fun deleteMusic(trackId: String): Result<Unit> = try {
        requireAdminUid()
        db.collection("music").document(trackId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "music/$trackId")
        Result.failure(e)
    }

    suspend fun publishVideo(
        title: String,
        artistId: String,
        artistOwnerId: String,
        artistName: String,
        genre: String,
        description: String,
        priceLrd: Long,
        durationSec: Long,
        thumbResKey: String,
        featured: Boolean
    ): Result<Unit> = try {
        requireAdminUid()
        require(title.isNotBlank() && priceLrd in 1L..500000L) { "Valid title and price (1 - 500,000 LRD) required." }
        val docRef = db.collection("videos").document()
        docRef.set(
            mapOf(
                "title" to title.trim().take(120),
                "artistId" to artistId,
                "artistOwnerId" to artistOwnerId,
                "artistName" to artistName.trim().take(80),
                "genre" to genre.trim().take(40),
                "description" to description.trim().take(600),
                "priceLrd" to priceLrd,
                "durationSec" to durationSec.coerceIn(30L, 3600L),
                "thumbResKey" to thumbResKey,
                "featured" to featured,
                "published" to true,
                "viewCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "videos")
        Result.failure(e)
    }

    suspend fun deleteVideo(videoId: String): Result<Unit> = try {
        requireAdminUid()
        db.collection("videos").document(videoId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "videos/$videoId")
        Result.failure(e)
    }

    suspend fun toggleArtistVerified(artistId: String, verified: Boolean): Result<Unit> = try {
        requireAdminUid()
        db.collection("artists").document(artistId).update(
            mapOf("verified" to verified, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "artists/$artistId")
        Result.failure(e)
    }

    suspend fun updateVerificationFee(feeLrd: Long): Result<Unit> = try {
        requireAdminUid()
        require(feeLrd in 100L..500000L) { "Verification fee must be between 100 and 500,000 LRD." }
        db.collection("platform_settings").document("config").set(
            mapOf(
                "mtnNumberOne" to DEFAULT_MTN_NUMBER_1,
                "mtnNumberTwo" to DEFAULT_MTN_NUMBER_2,
                "orangeEnabled" to false,
                "artistSharePercent" to ARTIST_SHARE_PERCENT,
                "platformSharePercent" to PLATFORM_SHARE_PERCENT,
                "minWithdrawalLrd" to MIN_WITHDRAWAL_LRD,
                "verificationFeeLrd" to feeLrd,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "platform_settings/config")
        Result.failure(e)
    }

    suspend fun createPromoOpportunity(
        title: String,
        artistName: String,
        itemTitle: String,
        itemType: ItemType,
        description: String,
        budgetLrd: Long,
        region: String
    ): Result<Unit> = try {
        requireAdminUid()
        val cleanTitle = title.trim().take(120)
        val cleanArtist = artistName.trim().take(80)
        val cleanItemTitle = itemTitle.trim().take(120)
        val cleanRegion = region.trim().take(80)
        require(cleanTitle.isNotEmpty()) { "Campaign title is required." }
        require(cleanArtist.isNotEmpty()) { "Artist name is required." }
        require(cleanItemTitle.isNotEmpty()) { "Release title is required." }
        require(cleanRegion.isNotEmpty()) { "Target region is required." }
        db.collection("promo_opportunities").document().set(
            mapOf(
                "title" to cleanTitle,
                "artistName" to cleanArtist,
                "itemTitle" to cleanItemTitle,
                "itemType" to itemType.name,
                "description" to description.trim().take(600),
                "budgetLrd" to budgetLrd.coerceAtLeast(0L),
                "region" to cleanRegion,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "promo_opportunities")
        Result.failure(e)
    }

    suspend fun seedInitialCatalog(): Result<Unit> {
        var currentPath = "seed_catalog"
        return try {
            val adminUid = requireAdminUid()

            suspend fun upsertKeepCreatedAt(
                collection: String,
                docId: String,
                createOnlyFields: Map<String, Any>,
                baseFields: Map<String, Any>
            ) {
                currentPath = "$collection/$docId"
                val ref = db.collection(collection).document(docId)
                val existing = ref.get().await()
                if (existing.exists()) {
                    ref.update(baseFields + ("updatedAt" to FieldValue.serverTimestamp())).await()
                } else {
                    ref.set(
                        baseFields + createOnlyFields + mapOf(
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            currentPath = "platform_settings/config"
            db.collection("platform_settings").document("config").set(
                mapOf(
                    "mtnNumberOne" to DEFAULT_MTN_NUMBER_1,
                    "mtnNumberTwo" to DEFAULT_MTN_NUMBER_2,
                    "orangeEnabled" to false,
                    "artistSharePercent" to ARTIST_SHARE_PERCENT,
                    "platformSharePercent" to PLATFORM_SHARE_PERCENT,
                    "minWithdrawalLrd" to MIN_WITHDRAWAL_LRD,
                    "verificationFeeLrd" to DEFAULT_VERIFICATION_FEE_LRD,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val artists = listOf(
                Triple("artist_kru_prince", "Kru Prince", "Grand Kru") to ("Gbema" to "Rising coastal storyteller blending classic Liberian Gbema drums with Afrobeats."),
                Triple("artist_barclayville_queen", "Siah Nyema", "Grand Kru") to ("Afropop" to "Soulful vocalist representing Barclayville with radiant harmonies and coastal rhythm."),
                Triple("artist_monrovia_k", "J-Boy Monrovian", "Montserrado") to ("Hipco" to "Hard-hitting Hipco lyricist bringing authentic Liberian street stories to life.")
            )
            artists.forEachIndexed { idx, (meta, style) ->
                val (id, name, county) = meta
                val (genre, bio) = style
                upsertKeepCreatedAt(
                    collection = "artists",
                    docId = id,
                    createOnlyFields = mapOf("totalSalesCount" to 0L),
                    baseFields = mapOf(
                        "ownerId" to adminUid,
                        "stageName" to name,
                        "county" to county,
                        "genre" to genre,
                        "bio" to bio,
                        "avatarResKey" to if (idx % 2 == 0) "kru_roots" else "monrovia_nights",
                        "featured" to true,
                        "verified" to true,
                        "momoPhone" to DEFAULT_MTN_NUMBER_1
                    )
                )
            }

            val tracks = listOf(
                mapOf(
                    "id" to "trk_barclayville_anthem",
                    "title" to "Barclayville Sunrise",
                    "artistId" to "artist_kru_prince",
                    "artistOwnerId" to adminUid,
                    "artistName" to "Kru Prince",
                    "genre" to "Afrobeats",
                    "description" to "Official Grand Kru anthem celebrating coastal pride, unity, and resilience.",
                    "priceLrd" to 150L,
                    "durationSec" to 214L,
                    "coverResKey" to "kru_roots",
                    "previewToneHz" to 262L,
                    "featured" to true,
                    "popular" to true,
                    "published" to true
                ),
                mapOf(
                    "id" to "trk_atlantic_pulse",
                    "title" to "Atlantic Pulse",
                    "artistId" to "artist_barclayville_queen",
                    "artistOwnerId" to adminUid,
                    "artistName" to "Siah Nyema",
                    "genre" to "Afropop",
                    "description" to "Silky Afropop groove inspired by moonlit waves off the Grand Kru shoreline.",
                    "priceLrd" to 100L,
                    "durationSec" to 196L,
                    "coverResKey" to "monrovia_nights",
                    "previewToneHz" to 294L,
                    "featured" to true,
                    "popular" to true,
                    "published" to true
                ),
                mapOf(
                    "id" to "trk_monrovia_midnight",
                    "title" to "Monrovia Midnight",
                    "artistId" to "artist_monrovia_k",
                    "artistOwnerId" to adminUid,
                    "artistName" to "J-Boy Monrovian",
                    "genre" to "Hipco",
                    "description" to "Late-night Hipco storytelling over deep sub-bass and crisp Liberian percussion.",
                    "priceLrd" to 200L,
                    "durationSec" to 228L,
                    "coverResKey" to "monrovia_nights",
                    "previewToneHz" to 220L,
                    "featured" to false,
                    "popular" to true,
                    "published" to true
                ),
                mapOf(
                    "id" to "trk_sasstown_gold",
                    "title" to "Sasstown Gold",
                    "artistId" to "artist_kru_prince",
                    "artistOwnerId" to adminUid,
                    "artistName" to "Kru Prince",
                    "genre" to "Gbema",
                    "description" to "Celebratory Gbema drum anthem tailored for Liberian festivals and weddings.",
                    "priceLrd" to 100L,
                    "durationSec" to 188L,
                    "coverResKey" to "kru_roots",
                    "previewToneHz" to 330L,
                    "featured" to false,
                    "popular" to false,
                    "published" to true
                )
            )
            tracks.forEach { t ->
                val docId = t["id"] as String
                upsertKeepCreatedAt(
                    collection = "music",
                    docId = docId,
                    createOnlyFields = mapOf("playCount" to 0L),
                    baseFields = t.filterKeys { it != "id" }
                )
            }

            val videos = listOf(
                mapOf(
                    "id" to "vid_coastal_fire",
                    "title" to "Coastal Fire (Official Video)",
                    "artistId" to "artist_kru_prince",
                    "artistOwnerId" to adminUid,
                    "artistName" to "Kru Prince",
                    "genre" to "Afrobeats",
                    "description" to "Shot on location along the Atlantic coast at twilight with live drummers.",
                    "priceLrd" to 300L,
                    "durationSec" to 252L,
                    "thumbResKey" to "coastal_vibe",
                    "featured" to true,
                    "published" to true
                ),
                mapOf(
                    "id" to "vid_grand_kru_live",
                    "title" to "Grand Kru Live Concert Cut",
                    "artistId" to "artist_barclayville_queen",
                    "artistOwnerId" to adminUid,
                    "artistName" to "Siah Nyema",
                    "genre" to "Afropop",
                    "description" to "High-energy stage performance recorded live in emerald spotlight.",
                    "priceLrd" to 250L,
                    "durationSec" to 274L,
                    "thumbResKey" to "hero_stage",
                    "featured" to true,
                    "published" to true
                )
            )
            videos.forEach { v ->
                val docId = v["id"] as String
                upsertKeepCreatedAt(
                    collection = "videos",
                    docId = docId,
                    createOnlyFields = mapOf("viewCount" to 0L),
                    baseFields = v.filterKeys { it != "id" }
                )
            }

            upsertKeepCreatedAt(
                collection = "promo_opportunities",
                docId = "opp_sunrise_push",
                createOnlyFields = emptyMap(),
                baseFields = mapOf(
                    "title" to "Barclayville Sunrise Radio & Club Push",
                    "artistName" to "Kru Prince",
                    "itemTitle" to "Barclayville Sunrise",
                    "itemType" to ItemType.MUSIC.name,
                    "description" to "Coordinate community radio spins, DJ drops, and WhatsApp status shares across Grand Kru County.",
                    "budgetLrd" to 2500L,
                    "region" to "Grand Kru & Maryland",
                    "status" to "OPEN"
                )
            )

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }
}
