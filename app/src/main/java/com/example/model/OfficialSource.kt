package com.example.model

enum class SourceSector(
    val key: String,
    val labelEn: String,
    val labelBn: String
) {
    BANK("BANK", "Banks & Cards", "ব্যাংক ও কার্ড"),
    AVIATION("AVIATION", "Aviation", "এভিয়েশন / এয়ারলাইনস"),
    HOTEL("HOTEL", "Hotels", "হোটেল"),
    RESORT_MOTEL("RESORT_MOTEL", "Resorts & Motels", "রিসোর্ট ও মোটেল"),
    PARK("PARK", "Parks", "পার্ক ও ওয়াটার পার্ক"),
    OTHER("OTHER", "Travel, Apps & Retail", "ট্রাভেল, অ্যাপ ও শপিং");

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
    val noteBn: String = ""
) {
    val domain: String
        get() = offersUrl
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

/**
 * Verified directory of real official Bangladeshi bank, aviation, hotel, resort, motel,
 * amusement park, travel, fintech, and retail offer websites.
 * Zero fake/demo offers: live offers are extracted directly when a site exposes public HTML/JSON-LD,
 * and every card always provides direct access to the official HTTPS website.
 */
object OfficialBangladeshDirectory {
    val allSites: List<OfficialSite> = listOf(
        // === BANKS & CARDS ===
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

        // === AVIATION / AIRLINES ===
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

        // === HOTELS ===
        OfficialSite(
            id = "bd_hotel_sonargaon",
            name = "Pan Pacific Sonargaon Dhaka",
            sector = SourceSector.HOTEL,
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
            sector = SourceSector.HOTEL,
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
            sector = SourceSector.HOTEL,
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
            sector = SourceSector.HOTEL,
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
            sector = SourceSector.HOTEL,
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
            sector = SourceSector.HOTEL,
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
            sector = SourceSector.HOTEL,
            city = "Cox's Bazar",
            offersUrl = "https://longbeachhotelbd.com/",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Sea-view rooms, family & honeymoon packages",
            noteBn = "সি-ভিউ রুম, ফ্যামিলি ও হানিমুন প্যাকেজ"
        ),

        // === RESORTS & MOTELS ===
        OfficialSite(
            id = "bd_resort_seapearl",
            name = "Sea Pearl Beach Resort & Spa",
            sector = SourceSector.RESORT_MOTEL,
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
            sector = SourceSector.RESORT_MOTEL,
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
            sector = SourceSector.RESORT_MOTEL,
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
            sector = SourceSector.RESORT_MOTEL,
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
            sector = SourceSector.RESORT_MOTEL,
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
            sector = SourceSector.RESORT_MOTEL,
            city = "Nationwide",
            offersUrl = "https://hotels.gov.bd/",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official govt. Parjatan motels & hotels booking portal",
            noteBn = "সরকারি পর্যটন মোটেল ও হোটেল বুকিং পোর্টাল"
        ),

        // === AMUSEMENT & WATER PARKS ===
        OfficialSite(
            id = "bd_park_fantasy",
            name = "Fantasy Kingdom",
            sector = SourceSector.PARK,
            city = "Dhaka",
            offersUrl = "https://fantasykingdom.net/",
            defaultCategory = OfferCategory.TRAVEL,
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
            defaultCategory = OfferCategory.TRAVEL,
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
            defaultCategory = OfferCategory.TRAVEL,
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
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Gazaria water park ticket bundles & promo offers",
            noteBn = "মানা বে ওয়াটার পার্ক টিকিট ও প্রোমো অফার"
        ),

        // === OTHER BD TRAVEL, FINTECH & SHOPPING ===
        OfficialSite(
            id = "bd_other_bkash",
            name = "bKash Campaigns",
            sector = SourceSector.OTHER,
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
            sector = SourceSector.OTHER,
            city = "Nationwide",
            offersUrl = "https://www.mynagad.com/offers/",
            defaultCategory = OfferCategory.CASHBACK_EMI,
            defaultDealType = DealType.CASHBACK,
            noteEn = "Official Nagad cashback & instant discount offers",
            noteBn = "নগদ ক্যাশব্যাক ও ইনস্ট্যান্ট ডিসকাউন্ট অফার"
        ),
        OfficialSite(
            id = "bd_other_sharetrip",
            name = "ShareTrip Promotions",
            sector = SourceSector.OTHER,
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
            sector = SourceSector.OTHER,
            city = "Nationwide",
            offersUrl = "https://gozayaan.com/offers",
            defaultCategory = OfferCategory.TRAVEL,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Official GoZayaan flight, hotel & resort discounts",
            noteBn = "গোযায়ান ফ্লাইট, হোটেল ও রিসোর্ট ছাড়"
        ),
        OfficialSite(
            id = "bd_other_chaldal",
            name = "Chaldal Offers",
            sector = SourceSector.OTHER,
            city = "Dhaka",
            offersUrl = "https://chaldal.com/offers",
            defaultCategory = OfferCategory.SHOPPING,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Live grocery discounts & bundle offers",
            noteBn = "গ্রোসারি ডিসকাউন্ট ও বান্ডেল অফার"
        ),
        OfficialSite(
            id = "bd_other_daraz",
            name = "Daraz Mega Deals",
            sector = SourceSector.OTHER,
            city = "Nationwide",
            offersUrl = "https://www.daraz.com.bd/mega-deals/",
            defaultCategory = OfferCategory.ONLINE,
            defaultDealType = DealType.ONLINE_DEAL,
            noteEn = "Daraz Bangladesh flash sales, vouchers & bank deals",
            noteBn = "দারাজ বাংলাদেশ ফ্ল্যাশ সেল ও ব্যাংক অফার"
        ),
        OfficialSite(
            id = "bd_other_foodpanda",
            name = "Foodpanda BD Vouchers",
            sector = SourceSector.OTHER,
            city = "Nationwide",
            offersUrl = "https://www.foodpanda.com.bd/contents/how-to-deal",
            defaultCategory = OfferCategory.RESTAURANT,
            defaultDealType = DealType.DISCOUNT,
            noteEn = "Food & grocery voucher guide (app offers)",
            noteBn = "ফুড ও গ্রোসারি ভাউচার গাইড"
        )
    )

    fun countBySector(sector: SourceSector): Int =
        allSites.count { it.sector == sector }
}
