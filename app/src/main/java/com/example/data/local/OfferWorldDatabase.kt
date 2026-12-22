package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.ApprovalStatus
import com.example.model.Banner
import com.example.model.FeedSource
import com.example.model.NotificationItem
import com.example.model.Offer
import com.example.model.SavedOffer
import com.example.model.SourcePlatform
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleBn: String,
    val merchant: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val discountLabel: String,
    val discountPercent: Long,
    val category: String,
    val dealType: String,
    val bankName: String,
    val city: String,
    val area: String,
    val branches: String = "",
    val eligibilityEn: String = "",
    val eligibilityBn: String = "",
    val termsEn: String,
    val termsBn: String,
    val promoCode: String,
    val sourceName: String,
    val sourceUrl: String,
    val sourcePlatform: String = SourcePlatform.WEBSITE.key,
    val sourceStatus: String,
    val approvalStatus: String = ApprovalStatus.APPROVED.key,
    val bannerKey: String,
    val imageUrl: String,
    val startDateMillis: Long = 0L,
    val expiresAtMillis: Long,
    val verifiedAtMillis: Long = 0L,
    val featured: Boolean,
    val trending: Boolean,
    val active: Boolean,
    val createdBy: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): Offer = Offer(
        id = id,
        titleEn = titleEn,
        titleBn = titleBn,
        merchant = merchant,
        descriptionEn = descriptionEn,
        descriptionBn = descriptionBn,
        discountLabel = discountLabel,
        discountPercent = discountPercent,
        category = category,
        dealType = dealType,
        bankName = bankName,
        city = city,
        area = area,
        branches = branches,
        eligibilityEn = eligibilityEn,
        eligibilityBn = eligibilityBn,
        termsEn = termsEn,
        termsBn = termsBn,
        promoCode = promoCode,
        sourceName = sourceName,
        sourceUrl = sourceUrl,
        sourcePlatform = sourcePlatform,
        sourceStatus = sourceStatus,
        approvalStatus = approvalStatus,
        bannerKey = bannerKey,
        imageUrl = imageUrl,
        startDateMillis = startDateMillis,
        expiresAtMillis = expiresAtMillis,
        verifiedAtMillis = verifiedAtMillis,
        featured = featured,
        trending = trending,
        active = active,
        createdBy = createdBy,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    companion object {
        fun fromDomain(o: Offer, now: Long = System.currentTimeMillis()): OfferEntity = OfferEntity(
            id = o.id,
            titleEn = o.titleEn,
            titleBn = o.titleBn,
            merchant = o.merchant,
            descriptionEn = o.descriptionEn,
            descriptionBn = o.descriptionBn,
            discountLabel = o.discountLabel,
            discountPercent = o.discountPercent,
            category = o.category,
            dealType = o.dealType,
            bankName = o.bankName,
            city = o.city,
            area = o.area,
            branches = o.branches,
            eligibilityEn = o.eligibilityEn,
            eligibilityBn = o.eligibilityBn,
            termsEn = o.termsEn,
            termsBn = o.termsBn,
            promoCode = o.promoCode,
            sourceName = o.sourceName,
            sourceUrl = o.sourceUrl,
            sourcePlatform = o.sourcePlatform.ifBlank { SourcePlatform.fromUrl(o.sourceUrl).key },
            sourceStatus = o.sourceStatus,
            approvalStatus = o.approvalStatus.ifBlank { ApprovalStatus.APPROVED.key },
            bannerKey = o.bannerKey,
            imageUrl = o.imageUrl,
            startDateMillis = o.startDateMillis,
            expiresAtMillis = o.expiresAtMillis,
            verifiedAtMillis = o.verifiedAtMillis,
            featured = o.featured,
            trending = o.trending,
            active = o.active,
            createdBy = o.createdBy.ifBlank { "local" },
            createdAtMillis = if (o.createdAtMillis > 0L) o.createdAtMillis else now,
            updatedAtMillis = now
        )
    }
}

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val badgeText: String,
    val bannerKey: String,
    val imageUrl: String,
    val targetOfferId: String,
    val targetCategory: String,
    val sortOrder: Long,
    val active: Boolean,
    val sourceStatus: String,
    val createdAtMillis: Long
) {
    fun toDomain(): Banner = Banner(
        id = id,
        titleEn = titleEn,
        titleBn = titleBn,
        subtitleEn = subtitleEn,
        subtitleBn = subtitleBn,
        badgeText = badgeText,
        bannerKey = bannerKey,
        imageUrl = imageUrl,
        targetOfferId = targetOfferId,
        targetCategory = targetCategory,
        sortOrder = sortOrder,
        active = active,
        sourceStatus = sourceStatus,
        createdAtMillis = createdAtMillis
    )

    companion object {
        fun fromDomain(b: Banner, now: Long = System.currentTimeMillis()): BannerEntity = BannerEntity(
            id = b.id,
            titleEn = b.titleEn,
            titleBn = b.titleBn,
            subtitleEn = b.subtitleEn,
            subtitleBn = b.subtitleBn,
            badgeText = b.badgeText,
            bannerKey = b.bannerKey,
            imageUrl = b.imageUrl,
            targetOfferId = b.targetOfferId,
            targetCategory = b.targetCategory,
            sortOrder = b.sortOrder,
            active = b.active,
            sourceStatus = b.sourceStatus,
            createdAtMillis = if (b.createdAtMillis > 0L) b.createdAtMillis else now
        )
    }
}

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleBn: String,
    val bodyEn: String,
    val bodyBn: String,
    val offerId: String,
    val category: String,
    val sourceStatus: String,
    val createdAtMillis: Long
) {
    fun toDomain(): NotificationItem = NotificationItem(
        id = id,
        titleEn = titleEn,
        titleBn = titleBn,
        bodyEn = bodyEn,
        bodyBn = bodyBn,
        offerId = offerId,
        category = category,
        sourceStatus = sourceStatus,
        createdAtMillis = createdAtMillis
    )

    companion object {
        fun fromDomain(n: NotificationItem, now: Long = System.currentTimeMillis()): NotificationEntity =
            NotificationEntity(
                id = n.id,
                titleEn = n.titleEn,
                titleBn = n.titleBn,
                bodyEn = n.bodyEn,
                bodyBn = n.bodyBn,
                offerId = n.offerId,
                category = n.category,
                sourceStatus = n.sourceStatus,
                createdAtMillis = if (n.createdAtMillis > 0L) n.createdAtMillis else now
            )
    }
}

@Entity(tableName = "saved_offers")
data class SavedOfferEntity(
    @PrimaryKey val offerId: String,
    val titleEn: String,
    val titleBn: String,
    val merchant: String,
    val discountLabel: String,
    val category: String,
    val sourceStatus: String,
    val savedAtMillis: Long
) {
    fun toDomain(): SavedOffer = SavedOffer(
        offerId = offerId,
        titleEn = titleEn,
        titleBn = titleBn,
        merchant = merchant,
        discountLabel = discountLabel,
        category = category,
        sourceStatus = sourceStatus,
        savedAtMillis = savedAtMillis
    )
}

@Entity(tableName = "read_notifications")
data class ReadNotificationEntity(
    @PrimaryKey val notificationId: String,
    val readAtMillis: Long
)

@Entity(tableName = "feed_sources")
data class FeedSourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val url: String,
    val format: String,
    val defaultCategory: String,
    val enabled: Boolean,
    val lastSyncedAtMillis: Long,
    val lastCount: Long
) {
    fun toDomain(): FeedSource = FeedSource(
        id = id,
        name = name,
        url = url,
        format = format,
        defaultCategory = defaultCategory,
        enabled = enabled,
        lastSyncedAtMillis = lastSyncedAtMillis,
        lastCount = lastCount
    )
}

@Dao
interface OfferWorldDao {
    @Query("SELECT * FROM offers ORDER BY featured DESC, trending DESC, discountPercent DESC")
    fun observeOffers(): Flow<List<OfferEntity>>

    @Query("SELECT COUNT(*) FROM offers")
    suspend fun countOffers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOffer(entity: OfferEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOffers(entities: List<OfferEntity>)

    @Query("DELETE FROM offers WHERE id = :id")
    suspend fun deleteOffer(id: String)

    @Query("DELETE FROM offers WHERE sourceStatus = 'DEMO'")
    suspend fun purgeDemoOffers()

    @Query("DELETE FROM offers WHERE expiresAtMillis > 0 AND expiresAtMillis < :nowMillis")
    suspend fun deleteExpiredOffers(nowMillis: Long): Int

    @Query("UPDATE offers SET approvalStatus = :approvalStatus, sourceStatus = :sourceStatus, verifiedAtMillis = :verifiedAt, active = :active, updatedAtMillis = :nowMillis WHERE id = :id")
    suspend fun updateOfferApproval(
        id: String,
        approvalStatus: String,
        sourceStatus: String,
        verifiedAt: Long,
        active: Boolean,
        nowMillis: Long
    )

    @Query("SELECT * FROM banners ORDER BY sortOrder ASC")
    fun observeBanners(): Flow<List<BannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBanner(entity: BannerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBanners(entities: List<BannerEntity>)

    @Query("DELETE FROM banners WHERE sourceStatus = 'DEMO'")
    suspend fun purgeDemoBanners()

    @Query("SELECT * FROM notifications ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(entity: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotifications(entities: List<NotificationEntity>)

    @Query("DELETE FROM notifications WHERE sourceStatus = 'DEMO'")
    suspend fun purgeDemoNotifications()

    @Query("SELECT * FROM saved_offers ORDER BY savedAtMillis DESC")
    fun observeSavedOffers(): Flow<List<SavedOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedOffer(entity: SavedOfferEntity)

    @Query("DELETE FROM saved_offers WHERE offerId = :offerId")
    suspend fun deleteSavedOffer(offerId: String)

    @Query("DELETE FROM saved_offers WHERE sourceStatus = 'DEMO'")
    suspend fun purgeDemoSavedOffers()

    @Query("SELECT notificationId FROM read_notifications")
    fun observeReadNotificationIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markNotificationsRead(items: List<ReadNotificationEntity>)

    @Query("SELECT * FROM feed_sources ORDER BY name ASC")
    fun observeFeedSources(): Flow<List<FeedSourceEntity>>

    @Query("SELECT * FROM feed_sources ORDER BY name ASC")
    suspend fun getAllFeedSources(): List<FeedSourceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeedSource(entity: FeedSourceEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFeedSourcesIgnore(entities: List<FeedSourceEntity>)

    @Query("DELETE FROM feed_sources WHERE id = :id")
    suspend fun deleteFeedSource(id: String)

    @Query("UPDATE feed_sources SET lastSyncedAtMillis = :syncedAt, lastCount = :count WHERE id = :id")
    suspend fun updateFeedSyncMeta(id: String, syncedAt: Long, count: Long)
}

@Database(
    entities = [
        OfferEntity::class,
        BannerEntity::class,
        NotificationEntity::class,
        SavedOfferEntity::class,
        ReadNotificationEntity::class,
        FeedSourceEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class OfferWorldDatabase : RoomDatabase() {
    abstract fun dao(): OfferWorldDao

    companion object {
        @Volatile
        private var instance: OfferWorldDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE offers ADD COLUMN eligibilityEn TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE offers ADD COLUMN eligibilityBn TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE offers ADD COLUMN approvalStatus TEXT NOT NULL DEFAULT 'APPROVED'")
                db.execSQL("ALTER TABLE offers ADD COLUMN startDateMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE offers ADD COLUMN verifiedAtMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE offers ADD COLUMN sourcePlatform TEXT NOT NULL DEFAULT 'WEBSITE'")
                db.execSQL("ALTER TABLE offers ADD COLUMN branches TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): OfferWorldDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    OfferWorldDatabase::class.java,
                    "offer_world_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
