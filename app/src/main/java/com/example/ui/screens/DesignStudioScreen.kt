package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.GeneratedDesignConcept
import com.example.data.local.BrandKitEntity
import com.example.data.local.DigitalProductEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.CreditCosts
import com.example.data.model.DesignConfig
import com.example.data.model.PageLayoutPreset
import com.example.data.model.VisualStyle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreditAuthorizationDialog
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.EmptyStudioCard
import com.example.ui.theme.HotPink
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SampleAiNoticeBanner
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.viewmodel.ProductStudioViewModel
import kotlin.math.roundToInt

@Composable
fun DesignStudioScreen(
    user: UserAccountEntity,
    isLiveAiConnected: Boolean,
    products: List<DigitalProductEntity>,
    selectedProductId: String?,
    brandKit: BrandKitEntity?,
    latestConcept: GeneratedDesignConcept?,
    viewModel: ProductStudioViewModel,
    onGoToGenerator: () -> Unit
) {
    val selectedProduct = products.firstOrNull { it.id == selectedProductId } ?: products.firstOrNull()
    var showDesignCreditDialog by remember { mutableStateOf(false) }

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
                    title = "AI Product Design Studio",
                    subtitle = "Drag & drop cover elements • Brand Kit • Photo upload • 3D Mockup preview"
                )
            }

            item { SampleAiNoticeBanner(isLiveAiConnected = isLiveAiConnected) }

            if (selectedProduct == null) {
                item {
                    EmptyStudioCard(
                        icon = Icons.Rounded.Brush,
                        title = "Create a Product to Design",
                        description = "Generate an e-book, planner, devotional, or workbook first, then style its cover, fonts, and mockup here.",
                        actionLabel = "Open Product Generator",
                        onAction = onGoToGenerator
                    )
                }
            } else {
                // Product Picker
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        products.forEach { p ->
                            FilterChip(
                                selected = p.id == selectedProduct.id,
                                onClick = { viewModel.selectProduct(p.id) },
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
                }

                item(key = "studio_canvas_${selectedProduct.id}") {
                    InteractiveDesignWorkspace(
                        user = user,
                        product = selectedProduct,
                        brandKit = brandKit,
                        latestConcept = latestConcept,
                        initialConfig = viewModel.parseDesignConfig(selectedProduct.designConfigJson),
                        onSaveConfig = { config -> viewModel.saveDesignConfig(selectedProduct, config) },
                        onRequestAiConcept = { showDesignCreditDialog = true },
                        onSaveBrandKit = { kit -> viewModel.saveBrandKit(kit) }
                    )
                }
            }
        }
    }

    if (showDesignCreditDialog && selectedProduct != null) {
        CreditAuthorizationDialog(
            actionTitle = "Generate AI cover layout & illustration concept for \"${selectedProduct.title}\"",
            creditCost = CreditCosts.GENERATE_DESIGN_CONCEPT,
            currentBalance = user.creditsRemaining,
            onConfirm = {
                showDesignCreditDialog = false
                viewModel.generateDesignConcept(user.id, selectedProduct, VisualStyle.LUXURY_PINK_GOLD)
            },
            onDismiss = { showDesignCreditDialog = false }
        )
    }
}

@Composable
private fun InteractiveDesignWorkspace(
    user: UserAccountEntity,
    product: DigitalProductEntity,
    brandKit: BrandKitEntity?,
    latestConcept: GeneratedDesignConcept?,
    initialConfig: DesignConfig,
    onSaveConfig: (DesignConfig) -> Unit,
    onRequestAiConcept: () -> Unit,
    onSaveBrandKit: (BrandKitEntity) -> Unit
) {
    var layoutPreset by remember(product.id) { mutableStateOf(initialConfig.layoutPreset) }
    var fontStyle by remember(product.id) { mutableStateOf(initialConfig.fontStyle) }
    var primaryHex by remember(product.id) { mutableLongStateOf(initialConfig.primaryColorHex) }
    var accentHex by remember(product.id) { mutableLongStateOf(initialConfig.accentColorHex) }
    var coverPresetKey by remember(product.id) { mutableStateOf(initialConfig.coverPresetKey) }
    var customCoverUri by remember(product.id) { mutableStateOf(initialConfig.customCoverUri) }
    var showGoldBorder by remember(product.id) { mutableStateOf(initialConfig.showGoldFoilBorder) }

    var titleX by remember(product.id) { mutableFloatStateOf(initialConfig.titleOffsetX) }
    var titleY by remember(product.id) { mutableFloatStateOf(initialConfig.titleOffsetY) }
    var badgeX by remember(product.id) { mutableFloatStateOf(initialConfig.badgeOffsetX) }
    var badgeY by remember(product.id) { mutableFloatStateOf(initialConfig.badgeOffsetY) }
    var footerX by remember(product.id) { mutableFloatStateOf(initialConfig.footerOffsetX) }
    var footerY by remember(product.id) { mutableFloatStateOf(initialConfig.footerOffsetY) }

    var showMockup3D by remember { mutableStateOf(false) }

    // Brand Kit state
    var kitName by remember(brandKit?.brandName) { mutableStateOf(brandKit?.brandName ?: "Redeemed Warrior Studio") }
    var kitTagline by remember(brandKit?.tagline) { mutableStateOf(brandKit?.tagline ?: "Your Ideas. Built With Grace.") }

    // Zero-permission Android Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            customCoverUri = uri.toString()
            coverPresetKey = "custom"
        }
    }

    val titleFontFamily: FontFamily = if (fontStyle.contains("Playfair")) {
        PlayfairDisplayFontFamily
    } else {
        PlusJakartaSansFontFamily
    }

    val currentConfig = DesignConfig(
        layoutPreset = layoutPreset,
        fontStyle = fontStyle,
        primaryColorHex = primaryHex,
        accentColorHex = accentHex,
        coverPresetKey = coverPresetKey,
        customCoverUri = customCoverUri,
        titleOffsetX = titleX,
        titleOffsetY = titleY,
        badgeOffsetX = badgeX,
        badgeOffsetY = badgeY,
        footerOffsetX = footerX,
        footerOffsetY = footerY,
        showGoldFoilBorder = showGoldBorder
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Mode Switch: Drag-and-Drop Canvas vs 3D Product Mockup Preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showMockup3D,
                onClick = { showMockup3D = false },
                label = { Text("Drag & Drop Cover Editor") }
            )
            FilterChip(
                selected = showMockup3D,
                onClick = { showMockup3D = true },
                label = { Text("3D Product Mockup Preview") },
                modifier = Modifier.testTag("toggle_mockup_preview")
            )
        }

        // Interactive Cover Canvas / 3D Mockup
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (showMockup3D) 24.dp else 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 330.dp)
                    .fillMaxWidth()
                    .aspectRatio(0.75f)
                    .graphicsLayer {
                        if (showMockup3D) {
                            rotationY = -14f
                            cameraDistance = 14f * density
                            shadowElevation = 28f
                        }
                    }
                    .shadow(if (showMockup3D) 20.dp else 8.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(primaryHex))
            ) {
                when (coverPresetKey) {
                    "custom" -> if (customCoverUri.isNotBlank()) {
                        AsyncImage(
                            model = customCoverUri,
                            contentDescription = "Uploaded cover image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    "champagne_glow" -> Image(
                        painter = painterResource(id = R.drawable.img_cover_champagne_glow),
                        contentDescription = "Champagne gold cover theme",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    else -> Image(
                        painter = painterResource(id = R.drawable.img_cover_luxe_pink),
                        contentDescription = "Luxe pink and gold cover theme",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Tinted Luxury Scrim for legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(primaryHex).copy(alpha = 0.42f),
                                    Color(0xFF26101C).copy(alpha = 0.62f)
                                )
                            )
                        )
                )

                if (showGoldBorder) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .border(2.dp, Color(accentHex), RoundedCornerShape(14.dp))
                    )
                }

                // Draggable Badge
                Surface(
                    shape = CircleShape,
                    color = Color(accentHex),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(24.dp)
                        .offset { IntOffset(badgeX.roundToInt(), badgeY.roundToInt()) }
                        .pointerInput(product.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                badgeX = (badgeX + dragAmount.x).coerceIn(-60f, 180f)
                                badgeY = (badgeY + dragAmount.y).coerceIn(-40f, 260f)
                            }
                        }
                ) {
                    Text(
                        text = product.productType.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF26101C),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Draggable Title Block
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 24.dp)
                        .offset { IntOffset(titleX.roundToInt(), titleY.roundToInt()) }
                        .pointerInput(product.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                titleX = (titleX + dragAmount.x).coerceIn(-80f, 80f)
                                titleY = (titleY + dragAmount.y).coerceIn(-160f, 160f)
                            }
                        }
                ) {
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = titleFontFamily),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = product.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFCE7F0),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Draggable Brand Seal Footer
                Text(
                    text = kitName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(accentHex),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(24.dp)
                        .offset { IntOffset(footerX.roundToInt(), footerY.roundToInt()) }
                        .pointerInput(product.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                footerX = (footerX + dragAmount.x).coerceIn(-40f, 180f)
                                footerY = (footerY + dragAmount.y).coerceIn(-200f, 40f)
                            }
                        }
                )
            }
        }

        Text(
            text = "Tip: Drag the badge, title, or brand seal directly on the cover to reposition.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Controls Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("upload_cover_image_button")
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Upload Image")
                    }
                    OutlinedButton(
                        onClick = onRequestAiConcept,
                        modifier = Modifier.weight(1f).testTag("ai_cover_concept_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Concept (${CreditCosts.GENERATE_DESIGN_CONCEPT} cr)")
                    }
                }

                if (latestConcept != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("AI Cover & Illustration Direction", style = MaterialTheme.typography.labelLarge)
                            Text(latestConcept.coverConceptSummary, style = MaterialTheme.typography.bodySmall)
                            Text("Illustration Prompt: ${latestConcept.illustrationPrompt}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Text("Cover Artwork & Layout Template", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = coverPresetKey == "luxe_pink",
                        onClick = { coverPresetKey = "luxe_pink" },
                        label = { Text("Luxe Pink Marble") }
                    )
                    FilterChip(
                        selected = coverPresetKey == "champagne_glow",
                        onClick = { coverPresetKey = "champagne_glow" },
                        label = { Text("Champagne Arch") }
                    )
                    PageLayoutPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = layoutPreset == preset.name,
                            onClick = { layoutPreset = preset.name },
                            label = { Text(preset.displayName) }
                        )
                    }
                }

                Text("Typography & Palette", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = fontStyle.contains("Playfair"),
                        onClick = { fontStyle = "Playfair + Jakarta" },
                        label = { Text("Playfair Luxury Serif") }
                    )
                    FilterChip(
                        selected = !fontStyle.contains("Playfair"),
                        onClick = { fontStyle = "Jakarta Modern Sans" },
                        label = { Text("Jakarta Modern Sans") }
                    )
                    listOf(
                        0xFFE81E78L to 0xFFC9A14AL,
                        0xFF7B114BL to 0xFFF3DFB4L,
                        0xFF26101CL to 0xFFFF5FA8L,
                        0xFF9C7625L to 0xFFFCE7F0L
                    ).forEach { (pColor, aColor) ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(pColor))
                                .border(
                                    width = if (primaryHex == pColor) 3.dp else 1.dp,
                                    color = if (primaryHex == pColor) Color(aColor) else Color.White,
                                    shape = CircleShape
                                )
                                .clickable {
                                    primaryHex = pColor
                                    accentHex = aColor
                                }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Champagne Gold Foil Frame", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = showGoldBorder, onCheckedChange = { showGoldBorder = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            titleX = 0f; titleY = 0f
                            badgeX = 0f; badgeY = 0f
                            footerX = 0f; footerY = 0f
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset Layout")
                    }
                    Button(
                        onClick = { onSaveConfig(currentConfig) },
                        modifier = Modifier.weight(1f).testTag("save_design_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Cover")
                    }
                }
            }
        }

        // Brand Kit Integration Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Studio Brand Kit", style = MaterialTheme.typography.titleMedium)
                }
                OutlinedTextField(
                    value = kitName,
                    onValueChange = { kitName = it },
                    label = { Text("Brand Name (shown on cover seal)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = kitTagline,
                    onValueChange = { kitTagline = it },
                    label = { Text("Brand Tagline") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveBrandKit(
                            BrandKitEntity(
                                userId = user.id,
                                brandName = kitName,
                                tagline = kitTagline,
                                primaryColorHex = primaryHex,
                                secondaryColorHex = DeepMagenta.value.toLong(),
                                accentColorHex = accentHex,
                                fontPairing = fontStyle
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Brand Kit")
                }
            }
        }
    }
}
