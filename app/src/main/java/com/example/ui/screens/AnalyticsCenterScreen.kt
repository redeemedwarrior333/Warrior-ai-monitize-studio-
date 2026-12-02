package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DigitalProductEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.MarketingAssetEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PublishingRecordEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.PublishStatus
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HotPink
import com.example.ui.theme.LuxuryMetricCard
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.viewmodel.CommerceViewModel
import java.util.Locale

@Composable
fun AnalyticsCenterScreen(
    user: UserAccountEntity,
    products: List<DigitalProductEntity>,
    orders: List<OrderEntity>,
    expenses: List<ExpenseEntity>,
    publishingRecords: List<PublishingRecordEntity>,
    marketingAssets: List<MarketingAssetEntity>,
    viewModel: CommerceViewModel,
    onLaunchMarketingForProduct: (String) -> Unit
) {
    val grossRevenue = orders.sumOf { it.totalUsd }
    val totalExpenses = expenses.sumOf { it.amountUsd }
    val netProfit = grossRevenue - totalExpenses
    val publishedCount = products.count { it.isListedInStore } +
        publishingRecords.count { it.status == PublishStatus.PUBLISHED_LIVE.name }
    val publishRate = if (products.isEmpty()) 0 else ((products.count { it.isListedInStore }.toFloat() / products.size) * 100).toInt()

    val revenueByProduct = remember(orders, products) {
        products.map { p ->
            val pOrders = orders.filter { it.productId == p.id }
            Triple(p, pOrders.size, pOrders.sumOf { it.totalUsd })
        }.sortedByDescending { it.third }
    }

    var showAddExpense by remember { mutableStateOf(false) }

    if (showAddExpense) {
        var expTitle by remember { mutableStateOf("") }
        var expCategory by remember { mutableStateOf("Ads & Promotion") }
        var expAmount by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddExpense = false },
            title = { Text("Log Business Expense") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = expTitle, onValueChange = { expTitle = it }, label = { Text("Expense Description") })
                    OutlinedTextField(value = expCategory, onValueChange = { expCategory = it }, label = { Text("Category") })
                    OutlinedTextField(value = expAmount, onValueChange = { expAmount = it }, label = { Text("Amount (USD)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addExpense(user.id, expTitle, expCategory, expAmount.toDoubleOrNull() ?: 0.0)
                    showAddExpense = false
                }) { Text("Save Expense") }
            },
            dismissButton = {
                TextButton(onClick = { showAddExpense = false }) { Text("Cancel") }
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
                    title = "AI Profit & Analytics Center",
                    subtitle = "Live ledger calculations from your orders, expenses & marketplace sync"
                )
            }

            // KPI Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LuxuryMetricCard(
                        title = "Gross Revenue",
                        value = "$${String.format(Locale.US, "%.2f", grossRevenue)}",
                        subtitle = "${orders.size} recorded sales",
                        icon = Icons.Rounded.Paid,
                        accentColor = EmeraldSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    LuxuryMetricCard(
                        title = "Net Profit Est.",
                        value = "$${String.format(Locale.US, "%.2f", netProfit)}",
                        subtitle = "Expenses: $${String.format(Locale.US, "%.2f", totalExpenses)}",
                        icon = Icons.Rounded.TrendingUp,
                        accentColor = if (netProfit >= 0) HotPink else CrimsonError,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LuxuryMetricCard(
                        title = "Catalog Status",
                        value = "${products.size} / $publishedCount",
                        subtitle = "$publishRate% storefront listed",
                        icon = Icons.Rounded.Analytics,
                        accentColor = ChampagneGold,
                        modifier = Modifier.weight(1f)
                    )
                    LuxuryMetricCard(
                        title = "Marketing Assets",
                        value = "${marketingAssets.size}",
                        subtitle = "Campaigns created",
                        icon = Icons.Rounded.Campaign,
                        accentColor = HotPink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Revenue vs Expenses Visual Chart (Compose Canvas)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Financial Breakdown", style = MaterialTheme.typography.titleMedium)
                        val maxVal = maxOf(grossRevenue, totalExpenses, 10.0).toFloat()
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val barWidth = size.width * 0.22f
                            val maxH = size.height - 24f

                            val revH = ((grossRevenue.toFloat() / maxVal) * maxH).coerceAtLeast(8f)
                            val expH = ((totalExpenses.toFloat() / maxVal) * maxH).coerceAtLeast(8f)
                            val profitH = ((netProfit.coerceAtLeast(0.0).toFloat() / maxVal) * maxH).coerceAtLeast(8f)

                            drawRect(
                                color = EmeraldSuccess,
                                topLeft = Offset(size.width * 0.10f, size.height - revH),
                                size = Size(barWidth, revH)
                            )
                            drawRect(
                                color = CrimsonError,
                                topLeft = Offset(size.width * 0.39f, size.height - expH),
                                size = Size(barWidth, expH)
                            )
                            drawRect(
                                color = HotPink,
                                topLeft = Offset(size.width * 0.68f, size.height - profitH),
                                size = Size(barWidth, profitH)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Text("Revenue", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                            Text("Expenses", style = MaterialTheme.typography.labelSmall, color = CrimsonError)
                            Text("Net Profit", style = MaterialTheme.typography.labelSmall, color = HotPink)
                        }
                    }
                }
            }

            // Realistic Business Insights + Seamless Marketing Integration
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Realistic Business Insights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val insight = when {
                            products.isEmpty() -> "You haven't created a digital product yet. Start with one high-demand checklist or planner in the Product Generator."
                            marketingAssets.isEmpty() -> "You have ${products.size} product(s) created, but 0 marketing campaigns. Generating social & email assets typically improves storefront discovery."
                            orders.isEmpty() -> "Your catalog is ready. Share your Personal Storefront link or export Listing Packages to drive your first verified orders."
                            else -> "Average order value is $${String.format(Locale.US, "%.2f", grossRevenue / orders.size)}. Focus promotion on your top-performing product below."
                        }
                        Text(insight, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Note: All metrics reflect actual recorded orders and expenses in your workspace. Digital product results vary with marketing consistency and audience fit; earnings are never guaranteed.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Product Performance & 1-Tap Marketing Deep-Link
            if (revenueByProduct.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = "Product Performance",
                        subtitle = "Top products with 1-tap Marketing Engine launch"
                    )
                }
                items(revenueByProduct, key = { it.first.id }) { (product, salesCount, rev) ->
                    val assetCount = marketingAssets.count { it.productId == product.id }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "$salesCount sales • $${String.format(Locale.US, "%.2f", rev)} revenue • $assetCount marketing assets",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { onLaunchMarketingForProduct(product.id) },
                                modifier = Modifier.testTag("promote_product_${product.id}")
                            ) {
                                Text("Promote")
                            }
                        }
                    }
                }
            }

            // Expense Ledger
            item {
                SectionHeaderRow(
                    title = "Business Expenses (${expenses.size})",
                    trailingContent = {
                        OutlinedButton(
                            onClick = { showAddExpense = true },
                            modifier = Modifier.testTag("add_expense_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Add Expense")
                        }
                    }
                )
            }

            items(expenses, key = { it.id }) { exp ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.title, style = MaterialTheme.typography.titleSmall)
                            Text("${exp.category} • $${String.format(Locale.US, "%.2f", exp.amountUsd)}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { viewModel.deleteExpense(exp.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete expense", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
