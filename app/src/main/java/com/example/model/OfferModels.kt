package com.example.model

enum class OfferCategory(
    val key: String,
    val labelEn: String,
    val labelBn: String
) {
    BANKING("BANKING", "Bank & Card", "ব্যাংক ও কার্ড"),
    HEALTHCARE("HEALTHCARE", "Hospitals & Health", "হাসপাতাল ও স্বাস্থ্য"),
    RESTAURANT("RESTAURANT", "Restaurant", "রেস্টুরেন্ট"),
    GROCERY("GROCERY", "Malls & Grocery", "মল ও সুপারশপ"),
    FASHION("FASHION", "Fashion & Lifestyle", "ফ্যাশন ও লাইফস্টাইল"),
    SHOPPING("SHOPPING", "Shopping & Tech", "শপিং ও ইলেকট্রনিক্স"),
    TRAVEL("TRAVEL", "Travel & Resorts", "ট্রাভেল ও রিসোর্ট"),
    ENTERTAINMENT("ENTERTAINMENT", "Parks & Cinema", "পার্ক ও সিনেমা"),
    ONLINE("ONLINE", "E-commerce", "ই-কমার্স"),
    CASHBACK_EMI("CASHBACK_EMI", "Cashback & EMI", "ক্যাশব্যাক ও ইএমআই"),
    TELECOM("TELECOM", "Telecom & Digital", "টেলিকম ও ডিজিটাল"),
    FURNITURE("FURNITURE", "Furniture", "ফার্নিচার"),
    BEAUTY("BEAUTY", "Beauty & Cosmetics", "বিউটি ও কসমেটিক্স"),
    PHARMACY("PHARMACY", "Pharmacy", "ফার্মেসি"),
    BOOKS("BOOKS", "Books", "বই"),
    BAKERY("BAKERY", "Bakery & Sweets", "বেকারি ও মিষ্টি"),
    LIFESTYLE("LIFESTYLE", "Lifestyle & Shoes", "লাইফস্টাইল ও জুতা"),
    SPORTS("SPORTS", "Sports", "স্পোর্টস"),
    HOME_KITCHEN("HOME_KITCHEN", "Home & Kitchen", "হোম ও কিচেন");

    companion object {
        fun fromRaw(raw: String?): OfferCategory =
            entries.firstOrNull { it.key == raw } ?: SHOPPING
    }
}

enum class DealType(
    val key: String,
    val labelEn: String,
    val labelBn: String
) {
    B1G1("B1G1", "Buy 1 Get 1", "বাই ১ গেট ১"),
    B1G2("B1G2", "Buy 1 Get 2", "বাই ১ গেট ২"),
    B1G3("B1G3", "Buy 1 Get 3", "বাই ১ গেট ৩"),
    B1G4("B1G4", "Buy 1 Get 4", "বাই ১ গেট ৪"),
    BANK_CARD("BANK_CARD", "Bank & Card", "ব্যাংক ও কার্ড"),
    CASHBACK("CASHBACK", "Cashback", "ক্যাশব্যাক"),
    EMI("EMI", "EMI", "ইএমআই"),
    DISCOUNT("DISCOUNT", "Discount", "ডিসকাউন্ট"),
    ONLINE_DEAL("ONLINE_DEAL", "Online Deal", "অনলাইন ডিল");

    companion object {
        fun fromRaw(raw: String?): DealType =
            entries.firstOrNull { it.key == raw } ?: DISCOUNT
    }
}

enum class SourceStatus(
    val key: String,
    val labelEn: String,
    val labelBn: String
) {
    DEMO("DEMO", "Demo Data", "ডেমো ডেটা"),
    FEED("FEED", "Unverified Live", "অযাচাইকৃত লাইভ"),
    VERIFIED("VERIFIED", "Verified", "যাচাইকৃত");

    companion object {
        fun fromRaw(raw: String?): SourceStatus =
            entries.firstOrNull { it.key == raw } ?: FEED
    }
}

enum class SourcePlatform(
    val key: String,
    val labelEn: String,
    val labelBn: String
) {
    WEBSITE("WEBSITE", "Website", "ওয়েবসাইট"),
    FACEBOOK("FACEBOOK", "Facebook", "ফেসবুক"),
    INSTAGRAM("INSTAGRAM", "Instagram", "ইনস্টাগ্রাম"),
    COUPON_SITE("COUPON_SITE", "Coupon Site", "কুপন সাইট"),
    FOOD_DELIVERY("FOOD_DELIVERY", "Food Delivery", "ফুড ডেলিভারি"),
    MFS_BANK("MFS_BANK", "Bank / MFS", "ব্যাংক ও এমএফএস"),
    ADMIN_MANUAL("ADMIN_MANUAL", "Admin Submitted", "অ্যাডমিন সংযোজিত");

    companion object {
        fun fromRaw(raw: String?): SourcePlatform =
            entries.firstOrNull { it.key.equals(raw, true) } ?: WEBSITE

        fun fromUrl(url: String): SourcePlatform {
            val lower = url.lowercase()
            return when {
                lower.contains("facebook.com") || lower.contains("fb.com") || lower.contains("fb.watch") -> FACEBOOK
                lower.contains("instagram.com") || lower.contains("instagr.am") -> INSTAGRAM
                lower.contains("foodpanda.") || lower.contains("pathao.com") -> FOOD_DELIVERY
                lower.contains("bkash.com") || lower.contains("mynagad.com") || lower.contains("nagad.com") ||
                    lower.contains("dutchbanglabank.com") || lower.contains("bracbank.com") ||
                    lower.contains("ebl.com.bd") || lower.contains("americanexpress.com") ||
                    lower.contains("sc.com/bd") || lower.contains("primebank.com.bd") ||
                    lower.contains("mutualtrustbank.com") || lower.contains("ucb.com.bd") ||
                    lower.contains("upaybd.com") -> MFS_BANK
                lower.contains("slickdeals.net") || lower.contains("cheapshark.com") ||
                    lower.contains("gamerpower.com") || lower.contains("coupon") ||
                    lower.contains("deal") -> COUPON_SITE
                else -> WEBSITE
            }
        }
    }
}

enum class ApprovalStatus(
    val key: String,
    val labelEn: String,
    val labelBn: String
) {
    APPROVED("APPROVED", "Approved", "অনুমোদিত"),
    PENDING("PENDING", "Pending Review", "পর্যালোচনাধীন"),
    REJECTED("REJECTED", "Rejected", "বাতিল");

    companion object {
        fun fromRaw(raw: String?): ApprovalStatus =
            entries.firstOrNull { it.key.equals(raw, true) } ?: APPROVED
    }
}

data class Offer(
    val id: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val merchant: String = "",
    val descriptionEn: String = "",
    val descriptionBn: String = "",
    val discountLabel: String = "",
    val discountPercent: Long = 0L,
    val category: String = OfferCategory.SHOPPING.key,
    val dealType: String = DealType.DISCOUNT.key,
    val bankName: String = "",
    val city: String = "Nationwide",
    val area: String = "",
    val branches: String = "",
    val eligibilityEn: String = "",
    val eligibilityBn: String = "",
    val termsEn: String = "",
    val termsBn: String = "",
    val promoCode: String = "",
    val sourceName: String = "Offer World Live Feed",
    val sourceUrl: String = "",
    val sourcePlatform: String = SourcePlatform.WEBSITE.key,
    val sourceStatus: String = SourceStatus.FEED.key,
    val approvalStatus: String = ApprovalStatus.APPROVED.key,
    val bannerKey: String = "",
    val imageUrl: String = "",
    val startDateMillis: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val verifiedAtMillis: Long = 0L,
    val featured: Boolean = false,
    val trending: Boolean = false,
    val active: Boolean = true,
    val createdBy: String = "local",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    fun localizedTitle(isBn: Boolean): String = if (isBn && titleBn.isNotBlank()) titleBn else titleEn
    fun localizedDescription(isBn: Boolean): String =
        if (isBn && descriptionBn.isNotBlank()) descriptionBn else descriptionEn
    fun localizedTerms(isBn: Boolean): String =
        if (isBn && termsBn.isNotBlank()) termsBn else termsEn
    fun localizedEligibility(isBn: Boolean): String =
        if (isBn && eligibilityBn.isNotBlank()) eligibilityBn else eligibilityEn
    fun categoryEnum(): OfferCategory = OfferCategory.fromRaw(category)
    fun dealTypeEnum(): DealType = DealType.fromRaw(dealType)
    fun sourcePlatformEnum(): SourcePlatform = SourcePlatform.fromRaw(sourcePlatform)
    fun sourceStatusEnum(): SourceStatus = SourceStatus.fromRaw(sourceStatus)
    fun approvalStatusEnum(): ApprovalStatus = ApprovalStatus.fromRaw(approvalStatus)
    fun expired(): Boolean = expiresAtMillis > 0L && expiresAtMillis < System.currentTimeMillis()
}

data class Banner(
    val id: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val subtitleEn: String = "",
    val subtitleBn: String = "",
    val badgeText: String = "",
    val bannerKey: String = "banking",
    val imageUrl: String = "",
    val targetOfferId: String = "",
    val targetCategory: String = "",
    val sourceUrl: String = "",
    val expiresAtMillis: Long = 0L,
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    val sourceStatus: String = SourceStatus.FEED.key,
    val createdAtMillis: Long = 0L
) {
    fun localizedTitle(isBn: Boolean): String = if (isBn && titleBn.isNotBlank()) titleBn else titleEn
    fun localizedSubtitle(isBn: Boolean): String =
        if (isBn && subtitleBn.isNotBlank()) subtitleBn else subtitleEn
    fun sourceStatusEnum(): SourceStatus = SourceStatus.fromRaw(sourceStatus)
}

data class NotificationItem(
    val id: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val bodyEn: String = "",
    val bodyBn: String = "",
    val offerId: String = "",
    val category: String = "",
    val sourceStatus: String = SourceStatus.FEED.key,
    val createdAtMillis: Long = 0L
) {
    fun localizedTitle(isBn: Boolean): String = if (isBn && titleBn.isNotBlank()) titleBn else titleEn
    fun localizedBody(isBn: Boolean): String = if (isBn && bodyBn.isNotBlank()) bodyBn else bodyEn
    fun sourceStatusEnum(): SourceStatus = SourceStatus.fromRaw(sourceStatus)
}

data class SavedOffer(
    val offerId: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val merchant: String = "",
    val discountLabel: String = "",
    val category: String = OfferCategory.SHOPPING.key,
    val sourceStatus: String = SourceStatus.FEED.key,
    val savedAtMillis: Long = 0L
) {
    fun localizedTitle(isBn: Boolean): String = if (isBn && titleBn.isNotBlank()) titleBn else titleEn
    fun categoryEnum(): OfferCategory = OfferCategory.fromRaw(category)
    fun sourceStatusEnum(): SourceStatus = SourceStatus.fromRaw(sourceStatus)
}

data class FeedSource(
    val id: String = "",
    val name: String = "",
    val url: String = "",
    val format: String = "RSS",
    val defaultCategory: String = OfferCategory.ONLINE.key,
    val enabled: Boolean = true,
    val lastSyncedAtMillis: Long = 0L,
    val lastCount: Long = 0L
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
