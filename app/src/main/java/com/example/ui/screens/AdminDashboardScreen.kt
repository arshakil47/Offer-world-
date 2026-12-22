package com.example.ui.screens

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UrlExtractResult
import com.example.model.ApprovalStatus
import com.example.model.DealType
import com.example.model.FeedSource
import com.example.model.Offer
import com.example.model.OfferCategory
import com.example.model.SourcePlatform
import com.example.model.SourceStatus
import com.example.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SourceStatusChip
import com.example.ui.components.formatExpiryDate
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandYellow
import com.example.util.LocalAppStrings
import java.util.Calendar

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    adminEmail: String?,
    offersState: UiState<List<Offer>>,
    feedSources: List<FeedSource>,
    busyAction: Boolean,
    syncingLiveOffers: Boolean,
    lastSyncError: String?,
    expiredCount: Int = 0,
    duplicateCount: Int = 0,
    extractingUrl: Boolean = false,
    metaGraphToken: String = "",
    socialPageIds: String = "",
    socialSyncStatus: String? = null,
    onBack: () -> Unit,
    onSyncAllLive: () -> Unit,
    onCleanupExpired: () -> Unit = {},
    onApproveOffer: (String) -> Unit = {},
    onRejectOffer: (String) -> Unit = {},
    onSaveOffer: (Offer, String?, Uri?, () -> Unit) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onBroadcastNotification: (String, String, String, String, SourceStatus, () -> Unit) -> Unit,
    onAddFeedSource: (String, String, String, String, () -> Unit) -> Unit,
    onDeleteFeedSource: (String) -> Unit,
    onSyncFeedSource: (FeedSource) -> Unit,
    onExtractUrl: (String, (UrlExtractResult) -> Unit) -> Unit = { _, _ -> },
    onSaveSocialConfig: (String, String) -> Unit = { _, _ -> },
    onSyncSocialPages: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    if (!isAdmin) {
        Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(strings.adminDashboardTitle, style = MaterialTheme.typography.titleLarge)
                }
            }
            EmptyStateView(
                icon = Icons.Filled.Lock,
                title = if (strings.isBn) "অ্যাডমিন অনুমোদন প্রয়োজন" else "Admin Access Required",
                subtitle = if (strings.isBn)
                    "নিরাপত্তার জন্য শুধুমাত্র যাচাইকৃত অ্যাডমিন অ্যাকাউন্ট (${adminEmail ?: "signed-in account"}) অফার ও ফিড পরিবর্তন করতে পারবেন। Firebase Console-এ /admins/{uid} ডকুমেন্ট যুক্ত করে নতুন অ্যাডমিন অনুমোদন করুন।"
                else
                    "For security, only verified admin accounts can manage offers, banners, alerts, and feeds. Grant access by adding a document under /admins/{uid} in Firebase Console.",
                actionLabel = if (strings.isBn) "ফিরে যান" else "Go Back",
                onAction = onBack
            )
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var offerFilterMode by remember { mutableIntStateOf(0) } // 0=All, 1=Review Queue, 2=Expired
    var editingOffer by remember { mutableStateOf<Offer?>(null) }
    var editorNotice by remember { mutableStateOf<String?>(null) }
    var showOfferDialog by remember { mutableStateOf(false) }
    var pendingDeleteOffer by remember { mutableStateOf<Offer?>(null) }
    var showAddFeedDialog by remember { mutableStateOf(false) }

    val offers = (offersState as? UiState.Success)?.data.orEmpty()
    val filteredAdminOffers = remember(offers, offerFilterMode) {
        when (offerFilterMode) {
            1 -> offers.filter {
                it.approvalStatus == ApprovalStatus.PENDING.key ||
                    it.sourceStatus == SourceStatus.FEED.key
            }
            2 -> offers.filter { it.expired() }
            else -> offers
        }
    }

    if (showOfferDialog) {
        OfferEditorDialog(
            initial = editingOffer,
            noticeMessage = editorNotice,
            busy = busyAction,
            onDismiss = {
                showOfferDialog = false
                editorNotice = null
            },
            onSubmit = { updated, existingId, bannerUri ->
                onSaveOffer(updated, existingId, bannerUri) {
                    showOfferDialog = false
                    editorNotice = null
                }
            }
        )
    }

    pendingDeleteOffer?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteOffer = null },
            title = { Text(strings.deleteOffer) },
            text = { Text("Delete \"${target.titleEn}\"?") },
            confirmButton = {
                Button(onClick = {
                    onDeleteOffer(target.id)
                    pendingDeleteOffer = null
                }) { Text(strings.deleteOffer) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteOffer = null }) { Text(strings.cancel) }
            }
        )
    }

    if (showAddFeedDialog) {
        AddFeedDialog(
            busy = busyAction,
            onDismiss = { showAddFeedDialog = false },
            onAdd = { name, url, format, cat ->
                onAddFeedSource(name, url, format, cat) {
                    showAddFeedDialog = false
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            when (selectedTab) {
                0 -> FloatingActionButton(
                    onClick = {
                        editingOffer = null
                        showOfferDialog = true
                    },
                    containerColor = BrandYellow,
                    contentColor = BrandBlueDeep,
                    modifier = Modifier.testTag("admin_add_offer_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.addOffer)
                }
                2 -> FloatingActionButton(
                    onClick = { showAddFeedDialog = true },
                    containerColor = BrandYellow,
                    contentColor = BrandBlueDeep,
                    modifier = Modifier.testTag("admin_add_feed_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Feed")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            strings.adminDashboardTitle,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (busyAction) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp).padding(end = 4.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    // KPI strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminStatTile("Active", offers.count { it.active && !it.expired() && it.approvalStatus == ApprovalStatus.APPROVED.key }.toString(), Modifier.weight(1f))
                        AdminStatTile("Unverified", offers.count { it.sourceStatus == SourceStatus.FEED.key }.toString(), Modifier.weight(1f))
                        AdminStatTile("Expired", expiredCount.toString(), Modifier.weight(1f))
                        AdminStatTile("Dupes", duplicateCount.toString(), Modifier.weight(1f))
                    }

                    TabRow(selectedTabIndex = selectedTab) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Offers", maxLines = 1) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Alerts", maxLines = 1) }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("Feeds", maxLines = 1) }
                        )
                        Tab(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            text = { Text("Social", maxLines = 1) }
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onSyncAllLive,
                                    enabled = !busyAction && !syncingLiveOffers,
                                    modifier = Modifier.weight(1.3f).testTag("sync_all_live_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (syncingLiveOffers) "Syncing..." else "Sync All Live", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onCleanupExpired,
                                    enabled = !busyAction && expiredCount > 0,
                                    modifier = Modifier.weight(1f).testTag("admin_clean_expired_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${strings.cleanExpired} ($expiredCount)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = offerFilterMode == 0,
                                    onClick = { offerFilterMode = 0 },
                                    label = { Text("All (${offers.size})") }
                                )
                                FilterChip(
                                    selected = offerFilterMode == 1,
                                    onClick = { offerFilterMode = 1 },
                                    label = {
                                        Text(
                                            "Review (${offers.count { it.approvalStatus == ApprovalStatus.PENDING.key || it.sourceStatus == SourceStatus.FEED.key }})"
                                        )
                                    }
                                )
                                FilterChip(
                                    selected = offerFilterMode == 2,
                                    onClick = { offerFilterMode = 2 },
                                    label = { Text("Expired ($expiredCount)") }
                                )
                            }
                        }
                        if (!lastSyncError.isNullOrBlank()) {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = lastSyncError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                        if (filteredAdminOffers.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Filled.RssFeed,
                                    title = strings.noLiveOffersYetTitle,
                                    subtitle = "Tap \"Sync All Live\" to pull real offers from connected websites, or tap + to add a verified local offer."
                                )
                            }
                        } else {
                            items(filteredAdminOffers, key = { it.id }) { offer ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    SourceStatusChip(offer.sourceStatusEnum())
                                                    Text(
                                                        text = offer.discountLabel,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                Text(
                                                    offer.titleEn,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    "${offer.merchant} • ${offer.city} • ${if (offer.expiresAtMillis > 0L) "Exp ${formatExpiryDate(offer.expiresAtMillis)}" else "No expiry"}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                            IconButton(onClick = {
                                                editingOffer = offer
                                                showOfferDialog = true
                                            }) {
                                                Icon(Icons.Filled.Edit, contentDescription = strings.editOffer)
                                            }
                                            IconButton(onClick = { pendingDeleteOffer = offer }) {
                                                Icon(Icons.Filled.Delete, contentDescription = strings.deleteOffer, tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        if (offer.sourceStatus != SourceStatus.VERIFIED.key || offer.approvalStatus != ApprovalStatus.APPROVED.key) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = { onApproveOffer(offer.id) },
                                                    enabled = !busyAction,
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(strings.approveVerify, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                OutlinedButton(
                                                    onClick = { onRejectOffer(offer.id) },
                                                    enabled = !busyAction,
                                                    modifier = Modifier.weight(0.7f),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(strings.rejectOffer, maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> BroadcastAlertTab(busy = busyAction, onBroadcast = onBroadcastNotification)
                2 -> FeedSourcesTab(
                    feeds = feedSources,
                    busy = busyAction || syncingLiveOffers,
                    onSyncAll = onSyncAllLive,
                    onSync = onSyncFeedSource,
                    onDelete = onDeleteFeedSource
                )
                3 -> SocialCollectorTab(
                    extracting = extractingUrl,
                    busy = busyAction,
                    initialToken = metaGraphToken,
                    initialPageIds = socialPageIds,
                    statusMessage = socialSyncStatus,
                    onExtractUrl = { url ->
                        onExtractUrl(url) { result ->
                            editingOffer = result.draftOffer
                            editorNotice = result.statusMessage
                            showOfferDialog = true
                        }
                    },
                    onSaveSocialConfig = onSaveSocialConfig,
                    onSyncSocialPages = onSyncSocialPages
                )
            }
        }
    }
}

@Composable
private fun AdminStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BroadcastAlertTab(
    busy: Boolean,
    onBroadcast: (String, String, String, String, SourceStatus, () -> Unit) -> Unit
) {
    var titleEn by remember { mutableStateOf("") }
    var titleBn by remember { mutableStateOf("") }
    var bodyEn by remember { mutableStateOf("") }
    var bodyBn by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(SourceStatus.VERIFIED) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Broadcast Deal Alert", style = MaterialTheme.typography.titleLarge)
        Text(
            "Saves to the in-app deal alerts feed and triggers a local notification if enabled.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)*") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("Title (বাংলা)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("Message (English)*") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bodyBn, onValueChange = { bodyBn = it }, label = { Text("Message (বাংলা)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(SourceStatus.VERIFIED, SourceStatus.FEED).forEach { s ->
                FilterChip(
                    selected = status == s,
                    onClick = { status = s },
                    label = { Text(s.key) }
                )
            }
        }
        Button(
            onClick = {
                onBroadcast(titleEn, titleBn, bodyEn, bodyBn, status) {
                    titleEn = ""; titleBn = ""; bodyEn = ""; bodyBn = ""
                }
            },
            enabled = !busy && titleEn.trim().length >= 2 && bodyEn.trim().isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("broadcast_alert_button")
        ) {
            Icon(Icons.Filled.Campaign, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Send Alert")
        }
    }
}

@Composable
private fun FeedSourcesTab(
    feeds: List<FeedSource>,
    busy: Boolean,
    onSyncAll: () -> Unit,
    onSync: (FeedSource) -> Unit,
    onDelete: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Built-in live feeds fetch real global deals from Slickdeals, CheapShark & GamerPower. Tap + to add any permitted local/city HTTPS RSS or JSON website feed. Fake/demo offers are never shown.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = onSyncAll,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.syncAllLiveFeeds)
                    }
                }
            }
        }
        if (feeds.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.RssFeed,
                    title = "No feed sources configured",
                    subtitle = "Tap + to add an official HTTPS JSON or RSS offers endpoint."
                )
            }
        } else {
            items(feeds, key = { it.id }) { src ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(src.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    src.url,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDelete(src.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete feed", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${src.format} • Last count: ${src.lastCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { onSync(src) },
                                enabled = !busy
                            ) {
                                Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sync Now")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddFeedDialog(
    busy: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://") }
    var format by remember { mutableStateOf("RSS") }
    var category by remember { mutableStateOf(OfferCategory.ONLINE.key) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Official Feed Source") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Source Name") }, singleLine = true)
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("HTTPS Feed URL") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("RSS", "JSON").forEach { fmt ->
                        FilterChip(selected = format == fmt, onClick = { format = fmt }, label = { Text(fmt) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(OfferCategory.entries) { cat ->
                        FilterChip(selected = category == cat.key, onClick = { category = cat.key }, label = { Text(cat.labelEn) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, url, format, category) },
                enabled = !busy && name.trim().length >= 2 && url.startsWith("https://")
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SocialCollectorTab(
    extracting: Boolean,
    busy: Boolean,
    initialToken: String,
    initialPageIds: String,
    statusMessage: String?,
    onExtractUrl: (String) -> Unit,
    onSaveSocialConfig: (String, String) -> Unit,
    onSyncSocialPages: () -> Unit
) {
    val strings = LocalAppStrings.current
    var postUrl by remember { mutableStateOf("") }
    var token by remember(initialToken) { mutableStateOf(initialToken) }
    var pageIds by remember(initialPageIds) { mutableStateOf(initialPageIds) }
    val connected = initialToken.isNotBlank() && initialPageIds.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.socialCollectorTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Paste an official Facebook post URL, Instagram promotional post URL, or brand website campaign link. We extract accessible public metadata without bypassing login restrictions or CAPTCHA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = postUrl,
                    onValueChange = { postUrl = it },
                    label = { Text("https:// Facebook / Instagram / Website URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_social_url_input")
                )
                Button(
                    onClick = { onExtractUrl(postUrl) },
                    enabled = !extracting && postUrl.trim().startsWith("https://"),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_extract_url_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (extracting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Extracting...")
                    } else {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Extract & Review Deal")
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Meta Graph API (Optional Official Sync)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(
                    color = if (connected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (connected) "Authorized token configured locally. Posts enter Review queue as UNVERIFIED."
                        else "Not connected — automatic Facebook/Instagram monitoring is OFF. Use official Page tokens or manual URL submission above.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                if (!statusMessage.isNullOrBlank()) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text("Read-Only Page Access Token") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pageIds,
                    onValueChange = { pageIds = it },
                    label = { Text("Page IDs (comma-separated)") },
                    placeholder = { Text("e.g. bfcbangladesh, pizzaburgbd") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSaveSocialConfig(token, pageIds) },
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Settings")
                    }
                    Button(
                        onClick = onSyncSocialPages,
                        enabled = !busy && connected,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sync Pages")
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferEditorDialog(
    initial: Offer?,
    noticeMessage: String? = null,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Offer, String?, Uri?) -> Unit
) {
    val context = LocalContext.current
    var titleEn by remember { mutableStateOf(initial?.titleEn.orEmpty()) }
    var titleBn by remember { mutableStateOf(initial?.titleBn.orEmpty()) }
    var merchant by remember { mutableStateOf(initial?.merchant.orEmpty()) }
    var discountLabel by remember { mutableStateOf(initial?.discountLabel.orEmpty()) }
    var discountPercent by remember { mutableStateOf(initial?.discountPercent?.toString() ?: "20") }
    var descriptionEn by remember { mutableStateOf(initial?.descriptionEn.orEmpty()) }
    var bankName by remember { mutableStateOf(initial?.bankName.orEmpty()) }
    var eligibilityEn by remember { mutableStateOf(initial?.eligibilityEn.orEmpty()) }
    var city by remember { mutableStateOf(initial?.city ?: "Nationwide") }
    var area by remember { mutableStateOf(initial?.area.orEmpty()) }
    var branches by remember { mutableStateOf(initial?.branches.orEmpty()) }
    var termsEn by remember { mutableStateOf(initial?.termsEn.orEmpty()) }
    var promoCode by remember { mutableStateOf(initial?.promoCode.orEmpty()) }
    var sourceName by remember { mutableStateOf(initial?.sourceName ?: "Offer World Admin") }
    var sourceUrl by remember { mutableStateOf(initial?.sourceUrl.orEmpty()) }
    var sourcePlatform by remember {
        mutableStateOf(
            SourcePlatform.fromRaw(initial?.sourcePlatform.orEmpty().ifBlank {
                SourcePlatform.fromUrl(initial?.sourceUrl.orEmpty()).key
            })
        )
    }
    var category by remember { mutableStateOf(OfferCategory.fromRaw(initial?.category)) }
    var dealType by remember { mutableStateOf(DealType.fromRaw(initial?.dealType)) }
    var sourceStatus by remember {
        mutableStateOf(
            SourceStatus.fromRaw(initial?.sourceStatus).let {
                if (it == SourceStatus.DEMO) SourceStatus.VERIFIED else it
            }
        )
    }
    var bannerKey by remember { mutableStateOf(initial?.bannerKey ?: "shopping") }
    var startDateMillis by remember {
        mutableLongStateOf(initial?.startDateMillis ?: System.currentTimeMillis())
    }
    var expiresAtMillis by remember {
        mutableLongStateOf(
            initial?.expiresAtMillis?.takeIf { it > 0L }
                ?: (System.currentTimeMillis() + 14L * 86_400_000L)
        )
    }
    var featured by remember { mutableStateOf(initial?.featured ?: true) }
    var trending by remember { mutableStateOf(initial?.trending ?: true) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var pickedBannerUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedBannerUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Offer" else "Edit Offer") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!noticeMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = noticeMessage,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)*") }, singleLine = true)
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("Title (বাংলা)") }, singleLine = true)
                OutlinedTextField(value = merchant, onValueChange = { merchant = it }, label = { Text("Merchant*") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountLabel,
                        onValueChange = { discountLabel = it },
                        label = { Text("Badge*") },
                        placeholder = { Text("50% OFF") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = discountPercent,
                        onValueChange = { discountPercent = it.filter(Char::isDigit).take(3) },
                        label = { Text("%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                Text("Source Platform", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SourcePlatform.entries) { p ->
                        FilterChip(selected = sourcePlatform == p, onClick = { sourcePlatform = p }, label = { Text(p.labelEn) })
                    }
                }
                Text("Category", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(OfferCategory.entries) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.labelEn) })
                    }
                }
                Text("Deal Type", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DealType.entries) { d ->
                        FilterChip(selected = dealType == d, onClick = { dealType = d }, label = { Text(d.labelEn) })
                    }
                }
                Text("Verification Label", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(SourceStatus.VERIFIED, SourceStatus.FEED).forEach { s ->
                        FilterChip(selected = sourceStatus == s, onClick = { sourceStatus = s }, label = { Text(s.key) })
                    }
                }
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City*") }, singleLine = true)
                OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area / Branch") }, singleLine = true)
                OutlinedTextField(value = branches, onValueChange = { branches = it }, label = { Text("Applicable Branches (e.g. Dhanmondi, Banani)") }, singleLine = true)
                OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text("Bank / Card Name") }, singleLine = true)
                OutlinedTextField(value = eligibilityEn, onValueChange = { eligibilityEn = it }, label = { Text("Eligibility (e.g. All Visa Cards, Students)") }, singleLine = true)
                OutlinedTextField(value = promoCode, onValueChange = { promoCode = it }, label = { Text("Promo Code") }, singleLine = true)
                OutlinedTextField(value = descriptionEn, onValueChange = { descriptionEn = it }, label = { Text("Description") }, minLines = 2)
                OutlinedTextField(value = termsEn, onValueChange = { termsEn = it }, label = { Text("Terms & Conditions") }, minLines = 2)
                OutlinedTextField(value = sourceName, onValueChange = { sourceName = it }, label = { Text("Source Name") }, singleLine = true)
                OutlinedTextField(value = sourceUrl, onValueChange = { sourceUrl = it }, label = { Text("Official / Post HTTPS Link") }, singleLine = true)

                // Start Date Picker
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = startDateMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = Calendar.getInstance().apply { set(y, m, d, 0, 0, 0) }
                                startDateMillis = picked.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Start: ${formatExpiryDate(startDateMillis)}")
                }

                // Expiry Date Picker
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = expiresAtMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = Calendar.getInstance().apply {
                                    set(y, m, d, 23, 59, 0)
                                }
                                expiresAtMillis = picked.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Expiry: ${formatExpiryDate(expiresAtMillis)}")
                }

                // Zero-permission Photo Picker banner upload
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (pickedBannerUri != null) "Banner selected ✓" else "Upload Banner Image")
                }

                Text("Or Preset Artwork", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("dining", "banking", "shopping", "travel").forEach { key ->
                        FilterChip(selected = bannerKey == key, onClick = { bannerKey = key }, label = { Text(key) })
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text("Featured")
                    Checkbox(checked = trending, onCheckedChange = { trending = it })
                    Text("Trending")
                    Checkbox(checked = active, onCheckedChange = { active = it })
                    Text("Active")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val offer = Offer(
                        id = initial?.id.orEmpty(),
                        titleEn = titleEn,
                        titleBn = titleBn,
                        merchant = merchant,
                        descriptionEn = descriptionEn,
                        discountLabel = discountLabel,
                        discountPercent = discountPercent.toLongOrNull() ?: 0L,
                        category = category.key,
                        dealType = dealType.key,
                        bankName = bankName,
                        city = city,
                        area = area,
                        branches = branches,
                        eligibilityEn = eligibilityEn,
                        termsEn = termsEn,
                        promoCode = promoCode,
                        sourceName = sourceName,
                        sourceUrl = sourceUrl,
                        sourcePlatform = sourcePlatform.key,
                        sourceStatus = sourceStatus.key,
                        approvalStatus = ApprovalStatus.APPROVED.key,
                        bannerKey = bannerKey,
                        imageUrl = initial?.imageUrl.orEmpty(),
                        startDateMillis = startDateMillis,
                        expiresAtMillis = expiresAtMillis,
                        featured = featured,
                        trending = trending,
                        active = active
                    )
                    onSubmit(offer, initial?.id?.takeIf { it.isNotBlank() && !it.startsWith("fb_") }, pickedBannerUri)
                },
                enabled = !busy && titleEn.trim().length >= 2 && merchant.isNotBlank() && discountLabel.isNotBlank()
            ) {
                Text(if (busy) "Saving..." else "Save Offer")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
