package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DigitalProductEntity
import com.example.data.local.DiscountCodeEntity
import com.example.data.local.OrderEntity
import com.example.data.local.StorefrontEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.MarketplaceCredentials
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.EmptyStudioCard
import com.example.ui.theme.HotPink
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.viewmodel.CommerceViewModel
import java.util.Locale

@Composable
fun StorefrontScreen(
    user: UserAccountEntity,
    storefronts: List<StorefrontEntity>,
    products: List<DigitalProductEntity>,
    discounts: List<DiscountCodeEntity>,
    orders: List<OrderEntity>,
    credentials: MarketplaceCredentials,
    pendingStripeUrl: String?,
    viewModel: CommerceViewModel,
    onGoToGenerator: () -> Unit
) {
    val context = LocalContext.current
    val activeStore = storefronts.firstOrNull()
    var checkoutProduct by remember { mutableStateOf<DigitalProductEntity?>(null) }
    var showNewDiscountDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pendingStripeUrl) {
        if (!pendingStripeUrl.isNullOrBlank()) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pendingStripeUrl)))
            }
            viewModel.clearStripeUrl()
        }
    }

    if (checkoutProduct != null) {
        CheckoutDialog(
            product = checkoutProduct!!,
            stripeConfigured = credentials.stripeSecretKey.isNotBlank(),
            onCompleteCheckout = { name, email, code, useStripe ->
                viewModel.createOrder(user.id, checkoutProduct!!, name, email, code, useStripe)
                checkoutProduct = null
            },
            onDismiss = { checkoutProduct = null }
        )
    }

    if (showNewDiscountDialog) {
        var code by remember { mutableStateOf("") }
        var pct by remember { mutableStateOf("20") }
        AlertDialog(
            onDismissRequest = { showNewDiscountDialog = false },
            title = { Text("Create Promo Discount Code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (e.g. LAUNCH20)") })
                    OutlinedTextField(value = pct, onValueChange = { pct = it }, label = { Text("Percent Off (5-90%)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addDiscountCode(user.id, code, pct.toIntOrNull() ?: 15)
                    showNewDiscountDialog = false
                }) { Text("Create Code") }
            },
            dismissButton = {
                TextButton(onClick = { showNewDiscountDialog = false }) { Text("Cancel") }
            }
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
                    title = "Personal Digital Storefront",
                    subtitle = "Customize collections, discount codes, Stripe checkout & customer receipts"
                )
            }

            if (activeStore != null) {
                item(key = activeStore.id) {
                    StorefrontCustomizerCard(
                        storefront = activeStore,
                        stripeConfigured = credentials.stripeSecretKey.isNotBlank(),
                        onSave = { viewModel.saveStorefront(it) }
                    )
                }
            }

            // Discount Codes Section
            item {
                SectionHeaderRow(
                    title = "Discount Codes",
                    trailingContent = {
                        OutlinedButton(onClick = { showNewDiscountDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Code")
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    discounts.forEach { d ->
                        FilterChip(
                            selected = d.isActive,
                            onClick = { viewModel.toggleDiscount(d) },
                            leadingIcon = { Icon(Icons.Rounded.LocalOffer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("${d.code} (${d.percentOff}% off • ${d.redemptions} used)") }
                        )
                    }
                }
            }

            // Storefront Catalog & Checkout
            item {
                SectionHeaderRow(
                    title = "Storefront Catalog",
                    subtitle = "Toggle visibility, assign collections & test customer checkout"
                )
            }

            if (products.isEmpty()) {
                item {
                    EmptyStudioCard(
                        icon = Icons.Rounded.Storefront,
                        title = "Your Boutique Shelf Is Empty",
                        description = "Generate a digital product to list it in your personal storefront and start processing orders.",
                        actionLabel = "Create First Product",
                        onAction = onGoToGenerator
                    )
                }
            } else {
                items(products, key = { it.id }) { product ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${product.storefrontCollection} • $${String.format(Locale.US, "%.2f", product.priceUsd)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Switch(
                                    checked = product.isListedInStore,
                                    onCheckedChange = {
                                        viewModel.toggleProductListing(product, product.storefrontCollection, product.priceUsd)
                                    }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { checkoutProduct = product },
                                    modifier = Modifier.weight(1f).testTag("checkout_product_${product.id}")
                                ) {
                                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Customer Checkout")
                                }
                            }
                        }
                    }
                }
            }

            // Order Management & Customer Receipts
            if (orders.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = "Orders & Customer Library (${orders.size})",
                        subtitle = "Generate and share official PDF customer receipts"
                    )
                }
                items(orders, key = { it.id }) { order ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${order.receiptNumber} • ${order.productTitle}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${order.customerName} (${order.customerEmail}) • $${String.format(Locale.US, "%.2f", order.totalUsd)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "${order.paymentProcessor} • ${order.paymentStatus}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            OutlinedButton(
                                onClick = { viewModel.exportReceiptPdf(order) },
                                modifier = Modifier.testTag("export_receipt_${order.receiptNumber}")
                            ) {
                                Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Receipt")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StorefrontCustomizerCard(
    storefront: StorefrontEntity,
    stripeConfigured: Boolean,
    onSave: (StorefrontEntity) -> Unit
) {
    var name by remember(storefront.id, storefront.storeName) { mutableStateOf(storefront.storeName) }
    var headline by remember(storefront.id, storefront.welcomeHeadline) { mutableStateOf(storefront.welcomeHeadline) }
    var bio by remember(storefront.id, storefront.bio) { mutableStateOf(storefront.bio) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(DeepMagenta, HotPink)))
                    .padding(16.dp)
            ) {
                Column {
                    Text(name, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(headline, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFCE7F0))
                    Spacer(Modifier.height(6.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.2f)) {
                        Text(
                            text = if (stripeConfigured) "Stripe Checkout API Ready" else "Direct Order Mode (Add Stripe Key in Publishing -> API Keys)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Storefront Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Welcome Headline") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Store Bio") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = { onSave(storefront.copy(storeName = name, welcomeHeadline = headline, bio = bio)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Storefront Design")
            }
        }
    }
}

@Composable
private fun CheckoutDialog(
    product: DigitalProductEntity,
    stripeConfigured: Boolean,
    onCompleteCheckout: (name: String, email: String, code: String, useStripe: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }
    var discountCode by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Payment, contentDescription = null) },
        title = { Text("Storefront Checkout") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${product.title} — $${String.format(Locale.US, "%.2f", product.priceUsd)}", fontWeight = FontWeight.Bold)
                OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Customer Name") })
                OutlinedTextField(value = customerEmail, onValueChange = { customerEmail = it }, label = { Text("Customer Email") })
                OutlinedTextField(value = discountCode, onValueChange = { discountCode = it }, label = { Text("Discount Code (try WARRIOR15)") })
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (stripeConfigured) {
                    Button(
                        onClick = { onCompleteCheckout(customerName, customerEmail, discountCode, true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pay via Stripe Checkout")
                    }
                }
                OutlinedButton(
                    onClick = { onCompleteCheckout(customerName, customerEmail, discountCode, false) },
                    modifier = Modifier.fillMaxWidth().testTag("confirm_direct_order_button")
                ) {
                    Text("Record Order & Issue Receipt")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
