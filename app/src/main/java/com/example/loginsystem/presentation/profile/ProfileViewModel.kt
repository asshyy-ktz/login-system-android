package com.example.loginsystem.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.UiText
import com.example.loginsystem.core.util.toUiText
import com.example.loginsystem.domain.usecase.DeleteAccountUseCase
import com.example.loginsystem.domain.usecase.ObserveAuthStateUseCase
import com.example.loginsystem.domain.usecase.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val pendingAvatar: ByteArray? = null,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val message: UiText? = null,
) {
    val hasPendingAvatar: Boolean get() = pendingAvatar != null

    // ByteArray breaks generated equals/hashCode; provide explicit ones.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ProfileUiState) return false
        return name == other.name &&
            email == other.email &&
            avatarUrl == other.avatarUrl &&
            pendingAvatar.contentEqualsOrBothNull(other.pendingAvatar) &&
            isSaving == other.isSaving &&
            isDeleting == other.isDeleting &&
            message == other.message
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + email.hashCode()
        result = 31 * result + (avatarUrl?.hashCode() ?: 0)
        result = 31 * result + (pendingAvatar?.contentHashCode() ?: 0)
        result = 31 * result + isSaving.hashCode()
        result = 31 * result + isDeleting.hashCode()
        result = 31 * result + (message?.hashCode() ?: 0)
        return result
    }
}

private fun ByteArray?.contentEqualsOrBothNull(other: ByteArray?): Boolean =
    if (this == null || other == null) this == null && other == null else this.contentEquals(other)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var seeded = false

    init {
        observeAuthState()
            .onEach { user ->
                if (user != null && !seeded) {
                    seeded = true
                    _uiState.update {
                        it.copy(name = user.name, email = user.email, avatarUrl = user.avatarUrl)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, message = null) }

    fun onAvatarPicked(bytes: ByteArray) = _uiState.update { it.copy(pendingAvatar = bytes) }

    fun save() {
        val s = _uiState.value
        _uiState.update { it.copy(isSaving = true, message = null) }
        viewModelScope.launch {
            when (val result = updateProfileUseCase(s.name, s.pendingAvatar)) {
                is DataResult.Success -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        pendingAvatar = null,
                        avatarUrl = result.data.avatarUrl ?: it.avatarUrl,
                        name = result.data.name,
                    )
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(isSaving = false, message = result.error.toUiText())
                }
            }
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        _uiState.update { it.copy(isDeleting = true, message = null) }
        viewModelScope.launch {
            when (val result = deleteAccountUseCase()) {
                is DataResult.Success -> onDeleted()
                is DataResult.Error -> _uiState.update {
                    it.copy(isDeleting = false, message = result.error.toUiText())
                }
            }
        }
    }
}
