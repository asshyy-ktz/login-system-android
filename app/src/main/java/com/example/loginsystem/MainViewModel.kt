package com.example.loginsystem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginsystem.core.network.SessionExpiredNotifier
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.data.local.UserPreferences
import com.example.loginsystem.domain.repository.AuthRepository
import com.example.loginsystem.domain.usecase.RefreshTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Startup state: decides the first destination (onboarding / login / home) by
 * attempting a silent token refresh, and owns app-wide session-expiry routing
 * and theme preference.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val refreshTokenUseCase: RefreshTokenUseCase,
    private val userPreferences: UserPreferences,
    sessionExpiredNotifier: SessionExpiredNotifier,
) : ViewModel() {

    private val _startState = MutableStateFlow<StartupState>(StartupState.Loading)
    val startState: StateFlow<StartupState> = _startState.asStateFlow()

    /** Emits Unit whenever the session expired and the app must return to login. */
    val sessionExpired = sessionExpiredNotifier.events

    val darkTheme: StateFlow<Boolean?> = userPreferences.darkTheme
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val biometricEnabled: StateFlow<Boolean> = userPreferences.biometricEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        sessionExpiredNotifier.events
            .onEach {
                repository.logout()
                _startState.value = StartupState.RequiresAuth
            }
            .launchIn(viewModelScope)
        resolveStartDestination()
    }

    private fun resolveStartDestination() {
        viewModelScope.launch {
            val onboardingDone = userPreferences.onboardingCompletedOnce()
            if (!onboardingDone) {
                _startState.value = StartupState.Onboarding
                return@launch
            }
            _startState.value = if (repository.hasValidSession()) {
                when (refreshTokenUseCase()) {
                    is DataResult.Success -> StartupState.Authenticated
                    is DataResult.Error -> StartupState.RequiresAuth
                }
            } else {
                StartupState.RequiresAuth
            }
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { userPreferences.setDarkTheme(enabled) }
    }
}

sealed interface StartupState {
    data object Loading : StartupState
    data object Onboarding : StartupState
    data object RequiresAuth : StartupState
    data object Authenticated : StartupState
}
