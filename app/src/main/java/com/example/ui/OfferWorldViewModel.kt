package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FeedCollectorService
import com.example.data.OfferWorldRepository
import com.example.data.PreferencesRepository
import com.example.data.UrlExtractResult
import com.example.data.UserPrefs
import com.example.model.ApprovalStatus
import com.example.model.Banner
import com.example.model.DealType
import com.example.model.FeedSource
import com.example.model.NotificationItem
import com.example.model.Offer
import com.example.model.OfferCategory
import com.example.model.SavedOffer
import com.example.model.SourcePlatform
import com.example.model.SourceStatus
import com.example.model.UiState
import com.example.util.ImageHelper
import com.example.util.LocationHelper
import com.example.util.NetworkStatus
import com.example.util.OfferNotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class OfferSort {
    TRENDING, LATEST, DISCOUNT, EXPIRING_SOON
}

enum class LocationFilterMode(val key: String) {
    NEAR_ME("NEAR_ME"),
    LOCAL_ONLY("LOCAL_ONLY"),
    ALL_ONLINE("ALL_ONLINE");

    companion object {
        fun fromKey(raw: String?): LocationFilterMode =
            entries.firstOrNull { it.key.equals(raw, true) } ?: NEAR_ME
    }
}

data class OfferFilterState(
    val query: String = "",
    val category: OfferCategory? = null,
    val dealType: DealType? = null,
    val platform: SourcePlatform? = null,
    val bankFilter: String? = null,
    val city: String = "Nationwide",
    val locationMode: LocationFilterMode = LocationFilterMode.NEAR_ME,
    val sort: OfferSort = OfferSort.TRENDING
)

class OfferWorldViewModel(
    private val repository: OfferWorldRepository,
    private val prefsRepository: PreferencesRepository,
    private val feedCollector: FeedCollectorService,
    networkStatusFlow: Flow<NetworkStatus>
) : ViewModel() {

    private val _busyAction = MutableStateFlow(false)
    val busyAction: StateFlow<Boolean> = _busyAction.asStateFlow()

    private val _syncingLiveOffers = MutableStateFlow(false)
    val syncingLiveOffers: StateFlow<Boolean> = _syncingLiveOffers.asStateFlow()

    private val _lastSyncError = MutableStateFlow<String?>(null)
    val lastSyncError: StateFlow<String?> = _lastSyncError.asStateFlow()

    private val _lastSyncSummary = MutableStateFlow<String?>(null)
    val lastSyncSummary: StateFlow<String?> = _lastSyncSummary.asStateFlow()

    private val _scanningBdSites = MutableStateFlow(false)
    val scanningBdSites: StateFlow<Boolean> = _scanningBdSites.asStateFlow()

    private val _bdSiteScanStatuses = MutableStateFlow<Map<String, String>>(emptyMap())
    val bdSiteScanStatuses: StateFlow<Map<String, String>> = _bdSiteScanStatuses.asStateFlow()

    private val _locationDetecting = MutableStateFlow(false)
    val locationDetecting: StateFlow<Boolean> = _locationDetecting.asStateFlow()

    private val _extractingUrl = MutableStateFlow(false)
    val extractingUrl: StateFlow<Boolean> = _extractingUrl.asStateFlow()

    private val _socialSyncStatus = MutableStateFlow<String?>(null)
    val socialSyncStatus: StateFlow<String?> = _socialSyncStatus.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val networkStatus: StateFlow<NetworkStatus> = networkStatusFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), NetworkStatus.ONLINE)

    val userPrefs: StateFlow<UserPrefs> = prefsRepository.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UserPrefs())

    private val _filterState = MutableStateFlow(OfferFilterState())
    val filterState: StateFlow<OfferFilterState> = _filterState.asStateFlow()

    val offersState: StateFlow<UiState<List<Offer>>> = repository.observeOffers()
        .map<List<Offer>, UiState<List<Offer>>> { list ->
            UiState.Success(list.filter { it.sourceStatus != SourceStatus.DEMO.key })
        }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing offers", error)
            emit(UiState.Error(error.localizedMessage ?: "Failed to load offers"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val bannersState: StateFlow<UiState<List<Banner>>> = repository.observeBanners()
        .map<List<Banner>, UiState<List<Banner>>> { list ->
            UiState.Success(list.filter { it.sourceStatus != SourceStatus.DEMO.key })
        }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(UiState.Error(error.localizedMessage ?: "Failed to load banners"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> = repository.observeNotifications()
        .map<List<NotificationItem>, UiState<List<NotificationItem>>> { list ->
            UiState.Success(list.filter { it.sourceStatus != SourceStatus.DEMO.key })
        }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(UiState.Error(error.localizedMessage ?: "Failed to load alerts"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val savedOffersState: StateFlow<UiState<List<SavedOffer>>> = repository.observeSavedOffers()
        .map<List<SavedOffer>, UiState<List<SavedOffer>>> { list ->
            UiState.Success(list.filter { it.sourceStatus != SourceStatus.DEMO.key })
        }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(UiState.Error(error.localizedMessage ?: "Failed to load saved offers"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val readNotificationIds: StateFlow<Set<String>> = repository.observeReadNotificationIds()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val feedSources: StateFlow<List<FeedSource>> = repository.observeFeedSources()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val displayOffers: StateFlow<List<Offer>> = offersState
        .map { state ->
            when (state) {
                is UiState.Success -> {
                    val seen = linkedMapOf<String, Offer>()
                    state.data
                        .filter {
                            it.active &&
                                !it.expired() &&
                                it.sourceStatus != SourceStatus.DEMO.key &&
                                it.approvalStatus == ApprovalStatus.APPROVED.key
                        }
                        .forEach { offer ->
                            val k = "${offer.merchant.lowercase().trim()}|${offer.titleEn.lowercase().trim()}"
                            if (k !in seen) seen[k] = offer
                        }
                    seen.values.toList()
                }
                else -> emptyList()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val expiredOfferCount: StateFlow<Int> = offersState
        .map { state ->
            (state as? UiState.Success)?.data?.count { it.expired() } ?: 0
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val pendingApprovalCount: StateFlow<Int> = offersState
        .map { state ->
            (state as? UiState.Success)?.data?.count {
                it.approvalStatus == ApprovalStatus.PENDING.key ||
                    (it.sourceStatus == SourceStatus.FEED.key && it.approvalStatus == ApprovalStatus.APPROVED.key)
            } ?: 0
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val duplicateCount: StateFlow<Int> = offersState
        .map { state ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            val unique = list.map { "${it.merchant.lowercase().trim()}|${it.titleEn.lowercase().trim()}" }.toSet()
            (list.size - unique.size).coerceAtLeast(0)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    /**
     * Carousel banners are always backed by real admin banners or the top highest-discount
     * real live offers. Never shows hardcoded or fake demo banners.
     */
    val displayBanners: StateFlow<List<Banner>> = combine(bannersState, displayOffers) { bState, offers ->
        val offersById = offers.associateBy { it.id }
        val adminBanners = (bState as? UiState.Success)?.data
            ?.filter { it.active && it.sourceStatus != SourceStatus.DEMO.key }
            ?.map { b ->
                val linked = offersById[b.targetOfferId]
                b.copy(
                    sourceUrl = linked?.sourceUrl.orEmpty(),
                    expiresAtMillis = linked?.expiresAtMillis ?: 0L
                )
            }
            .orEmpty()
        if (adminBanners.isNotEmpty()) {
            adminBanners
        } else {
            offers
                .filter { it.active }
                .sortedWith(
                    compareByDescending<Offer> { it.createdBy == "bd_official_scan" }
                        .thenByDescending { it.featured }
                        .thenByDescending { it.discountPercent }
                )
                .take(5)
                .mapIndexed { idx, offer ->
                    Banner(
                        id = "live_bnr_${offer.id}",
                        titleEn = offer.titleEn,
                        titleBn = offer.titleBn,
                        subtitleEn = "${offer.merchant} • ${offer.city}",
                        subtitleBn = "${offer.merchant} • ${offer.city}",
                        badgeText = offer.discountLabel,
                        bannerKey = offer.bannerKey.ifBlank { "shopping" },
                        imageUrl = offer.imageUrl,
                        targetOfferId = offer.id,
                        targetCategory = offer.category,
                        sourceUrl = offer.sourceUrl,
                        expiresAtMillis = offer.expiresAtMillis,
                        sortOrder = idx.toLong(),
                        active = true,
                        sourceStatus = offer.sourceStatus
                    )
                }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val displayNotifications: StateFlow<List<NotificationItem>> = notificationsState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data
                else -> emptyList()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val savedOfferIds: StateFlow<Set<String>> = savedOffersState
        .map { state ->
            if (state is UiState.Success) state.data.map { it.offerId }.toSet()
            else emptySet()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val unreadNotificationCount: StateFlow<Int> = combine(displayNotifications, readNotificationIds) { list, read ->
        list.count { it.id !in read }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val filteredOffers: StateFlow<List<Offer>> = combine(displayOffers, _filterState) { offers, filter ->
        val q = filter.query.trim()
        val userCity = filter.city

        val matched = offers.filter { offer ->
            if (!offer.active || offer.expired() || offer.sourceStatus == SourceStatus.DEMO.key) return@filter false
            if (filter.category != null && offer.category != filter.category.key) return@filter false
            if (filter.dealType != null && offer.dealType != filter.dealType.key) return@filter false
            if (filter.platform != null && offer.sourcePlatform != filter.platform.key) return@filter false
            if (!filter.bankFilter.isNullOrBlank()) {
                val bf = filter.bankFilter
                val matchesBank = offer.bankName.contains(bf, true) ||
                    offer.merchant.contains(bf, true) ||
                    offer.titleEn.contains(bf, true) ||
                    offer.eligibilityEn.contains(bf, true) ||
                    offer.descriptionEn.contains(bf, true)
                if (!matchesBank) return@filter false
            }

            val isOnlineWorldwide = offer.city.equals("Online / Worldwide", true) || offer.city.isBlank()
            val isNationwide = offer.city.equals("Nationwide", true)
            val isExactCity = userCity != "Nationwide" &&
                userCity != "Online / Worldwide" &&
                offer.city.equals(userCity, true)

            val locationOk = when (filter.locationMode) {
                LocationFilterMode.ALL_ONLINE -> true
                LocationFilterMode.LOCAL_ONLY -> {
                    if (userCity == "Nationwide" || userCity == "Online / Worldwide") {
                        !isOnlineWorldwide
                    } else {
                        isExactCity || isNationwide
                    }
                }
                LocationFilterMode.NEAR_ME -> {
                    if (userCity == "Nationwide" || userCity == "Online / Worldwide") {
                        true
                    } else {
                        isExactCity || isNationwide || isOnlineWorldwide
                    }
                }
            }
            if (!locationOk) return@filter false

            if (q.isNotEmpty()) {
                offer.titleEn.contains(q, true) ||
                    offer.titleBn.contains(q, true) ||
                    offer.merchant.contains(q, true) ||
                    offer.sourceName.contains(q, true) ||
                    offer.sourcePlatformEnum().labelEn.contains(q, true) ||
                    offer.bankName.contains(q, true) ||
                    offer.area.contains(q, true) ||
                    offer.branches.contains(q, true) ||
                    offer.promoCode.contains(q, true) ||
                    offer.city.contains(q, true) ||
                    offer.discountLabel.contains(q, true) ||
                    offer.descriptionEn.contains(q, true)
            } else true
        }

        // Prioritize exact user city matches first when a specific city is selected
        val cityPriority: (Offer) -> Int = { offer ->
            when {
                userCity != "Nationwide" && userCity != "Online / Worldwide" &&
                    offer.city.equals(userCity, true) -> 2
                offer.city.equals("Nationwide", true) -> 1
                else -> 0
            }
        }

        when (filter.sort) {
            OfferSort.TRENDING -> matched.sortedWith(
                compareByDescending(cityPriority)
                    .thenByDescending { it.trending }
                    .thenByDescending { it.featured }
                    .thenByDescending { it.discountPercent }
            )
            OfferSort.LATEST -> matched.sortedWith(
                compareByDescending(cityPriority)
                    .thenByDescending { it.updatedAtMillis.coerceAtLeast(it.createdAtMillis) }
            )
            OfferSort.DISCOUNT -> matched.sortedWith(
                compareByDescending(cityPriority)
                    .thenByDescending { it.discountPercent }
            )
            OfferSort.EXPIRING_SOON -> matched.sortedWith(
                compareByDescending(cityPriority)
                    .thenBy { if (it.expiresAtMillis > 0L) it.expiresAtMillis else Long.MAX_VALUE }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private var wasOffline = false

    init {
        viewModelScope.launch {
            repository.purgeDemoData()
            repository.ensureDefaultLiveFeedSources()
            val prefs = prefsRepository.prefsFlow.first()
            _filterState.value = _filterState.value.copy(
                city = prefs.city,
                locationMode = LocationFilterMode.fromKey(prefs.locationMode)
            )
            // Initial live website sync
            refreshLiveOffers(userInitiated = false)
        }

        // Keep filter state synchronized with persisted prefs
        viewModelScope.launch {
            userPrefs.collect { prefs ->
                val targetMode = LocationFilterMode.fromKey(prefs.locationMode)
                if (_filterState.value.city != prefs.city || _filterState.value.locationMode != targetMode) {
                    _filterState.value = _filterState.value.copy(
                        city = prefs.city,
                        locationMode = targetMode
                    )
                }
            }
        }

        // Auto-retry live fetch when connectivity returns after being offline/failed
        viewModelScope.launch {
            networkStatus.collect { status ->
                if (status == NetworkStatus.OFFLINE) {
                    wasOffline = true
                } else if (status == NetworkStatus.ONLINE && (wasOffline || (displayOffers.value.isEmpty() && _lastSyncError.value != null))) {
                    wasOffline = false
                    refreshLiveOffers(userInitiated = false)
                }
            }
        }

        // Periodic scheduled refresh every 30 minutes while app is active
        viewModelScope.launch {
            while (isActive) {
                delay(PERIODIC_REFRESH_MS)
                if (networkStatus.value == NetworkStatus.ONLINE && !_syncingLiveOffers.value) {
                    refreshLiveOffers(userInitiated = false)
                }
            }
        }
    }

    fun refreshLiveOffers(userInitiated: Boolean = true) {
        if (_syncingLiveOffers.value) return
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            if (networkStatus.value == NetworkStatus.OFFLINE) {
                val msg = if (isBn) "ইন্টারনেট সংযোগ নেই। সংযোগ পেলে আবার চেষ্টা করুন।"
                else "No internet connection. Reconnect to fetch live website offers."
                _lastSyncError.value = msg
                if (userInitiated) _events.emit(msg)
                return@launch
            }

            _syncingLiveOffers.value = true
            _lastSyncError.value = null
            try {
                val result = repository.syncAllLiveFeeds(feedCollector)
                if (result.offers.isNotEmpty()) {
                    val sourceCount = result.successfulSources.size
                    val summary = if (isBn) {
                        "$sourceCount টি ওয়েবসাইট থেকে ${result.offers.size} টি লাইভ অফার পাওয়া গেছে"
                    } else {
                        "Loaded ${result.offers.size} live offers from $sourceCount websites"
                    }
                    _lastSyncSummary.value = summary
                    if (result.failedSources.isNotEmpty()) {
                        _lastSyncError.value = if (isBn) {
                            "${result.failedSources.size} টি ওয়েবসাইট সাড়া দেয়নি।"
                        } else {
                            "${result.failedSources.size} source(s) timed out: ${result.failedSources.keys.joinToString(", ")}"
                        }
                    }
                    if (userInitiated) _events.emit(summary)
                } else {
                    val firstErr = result.failedSources.values.firstOrNull() ?: "Connection timed out"
                    val msg = if (isBn) {
                        "লাইভ অফার লোড করা যায়নি ($firstErr)। আবার চেষ্টা করুন।"
                    } else {
                        "Couldn't fetch live offers ($firstErr). Please tap Retry."
                    }
                    _lastSyncError.value = msg
                    if (userInitiated) _events.emit(msg)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = if (isBn) "নেটওয়ার্ক ত্রুটি: ${e.localizedMessage ?: "পুনরায় চেষ্টা করুন"}"
                else "Network error: ${e.localizedMessage ?: "Please try again"}"
                _lastSyncError.value = msg
                if (userInitiated) _events.emit(msg)
            } finally {
                _syncingLiveOffers.value = false
            }

            // Phase 2: scan official Bangladeshi bank, aviation, hotel, resort, motel, park & travel sites
            scanOfficialBangladeshSites(userInitiated = false)
        }
    }

    fun scanOfficialBangladeshSites(userInitiated: Boolean = true) {
        if (_scanningBdSites.value) return
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            if (networkStatus.value == NetworkStatus.OFFLINE) {
                if (userInitiated) {
                    _events.emit(
                        if (isBn) "ইন্টারনেট সংযোগ নেই।" else "No internet connection to scan BD websites."
                    )
                }
                return@launch
            }
            _scanningBdSites.value = true
            try {
                val scan = repository.syncOfficialBangladeshSites(feedCollector)
                _bdSiteScanStatuses.value = scan.siteStatuses
                if (userInitiated) {
                    val msg = if (scan.offers.isNotEmpty()) {
                        if (isBn) "${scan.successfulSites} টি বাংলাদেশি সাইট থেকে ${scan.offers.size} টি অফার পাওয়া গেছে!"
                        else "Found ${scan.offers.size} live offers across ${scan.successfulSites} BD official websites!"
                    } else {
                        if (isBn) "বাংলাদেশি সাইটগুলো ডায়নামিক পেজ ব্যবহার করছে — সরাসরি অফিসিয়াল সাইটে ভিজিট করুন।"
                        else "Scanned BD websites. Most use dynamic JS pages — tap any site to open its official offers page."
                    }
                    _events.emit(msg)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (userInitiated) {
                    _events.emit(if (isBn) "সাইট স্ক্যান সম্পন্ন হয়নি।" else "BD website scan could not complete.")
                }
            } finally {
                _scanningBdSites.value = false
            }
        }
    }

    fun setSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(query = query)
    }

    fun selectCategoryFilter(category: OfferCategory?) {
        _filterState.value = _filterState.value.copy(category = category)
    }

    fun selectDealTypeFilter(dealType: DealType?) {
        _filterState.value = _filterState.value.copy(dealType = dealType)
    }

    fun selectPlatformFilter(platform: SourcePlatform?) {
        _filterState.value = _filterState.value.copy(
            platform = if (_filterState.value.platform == platform) null else platform
        )
    }

    fun selectBankFilter(bank: String?) {
        _filterState.value = _filterState.value.copy(
            bankFilter = if (_filterState.value.bankFilter == bank) null else bank
        )
    }

    fun selectSort(sort: OfferSort) {
        _filterState.value = _filterState.value.copy(sort = sort)
    }

    fun setLocationMode(mode: LocationFilterMode) {
        _filterState.value = _filterState.value.copy(locationMode = mode)
        viewModelScope.launch {
            prefsRepository.setLocationMode(mode.key)
        }
    }

    fun clearFilters() {
        _filterState.value = OfferFilterState(
            city = userPrefs.value.city,
            locationMode = LocationFilterMode.fromKey(userPrefs.value.locationMode)
        )
    }

    fun applyQuickFilter(
        category: OfferCategory? = null,
        dealType: DealType? = null,
        platform: SourcePlatform? = null,
        sort: OfferSort = OfferSort.TRENDING
    ) {
        _filterState.value = OfferFilterState(
            category = category,
            dealType = dealType,
            platform = platform,
            sort = sort,
            city = userPrefs.value.city,
            locationMode = LocationFilterMode.fromKey(userPrefs.value.locationMode)
        )
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            prefsRepository.setDisplayName(name)
            val isBn = userPrefs.value.language == "bn"
            _events.emit(if (isBn) "নাম আপডেট হয়েছে" else "Profile name updated")
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            prefsRepository.setLanguage(lang)
        }
    }

    fun setCity(city: String, area: String = "") {
        _filterState.value = _filterState.value.copy(city = city)
        viewModelScope.launch {
            prefsRepository.setCity(city, area)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setNotificationsEnabled(enabled)
        }
    }

    fun detectLocationCity(context: Context) {
        if (_locationDetecting.value) return
        viewModelScope.launch {
            _locationDetecting.value = true
            val detected = LocationHelper.detectLiveLocation(context)
            _locationDetecting.value = false
            val isBn = userPrefs.value.language == "bn"
            if (detected != null) {
                setCity(detected.city, detected.area)
                val label = if (detected.area.isNotBlank()) "${detected.area}, ${detected.city}" else detected.city
                _events.emit(if (isBn) "লাইভ লোকেশন: $label" else "Live location detected: $label")
            } else {
                _events.emit(
                    if (isBn) "লোকেশন পাওয়া যায়নি, ম্যানুয়ালি শহর নির্বাচন করুন।"
                    else "Could not detect location. Please pick a city manually."
                )
            }
        }
    }

    fun toggleSaveOffer(offer: Offer) {
        val currentlySaved = offer.id in savedOfferIds.value
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            repository.toggleSaveOffer(offer, currentlySaved)
                .onSuccess { saved ->
                    _events.emit(
                        when {
                            saved && isBn -> "অফারটি সেভ হয়েছে"
                            saved -> "Saved to favorites"
                            isBn -> "সেভড তালিকা থেকে সরানো হয়েছে"
                            else -> "Removed from saved"
                        }
                    )
                }
                .onFailure { _events.emit(it.localizedMessage ?: "Failed to update saved offers") }
        }
    }

    fun removeSavedOffer(offerId: String) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            repository.removeSavedOffer(offerId)
                .onFailure { _events.emit(if (isBn) "মুছতে সমস্যা হয়েছে" else "Failed to remove saved offer") }
        }
    }

    fun markAllNotificationsRead() {
        val ids = displayNotifications.value.map { it.id }.filter { it.isNotBlank() }
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.markNotificationsRead(ids)
        }
    }

    fun saveAdminOffer(
        offer: Offer,
        existingOfferId: String?,
        bannerUri: Uri?,
        context: Context,
        onDone: () -> Unit
    ) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            _busyAction.value = true
            val finalImageUrl = if (bannerUri != null) {
                ImageHelper.encodeBannerToDataUri(context, bannerUri)
                    .getOrElse { err ->
                        _busyAction.value = false
                        _events.emit(err.localizedMessage ?: "Failed to process selected banner image.")
                        return@launch
                    }
            } else {
                offer.imageUrl
            }

            val payload = offer.copy(imageUrl = finalImageUrl)
            repository.saveOffer(payload, existingOfferId)
                .onSuccess { savedId ->
                    if (existingOfferId == null && payload.featured) {
                        repository.saveBanner(
                            Banner(
                                id = "bnr_$savedId",
                                titleEn = payload.titleEn.take(80),
                                titleBn = payload.titleBn.take(120),
                                subtitleEn = "${payload.merchant} • ${payload.discountLabel}".take(140),
                                subtitleBn = "${payload.merchant} • ${payload.discountLabel}".take(180),
                                badgeText = payload.discountLabel.take(30),
                                bannerKey = payload.bannerKey.ifBlank { "shopping" },
                                imageUrl = finalImageUrl,
                                targetOfferId = savedId,
                                targetCategory = payload.category,
                                sortOrder = 0L,
                                active = payload.active,
                                sourceStatus = SourceStatus.VERIFIED.key
                            )
                        )
                    }
                    _events.emit(
                        if (existingOfferId == null) {
                            if (isBn) "অফার প্রকাশিত হয়েছে!" else "Offer published!"
                        } else {
                            if (isBn) "অফার আপডেট হয়েছে!" else "Offer updated!"
                        }
                    )
                    onDone()
                }
                .onFailure { _events.emit(it.localizedMessage ?: "Failed to save offer") }
            _busyAction.value = false
        }
    }

    fun deleteAdminOffer(offerId: String) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            _busyAction.value = true
            repository.deleteOffer(offerId)
                .onSuccess { _events.emit(if (isBn) "অফার মুছে ফেলা হয়েছে" else "Offer deleted") }
                .onFailure { _events.emit(it.localizedMessage ?: "Failed to delete offer") }
            _busyAction.value = false
        }
    }

    fun approveOffer(offerId: String) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            _busyAction.value = true
            repository.approveAndVerifyOffer(offerId)
                .onSuccess {
                    _events.emit(
                        if (isBn) "অফার অনুমোদিত ও যাচাইকৃত হয়েছে" else "Offer approved & marked Verified"
                    )
                }
                .onFailure { _events.emit(it.localizedMessage ?: "Failed to approve offer") }
            _busyAction.value = false
        }
    }

    fun rejectOffer(offerId: String) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            _busyAction.value = true
            repository.rejectOffer(offerId)
                .onSuccess { _events.emit(if (isBn) "অফার বাতিল করা হয়েছে" else "Offer rejected & hidden") }
                .onFailure { _events.emit(it.localizedMessage ?: "Failed to reject offer") }
            _busyAction.value = false
        }
    }

    fun cleanupExpiredOffers() {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            _busyAction.value = true
            repository.cleanupExpiredOffers()
                .onSuccess { count ->
                    _events.emit(
                        if (isBn) "$count টি মেয়াদোত্তীর্ণ অফার সরানো হয়েছে"
                        else "Cleaned up $count expired offer(s)"
                    )
                }
                .onFailure { _events.emit(it.localizedMessage ?: "Cleanup failed") }
            _busyAction.value = false
        }
    }

    fun broadcastNotification(
        context: Context,
        titleEn: String,
        titleBn: String,
        bodyEn: String,
        bodyBn: String,
        sourceStatus: SourceStatus,
        onDone: () -> Unit
    ) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            _busyAction.value = true
            repository.publishNotification(
                titleEn = titleEn,
                titleBn = titleBn,
                bodyEn = bodyEn,
                bodyBn = bodyBn,
                sourceStatus = sourceStatus
            ).onSuccess {
                if (userPrefs.value.notificationsEnabled) {
                    OfferNotificationHelper.showDealAlert(
                        context,
                        title = if (isBn && titleBn.isNotBlank()) titleBn else titleEn,
                        body = if (isBn && bodyBn.isNotBlank()) bodyBn else bodyEn
                    )
                }
                _events.emit(if (isBn) "অ্যালার্ট পাঠানো হয়েছে!" else "Deal alert sent!")
                onDone()
            }.onFailure { _events.emit(it.localizedMessage ?: "Failed to publish alert") }
            _busyAction.value = false
        }
    }

    fun addFeedSource(name: String, url: String, format: String, defaultCategory: String, onDone: () -> Unit) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            _busyAction.value = true
            repository.addFeedSource(name, url, format, defaultCategory)
                .onSuccess {
                    _events.emit(if (isBn) "ফিড সোর্স যুক্ত হয়েছে" else "Feed source added")
                    onDone()
                }
                .onFailure { _events.emit(it.localizedMessage ?: "Failed to add feed source") }
            _busyAction.value = false
        }
    }

    fun deleteFeedSource(sourceId: String) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            repository.deleteFeedSource(sourceId)
                .onFailure { _events.emit(if (isBn) "ফিড মুছতে সমস্যা হয়েছে" else "Failed to delete feed") }
        }
    }

    fun syncFeedSource(source: FeedSource) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            _busyAction.value = true
            repository.syncFeedSource(source, feedCollector)
                .onSuccess { count ->
                    _events.emit(
                        if (isBn) "${source.name} থেকে $count টি লাইভ অফার সিঙ্ক হয়েছে"
                        else "Synced $count live offers from ${source.name}"
                    )
                }
                .onFailure { _events.emit(it.localizedMessage ?: "Feed sync failed") }
            _busyAction.value = false
        }
    }

    fun extractOfferFromUrl(url: String, onResult: (UrlExtractResult) -> Unit) {
        viewModelScope.launch {
            _extractingUrl.value = true
            feedCollector.extractOfferPreviewFromUrl(url)
                .onSuccess { res ->
                    onResult(res)
                }
                .onFailure { err ->
                    _events.emit(err.localizedMessage ?: "Invalid HTTPS URL")
                }
            _extractingUrl.value = false
        }
    }

    fun saveSocialApiConfig(token: String, pageIds: String) {
        val isBn = userPrefs.value.language == "bn"
        viewModelScope.launch {
            prefsRepository.saveSocialApiConfig(token, pageIds)
            _socialSyncStatus.value = if (token.isBlank() || pageIds.isBlank()) {
                if (isBn) "মেটা এপিআই সংযুক্ত নয় — ম্যানুয়াল পোস্ট লিঙ্ক ব্যবহার করুন।"
                else "Meta API not connected — public web feeds & manual post URLs active."
            } else {
                if (isBn) "মেটা গ্রাফ এপিআই তথ্য সংরক্ষিত হয়েছে।"
                else "Meta Graph API credentials saved locally on device."
            }
            _events.emit(if (isBn) "সোশ্যাল কনফিগারেশন সংরক্ষিত" else "Social Collector settings saved")
        }
    }

    fun syncSocialPages() {
        val prefs = userPrefs.value
        val isBn = prefs.language == "bn"
        viewModelScope.launch {
            if (networkStatus.value == NetworkStatus.OFFLINE) {
                val msg = if (isBn) "ইন্টারনেট সংযোগ নেই।" else "No internet connection."
                _socialSyncStatus.value = msg
                _events.emit(msg)
                return@launch
            }
            _busyAction.value = true
            val result = repository.syncAuthorizedSocialPages(
                collector = feedCollector,
                accessToken = prefs.metaGraphToken,
                pageIdsRaw = prefs.socialPageIds
            )
            _socialSyncStatus.value = result.statusMessage
            _events.emit(result.statusMessage)
            _busyAction.value = false
        }
    }

    companion object {
        private const val TAG = "OfferWorldVM"
        private const val STOP_TIMEOUT_MS = 5000L
        private const val PERIODIC_REFRESH_MS = 30L * 60L * 1000L
    }
}
