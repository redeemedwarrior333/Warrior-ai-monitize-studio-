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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.example.data.local.AiUsageLogEntity
import com.example.data.local.AnnouncementEntity
import com.example.data.local.DigitalProductEntity
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.OrderEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.MarketplacePlatform
import com.example.data.model.UserRole
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HotPink
import com.example.ui.theme.LuxuryMetricCard
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.viewmodel.AdminViewModel
import java.util.Locale

private enum class AdminTab(val label: String) {
    OVERVIEW("System"),
    USERS("Users & Credits"),
    PLANS("Memberships"),
    MODERATION("Moderation"),
    SUPPORT("Support & News")
}

@Composable
fun AdminControlScreen(
    currentUser: UserAccountEntity,
    allUsers: List<UserAccountEntity>,
    allProducts: List<DigitalProductEntity>,
    allOrders: List<OrderEntity>,
    allUsageLogs: List<AiUsageLogEntity>,
    allTickets: List<SupportTicketEntity>,
    plans: List<MembershipPlanEntity>,
    announcements: List<AnnouncementEntity>,
    enabledMarketplaces: Set<String>,
    viewModel: AdminViewModel
) {
    if (currentUser.role != UserRole.ADMIN.name) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "Owner Access Required. Only Platform Owners (ADMIN role) can access the Administrator Control Center.",
                style = MaterialTheme.typography.titleMedium
            )
        }
        return
    }

    var activeTab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    val platformRevenue = allOrders.sumOf { it.totalUsd }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeaderRow(
                    title = "Owner Control Center",
                    subtitle = "Full platform governance, user & credit management, pricing & moderation"
                )
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            when (activeTab) {
                AdminTab.OVERVIEW -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LuxuryMetricCard(
                                title = "Total Users",
                                value = "${allUsers.size}",
                                subtitle = "${allUsers.count { it.role == UserRole.ADMIN.name }} owner(s)",
                                icon = Icons.Rounded.People,
                                accentColor = HotPink,
                                modifier = Modifier.weight(1f)
                            )
                            LuxuryMetricCard(
                                title = "Platform Sales",
                                value = "$${String.format(Locale.US, "%.2f", platformRevenue)}",
                                subtitle = "${allOrders.size} total orders",
                                icon = Icons.Rounded.Paid,
                                accentColor = EmeraldSuccess,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Marketplace Availability Controls", style = MaterialTheme.typography.titleMedium)
                                MarketplacePlatform.entries.forEach { platform ->
                                    val enabled = enabledMarketplaces.contains(platform.name)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(platform.displayName, style = MaterialTheme.typography.bodyMedium)
                                        Switch(
                                            checked = enabled,
                                            onCheckedChange = { viewModel.setMarketplaceEnabled(platform.name, it) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        SectionHeaderRow(title = "AI Usage Monitoring (${allUsageLogs.size} events)")
                    }
                    items(allUsageLogs.take(15), key = { it.id }) { log ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.actionName, style = MaterialTheme.typography.titleSmall)
                                    Text(log.userEmail, style = MaterialTheme.typography.bodySmall)
                                }
                                Text("${log.creditsSpent} cr", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                AdminTab.USERS -> {
                    items(allUsers, key = { it.id }) { u ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${u.fullName} (${u.role})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${u.email} • ${u.membershipTier.replace('_', ' ')} • ${u.creditsRemaining} credits", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { viewModel.adjustCredits(u.id, 50) }) { Text("+50 Cr") }
                                    OutlinedButton(onClick = { viewModel.toggleUserRole(u) }) { Text("Toggle Role") }
                                    if (u.id != currentUser.id) {
                                        OutlinedButton(onClick = { viewModel.toggleSuspendUser(u) }) {
                                            Text(if (u.isSuspended) "Unsuspend" else "Suspend")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.PLANS -> {
                    items(plans, key = { it.tierKey }) { plan ->
                        AdminPlanEditorCard(plan = plan, onSave = { viewModel.updatePlan(it) })
                    }
                }

                AdminTab.MODERATION -> {
                    items(allProducts, key = { it.id }) { prod ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${prod.title} (${prod.moderationStatus})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${prod.productType} • $${String.format(Locale.US, "%.2f", prod.priceUsd)}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { viewModel.moderateProduct(prod.id, "APPROVED") }) { Text("Approve") }
                                    OutlinedButton(onClick = { viewModel.moderateProduct(prod.id, "FLAGGED") }) { Text("Flag") }
                                }
                            }
                        }
                    }
                }

                AdminTab.SUPPORT -> {
                    item {
                        var annTitle by remember { mutableStateOf("") }
                        var annMsg by remember { mutableStateOf("") }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Post Platform Announcement", style = MaterialTheme.typography.titleMedium)
                                OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Announcement Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = annMsg, onValueChange = { annMsg = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        viewModel.postAnnouncement(annTitle, annMsg)
                                        annTitle = ""
                                        annMsg = ""
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("post_announcement_button")
                                ) {
                                    Text("Publish Announcement")
                                }
                            }
                        }
                    }

                    items(announcements, key = { it.id }) { ann ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall)
                                    Text(ann.message, style = MaterialTheme.typography.bodySmall)
                                }
                                OutlinedButton(onClick = { viewModel.deleteAnnouncement(ann.id) }) { Text("Remove") }
                            }
                        }
                    }

                    items(allTickets, key = { it.id }) { ticket ->
                        var reply by remember(ticket.id) { mutableStateOf(ticket.adminReply) }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${ticket.subject} (${ticket.status})", style = MaterialTheme.typography.titleSmall)
                                Text("From: ${ticket.userEmail}", style = MaterialTheme.typography.labelSmall)
                                Text(ticket.details, style = MaterialTheme.typography.bodySmall)
                                OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Owner Reply") }, modifier = Modifier.fillMaxWidth())
                                Button(onClick = { viewModel.resolveTicket(ticket, reply) }) { Text("Resolve Ticket") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPlanEditorCard(
    plan: MembershipPlanEntity,
    onSave: (MembershipPlanEntity) -> Unit
) {
    var price by remember(plan.tierKey, plan.monthlyPriceUsd) { mutableStateOf(plan.monthlyPriceUsd.toString()) }
    var credits by remember(plan.tierKey, plan.monthlyCredits) { mutableStateOf(plan.monthlyCredits.toString()) }
    var benefits by remember(plan.tierKey, plan.benefitsSummary) { mutableStateOf(plan.benefitsSummary) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(plan.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price USD") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = credits, onValueChange = { credits = it }, label = { Text("Credits/Mo") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = benefits, onValueChange = { benefits = it }, label = { Text("Benefits Summary") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSave(
                        plan.copy(
                            monthlyPriceUsd = price.toDoubleOrNull() ?: plan.monthlyPriceUsd,
                            monthlyCredits = credits.toIntOrNull() ?: plan.monthlyCredits,
                            benefitsSummary = benefits
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save ${plan.displayName} Config")
            }
        }
    }
}
