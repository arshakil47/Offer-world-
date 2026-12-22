package com.example.model

enum class SourceSector(
    val key: String,
    val labelEn: String,
    val labelBn: String
) {
    BANK("BANK", "Banks & Cards", "ব্যাংক ও কার্ড"),
    HOSPITAL("HOSPITAL", "Hospitals & Clinics", "হাসপাতাল ও ডায়াগনস্টিক"),
    RESTAURANT("RESTAURANT", "Restaurants & Cafes", "রেস্টুরেন্ট ও ক্যাফে"),
    SUPERMARKET("SUPERMARKET", "Malls & Supermarkets", "শপিং মল ও সুপারশপ"),
    FASHION_ELECTRONICS("FASHION_ELECTRONICS", "Fashion & Electronics", "ফ্যাশন ও ইলেকট্রনিক্স"),
    AVIATION("AVIATION", "Airlines & Aviation", "এয়ারলাইনস ও এভিয়েশন"),
    HOTEL_RESORT("HOTEL_RESORT", "Hotels, Motels & Resorts", "হোটেল, মোটেল ও রিসোর্ট"),
    PARK("PARK", "Theme & Water Parks", "থিম ও ওয়াটার পার্ক"),
    CINEMA("CINEMA", "Cinemas & Events", "সিনেমা ও বিনোদন"),
    TRAVEL("TRAVEL", "Travel & Tourism", "ট্রাভেল ও ট্যুরিজম"),
    ECOMMERCE("ECOMMERCE", "E-commerce", "ই-কমার্স"),
    TELECOM("TELECOM", "Telecom & Digital", "টেলিকম ও ডিজিটাল");

    companion object {
        fun fromKey(raw: String?): SourceSector? =
            entries.firstOrNull { it.key.equals(raw, true) }
    }
}

data class OfficialSite(
    val id: String,
    val name: String,
    val sector: SourceSector,
    val city: String,
    val offersUrl: String,
    val defaultCategory: OfferCategory,
    val defaultDealType: DealType,
    val noteEn: String = "",
    val noteBn: String = "",
    val sourcePlatform: SourcePlatform = SourcePlatform.WEBSITE,
    val facebookUrl: String = "",
    val instagramUrl: String = "",
    val branchesSummary: String = ""
) {
    val domain: String
        get() = offersUrl
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

/**
 * Verified directory of 65 real official Bangladeshi websites across all 12 industries.
 * Zero fake/demo offers: live offers are extracted directly when a site exposes public HTML/JSON-LD,
 * and every card always provides direct access to the official HTTPS website.
 */
object OfficialBangladeshDirectory {
    val popularBanksAndCards: List<String> = listOf(
        "BRAC Bank",
        "EBL",
        "City Bank",
        "Amex",
        "SCB",
        "DBBL",
        "Prime Bank",
        "MTB",
        "UCB",
        "Visa",
        "Mastercard"
    )

    val allSites: List<OfficialSite> = listOf(
        // === 1. BANKS & CARDS (8) ===
        OfficialSite(
            id = "bd_bank_brac",
            name = "BRAC Bank PLC",
            sector = SourceSector.BANK,
            city = "Nationwide",
            offersUrl = "https://www.bracbank.com/en/offers",
            defaultCategory = OfferCategory.BANKING,
            defaultDealType = DealType.BANK_CARD,
            noteEn = "Card discounts, B1G1 dining, EMI & seasonal offers",
            noteBn = "কার্ড ডিসকাউন্ট, বাই ১ গেট ১ ও ইএমআই অফার"
        ),
        OfficialSite(
            id = "bd_bank_ebl",
            name = "Eastern Bank PLC (EBL)",
            sector = SourceSector.BANK,
            city = "Nationwide",
            offersUrl = "https://www.ebl.com.bd/offers",
            defaultCategory = OfferCategory.BANKING,
            defaultDealType = DealType.BANK_CARD,
            noteEn = "EBL cardholder dining, travel, hotel & retail discounts",
            noteBn = "ইবিএল কার্ড ডাইনিং, ট্রাভেল ও শপিং ছাড়"
        ),
        OfficialSite(
            id = "bd_bank_city_amex",
            name = "City Bank / Amex BD",
            sector = SourceSector.BANK,
            city = "Nationwide",
            offersUrl = "https://www.americanexpress.com/en-bd/network/offers/index.html",
            defaultCategory = OfferCategory.BANKING,
            defaultDealType = DealType.BANK_CARD,
            noteEn = "Official American Express Bangladesh offers & B1G1",
            noteBn = "অফিসিয়াল আমেরিকান এক্সপ্রেস বাংলাদেশ অফার"
        ),
        OfficialSite(
            id = "bd_bank_scb",
            name = "Standard Chartered BD",
            sector = SourceSector.BANK,
            city = "Nationwide",
            offersUrl = "https://www.sc.com/bd/promotions/discount-offer/",
            defaultCategory = OfferCategory.BANKING,
            defaultDealType = DealType.BANK_CARD,
            noteEn = "SCB credit/debit card discounts & dining promos",
            noteBn = "স্ট্যান্ডার্ড চার্টার্ড কার্ড ডিসকাউন্ট ও প্রোমো"
        ),
        OfficialSite(
            id = "bd_bank_dbbl",
            name = "Dutch-Bangla Bank (DBBL)",
            sector = SourceSector.BANK,
            city = "Nationwide",
            offersUrl = "https://www.dutchbanglabank.com/cards/credit-cards.html",
            defaultCategory = OfferCategory.BANKING,
            defaultDealType = DealType.BANK_CARD,
            noteEn = "DBBL cards & NexusPay promotions",
            noteBn = "ডিবিবিএল কার্ড ও নেক্সাসপে প্রোমোশন"
        ),
        OfficialSite(
            id = "bd_bank_prime",
            name = "Prime Bank PLC",
            sector = SourceSector.BANK,
            city = "Nationwide",
            offersUrl = "https://www.primebank.com.bd/",
            defaultCategory = OfferCategory.BANKING,
            defaultDealType = DealType.BANK_CARD,
            noteEn = "Prime Bank card offers & festival campaigns",
            noteBn = "প্রাইম ব্যাংক কার্ড অফার ও ক্যাম্পেইন"
        ),
        OfficialSite(
            id = "bd_bank_mtb",
            name = "Mutual Trust Bank (MTB)",
            sector = SourceSector.BANK,
            city = "Nationwide",
            offersUrl = "https://www.mutualtrustbank.com/",
            defaultCategory = OfferCategory.BANKING,
            defaultDealType = DealType.BANK_CARD,
            noteEn = "MTB Delight discounts, travel & dining privileges",
            noteBn = "এমটিবি ডিলাইট ডিসকাউন্ট ও ডাইনিং অফার"
        ),
        OfficialSite(
            id = "bd_bank_ucb",
            name = "United Commercial Bank (UCB)",
            sector = SourceSector.BANK,
            city = "Nationwide",
            offersUrl = "https://www.ucb.com.bd/",
            defaultCategory = OfferCategory.BANKING,
            defaultDealType = DealType.BANK_CARD,
            noteEn = "UCB cardholder offers & EMI campaigns",
            noteBn = "ইউসিবি কার্ড অফার ও ইএমআই ক্যাম্পেইন"
        ),

        // === 2. HOSPITALS, CLINICS & DIAGNOSTICS (6) ===
        OfficialSite(
            id = "bd_hosp_square",
            name = "Square Hospitals Ltd.",
            sector = SourceSector.HOSPITAL,
            city = "Dhaka",
            offersUrl = "https://www.squarehospital.com",
            defaultCategory = OfferCategory.HEALTHCARE,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Health check-up packages, bank card & diagnostic offers",
            noteBn = "হেলথ চেক-আপ প্যাকেজ ও ডায়াগনস্টিক ছাড়"
        ),
        OfficialSite(
            id = "bd_hosp_evercare",
            name = "Evercare Hospital Dhaka",
            sector = SourceSector.HOSPITAL,
            city = "Dhaka",
            offersUrl = "https://www.evercarebd.com",
            defaultCategory = OfferCategory.HEALTHCARE,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Executive health screening & partner bank discounts",
            noteBn = "এক্সিকিউটিভ হেলথ স্ক্রিনিং ও পার্টনার ব্যাংক ছাড়"
        ),
        OfficialSite(
            id = "bd_hosp_united",
            name = "United Hospital Limited",
            sector = SourceSector.HOSPITAL,
            city = "Dhaka",
            offersUrl = "https://www.uhlbd.com",
            defaultCategory = OfferCategory.HEALTHCARE,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Health packages, corporate & cardholder privileges",
            noteBn = "হেলথ প্যাকেজ ও কার্ডহোল্ডার সুবিধা"
        ),
        OfficialSite(
            id = "bd_hosp_labaid",
            name = "LabAid Diagnostics & Hospital",
            sector = SourceSector.HOSPITAL,
            city = "Nationwide",
            offersUrl = "https://labaid.com.bd",
            defaultCategory = OfferCategory.HEALTHCARE,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Pathology, imaging & nationwide diagnostic discounts",
            noteBn = "প্যাথলজি, ইমেজিং ও ডায়াগনস্টিক ডিসকাউন্ট"
        ),
        OfficialSite(
            id = "bd_hosp_popular",
            name = "Popular Diagnostic Centre",
            sector = SourceSector.HOSPITAL,
            city = "Nationwide",
            offersUrl = "https://www.populardiagnostic.com",
            defaultCategory = OfferCategory.HEALTHCARE,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Diagnostic packages, tests & seasonal discounts",
            noteBn = "ডায়াগনস্টিক প্যাকেজ ও মৌসুমি ছাড়"
        ),
        OfficialSite(
            id = "bd_hosp_ibnsina",
            name = "Ibn Sina Trust",
            sector = SourceSector.HOSPITAL,
            city = "Nationwide",
            offersUrl = "https://www.ibnsinatrust.com",
            defaultCategory = OfferCategory.HEALTHCARE,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Diagnostic, lab test & health check-up packages",
            noteBn = "ল্যাব টেস্ট ও হেলথ চেক-আপ প্যাকেজ"
        ),

        // === 3. RESTAURANTS, CAFES & FOOD CHAINS (4) ===
        OfficialSite(
            id = "bd_food_kfc",
            name = "KFC Bangladesh",
            sector = SourceSector.RESTAURANT,
            city = "Nationwide",
            offersUrl = "https://kfc.com.bd",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Meal combos, app-only deals & seasonal buckets",
            noteBn = "মিল কম্বো, অ্যাপ ডিল ও মৌসুমি অফার"
        ),
        OfficialSite(
            id = "bd_food_pizzahut",
            name = "Pizza Hut Bangladesh",
            sector = SourceSector.RESTAURANT,
            city = "Nationwide",
            offersUrl = "https://www.pizzahutbd.com",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.B1G1,
            noteEn = "B1G1 pizza offers, meal boxes & combo deals",
            noteBn = "বাই ১ গেট ১ পিৎজা ও কম্বো অফার"
        ),
        OfficialSite(
            id = "bd_food_dominos",
            name = "Domino's Pizza Bangladesh",
            sector = SourceSector.RESTAURANT,
            city = "Nationwide",
            offersUrl = "https://www.dominos.com.bd",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Everyday value combos, coupons & delivery deals",
            noteBn = "এভরিডে ভ্যালু কম্বো ও ডেলিভারি কুপন"
        ),
        OfficialSite(
            id = "bd_other_foodpanda",
            name = "Foodpanda BD Vouchers",
            sector = SourceSector.RESTAURANT,
            city = "Nationwide",
            offersUrl = "https://www.foodpanda.com.bd/contents/how-to-deal",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Food & grocery voucher guide (app offers)",
            noteBn = "ফুড ও গ্রোসারি ভাউচার গাইড",
            sourcePlatform = SourcePlatform.FOOD_DELIVERY,
            facebookUrl = "https://www.facebook.com/foodpandabd",
            instagramUrl = "https://www.instagram.com/foodpandabd/"
        ),
        OfficialSite(
            id = "bd_food_bfc",
            name = "BFC (Bangladesh Fried Chicken)",
            sector = SourceSector.RESTAURANT,
            city = "Nationwide",
            offersUrl = "https://www.facebook.com/bfcbangladesh",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official Facebook page for combo deals & seasonal promos",
            noteBn = "কম্বো ডিল ও মৌসুমি অফারের অফিসিয়াল ফেসবুক পেজ",
            sourcePlatform = SourcePlatform.FACEBOOK,
            facebookUrl = "https://www.facebook.com/bfcbangladesh",
            branchesSummary = "Dhaka, Chattogram, Sylhet & major cities"
        ),
        OfficialSite(
            id = "bd_food_pizzaburg",
            name = "PizzaBurg",
            sector = SourceSector.RESTAURANT,
            city = "Dhaka",
            offersUrl = "https://www.facebook.com/pizzaburgbd",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.B1G1,
            noteEn = "Official PizzaBurg Facebook page for BOGO & pizza promos",
            noteBn = "পিৎজাবার্গ বাই ১ গেট ১ ও অফারের ফেসবুক পেজ",
            sourcePlatform = SourcePlatform.FACEBOOK,
            facebookUrl = "https://www.facebook.com/pizzaburgbd",
            instagramUrl = "https://www.instagram.com/pizzaburgbd/",
            branchesSummary = "Mirpur, Dhanmondi, Uttara, Banani, Bailey Rd"
        ),
        OfficialSite(
            id = "bd_food_chillox",
            name = "Chillox",
            sector = SourceSector.RESTAURANT,
            city = "Nationwide",
            offersUrl = "https://www.facebook.com/chillox.bd",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official Chillox page for burger combos, BOGO & flash deals",
            noteBn = "চিলক্স বার্গার কম্বো ও অফারের অফিসিয়াল ফেসবুক পেজ",
            sourcePlatform = SourcePlatform.FACEBOOK,
            facebookUrl = "https://www.facebook.com/chillox.bd",
            instagramUrl = "https://www.instagram.com/chillox.bd/",
            branchesSummary = "Dhanmondi, Banani, Uttara, Mirpur, Chattogram, Sylhet"
        ),
        OfficialSite(
            id = "bd_food_madchef",
            name = "Madchef",
            sector = SourceSector.RESTAURANT,
            city = "Dhaka",
            offersUrl = "https://www.facebook.com/madchefbd",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official Madchef social promos & limited-time burger offers",
            noteBn = "ম্যাডশেফ বার্গার ও প্রোমো অফারের ফেসবুক পেজ",
            sourcePlatform = SourcePlatform.FACEBOOK,
            facebookUrl = "https://www.facebook.com/madchefbd",
            branchesSummary = "Dhanmondi, Banani, Uttara, Gulshan"
        ),
        OfficialSite(
            id = "bd_food_burgerking",
            name = "Burger King Bangladesh",
            sector = SourceSector.RESTAURANT,
            city = "Dhaka",
            offersUrl = "https://www.facebook.com/burgerkingbangladesh",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official BK Bangladesh social offers & coupon deals",
            noteBn = "বার্গার কিং বাংলাদেশের অফিসিয়াল অফার পেজ",
            sourcePlatform = SourcePlatform.FACEBOOK,
            facebookUrl = "https://www.facebook.com/burgerkingbangladesh",
            instagramUrl = "https://www.instagram.com/burgerkingbangladesh/"
        ),

        // === 4. SHOPPING MALLS, SUPERMARKETS & RETAIL (4) ===
        OfficialSite(
            id = "bd_mart_shwapno",
            name = "Shwapno Super Shop",
            sector = SourceSector.SUPERMARKET,
            city = "Nationwide",
            offersUrl = "https://www.shwapno.com",
            defaultCategory = OfferCategory.GROCERY,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Weekly grocery offers, card cashback & bundle deals",
            noteBn = "সাপ্তাহিক গ্রোসারি ছাড় ও কার্ড ক্যাশব্যাক"
        ),
        OfficialSite(
            id = "bd_mart_unimart",
            name = "Unimart Bangladesh",
            sector = SourceSector.SUPERMARKET,
            city = "Dhaka",
            offersUrl = "https://unimart.online",
            defaultCategory = OfferCategory.GROCERY,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Fresh grocery promos, combo packs & retail deals",
            noteBn = "গ্রোসারি প্রোমো ও রিটেইল ডিলস"
        ),
        OfficialSite(
            id = "bd_mart_meenabazar",
            name = "Meena Bazar",
            sector = SourceSector.SUPERMARKET,
            city = "Nationwide",
            offersUrl = "https://meenabazaronline.com",
            defaultCategory = OfferCategory.GROCERY,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Supermarket discounts, BOGO & online savings",
            noteBn = "সুপারশপ ডিসকাউন্ট ও অনলাইন সাশ্রয়"
        ),
        OfficialSite(
            id = "bd_mart_aarong",
            name = "Aarong",
            sector = SourceSector.SUPERMARKET,
            city = "Nationwide",
            offersUrl = "https://www.aarong.com",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Seasonal lifestyle, fashion & My Aarong Rewards",
            noteBn = "লাইফস্টাইল, ফ্যাশন ও রিওয়ার্ডস অফার",
            facebookUrl = "https://www.facebook.com/BRAC.Aarong",
            instagramUrl = "https://www.instagram.com/aarong.lifestyle/",
            branchesSummary = "All major cities across Bangladesh"
        ),
        OfficialSite(
            id = "bd_mall_jfp",
            name = "Jamuna Future Park",
            sector = SourceSector.SUPERMARKET,
            city = "Dhaka",
            offersUrl = "https://www.jamunafuturepark.com",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Mall-wide festivals, brand sales & entertainment events",
            noteBn = "যমুনা ফিউচার পার্ক মল অফার, সেল ও ইভেন্ট",
            facebookUrl = "https://www.facebook.com/jamunafuturepark",
            instagramUrl = "https://www.instagram.com/jamunafuturepark/",
            branchesSummary = "Kuril, Progoti Sarani, Dhaka"
        ),
        OfficialSite(
            id = "bd_mall_bcity",
            name = "Bashundhara City Mall",
            sector = SourceSector.SUPERMARKET,
            city = "Dhaka",
            offersUrl = "https://www.facebook.com/bashundharacityshoppingcomplex",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Panthapath mall discounts, festival promos & brand sales",
            noteBn = "বসুন্ধরা সিটি শপিং কমপ্লেক্সের ছাড় ও উৎসব অফার",
            sourcePlatform = SourcePlatform.FACEBOOK,
            facebookUrl = "https://www.facebook.com/bashundharacityshoppingcomplex",
            branchesSummary = "Panthapath, Dhaka"
        ),
        OfficialSite(
            id = "bd_mart_agora",
            name = "Agora Super Shop",
            sector = SourceSector.SUPERMARKET,
            city = "Nationwide",
            offersUrl = "https://www.agorasuperstores.com",
            defaultCategory = OfferCategory.GROCERY,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Weekly grocery specials, member & bank card discounts",
            noteBn = "সাপ্তাহিক গ্রোসারি ও কার্ড ডিসকাউন্ট",
            facebookUrl = "https://www.facebook.com/AgoraSuperStores",
            branchesSummary = "Dhaka, Chattogram, Sylhet"
        ),
        OfficialSite(
            id = "bd_mall_shimanto",
            name = "Shimanto Shambhar",
            sector = SourceSector.SUPERMARKET,
            city = "Dhaka",
            offersUrl = "https://www.facebook.com/shimantoshambhar",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Dhanmondi shopping mall events & brand discount campaigns",
            noteBn = "সীমান্ত সম্ভার শপিং মলের ব্র্যান্ড ছাড় ও ইভেন্ট",
            sourcePlatform = SourcePlatform.FACEBOOK,
            facebookUrl = "https://www.facebook.com/shimantoshambhar",
            branchesSummary = "Dhanmondi, Dhaka"
        ),

        // === 5. FASHION, LIFESTYLE & ELECTRONICS (8) ===
        OfficialSite(
            id = "bd_fash_apex",
            name = "Apex Footwear",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://apexfootwearltd.com",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Footwear clearance sales & festival promotions",
            noteBn = "ফুটওয়্যার সেল ও উৎসবের ছাড়"
        ),
        OfficialSite(
            id = "bd_fash_bata",
            name = "Bata Bangladesh",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://www.batabd.com",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Bata BD discounts, vouchers & seasonal collections",
            noteBn = "বাটা ডিসকাউন্ট, ভাউচার ও মৌসুমি অফার"
        ),
        OfficialSite(
            id = "bd_elec_walton",
            name = "Walton Bangladesh",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://waltonbd.com",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.EMI,
            noteEn = "Appliances, phones, cashback & 0% EMI campaigns",
            noteBn = "ইলেকট্রনিক্স ক্যাশব্যাক ও ০% ইএমআই অফার"
        ),
        OfficialSite(
            id = "bd_elec_singer",
            name = "Singer Bangladesh",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://www.singerbd.com",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.EMI,
            noteEn = "Home appliance promos, exchange & installment offers",
            noteBn = "হোম অ্যাপ্লায়েন্স প্রোমো ও কিস্তি সুবিধা"
        ),
        OfficialSite(
            id = "bd_elec_samsung",
            name = "Samsung Bangladesh",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://www.samsung.com/bd",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.CASHBACK,
            noteEn = "Official Galaxy & TV cashback, EMI & bundle offers",
            noteBn = "অফিসিয়াল গ্যালাক্সি ও টিভি ক্যাশব্যাক ও ইএমআই"
        ),
        OfficialSite(
            id = "bd_fash_yellow",
            name = "Yellow Clothing",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://www.yellowclothing.net",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Contemporary apparel sales & member offers",
            noteBn = "ফ্যাশন সেল ও মেম্বার অফার"
        ),
        OfficialSite(
            id = "bd_fash_sailor",
            name = "Sailor",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://www.sailor.clothing",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Seasonal fashion discounts & online promos",
            noteBn = "মৌসুমি ফ্যাশন ডিসকাউন্ট ও অনলাইন প্রোমো"
        ),
        OfficialSite(
            id = "bd_fash_ecstasy",
            name = "Ecstasy",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://ecstasybd.com",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Lifestyle apparel deals & festive discounts",
            noteBn = "লাইফস্টাইল পোশাক ডিল ও উৎসব ছাড়",
            facebookUrl = "https://www.facebook.com/ecstasy.lifestyle"
        ),
        OfficialSite(
            id = "bd_fash_richman",
            name = "Richman",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://www.richmanbd.com",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Menswear seasonal sales & festive campaigns",
            noteBn = "মেনসওয়্যার মৌসুমি সেল ও উৎসব ছাড়",
            facebookUrl = "https://www.facebook.com/RichmanOfficial"
        ),
        OfficialSite(
            id = "bd_fash_catseye",
            name = "Cats Eye",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://catseye.com.bd",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Clothing discounts & bank card partner offers",
            noteBn = "ক্যাটস আই ফ্যাশন ডিসকাউন্ট ও কার্ড অফার",
            facebookUrl = "https://www.facebook.com/catseyeltd"
        ),
        OfficialSite(
            id = "bd_fash_lereve",
            name = "Le Reve",
            sector = SourceSector.FASHION_ELECTRONICS,
            city = "Nationwide",
            offersUrl = "https://www.lerevecraze.com",
            defaultCategory = OfferCategory.FASHION,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Fashion sales, online vouchers & Eid promotions",
            noteBn = "লা রিভ ফ্যাশন সেল ও অনলাইন ভাউচার",
            facebookUrl = "https://www.facebook.com/lerevecraze",
            instagramUrl = "https://www.instagram.com/lerevecraze/"
        ),

        // === 6. AIRLINES & AVIATION (4) ===
        OfficialSite(
            id = "bd_air_biman",
            name = "Biman Bangladesh Airlines",
            sector = SourceSector.AVIATION,
            city = "Nationwide",
            offersUrl = "https://www.biman-airlines.com",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Domestic & international fare promos and travel notices",
            noteBn = "দেশি ও আন্তর্জাতিক ফ্লাইট ভাড়া ছাড় ও নোটিশ"
        ),
        OfficialSite(
            id = "bd_air_usbangla",
            name = "US-Bangla Airlines",
            sector = SourceSector.AVIATION,
            city = "Nationwide",
            offersUrl = "https://www.usbair.com",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Flight deals, bank partner discounts & holiday packages",
            noteBn = "ফ্লাইট ডিল, ব্যাংক পার্টনার ছাড় ও হলিডে প্যাকেজ"
        ),
        OfficialSite(
            id = "bd_air_novoair",
            name = "NOVOAIR",
            sector = SourceSector.AVIATION,
            city = "Nationwide",
            offersUrl = "https://www.flynovoair.com",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Current flight promos, EMI fares & seasonal offers",
            noteBn = "ফ্লাইট প্রোমো, ইএমআই টিকিট ও মৌসুমি অফার"
        ),
        OfficialSite(
            id = "bd_air_airastra",
            name = "Air Astra",
            sector = SourceSector.AVIATION,
            city = "Nationwide",
            offersUrl = "https://airastra.com",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Domestic route deals, bank card promos & offers",
            noteBn = "অভ্যন্তরীণ রুট ডিল ও ব্যাংক কার্ড প্রোমো"
        ),

        // === 7. HOTELS, MOTELS & RESORTS (13) ===
        OfficialSite(
            id = "bd_hotel_sonargaon",
            name = "Pan Pacific Sonargaon Dhaka",
            sector = SourceSector.HOTEL_RESORT,
            city = "Dhaka",
            offersUrl = "https://www.panpacific.com/en/hotels-and-resorts/pp-sonargaon-dhaka/offers.html",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.B1G1,
            noteEn = "Stay packages, B1G1 buffet & seasonal dining offers",
            noteBn = "স্টে প্যাকেজ, বাই ১ গেট ১ বুফে ও ডাইনিং অফার"
        ),
        OfficialSite(
            id = "bd_hotel_intercon",
            name = "InterContinental Dhaka",
            sector = SourceSector.HOTEL_RESORT,
            city = "Dhaka",
            offersUrl = "https://www.ihg.com/intercontinental/hotels/us/en/dhaka/dacha/hoteloffer",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official luxury room, weekend & dining packages",
            noteBn = "লাক্সারি রুম, উইকেন্ড ও ডাইনিং প্যাকেজ"
        ),
        OfficialSite(
            id = "bd_hotel_radisson",
            name = "Radisson Blu Dhaka",
            sector = SourceSector.HOTEL_RESORT,
            city = "Dhaka",
            offersUrl = "https://www.radissonhotels.com/en-us/hotels/radisson-blu-dhaka-water-garden/sustainability-certifications/deals",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Water Garden hotel specials, buffet & staycation deals",
            noteBn = "র‍্যাডিসন ব্লু স্পেশাল, বুফে ও স্টে প্যাকেজ"
        ),
        OfficialSite(
            id = "bd_hotel_westin",
            name = "The Westin Dhaka",
            sector = SourceSector.HOTEL_RESORT,
            city = "Dhaka",
            offersUrl = "https://www.marriott.com/hotels/travel/dacwi-the-westin-dhaka/",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.B1G1,
            noteEn = "Room offers, Seasonal Tastes buffet & card deals",
            noteBn = "রুম অফার, বুফে ও কার্ড ডিসকাউন্ট"
        ),
        OfficialSite(
            id = "bd_hotel_lemeridien",
            name = "Le Méridien Dhaka",
            sector = SourceSector.HOTEL_RESORT,
            city = "Dhaka",
            offersUrl = "https://www.marriott.com/hotels/travel/dacmd-le-meridien-dhaka/",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.B1G1,
            noteEn = "Stay packages & Latest Recipe dining promos",
            noteBn = "স্টে প্যাকেজ ও ডাইনিং প্রোমো"
        ),
        OfficialSite(
            id = "bd_hotel_sheraton",
            name = "Sheraton Dhaka",
            sector = SourceSector.HOTEL_RESORT,
            city = "Dhaka",
            offersUrl = "https://www.marriott.com/hotels/travel/dacsi-sheraton-dhaka/",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.B1G1,
            noteEn = "Garden Kitchen buffet & Banani stay offers",
            noteBn = "গার্ডেন কিচেন বুফে ও বনানী স্টে অফার"
        ),
        OfficialSite(
            id = "bd_hotel_longbeach",
            name = "Long Beach Hotel Cox's Bazar",
            sector = SourceSector.HOTEL_RESORT,
            city = "Cox's Bazar",
            offersUrl = "https://longbeachhotelbd.com/",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Sea-view rooms, family & honeymoon packages",
            noteBn = "সি-ভিউ রুম, ফ্যামিলি ও হানিমুন প্যাকেজ"
        ),
        OfficialSite(
            id = "bd_resort_seapearl",
            name = "Sea Pearl Beach Resort & Spa",
            sector = SourceSector.HOTEL_RESORT,
            city = "Cox's Bazar",
            offersUrl = "https://seapearlcoxsbazar.com/offers",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Inani beach resort packages, water park & bank offers",
            noteBn = "ইনানী বিচ রিসোর্ট প্যাকেজ ও ব্যাংক অফার"
        ),
        OfficialSite(
            id = "bd_resort_sayeman",
            name = "Sayeman Beach Resort",
            sector = SourceSector.HOTEL_RESORT,
            city = "Cox's Bazar",
            offersUrl = "https://sayemanresort.com/",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Beachfront resort promotions & seasonal discounts",
            noteBn = "বিচফ্রন্ট রিসোর্ট প্রোমো ও মৌসুমি ছাড়"
        ),
        OfficialSite(
            id = "bd_resort_dusai",
            name = "DuSai Resort & Spa",
            sector = SourceSector.HOTEL_RESORT,
            city = "Sylhet",
            offersUrl = "https://dusairesorts.com/",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Moulvibazar luxury eco-resort packages & offers",
            noteBn = "মৌলভীবাজার ইকো-রিসোর্ট প্যাকেজ ও অফার"
        ),
        OfficialSite(
            id = "bd_resort_grandsultan",
            name = "Grand Sultan Tea Resort & Golf",
            sector = SourceSector.HOTEL_RESORT,
            city = "Sylhet",
            offersUrl = "https://www.grandsultanresort.com/",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Srimangal tea resort packages & seasonal offers",
            noteBn = "শ্রীমঙ্গল টি-রিসোর্ট প্যাকেজ ও অফার"
        ),
        OfficialSite(
            id = "bd_resort_palace",
            name = "The Palace Luxury Resort",
            sector = SourceSector.HOTEL_RESORT,
            city = "Sylhet",
            offersUrl = "https://www.thepalacelife.com/",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Habiganj hill resort stays & group packages",
            noteBn = "হবিগঞ্জ হিল রিসোর্ট ও গ্রুপ প্যাকেজ"
        ),
        OfficialSite(
            id = "bd_motel_parjatan",
            name = "Bangladesh Parjatan Motels",
            sector = SourceSector.HOTEL_RESORT,
            city = "Nationwide",
            offersUrl = "https://hotels.gov.bd/",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official govt. Parjatan motels & hotels booking portal",
            noteBn = "সরকারি পর্যটন মোটেল ও হোটেল বুকিং পোর্টাল"
        ),

        // === 8. THEME, AMUSEMENT & WATER PARKS (4) ===
        OfficialSite(
            id = "bd_park_fantasy",
            name = "Fantasy Kingdom",
            sector = SourceSector.PARK,
            city = "Dhaka",
            offersUrl = "https://fantasykingdom.net/",
            defaultCategory = OfferCategory.ENTERTAINMENT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Theme park, Water Kingdom & Resort combo ticket offers",
            noteBn = "থিম পার্ক, ওয়াটার কিংডম ও রিসোর্ট কম্বো অফার"
        ),
        OfficialSite(
            id = "bd_park_nandan",
            name = "Nandan Park",
            sector = SourceSector.PARK,
            city = "Dhaka",
            offersUrl = "https://nandanpark.com.bd/",
            defaultCategory = OfferCategory.ENTERTAINMENT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Water World & amusement park entry/ride packages",
            noteBn = "ওয়াটার ওয়ার্ল্ড ও পার্ক টিকিট প্যাকেজ"
        ),
        OfficialSite(
            id = "bd_park_toggi",
            name = "Toggi Fun World",
            sector = SourceSector.PARK,
            city = "Dhaka",
            offersUrl = "https://www.toggifunworld.com/",
            defaultCategory = OfferCategory.ENTERTAINMENT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Indoor VR/AR theme park packages & group deals",
            noteBn = "ইনডোর থিম পার্ক প্যাকেজ ও গ্রুপ ডিল"
        ),
        OfficialSite(
            id = "bd_park_manabay",
            name = "Mana Bay Water Park",
            sector = SourceSector.PARK,
            city = "Dhaka",
            offersUrl = "https://www.manabay.com/",
            defaultCategory = OfferCategory.ENTERTAINMENT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Gazaria water park ticket bundles & promo offers",
            noteBn = "মানা বে ওয়াটার পার্ক টিকিট ও প্রোমো অফার"
        ),

        // === 9. CINEMAS, ENTERTAINMENT & EVENTS (2) ===
        OfficialSite(
            id = "bd_cine_star",
            name = "Star Cineplex",
            sector = SourceSector.CINEMA,
            city = "Nationwide",
            offersUrl = "https://www.starcineplex.com",
            defaultCategory = OfferCategory.ENTERTAINMENT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Movie ticket promos, bank card & festive screenings",
            noteBn = "মুভি টিকিট প্রোমো ও ব্যাংক কার্ড অফার"
        ),
        OfficialSite(
            id = "bd_cine_blockbuster",
            name = "Blockbuster Cinemas",
            sector = SourceSector.CINEMA,
            city = "Dhaka",
            offersUrl = "https://blockbusterbd.com",
            defaultCategory = OfferCategory.ENTERTAINMENT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Cinema ticket deals, combo snacks & student promos",
            noteBn = "সিনেমা টিকিট ডিল ও স্ন্যাক কম্বো অফার"
        ),

        // === 10. TRAVEL AGENCIES, TOURS & TOURISM (3) ===
        OfficialSite(
            id = "bd_other_sharetrip",
            name = "ShareTrip Promotions",
            sector = SourceSector.TRAVEL,
            city = "Nationwide",
            offersUrl = "https://sharetrip.net/promotions",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Flight, hotel, tour & bank card promo campaigns",
            noteBn = "ফ্লাইট, হোটেল, ট্যুর ও ব্যাংক কার্ড প্রোমো"
        ),
        OfficialSite(
            id = "bd_other_gozayaan",
            name = "GoZayaan Offers",
            sector = SourceSector.TRAVEL,
            city = "Nationwide",
            offersUrl = "https://gozayaan.com/offers",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official GoZayaan flight, hotel & resort discounts",
            noteBn = "গোযায়ান ফ্লাইট, হোটেল ও রিসোর্ট ছাড়"
        ),
        OfficialSite(
            id = "bd_trav_shohoz",
            name = "Shohoz",
            sector = SourceSector.TRAVEL,
            city = "Nationwide",
            offersUrl = "https://www.shohoz.com",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Bus, launch, train & event ticket promotions",
            noteBn = "বাস, লঞ্চ, ট্রেন ও ইভেন্ট টিকিট অফার"
        ),

        // === 11. E-COMMERCE (2) ===
        OfficialSite(
            id = "bd_other_daraz",
            name = "Daraz Mega Deals",
            sector = SourceSector.ECOMMERCE,
            city = "Nationwide",
            offersUrl = "https://www.daraz.com.bd/mega-deals/",
            defaultCategory = OfferCategory.ONLINE,
            defaultDealType = DealType.ONLINE_DEAL,
            noteEn = "Daraz Bangladesh flash sales, vouchers & bank deals",
            noteBn = "দারাজ বাংলাদেশ ফ্ল্যাশ সেল ও ব্যাংক অফার"
        ),
        OfficialSite(
            id = "bd_other_chaldal",
            name = "Chaldal Offers",
            sector = SourceSector.ECOMMERCE,
            city = "Dhaka",
            offersUrl = "https://chaldal.com/offers",
            defaultCategory = OfferCategory.GROCERY,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Live grocery discounts & bundle offers",
            noteBn = "গ্রোসারি ডিসকাউন্ট ও বান্ডেল অফার",
            facebookUrl = "https://www.facebook.com/chaldalcom"
        ),
        OfficialSite(
            id = "bd_ecom_pickaboo",
            name = "Pickaboo",
            sector = SourceSector.ECOMMERCE,
            city = "Nationwide",
            offersUrl = "https://www.pickaboo.com",
            defaultCategory = OfferCategory.ONLINE,
            defaultDealType = DealType.EMI,
            noteEn = "Electronics, mobile flash deals, promo codes & 0% EMI",
            noteBn = "ইলেকট্রনিক্স, মোবাইল ফ্ল্যাশ ডিল ও ০% ইএমআই",
            facebookUrl = "https://www.facebook.com/pickaboocom",
            instagramUrl = "https://www.instagram.com/pickaboobd/"
        ),
        OfficialSite(
            id = "bd_ecom_startech",
            name = "Star Tech",
            sector = SourceSector.ECOMMERCE,
            city = "Nationwide",
            offersUrl = "https://www.startech.com.bd/information/offer",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "PC, laptop, gadget campaigns & cashback offers",
            noteBn = "পিসি, ল্যাপটপ ও গ্যাজেট ক্যাম্পেইন ও ছাড়",
            facebookUrl = "https://www.facebook.com/star.tech.ltd"
        ),
        OfficialSite(
            id = "bd_ecom_ryans",
            name = "Ryans Computers",
            sector = SourceSector.ECOMMERCE,
            city = "Nationwide",
            offersUrl = "https://www.ryanscomputers.com/deals",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Tech deals, seasonal discounts & EMI campaigns",
            noteBn = "টেক ডিল, মৌসুমি ছাড় ও ইএমআই ক্যাম্পেইন",
            facebookUrl = "https://www.facebook.com/ryanscomputers"
        ),
        OfficialSite(
            id = "bd_ecom_rokomari",
            name = "Rokomari.com",
            sector = SourceSector.ECOMMERCE,
            city = "Nationwide",
            offersUrl = "https://www.rokomari.com",
            defaultCategory = OfferCategory.ONLINE,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Book fairs, promo codes & cashback offers",
            noteBn = "বইমেলা, প্রোমো কোড ও ক্যাশব্যাক অফার",
            facebookUrl = "https://www.facebook.com/rokomari"
        ),
        OfficialSite(
            id = "bd_ecom_othoba",
            name = "Othoba.com",
            sector = SourceSector.ECOMMERCE,
            city = "Nationwide",
            offersUrl = "https://www.othoba.com",
            defaultCategory = OfferCategory.ONLINE,
            defaultDealType = DealType.ONLINE_DEAL,
            noteEn = "Online marketplace flash sales & voucher codes",
            noteBn = "অনলাইন মার্কেটপ্লেস ফ্ল্যাশ সেল ও ভাউচার",
            facebookUrl = "https://www.facebook.com/othobabd"
        ),

        // === 12. TELECOM, INTERNET & DIGITAL SERVICES (7) ===
        OfficialSite(
            id = "bd_tel_gp",
            name = "Grameenphone",
            sector = SourceSector.TELECOM,
            city = "Nationwide",
            offersUrl = "https://www.grameenphone.com",
            defaultCategory = OfferCategory.TELECOM,
            defaultDealType = DealType.CASHBACK,
            noteEn = "MyGP internet packs, GPStar partner discounts & recharge offers",
            noteBn = "মাইজিপি ইন্টারনেট, জিপি স্টার ও রিচার্জ অফার"
        ),
        OfficialSite(
            id = "bd_tel_robi",
            name = "Robi Axiata",
            sector = SourceSector.TELECOM,
            city = "Nationwide",
            offersUrl = "https://www.robi.com.bd",
            defaultCategory = OfferCategory.TELECOM,
            defaultDealType = DealType.CASHBACK,
            noteEn = "Robi Elite discounts, data bundles & digital cashback",
            noteBn = "রবি এলিট ছাড়, ডেটা বান্ডেল ও ক্যাশব্যাক"
        ),
        OfficialSite(
            id = "bd_tel_bl",
            name = "Banglalink",
            sector = SourceSector.TELECOM,
            city = "Nationwide",
            offersUrl = "https://www.banglalink.net",
            defaultCategory = OfferCategory.TELECOM,
            defaultDealType = DealType.CASHBACK,
            noteEn = "Orange Club offers, MyBL data deals & promos",
            noteBn = "অরেঞ্জ ক্লাব ও মাইবিএল ডেটা অফার"
        ),
        OfficialSite(
            id = "bd_tel_teletalk",
            name = "Teletalk Bangladesh",
            sector = SourceSector.TELECOM,
            city = "Nationwide",
            offersUrl = "https://www.teletalk.com.bd",
            defaultCategory = OfferCategory.TELECOM,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official Teletalk data, voice & student packages",
            noteBn = "টেলিটক ডেটা, ভয়েস ও স্টুডেন্ট প্যাকেজ"
        ),
        OfficialSite(
            id = "bd_other_bkash",
            name = "bKash Campaigns",
            sector = SourceSector.TELECOM,
            city = "Nationwide",
            offersUrl = "https://www.bkash.com/en/campaign",
            defaultCategory = OfferCategory.CASHBACK_EMI,
            defaultDealType = DealType.CASHBACK,
            noteEn = "Official bKash cashback, coupon & merchant campaigns",
            noteBn = "বিকাশ ক্যাশব্যাক, কুপন ও মার্চেন্ট ক্যাম্পেইন"
        ),
        OfficialSite(
            id = "bd_other_nagad",
            name = "Nagad Offers",
            sector = SourceSector.TELECOM,
            city = "Nationwide",
            offersUrl = "https://www.mynagad.com/offers/",
            defaultCategory = OfferCategory.CASHBACK_EMI,
            defaultDealType = DealType.CASHBACK,
            noteEn = "Official Nagad cashback & instant discount offers",
            noteBn = "নগদ ক্যাশব্যাক ও ইনস্ট্যান্ট ডিসকাউন্ট অফার"
        ),
        OfficialSite(
            id = "bd_dig_pathao",
            name = "Pathao",
            sector = SourceSector.TELECOM,
            city = "Nationwide",
            offersUrl = "https://pathao.com",
            defaultCategory = OfferCategory.TELECOM,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Pathao ride, food & parcel promo campaigns",
            noteBn = "পাঠাও রাইড, ফুড ও পার্সেল প্রোমো অফার",
            sourcePlatform = SourcePlatform.FOOD_DELIVERY,
            facebookUrl = "https://www.facebook.com/pathaobd",
            instagramUrl = "https://www.instagram.com/pathaobd/"
        ),
        OfficialSite(
            id = "bd_mfs_upay",
            name = "Upay Offers",
            sector = SourceSector.TELECOM,
            city = "Nationwide",
            offersUrl = "https://www.upaybd.com/offers",
            defaultCategory = OfferCategory.CASHBACK_EMI,
            defaultDealType = DealType.CASHBACK,
            noteEn = "Upay MFS cashback & merchant discount campaigns",
            noteBn = "উপায় ক্যাশব্যাক ও মার্চেন্ট ডিসকাউন্ট অফার",
            sourcePlatform = SourcePlatform.MFS_BANK,
            facebookUrl = "https://www.facebook.com/upaybangladesh"
        )
    )

    fun countBySector(sector: SourceSector): Int =
        allSites.count { it.sector == sector }
}
