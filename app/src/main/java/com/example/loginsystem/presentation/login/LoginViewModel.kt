package com.example.loginsystem.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.UiText
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.core.util.toUiText
import com.example.loginsystem.domain.usecase.GoogleSignInUseCase
import com.example.loginsystem.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Per-screen UI state for the login form. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = false,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val status: LoginStatus = LoginStatus.Idle,
) {
    val isLoading: Boolean get() = status == LoginStatus.Loading
    val errorMessage: UiText? get() = (status as? LoginStatus.Error)?.message
}

sealed interface LoginStatus {
    data object Idle : LoginStatus
    data object Loading : LoginStatus
    data class Error(val message: UiText) : LoginStatus
}

/** One-shot navigation/side-effect events. */
sealed interface LoginEvent {
    data object NavigateHome : LoginEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, status = LoginStatus.Idle) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, status = LoginStatus.Idle) }
    }

    fun onRememberMeChange(value: Boolean) {
        _uiState.update { it.copy(rememberMe = value) }
    }

    fun onSubmit() {
        val state = _uiState.value
        val emailError = Validators.validateEmail(state.email).errorOrNull?.toUiText()
        val passwordError = Validators.validatePassword(state.password).errorOrNull?.toUiText()
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _uiState.update { it.copy(status = LoginStatus.Loading) }
        viewModelScope.launch {
            when (val result = loginUseCase(state.email, state.password, state.rememberMe)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(status = LoginStatus.Idle) }
                    _events.send(LoginEvent.NavigateHome)
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(status = LoginStatus.Error(result.error.toUiText()))
                }
            }
        }
    }

    /** Called when the Credential Manager account-picker is shown. */
    fun onGoogleFlowStarted() {
        _uiState.update { it.copy(status = LoginStatus.Loading) }
    }

    /** Called by the UI once Credential Manager returns a Google ID token. */
    fun onGoogleIdToken(idToken: String) {
        _uiState.update { it.copy(status = LoginStatus.Loading) }
        viewModelScope.launch {
            when (val result = googleSignInUseCase(idToken)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(status = LoginStatus.Idle) }
                    _events.send(LoginEvent.NavigateHome)
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(status = LoginStatus.Error(result.error.toUiText()))
                }
            }
        }
    }

    fun onGoogleError(message: UiText) {
        _uiState.update { it.copy(status = LoginStatus.Error(message)) }
    }

    fun onGoogleCancelled() {
        _uiState.update { it.copy(status = LoginStatus.Idle) }
    }
}
