package com.example.data

import com.example.model.ApprovalStatus
import com.example.model.DealType
import com.example.model.FeedSource
import com.example.model.Offer
import com.example.model.OfferCategory
import com.example.model.OfficialSite
import com.example.model.SourcePlatform
import com.example.model.SourceStatus
import com.example.util.ImageHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.IOException
import java.io.StringReader
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

data class MultiSourceFetchResult(
    val offers: List<Offer>,
    val successfulSources: List<String>,
    val failedSources: Map<String, String>
)

data class OfficialSitesScanResult(
    val offers: List<Offer>,
    val siteStatuses: Map<String, String>,
    val successfulSites: Int
)

data class UrlExtractResult(
    val draftOffer: Offer,
    val accessLimited: Boolean,
    val statusMessage: String
)

data class MetaGraphScanResult(
    val offers: List<Offer>,
    val statusMessage: String,
    val successfulPages: Int
)

/**
 * Fetches real, live offers from public HTTPS websites & keyless APIs:
 * - Slickdeals Frontpage & Popular Deals RSS (consumer shopping, tech, food, fashion, travel)
 * - CheapShark Public Deals JSON API (digital game price drops with real savings %)
 * - GamerPower Public Giveaways JSON API (free software/games/loot deals)
 * - Any admin-added permitted HTTPS JSON/RSS feed
 *
 * Includes resilient timeouts + retry backoff for bad internet, strict HTTPS checks,
 * HTML image extraction, smart categorization, and zero fake/demo data.
 */
class FeedCollectorService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(18, TimeUnit.SECONDS)
        .followRedirects(true)
        .retryOnConnectionFailure(true)
        .build()
) {
    suspend fun fetchFromAllSources(sources: List<FeedSource>): MultiSourceFetchResult =
        withContext(Dispatchers.IO) {
            val allOffers = mutableListOf<Offer>()
            val okSources = mutableListOf<String>()
            val failed = linkedMapOf<String, String>()

            sources.filter { it.enabled }.forEach { source ->
                fetchOffers(source, "live_feed")
                    .onSuccess { list ->
                        if (list.isNotEmpty()) {
                            allOffers.addAll(list)
                            okSources.add(source.name)
                        } else {
                            failed[source.name] = "No active deals returned"
                        }
                    }
                    .onFailure { err ->
                        failed[source.name] = err.localizedMessage ?: "Connection failed"
                    }
            }

            val deduped = deduplicateOffers(allOffers)

            MultiSourceFetchResult(
                offers = deduped,
                successfulSources = okSources,
                failedSources = failed
            )
        }

    /**
     * Live-scans official Bangladeshi bank, aviation, hotel, resort, motel, park & travel HTML pages
     * in parallel batches of 5. Extracts ONLY genuine offers found via JSON-LD or real promo blocks,
     * with real extracted deadlines (or 0L when a site doesn't expose one — never fabricated).
     */
    suspend fun fetchFromOfficialSites(sites: List<OfficialSite>): OfficialSitesScanResult =
        withContext(Dispatchers.IO) {
            val allOffers = mutableListOf<Offer>()
            val statuses = linkedMapOf<String, String>()
            var okCount = 0

            sites.chunked(5).forEach { batch ->
                val results = coroutineScope {
                    batch.map { site ->
                        async {
                            site to scanSingleOfficialSite(site)
                        }
                    }.awaitAll()
                }
                results.forEach { (site, outcome) ->
                    outcome
                        .onSuccess { list ->
                            if (list.isNotEmpty()) {
                                allOffers.addAll(list)
                                statuses[site.id] = "${list.size} live offer(s)"
                                okCount++
                            } else {
                                statuses[site.id] = "Dynamic page — open official site"
                            }
                        }
                        .onFailure { err ->
                            statuses[site.id] = err.localizedMessage?.take(60) ?: "Unreachable"
                        }
                }
            }

            val deduped = deduplicateOffers(allOffers)
            OfficialSitesScanResult(
                offers = deduped,
                siteStatuses = statuses,
                successfulSites = okCount
            )
        }

    private suspend fun scanSingleOfficialSite(site: OfficialSite): Result<List<Offer>> {
        return try {
            if (!ImageHelper.isSafeHttpsUrl(site.offersUrl)) {
                return Result.failure(IllegalArgumentException("Invalid HTTPS URL"))
            }
            val detectedPlatform = SourcePlatform.fromUrl(site.offersUrl)
            // Never scrape or bypass login restrictions on Facebook/Instagram web pages
            if (detectedPlatform == SourcePlatform.FACEBOOK || detectedPlatform == SourcePlatform.INSTAGRAM) {
                return Result.failure(
                    IllegalStateException("Social page — use Meta API token or Admin post URL")
                )
            }
            val html = executeWithRetry(site.offersUrl, attempts = 1)
            if (html.isBlank()) {
                return Result.success(emptyList())
            }
            val capped = if (html.length > MAX_HTML_CHARS) html.substring(0, MAX_HTML_CHARS) else html
            Result.success(parseHtmlOfferPage(capped, site))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Collects promotional posts from authorized Facebook Pages using the official Meta Graph API.
     * Requires a user/admin-provided read-only Page Access Token and comma-separated Page IDs.
     * Never hardcodes credentials and never bypasses login or API permissions.
     */
    suspend fun fetchFromAuthorizedMetaGraph(
        accessToken: String,
        pageIdsRaw: String
    ): MetaGraphScanResult = withContext(Dispatchers.IO) {
        val token = accessToken.trim()
        val pageIds = pageIdsRaw.split(",", "\n", " ")
            .map { it.trim() }
            .filter { it.isNotBlank() && it.all { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '.' } }
            .distinct()
            .take(10)

        if (token.isBlank() || pageIds.isEmpty()) {
            return@withContext MetaGraphScanResult(
                offers = emptyList(),
                statusMessage = "Meta Graph API not configured. Add an authorized token and Page IDs in Admin → Social Collector.",
                successfulPages = 0
            )
        }

        val now = System.currentTimeMillis()
        val collected = mutableListOf<Offer>()
        var okPages = 0
        var lastErr = ""

        pageIds.forEach { pageId ->
            try {
                val url = "https://graph.facebook.com/v21.0/$pageId/posts" +
                    "?fields=id,message,full_picture,created_time,permalink_url&limit=10" +
                    "&access_token=${java.net.URLEncoder.encode(token, "UTF-8")}"
                val rawJson = executeWithRetry(url, attempts = 1)
                val dataArr = JSONObject(rawJson).optJSONArray("data") ?: JSONArray()
                var pageAdded = 0
                for (i in 0 until dataArr.length()) {
                    val post = dataArr.optJSONObject(i) ?: continue
                    val message = post.optString("message").trim()
                    if (message.length < 15 || !looksLikeRealOffer(message)) continue
                    val postId = post.optString("id").trim()
                    val link = post.optString("permalink_url").trim()
                        .takeIf { ImageHelper.isSafeHttpsUrl(it) }
                        ?: "https://www.facebook.com/$pageId"
                    val img = post.optString("full_picture").trim()
                        .takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty()
                    val deadline = extractDeadlineMillis(message)
                    if (deadline > 0L && deadline < now) continue
                    val startMillis = extractStartDateMillis(message)
                    val discountPct = extractDiscountPercent(message)
                    val badge = extractDiscountBadge(message) ?: "FB DEAL"
                    val cat = inferCategory(message, OfferCategory.RESTAURANT.key)
                    val dealType = inferDealType(message)
                    val createdTime = parseDateMillis(post.optString("created_time")) ?: now

                    collected.add(
                        Offer(
                            id = deterministicOfferId("fb", "$pageId|$postId"),
                            titleEn = message.lineSequence().firstOrNull { it.isNotBlank() }?.take(120) ?: message.take(120),
                            merchant = pageId.replace("_", " ").replace(".", " "),
                            descriptionEn = message.take(900),
                            discountLabel = badge,
                            discountPercent = discountPct,
                            category = cat.key,
                            dealType = dealType.key,
                            bankName = extractBankHint(message),
                            city = inferCityFromText(message).takeIf { it != "Online / Worldwide" } ?: "Nationwide",
                            branches = extractBranches(message),
                            eligibilityEn = extractEligibility(message),
                            termsEn = "• Collected via authorized Meta Graph API.\n• Verify full terms and stock on the original Facebook post.",
                            promoCode = extractPromoCode(message),
                            sourceName = "Facebook • $pageId",
                            sourceUrl = link.take(500),
                            sourcePlatform = SourcePlatform.FACEBOOK.key,
                            sourceStatus = SourceStatus.FEED.key,
                            approvalStatus = ApprovalStatus.PENDING.key,
                            bannerKey = defaultBannerForCategory(cat),
                            imageUrl = img,
                            startDateMillis = startMillis,
                            expiresAtMillis = deadline,
                            featured = discountPct >= 25L,
                            trending = true,
                            active = true,
                            createdBy = "meta_graph_api",
                            createdAtMillis = createdTime,
                            updatedAtMillis = now
                        )
                    )
                    pageAdded++
                }
                if (pageAdded > 0) okPages++
            } catch (e: Exception) {
                lastErr = e.localizedMessage?.take(80) ?: "API error"
            }
        }

        val deduped = deduplicateOffers(collected)
        val status = when {
            deduped.isNotEmpty() -> "Collected ${deduped.size} promo post(s) from $okPages authorized Facebook Page(s)."
            lastErr.isNotBlank() -> "Meta Graph API error: $lastErr"
            else -> "No active promotional posts found on configured Page IDs."
        }
        MetaGraphScanResult(deduped, status, okPages)
    }

    /**
     * Extracts public OpenGraph metadata from an admin-submitted Facebook post, Instagram post,
     * or brand website campaign URL. Honestly reports when login walls or anti-bot blocks limit access.
     */
    suspend fun extractOfferPreviewFromUrl(rawUrl: String): Result<UrlExtractResult> =
        withContext(Dispatchers.IO) {
            val url = rawUrl.trim()
            if (!ImageHelper.isSafeHttpsUrl(url)) {
                return@withContext Result.failure(IllegalArgumentException("Please enter a valid https:// URL."))
            }
            val now = System.currentTimeMillis()
            val platform = SourcePlatform.fromUrl(url)
            val domain = runCatching { URI(url).host.orEmpty().removePrefix("www.") }.getOrDefault("")
            val fallbackMerchant = domain.substringBefore(".").replaceFirstChar { it.uppercase() }.ifBlank { "Brand" }

            try {
                val html = executeWithRetry(url, attempts = 1)
                val capped = if (html.length > MAX_HTML_CHARS) html.substring(0, MAX_HTML_CHARS) else html
                val ogTitle = extractMetaContent(capped, "og:title")?.let { stripHtml(it).trim() }.orEmpty()
                val ogDesc = extractMetaContent(capped, "og:description")?.let { stripHtml(it).trim() }.orEmpty()
                val ogImage = extractMetaContent(capped, "og:image")?.let { resolveHttpsUrl(url, it) }.orEmpty()
                val htmlTitle = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                    .find(capped)?.groupValues?.get(1)?.let { stripHtml(it).trim() }.orEmpty()

                val title = ogTitle.ifBlank { htmlTitle }.take(120)
                val lowerCombined = "$title $ogDesc".lowercase()
                val isLoginWall = lowerCombined.contains("log in") &&
                    (platform == SourcePlatform.FACEBOOK || platform == SourcePlatform.INSTAGRAM) ||
                    title.equals("Facebook", true) ||
                    title.equals("Instagram", true) ||
                    (title.isBlank() && ogDesc.isBlank())

                val fullText = "$title $ogDesc"
                val discountPct = extractDiscountPercent(fullText)
                val badge = extractDiscountBadge(fullText) ?: if (platform == SourcePlatform.FACEBOOK) "FB OFFER" else "DEAL"
                val cat = inferCategory(fullText, OfferCategory.SHOPPING.key)
                val dealType = inferDealType(fullText)
                val city = inferCityFromText(fullText).takeIf { it != "Online / Worldwide" } ?: "Nationwide"

                val draft = Offer(
                    titleEn = if (isLoginWall) "" else title,
                    merchant = fallbackMerchant,
                    descriptionEn = if (isLoginWall) "" else ogDesc.take(900),
                    discountLabel = badge,
                    discountPercent = discountPct,
                    category = cat.key,
                    dealType = dealType.key,
                    bankName = extractBankHint(fullText),
                    city = city,
                    branches = extractBranches(fullText),
                    eligibilityEn = extractEligibility(fullText),
                    termsEn = "• Submitted via Admin URL Collector (${platform.labelEn}).\n• Confirm terms, eligibility & expiry on the original link.",
                    promoCode = extractPromoCode(fullText),
                    sourceName = "$fallbackMerchant (${platform.labelEn})",
                    sourceUrl = url.take(500),
                    sourcePlatform = platform.key,
                    sourceStatus = SourceStatus.FEED.key,
                    approvalStatus = ApprovalStatus.APPROVED.key,
                    bannerKey = defaultBannerForCategory(cat),
                    imageUrl = ogImage.takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty(),
                    startDateMillis = extractStartDateMillis(fullText),
                    expiresAtMillis = extractDeadlineMillis(fullText),
                    featured = false,
                    trending = true,
                    active = true,
                    createdBy = "admin_url_submit",
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                val statusMsg = if (isLoginWall) {
                    "${platform.labelEn} requires login or hides post metadata. Enter the offer details manually below — it will stay clearly linked to the original post URL."
                } else {
                    "Extracted public details from ${platform.labelEn}. Review, set validity/branches, and save."
                }
                Result.success(UrlExtractResult(draft, accessLimited = isLoginWall, statusMessage = statusMsg))
            } catch (e: Exception) {
                val draft = Offer(
                    merchant = fallbackMerchant,
                    discountLabel = if (platform == SourcePlatform.FACEBOOK) "FB OFFER" else "DEAL",
                    sourceName = "$fallbackMerchant (${platform.labelEn})",
                    sourceUrl = url.take(500),
                    sourcePlatform = platform.key,
                    sourceStatus = SourceStatus.FEED.key,
                    approvalStatus = ApprovalStatus.APPROVED.key,
                    bannerKey = "shopping",
                    createdBy = "admin_url_submit",
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                Result.success(
                    UrlExtractResult(
                        draftOffer = draft,
                        accessLimited = true,
                        statusMessage = "Couldn't read page automatically (${e.localizedMessage?.take(60) ?: "access restricted"}). Fill in offer details manually below."
                    )
                )
            }
        }

    private fun parseHtmlOfferPage(html: String, site: OfficialSite): List<Offer> {
        val now = System.currentTimeMillis()
        val results = mutableListOf<Offer>()
        val pageOgImage = extractMetaContent(html, "og:image")
            ?.let { resolveHttpsUrl(site.offersUrl, it) }
            .orEmpty()

        // 1) Structured JSON-LD Offer / Event / AggregateOffer blocks (highest accuracy)
        val ldRegex = Regex(
            """<script[^>]*type=["']application/ld\+json["'][^>]*>(.*?)</script>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        ldRegex.findAll(html).forEach { match ->
            if (results.size >= 6) return@forEach
            val rawJson = match.groupValues[1].trim()
            try {
                if (rawJson.startsWith("[")) {
                    val arr = JSONArray(rawJson)
                    for (i in 0 until arr.length()) {
                        arr.optJSONObject(i)?.let { parseJsonLdObject(it, site, pageOgImage, now, results) }
                    }
                } else if (rawJson.startsWith("{")) {
                    parseJsonLdObject(JSONObject(rawJson), site, pageOgImage, now, results)
                }
            } catch (_: Exception) {
                // Skip malformed JSON-LD blocks
            }
        }

        // 2) Scan real HTML anchor/heading blocks containing concrete offer/discount signals
        if (results.size < 4) {
            val anchorRegex = Regex(
                """<a\b[^>]*href=["']([^"'#]+)["'][^>]*>(.*?)</a>""",
                setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
            )
            val seenTitles = results.map { it.titleEn.lowercase() }.toMutableSet()
            anchorRegex.findAll(html).forEach { m ->
                if (results.size >= 6) return@forEach
                val rawHref = m.groupValues[1].trim()
                val inner = m.groupValues[2]
                val text = stripHtml(inner).trim()
                if (text.length !in 18..130) return@forEach
                if (!looksLikeRealOffer(text)) return@forEach
                val lower = text.lowercase()
                if (lower in seenTitles) return@forEach
                // Skip obvious nav links
                if (lower.startsWith("read more") || lower.startsWith("learn more") ||
                    lower.startsWith("click here") || lower.startsWith("terms") ||
                    lower.startsWith("privacy") || lower.startsWith("contact")
                ) return@forEach

                val resolvedLink = resolveHttpsUrl(site.offersUrl, rawHref)
                val img = extractFirstHttpsImage(inner).ifBlank { pageOgImage }
                val startMillis = extractStartDateMillis(text)
                val deadline = extractDeadlineMillis(text)
                // Skip already-expired promotions
                if (deadline > 0L && deadline < now) return@forEach
                val discountPct = extractDiscountPercent(text)
                val badge = extractDiscountBadge(text) ?: extractPriceBadge(text) ?: "LIVE OFFER"
                val dealType = inferDealType(text).takeIf { it != DealType.ONLINE_DEAL } ?: site.defaultDealType
                val eligibility = extractEligibility(text)
                val inferredCat = inferCategory(text, site.defaultCategory.key)

                seenTitles.add(lower)
                results.add(
                    Offer(
                        id = deterministicOfferId("bd", "${site.id}|$text|$resolvedLink"),
                        titleEn = text.take(120),
                        merchant = site.name,
                        descriptionEn = "Live promotion found on ${site.name} (${site.domain}). Tap Official Website for full eligibility and latest booking terms.",
                        discountLabel = badge,
                        discountPercent = discountPct,
                        category = inferredCat.key,
                        dealType = dealType.key,
                        bankName = if (site.sector.key == "BANK") site.name else extractBankHint(text),
                        city = site.city,
                        area = "",
                        branches = site.branchesSummary.ifBlank { extractBranches(text) },
                        eligibilityEn = eligibility,
                        termsEn = "• Extracted live from ${site.name} official website.\n• Verify complete terms, blackout dates & eligibility directly on ${site.domain}.",
                        promoCode = extractPromoCode(text),
                        sourceName = site.name,
                        sourceUrl = resolvedLink.take(500),
                        sourcePlatform = site.sourcePlatform.key,
                        sourceStatus = SourceStatus.FEED.key,
                        approvalStatus = ApprovalStatus.APPROVED.key,
                        bannerKey = defaultBannerForCategory(inferredCat),
                        imageUrl = img.takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty(),
                        startDateMillis = startMillis,
                        expiresAtMillis = deadline,
                        featured = discountPct >= 20L || results.isEmpty(),
                        trending = true,
                        active = true,
                        createdBy = "bd_official_scan",
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                )
            }
        }

        // 3) OpenGraph meta fallback ONLY if the page title/description actually describes an offer
        if (results.isEmpty()) {
            val ogTitle = extractMetaContent(html, "og:title")?.let { stripHtml(it).trim() }.orEmpty()
            val ogDesc = extractMetaContent(html, "og:description")?.let { stripHtml(it).trim() }.orEmpty()
            val combined = "$ogTitle $ogDesc"
            if (ogTitle.length >= 10 && looksLikeRealOffer(combined)) {
                val startMillis = extractStartDateMillis(combined)
                val deadline = extractDeadlineMillis(combined)
                if (deadline == 0L || deadline >= now) {
                    val discountPct = extractDiscountPercent(combined)
                    val badge = extractDiscountBadge(combined) ?: "OFFICIAL OFFER"
                    results.add(
                        Offer(
                            id = deterministicOfferId("bdog", "${site.id}|$ogTitle"),
                            titleEn = ogTitle.take(120),
                            merchant = site.name,
                            descriptionEn = ogDesc.ifBlank { "Official live offers page for ${site.name}." }.take(900),
                            discountLabel = badge,
                            discountPercent = discountPct,
                            category = site.defaultCategory.key,
                            dealType = site.defaultDealType.key,
                            bankName = if (site.sector.key == "BANK") site.name else extractBankHint(combined),
                            city = site.city,
                            branches = site.branchesSummary.ifBlank { extractBranches(combined) },
                            eligibilityEn = extractEligibility(combined),
                            termsEn = "• Official offer page metadata from ${site.domain}.\n• Tap Go to Official Website to view all active campaigns and deadlines.",
                            promoCode = extractPromoCode(combined),
                            sourceName = site.name,
                            sourceUrl = site.offersUrl,
                            sourcePlatform = site.sourcePlatform.key,
                            sourceStatus = SourceStatus.FEED.key,
                            approvalStatus = ApprovalStatus.APPROVED.key,
                            bannerKey = defaultBannerForCategory(site.defaultCategory),
                            imageUrl = pageOgImage,
                            startDateMillis = startMillis,
                            expiresAtMillis = deadline,
                            featured = false,
                            trending = false,
                            active = true,
                            createdBy = "bd_official_scan",
                            createdAtMillis = now,
                            updatedAtMillis = now
                        )
                    )
                }
            }
        }

        return results.take(6)
    }

    private fun parseJsonLdObject(
        obj: JSONObject,
        site: OfficialSite,
        fallbackImg: String,
        now: Long,
        out: MutableList<Offer>
    ) {
        if (out.size >= 6) return
        val type = obj.optString("@type").lowercase()
        if (type.contains("offer") || type.contains("event")) {
            val name = obj.optString("name").ifBlank { obj.optString("description").take(80) }.trim()
            if (name.length < 6) return
            val desc = stripHtml(obj.optString("description")).trim()
            val url = resolveHttpsUrl(site.offersUrl, obj.optString("url"))
            val img = obj.optString("image").let { resolveHttpsUrl(site.offersUrl, it) }.ifBlank { fallbackImg }
            val startRaw = obj.optString("validFrom").ifBlank { obj.optString("startDate") }
            val startMillis = parseDateMillis(startRaw) ?: extractStartDateMillis("$name $desc")
            val deadlineRaw = obj.optString("validThrough").ifBlank { obj.optString("endDate") }
            val deadline = parseDateMillis(deadlineRaw) ?: extractDeadlineMillis("$name $desc")
            if (deadline > 0L && deadline < now) return
            val price = obj.optString("price").trim()
            val currency = obj.optString("priceCurrency").trim()
            val discountPct = extractDiscountPercent("$name $desc")
            val badge = extractDiscountBadge("$name $desc")
                ?: if (price.isNotBlank()) "${currency.ifBlank { "৳" }}$price" else "LIVE OFFER"

            out.add(
                Offer(
                    id = deterministicOfferId("bdld", "${site.id}|$name|$url"),
                    titleEn = stripHtml(name).take(120),
                    merchant = site.name,
                    descriptionEn = desc.ifBlank { "Official offer listed on ${site.name}." }.take(900),
                    discountLabel = badge.take(24),
                    discountPercent = discountPct,
                    category = site.defaultCategory.key,
                    dealType = site.defaultDealType.key,
                    bankName = if (site.sector.key == "BANK") site.name else extractBankHint("$name $desc"),
                    city = site.city,
                    branches = site.branchesSummary.ifBlank { extractBranches("$name $desc") },
                    eligibilityEn = extractEligibility("$name $desc"),
                    termsEn = "• Extracted from structured official data on ${site.domain}.\n• Confirm final price and deadline on the official website.",
                    promoCode = extractPromoCode("$name $desc"),
                    sourceName = site.name,
                    sourceUrl = url.take(500),
                    sourcePlatform = site.sourcePlatform.key,
                    sourceStatus = SourceStatus.FEED.key,
                    approvalStatus = ApprovalStatus.APPROVED.key,
                    bannerKey = defaultBannerForCategory(site.defaultCategory),
                    imageUrl = img.takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty(),
                    startDateMillis = startMillis,
                    expiresAtMillis = deadline,
                    featured = discountPct >= 20L || out.isEmpty(),
                    trending = true,
                    active = true,
                    createdBy = "bd_official_scan",
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        } else {
            val nestedOffers = obj.optJSONArray("offers")
            if (nestedOffers != null) {
                for (i in 0 until nestedOffers.length()) {
                    nestedOffers.optJSONObject(i)?.let { parseJsonLdObject(it, site, fallbackImg, now, out) }
                }
            } else {
                obj.optJSONObject("offers")?.let { parseJsonLdObject(it, site, fallbackImg, now, out) }
            }
            val graph = obj.optJSONArray("@graph")
            if (graph != null) {
                for (i in 0 until graph.length()) {
                    graph.optJSONObject(i)?.let { parseJsonLdObject(it, site, fallbackImg, now, out) }
                }
            }
        }
    }

    suspend fun fetchOffers(source: FeedSource, createdBy: String): Result<List<Offer>> =
        withContext(Dispatchers.IO) {
            try {
                if (!ImageHelper.isSafeHttpsUrl(source.url)) {
                    return@withContext Result.failure(IllegalArgumentException("Feed URL must use HTTPS."))
                }

                val body = executeWithRetry(source.url.trim())
                if (body.length > MAX_BODY_CHARS) {
                    return@withContext Result.failure(
                        IllegalStateException("Feed response exceeded size cap.")
                    )
                }

                val trimmed = body.trimStart()
                val parsed = when {
                    source.url.contains("cheapshark.com", ignoreCase = true) ->
                        parseCheapShark(body, source, createdBy)
                    source.url.contains("gamerpower.com", ignoreCase = true) ->
                        parseGamerPower(body, source, createdBy)
                    source.format.equals("JSON", ignoreCase = true) || trimmed.startsWith("[") || trimmed.startsWith("{") ->
                        parseGenericJsonFeed(body, source, createdBy)
                    else ->
                        parseRssFeed(body, source, createdBy)
                }
                Result.success(parsed.take(MAX_ITEMS_PER_SYNC))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private suspend fun executeWithRetry(url: String, attempts: Int = 2): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "text/html,application/json,application/rss+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 OfferWorld/1.0")
            .build()

        var lastError: Exception? = null
        for (attempt in 0 until attempts) {
            try {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("HTTP ${response.code}")
                    }
                    return response.body?.string().orEmpty()
                }
            } catch (e: Exception) {
                lastError = e
                if (attempt + 1 < attempts) delay(900L)
            }
        }
        throw lastError ?: IOException("Network request failed")
    }

    private fun parseCheapShark(raw: String, source: FeedSource, createdBy: String): List<Offer> {
        val array = JSONArray(raw)
        val now = System.currentTimeMillis()
        val defaultExpiry = now + 10L * 86_400_000L
        val results = mutableListOf<Offer>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val title = item.optString("title").trim()
            if (title.length < 2) continue
            val salePrice = item.optString("salePrice").toDoubleOrNull() ?: 0.0
            val normalPrice = item.optString("normalPrice").toDoubleOrNull() ?: 0.0
            val savings = item.optString("savings").toDoubleOrNull()?.roundToLong()?.coerceIn(0L, 100L) ?: 0L
            val dealId = item.optString("dealID").trim()
            val thumb = item.optString("thumb").trim()
            val storeName = cheapSharkStoreName(item.optString("storeID"))
            val rating = item.optString("dealRating").trim()
            val safeLink = if (dealId.isNotBlank()) "https://www.cheapshark.com/redirect?dealID=$dealId" else source.url

            val priceLine = if (normalPrice > 0.0) {
                "Sale: $${String.format(Locale.US, "%.2f", salePrice)} (was $${String.format(Locale.US, "%.2f", normalPrice)})"
            } else {
                "Current price: $${String.format(Locale.US, "%.2f", salePrice)}"
            }

            results.add(
                Offer(
                    id = deterministicOfferId("cs", "$title|$dealId"),
                    titleEn = title.take(120),
                    merchant = storeName,
                    descriptionEn = "$priceLine on $storeName.${if (rating.isNotBlank()) " Deal rating: $rating/10." else ""} Live deal pulled from CheapShark.",
                    discountLabel = if (savings > 0) "${savings}% OFF" else "DEAL",
                    discountPercent = savings,
                    category = OfferCategory.ONLINE.key,
                    dealType = DealType.ONLINE_DEAL.key,
                    bankName = "",
                    city = "Online / Worldwide",
                    area = storeName,
                    termsEn = "• Live digital offer aggregated from CheapShark public deals API.\n• Pricing and availability may change rapidly on $storeName.\n• Tap Official Source to verify live price before checkout.",
                    promoCode = "",
                    sourceName = "CheapShark • $storeName",
                    sourceUrl = safeLink.take(500),
                    sourcePlatform = SourcePlatform.COUPON_SITE.key,
                    sourceStatus = SourceStatus.FEED.key,
                    bannerKey = "shopping",
                    imageUrl = thumb.takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty(),
                    expiresAtMillis = defaultExpiry,
                    featured = savings >= 75L && results.size < 3,
                    trending = savings >= 50L,
                    active = true,
                    createdBy = createdBy,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        }
        return results
    }

    private fun parseGamerPower(raw: String, source: FeedSource, createdBy: String): List<Offer> {
        val array = JSONArray(raw)
        val now = System.currentTimeMillis()
        val defaultExpiry = now + 14L * 86_400_000L
        val results = mutableListOf<Offer>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val title = item.optString("title").trim()
            if (title.length < 2) continue
            val desc = item.optString("description").trim()
            val instructions = item.optString("instructions").trim()
            val worth = item.optString("worth").trim()
            val image = item.optString("image").trim()
            val link = item.optString("open_giveaway_url").ifBlank { item.optString("gamerpower_url") }.trim()
            val platforms = item.optString("platforms").trim()
            val endDateRaw = item.optString("end_date").trim()
            val expiry = parseDateMillis(endDateRaw) ?: defaultExpiry
            val isFreeWorth = worth.isNotBlank() && !worth.equals("N/A", ignoreCase = true)

            results.add(
                Offer(
                    id = deterministicOfferId("gp", "$title|$link"),
                    titleEn = title.take(120),
                    merchant = platforms.ifBlank { "Online Giveaway" }.take(80),
                    descriptionEn = desc.take(900),
                    discountLabel = if (isFreeWorth) "FREE ($worth)" else "100% FREE",
                    discountPercent = 100L,
                    category = OfferCategory.ONLINE.key,
                    dealType = DealType.ONLINE_DEAL.key,
                    city = "Online / Worldwide",
                    area = platforms.take(60),
                    termsEn = buildString {
                        append("• Live giveaway aggregated from GamerPower public API.\n")
                        if (instructions.isNotBlank()) append("• How to claim: $instructions\n")
                        append("• Tap Official Source to claim on the official page.")
                    }.take(1400),
                    sourceName = "GamerPower",
                    sourceUrl = (if (ImageHelper.isSafeHttpsUrl(link)) link else source.url).take(500),
                    sourcePlatform = SourcePlatform.COUPON_SITE.key,
                    sourceStatus = SourceStatus.FEED.key,
                    bannerKey = "shopping",
                    imageUrl = image.takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty(),
                    expiresAtMillis = expiry,
                    featured = results.size < 2,
                    trending = true,
                    active = true,
                    createdBy = createdBy,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        }
        return results
    }

    private fun parseGenericJsonFeed(raw: String, source: FeedSource, createdBy: String): List<Offer> {
        val array = if (raw.trimStart().startsWith("[")) {
            JSONArray(raw)
        } else {
            val obj = JSONObject(raw)
            obj.optJSONArray("offers") ?: obj.optJSONArray("items") ?: obj.optJSONArray("deals")
                ?: JSONArray()
        }

        val now = System.currentTimeMillis()
        val defaultExpiry = now + 14L * 86_400_000L
        val results = mutableListOf<Offer>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val title = item.optString("title").ifBlank { item.optString("titleEn") }.trim()
            if (title.length < 2) continue
            val merchant = item.optString("merchant").ifBlank { source.name }.trim().take(80)
            val link = item.optString("url").ifBlank { item.optString("sourceUrl") }.trim()
            val safeLink = if (ImageHelper.isSafeHttpsUrl(link)) link else source.url
            val discountPercent = item.optLong("discountPercent", extractDiscountPercent(title)).coerceIn(0L, 100L)
            val discountLabel = item.optString("discountLabel")
                .ifBlank { extractDiscountBadge(title) ?: if (discountPercent > 0) "$discountPercent% OFF" else "LIVE DEAL" }
                .take(40)
            val category = OfferCategory.fromRaw(
                item.optString("category").ifBlank { inferCategory("$title $merchant", source.defaultCategory).key }
            )
            val dealType = DealType.fromRaw(
                item.optString("dealType").ifBlank { inferDealType(title).key }
            )

            results.add(
                Offer(
                    id = deterministicOfferId("js", "${source.id}|$title|$safeLink"),
                    titleEn = title.take(120),
                    titleBn = item.optString("titleBn").take(160),
                    merchant = merchant,
                    descriptionEn = item.optString("description").ifBlank { item.optString("descriptionEn") }.take(950),
                    descriptionBn = item.optString("descriptionBn").take(1100),
                    discountLabel = discountLabel,
                    discountPercent = discountPercent,
                    category = category.key,
                    dealType = dealType.key,
                    bankName = item.optString("bankName").take(80),
                    city = item.optString("city").ifBlank { "Online / Worldwide" }.take(60),
                    area = item.optString("area").take(80),
                    termsEn = item.optString("terms").ifBlank {
                        "Collected live from ${source.name}. Verify final pricing & terms at Official Source."
                    }.take(1400),
                    promoCode = item.optString("promoCode").take(40),
                    sourceName = source.name.take(80),
                    sourceUrl = safeLink.take(500),
                    sourcePlatform = SourcePlatform.fromUrl(safeLink).key,
                    sourceStatus = SourceStatus.FEED.key,
                    bannerKey = defaultBannerForCategory(category),
                    imageUrl = item.optString("imageUrl").takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty(),
                    expiresAtMillis = item.optLong("expiresAtMillis", defaultExpiry).takeIf { it > 0 } ?: defaultExpiry,
                    featured = results.size < 2,
                    trending = true,
                    active = true,
                    createdBy = createdBy,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        }
        return results
    }

    private fun parseRssFeed(xml: String, source: FeedSource, createdBy: String): List<Offer> {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser().apply { setInput(StringReader(xml)) }
        val results = mutableListOf<Offer>()
        val now = System.currentTimeMillis()
        val defaultExpiry = now + 7L * 86_400_000L

        var inItem = false
        var title = ""
        var rawDesc = ""
        var link = ""
        var imgUrl = ""
        var pubDateRaw = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.lowercase()
                    when (tag) {
                        "item", "entry" -> {
                            inItem = true
                            title = ""
                            rawDesc = ""
                            link = ""
                            imgUrl = ""
                            pubDateRaw = ""
                        }
                        "title" -> if (inItem) title = safeNextText(parser)
                        "description", "summary", "content:encoded" -> if (inItem && rawDesc.isBlank()) {
                            rawDesc = safeNextText(parser)
                        }
                        "link" -> if (inItem && link.isBlank()) {
                            val href = parser.getAttributeValue(null, "href")
                            link = if (!href.isNullOrBlank()) href.trim() else safeNextText(parser)
                        }
                        "media:thumbnail", "media:content", "enclosure" -> if (inItem && imgUrl.isBlank()) {
                            val candidate = parser.getAttributeValue(null, "url").orEmpty().trim()
                            if (ImageHelper.isSafeHttpsUrl(candidate)) imgUrl = candidate
                        }
                        "pubdate", "published", "updated" -> if (inItem && pubDateRaw.isBlank()) {
                            pubDateRaw = safeNextText(parser)
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (inItem && (parser.name.equals("item", true) || parser.name.equals("entry", true))) {
                        if (title.length >= 3) {
                            val safeLink = if (ImageHelper.isSafeHttpsUrl(link)) link else source.url
                            val extractedImg = imgUrl.ifBlank { extractFirstHttpsImage(rawDesc) }
                            val cleanDesc = stripHtml(rawDesc).trim()
                            val combinedText = "$title $cleanDesc"
                            val category = inferCategory(combinedText, source.defaultCategory)
                            val dealType = inferDealType(combinedText)
                            val discountPct = extractDiscountPercent(title)
                            val badge = extractDiscountBadge(title) ?: extractPriceBadge(title) ?: "LIVE DEAL"
                            val city = inferCityFromText(combinedText)
                            val pubMillis = parseDateMillis(pubDateRaw) ?: now
                            val extractedDeadline = extractDeadlineMillis(combinedText)

                            results.add(
                                Offer(
                                    id = deterministicOfferId("rss", "${source.id}|$title|$safeLink"),
                                    titleEn = stripHtml(title).trim().take(120),
                                    merchant = extractMerchant(title, source.name),
                                    descriptionEn = cleanDesc.take(900),
                                    discountLabel = badge,
                                    discountPercent = discountPct,
                                    category = category.key,
                                    dealType = dealType.key,
                                    bankName = extractBankHint(combinedText),
                                    city = city,
                                    area = "",
                                    termsEn = "• Live offer collected automatically from ${source.name}.\n• Verify price, stock, and region eligibility at Official Source.",
                                    promoCode = extractPromoCode(combinedText),
                                    sourceName = source.name.take(80),
                                    sourceUrl = safeLink.take(500),
                                    sourcePlatform = SourcePlatform.fromUrl(safeLink).key,
                                    sourceStatus = SourceStatus.FEED.key,
                                    bannerKey = defaultBannerForCategory(category),
                                    imageUrl = extractedImg.takeIf { ImageHelper.isSafeHttpsUrl(it) }.orEmpty(),
                                    expiresAtMillis = extractedDeadline,
                                    featured = discountPct >= 30L && results.size < 4,
                                    trending = true,
                                    active = true,
                                    createdBy = createdBy,
                                    createdAtMillis = pubMillis,
                                    updatedAtMillis = now
                                )
                            )
                        }
                        inItem = false
                    }
                }
            }
            event = parser.next()
        }
        return results
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText().trim()
        } catch (_: Exception) {
            ""
        }
    }

    private fun extractFirstHttpsImage(html: String): String {
        val match = Regex("""src=["'](https://[^"']+\.(?:jpg|jpeg|png|webp)[^"']*)["']""", RegexOption.IGNORE_CASE)
            .find(html)
        return match?.groupValues?.get(1).orEmpty()
    }

    private fun extractMetaContent(html: String, propertyName: String): String? {
        val p1 = Regex(
            """<meta[^>]+(?:property|name)=["']${Regex.escape(propertyName)}["'][^>]+content=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        ).find(html)?.groupValues?.get(1)
        if (!p1.isNullOrBlank()) return p1
        return Regex(
            """<meta[^>]+content=["']([^"']+)["'][^>]+(?:property|name)=["']${Regex.escape(propertyName)}["']""",
            RegexOption.IGNORE_CASE
        ).find(html)?.groupValues?.get(1)
    }

    private fun resolveHttpsUrl(baseUrl: String, candidate: String): String {
        val trimmed = candidate.trim()
        if (trimmed.isBlank()) return baseUrl
        if (ImageHelper.isSafeHttpsUrl(trimmed)) return trimmed
        if (trimmed.startsWith("//")) return "https:$trimmed"
        return try {
            val resolved = URI(baseUrl).resolve(trimmed).toString()
            if (ImageHelper.isSafeHttpsUrl(resolved)) resolved else baseUrl
        } catch (_: Exception) {
            baseUrl
        }
    }

    private fun looksLikeRealOffer(text: String): Boolean {
        val lower = text.lowercase()
        val keywords = listOf(
            "%", "off", "discount",
            "b1g1", "b1g2", "b1g3", "b1g4", "bogo",
            "buy 1 get 1", "buy 1 get 2", "buy 1 get 3", "buy 1 get 4",
            "buy one get one", "buy one get two", "buy one get three", "buy one get four",
            "বাই ১ গেট ১", "বাই ১ গেট ২", "বাই ১ গেট ৩", "বাই ১ গেট ৪",
            "cashback", "cash back", "emi", "promo", "voucher", "coupon", "save ",
            "complimentary", "flat ", "up to", "upto", "buffet", "staycation",
            "special fare", "flash sale", "mega deal", "free ticket", "free night"
        )
        return keywords.any { lower.contains(it) }
    }

    /**
     * Extracts real offer deadline timestamp from page text when explicitly stated.
     * Returns 0L when no deadline is found — never invents a fake expiry date.
     */
    private fun extractDeadlineMillis(text: String): Long {
        if (text.isBlank()) return 0L
        val datePatterns = listOf(
            Regex("""(?:valid\s+(?:till|until|upto|up\s+to|through)|expires?\s+(?:on)?|ends?\s+(?:on)?|last\s+date[:\s]+)\s*(\d{1,2}\s+[A-Za-z]{3,9},?\s+\d{4})""", RegexOption.IGNORE_CASE),
            Regex("""(?:valid\s+(?:till|until|upto|up\s+to|through)|expires?\s+(?:on)?|ends?\s+(?:on)?|last\s+date[:\s]+)\s*([A-Za-z]{3,9}\s+\d{1,2},?\s+\d{4})""", RegexOption.IGNORE_CASE),
            Regex("""(?:valid\s+(?:till|until|upto|up\s+to|through)|expires?\s+(?:on)?|ends?\s+(?:on)?|last\s+date[:\s]+)\s*(\d{4}-\d{2}-\d{2})""", RegexOption.IGNORE_CASE),
            Regex("""(?:valid\s+(?:till|until|upto|up\s+to|through)|expires?\s+(?:on)?|ends?\s+(?:on)?|last\s+date[:\s]+)\s*(\d{1,2}[/-]\d{1,2}[/-]\d{4})""", RegexOption.IGNORE_CASE)
        )
        for (regex in datePatterns) {
            val raw = regex.find(text)?.groupValues?.get(1)?.replace(",", "")?.trim() ?: continue
            val parsed = parseDateMillis(raw)
            if (parsed != null && parsed > 0L) return parsed
        }
        return 0L
    }

    private fun stripHtml(input: String): String =
        input.replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")

    private fun extractStartDateMillis(text: String): Long {
        if (text.isBlank()) return 0L
        val patterns = listOf(
            Regex("""(?:valid\s+from|starts?\s+(?:from|on)?|from)\s+(\d{1,2}\s+[A-Za-z]{3,9},?\s+\d{4})""", RegexOption.IGNORE_CASE),
            Regex("""(?:valid\s+from|starts?\s+(?:from|on)?|from)\s+([A-Za-z]{3,9}\s+\d{1,2},?\s+\d{4})""", RegexOption.IGNORE_CASE),
            Regex("""(?:valid\s+from|starts?\s+(?:from|on)?|from)\s+(\d{4}-\d{2}-\d{2})""", RegexOption.IGNORE_CASE)
        )
        for (regex in patterns) {
            val raw = regex.find(text)?.groupValues?.get(1)?.replace(",", "")?.trim() ?: continue
            val parsed = parseDateMillis(raw)
            if (parsed != null && parsed > 0L) return parsed
        }
        return 0L
    }

    private fun extractEligibility(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("credit card") && lower.contains("debit") -> "Credit & Debit Cardholders"
            lower.contains("credit card") -> "Credit Cardholders"
            lower.contains("debit card") -> "Debit Cardholders"
            lower.contains("amex") || lower.contains("american express") -> "Amex Cardholders"
            lower.contains("visa") && lower.contains("mastercard") -> "Visa & Mastercard Users"
            lower.contains("visa") -> "Visa Cardholders"
            lower.contains("mastercard") -> "Mastercard Holders"
            lower.contains("bkash") -> "bKash App / Payment Users"
            lower.contains("nagad") -> "Nagad App / Payment Users"
            lower.contains("gpstar") || lower.contains("gp star") -> "Grameenphone GPStar Members"
            lower.contains("student") -> "Students with Valid ID"
            lower.contains("new user") || lower.contains("first order") -> "New Users / First Order"
            lower.contains("app only") || lower.contains("app users") -> "Mobile App Users"
            else -> ""
        }
    }

    private fun inferCategory(text: String, fallbackKey: String): OfferCategory {
        val lower = text.lowercase()
        return when {
            lower.contains("pharmacy") || lower.contains("medicine") || lower.contains("lazz") ||
                lower.contains("arogga") || lower.contains("medeasy") ->
                OfferCategory.PHARMACY
            lower.contains("hospital") || lower.contains("diagnostic") || lower.contains("health check") ||
                lower.contains("clinic") || lower.contains("pathology") || lower.contains("medical") ->
                OfferCategory.HEALTHCARE
            lower.contains("furniture") || lower.contains("hatil") || lower.contains("otobi") ||
                lower.contains("brothers furniture") || lower.contains("regal") || lower.contains("navana") ->
                OfferCategory.FURNITURE
            lower.contains("beauty") || lower.contains("cosmetic") || lower.contains("skincare") ||
                lower.contains("makeup") || lower.contains("shajgoj") || lower.contains("banglashoppers") ||
                lower.contains("beauty booth") || lower.contains("sundora") || lower.contains("ohsogo") ||
                lower.contains("perfume") ->
                OfferCategory.BEAUTY
            lower.contains("rokomari") || lower.contains("book") || lower.contains("pbs") ||
                lower.contains("boi bichitra") || lower.contains("বই") ->
                OfferCategory.BOOKS
            lower.contains("bakery") || lower.contains("cake") || lower.contains("pastry") ||
                lower.contains("cooper's") || lower.contains("well food") || lower.contains("mr. baker") ||
                lower.contains("tasty treat") || lower.contains("shumi's") ->
                OfferCategory.BAKERY
            lower.contains("lotto") || lower.contains("adidas") || lower.contains("nike") ||
                lower.contains("puma") || lower.contains("sportswear") || lower.contains("jersey") ->
                OfferCategory.SPORTS
            lower.contains("kitchen") || lower.contains("houseware") || lower.contains("blender") ||
                lower.contains("air fryer") || lower.contains("miyako") || lower.contains("vision") ||
                lower.contains("rfl") && !lower.contains("best buy") ->
                OfferCategory.HOME_KITCHEN
            lower.contains("miniso") || lower.contains("best buy") || lower.contains("bata") ||
                lower.contains("apex") || lower.contains("shoe") || lower.contains("sneaker") ->
                OfferCategory.LIFESTYLE
            lower.contains("cinema") || lower.contains("movie") || lower.contains("theme park") ||
                lower.contains("water park") || lower.contains("concert") || lower.contains("amusement") ||
                lower.contains("ticket") && (lower.contains("park") || lower.contains("cine")) ->
                OfferCategory.ENTERTAINMENT
            lower.contains("gb ") || lower.contains("data pack") || lower.contains("telecom") ||
                lower.contains("recharge") || lower.contains("internet pack") || lower.contains("gpstar") ->
                OfferCategory.TELECOM
            lower.contains("grocery") || lower.contains("supermarket") || lower.contains("shwapno") ||
                lower.contains("chaldal") || lower.contains("unimart") || lower.contains("meena bazar") ->
                OfferCategory.GROCERY
            lower.contains("pizza") || lower.contains("burger") || lower.contains("coffee") ||
                lower.contains("restaurant") || lower.contains("dining") || lower.contains("food") ||
                lower.contains("buffet") || lower.contains("starbucks") || lower.contains("kfc") ||
                lower.contains("takeout") || lower.contains("chillox") || lower.contains("bfc") ||
                lower.contains("kacchi") || lower.contains("sultan's dine") || lower.contains("kabab") ||
                lower.contains("khana's") || lower.contains("cheez") || lower.contains("nando's") ||
                lower.contains("sbarro") || lower.contains("manhattan fish") || lower.contains("handi") ||
                lower.contains("fakruddin") || lower.contains("nirala") || lower.contains("bunka") ||
                lower.contains("herfy") || lower.contains("secret recipe") ->
                OfferCategory.RESTAURANT
            lower.contains("flight") || lower.contains("hotel") || lower.contains("resort") ||
                lower.contains("motel") || lower.contains("airline") || lower.contains("travel") || lower.contains("trip") ->
                OfferCategory.TRAVEL
            lower.contains("shirt") || lower.contains("jacket") || lower.contains("jeans") ||
                lower.contains("fashion") || lower.contains("dress") || lower.contains("aarong") ->
                OfferCategory.FASHION
            lower.contains("credit card") || lower.contains("bank") || lower.contains("visa") ||
                lower.contains("mastercard") || lower.contains("amex") ->
                OfferCategory.BANKING
            lower.contains("cashback") || lower.contains("cash back") || lower.contains("emi") ||
                lower.contains("rebate") ->
                OfferCategory.CASHBACK_EMI
            lower.contains("daraz") || lower.contains("amazon") || lower.contains("walmart") ||
                lower.contains("tv") || lower.contains("laptop") || lower.contains("walton") ||
                lower.contains("samsung") || lower.contains("singer") || lower.contains("star tech") ||
                lower.contains("ryans") || lower.contains("techland") || lower.contains("gadget & gear") ||
                lower.contains("computer mania") || lower.contains("computer village") ||
                lower.contains("pc house") || lower.contains("multiplan") || lower.contains("sumash tech") ||
                lower.contains("motion view") || lower.contains("dazzle") || lower.contains("apple gadgets") ||
                lower.contains("rio international") || lower.contains("gadget monkey") ||
                lower.contains("best electronics") || lower.contains("jamuna electronics") ||
                lower.contains("sony rangs") || lower.contains("rangs") || lower.contains("transcom") ->
                OfferCategory.SHOPPING
            else -> OfferCategory.fromRaw(fallbackKey)
        }
    }

    private fun inferDealType(text: String): DealType {
        val lower = text.lowercase()
        return when {
            lower.contains("b1g4") || lower.contains("buy 1 get 4") || lower.contains("buy one get four") ||
                lower.contains("বাই ১ গেট ৪") || Regex("""\b1\s*get\s*4\b""").containsMatchIn(lower) ->
                DealType.B1G4
            lower.contains("b1g3") || lower.contains("buy 1 get 3") || lower.contains("buy one get three") ||
                lower.contains("বাই ১ গেট ৩") || Regex("""\b1\s*get\s*3\b""").containsMatchIn(lower) ->
                DealType.B1G3
            lower.contains("b1g2") || lower.contains("buy 1 get 2") || lower.contains("buy one get two") ||
                lower.contains("বাই ১ গেট ২") || Regex("""\b1\s*get\s*2\b""").containsMatchIn(lower) ->
                DealType.B1G2
            lower.contains("b1g1") || lower.contains("buy 1 get 1") || lower.contains("bogo") ||
                lower.contains("buy one get one") || lower.contains("বাই ১ গেট ১") ||
                Regex("""\b1\s*get\s*1\b""").containsMatchIn(lower) ->
                DealType.B1G1
            lower.contains("cashback") || lower.contains("cash back") ->
                DealType.CASHBACK
            lower.contains("emi") || lower.contains("0% apr") ->
                DealType.EMI
            lower.contains("credit card") || lower.contains("cardholder") || lower.contains("amex") || lower.contains("chase") ->
                DealType.BANK_CARD
            lower.contains("off") || lower.contains("%") ->
                DealType.DISCOUNT
            else -> DealType.ONLINE_DEAL
        }
    }

    private fun inferCityFromText(text: String): String {
        val cities = listOf("Dhaka", "Chattogram", "Sylhet", "Rajshahi", "Khulna", "Cox's Bazar", "Barishal")
        return cities.firstOrNull { text.contains(it, ignoreCase = true) } ?: "Online / Worldwide"
    }

    private fun extractBankHint(text: String): String {
        val keywords = listOf(
            "BRAC Bank", "EBL", "Eastern Bank", "City Bank", "Amex", "American Express",
            "Standard Chartered", "SCB", "DBBL", "Dutch-Bangla", "Prime Bank",
            "MTB", "Mutual Trust", "UCB", "Visa", "Mastercard", "Chase", "Capital One", "Citi"
        )
        return keywords.firstOrNull { text.contains(it, ignoreCase = true) }.orEmpty()
    }

    private fun extractBranches(text: String): String {
        val known = listOf(
            "Dhanmondi", "Banani", "Gulshan", "Uttara", "Mirpur", "Mohammadpur",
            "Baily Road", "Bailey Road", "Bashundhara", "Panthapath", "Wari", "Motijheel",
            "Khilgaon", "Jamuna Future Park", "Agrabad", "GEC", "Zindabazar",
            "Chattogram", "Sylhet", "Rajshahi", "Khulna", "Cox's Bazar"
        )
        val matched = known.filter { text.contains(it, ignoreCase = true) }.distinct()
        return if (matched.isNotEmpty()) matched.joinToString(", ") else ""
    }

    private fun extractPromoCode(text: String): String {
        val match = Regex("""(?:code|coupon|promo)[:\s]+([A-Z0-9]{4,16})""").find(text)
        return match?.groupValues?.get(1).orEmpty()
    }

    private fun extractDiscountPercent(text: String): Long {
        val match = Regex("(\\d{1,2})%").find(text) ?: return 0L
        return match.groupValues[1].toLongOrNull()?.coerceIn(0L, 95L) ?: 0L
    }

    private fun extractDiscountBadge(text: String): String? {
        if (text.contains("b1g4", true) || text.contains("buy 1 get 4", true) || text.contains("বাই ১ গেট ৪")) {
            return "B1G4"
        }
        if (text.contains("b1g3", true) || text.contains("buy 1 get 3", true) || text.contains("বাই ১ গেট ৩")) {
            return "B1G3"
        }
        if (text.contains("b1g2", true) || text.contains("buy 1 get 2", true) || text.contains("বাই ১ গেট ২")) {
            return "B1G2"
        }
        if (text.contains("b1g1", true) || text.contains("buy 1 get 1", true) || text.contains("bogo", true) || text.contains("বাই ১ গেট ১")) {
            return "B1G1"
        }
        if (text.contains("free", true) && !text.contains("free shipping", true)) {
            return "FREE DEAL"
        }
        val match = Regex("(\\d{1,2}%\\s*(?:off)?)", RegexOption.IGNORE_CASE).find(text)
        return match?.value?.uppercase()?.trim()?.take(18)
    }

    private fun extractPriceBadge(text: String): String? {
        val match = Regex("""(\$\d+(?:\.\d{1,2})?)""").find(text)
        return match?.value?.take(14)
    }

    private fun extractMerchant(title: String, fallback: String): String {
        val colonIdx = title.indexOf(':')
        if (colonIdx in 2..28) return title.substring(0, colonIdx).trim()
        val atMatch = Regex("""(?:at|from|via)\s+([A-Z][A-Za-z0-9 &'.-]{2,24})""").find(title)
        if (atMatch != null) return atMatch.groupValues[1].trim()
        return fallback.take(80)
    }

    private fun parseDateMillis(raw: String): Long? {
        if (raw.isBlank() || raw.equals("N/A", true)) return null
        val cleaned = raw.replace(",", "").trim()
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd",
            "dd MMM yyyy",
            "dd MMMM yyyy",
            "MMM dd yyyy",
            "MMMM dd yyyy",
            "dd/MM/yyyy",
            "dd-MM-yyyy",
            "EEE dd MMM yyyy HH:mm:ss Z",
            "EEE dd MMM yyyy HH:mm:ss zzz"
        )
        for (p in patterns) {
            try {
                val parsed = SimpleDateFormat(p, Locale.US).parse(cleaned.take(29))
                if (parsed != null) return parsed.time
            } catch (_: Exception) { }
        }
        return null
    }

    private fun cheapSharkStoreName(storeId: String): String = when (storeId) {
        "1" -> "Steam"
        "2" -> "GamersGate"
        "3" -> "GreenManGaming"
        "7" -> "GOG"
        "8" -> "Origin"
        "11" -> "Humble Store"
        "13" -> "Uplay"
        "15" -> "Fanatical"
        "21" -> "WinGameStore"
        "23" -> "GameBillet"
        "25" -> "Epic Games"
        "27" -> "Gamesplanet"
        "30" -> "IndieGala"
        "35" -> "DreamGame"
        else -> "Digital Store"
    }

    private fun defaultBannerForCategory(category: OfferCategory): String = when (category) {
        OfferCategory.RESTAURANT, OfferCategory.BAKERY -> "dining"
        OfferCategory.BANKING, OfferCategory.CASHBACK_EMI, OfferCategory.TELECOM -> "banking"
        OfferCategory.TRAVEL, OfferCategory.ENTERTAINMENT -> "travel"
        OfferCategory.SHOPPING, OfferCategory.FASHION, OfferCategory.ONLINE,
        OfferCategory.GROCERY, OfferCategory.HEALTHCARE, OfferCategory.FURNITURE,
        OfferCategory.BEAUTY, OfferCategory.PHARMACY, OfferCategory.BOOKS,
        OfferCategory.LIFESTYLE, OfferCategory.SPORTS, OfferCategory.HOME_KITCHEN -> "shopping"
    }

    private fun deduplicateOffers(items: List<Offer>): List<Offer> {
        val now = System.currentTimeMillis()
        val seen = linkedMapOf<String, Offer>()
        for (offer in items) {
            if (offer.expiresAtMillis in 1 until now) continue
            val normKey = listOf(
                offer.merchant.lowercase().trim(),
                offer.titleEn.lowercase().replace(Regex("[^a-z0-9]"), "").take(64),
                offer.sourceUrl.substringBefore("?").lowercase().trim()
            ).joinToString("|")
            val existing = seen[normKey]
            if (existing == null ||
                (offer.imageUrl.isNotBlank() && existing.imageUrl.isBlank()) ||
                (offer.expiresAtMillis > 0L && existing.expiresAtMillis == 0L)
            ) {
                seen[normKey] = offer
            }
        }
        return seen.values.toList()
    }

    private fun deterministicOfferId(prefix: String, key: String): String =
        "${prefix}_${key.hashCode().toUInt().toString(16)}"

    companion object {
        private const val MAX_BODY_CHARS = 768_000
        private const val MAX_HTML_CHARS = 350_000
        private const val MAX_ITEMS_PER_SYNC = 20

        /**
         * Built-in real, free, keyless public HTTPS offer websites & APIs.
         * Zero fake/demo entries — every offer comes directly from these live sources.
         */
        fun defaultLiveFeedSources(): List<FeedSource> = listOf(
            FeedSource(
                id = "live_slickdeals_frontpage",
                name = "Slickdeals Frontpage",
                url = "https://slickdeals.net/newsearch.php?mode=frontpage&searcharea=deals&searchin=first&rss=1",
                format = "RSS",
                defaultCategory = OfferCategory.SHOPPING.key,
                enabled = true
            ),
            FeedSource(
                id = "live_slickdeals_popular",
                name = "Slickdeals Hot Deals",
                url = "https://slickdeals.net/newsearch.php?mode=popdeals&searcharea=deals&searchin=first&rss=1",
                format = "RSS",
                defaultCategory = OfferCategory.FASHION.key,
                enabled = true
            ),
            FeedSource(
                id = "live_cheapshark_deals",
                name = "CheapShark Store Deals",
                url = "https://www.cheapshark.com/api/1.0/deals?pageSize=20&sortBy=Savings",
                format = "JSON",
                defaultCategory = OfferCategory.ONLINE.key,
                enabled = true
            ),
            FeedSource(
                id = "live_gamerpower_free",
                name = "GamerPower Free Offers",
                url = "https://www.gamerpower.com/api/giveaways?sort-by=popularity",
                format = "JSON",
                defaultCategory = OfferCategory.ONLINE.key,
                enabled = true
            )
        )
    }
}
