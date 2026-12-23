package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Banner
import com.example.model.DealType
import com.example.model.Offer
import com.example.model.OfferCategory
import com.example.model.OfficialBangladeshDirectory
import com.example.model.SourcePlatform
import com.example.model.SourceSector
import com.example.model.UiState
import com.example.ui.LocationFilterMode
import com.example.ui.OfferFilterState
import com.example.ui.OfferSort
import com.example.ui.components.BannerCarousel
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.CompactOfferCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.NetworkStatusBanner
import com.example.ui.components.OfferCard
import com.example.ui.components.OwBrandBadge
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CatBanking
import com.example.ui.theme.CatCashback
import com.example.ui.theme.CatOnline
import com.example.ui.theme.CatRestaurant
import com.example.ui.theme.DangerRed
import com.example.util.LocalAppStrings
import com.example.util.LocationHelper
import com.example.util.NetworkStatus

@Composable
fun HomeScreen(
    offersState: UiState<List<Offer>>,
    displayOffers: List<Offer>,
    filteredOffers: List<Offer>,
    filterState: OfferFilterState,
    banners: List<Banner>,
    savedIds: Set<String>,
    unreadAlerts: Int,
    detectedArea: String,
    networkStatus: NetworkStatus,
    syncingLiveOffers: Boolean,
    lastSyncError: String?,
    lastSyncMillis: Long,
    locationDetecting: Boolean,
    onSelectCity: (String) -> Unit,
    onDetectLocation: () -> Unit,
    onLocationModeSelect: (LocationFilterMode) -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (OfferCategory?) -> Unit,
    onDealTypeSelect: (DealType?) -> Unit,
    onPlatformSelect: (SourcePlatform?) -> Unit = {},
    onBankSelect: (String?) -> Unit,
    onSortSelect: (OfferSort) -> Unit,
    onClearFilters: () -> Unit,
    onRefreshLive: () -> Unit,
    onToggleLanguage: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAllOffers: () -> Unit,
    onOpenOfficialDirectory: (SourceSector?) -> Unit,
    onQuickFilter: (OfferCategory?, DealType?, SourcePlatform?, OfferSort) -> Unit,
    onOfferClick: (String) -> Unit,
    onToggleSave: (Offer) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var showCityPicker by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectLocation()
    }

    val hasActiveFilters = filterState.query.isNotBlank() ||
        filterState.category != null ||
        filterState.dealType != null ||
        filterState.platform != null ||
        !filterState.bankFilter.isNullOrBlank()

    val trending = remember(displayOffers) {
        displayOffers
            .filter { it.active && (it.trending || it.featured || it.discountPercent >= 40L) }
            .sortedByDescending { it.discountPercent }
            .take(6)
    }

    val latestOffers = remember(displayOffers) {
        displayOffers
            .filter { it.active }
            .sortedByDescending { it.updatedAtMillis.coerceAtLeast(it.createdAtMillis) }
            .take(6)
    }

    val expiringSoonOffers = remember(displayOffers) {
        val now = System.currentTimeMillis()
        displayOffers
            .filter { it.active && it.expiresAtMillis > now }
            .sortedBy { it.expiresAtMillis }
            .take(6)
    }

    val locationLabelText = remember(filterState.city, detectedArea, strings.isBn) {
        when {
            filterState.city == "Nationwide" -> if (strings.isBn) "সব লোকেশন" else "All Locations"
            filterState.city == "Online / Worldwide" -> if (strings.isBn) "অনলাইন" else "Online"
            detectedArea.isNotBlank() -> "$detectedArea, ${filterState.city}"
            else -> filterState.city
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = filterState.city,
            onSelectCity = onSelectCity,
            onDismiss = { showCityPicker = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luminous Gemini-inspired curved hero header with LIVE location + inline search
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BrandBlueDeep, BrandBlue, Color(0xFF1E6CE8))
                        )
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            OwBrandBadge(size = 40.dp)
                            Column {
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = strings.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandYellow,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onRefreshLive,
                                enabled = !syncingLiveOffers,
                                modifier = Modifier.testTag("home_refresh_live_button")
                            ) {
                                if (syncingLiveOffers) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = BrandYellow
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = strings.refreshLive,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                            ) {
                                TextButton(
                                    onClick = { onToggleLanguage(if (strings.isBn) "en" else "bn") },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("home_lang_toggle")
                                ) {
                                    Text(
                                        text = if (strings.isBn) "EN" else "বাং",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Box {
                                IconButton(
                                    onClick = onOpenNotifications,
                                    modifier = Modifier.testTag("home_notifications_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = strings.notificationsTitle,
                                        tint = Color.White,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                                if (unreadAlerts > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-6).dp, y = 6.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(BrandYellow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (unreadAlerts > 9) "9+" else unreadAlerts.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandBlueDeep,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live Location bar (GPS detect + manual city picker)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_location_button")
                                .clickable { showCityPicker = true },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = strings.cityTitle,
                                    tint = BrandYellow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (locationDetecting) strings.detectingLocation else locationLabelText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_gps_detect_button")
                                .clickable(enabled = !locationDetecting) {
                                    if (LocationHelper.hasCoarseLocationPermission(context)) {
                                        onDetectLocation()
                                    } else {
                                        locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = BrandYellow
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (locationDetecting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = BrandBlueDeep
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = strings.useGpsLocation,
                                        tint = BrandBlueDeep,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Text(
                                    text = if (strings.isBn) "জিপিএস" else "GPS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandBlueDeep,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // Inline Live Search Input right on the front page
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 14.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = BrandBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (filterState.query.isEmpty()) {
                                    Text(
                                        text = strings.searchPlaceholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF5A6B84),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = filterState.query,
                                    onValueChange = onSearchChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = BrandBlueDeep
                                    ),
                                    cursorBrush = SolidColor(BrandBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("home_search_input")
                                )
                            }
                            if (filterState.query.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.testTag("home_search_clear")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = Color(0xFF5A6B84),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Network / Sync / Freshness status banner
        item {
            NetworkStatusBanner(
                networkStatus = networkStatus,
                syncing = syncingLiveOffers,
                lastSyncError = lastSyncError,
                hasCachedOffers = displayOffers.isNotEmpty(),
                lastSyncMillis = lastSyncMillis,
                onRetry = onRefreshLive,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Live Promotional Carousel (tap banner -> full details; Official Site button -> browser)
        if (banners.isNotEmpty() && !hasActiveFilters) {
            item {
                BannerCarousel(
                    banners = banners,
                    onBannerClick = { banner ->
                        when {
                            banner.targetOfferId.isNotBlank() -> onOfferClick(banner.targetOfferId)
                            banner.targetCategory.isNotBlank() -> onQuickFilter(
                                OfferCategory.fromRaw(banner.targetCategory),
                                null,
                                null,
                                OfferSort.TRENDING
                            )
                            else -> onOpenAllOffers()
                        }
                    },
                    onOpenOfficialSite = { url ->
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: Exception) {
                            Toast.makeText(context, "Unable to open official website", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }

        // Bangladeshi Official Websites Strip (Banks, Aviation, Hotels, Resorts/Motels, Parks, Travel/Apps)
        if (!hasActiveFilters) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = strings.bdSourcesTitle,
                        actionLabel = strings.seeAll,
                        onAction = { onOpenOfficialDirectory(null) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(SourceSector.entries) { sector ->
                            val (icon, color) = sectorVisual(sector)
                            val count = OfficialBangladeshDirectory.countBySector(sector)
                            Surface(
                                modifier = Modifier
                                    .clickable { onOpenOfficialDirectory(sector) }
                                    .testTag("home_bd_sector_${sector.key.lowercase()}"),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, color.copy(alpha = 0.28f)),
                                shadowElevation = 1.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(color.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (strings.isBn) sector.labelBn else sector.labelEn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (strings.isBn) "$count টি ওয়েবসাইট" else "$count official sites",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Inline Location Mode + Category + Deal-Type + Sort filters right on front page
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filterState.locationMode == LocationFilterMode.NEAR_ME,
                            onClick = { onLocationModeSelect(LocationFilterMode.NEAR_ME) },
                            label = { Text(strings.modeNearMe) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandYellow.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.testTag("home_mode_near_me")
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.locationMode == LocationFilterMode.LOCAL_ONLY,
                            onClick = { onLocationModeSelect(LocationFilterMode.LOCAL_ONLY) },
                            label = { Text(strings.modeLocalOnly) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandYellow.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.testTag("home_mode_local_only")
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.locationMode == LocationFilterMode.ALL_ONLINE,
                            onClick = { onLocationModeSelect(LocationFilterMode.ALL_ONLINE) },
                            label = { Text(strings.modeAllOnline) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandYellow.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.testTag("home_mode_all_online")
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = filterState.category == null,
                            onClick = { onCategorySelect(null) },
                            label = { Text(if (strings.isBn) "সব" else "All") }
                        )
                    }
                    items(OfferCategory.entries) { cat ->
                        FilterChip(
                            selected = filterState.category == cat,
                            onClick = {
                                onCategorySelect(if (filterState.category == cat) null else cat)
                            },
                            label = { Text(if (strings.isBn) cat.labelBn else cat.labelEn) }
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = filterState.sort == OfferSort.LATEST,
                            onClick = {
                                onSortSelect(
                                    if (filterState.sort == OfferSort.LATEST) OfferSort.TRENDING
                                    else OfferSort.LATEST
                                )
                            },
                            label = { Text(strings.sortLatest) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.sort == OfferSort.DISCOUNT,
                            onClick = {
                                onSortSelect(
                                    if (filterState.sort == OfferSort.DISCOUNT) OfferSort.TRENDING
                                    else OfferSort.DISCOUNT
                                )
                            },
                            label = { Text(strings.sortDiscount) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.sort == OfferSort.EXPIRING_SOON,
                            onClick = {
                                onSortSelect(
                                    if (filterState.sort == OfferSort.EXPIRING_SOON) OfferSort.TRENDING
                                    else OfferSort.EXPIRING_SOON
                                )
                            },
                            label = { Text(strings.sortExpiring) }
                        )
                    }
                    items(DealType.entries) { dt ->
                        FilterChip(
                            selected = filterState.dealType == dt,
                            onClick = {
                                onDealTypeSelect(if (filterState.dealType == dt) null else dt)
                            },
                            label = { Text(if (strings.isBn) dt.labelBn else dt.labelEn) }
                        )
                    }
                    if (hasActiveFilters) {
                        item {
                            TextButton(onClick = onClearFilters) {
                                Text(if (strings.isBn) "রিসেট" else "Reset")
                            }
                        }
                    }
                }

                // Bank / Card-wise offer filter chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(OfficialBangladeshDirectory.popularBanksAndCards) { bank ->
                        FilterChip(
                            selected = filterState.bankFilter == bank,
                            onClick = { onBankSelect(bank) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalance,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(bank) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier.testTag("home_bank_chip_${bank.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        // Quick collection tiles (always visible for fast discovery across Social, Web, BOGO, Cashback, Malls)
        if (!hasActiveFilters) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.quickFilters,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.TrendingUp,
                                label = strings.latestOffers,
                                color = BrandBlue,
                                onClick = { onQuickFilter(null, null, null, OfferSort.LATEST) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.CardGiftcard,
                                label = strings.facebookDeals,
                                color = Color(0xFF1877F2),
                                onClick = { onQuickFilter(null, null, SourcePlatform.FACEBOOK, OfferSort.LATEST) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.AccountBalance,
                                label = strings.websiteDeals,
                                color = BrandBlueDeep,
                                onClick = { onQuickFilter(null, null, SourcePlatform.WEBSITE, OfferSort.LATEST) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.CardGiftcard,
                                label = if (strings.isBn) "বাই ১ গেট ১" else "Buy 1 Get 1",
                                color = CatRestaurant,
                                onClick = { onQuickFilter(null, DealType.B1G1, null, OfferSort.TRENDING) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.CardGiftcard,
                                label = if (strings.isBn) "বাই ১ গেট ২" else "Buy 1 Get 2",
                                color = Color(0xFFD84315),
                                onClick = { onQuickFilter(null, DealType.B1G2, null, OfferSort.TRENDING) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.CardGiftcard,
                                label = if (strings.isBn) "বাই ১ গেট ৩" else "Buy 1 Get 3",
                                color = Color(0xFFC2185B),
                                onClick = { onQuickFilter(null, DealType.B1G3, null, OfferSort.TRENDING) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.CardGiftcard,
                                label = if (strings.isBn) "বাই ১ গেট ৪" else "Buy 1 Get 4",
                                color = Color(0xFF8E24AA),
                                onClick = { onQuickFilter(null, DealType.B1G4, null, OfferSort.TRENDING) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.Payments,
                                label = if (strings.isBn) "ক্যাশব্যাক" else "Cashback",
                                color = CatCashback,
                                onClick = { onQuickFilter(null, DealType.CASHBACK, null, OfferSort.TRENDING) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.Schedule,
                                label = strings.shoppingFilter,
                                color = CatOnline,
                                onClick = { onQuickFilter(OfferCategory.SHOPPING, null, null, OfferSort.TRENDING) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.CardGiftcard,
                                label = strings.restaurantsFilter,
                                color = DangerRed,
                                onClick = { onQuickFilter(OfferCategory.RESTAURANT, null, null, OfferSort.TRENDING) }
                            )
                        }
                        item {
                            QuickDealTile(
                                icon = Icons.Filled.AccountBalance,
                                label = strings.mallDiscounts,
                                color = CatBanking,
                                onClick = { onQuickFilter(OfferCategory.GROCERY, null, null, OfferSort.TRENDING) }
                            )
                        }
                    }
                }
            }
        }

        when (offersState) {
            is UiState.Loading -> item {
                Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                    LoadingStateView()
                }
            }
            is UiState.Error -> item {
                ErrorStateView(message = offersState.message, onRetry = onRefreshLive)
            }
            is UiState.Success -> {
                if (trending.isNotEmpty() && !hasActiveFilters && filterState.locationMode != LocationFilterMode.LOCAL_ONLY) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = strings.trendingOffers,
                                actionLabel = strings.seeAll,
                                onAction = onOpenAllOffers
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(trending, key = { "tr_${it.id}" }) { offer ->
                                    CompactOfferCard(
                                        offer = offer,
                                        isSaved = offer.id in savedIds,
                                        onClick = { onOfferClick(offer.id) },
                                        onToggleSave = { onToggleSave(offer) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (latestOffers.isNotEmpty() && !hasActiveFilters && filterState.locationMode != LocationFilterMode.LOCAL_ONLY) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = strings.latestOffers,
                                actionLabel = strings.seeAll,
                                onAction = {
                                    onSortSelect(OfferSort.LATEST)
                                    onOpenAllOffers()
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(latestOffers, key = { "lt_${it.id}" }) { offer ->
                                    CompactOfferCard(
                                        offer = offer,
                                        isSaved = offer.id in savedIds,
                                        onClick = { onOfferClick(offer.id) },
                                        onToggleSave = { onToggleSave(offer) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (expiringSoonOffers.isNotEmpty() && !hasActiveFilters) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = strings.expiringSoonOffers,
                                actionLabel = strings.seeAll,
                                onAction = {
                                    onSortSelect(OfferSort.EXPIRING_SOON)
                                    onOpenAllOffers()
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(expiringSoonOffers, key = { "ex_${it.id}" }) { offer ->
                                    CompactOfferCard(
                                        offer = offer,
                                        isSaved = offer.id in savedIds,
                                        onClick = { onOfferClick(offer.id) },
                                        onToggleSave = { onToggleSave(offer) }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "${strings.nearYou} (${filteredOffers.size})",
                        actionLabel = strings.seeAll,
                        onAction = onOpenAllOffers
                    )
                }

                if (filteredOffers.isEmpty()) {
                    item {
                        when {
                            displayOffers.isEmpty() && networkStatus == NetworkStatus.OFFLINE -> EmptyStateView(
                                icon = Icons.Filled.WifiOff,
                                title = strings.offlineTitle,
                                subtitle = strings.offlineBody,
                                actionLabel = strings.retry,
                                onAction = onRefreshLive
                            )
                            displayOffers.isEmpty() && syncingLiveOffers -> Box(
                                modifier = Modifier.fillMaxWidth().height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator()
                                    Spacer(Modifier.height(10.dp))
                                    Text(strings.syncingLiveOffers, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            displayOffers.isEmpty() -> EmptyStateView(
                                icon = Icons.Filled.Refresh,
                                title = strings.noLiveOffersYetTitle,
                                subtitle = strings.noLiveOffersYetBody,
                                actionLabel = strings.retry,
                                onAction = onRefreshLive
                            )
                            filterState.locationMode == LocationFilterMode.LOCAL_ONLY -> EmptyStateView(
                                icon = Icons.Filled.LocationOn,
                                title = strings.noLocalOffersTitle,
                                subtitle = strings.noLocalOffersBody,
                                actionLabel = strings.showNearMeOffers,
                                onAction = { onLocationModeSelect(LocationFilterMode.NEAR_ME) }
                            )
                            else -> EmptyStateView(
                                icon = Icons.Filled.SearchOff,
                                title = strings.noOffersFound,
                                subtitle = if (strings.isBn) "সার্চ বা ফিল্টার পরিবর্তন করে দেখুন।"
                                else "Try clearing search or changing category/location filters.",
                                actionLabel = if (strings.isBn) "ফিল্টার রিসেট করুন" else "Reset Filters",
                                onAction = onClearFilters
                            )
                        }
                    }
                } else {
                    items(filteredOffers.take(20), key = { "home_${it.id}" }) { offer ->
                        OfferCard(
                            offer = offer,
                            isSaved = offer.id in savedIds,
                            onClick = { onOfferClick(offer.id) },
                            onToggleSave = { onToggleSave(offer) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDealTile(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(50.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, color.copy(alpha = 0.24f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
