package com.example.loginsystem.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.UiText
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.core.util.toUiText
import com.example.loginsystem.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: UiText? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val status: RegisterStatus = RegisterStatus.Idle,
) {
    val isLoading: Boolean get() = status == RegisterStatus.Loading
    val errorMessage: UiText? get() = (status as? RegisterStatus.Error)?.message
}

sealed interface RegisterStatus {
    data object Idle : RegisterStatus
    data object Loading : RegisterStatus
    data class Error(val message: UiText) : RegisterStatus
}

sealed interface RegisterEvent {
    data object NavigateHome : RegisterEvent
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onNameChange(value: String) = _uiState.update {
        it.copy(name = value, nameError = null, status = RegisterStatus.Idle)
    }

    fun onEmailChange(value: String) = _uiState.update {
        it.copy(email = value, emailError = null, status = RegisterStatus.Idle)
    }

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(password = value, passwordError = null, status = RegisterStatus.Idle)
    }

    fun onConfirmPasswordChange(value: String) = _uiState.update {
        it.copy(confirmPassword = value, confirmPasswordError = null, status = RegisterStatus.Idle)
    }

    fun onSubmit() {
        val s = _uiState.value
        val nameError = Validators.validateName(s.name).errorOrNull?.toUiText()
        val emailError = Validators.validateEmail(s.email).errorOrNull?.toUiText()
        val passwordError = Validators.validatePassword(s.password).errorOrNull?.toUiText()
        val confirmError = Validators
            .validatePasswordConfirmation(s.password, s.confirmPassword).errorOrNull?.toUiText()

        if (nameError != null || emailError != null || passwordError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                )
            }
            return
        }

        _uiState.update { it.copy(status = RegisterStatus.Loading) }
        viewModelScope.launch {
            when (val result = registerUseCase(s.name, s.email, s.password, s.confirmPassword)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(status = RegisterStatus.Idle) }
                    _events.send(RegisterEvent.NavigateHome)
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(status = RegisterStatus.Error(result.error.toUiText()))
                }
            }
        }
    }
}
