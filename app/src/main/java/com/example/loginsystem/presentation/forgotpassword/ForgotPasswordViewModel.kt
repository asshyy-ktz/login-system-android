package com.example.loginsystem.presentation.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.UiText
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.core.util.toUiText
import com.example.loginsystem.domain.usecase.ForgotPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: UiText? = null,
    val status: ForgotPasswordStatus = ForgotPasswordStatus.Idle,
) {
    val isLoading: Boolean get() = status == ForgotPasswordStatus.Loading
    val isEmailSent: Boolean get() = status == ForgotPasswordStatus.Sent
    val errorMessage: UiText? get() = (status as? ForgotPasswordStatus.Error)?.message
}

sealed interface ForgotPasswordStatus {
    data object Idle : ForgotPasswordStatus
    data object Loading : ForgotPasswordStatus
    data object Sent : ForgotPasswordStatus
    data class Error(val message: UiText) : ForgotPasswordStatus
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update {
        it.copy(email = value, emailError = null, status = ForgotPasswordStatus.Idle)
    }

    fun onSubmit() {
        val emailError = Validators.validateEmail(_uiState.value.email).errorOrNull?.toUiText()
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError) }
            return
        }
        _uiState.update { it.copy(status = ForgotPasswordStatus.Loading) }
        viewModelScope.launch {
            when (val result = forgotPasswordUseCase(_uiState.value.email)) {
                is DataResult.Success -> _uiState.update { it.copy(status = ForgotPasswordStatus.Sent) }
                is DataResult.Error -> _uiState.update {
                    it.copy(status = ForgotPasswordStatus.Error(result.error.toUiText()))
                }
            }
        }
    }
}
