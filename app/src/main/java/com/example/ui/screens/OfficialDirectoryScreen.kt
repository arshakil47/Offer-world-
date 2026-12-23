package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Offer
import com.example.model.OfficialBangladeshDirectory
import com.example.model.OfficialSite
import com.example.model.SourcePlatform
import com.example.model.SourceSector
import com.example.ui.components.SourcePlatformChip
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
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenContainer
import com.example.util.LocalAppStrings

fun sectorVisual(sector: SourceSector): Pair<ImageVector, Color> = when (sector) {
    SourceSector.BANK -> Icons.Filled.AccountBalance to CatBanking
    SourceSector.HOSPITAL -> Icons.Filled.LocalHospital to CatHealthcare
    SourceSector.RESTAURANT -> Icons.Filled.Restaurant to CatRestaurant
    SourceSector.SUPERMARKET -> Icons.Filled.Storefront to CatGrocery
    SourceSector.FASHION_ELECTRONICS -> Icons.Filled.Checkroom to CatFashion
    SourceSector.AVIATION -> Icons.Filled.FlightTakeoff to CatTravel
    SourceSector.HOTEL_RESORT -> Icons.Filled.Hotel to CatCashback
    SourceSector.PARK -> Icons.Filled.Attractions to CatShopping
    SourceSector.CINEMA -> Icons.Filled.Movie to CatEntertainment
    SourceSector.TRAVEL -> Icons.Filled.TravelExplore to CatTravel
    SourceSector.ECOMMERCE -> Icons.Filled.ShoppingCart to CatOnline
    SourceSector.TELECOM -> Icons.Filled.SignalCellularAlt to CatTelecom
    SourceSector.BAKERY -> Icons.Filled.BakeryDining to CatBakery
    SourceSector.FURNITURE -> Icons.Filled.Weekend to CatFurniture
    SourceSector.BEAUTY -> Icons.Filled.AutoAwesome to CatBeauty
    SourceSector.PHARMACY -> Icons.Filled.Medication to CatPharmacy
    SourceSector.BOOKS -> Icons.Filled.MenuBook to CatBooks
    SourceSector.LIFESTYLE -> Icons.Filled.Style to CatLifestyle
    SourceSector.SPORTS -> Icons.Filled.SportsSoccer to CatSports
    SourceSector.HOME_KITCHEN -> Icons.Filled.Kitchen to CatHomeKitchen
}

@Composable
fun OfficialDirectoryScreen(
    initialSector: SourceSector?,
    displayOffers: List<Offer>,
    siteStatuses: Map<String, String>,
    scanning: Boolean,
    onBack: () -> Unit,
    onScanAll: () -> Unit,
    onViewSiteOffers: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var selectedSector by remember(initialSector) { mutableStateOf(initialSector) }
    var selectedPlatform by remember { mutableStateOf<SourcePlatform?>(null) }
    var search by remember { mutableStateOf("") }

    val filteredSites = remember(selectedSector, selectedPlatform, search) {
        val q = search.trim()
        OfficialBangladeshDirectory.allSites.filter { site ->
            if (selectedSector != null && site.sector != selectedSector) return@filter false
            if (selectedPlatform != null) {
                val matches = when (selectedPlatform) {
                    SourcePlatform.FACEBOOK -> site.sourcePlatform == SourcePlatform.FACEBOOK || site.facebookUrl.isNotBlank()
                    SourcePlatform.INSTAGRAM -> site.sourcePlatform == SourcePlatform.INSTAGRAM || site.instagramUrl.isNotBlank()
                    else -> site.sourcePlatform == selectedPlatform
                }
                if (!matches) return@filter false
            }
            if (q.isNotEmpty()) {
                site.name.contains(q, true) ||
                    site.city.contains(q, true) ||
                    site.domain.contains(q, true) ||
                    site.branchesSummary.contains(q, true) ||
                    site.noteEn.contains(q, true) ||
                    site.noteBn.contains(q, true)
            } else true
        }
    }

    val offerCountByMerchant = remember(displayOffers) {
        displayOffers.filter { it.active }.groupingBy { it.sourceName }.eachCount()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("bd_dir_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.bdSourcesTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.bdSourcesSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onScanAll,
                        enabled = !scanning,
                        modifier = Modifier.testTag("bd_dir_scan_button")
                    ) {
                        if (scanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.Sync, contentDescription = strings.scanAllBdSites)
                        }
                    }
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = {
                        Text(
                            if (strings.isBn) "ব্যাংক, এয়ারলাইনস, হোটেল, রিসোর্ট বা পার্ক খুঁজুন..."
                            else "Search banks, airlines, hotels, resorts, parks..."
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { search = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSector == null,
                            onClick = { selectedSector = null },
                            label = {
                                Text(
                                    "${if (strings.isBn) "সব" else "All"} (${OfficialBangladeshDirectory.allSites.size})"
                                )
                            }
                        )
                    }
                    items(SourceSector.entries) { sector ->
                        val count = OfficialBangladeshDirectory.countBySector(sector)
                        FilterChip(
                            selected = selectedSector == sector,
                            onClick = {
                                selectedSector = if (selectedSector == sector) null else sector
                            },
                            label = {
                                Text("${if (strings.isBn) sector.labelBn else sector.labelEn} ($count)")
                            }
                        )
                    }
                }

                val directoryPlatforms = remember {
                    listOf(
                        SourcePlatform.WEBSITE,
                        SourcePlatform.FACEBOOK,
                        SourcePlatform.INSTAGRAM,
                        SourcePlatform.FOOD_DELIVERY,
                        SourcePlatform.MFS_BANK
                    )
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedPlatform == null,
                            onClick = { selectedPlatform = null },
                            label = {
                                Text(if (strings.isBn) "সব প্ল্যাটফর্ম" else "All Platforms")
                            },
                            modifier = Modifier.testTag("bd_dir_platform_all")
                        )
                    }
                    items(directoryPlatforms) { platform ->
                        FilterChip(
                            selected = selectedPlatform == platform,
                            onClick = {
                                selectedPlatform = if (selectedPlatform == platform) null else platform
                            },
                            label = {
                                Text(if (strings.isBn) platform.labelBn else platform.labelEn)
                            },
                            modifier = Modifier.testTag("bd_dir_platform_${platform.key.lowercase()}")
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = if (strings.isBn) {
                            "লগইন-সুরক্ষিত ফেসবুক বা ইনস্টাগ্রাম পেজ কখনোই অনুমতি ছাড়া স্ক্র্যাপ করা হয় না। অ্যাডমিন → Social ট্যাবে অফিসিয়াল Meta Graph API টোকেন যুক্ত করলে অথবা পোস্টের URL জমা দিলে কেবল তখনই অফার সংগ্রহ হয়।"
                        } else {
                            "Login-gated Facebook and Instagram pages are never scraped without permission. They link directly here and are only auto-collected if you connect an authorized Meta Graph API token or submit a post URL in Admin → Social."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            item {
                Button(
                    onClick = onScanAll,
                    enabled = !scanning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bd_dir_scan_all_cta"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (scanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(if (scanning) strings.syncingLiveOffers else "${strings.scanAllBdSites} (${OfficialBangladeshDirectory.allSites.size})")
                }
            }

            items(filteredSites, key = { it.id }) { site ->
                OfficialSiteCard(
                    site = site,
                    extractedCount = offerCountByMerchant[site.name] ?: 0,
                    scanStatus = siteStatuses[site.id],
                    onViewOffers = { onViewSiteOffers(site.name) },
                    onOpenWebsite = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site.offersUrl)))
                        } catch (_: Exception) {
                            Toast.makeText(context, "Unable to open website", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun OfficialSiteCard(
    site: OfficialSite,
    extractedCount: Int,
    scanStatus: String?,
    onViewOffers: () -> Unit,
    onOpenWebsite: () -> Unit
) {
    val strings = LocalAppStrings.current
    val (icon, color) = sectorVisual(site.sector)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(color.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = site.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${site.city} • ${site.domain}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = if (strings.isBn && site.noteBn.isNotBlank()) site.noteBn else site.noteEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (site.branchesSummary.isNotBlank()) {
                Text(
                    text = "${strings.branchesLabel}: ${site.branchesSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SourcePlatformChip(site.sourcePlatform)
                if (extractedCount > 0) {
                    Surface(color = VerifiedGreenContainer, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = if (strings.isBn) "$extractedCount টি লাইভ অফার পাওয়া গেছে" else "$extractedCount live offer(s) synced",
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else if (!scanStatus.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = scanStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (extractedCount > 0) {
                    OutlinedButton(
                        onClick = onViewOffers,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (strings.isBn) "অফার দেখুন" else "View Offers")
                    }
                }
                Button(
                    onClick = onOpenWebsite,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("open_official_site_${site.id}"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.officialSiteShort, maxLines = 1)
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = strings.goToOfficialWebsite,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (site.facebookUrl.isNotBlank() || site.instagramUrl.isNotBlank()) {
                val ctx = LocalContext.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (site.facebookUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                try {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site.facebookUrl)))
                                } catch (_: Exception) {
                                    Toast.makeText(ctx, "Unable to open Facebook page", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Facebook", maxLines = 1)
                        }
                    }
                    if (site.instagramUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                try {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site.instagramUrl)))
                                } catch (_: Exception) {
                                    Toast.makeText(ctx, "Unable to open Instagram page", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Instagram", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
