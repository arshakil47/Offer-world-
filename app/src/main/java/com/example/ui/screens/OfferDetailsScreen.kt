package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Offer
import com.example.model.SourceStatus
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OfferMediaImage
import com.example.ui.components.SourcePlatformChip
import com.example.ui.components.SourceStatusChip
import com.example.ui.components.daysLeftLabel
import com.example.ui.components.formatDeadlineSummary
import com.example.ui.components.formatExpiryDate
import com.example.ui.components.formatVerifiedOrFetched
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberContainer
import com.example.util.ImageHelper
import com.example.util.LocalAppStrings

@Composable
fun OfferDetailsScreen(
    offer: Offer?,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleSave: (Offer) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    if (offer == null) {
        Column(modifier = modifier.fillMaxSize()) {
            IconButton(onClick = onBack, modifier = Modifier.padding(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            EmptyStateView(
                icon = Icons.Filled.Schedule,
                title = strings.noOffersFound,
                subtitle = if (strings.isBn) "অফারটি হয়তো সরিয়ে ফেলা হয়েছে।" else "This offer may have expired or been removed.",
                actionLabel = if (strings.isBn) "ফিরে যান" else "Go Back",
                onAction = onBack
            )
        }
        return
    }

    val safeSourceLink = offer.sourceUrl.takeIf { ImageHelper.isSafeHttpsUrl(it) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero image header with overlay controls
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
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
                                    0f to Color.Black.copy(alpha = 0.45f),
                                    0.45f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.7f)
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = Color.White.copy(alpha = 0.92f), shape = CircleShape) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("details_back_button")) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = BrandBlueDeep
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = Color.White.copy(alpha = 0.92f), shape = CircleShape) {
                                IconButton(
                                    onClick = {
                                        val shareText = buildString {
                                            append("${offer.localizedTitle(strings.isBn)} — ${offer.discountLabel}\n")
                                            append("${offer.merchant} (${offer.city})\n")
                                            if (offer.promoCode.isNotBlank()) append("Code: ${offer.promoCode}\n")
                                            if (safeSourceLink != null) append("Source: $safeSourceLink\n")
                                            append("Shared via Offer World")
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, strings.shareOffer))
                                    },
                                    modifier = Modifier.testTag("details_share_button")
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = strings.shareOffer, tint = BrandBlueDeep)
                                }
                            }
                            Surface(color = Color.White.copy(alpha = 0.92f), shape = CircleShape) {
                                IconButton(
                                    onClick = { onToggleSave(offer) },
                                    modifier = Modifier.testTag("details_save_button")
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (isSaved) strings.savedOffer else strings.saveOffer,
                                        tint = if (isSaved) DangerRed else BrandBlueDeep
                                    )
                                }
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = BrandYellow, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = offer.discountLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandBlueDeep,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            SourceStatusChip(offer.sourceStatusEnum())
                            SourcePlatformChip(offer.sourcePlatformEnum())
                        }
                        Text(
                            text = offer.localizedTitle(strings.isBn),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (offer.sourceStatusEnum() == SourceStatus.FEED) {
                item {
                    Surface(
                        color = DemoAmberContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DemoAmber.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("details_unverified_banner")
                    ) {
                        Text(
                            text = strings.unverifiedNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = DemoAmber,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Highlighted Offer Deadline Card
            item {
                val (deadlineText, isUrgent) = formatDeadlineSummary(offer.expiresAtMillis, strings.isBn)
                val badgeBg = when {
                    isUrgent -> MaterialTheme.colorScheme.errorContainer
                    offer.expiresAtMillis > 0L -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val badgeFg = when {
                    isUrgent -> MaterialTheme.colorScheme.error
                    offer.expiresAtMillis > 0L -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("details_deadline_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = strings.validUntil,
                            tint = badgeFg,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.validUntil,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg.copy(alpha = 0.85f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = deadlineText,
                                style = MaterialTheme.typography.titleSmall,
                                color = badgeFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Description + Metadata Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = offer.merchant,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val desc = offer.localizedDescription(strings.isBn)
                        if (desc.isNotBlank()) {
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (offer.startDateMillis > 0L) {
                            DetailRow(
                                icon = Icons.Filled.CalendarToday,
                                label = strings.startDateLabel,
                                value = formatExpiryDate(offer.startDateMillis)
                            )
                        }
                        DetailRow(
                            icon = Icons.Filled.Schedule,
                            label = strings.validUntil,
                            value = if (offer.expiresAtMillis > 0L) {
                                "${formatExpiryDate(offer.expiresAtMillis)} (${daysLeftLabel(offer.expiresAtMillis, strings.isBn)})"
                            } else {
                                strings.checkOfficialSite
                            }
                        )
                        val eligibility = offer.localizedEligibility(strings.isBn)
                        if (eligibility.isNotBlank()) {
                            DetailRow(
                                icon = Icons.Filled.Badge,
                                label = strings.eligibilityLabel,
                                value = eligibility
                            )
                        }
                        DetailRow(
                            icon = Icons.Filled.LocationOn,
                            label = strings.locationLabel,
                            value = if (offer.area.isNotBlank()) "${offer.city}, ${offer.area}" else offer.city
                        )
                        if (offer.branches.isNotBlank()) {
                            DetailRow(
                                icon = Icons.Filled.LocationOn,
                                label = strings.branchesLabel,
                                value = offer.branches
                            )
                        }
                        if (offer.bankName.isNotBlank()) {
                            DetailRow(
                                icon = Icons.Filled.AccountBalance,
                                label = strings.partnerBankLabel,
                                value = offer.bankName
                            )
                        }
                        DetailRow(
                            icon = Icons.Filled.VerifiedUser,
                            label = "${strings.sourceLabel} • ${strings.sourcePlatformLabel}",
                            value = "${offer.sourceName} (${if (strings.isBn) offer.sourcePlatformEnum().labelBn else offer.sourcePlatformEnum().labelEn}) • ${formatVerifiedOrFetched(offer, strings.isBn)}"
                        )
                    }
                }
            }

            // Promo Code Card
            if (offer.promoCode.isNotBlank()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = strings.promoCodeTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = offer.promoCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Promo Code", offer.promoCode))
                                    onShowMessage(strings.codeCopied)
                                },
                                modifier = Modifier.testTag("copy_promo_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.copyCode)
                            }
                        }
                    }
                }
            }

            // Terms & Conditions
            val terms = offer.localizedTerms(strings.isBn)
            if (terms.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.termsTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = terms,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Bottom CTA Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onToggleSave(offer) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isSaved) DangerRed else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSaved) strings.savedOffer else strings.saveOffer)
                }
                if (safeSourceLink != null) {
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeSourceLink))
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                onShowMessage("Unable to open link")
                            }
                        },
                        modifier = Modifier.weight(1.3f).height(50.dp).testTag("open_source_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(strings.openSource)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp).size(18.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
