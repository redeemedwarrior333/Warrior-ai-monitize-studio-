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
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DigitalProductEntity
import com.example.data.local.PublishingRecordEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.MarketplaceCredentials
import com.example.data.model.MarketplacePlatform
import com.example.data.model.PublishStatus
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmptyStudioCard
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.viewmodel.CommerceViewModel
import java.util.Locale

@Composable
fun PublishingCenterScreen(
    user: UserAccountEntity,
    products: List<DigitalProductEntity>,
    records: List<PublishingRecordEntity>,
    credentials: MarketplaceCredentials,
    enabledMarketplaces: Set<String>,
    isBusy: Boolean,
    viewModel: CommerceViewModel,
    onGoToGenerator: () -> Unit
) {
    var selectedProductId by remember(products) { mutableStateOf(products.firstOrNull()?.id) }
    val selectedProduct = products.firstOrNull { it.id == selectedProductId } ?: products.firstOrNull()
    var showCredentialsDialog by remember { mutableStateOf(false) }

    if (showCredentialsDialog) {
        MarketplaceCredentialsDialog(
            initial = credentials,
            onSave = {
                viewModel.saveCredentials(it)
                showCredentialsDialog = false
            },
            onDismiss = { showCredentialsDialog = false }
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
                    title = "Marketplace Publishing Center",
                    subtitle = "Direct API publishing or ready-to-upload Listing Packages",
                    trailingContent = {
                        OutlinedButton(
                            onClick = { showCredentialsDialog = true },
                            modifier = Modifier.testTag("marketplace_credentials_button")
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("API Keys")
                        }
                    }
                )
            }

            if (isBusy) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Communicating with marketplace API...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (selectedProduct == null) {
                item {
                    EmptyStudioCard(
                        icon = Icons.Rounded.CloudUpload,
                        title = "No Product Selected",
                        description = "Create a digital product first to prepare its marketplace listing, pricing, and export bundle.",
                        actionLabel = "Create Product",
                        onAction = onGoToGenerator
                    )
                }
            } else {
                item {
                    Text("Select Product to Publish", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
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
                                        "${p.title} ($${String.format(Locale.US, "%.0f", p.priceUsd)})",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 200.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                val platforms = MarketplacePlatform.entries.filter { enabledMarketplaces.contains(it.name) }
                items(platforms, key = { it.name }) { platform ->
                    val isConfigured = when (platform) {
                        MarketplacePlatform.SHOPIFY -> credentials.shopifyDomain.isNotBlank() && credentials.shopifyToken.isNotBlank()
                        MarketplacePlatform.WOOCOMMERCE -> credentials.wooUrl.isNotBlank() && credentials.wooConsumerKey.isNotBlank()
                        MarketplacePlatform.GUMROAD -> credentials.gumroadToken.isNotBlank()
                        MarketplacePlatform.CUSTOM_WEBHOOK -> credentials.webhookUrl.isNotBlank()
                        MarketplacePlatform.PAYHIP, MarketplacePlatform.ETSY -> false
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(platform.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isConfigured) EmeraldSuccess.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = when {
                                            !platform.supportsDirectApi -> "Guided Package"
                                            isConfigured -> "Credentials Ready"
                                            else -> "Needs Credentials"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isConfigured) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = platform.requiredCredentialsHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (platform.supportsDirectApi) {
                                    Button(
                                        onClick = { viewModel.publishToMarketplace(user.id, platform, selectedProduct) },
                                        enabled = !isBusy,
                                        modifier = Modifier.weight(1f).testTag("publish_${platform.name.lowercase()}_button")
                                    ) {
                                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (isConfigured) "Push via API" else "Check & Push")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { viewModel.exportListingPackage(user.id, platform, selectedProduct) },
                                    modifier = Modifier.weight(1f).testTag("export_package_${platform.name.lowercase()}_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Listing Package")
                                }
                            }
                        }
                    }
                }
            }

            if (records.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = "Publishing History",
                        subtitle = "Honest real-time API responses and exported listing packages"
                    )
                }
                items(records, key = { it.id }) { rec ->
                    val statusColor = when (rec.status) {
                        PublishStatus.PUBLISHED_LIVE.name -> EmeraldSuccess
                        PublishStatus.EXPORTED_PACKAGE.name -> AmberWarning
                        else -> CrimsonError
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${rec.platform} • ${rec.productTitle}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text(rec.status, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold)
                            }
                            Text(rec.responseMessage, style = MaterialTheme.typography.bodySmall)
                            if (rec.externalUrl.isNotBlank()) {
                                Text("URL: ${rec.externalUrl}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketplaceCredentialsDialog(
    initial: MarketplaceCredentials,
    onSave: (MarketplaceCredentials) -> Unit,
    onDismiss: () -> Unit
) {
    var shopifyDomain by remember { mutableStateOf(initial.shopifyDomain) }
    var shopifyToken by remember { mutableStateOf(initial.shopifyToken) }
    var wooUrl by remember { mutableStateOf(initial.wooUrl) }
    var wooKey by remember { mutableStateOf(initial.wooConsumerKey) }
    var wooSecret by remember { mutableStateOf(initial.wooConsumerSecret) }
    var gumroadToken by remember { mutableStateOf(initial.gumroadToken) }
    var webhookUrl by remember { mutableStateOf(initial.webhookUrl) }
    var stripeKey by remember { mutableStateOf(initial.stripeSecretKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Authorized Marketplace & Stripe Keys") },
        text = {
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(value = shopifyDomain, onValueChange = { shopifyDomain = it }, label = { Text("Shopify Store Domain") }, singleLine = true)
                    OutlinedTextField(value = shopifyToken, onValueChange = { shopifyToken = it }, label = { Text("Shopify Admin Token") }, singleLine = true)
                    OutlinedTextField(value = wooUrl, onValueChange = { wooUrl = it }, label = { Text("WooCommerce Site URL") }, singleLine = true)
                    OutlinedTextField(value = wooKey, onValueChange = { wooKey = it }, label = { Text("WooCommerce Consumer Key") }, singleLine = true)
                    OutlinedTextField(value = wooSecret, onValueChange = { wooSecret = it }, label = { Text("WooCommerce Consumer Secret") }, singleLine = true)
                    OutlinedTextField(value = gumroadToken, onValueChange = { gumroadToken = it }, label = { Text("Gumroad Access Token") }, singleLine = true)
                    OutlinedTextField(value = webhookUrl, onValueChange = { webhookUrl = it }, label = { Text("Custom Store Webhook URL") }, singleLine = true)
                    OutlinedTextField(value = stripeKey, onValueChange = { stripeKey = it }, label = { Text("Stripe Secret Key (sk_test_... / sk_live_...)") }, singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    initial.copy(
                        shopifyDomain = shopifyDomain,
                        shopifyToken = shopifyToken,
                        wooUrl = wooUrl,
                        wooConsumerKey = wooKey,
                        wooConsumerSecret = wooSecret,
                        gumroadToken = gumroadToken,
                        webhookUrl = webhookUrl,
                        stripeSecretKey = stripeKey
                    )
                )
            }) { Text("Save Keys") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
