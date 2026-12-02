package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DigitalProductEntity
import com.example.data.local.MarketingAssetEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.CreditCosts
import com.example.data.model.MarketingSpecialist
import com.example.ui.theme.CreditAuthorizationDialog
import com.example.ui.theme.EmptyStudioCard
import com.example.ui.theme.SampleAiNoticeBanner
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.viewmodel.GrowthViewModel

@Composable
fun MarketingDepartmentScreen(
    user: UserAccountEntity,
    isLiveAiConnected: Boolean,
    products: List<DigitalProductEntity>,
    assets: List<MarketingAssetEntity>,
    preselectedProductId: String?,
    isBusy: Boolean,
    viewModel: GrowthViewModel,
    onGoToGenerator: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var selectedSpecialist by remember { mutableStateOf(MarketingSpecialist.SOCIAL_MEDIA_MANAGER) }
    var selectedProductId by remember(products, preselectedProductId) {
        mutableStateOf(preselectedProductId ?: products.firstOrNull()?.id)
    }
    val selectedProduct = products.firstOrNull { it.id == selectedProductId } ?: products.firstOrNull()
    var showCreditDialog by remember { mutableStateOf(false) }

    if (showCreditDialog && selectedProduct != null) {
        CreditAuthorizationDialog(
            actionTitle = "Run ${selectedSpecialist.title} for \"${selectedProduct.title}\"",
            creditCost = CreditCosts.GENERATE_MARKETING_PACK,
            currentBalance = user.creditsRemaining,
            onConfirm = {
                showCreditDialog = false
                viewModel.generateMarketingPack(user.id, selectedSpecialist, selectedProduct)
            },
            onDismiss = { showCreditDialog = false }
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeaderRow(
                    title = "AI Marketing & Sales Department",
                    subtitle = "10 specialized AI marketing agents synced with your catalog & analytics"
                )
            }

            item { SampleAiNoticeBanner(isLiveAiConnected = isLiveAiConnected) }

            if (selectedProduct == null) {
                item {
                    EmptyStudioCard(
                        icon = Icons.Rounded.Campaign,
                        title = "Create a Product First",
                        description = "Your 10 AI Marketing Specialists craft campaigns tailored directly to a product in your library.",
                        actionLabel = "Open Product Generator",
                        onAction = onGoToGenerator
                    )
                }
            } else {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("1. Choose Product to Promote", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                products.forEach { p ->
                                    FilterChip(
                                        selected = p.id == selectedProduct.id,
                                        onClick = { selectedProductId = p.id },
                                        label = {
                                            Text(
                                                p.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(max = 170.dp)
                                            )
                                        }
                                    )
                                }
                            }

                            Text("2. Select Specialist Agent (10 Experts)", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MarketingSpecialist.entries.forEach { spec ->
                                    FilterChip(
                                        selected = selectedSpecialist == spec,
                                        onClick = { selectedSpecialist = spec },
                                        label = { Text(spec.title.removePrefix("AI ")) }
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(selectedSpecialist.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    Text("${selectedSpecialist.channel} • ${selectedSpecialist.focus}", style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            if (isBusy) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("Generating campaign assets...", style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            Button(
                                onClick = { showCreditDialog = true },
                                enabled = !isBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("generate_marketing_pack_button")
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Generate Campaign (${CreditCosts.GENERATE_MARKETING_PACK} Credits)")
                            }
                        }
                    }
                }
            }

            if (assets.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = "Campaign Assets & Promo Calendar (${assets.size})",
                        subtitle = "Tap copy to paste directly into your social, email, or ad manager"
                    )
                }
                items(assets, key = { it.id }) { asset ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(asset.specialist, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text("${asset.productTitle} • ${asset.scheduledDateLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row {
                                    IconButton(onClick = {
                                        clipboard.setText(AnnotatedString("${asset.headline}\n\n${asset.bodyContent}\n\n${asset.hashtags}"))
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy marketing copy")
                                    }
                                    IconButton(onClick = { viewModel.deleteAsset(asset.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete campaign", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            Text(asset.headline, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(asset.bodyContent, style = MaterialTheme.typography.bodySmall)
                            if (asset.hashtags.isNotBlank()) {
                                Text(asset.hashtags, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
