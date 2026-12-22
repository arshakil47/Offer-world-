package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DealType
import com.example.model.Offer
import com.example.model.OfferCategory
import com.example.model.OfficialBangladeshDirectory
import com.example.model.SourcePlatform
import com.example.model.UiState
import com.example.ui.LocationFilterMode
import com.example.ui.OfferFilterState
import com.example.ui.OfferSort
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.NetworkStatusBanner
import com.example.ui.components.OfferCard
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandYellow
import com.example.util.LocalAppStrings
import com.example.util.NetworkStatus

@Composable
fun AllOffersScreen(
    offersState: UiState<List<Offer>>,
    allOffersCount: Int,
    filteredOffers: List<Offer>,
    filterState: OfferFilterState,
    savedIds: Set<String>,
    networkStatus: NetworkStatus,
    syncingLiveOffers: Boolean,
    lastSyncError: String?,
    lastSyncMillis: Long,
    onRefreshLive: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (OfferCategory?) -> Unit,
    onDealTypeSelect: (DealType?) -> Unit,
    onPlatformSelect: (SourcePlatform?) -> Unit = {},
    onBankSelect: (String?) -> Unit,
    onLocationModeSelect: (LocationFilterMode) -> Unit,
    onCitySelect: (String) -> Unit,
    onSortSelect: (OfferSort) -> Unit,
    onClearFilters: () -> Unit,
    onOfferClick: (String) -> Unit,
    onToggleSave: (Offer) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showCityPicker by remember { mutableStateOf(false) }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = filterState.city,
            onSelectCity = onCitySelect,
            onDismiss = { showCityPicker = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.allOffersTitle} (${filteredOffers.size})",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandYellow,
                        modifier = Modifier
                            .testTag("offers_city_pill")
                            .clickable { showCityPicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = strings.cityTitle,
                                tint = BrandBlueDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (filterState.city == "Nationwide") strings.allCities else filterState.city,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BrandBlueDeep
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = filterState.query,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filterState.query.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("all_offers_search_input")
                )

                // Location mode chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filterState.locationMode == LocationFilterMode.NEAR_ME,
                            onClick = { onLocationModeSelect(LocationFilterMode.NEAR_ME) },
                            label = { Text(strings.modeNearMe) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.locationMode == LocationFilterMode.LOCAL_ONLY,
                            onClick = { onLocationModeSelect(LocationFilterMode.LOCAL_ONLY) },
                            label = { Text(strings.modeLocalOnly) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.locationMode == LocationFilterMode.ALL_ONLINE,
                            onClick = { onLocationModeSelect(LocationFilterMode.ALL_ONLINE) },
                            label = { Text(strings.modeAllOnline) }
                        )
                    }
                }

                // Category chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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

                // Deal type + Sort chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(DealType.entries) { type ->
                        FilterChip(
                            selected = filterState.dealType == type,
                            onClick = {
                                onDealTypeSelect(if (filterState.dealType == type) null else type)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandYellow.copy(alpha = 0.35f)
                            ),
                            label = { Text(if (strings.isBn) type.labelBn else type.labelEn) }
                        )
                    }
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
                    if (filterState.category != null || filterState.dealType != null ||
                        filterState.platform != null || filterState.query.isNotBlank() ||
                        !filterState.bankFilter.isNullOrBlank()
                    ) {
                        item {
                            TextButton(onClick = onClearFilters) {
                                Text(if (strings.isBn) "রিসেট" else "Reset")
                            }
                        }
                    }
                }

                // Source platform chips (Facebook, Website, Instagram, Coupon, Food Delivery, Bank/MFS)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filterState.platform == null,
                            onClick = { onPlatformSelect(null) },
                            label = { Text(if (strings.isBn) "সব প্ল্যাটফর্ম" else "All Sources") }
                        )
                    }
                    items(
                        listOf(
                            SourcePlatform.FACEBOOK,
                            SourcePlatform.WEBSITE,
                            SourcePlatform.INSTAGRAM,
                            SourcePlatform.FOOD_DELIVERY,
                            SourcePlatform.MFS_BANK,
                            SourcePlatform.COUPON_SITE
                        )
                    ) { platform ->
                        FilterChip(
                            selected = filterState.platform == platform,
                            onClick = { onPlatformSelect(platform) },
                            label = { Text(if (strings.isBn) platform.labelBn else platform.labelEn) }
                        )
                    }
                }

                // Bank / Card filter chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            label = { Text(bank) }
                        )
                    }
                }
            }
        }

        NetworkStatusBanner(
            networkStatus = networkStatus,
            syncing = syncingLiveOffers,
            lastSyncError = lastSyncError,
            hasCachedOffers = allOffersCount > 0,
            lastSyncMillis = lastSyncMillis,
            onRetry = onRefreshLive,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
        )

        when (offersState) {
            is UiState.Loading -> LoadingStateView(modifier = Modifier.weight(1f))
            is UiState.Error -> ErrorStateView(message = offersState.message, onRetry = onRefreshLive)
            is UiState.Success -> {
                if (filteredOffers.isEmpty()) {
                    when {
                        allOffersCount == 0 && networkStatus == NetworkStatus.OFFLINE -> EmptyStateView(
                            icon = Icons.Filled.WifiOff,
                            title = strings.offlineTitle,
                            subtitle = strings.offlineBody,
                            actionLabel = strings.retry,
                            onAction = onRefreshLive
                        )
                        allOffersCount == 0 -> EmptyStateView(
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
                            subtitle = if (strings.isBn) "ফিল্টার পরিবর্তন করে আবার চেষ্টা করুন।"
                            else "Try clearing search or picking another city.",
                            actionLabel = if (strings.isBn) "ফিল্টার রিসেট করুন" else "Reset Filters",
                            onAction = onClearFilters
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredOffers, key = { it.id }) { offer ->
                            OfferCard(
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
    }
}
