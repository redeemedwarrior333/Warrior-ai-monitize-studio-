package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.GeneratedDesignConcept
import com.example.data.firebase.extractFirestoreRootError
import com.example.data.local.BrandKitEntity
import com.example.data.local.BusinessBlueprintEntity
import com.example.data.local.DigitalProductEntity
import com.example.data.local.LaunchStepEntity
import com.example.data.model.BusinessBlueprint
import com.example.data.model.DesignConfig
import com.example.data.model.ProductChapter
import com.example.data.model.ProductType
import com.example.data.model.VisualStyle
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StudioOpState {
    data object Idle : StudioOpState
    data class Loading(val label: String) : StudioOpState
    data class Success(val message: String) : StudioOpState
    data class Error(val message: String) : StudioOpState
}

class ProductStudioViewModel(
    private val repo: StudioRepository,
    userId: String
) : ViewModel() {

    private val _selectedProductId = MutableStateFlow<String?>(null)
    val selectedProductId: StateFlow<String?> = _selectedProductId.asStateFlow()

    private val _opState = MutableStateFlow<StudioOpState>(StudioOpState.Idle)
    val opState: StateFlow<StudioOpState> = _opState.asStateFlow()

    private val _latestDesignConcept = MutableStateFlow<GeneratedDesignConcept?>(null)
    val latestDesignConcept: StateFlow<GeneratedDesignConcept?> = _latestDesignConcept.asStateFlow()

    private val _latestBlueprint = MutableStateFlow<BusinessBlueprint?>(null)
    val latestBlueprint: StateFlow<BusinessBlueprint?> = _latestBlueprint.asStateFlow()

    val products: StateFlow<List<DigitalProductEntity>> = repo.observeUserProducts(userId)
        .catch { e ->
            val root = extractFirestoreRootError(e)
            _opState.value = StudioOpState.Error(root.localizedMessage ?: "Unable to load products.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val brandKit: StateFlow<BrandKitEntity?> = repo.observeBrandKit(userId)
        .catch { e ->
            val root = extractFirestoreRootError(e)
            _opState.value = StudioOpState.Error(root.localizedMessage ?: "Unable to load brand kit.")
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val blueprints: StateFlow<List<BusinessBlueprintEntity>> = repo.observeBlueprints(userId)
        .catch { e ->
            val root = extractFirestoreRootError(e)
            _opState.value = StudioOpState.Error(root.localizedMessage ?: "Unable to load blueprints.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val launchSteps: StateFlow<List<LaunchStepEntity>> = repo.observeLaunchSteps(userId)
        .catch { e ->
            val root = extractFirestoreRootError(e)
            _opState.value = StudioOpState.Error(root.localizedMessage ?: "Unable to load launch roadmap.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectProduct(productId: String?) {
        _selectedProductId.value = productId
    }

    fun parseChapters(json: String): List<ProductChapter> = repo.parseChapters(json)
    fun parseDesignConfig(json: String): DesignConfig = repo.parseDesignConfig(json)
    fun parseBlueprint(json: String): BusinessBlueprint? = repo.parseBlueprint(json)

    fun generateProduct(
        userId: String,
        idea: String,
        productType: ProductType,
        style: VisualStyle,
        audience: String
    ) {
        viewModelScope.launch {
            _opState.value = StudioOpState.Loading("Crafting your ${productType.displayName} with Gemini...")
            try {
                repo.generateAndSaveProduct(userId, idea, productType, style, audience)
                    .onSuccess { created ->
                        _selectedProductId.value = created.id
                        _opState.value = StudioOpState.Success("Created \"${created.title}\"")
                    }
                    .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "Generation failed.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _opState.value = StudioOpState.Error(e.localizedMessage ?: "Generation failed.")
            }
        }
    }

    fun regenerateChapter(
        userId: String,
        product: DigitalProductEntity,
        chapterIndex: Int,
        direction: String
    ) {
        viewModelScope.launch {
            _opState.value = StudioOpState.Loading("Regenerating section ${chapterIndex + 1}...")
            try {
                repo.regenerateProductChapter(userId, product, chapterIndex, direction)
                    .onSuccess { _opState.value = StudioOpState.Success("Section ${chapterIndex + 1} updated.") }
                    .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "Section update failed.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _opState.value = StudioOpState.Error(e.localizedMessage ?: "Section update failed.")
            }
        }
    }

    fun saveProductDetails(
        product: DigitalProductEntity,
        newTitle: String,
        newSubtitle: String,
        newDescription: String,
        newPriceUsd: Double,
        chapters: List<ProductChapter>
    ) {
        viewModelScope.launch {
            repo.saveProductEdits(
                product.copy(
                    title = newTitle.trim().ifBlank { product.title },
                    subtitle = newSubtitle.trim(),
                    description = newDescription.trim(),
                    priceUsd = newPriceUsd.coerceAtLeast(1.0),
                    chaptersJson = repo.serializeChapters(chapters)
                )
            ).onSuccess {
                _opState.value = StudioOpState.Success("Product changes saved.")
            }.onFailure {
                _opState.value = StudioOpState.Error(it.localizedMessage ?: "Save failed.")
            }
        }
    }

    fun saveDesignConfig(product: DigitalProductEntity, config: DesignConfig) {
        viewModelScope.launch {
            repo.saveProductEdits(
                product.copy(designConfigJson = repo.serializeDesignConfig(config))
            ).onSuccess {
                _opState.value = StudioOpState.Success("Cover & layout saved.")
            }.onFailure {
                _opState.value = StudioOpState.Error(it.localizedMessage ?: "Failed to save design.")
            }
        }
    }

    fun generateDesignConcept(userId: String, product: DigitalProductEntity, style: VisualStyle) {
        viewModelScope.launch {
            _opState.value = StudioOpState.Loading("Generating luxury design direction...")
            try {
                repo.generateDesignConcept(userId, product, style)
                    .onSuccess {
                        _latestDesignConcept.value = it
                        _opState.value = StudioOpState.Success("Design concept ready.")
                    }
                    .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "Concept failed.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _opState.value = StudioOpState.Error(e.localizedMessage ?: "Concept failed.")
            }
        }
    }

    fun saveBrandKit(kit: BrandKitEntity) {
        viewModelScope.launch {
            repo.saveBrandKit(kit)
                .onSuccess { _opState.value = StudioOpState.Success("Brand Kit saved across studio.") }
                .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "Brand Kit save failed.") }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repo.deleteProduct(productId)
                .onSuccess {
                    if (_selectedProductId.value == productId) _selectedProductId.value = null
                    _opState.value = StudioOpState.Success("Product deleted.")
                }
                .onFailure {
                    _opState.value = StudioOpState.Error(it.localizedMessage ?: "Delete failed.")
                }
        }
    }

    fun exportPdfToUri(uri: Uri, product: DigitalProductEntity) {
        viewModelScope.launch {
            _opState.value = StudioOpState.Loading("Rendering styled PDF...")
            val chapters = repo.parseChapters(product.chaptersJson)
            val design = repo.parseDesignConfig(product.designConfigJson)
            repo.exporter.exportProductPdfToUri(uri, product, chapters, design)
                .onSuccess { _opState.value = StudioOpState.Success("PDF saved successfully!") }
                .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "PDF export failed.") }
        }
    }

    fun shareProductPdf(product: DigitalProductEntity) {
        viewModelScope.launch {
            _opState.value = StudioOpState.Loading("Preparing PDF share package...")
            val chapters = repo.parseChapters(product.chaptersJson)
            val design = repo.parseDesignConfig(product.designConfigJson)
            repo.exporter.createShareableProductPdf(product, chapters, design)
                .onSuccess { uri ->
                    repo.exporter.launchShareIntent(uri, "application/pdf", "${product.title} (PDF)")
                    _opState.value = StudioOpState.Success("PDF ready to share.")
                }
                .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "PDF share failed.") }
        }
    }

    fun shareProductMarkdown(product: DigitalProductEntity) {
        viewModelScope.launch {
            val md = repo.exporter.buildMarkdownExport(product, repo.parseChapters(product.chaptersJson))
            repo.exporter.shareTextFile("product_${product.id.take(6)}.md", md, "text/markdown")
                .onSuccess { uri ->
                    repo.exporter.launchShareIntent(uri, "text/markdown", "${product.title} (Markdown)")
                    _opState.value = StudioOpState.Success("Markdown exported.")
                }
                .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "Export failed.") }
        }
    }

    fun shareProductHtml(product: DigitalProductEntity) {
        viewModelScope.launch {
            val html = repo.exporter.buildHtmlExport(
                product,
                repo.parseChapters(product.chaptersJson),
                repo.parseDesignConfig(product.designConfigJson)
            )
            repo.exporter.shareTextFile("product_${product.id.take(6)}.html", html, "text/html")
                .onSuccess { uri ->
                    repo.exporter.launchShareIntent(uri, "text/html", "${product.title} (HTML)")
                    _opState.value = StudioOpState.Success("HTML exported.")
                }
                .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "Export failed.") }
        }
    }

    fun generateBusinessBlueprint(userId: String, idea: String, audience: String, brandHint: String) {
        viewModelScope.launch {
            _opState.value = StudioOpState.Loading("Building business blueprint...")
            try {
                repo.generateBusinessBlueprint(userId, idea, audience, brandHint)
                    .onSuccess {
                        _latestBlueprint.value = it
                        _opState.value = StudioOpState.Success("Business Blueprint generated.")
                    }
                    .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "Blueprint failed.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _opState.value = StudioOpState.Error(e.localizedMessage ?: "Blueprint failed.")
            }
        }
    }

    fun toggleLaunchStep(step: LaunchStepEntity) {
        viewModelScope.launch {
            repo.toggleLaunchStep(step)
                .onFailure { _opState.value = StudioOpState.Error(it.localizedMessage ?: "Update failed.") }
        }
    }

    fun clearOpState() {
        _opState.value = StudioOpState.Idle
    }

    companion object {
        fun provideFactory(
            repo: StudioRepository,
            userId: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProductStudioViewModel(repo, userId) }
        }
    }
}
