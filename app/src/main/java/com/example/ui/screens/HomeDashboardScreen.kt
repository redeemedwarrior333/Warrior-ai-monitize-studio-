package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AnnouncementEntity
import com.example.data.local.DigitalProductEntity
import com.example.data.local.LaunchStepEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PublishingRecordEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.PublishStatus
import com.example.data.model.UserRole
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDeep
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HotPink
import com.example.ui.theme.LuxuryMetricCard
import com.example.ui.theme.SampleAiNoticeBanner
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.theme.ShimmerGoldBadge
import com.example.ui.theme.VelvetMagenta
import java.util.Locale

enum class StudioModule(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    PRODUCT_GENERATOR("generator", "AI Product Generator", "16 product types & PDF", Icons.Rounded.AutoAwesome),
    DESIGN_STUDIO("design", "AI Design Studio", "Covers, drag-drop & mockups", Icons.Rounded.Brush),
    BUSINESS_BUILDER("business", "AI Business Builder", "Niches, pricing & sales copy", Icons.Rounded.BusinessCenter),
    PUBLISHING_CENTER("publish", "Marketplace Publishing", "Shopify, Woo, Gumroad & Etsy", Icons.Rounded.CloudUpload),
    PERSONAL_STORE("storefront", "Digital Storefront", "Collections, Stripe & receipts", Icons.Rounded.Storefront),
    MARKETING_DEPT("marketing", "AI Marketing Dept", "10 specialized AI agents", Icons.Rounded.Campaign),
    ANALYTICS_CENTER("analytics", "Profit & Analytics", "Real sales, costs & insights", Icons.Rounded.Analytics),
    BUSINESS_COACH("coach", "AI Business Coach", "Daily mentorship & goals", Icons.Rounded.Psychology),
    MEMBERSHIP("membership", "Membership & Credits", "Tiers, credits & support", Icons.Rounded.Diamond),
    ADMIN_CONTROL("admin", "Owner Control Center", "Users, pricing & moderation", Icons.Rounded.AdminPanelSettings)
}

@Composable
fun HomeDashboardScreen(
    user: UserAccountEntity,
    isLiveAiConnected: Boolean,
    themeMode: String,
    products: List<DigitalProductEntity>,
    orders: List<OrderEntity>,
    publishingRecords: List<PublishingRecordEntity>,
    launchSteps: List<LaunchStepEntity>,
    announcements: List<AnnouncementEntity>,
    onNavigate: (StudioModule) -> Unit,
    onOpenProductInDesign: (DigitalProductEntity) -> Unit,
    onToggleTheme: () -> Unit,
    onSignOut: () -> Unit
) {
    val totalRevenue = orders.sumOf { it.totalUsd }
    val liveListings = publishingRecords.count { it.status == PublishStatus.PUBLISHED_LIVE.name }
    val completedSteps = launchSteps.count { it.isCompleted }
    val launchProgress = if (launchSteps.isEmpty()) 0f else completedSteps.toFloat() / launchSteps.size

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header & Session Controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome back, ${user.fullName.split(" ").firstOrNull() ?: "Warrior"}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${user.membershipTier.replace('_', ' ')} • ${user.creditsRemaining} Credits",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_button")
                        ) {
                            Icon(
                                imageVector = if (themeMode == "DARK") Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle luxury light or dark mode"
                            )
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Logout,
                                contentDescription = "Sign out"
                            )
                        }
                    }
                }
            }

            // Hero Studio Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onNavigate(StudioModule.PRODUCT_GENERATOR) }
                        .testTag("home_hero_banner")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_studio),
                        contentDescription = "Redeemed Warrior Studio Banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        VelvetMagenta.copy(alpha = 0.90f),
                                        DeepMagenta.copy(alpha = 0.72f),
                                        HotPink.copy(alpha = 0.38f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShimmerGoldBadge(text = "${user.creditsRemaining} CREDITS READY")
                            if (user.role == UserRole.ADMIN.name) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier.clickable { onNavigate(StudioModule.ADMIN_CONTROL) }
                                ) {
                                    Text(
                                        text = "OWNER ADMIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        Column {
                            Text(
                                text = "Create & Monetize Your Next Digital Bestseller",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap to launch the 16-format AI Digital Product Generator",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFCE7F0)
                            )
                        }
                    }
                }
            }

            // Firebase AI Notice Banner
            item {
                SampleAiNoticeBanner(isLiveAiConnected = isLiveAiConnected)
            }

            // Platform Announcements
            if (announcements.any { it.isActive }) {
                val activeAnnouncement = announcements.first { it.isActive }
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Platform announcement",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = activeAnnouncement.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = activeAnnouncement.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // KPI Metrics Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LuxuryMetricCard(
                        title = "Products",
                        value = "${products.size}",
                        subtitle = "${products.count { it.isListedInStore }} in storefront",
                        icon = Icons.Rounded.AutoAwesome,
                        accentColor = HotPink,
                        modifier = Modifier.weight(1f)
                    )
                    LuxuryMetricCard(
                        title = "Revenue",
                        value = "$${String.format(Locale.US, "%.0f", totalRevenue)}",
                        subtitle = "${orders.size} orders • $liveListings live",
                        icon = Icons.Rounded.TrendingUp,
                        accentColor = EmeraldSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Beginner Business Launch Progress Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.RocketLaunch,
                                    contentDescription = null,
                                    tint = ChampagneGoldDeep
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Beginner Launch Roadmap",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = "$completedSteps/${launchSteps.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { launchProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = HotPink,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Step-by-step launch system from idea to revenue",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = { onNavigate(StudioModule.BUSINESS_BUILDER) },
                                modifier = Modifier.testTag("open_launch_roadmap_button")
                            ) {
                                Text("Continue")
                            }
                        }
                    }
                }
            }

            // Complete Studio Suite Grid
            item {
                SectionHeaderRow(
                    title = "Studio Departments",
                    subtitle = "Everything you need to create, design, market, and sell"
                )
            }

            val visibleModules = StudioModule.entries.filter {
                it != StudioModule.ADMIN_CONTROL || user.role == UserRole.ADMIN.name
            }
            val rows = visibleModules.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { module ->
                        StudioModuleCard(
                            module = module,
                            onClick = { onNavigate(module) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Recent Digital Products
            if (products.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = "Recent Creations",
                        subtitle = "Tap to style in Design Studio",
                        trailingContent = {
                            AssistChip(
                                onClick = { onNavigate(StudioModule.PRODUCT_GENERATOR) },
                                label = { Text("New +") }
                            )
                        }
                    )
                }
                items(products.take(3), key = { it.id }) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProductInDesign(product) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(listOf(DeepMagenta, HotPink))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = product.productType.take(2).uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.productType} • $${String.format(Locale.US, "%.2f", product.priceUsd)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open product",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioModuleCard(
    module: StudioModule,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("module_card_${module.route}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                HotPink.copy(alpha = 0.14f),
                                ChampagneGold.copy(alpha = 0.22f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = module.icon,
                    contentDescription = module.title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = module.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = module.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
