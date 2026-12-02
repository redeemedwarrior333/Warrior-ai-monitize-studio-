package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.local.BusinessBlueprintEntity
import com.example.data.local.LaunchStepEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.BusinessBlueprint
import com.example.data.model.CreditCosts
import com.example.ui.theme.CreditAuthorizationDialog
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SampleAiNoticeBanner
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.viewmodel.ProductStudioViewModel

@Composable
fun BusinessBuilderScreen(
    user: UserAccountEntity,
    isLiveAiConnected: Boolean,
    blueprints: List<BusinessBlueprintEntity>,
    latestBlueprint: BusinessBlueprint?,
    launchSteps: List<LaunchStepEntity>,
    viewModel: ProductStudioViewModel
) {
    var idea by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("") }
    var brandHint by remember { mutableStateOf("") }
    var showCreditDialog by remember { mutableStateOf(false) }

    val displayedBlueprint = latestBlueprint ?: blueprints.firstOrNull()?.let { viewModel.parseBlueprint(it.blueprintJson) }
    val completedCount = launchSteps.count { it.isCompleted }
    val progress = if (launchSteps.isEmpty()) 0f else completedCount.toFloat() / launchSteps.size

    if (showCreditDialog) {
        CreditAuthorizationDialog(
            actionTitle = "Generate Niche Research, Customer Profile, Pricing Strategy, Branding & Sales Page",
            creditCost = CreditCosts.GENERATE_BUSINESS_BLUEPRINT,
            currentBalance = user.creditsRemaining,
            onConfirm = {
                showCreditDialog = false
                viewModel.generateBusinessBlueprint(user.id, idea, audience, brandHint)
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
                    title = "AI Business Builder",
                    subtitle = "Turn ideas into niche strategies, pricing, branding & sales pages"
                )
            }

            item { SampleAiNoticeBanner(isLiveAiConnected = isLiveAiConnected) }

            // Business Generator Form
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = idea,
                            onValueChange = { idea = it },
                            label = { Text("Business / Niche Idea") },
                            placeholder = { Text("e.g. Faith-led productivity & digital planning templates") },
                            modifier = Modifier.fillMaxWidth().testTag("business_idea_input")
                        )
                        OutlinedTextField(
                            value = audience,
                            onValueChange = { audience = it },
                            label = { Text("Target Customer") },
                            placeholder = { Text("e.g. Christian women entrepreneurs") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = brandHint,
                            onValueChange = { brandHint = it },
                            label = { Text("Brand Name Inspiration (optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { showCreditDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_blueprint_button")
                        ) {
                            Icon(Icons.Rounded.BusinessCenter, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Build Business Blueprint (${CreditCosts.GENERATE_BUSINESS_BLUEPRINT} Credits)")
                        }
                    }
                }
            }

            if (displayedBlueprint != null) {
                item {
                    BlueprintSummaryCard(displayedBlueprint)
                }
            }

            // Beginner Launch Roadmap
            item {
                SectionHeaderRow(
                    title = "Beginner Business Launch System",
                    subtitle = "$completedCount of ${launchSteps.size} launch milestones completed"
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                )
            }

            items(launchSteps, key = { it.id }) { step ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.toggleLaunchStep(step) }
                        .testTag("launch_step_${step.stepNumber}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (step.isCompleted) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (step.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (step.isCompleted) "Completed" else "Incomplete",
                            tint = if (step.isCompleted) EmeraldSuccess else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Step ${step.stepNumber}: ${step.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = step.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlueprintSummaryCard(bp: BusinessBlueprint) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Brand Concept: ${bp.businessName}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            BlueprintField("Niche Research", bp.nicheAnalysis)
            BlueprintField("Target Customer Profile", bp.targetCustomerProfile)
            BlueprintField("Pricing Strategy", bp.pricingStrategy)
            BlueprintField("Sales & Funnel Strategy", bp.salesStrategy)
            BlueprintField("Branding Direction", bp.brandingConcept)
            BlueprintField("Sales Page Headline", bp.salesPageHeadline)
            BlueprintField("Sales Page Copy", bp.salesPageBody)
            BlueprintField("Marketplace Listing Copy", bp.marketplaceListingBlurb)
        }
    }
}

@Composable
private fun BlueprintField(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}
