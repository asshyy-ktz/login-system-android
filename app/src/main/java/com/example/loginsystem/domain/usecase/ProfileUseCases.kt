package com.example.loginsystem.domain.usecase

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.domain.model.User
import com.example.loginsystem.domain.repository.AuthRepository
import javax.inject.Inject

/** Updates display name and (optionally) avatar image bytes. */
class UpdateProfileUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(name: String, avatarBytes: ByteArray?): DataResult<User> {
        if (!Validators.validateName(name).isValid) {
            return DataResult.Error(AppError.Validation("Name is required"))
        }
        return repository.updateProfile(name.trim(), avatarBytes)
    }
}

/** Changes the account password. */
class ChangePasswordUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
    ): DataResult<Unit> {
        if (currentPassword.isEmpty()) {
            return DataResult.Error(AppError.Validation("Enter your current password"))
        }
        if (!Validators.validatePassword(newPassword).isValid) {
            return DataResult.Error(AppError.Validation("Invalid password"))
        }
        if (!Validators.validatePasswordConfirmation(newPassword, confirmPassword).isValid) {
            return DataResult.Error(AppError.Validation("Passwords do not match"))
        }
        return repository.changePassword(currentPassword, newPassword)
    }
}

/** Permanently deletes the account. */
class DeleteAccountUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): DataResult<Unit> = repository.deleteAccount()
}
