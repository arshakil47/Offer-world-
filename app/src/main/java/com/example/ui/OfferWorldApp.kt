package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.FeedCollectorService
import com.example.data.OfferWorldRepository
import com.example.data.PreferencesRepository
import com.example.data.local.OfferWorldDatabase
import com.example.model.SourceSector
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AllOffersScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfferDetailsScreen
import com.example.ui.screens.OfficialDirectoryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedOffersScreen
import com.example.ui.theme.OfferWorldTheme
import com.example.util.BengaliStrings
import com.example.util.EnglishStrings
import com.example.util.LocalAppStrings
import com.example.util.NetworkMonitor
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val OFFERS = "all_offers"
    const val SAVED = "saved_offers"
    const val PROFILE = "profile"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN = "admin_dashboard"
    const val OFFER_DETAILS = "offer_details/{offerId}"
    const val OFFICIAL_SOURCES = "official_sources?sector={sector}"

    fun officialSources(sector: SourceSector? = null): String =
        if (sector != null) "official_sources?sector=${sector.key}" else "official_sources?sector=ALL"

    fun offerDetails(offerId: String): String {
        val encoded = URLEncoder.encode(offerId, StandardCharsets.UTF_8.toString())
        return "offer_details/$encoded"
    }
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun OfferWorldApp() {
    val context = LocalContext.current

    val vm: OfferWorldViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val prefsRepo = PreferencesRepository(app)
                val dao = OfferWorldDatabase.getInstance(app).dao()
                OfferWorldViewModel(
                    repository = OfferWorldRepository(dao, prefsRepo),
                    prefsRepository = prefsRepo,
                    feedCollector = FeedCollectorService(),
                    networkStatusFlow = NetworkMonitor.observeStatus(app)
                )
            }
        }
    )

    val prefs by vm.userPrefs.collectAsStateWithLifecycle()
    val isBn = prefs.language == "bn"
    val strings = if (isBn) BengaliStrings else EnglishStrings

    val offersState by vm.offersState.collectAsStateWithLifecycle()
    val displayOffers by vm.displayOffers.collectAsStateWithLifecycle()
    val banners by vm.displayBanners.collectAsStateWithLifecycle()
    val notifications by vm.displayNotifications.collectAsStateWithLifecycle()
    val savedOffersState by vm.savedOffersState.collectAsStateWithLifecycle()
    val savedIds by vm.savedOfferIds.collectAsStateWithLifecycle()
    val readIds by vm.readNotificationIds.collectAsStateWithLifecycle()
    val unreadCount by vm.unreadNotificationCount.collectAsStateWithLifecycle()
    val filterState by vm.filterState.collectAsStateWithLifecycle()
    val filteredOffers by vm.filteredOffers.collectAsStateWithLifecycle()
    val feedSources by vm.feedSources.collectAsStateWithLifecycle()
    val busyAction by vm.busyAction.collectAsStateWithLifecycle()
    val networkStatus by vm.networkStatus.collectAsStateWithLifecycle()
    val syncingLiveOffers by vm.syncingLiveOffers.collectAsStateWithLifecycle()
    val lastSyncError by vm.lastSyncError.collectAsStateWithLifecycle()
    val locationDetecting by vm.locationDetecting.collectAsStateWithLifecycle()
    val scanningBdSites by vm.scanningBdSites.collectAsStateWithLifecycle()
    val bdSiteScanStatuses by vm.bdSiteScanStatuses.collectAsStateWithLifecycle()
    val expiredCount by vm.expiredOfferCount.collectAsStateWithLifecycle()
    val duplicateCount by vm.duplicateCount.collectAsStateWithLifecycle()
    val extractingUrl by vm.extractingUrl.collectAsStateWithLifecycle()
    val socialSyncStatus by vm.socialSyncStatus.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabs = remember(strings) {
        listOf(
            NavTab(Routes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTab(Routes.EXPLORE, strings.navExplore, Icons.Filled.Category, Icons.Outlined.Category, "nav_explore"),
            NavTab(Routes.OFFERS, strings.navOffers, Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer, "nav_offers"),
            NavTab(Routes.SAVED, strings.navSaved, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_saved"),
            NavTab(Routes.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    val showChrome = currentRoute in tabs.map { it.route }

    fun switchTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        OfferWorldTheme(isBengali = isBn) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showChrome && !useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                tabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { switchTab(tab.route) },
                                        modifier = Modifier.testTag(tab.tag),
                                        icon = {
                                            if (tab.route == Routes.SAVED && savedIds.isNotEmpty()) {
                                                BadgedBox(badge = { Badge { Text(savedIds.size.toString()) } }) {
                                                    Icon(
                                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        },
                                        label = { Text(tab.label, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showChrome && useRail) {
                            NavigationRail(
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                tabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { switchTab(tab.route) },
                                        icon = {
                                            Icon(
                                                if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME,
                            modifier = Modifier.weight(1f),
                            enterTransition = { fadeIn(tween(220)) },
                            exitTransition = { fadeOut(tween(180)) }
                        ) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    offersState = offersState,
                                    displayOffers = displayOffers,
                                    filteredOffers = filteredOffers,
                                    filterState = filterState,
                                    banners = banners,
                                    savedIds = savedIds,
                                    unreadAlerts = unreadCount,
                                    detectedArea = prefs.detectedArea,
                                    networkStatus = networkStatus,
                                    syncingLiveOffers = syncingLiveOffers,
                                    lastSyncError = lastSyncError,
                                    lastSyncMillis = prefs.lastSyncMillis,
                                    locationDetecting = locationDetecting,
                                    onSelectCity = { city -> vm.setCity(city) },
                                    onDetectLocation = { vm.detectLocationCity(context) },
                                    onLocationModeSelect = vm::setLocationMode,
                                    onSearchChange = vm::setSearchQuery,
                                    onCategorySelect = vm::selectCategoryFilter,
                                    onDealTypeSelect = vm::selectDealTypeFilter,
                                    onPlatformSelect = vm::selectPlatformFilter,
                                    onBankSelect = vm::selectBankFilter,
                                    onSortSelect = vm::selectSort,
                                    onClearFilters = vm::clearFilters,
                                    onRefreshLive = { vm.refreshLiveOffers(userInitiated = true) },
                                    onToggleLanguage = vm::setLanguage,
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onOpenAllOffers = { switchTab(Routes.OFFERS) },
                                    onOpenOfficialDirectory = { sector ->
                                        navController.navigate(Routes.officialSources(sector))
                                    },
                                    onQuickFilter = { cat, dealType, platform, sort ->
                                        vm.applyQuickFilter(category = cat, dealType = dealType, platform = platform, sort = sort)
                                        switchTab(Routes.OFFERS)
                                    },
                                    onOfferClick = { id -> navController.navigate(Routes.offerDetails(id)) },
                                    onToggleSave = vm::toggleSaveOffer
                                )
                            }

                            composable(Routes.EXPLORE) {
                                ExploreScreen(
                                    displayOffers = displayOffers,
                                    onSelectCategory = { cat ->
                                        vm.applyQuickFilter(category = cat, dealType = null)
                                        switchTab(Routes.OFFERS)
                                    },
                                    onSelectDealType = { dealType ->
                                        vm.applyQuickFilter(category = null, dealType = dealType)
                                        switchTab(Routes.OFFERS)
                                    },
                                    onOpenOfficialDirectory = {
                                        navController.navigate(Routes.officialSources(null))
                                    }
                                )
                            }

                            composable(Routes.OFFERS) {
                                AllOffersScreen(
                                    offersState = offersState,
                                    allOffersCount = displayOffers.size,
                                    filteredOffers = filteredOffers,
                                    filterState = filterState,
                                    savedIds = savedIds,
                                    networkStatus = networkStatus,
                                    syncingLiveOffers = syncingLiveOffers,
                                    lastSyncError = lastSyncError,
                                    lastSyncMillis = prefs.lastSyncMillis,
                                    onRefreshLive = { vm.refreshLiveOffers(userInitiated = true) },
                                    onSearchChange = vm::setSearchQuery,
                                    onCategorySelect = vm::selectCategoryFilter,
                                    onDealTypeSelect = vm::selectDealTypeFilter,
                                    onPlatformSelect = vm::selectPlatformFilter,
                                    onBankSelect = vm::selectBankFilter,
                                    onLocationModeSelect = vm::setLocationMode,
                                    onCitySelect = { city -> vm.setCity(city) },
                                    onSortSelect = vm::selectSort,
                                    onClearFilters = vm::clearFilters,
                                    onOfferClick = { id -> navController.navigate(Routes.offerDetails(id)) },
                                    onToggleSave = vm::toggleSaveOffer
                                )
                            }

                            composable(Routes.SAVED) {
                                SavedOffersScreen(
                                    savedState = savedOffersState,
                                    onOfferClick = { id -> navController.navigate(Routes.offerDetails(id)) },
                                    onRemove = vm::removeSavedOffer,
                                    onBrowseDeals = { switchTab(Routes.OFFERS) }
                                )
                            }

                            composable(Routes.PROFILE) {
                                ProfileScreen(
                                    displayName = prefs.displayName,
                                    selectedCity = prefs.city,
                                    language = prefs.language,
                                    notificationsEnabled = prefs.notificationsEnabled,
                                    savedCount = savedIds.size,
                                    onUpdateName = vm::setDisplayName,
                                    onSelectCity = { city -> vm.setCity(city) },
                                    onDetectCity = { vm.detectLocationCity(context) },
                                    onSelectLanguage = vm::setLanguage,
                                    onToggleNotifications = vm::setNotificationsEnabled,
                                    onOpenSaved = { switchTab(Routes.SAVED) },
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onOpenAdmin = { navController.navigate(Routes.ADMIN) }
                                )
                            }

                            composable(
                                route = Routes.NOTIFICATIONS,
                                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(260)) },
                                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(220)) }
                            ) {
                                NotificationsScreen(
                                    notifications = notifications,
                                    readIds = readIds,
                                    onBack = { navController.popBackStack() },
                                    onMarkAllRead = vm::markAllNotificationsRead,
                                    onNotificationClick = { notif ->
                                        vm.markAllNotificationsRead()
                                        if (notif.offerId.isNotBlank()) {
                                            navController.navigate(Routes.offerDetails(notif.offerId))
                                        }
                                    },
                                    onPermissionResult = { granted ->
                                        vm.setNotificationsEnabled(granted)
                                    }
                                )
                            }

                            composable(
                                route = Routes.ADMIN,
                                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(260)) },
                                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(220)) }
                            ) {
                                AdminDashboardScreen(
                                    isAdmin = true,
                                    adminEmail = null,
                                    offersState = offersState,
                                    feedSources = feedSources,
                                    busyAction = busyAction,
                                    syncingLiveOffers = syncingLiveOffers,
                                    lastSyncError = lastSyncError,
                                    expiredCount = expiredCount,
                                    duplicateCount = duplicateCount,
                                    extractingUrl = extractingUrl,
                                    metaGraphToken = prefs.metaGraphToken,
                                    socialPageIds = prefs.socialPageIds,
                                    socialSyncStatus = socialSyncStatus,
                                    onBack = { navController.popBackStack() },
                                    onSyncAllLive = { vm.refreshLiveOffers(userInitiated = true) },
                                    onCleanupExpired = vm::cleanupExpiredOffers,
                                    onApproveOffer = vm::approveOffer,
                                    onRejectOffer = vm::rejectOffer,
                                    onSaveOffer = { offer, existingId, bannerUri, done ->
                                        vm.saveAdminOffer(offer, existingId, bannerUri, context, done)
                                    },
                                    onDeleteOffer = vm::deleteAdminOffer,
                                    onBroadcastNotification = { tEn, tBn, bEn, bBn, status, done ->
                                        vm.broadcastNotification(context, tEn, tBn, bEn, bBn, status, done)
                                    },
                                    onAddFeedSource = vm::addFeedSource,
                                    onDeleteFeedSource = vm::deleteFeedSource,
                                    onSyncFeedSource = vm::syncFeedSource,
                                    onExtractUrl = vm::extractOfferFromUrl,
                                    onSaveSocialConfig = vm::saveSocialApiConfig,
                                    onSyncSocialPages = vm::syncSocialPages
                                )
                            }

                            composable(
                                route = Routes.OFFICIAL_SOURCES,
                                arguments = listOf(
                                    navArgument("sector") {
                                        type = NavType.StringType
                                        defaultValue = "ALL"
                                    }
                                ),
                                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(260)) },
                                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(220)) }
                            ) { entry ->
                                val rawSector = entry.arguments?.getString("sector")
                                val initialSector = if (rawSector.isNullOrBlank() || rawSector == "ALL") null
                                else SourceSector.fromKey(rawSector)
                                OfficialDirectoryScreen(
                                    initialSector = initialSector,
                                    displayOffers = displayOffers,
                                    siteStatuses = bdSiteScanStatuses,
                                    scanning = scanningBdSites,
                                    onBack = { navController.popBackStack() },
                                    onScanAll = { vm.scanOfficialBangladeshSites(userInitiated = true) },
                                    onViewSiteOffers = { siteName ->
                                        vm.clearFilters()
                                        vm.setSearchQuery(siteName)
                                        switchTab(Routes.OFFERS)
                                    }
                                )
                            }

                            composable(
                                route = Routes.OFFER_DETAILS,
                                arguments = listOf(navArgument("offerId") { type = NavType.StringType }),
                                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(260)) },
                                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(220)) }
                            ) { entry ->
                                val rawId = entry.arguments?.getString("offerId").orEmpty()
                                val decodedId = try {
                                    URLDecoder.decode(rawId, StandardCharsets.UTF_8.toString())
                                } catch (_: Exception) {
                                    rawId
                                }
                                val offer = displayOffers.firstOrNull { it.id == decodedId }
                                OfferDetailsScreen(
                                    offer = offer,
                                    isSaved = decodedId in savedIds,
                                    onBack = { navController.popBackStack() },
                                    onToggleSave = vm::toggleSaveOffer,
                                    onShowMessage = { msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
