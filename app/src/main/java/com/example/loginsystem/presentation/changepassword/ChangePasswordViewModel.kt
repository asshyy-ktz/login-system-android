package com.example.loginsystem.presentation.changepassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.UiText
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.core.util.toUiText
import com.example.loginsystem.domain.usecase.ChangePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val newPasswordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val status: ChangePasswordStatus = ChangePasswordStatus.Idle,
) {
    val isLoading: Boolean get() = status == ChangePasswordStatus.Loading
    val isDone: Boolean get() = status == ChangePasswordStatus.Success
    val errorMessage: UiText? get() = (status as? ChangePasswordStatus.Error)?.message
}

sealed interface ChangePasswordStatus {
    data object Idle : ChangePasswordStatus
    data object Loading : ChangePasswordStatus
    data object Success : ChangePasswordStatus
    data class Error(val message: UiText) : ChangePasswordStatus
}

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val changePasswordUseCase: ChangePasswordUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    fun onCurrentChange(value: String) = _uiState.update {
        it.copy(currentPassword = value, status = ChangePasswordStatus.Idle)
    }

    fun onNewChange(value: String) = _uiState.update {
        it.copy(newPassword = value, newPasswordError = null, status = ChangePasswordStatus.Idle)
    }

    fun onConfirmChange(value: String) = _uiState.update {
        it.copy(confirmPassword = value, confirmPasswordError = null, status = ChangePasswordStatus.Idle)
    }

    fun onSubmit() {
        val s = _uiState.value
        val newError = Validators.validatePassword(s.newPassword).errorOrNull?.toUiText()
        val confirmError = Validators
            .validatePasswordConfirmation(s.newPassword, s.confirmPassword).errorOrNull?.toUiText()
        if (newError != null || confirmError != null) {
            _uiState.update { it.copy(newPasswordError = newError, confirmPasswordError = confirmError) }
            return
        }

        _uiState.update { it.copy(status = ChangePasswordStatus.Loading) }
        viewModelScope.launch {
            when (val result = changePasswordUseCase(s.currentPassword, s.newPassword, s.confirmPassword)) {
                is DataResult.Success -> _uiState.update { it.copy(status = ChangePasswordStatus.Success) }
                is DataResult.Error -> _uiState.update {
                    it.copy(status = ChangePasswordStatus.Error(result.error.toUiText()))
                }
            }
        }
    }
}
