package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.StudioDefaults
import com.example.data.firebase.extractFirestoreRootError
import com.example.data.local.DigitalProductEntity
import com.example.data.local.DiscountCodeEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PublishingRecordEntity
import com.example.data.local.StorefrontEntity
import com.example.data.model.MarketplaceCredentials
import com.example.data.model.MarketplacePlatform
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CommerceViewModel(
    private val repo: StudioRepository,
    private val userId: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _pendingStripeUrl = MutableStateFlow<String?>(null)
    val pendingStripeUrl: StateFlow<String?> = _pendingStripeUrl.asStateFlow()

    val storefronts: StateFlow<List<StorefrontEntity>> = repo.observeStorefronts(userId)
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to sync storefronts."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val discounts: StateFlow<List<DiscountCodeEntity>> = repo.observeDiscounts(userId)
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to sync discounts."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repo.observeUserOrders(userId)
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to sync orders."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> = repo.observeExpenses(userId)
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to sync expenses."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishingRecords: StateFlow<List<PublishingRecordEntity>> = repo.observePublishingRecords(userId)
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to sync publishing logs."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val credentials: StateFlow<MarketplaceCredentials> = repo.credentials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MarketplaceCredentials())

    val enabledMarketplaces: StateFlow<Set<String>> = repo.enabledMarketplaces
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to sync marketplace config."
            emit(StudioDefaults.defaultMarketplaces)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioDefaults.defaultMarketplaces)

    fun saveCredentials(creds: MarketplaceCredentials) {
        viewModelScope.launch {
            repo.prefs.saveCredentials(creds)
            _statusMessage.value = "API credentials saved on this device."
        }
    }

    fun saveStorefront(storefront: StorefrontEntity) {
        viewModelScope.launch {
            repo.saveStorefront(storefront)
                .onSuccess { _statusMessage.value = "Storefront customization saved." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Storefront save failed." }
        }
    }

    fun addStorefront(userId: String, name: String, bio: String) {
        viewModelScope.launch {
            repo.createStorefront(userId, name, bio)
                .onSuccess { _statusMessage.value = "Created new storefront \"$name\"." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to create storefront." }
        }
    }

    fun toggleProductListing(product: DigitalProductEntity, collection: String, priceUsd: Double) {
        viewModelScope.launch {
            repo.saveProductEdits(
                product.copy(
                    isListedInStore = !product.isListedInStore,
                    storefrontCollection = collection.ifBlank { product.storefrontCollection },
                    priceUsd = priceUsd.coerceAtLeast(1.0)
                )
            ).onSuccess {
                _statusMessage.value = if (!product.isListedInStore) {
                    "\"${product.title}\" is now live on your storefront."
                } else {
                    "\"${product.title}\" moved to draft."
                }
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Listing update failed."
            }
        }
    }

    fun addDiscountCode(userId: String, code: String, percentOff: Int) {
        viewModelScope.launch {
            repo.addDiscountCode(userId, code, percentOff)
                .onSuccess { _statusMessage.value = "Discount code ${code.uppercase()} created." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to create discount code." }
        }
    }

    fun toggleDiscount(discount: DiscountCodeEntity) {
        viewModelScope.launch {
            repo.toggleDiscountCode(userId, discount)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update discount code." }
        }
    }

    fun createOrder(
        userId: String,
        product: DigitalProductEntity,
        customerName: String,
        customerEmail: String,
        discountCode: String,
        useStripe: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val creds = credentials.value
                repo.processStorefrontOrder(
                    userId = userId,
                    product = product,
                    customerName = customerName,
                    customerEmail = customerEmail,
                    discountCodeInput = discountCode,
                    useStripeCheckout = useStripe,
                    stripeSecretKey = creds.stripeSecretKey
                ).onSuccess { (order, stripeResult) ->
                    if (stripeResult?.checkoutUrl?.isNotBlank() == true) {
                        _pendingStripeUrl.value = stripeResult.checkoutUrl
                    }
                    _statusMessage.value = "Order ${order.receiptNumber} recorded ($${String.format("%.2f", order.totalUsd)})."
                }.onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Checkout failed."
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun exportReceiptPdf(order: OrderEntity) {
        viewModelScope.launch {
            repo.exporter.createShareableReceiptPdf(order)
                .onSuccess { uri ->
                    repo.exporter.launchShareIntent(uri, "application/pdf", "Receipt ${order.receiptNumber}")
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Receipt export failed." }
        }
    }

    fun publishToMarketplace(
        userId: String,
        platform: MarketplacePlatform,
        product: DigitalProductEntity
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repo.publishToMarketplace(userId, platform, product, credentials.value)
                _statusMessage.value = res.message
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun exportListingPackage(userId: String, platform: MarketplacePlatform, product: DigitalProductEntity) {
        viewModelScope.launch {
            val chapters = repo.parseChapters(product.chaptersJson)
            val txt = repo.exporter.buildListingPackageText(platform, product, chapters)
            repo.recordManualPackageExport(userId, platform, product)
            repo.exporter.shareTextFile(
                "listing_${platform.name.lowercase()}_${product.id.take(6)}.txt",
                txt,
                "text/plain"
            ).onSuccess { uri ->
                repo.exporter.launchShareIntent(uri, "text/plain", "${platform.displayName} Listing Package")
                _statusMessage.value = "Listing Package exported for ${platform.displayName}."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Export failed."
            }
        }
    }

    fun addExpense(userId: String, title: String, category: String, amountUsd: Double) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.addExpense(userId, title, category, amountUsd)
                .onSuccess { _statusMessage.value = "Expense logged." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to log expense." }
        }
    }

    fun deleteExpense(id: String) {
        viewModelScope.launch {
            repo.deleteExpense(userId, id)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Delete failed." }
        }
    }

    fun clearStripeUrl() {
        _pendingStripeUrl.value = null
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    companion object {
        fun provideFactory(
            repo: StudioRepository,
            userId: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { CommerceViewModel(repo, userId) }
        }
    }
}
