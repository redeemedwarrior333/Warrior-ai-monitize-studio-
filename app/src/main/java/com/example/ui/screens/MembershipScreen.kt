package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AiUsageLogEntity
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.CreditCosts
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.theme.ShimmerGoldBadge
import com.example.ui.viewmodel.SessionViewModel
import java.util.Locale

@Composable
fun MembershipScreen(
    user: UserAccountEntity,
    plans: List<MembershipPlanEntity>,
    usageLogs: List<AiUsageLogEntity>,
    tickets: List<SupportTicketEntity>,
    viewModel: SessionViewModel
) {
    var supportSubject by remember { mutableStateOf("") }
    var supportDetails by remember { mutableStateOf("") }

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
                    title = "Membership & Studio Credits",
                    subtitle = "Transparent pricing, credit costs shown upfront, zero surprise charges"
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Active Plan", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = user.membershipTier.replace('_', ' '),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        ShimmerGoldBadge(
                            text = "${user.creditsRemaining} Credits",
                            icon = Icons.Rounded.Diamond
                        )
                    }
                }
            }

            // Transparent Credit Costs Table
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Studio Action Credit Schedule", style = MaterialTheme.typography.titleMedium)
                        CreditRow("Generate Complete Digital Product", CreditCosts.GENERATE_FULL_PRODUCT)
                        CreditRow("Regenerate Single Chapter / Section", CreditCosts.REGENERATE_SECTION)
                        CreditRow("AI Cover & Illustration Concept", CreditCosts.GENERATE_DESIGN_CONCEPT)
                        CreditRow("AI Business Blueprint", CreditCosts.GENERATE_BUSINESS_BLUEPRINT)
                        CreditRow("AI Marketing Specialist Campaign", CreditCosts.GENERATE_MARKETING_PACK)
                        CreditRow("AI Business Coach Reply", CreditCosts.COACH_SESSION_MESSAGE)
                    }
                }
            }

            // Membership Tiers
            items(plans, key = { it.tierKey }) { plan ->
                val isCurrent = plan.tierKey == user.membershipTier
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(
                        width = if (isCurrent) 2.dp else 1.dp,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(plan.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (plan.monthlyPriceUsd <= 0) "Free" else "$${String.format(Locale.US, "%.0f", plan.monthlyPriceUsd)}/mo",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            "${plan.monthlyCredits} credits/month • Up to ${plan.maxStorefronts} storefront(s)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(plan.benefitsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (isCurrent) {
                            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                                Text("Current Membership")
                            }
                        } else {
                            Button(
                                onClick = { viewModel.switchMembership(plan.tierKey) },
                                modifier = Modifier.fillMaxWidth().testTag("select_plan_${plan.tierKey}")
                            ) {
                                Text("Switch to ${plan.displayName}")
                            }
                        }
                    }
                }
            }

            // Support Ticket Form
            item {
                SectionHeaderRow(title = "Creator Support", subtitle = "Message the Platform Owner directly")
                Spacer(Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = supportSubject, onValueChange = { supportSubject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = supportDetails, onValueChange = { supportDetails = it }, label = { Text("How can we help?") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                viewModel.submitTicket(supportSubject, supportDetails)
                                supportSubject = ""
                                supportDetails = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("submit_support_ticket_button")
                        ) {
                            Text("Submit Support Ticket")
                        }
                    }
                }
            }

            if (tickets.isNotEmpty()) {
                items(tickets, key = { it.id }) { t ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Text("${t.subject} • ${t.status}", style = MaterialTheme.typography.titleSmall, color = if (t.status == "RESOLVED") EmeraldSuccess else MaterialTheme.colorScheme.primary)
                            Text(t.details, style = MaterialTheme.typography.bodySmall)
                            if (t.adminReply.isNotBlank()) {
                                Text("Owner Reply: ${t.adminReply}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            if (usageLogs.isNotEmpty()) {
                item { SectionHeaderRow(title = "Recent Credit Usage (${usageLogs.size})") }
                items(usageLogs.take(10), key = { it.id }) { log ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(log.actionName, style = MaterialTheme.typography.bodySmall)
                        Text("-${log.creditsSpent} cr", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditRow(label: String, cost: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text("$cost credits", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
}
