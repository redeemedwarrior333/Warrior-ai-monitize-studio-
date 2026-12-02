package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.StudioDefaults
import com.example.data.firebase.extractFirestoreRootError
import com.example.data.local.AiUsageLogEntity
import com.example.data.local.DigitalProductEntity
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.OrderEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.UserRole
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    private val repo: StudioRepository,
    currentUserFlow: StateFlow<UserAccountEntity?>
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val isAdminFlow = currentUserFlow
        .map { it?.role == UserRole.ADMIN.name }
        .distinctUntilChanged()

    val allUsers: StateFlow<List<UserAccountEntity>> = isAdminFlow
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(emptyList())
            else repo.allUsers.catch { e ->
                _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Unable to list users."
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<DigitalProductEntity>> = isAdminFlow
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(emptyList())
            else repo.allProducts.catch { e ->
                _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Unable to list products."
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = isAdminFlow
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(emptyList())
            else repo.allOrders.catch { e ->
                _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Unable to list orders."
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsageLogs: StateFlow<List<AiUsageLogEntity>> = isAdminFlow
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(emptyList())
            else repo.allUsageLogs.catch { e ->
                _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Unable to list usage logs."
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTickets: StateFlow<List<SupportTicketEntity>> = isAdminFlow
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(emptyList())
            else repo.allTickets.catch { e ->
                _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Unable to list support tickets."
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plans: StateFlow<List<MembershipPlanEntity>> = isAdminFlow
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(emptyList())
            else repo.plans.catch { e ->
                _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Unable to load plans."
                emit(StudioDefaults.defaultPlans)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enabledMarketplaces: StateFlow<Set<String>> = isAdminFlow
        .flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(StudioDefaults.defaultMarketplaces)
            else repo.enabledMarketplaces.catch { e ->
                _statusMessage.value = extractFirestoreRootError(e).localizedMessage ?: "Unable to load marketplaces."
                emit(StudioDefaults.defaultMarketplaces)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioDefaults.defaultMarketplaces)

    fun adjustCredits(userId: String, delta: Int) {
        viewModelScope.launch {
            repo.adminAdjustUserCredits(userId, delta)
                .onSuccess {
                    _statusMessage.value = "Updated user credits (${if (delta >= 0) "+$delta" else "$delta"})."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to adjust credits."
                }
        }
    }

    fun toggleUserRole(user: UserAccountEntity) {
        val next = if (user.role == UserRole.ADMIN.name) UserRole.CREATOR else UserRole.ADMIN
        viewModelScope.launch {
            repo.adminSetUserRole(user.id, next)
                .onSuccess { _statusMessage.value = "${user.fullName} role set to ${next.name}." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update role." }
        }
    }

    fun toggleSuspendUser(user: UserAccountEntity) {
        viewModelScope.launch {
            repo.adminSetUserSuspended(user.id, !user.isSuspended)
                .onSuccess {
                    _statusMessage.value = if (!user.isSuspended) "Account suspended." else "Account reactivated."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to update suspension."
                }
        }
    }

    fun updatePlan(plan: MembershipPlanEntity) {
        viewModelScope.launch {
            repo.adminSavePlan(plan)
                .onSuccess { _statusMessage.value = "Updated ${plan.displayName} settings." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save plan." }
        }
    }

    fun moderateProduct(productId: String, status: String) {
        viewModelScope.launch {
            repo.adminUpdateProductModeration(productId, status)
                .onSuccess { _statusMessage.value = "Product moderation status: $status." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Moderation update failed." }
        }
    }

    fun setMarketplaceEnabled(platformKey: String, enabled: Boolean) {
        viewModelScope.launch {
            repo.adminSetMarketplaceEnabled(platformKey, enabled)
                .onSuccess {
                    _statusMessage.value = "$platformKey ${if (enabled) "enabled" else "disabled"} platform-wide."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to update marketplace availability."
                }
        }
    }

    fun postAnnouncement(title: String, message: String) {
        if (title.isBlank() || message.isBlank()) return
        viewModelScope.launch {
            repo.adminPostAnnouncement(title, message)
                .onSuccess { _statusMessage.value = "Platform announcement published." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to publish announcement." }
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            repo.adminDeleteAnnouncement(id)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to remove announcement." }
        }
    }

    fun resolveTicket(ticket: SupportTicketEntity, reply: String) {
        viewModelScope.launch {
            repo.adminResolveTicket(ticket, reply.ifBlank { "Resolved by Platform Owner." })
                .onSuccess { _statusMessage.value = "Support ticket marked resolved." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to resolve ticket." }
        }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    companion object {
        fun provideFactory(
            repo: StudioRepository,
            currentUserFlow: StateFlow<UserAccountEntity?>
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { AdminViewModel(repo, currentUserFlow) }
        }
    }
}
