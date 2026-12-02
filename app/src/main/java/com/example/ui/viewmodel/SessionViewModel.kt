package com.example.ui.viewmodel

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.StudioDefaults
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.extractFirestoreRootError
import com.example.data.firebase.signOutFromFirebase
import com.example.data.local.AiUsageLogEntity
import com.example.data.local.AnnouncementEntity
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.repository.StudioRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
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

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Error(val message: String) : AuthUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModel(private val repo: StudioRepository) : ViewModel() {

    val isLiveAiConnected: Boolean = repo.aiRepository.isLiveAiConnected

    val firebaseUser: StateFlow<FirebaseUser?> = Firebase.auth.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, Firebase.auth.currentUser)

    val currentUserId: StateFlow<String?> = firebaseUser
        .map { it?.uid }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, Firebase.auth.currentUser?.uid)

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _profileLoadError = MutableStateFlow<String?>(null)
    val profileLoadError: StateFlow<String?> = _profileLoadError.asStateFlow()

    val currentUser: StateFlow<UserAccountEntity?> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(null)
            } else {
                repo.observeUser(uid).catch { e ->
                    val root = extractFirestoreRootError(e)
                    _profileLoadError.value = root.localizedMessage ?: "Unable to load profile."
                    emit(null)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val themeMode: StateFlow<String> = repo.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "SYSTEM")

    val plans: StateFlow<List<MembershipPlanEntity>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(StudioDefaults.defaultPlans)
            } else {
                repo.plans.catch { e ->
                    val root = extractFirestoreRootError(e)
                    _statusMessage.value = root.localizedMessage ?: "Failed to sync membership plans."
                    emit(StudioDefaults.defaultPlans)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioDefaults.defaultPlans)

    val announcements: StateFlow<List<AnnouncementEntity>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repo.announcements.catch { e ->
                    val root = extractFirestoreRootError(e)
                    _statusMessage.value = root.localizedMessage ?: "Failed to load announcements."
                    emit(emptyList())
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userUsageLogs: StateFlow<List<AiUsageLogEntity>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repo.observeUserUsageLogs(uid).catch { e ->
                    val root = extractFirestoreRootError(e)
                    _statusMessage.value = root.localizedMessage ?: "Failed to load AI usage logs."
                    emit(emptyList())
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTickets: StateFlow<List<SupportTicketEntity>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repo.observeUserTickets(uid).catch { e ->
                    val root = extractFirestoreRootError(e)
                    _statusMessage.value = root.localizedMessage ?: "Failed to load support tickets."
                    emit(emptyList())
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            firebaseUser.collect { fbUser ->
                if (fbUser != null) {
                    syncSignedInProfile(fbUser)
                } else {
                    _profileLoadError.value = null
                }
            }
        }
    }

    fun onGoogleAuthSuccess(fbUser: FirebaseUser) {
        viewModelScope.launch {
            syncSignedInProfile(fbUser)
        }
    }

    fun onGoogleAuthError(message: String) {
        _authState.value = AuthUiState.Error(message)
    }

    fun retryProfileSync() {
        val fbUser = Firebase.auth.currentUser ?: return
        viewModelScope.launch {
            syncSignedInProfile(fbUser)
        }
    }

    private suspend fun syncSignedInProfile(fbUser: FirebaseUser) {
        _authState.value = AuthUiState.Loading
        _profileLoadError.value = null
        try {
            repo.ensureSignedInProfile(
                uid = fbUser.uid,
                email = fbUser.email.orEmpty(),
                displayName = fbUser.displayName.orEmpty(),
                isEmailVerified = fbUser.isEmailVerified
            ).onSuccess { account ->
                if (account.isSuspended) {
                    _profileLoadError.value = "This account is currently suspended by the Platform Owner."
                }
                _authState.value = AuthUiState.Idle
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Failed to initialize creator profile."
                _profileLoadError.value = msg
                _authState.value = AuthUiState.Error(msg)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Failed to initialize creator profile."
            _profileLoadError.value = msg
            _authState.value = AuthUiState.Error(msg)
        }
    }

    fun signOut(context: Context) {
        val credentialManager = CredentialManager.create(context)
        signOutFromFirebase(
            credentialManager = credentialManager,
            scope = viewModelScope,
            onSignOutComplete = {
                _authState.value = AuthUiState.Idle
                _profileLoadError.value = null
            }
        )
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { repo.prefs.setThemeMode(mode) }
    }

    fun switchMembership(tierKey: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            repo.switchMembershipPlan(uid, tierKey)
                .onSuccess { _statusMessage.value = "Membership updated to ${tierKey.replace('_', ' ')}." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Unable to switch plan." }
        }
    }

    fun submitTicket(subject: String, details: String) {
        val user = currentUser.value ?: return
        if (subject.isBlank() || details.isBlank()) {
            _statusMessage.value = "Please enter both a subject and details."
            return
        }
        viewModelScope.launch {
            repo.submitSupportTicket(user.id, user.email, subject, details)
                .onSuccess { _statusMessage.value = "Support ticket submitted to Platform Owner." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to submit ticket." }
        }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun clearAuthError() {
        if (_authState.value is AuthUiState.Error) _authState.value = AuthUiState.Idle
    }

    companion object {
        fun provideFactory(repo: StudioRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { SessionViewModel(repo) }
        }
    }
}
