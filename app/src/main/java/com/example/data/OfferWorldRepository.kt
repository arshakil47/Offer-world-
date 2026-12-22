package com.example.data

import com.example.data.local.BannerEntity
import com.example.data.local.FeedSourceEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferEntity
import com.example.data.local.OfferWorldDao
import com.example.data.local.ReadNotificationEntity
import com.example.data.local.SavedOfferEntity
import com.example.model.ApprovalStatus
import com.example.model.Banner
import com.example.model.FeedSource
import com.example.model.NotificationItem
import com.example.model.Offer
import com.example.model.OfferCategory
import com.example.model.SavedOffer
import com.example.model.SourcePlatform
import com.example.model.SourceStatus
import com.example.util.ImageHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

class OfferWorldRepository(
    private val dao: OfferWorldDao,
    private val prefsRepository: PreferencesRepository
) {
    fun observeOffers(): Flow<List<Offer>> =
        dao.observeOffers().map { list -> list.map { it.toDomain() } }

    fun observeBanners(): Flow<List<Banner>> =
        dao.observeBanners().map { list -> list.map { it.toDomain() } }

    fun observeNotifications(): Flow<List<NotificationItem>> =
        dao.observeNotifications().map { list -> list.map { it.toDomain() } }

    fun observeSavedOffers(): Flow<List<SavedOffer>> =
        dao.observeSavedOffers().map { list -> list.map { it.toDomain() } }

    fun observeReadNotificationIds(): Flow<Set<String>> =
        dao.observeReadNotificationIds().map { it.toSet() }

    fun observeFeedSources(): Flow<List<FeedSource>> =
        dao.observeFeedSources().map { list -> list.map { it.toDomain() } }

    /**
     * Permanently removes any legacy DEMO records so the app never shows fake/demo offers.
     */
    suspend fun purgeDemoData() {
        dao.purgeDemoOffers()
        dao.purgeDemoBanners()
        dao.purgeDemoNotifications()
        dao.purgeDemoSavedOffers()
    }

    /**
     * Ensures built-in real, public, keyless HTTPS feed websites exist in local DB
     * without overwriting any custom feeds or last-sync stats added by the admin.
     */
    suspend fun ensureDefaultLiveFeedSources() {
        val defaults = FeedCollectorService.defaultLiveFeedSources().map { src ->
            FeedSourceEntity(
                id = src.id,
                name = src.name,
                url = src.url,
                format = src.format,
                defaultCategory = src.defaultCategory,
                enabled = src.enabled,
                lastSyncedAtMillis = 0L,
                lastCount = 0L
            )
        }
        dao.insertFeedSourcesIgnore(defaults)
    }

    suspend fun toggleSaveOffer(offer: Offer, currentlySaved: Boolean): Result<Boolean> {
        return try {
            if (currentlySaved) {
                dao.deleteSavedOffer(offer.id)
                Result.success(false)
            } else {
                dao.upsertSavedOffer(
                    SavedOfferEntity(
                        offerId = offer.id,
                        titleEn = offer.titleEn.ifBlank { "Offer" }.take(120),
                        titleBn = offer.titleBn.take(160),
                        merchant = offer.merchant.ifBlank { "Merchant" }.take(80),
                        discountLabel = offer.discountLabel.ifBlank { "DEAL" }.take(40),
                        category = OfferCategory.fromRaw(offer.category).key,
                        sourceStatus = SourceStatus.fromRaw(offer.sourceStatus).key,
                        savedAtMillis = System.currentTimeMillis()
                    )
                )
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeSavedOffer(offerId: String): Result<Unit> {
        return try {
            dao.deleteSavedOffer(offerId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markNotificationsRead(ids: List<String>): Result<Unit> {
        if (ids.isEmpty()) return Result.success(Unit)
        return try {
            val now = System.currentTimeMillis()
            dao.markNotificationsRead(ids.map { ReadNotificationEntity(it, now) })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveOffer(offer: Offer, existingOfferId: String? = null): Result<String> {
        return try {
            require(offer.titleEn.trim().length in 2..120) { "English title must be 2-120 characters." }
            require(offer.merchant.trim().isNotEmpty()) { "Merchant name is required." }
            require(offer.discountLabel.trim().isNotEmpty()) { "Discount label is required." }

            val now = System.currentTimeMillis()
            val targetId = existingOfferId?.takeIf { it.isNotBlank() } ?: generateSafeId("offer")
            val safeSourceUrl = offer.sourceUrl.trim().takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty()
            val safeImage = offer.imageUrl.trim().takeIf {
                ImageHelper.isSafeHttpsUrl(it) || it.startsWith(ImageHelper.DATA_URI_PREFIX)
            }.orEmpty().take(195_000)

            val parsedStatus = SourceStatus.fromRaw(offer.sourceStatus)
            val safeStatus = if (parsedStatus == SourceStatus.DEMO) SourceStatus.VERIFIED else parsedStatus
            val approval = ApprovalStatus.fromRaw(offer.approvalStatus)

            val finalOffer = offer.copy(
                id = targetId,
                titleEn = offer.titleEn.trim().take(120),
                titleBn = offer.titleBn.trim().take(160),
                merchant = offer.merchant.trim().take(80),
                descriptionEn = offer.descriptionEn.trim().take(1000),
                descriptionBn = offer.descriptionBn.trim().take(1200),
                discountLabel = offer.discountLabel.trim().take(40),
                discountPercent = offer.discountPercent.coerceIn(0L, 100L),
                category = OfferCategory.fromRaw(offer.category).key,
                bankName = offer.bankName.trim().take(80),
                city = offer.city.trim().ifBlank { "Nationwide" }.take(60),
                area = offer.area.trim().take(80),
                branches = offer.branches.trim().take(200),
                eligibilityEn = offer.eligibilityEn.trim().take(160),
                eligibilityBn = offer.eligibilityBn.trim().take(200),
                termsEn = offer.termsEn.trim().take(1500),
                termsBn = offer.termsBn.trim().take(1800),
                promoCode = offer.promoCode.trim().take(40),
                sourceName = offer.sourceName.trim().ifBlank { "Offer World Admin" }.take(80),
                sourceUrl = safeSourceUrl.take(500),
                sourcePlatform = offer.sourcePlatform.ifBlank {
                    SourcePlatform.fromUrl(safeSourceUrl).key
                },
                sourceStatus = safeStatus.key,
                approvalStatus = approval.key,
                bannerKey = offer.bannerKey.trim().take(40),
                imageUrl = safeImage,
                startDateMillis = offer.startDateMillis.coerceAtLeast(0L),
                expiresAtMillis = offer.expiresAtMillis.coerceAtLeast(0L),
                verifiedAtMillis = if (safeStatus == SourceStatus.VERIFIED) {
                    if (offer.verifiedAtMillis > 0L) offer.verifiedAtMillis else now
                } else 0L,
                createdBy = offer.createdBy.ifBlank { "local_admin" },
                createdAtMillis = if (offer.createdAtMillis > 0L) offer.createdAtMillis else now,
                updatedAtMillis = now
            )
            dao.upsertOffer(OfferEntity.fromDomain(finalOffer, now))
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteOffer(offerId: String): Result<Unit> {
        return try {
            dao.deleteOffer(offerId)
            dao.deleteSavedOffer(offerId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveAndVerifyOffer(offerId: String): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            dao.updateOfferApproval(
                id = offerId,
                approvalStatus = ApprovalStatus.APPROVED.key,
                sourceStatus = SourceStatus.VERIFIED.key,
                verifiedAt = now,
                active = true,
                nowMillis = now
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rejectOffer(offerId: String): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            dao.updateOfferApproval(
                id = offerId,
                approvalStatus = ApprovalStatus.REJECTED.key,
                sourceStatus = SourceStatus.FEED.key,
                verifiedAt = 0L,
                active = false,
                nowMillis = now
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cleanupExpiredOffers(): Result<Int> {
        return try {
            val removed = dao.deleteExpiredOffers(System.currentTimeMillis())
            Result.success(removed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveBanner(banner: Banner): Result<String> {
        return try {
            val targetId = banner.id.takeIf { it.isNotBlank() } ?: generateSafeId("banner")
            val safeStatus = if (banner.sourceStatus == SourceStatus.DEMO.key) {
                SourceStatus.VERIFIED.key
            } else banner.sourceStatus
            dao.upsertBanner(BannerEntity.fromDomain(banner.copy(id = targetId, sourceStatus = safeStatus)))
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun publishNotification(
        titleEn: String,
        titleBn: String,
        bodyEn: String,
        bodyBn: String,
        offerId: String = "",
        category: String = "",
        sourceStatus: SourceStatus = SourceStatus.VERIFIED
    ): Result<String> {
        return try {
            require(titleEn.trim().length in 2..100) { "Alert title must be 2-100 characters." }
            require(bodyEn.trim().isNotEmpty()) { "Alert message is required." }
            val safeStatus = if (sourceStatus == SourceStatus.DEMO) SourceStatus.VERIFIED else sourceStatus
            val targetId = generateSafeId("alert")
            dao.upsertNotification(
                NotificationEntity(
                    id = targetId,
                    titleEn = titleEn.trim().take(100),
                    titleBn = titleBn.trim().take(140),
                    bodyEn = bodyEn.trim().take(400),
                    bodyBn = bodyBn.trim().take(500),
                    offerId = offerId.trim().take(128),
                    category = category.trim().take(40),
                    sourceStatus = safeStatus.key,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addFeedSource(
        name: String,
        url: String,
        format: String,
        defaultCategory: String
    ): Result<String> {
        return try {
            require(name.trim().length in 2..80) { "Feed name must be 2-80 chars." }
            require(ImageHelper.isSafeHttpsUrl(url)) { "Feed URL must start with https://" }
            val targetId = generateSafeId("feed")
            dao.upsertFeedSource(
                FeedSourceEntity(
                    id = targetId,
                    name = name.trim().take(80),
                    url = url.trim().take(500),
                    format = if (format.equals("JSON", true)) "JSON" else "RSS",
                    defaultCategory = OfferCategory.fromRaw(defaultCategory).key,
                    enabled = true,
                    lastSyncedAtMillis = 0L,
                    lastCount = 0L
                )
            )
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFeedSource(sourceId: String): Result<Unit> {
        return try {
            dao.deleteFeedSource(sourceId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncAllLiveFeeds(collector: FeedCollectorService): MultiSourceFetchResult {
        ensureDefaultLiveFeedSources()
        val sources = dao.getAllFeedSources().map { it.toDomain() }.filter { it.enabled }
        val result = collector.fetchFromAllSources(sources)
        val now = System.currentTimeMillis()

        if (result.offers.isNotEmpty()) {
            val entities = result.offers.map { offer ->
                OfferEntity.fromDomain(
                    offer.copy(sourceStatus = SourceStatus.FEED.key),
                    now
                )
            }
            dao.upsertOffers(entities)
            prefsRepository.setLastSyncMillis(now)

            // Update per-source sync metadata
            sources.forEach { src ->
                if (src.name in result.successfulSources) {
                    val count = result.offers.count {
                        it.sourceName.equals(src.name, true) ||
                            it.sourceName.startsWith("CheapShark", true) && src.id.contains("cheapshark") ||
                            it.sourceName.equals("GamerPower", true) && src.id.contains("gamerpower")
                    }.toLong()
                    dao.updateFeedSyncMeta(src.id, now, count)
                }
            }
        }
        return result
    }

    suspend fun syncOfficialBangladeshSites(
        collector: FeedCollectorService,
        sites: List<com.example.model.OfficialSite> = com.example.model.OfficialBangladeshDirectory.allSites
    ): OfficialSitesScanResult {
        val scanResult = collector.fetchFromOfficialSites(sites)
        val now = System.currentTimeMillis()
        if (scanResult.offers.isNotEmpty()) {
            val entities = scanResult.offers.map { offer ->
                OfferEntity.fromDomain(offer.copy(sourceStatus = SourceStatus.FEED.key), now)
            }
            dao.upsertOffers(entities)
            prefsRepository.setLastSyncMillis(now)
        }
        return scanResult
    }

    suspend fun syncAuthorizedSocialPages(
        collector: FeedCollectorService,
        accessToken: String,
        pageIdsRaw: String
    ): MetaGraphScanResult {
        val result = collector.fetchFromAuthorizedMetaGraph(accessToken, pageIdsRaw)
        val now = System.currentTimeMillis()
        if (result.offers.isNotEmpty()) {
            val entities = result.offers.map { offer ->
                OfferEntity.fromDomain(
                    offer.copy(
                        sourceStatus = SourceStatus.FEED.key,
                        sourcePlatform = SourcePlatform.FACEBOOK.key
                    ),
                    now
                )
            }
            dao.upsertOffers(entities)
            prefsRepository.setLastSyncMillis(now)
        }
        return result
    }

    suspend fun syncFeedSource(source: FeedSource, collector: FeedCollectorService): Result<Int> {
        return try {
            val fetched = collector.fetchOffers(source, "feed_sync").getOrElse { return Result.failure(it) }
            val now = System.currentTimeMillis()
            val entities = fetched.map { offer ->
                OfferEntity.fromDomain(
                    offer.copy(sourceStatus = SourceStatus.FEED.key),
                    now
                )
            }
            if (entities.isNotEmpty()) {
                dao.upsertOffers(entities)
                prefsRepository.setLastSyncMillis(now)
            }
            dao.updateFeedSyncMeta(source.id, now, entities.size.toLong())
            Result.success(entities.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        fun generateSafeId(prefix: String): String =
            "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    }
}
