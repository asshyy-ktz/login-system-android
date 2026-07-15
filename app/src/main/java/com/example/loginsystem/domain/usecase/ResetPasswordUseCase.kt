package com.example.loginsystem.domain.usecase

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.domain.repository.AuthRepository
import javax.inject.Inject

/** Completes a password reset from a deep-link token. */
class ResetPasswordUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        token: String,
        newPassword: String,
        confirmPassword: String,
    ): DataResult<Unit> {
        if (token.isBlank()) {
            return DataResult.Error(AppError.Validation("Missing reset token"))
        }
        if (!Validators.validatePassword(newPassword).isValid) {
            return DataResult.Error(AppError.Validation("Invalid password"))
        }
        if (!Validators.validatePasswordConfirmation(newPassword, confirmPassword).isValid) {
            return DataResult.Error(AppError.Validation("Passwords do not match"))
        }
        return repository.resetPassword(token, newPassword)
    }
}
