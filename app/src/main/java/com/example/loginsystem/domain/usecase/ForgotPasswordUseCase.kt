package com.example.loginsystem.domain.usecase

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.domain.repository.AuthRepository
import javax.inject.Inject

/** Requests a password-reset email after validating the address. */
class ForgotPasswordUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String): DataResult<Unit> {
        if (!Validators.validateEmail(email).isValid) {
            return DataResult.Error(AppError.Validation("Invalid email"))
        }
        return repository.forgotPassword(email.trim())
    }
}
