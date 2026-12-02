package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.local.UserAccountEntity
import com.example.data.model.CreditCosts
import com.example.data.model.ProductChapter
import com.example.data.model.ProductType
import com.example.data.model.VisualStyle
import com.example.ui.theme.CreditAuthorizationDialog
import com.example.ui.theme.EmptyStudioCard
import com.example.ui.theme.SampleAiNoticeBanner
import com.example.ui.theme.SectionHeaderRow
import com.example.ui.viewmodel.ProductStudioViewModel
import com.example.ui.viewmodel.StudioOpState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductGeneratorScreen(
    user: UserAccountEntity,
    isLiveAiConnected: Boolean,
    products: List<DigitalProductEntity>,
    selectedProductId: String?,
    opState: StudioOpState,
    viewModel: ProductStudioViewModel,
    onOpenInDesignStudio: (DigitalProductEntity) -> Unit
) {
    var ideaPrompt by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(ProductType.EBOOK) }
    var selectedStyle by remember { mutableStateOf(VisualStyle.LUXURY_PINK_GOLD) }
    var targetAudience by remember { mutableStateOf("Ambitious Women & Digital Creators") }
    var showCreateCreditDialog by remember { mutableStateOf(false) }

    val selectedProduct = products.firstOrNull { it.id == selectedProductId } ?: products.firstOrNull()
    var regenChapterIndex by remember { mutableStateOf<Int?>(null) }
    var regenDirection by remember { mutableStateOf("") }

    // SAF PDF file saver
    val pdfCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null && selectedProduct != null) {
            viewModel.exportPdfToUri(uri, selectedProduct)
        }
    }

    if (showCreateCreditDialog) {
        CreditAuthorizationDialog(
            actionTitle = "Generate complete ${selectedType.displayName} with chapters, cover direction, and formatting",
            creditCost = CreditCosts.GENERATE_FULL_PRODUCT,
            currentBalance = user.creditsRemaining,
            onConfirm = {
                showCreateCreditDialog = false
                viewModel.generateProduct(
                    userId = user.id,
                    idea = ideaPrompt,
                    productType = selectedType,
                    style = selectedStyle,
                    audience = targetAudience
                )
            },
            onDismiss = { showCreateCreditDialog = false }
        )
    }

    if (regenChapterIndex != null && selectedProduct != null) {
        val idx = regenChapterIndex!!
        CreditAuthorizationDialog(
            actionTitle = "Regenerate Section ${idx + 1} (${regenDirection.ifBlank { "Fresh polish" }}) without losing your project",
            creditCost = CreditCosts.REGENERATE_SECTION,
            currentBalance = user.creditsRemaining,
            onConfirm = {
                regenChapterIndex = null
                viewModel.regenerateChapter(user.id, selectedProduct, idx, regenDirection)
                regenDirection = ""
            },
            onDismiss = { regenChapterIndex = null }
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
                    title = "AI Digital Product Generator",
                    subtitle = "16 digital product formats • Editable chapters • PDF, HTML & Markdown export"
                )
            }

            item {
                SampleAiNoticeBanner(isLiveAiConnected = isLiveAiConnected)
            }

            // Generator Form Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = ideaPrompt,
                            onValueChange = { ideaPrompt = it },
                            label = { Text("Your Product Idea") },
                            placeholder = { Text("e.g. 30-Day Faith & Wealth Mindset Planner for Female Founders") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("product_idea_input")
                        )

                        OutlinedTextField(
                            value = targetAudience,
                            onValueChange = { targetAudience = it },
                            label = { Text("Target Audience") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("product_audience_input")
                        )

                        Text("Product Type (16 Supported Formats)", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProductType.entries.forEach { type ->
                                FilterChip(
                                    selected = selectedType == type,
                                    onClick = { selectedType = type },
                                    label = { Text(type.displayName) }
                                )
                            }
                        }

                        Text("Visual Aesthetic", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VisualStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = selectedStyle == style,
                                    onClick = { selectedStyle = style },
                                    label = { Text(style.displayName) }
                                )
                            }
                        }

                        if (opState is StudioOpState.Loading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text(opState.label, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Button(
                            onClick = { showCreateCreditDialog = true },
                            enabled = opState !is StudioOpState.Loading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("generate_product_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Complete Product (${CreditCosts.GENERATE_FULL_PRODUCT} Credits)")
                        }
                    }
                }
            }

            // Product Switcher
            if (products.isNotEmpty()) {
                item {
                    Text("Your Product Library (${products.size})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        products.forEach { item ->
                            FilterChip(
                                selected = item.id == selectedProduct?.id,
                                onClick = { viewModel.selectProduct(item.id) },
                                label = {
                                    Text(
                                        text = item.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 180.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }

            if (selectedProduct == null) {
                item {
                    EmptyStudioCard(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "No Digital Products Yet",
                        description = "Enter an idea above, choose one of the 16 formats, and generate your first ready-to-sell digital product."
                    )
                }
            } else {
                // Editable Product Workspace
                item(key = "editor_${selectedProduct.id}") {
                    EditableProductDetailsCard(
                        product = selectedProduct,
                        viewModel = viewModel,
                        onOpenInDesignStudio = { onOpenInDesignStudio(selectedProduct) },
                        onSavePdf = {
                            val safe = selectedProduct.title.replace(Regex("[^A-Za-z0-9]+"), "_").take(28)
                            pdfCreateLauncher.launch("${safe}_studio.pdf")
                        },
                        onSharePdf = { viewModel.shareProductPdf(selectedProduct) },
                        onShareMarkdown = { viewModel.shareProductMarkdown(selectedProduct) },
                        onShareHtml = { viewModel.shareProductHtml(selectedProduct) }
                    )
                }

                val chapters = viewModel.parseChapters(selectedProduct.chaptersJson)
                itemsIndexed(chapters, key = { idx, ch -> "${selectedProduct.id}_${ch.id}_$idx" }) { index, chapter ->
                    EditableChapterCard(
                        index = index,
                        chapter = chapter,
                        onSaveChapterText = { updatedTitle, updatedBody ->
                            val mutable = chapters.toMutableList()
                            mutable[index] = chapter.copy(title = updatedTitle, content = updatedBody)
                            viewModel.saveProductDetails(
                                selectedProduct,
                                selectedProduct.title,
                                selectedProduct.subtitle,
                                selectedProduct.description,
                                selectedProduct.priceUsd,
                                mutable
                            )
                        },
                        onRequestRegenerate = { direction ->
                            regenDirection = direction
                            regenChapterIndex = index
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditableProductDetailsCard(
    product: DigitalProductEntity,
    viewModel: ProductStudioViewModel,
    onOpenInDesignStudio: () -> Unit,
    onSavePdf: () -> Unit,
    onSharePdf: () -> Unit,
    onShareMarkdown: () -> Unit,
    onShareHtml: () -> Unit
) {
    var title by remember(product.id, product.title) { mutableStateOf(product.title) }
    var subtitle by remember(product.id, product.subtitle) { mutableStateOf(product.subtitle) }
    var description by remember(product.id, product.description) { mutableStateOf(product.description) }
    var priceText by remember(product.id, product.priceUsd) { mutableStateOf(product.priceUsd.toString()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Product?") },
            text = { Text("This permanently deletes \"${product.title}\" from your library.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteProduct(product.id)
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${product.productType} • ${product.visualStyle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete product", tint = MaterialTheme.colorScheme.error)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Product Title") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("Subtitle") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Product Description") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("Price (USD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.saveProductDetails(
                            product,
                            title,
                            subtitle,
                            description,
                            priceText.toDoubleOrNull() ?: product.priceUsd,
                            viewModel.parseChapters(product.chaptersJson)
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("save_product_edits_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Edits")
                }
                OutlinedButton(
                    onClick = onOpenInDesignStudio,
                    modifier = Modifier.weight(1f).testTag("open_in_design_studio_button")
                ) {
                    Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Design Studio")
                }
            }

            Text("Export & Download Formats", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onSavePdf, modifier = Modifier.testTag("download_pdf_button")) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save PDF")
                }
                OutlinedButton(onClick = onSharePdf, modifier = Modifier.testTag("share_pdf_button")) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share PDF")
                }
                OutlinedButton(onClick = onShareHtml, modifier = Modifier.testTag("export_html_button")) {
                    Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export HTML")
                }
                OutlinedButton(onClick = onShareMarkdown, modifier = Modifier.testTag("export_md_button")) {
                    Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Markdown")
                }
            }
        }
    }
}

@Composable
private fun EditableChapterCard(
    index: Int,
    chapter: ProductChapter,
    onSaveChapterText: (String, String) -> Unit,
    onRequestRegenerate: (String) -> Unit
) {
    var chTitle by remember(chapter.id, chapter.title) { mutableStateOf(chapter.title) }
    var chContent by remember(chapter.id, chapter.content) { mutableStateOf(chapter.content) }
    var customDirection by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Section ${index + 1} • ${chapter.layoutNote}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(
                    onClick = { onRequestRegenerate(customDirection) },
                    modifier = Modifier.testTag("regen_section_${index}_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Regenerate (${CreditCosts.REGENERATE_SECTION} cr)")
                }
            }
            OutlinedTextField(
                value = chTitle,
                onValueChange = { chTitle = it },
                label = { Text("Section Heading") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = chContent,
                onValueChange = { chContent = it },
                label = { Text("Section Content") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            if (chapter.illustrationPrompt.isNotBlank()) {
                Text(
                    text = "Illustration Note: ${chapter.illustrationPrompt}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customDirection,
                    onValueChange = { customDirection = it },
                    label = { Text("Optional direction for regeneration") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { onSaveChapterText(chTitle, chContent) }) {
                    Text("Save")
                }
            }
        }
    }
}
