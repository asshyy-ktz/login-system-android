package com.example.loginsystem.presentation.resetpassword

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.UiText
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.core.util.toUiText
import com.example.loginsystem.domain.usecase.ResetPasswordUseCase
import com.example.loginsystem.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResetPasswordUiState(
    val password: String = "",
    val confirmPassword: String = "",
    val passwordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val status: ResetPasswordStatus = ResetPasswordStatus.Idle,
    val hasToken: Boolean = true,
) {
    val isLoading: Boolean get() = status == ResetPasswordStatus.Loading
    val isDone: Boolean get() = status == ResetPasswordStatus.Success
    val errorMessage: UiText? get() = (status as? ResetPasswordStatus.Error)?.message
}

sealed interface ResetPasswordStatus {
    data object Idle : ResetPasswordStatus
    data object Loading : ResetPasswordStatus
    data object Success : ResetPasswordStatus
    data class Error(val message: UiText) : ResetPasswordStatus
}

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val resetPasswordUseCase: ResetPasswordUseCase,
) : ViewModel() {

    private val token: String = savedStateHandle[Routes.ARG_RESET_TOKEN] ?: ""

    private val _uiState = MutableStateFlow(ResetPasswordUiState(hasToken = token.isNotBlank()))
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(password = value, passwordError = null, status = ResetPasswordStatus.Idle)
    }

    fun onConfirmPasswordChange(value: String) = _uiState.update {
        it.copy(confirmPassword = value, confirmPasswordError = null, status = ResetPasswordStatus.Idle)
    }

    fun onSubmit() {
        val s = _uiState.value
        val passwordError = Validators.validatePassword(s.password).errorOrNull?.toUiText()
        val confirmError = Validators
            .validatePasswordConfirmation(s.password, s.confirmPassword).errorOrNull?.toUiText()
        if (passwordError != null || confirmError != null) {
            _uiState.update {
                it.copy(passwordError = passwordError, confirmPasswordError = confirmError)
            }
            return
        }

        _uiState.update { it.copy(status = ResetPasswordStatus.Loading) }
        viewModelScope.launch {
            when (val result = resetPasswordUseCase(token, s.password, s.confirmPassword)) {
                is DataResult.Success -> _uiState.update { it.copy(status = ResetPasswordStatus.Success) }
                is DataResult.Error -> _uiState.update {
                    it.copy(status = ResetPasswordStatus.Error(result.error.toUiText()))
                }
            }
        }
    }
}
