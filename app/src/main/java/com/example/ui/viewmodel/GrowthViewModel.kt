package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.extractFirestoreRootError
import com.example.data.local.CoachGoalEntity
import com.example.data.local.CoachMessageEntity
import com.example.data.local.DigitalProductEntity
import com.example.data.local.MarketingAssetEntity
import com.example.data.model.MarketingSpecialist
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GrowthViewModel(
    private val repo: StudioRepository,
    private val userId: String
) : ViewModel() {

    private val _preselectedProductId = MutableStateFlow<String?>(null)
    val preselectedProductId: StateFlow<String?> = _preselectedProductId.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val marketingAssets: StateFlow<List<MarketingAssetEntity>> = repo.observeMarketingAssets(userId)
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to load marketing assets."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val coachMessages: StateFlow<List<CoachMessageEntity>> = repo.observeCoachMessages(userId)
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to load coach history."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val coachGoals: StateFlow<List<CoachGoalEntity>> = repo.observeCoachGoals(userId)
        .catch { e ->
            _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Failed to load coach goals."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setPreselectedProduct(productId: String?) {
        _preselectedProductId.value = productId
    }

    fun generateMarketingPack(
        userId: String,
        specialist: MarketingSpecialist,
        product: DigitalProductEntity
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repo.generateMarketingAsset(userId, specialist, product)
                    .onSuccess { _statusMessage.value = "${specialist.title} campaign generated." }
                    .onFailure { _statusMessage.value = it.localizedMessage ?: "Campaign generation failed." }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun deleteAsset(id: String) {
        viewModelScope.launch {
            repo.deleteMarketingAsset(userId, id)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete asset." }
        }
    }

    fun sendCoachMessage(
        userId: String,
        creatorName: String,
        text: String,
        productCount: Int,
        publishedCount: Int
    ) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repo.sendCoachMessage(userId, creatorName, text, productCount, publishedCount)
                    .onFailure { _statusMessage.value = it.localizedMessage ?: "Coach reply failed." }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun toggleGoal(goal: CoachGoalEntity) {
        viewModelScope.launch {
            repo.toggleCoachGoal(goal)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update goal." }
        }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    companion object {
        fun provideFactory(
            repo: StudioRepository,
            userId: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { GrowthViewModel(repo, userId) }
        }
    }
}
