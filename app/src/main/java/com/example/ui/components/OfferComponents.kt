package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.Banner
import com.example.model.DealType
import com.example.model.Offer
import com.example.model.OfferCategory
import com.example.model.SourcePlatform
import com.example.model.SourceStatus
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CatBakery
import com.example.ui.theme.CatBanking
import com.example.ui.theme.CatBeauty
import com.example.ui.theme.CatBooks
import com.example.ui.theme.CatCashback
import com.example.ui.theme.CatEntertainment
import com.example.ui.theme.CatFashion
import com.example.ui.theme.CatFurniture
import com.example.ui.theme.CatGrocery
import com.example.ui.theme.CatHealthcare
import com.example.ui.theme.CatHomeKitchen
import com.example.ui.theme.CatLifestyle
import com.example.ui.theme.CatOnline
import com.example.ui.theme.CatPharmacy
import com.example.ui.theme.CatRestaurant
import com.example.ui.theme.CatShopping
import com.example.ui.theme.CatSports
import com.example.ui.theme.CatTelecom
import com.example.ui.theme.CatTravel
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberContainer
import com.example.ui.theme.FeedTeal
import com.example.ui.theme.FeedTealContainer
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenContainer
import com.example.util.ImageHelper
import com.example.util.LocalAppStrings
import com.example.util.LocationHelper
import com.example.util.NetworkStatus
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CategoryVisual(
    val icon: ImageVector,
    val color: Color
)

fun categoryVisual(category: OfferCategory): CategoryVisual = when (category) {
    OfferCategory.BANKING -> CategoryVisual(Icons.Filled.AccountBalance, CatBanking)
    OfferCategory.HEALTHCARE -> CategoryVisual(Icons.Filled.LocalHospital, CatHealthcare)
    OfferCategory.RESTAURANT -> CategoryVisual(Icons.Filled.Restaurant, CatRestaurant)
    OfferCategory.GROCERY -> CategoryVisual(Icons.Filled.Storefront, CatGrocery)
    OfferCategory.FASHION -> CategoryVisual(Icons.Filled.Checkroom, CatFashion)
    OfferCategory.SHOPPING -> CategoryVisual(Icons.Filled.ShoppingBag, CatShopping)
    OfferCategory.TRAVEL -> CategoryVisual(Icons.Filled.FlightTakeoff, CatTravel)
    OfferCategory.ENTERTAINMENT -> CategoryVisual(Icons.Filled.Movie, CatEntertainment)
    OfferCategory.ONLINE -> CategoryVisual(Icons.Filled.ShoppingCart, CatOnline)
    OfferCategory.CASHBACK_EMI -> CategoryVisual(Icons.Filled.Payments, CatCashback)
    OfferCategory.TELECOM -> CategoryVisual(Icons.Filled.SignalCellularAlt, CatTelecom)
    OfferCategory.FURNITURE -> CategoryVisual(Icons.Filled.Weekend, CatFurniture)
    OfferCategory.BEAUTY -> CategoryVisual(Icons.Filled.AutoAwesome, CatBeauty)
    OfferCategory.PHARMACY -> CategoryVisual(Icons.Filled.Medication, CatPharmacy)
    OfferCategory.BOOKS -> CategoryVisual(Icons.Filled.MenuBook, CatBooks)
    OfferCategory.BAKERY -> CategoryVisual(Icons.Filled.BakeryDining, CatBakery)
    OfferCategory.LIFESTYLE -> CategoryVisual(Icons.Filled.Style, CatLifestyle)
    OfferCategory.SPORTS -> CategoryVisual(Icons.Filled.SportsSoccer, CatSports)
    OfferCategory.HOME_KITCHEN -> CategoryVisual(Icons.Filled.Kitchen, CatHomeKitchen)
}

fun dealTypeIcon(dealType: DealType): ImageVector = when (dealType) {
    DealType.B1G1, DealType.B1G2, DealType.B1G3, DealType.B1G4 -> Icons.Filled.CardGiftcard
    DealType.BANK_CARD -> Icons.Filled.CreditCard
    DealType.CASHBACK -> Icons.Filled.Payments
    DealType.EMI -> Icons.Filled.Schedule
    DealType.DISCOUNT -> Icons.Filled.LocalOffer
    DealType.ONLINE_DEAL -> Icons.Filled.Language
}

fun bannerDrawableFor(bannerKey: String, category: String = ""): Int {
    return when (bannerKey.lowercase()) {
        "dining", "restaurant", "bakery" -> R.drawable.img_banner_dining
        "banking", "card", "emi", "telecom" -> R.drawable.img_banner_banking
        "travel", "flight", "entertainment", "park" -> R.drawable.img_banner_travel
        "shopping", "fashion", "online", "grocery", "healthcare",
        "furniture", "beauty", "pharmacy", "books", "lifestyle", "sports", "home_kitchen" ->
            R.drawable.img_banner_shopping
        else -> when (OfferCategory.fromRaw(category)) {
            OfferCategory.RESTAURANT, OfferCategory.BAKERY -> R.drawable.img_banner_dining
            OfferCategory.BANKING, OfferCategory.CASHBACK_EMI, OfferCategory.TELECOM -> R.drawable.img_banner_banking
            OfferCategory.TRAVEL, OfferCategory.ENTERTAINMENT -> R.drawable.img_banner_travel
            else -> R.drawable.img_banner_shopping
        }
    }
}

fun formatExpiryDate(millis: Long): String {
    if (millis <= 0L) return ""
    return SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(millis))
}

fun daysLeftLabel(millis: Long, isBn: Boolean): String {
    if (millis <= 0L) return if (isBn) "অফিসিয়াল সাইটে দেখুন" else "Check Official Site"
    val diffMs = millis - System.currentTimeMillis()
    if (diffMs < 0L) return if (isBn) "মেয়াদোত্তীর্ণ" else "Expired"
    val days = (diffMs / 86_400_000L).coerceAtLeast(1L)
    return if (isBn) "$days দিন বাকি" else "${days}d left"
}

/**
 * Returns (displayText, isUrgent) for offer deadlines.
 * Never fabricates a date when the website does not expose an explicit deadline.
 */
fun formatDeadlineSummary(millis: Long, isBn: Boolean): Pair<String, Boolean> {
    if (millis <= 0L) {
        return (if (isBn) "অফিসিয়াল সাইটে মেয়াদ দেখুন" else "Validity: Check Official Site") to false
    }
    val diffMs = millis - System.currentTimeMillis()
    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(millis))
    if (diffMs < 0L) {
        return (if (isBn) "মেয়াদ শেষ ($dateStr)" else "Expired ($dateStr)") to true
    }
    val days = (diffMs / 86_400_000L).coerceAtLeast(1L)
    val label = if (isBn) {
        "শেষ সময়: $dateStr ($days দিন বাকি)"
    } else {
        "Deadline: $dateStr (${days}d left)"
    }
    return label to (days <= 3L)
}

@Composable
fun OwBrandBadge(size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(BrandBlueDeep)
            .border(1.5.dp, BrandYellow.copy(alpha = 0.85f), RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ow_launcher_fg),
            contentDescription = "Offer World Logo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun OfferMediaImage(
    imageUrl: String,
    bannerKey: String,
    category: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val decodedBitmap = remember(imageUrl) {
        if (imageUrl.startsWith(ImageHelper.DATA_URI_PREFIX)) {
            ImageHelper.decodeDataUri(imageUrl)
        } else null
    }
    when {
        decodedBitmap != null -> {
            Image(
                bitmap = decodedBitmap.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
        ImageHelper.isSafeHttpsUrl(imageUrl) -> {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Crop,
                error = painterResource(id = bannerDrawableFor(bannerKey, category)),
                placeholder = painterResource(id = bannerDrawableFor(bannerKey, category))
            )
        }
        else -> {
            Image(
                painter = painterResource(id = bannerDrawableFor(bannerKey, category)),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun SourceStatusChip(status: SourceStatus, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val (bg, fg, icon, label) = when (status) {
        SourceStatus.DEMO -> Quad(DemoAmberContainer, DemoAmber, Icons.Filled.Info, strings.demoOnlyBadge)
        SourceStatus.FEED -> Quad(FeedTealContainer, FeedTeal, Icons.Filled.RssFeed, strings.feedBadge)
        SourceStatus.VERIFIED -> Quad(VerifiedGreenContainer, VerifiedGreen, Icons.Filled.CheckCircle, strings.verifiedBadge)
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SourcePlatformChip(platform: SourcePlatform, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val (bg, fg) = when (platform) {
        SourcePlatform.FACEBOOK -> Color(0xFFE7F0FD) to Color(0xFF1877F2)
        SourcePlatform.INSTAGRAM -> Color(0xFFFCE8F1) to Color(0xFFC13584)
        SourcePlatform.FOOD_DELIVERY -> Color(0xFFFFEBEE) to Color(0xFFD81B60)
        SourcePlatform.MFS_BANK -> Color(0xFFE0F2F1) to Color(0xFF00695C)
        SourcePlatform.COUPON_SITE -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        SourcePlatform.ADMIN_MANUAL -> Color(0xFFECEFF1) to Color(0xFF455A64)
        SourcePlatform.WEBSITE -> Color(0xFFE8F1FD) to BrandBlueDeep
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = if (strings.isBn) platform.labelBn else platform.labelEn,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

fun formatVerifiedOrFetched(offer: Offer, isBn: Boolean): String {
    val verifiedAt = offer.verifiedAtMillis
    val updatedAt = offer.updatedAtMillis.coerceAtLeast(offer.createdAtMillis)
    return when {
        verifiedAt > 0L -> {
            val d = formatExpiryDate(verifiedAt)
            if (isBn) "যাচাইকৃত: $d" else "Verified: $d"
        }
        updatedAt > 0L -> {
            val d = formatExpiryDate(updatedAt)
            if (isBn) "সংগৃহীত: $d" else "Fetched: $d"
        }
        else -> if (isBn) "অযাচাইকৃত" else "Not verified"
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

fun formatLastUpdated(millis: Long, isBn: Boolean): String {
    if (millis <= 0L) return ""
    val diffSec = ((System.currentTimeMillis() - millis) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60 -> if (isBn) "এইমাত্র আপডেট হয়েছে" else "Updated just now"
        diffSec < 3600 -> {
            val mins = diffSec / 60
            if (isBn) "$mins মিনিট আগে আপডেট" else "Updated ${mins}m ago"
        }
        else -> {
            val hrs = diffSec / 3600
            if (isBn) "$hrs ঘণ্টা আগে আপডেট" else "Updated ${hrs}h ago"
        }
    }
}

@Composable
fun NetworkStatusBanner(
    networkStatus: NetworkStatus,
    syncing: Boolean,
    lastSyncError: String?,
    hasCachedOffers: Boolean,
    lastSyncMillis: Long,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val showBanner = syncing ||
        networkStatus != NetworkStatus.ONLINE ||
        !lastSyncError.isNullOrBlank()

    if (!showBanner && lastSyncMillis <= 0L) return

    if (!showBanner) {
        // Subtle live freshness strip
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = VerifiedGreenContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.RssFeed,
                    contentDescription = null,
                    tint = VerifiedGreen,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${strings.liveSourcesLabel} • ${formatLastUpdated(lastSyncMillis, strings.isBn)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        return
    }

    val isOffline = networkStatus == NetworkStatus.OFFLINE
    val isLimited = networkStatus == NetworkStatus.LIMITED
    val bgColor = when {
        syncing -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        isOffline -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f)
        else -> DemoAmberContainer.copy(alpha = 0.9f)
    }
    val fgColor = when {
        syncing -> MaterialTheme.colorScheme.primary
        isOffline -> MaterialTheme.colorScheme.error
        else -> DemoAmber
    }
    val titleText = when {
        syncing -> strings.syncingLiveOffers
        isOffline -> strings.offlineTitle
        isLimited -> strings.limitedConnectionTitle
        else -> if (strings.isBn) "সিঙ্ক সমস্যা" else "Partial Feed Timeout"
    }
    val bodyText = when {
        syncing -> strings.liveSourcesLabel
        isOffline && hasCachedOffers -> strings.offlineCachedBody
        isOffline -> strings.offlineBody
        isLimited -> strings.limitedConnectionBody
        else -> lastSyncError.orEmpty()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("network_status_banner"),
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (syncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = fgColor
                )
            } else {
                Icon(
                    imageVector = if (isOffline) Icons.Filled.WifiOff else Icons.Filled.Info,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.labelMedium,
                    color = fgColor,
                    fontWeight = FontWeight.Bold
                )
                if (bodyText.isNotBlank()) {
                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodySmall,
                        color = fgColor.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!syncing) {
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.testTag("network_retry_button")
                ) {
                    Text(
                        text = strings.retry,
                        color = fgColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun BannerCarousel(
    banners: List<Banner>,
    onBannerClick: (Banner) -> Unit,
    onOpenOfficialSite: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (banners.isEmpty()) return
    val strings = LocalAppStrings.current
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        if (banners.size > 1) {
            while (true) {
                delay(4600L)
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(
                    page = next,
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                )
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val banner = banners[page]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
            val scale by animateFloatAsState(
                targetValue = if (kotlin.math.abs(pageOffset) < 0.2f) 1f else 0.96f,
                label = "bannerScale"
            )
            val (deadlineText, isUrgent) = formatDeadlineSummary(banner.expiresAtMillis, strings.isBn)
            val hasSafeUrl = ImageHelper.isSafeHttpsUrl(banner.sourceUrl)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(194.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .testTag("promo_banner_$page")
                    .clickable { onBannerClick(banner) },
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    OfferMediaImage(
                        imageUrl = banner.imageUrl,
                        bannerKey = banner.bannerKey,
                        category = banner.targetCategory,
                        contentDescription = banner.localizedTitle(strings.isBn),
                        modifier = Modifier.fillMaxSize()
                    )
                    // Deep Gemini-blue editorial scrim for crisp readable text
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to BrandBlueDeep.copy(alpha = 0.94f),
                                    0.64f to BrandBlue.copy(alpha = 0.7f),
                                    1f to Color.Black.copy(alpha = 0.28f)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                color = BrandYellow,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = banner.badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandBlueDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (banner.expiresAtMillis > 0L) {
                                Surface(
                                    color = if (isUrgent) DangerRed else Color.Black.copy(alpha = 0.52f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Schedule,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = daysLeftLabel(banner.expiresAtMillis, strings.isBn),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(0.9f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = banner.localizedTitle(strings.isBn),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = banner.localizedSubtitle(strings.isBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = deadlineText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandYellow,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (hasSafeUrl && onOpenOfficialSite != null) {
                                    Surface(
                                        color = Color.White,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .padding(start = 8.dp)
                                            .testTag("banner_official_site_$page")
                                            .clickable { onOpenOfficialSite(banner.sourceUrl) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = strings.officialSiteShort,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandBlueDeep
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = strings.goToOfficialWebsite,
                                                tint = BrandBlueDeep,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(banners.size) { index ->
                val selected = pagerState.currentPage == index
                val width by animateDpAsState(if (selected) 24.dp else 7.dp, label = "dotW")
                val color by animateColorAsState(
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    label = "dotColor"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(7.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Composable
fun OfferCard(
    offer: Offer,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val cat = offer.categoryEnum()
    val visual = categoryVisual(cat)
    val safeSourceUrl = offer.sourceUrl.takeIf { ImageHelper.isSafeHttpsUrl(it) }
    val locationText = when {
        offer.branches.isNotBlank() -> "${offer.city} • ${offer.branches}"
        offer.area.isNotBlank() -> "${offer.city}, ${offer.area}"
        else -> offer.city
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("offer_card_${offer.id}")
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
            ) {
                OfferMediaImage(
                    imageUrl = offer.imageUrl,
                    bannerKey = offer.bannerKey,
                    category = offer.category,
                    contentDescription = offer.localizedTitle(strings.isBn),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.16f),
                                1f to Color.Black.copy(alpha = 0.45f)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        color = BrandYellow,
                        shape = RoundedCornerShape(10.dp),
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = offer.discountLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandBlueDeep,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.92f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier.testTag("save_toggle_${offer.id}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isSaved) strings.savedOffer else strings.saveOffer,
                                tint = if (isSaved) DangerRed else BrandBlueDeep,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SourceStatusChip(offer.sourceStatusEnum())
                    SourcePlatformChip(offer.sourcePlatformEnum())
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.color,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = offer.merchant,
                        style = MaterialTheme.typography.labelMedium,
                        color = visual.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = if (offer.expired()) DangerRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = daysLeftLabel(offer.expiresAtMillis, strings.isBn),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (offer.expired()) DangerRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = offer.localizedTitle(strings.isBn),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (offer.promoCode.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${strings.promoCodeTitle}: ${offer.promoCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = locationText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${offer.sourceName} • ${formatVerifiedOrFetched(offer, strings.isBn)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (safeSourceUrl != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .clickable {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeSourceUrl)))
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = if (strings.isBn) "লিংক" else "Link",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = strings.originalLinkLabel,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactOfferCard(
    offer: Offer,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val cat = offer.categoryEnum()
    val visual = categoryVisual(cat)

    Card(
        modifier = modifier
            .width(248.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
            ) {
                OfferMediaImage(
                    imageUrl = offer.imageUrl,
                    bannerKey = offer.bannerKey,
                    category = offer.category,
                    contentDescription = offer.localizedTitle(strings.isBn),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.42f)
                            )
                        )
                )
                Surface(
                    color = BrandYellow,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = offer.discountLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandBlueDeep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isSaved) strings.savedOffer else strings.saveOffer,
                            tint = if (isSaved) DangerRed else BrandBlueDeep,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                SourceStatusChip(
                    status = offer.sourceStatusEnum(),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = offer.merchant,
                    style = MaterialTheme.typography.labelSmall,
                    color = visual.color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = offer.localizedTitle(strings.isBn),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${offer.city} • ${offer.sourceName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LoadingStateView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(44.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (onRetry != null) {
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.retry)
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(6.dp))
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun CityPickerDialog(
    currentCity: String,
    onSelectCity: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.cityTitle) },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(LocationHelper.SupportedCities) { city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectCity(city)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = city.equals(currentCity, ignoreCase = true),
                            onClick = {
                                onSelectCity(city)
                                onDismiss()
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (city == "Nationwide") strings.allCities else city,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
