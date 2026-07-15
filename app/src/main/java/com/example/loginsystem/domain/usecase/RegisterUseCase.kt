package com.example.loginsystem.domain.usecase

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.repository.AuthRepository
import javax.inject.Inject

/** Validates the registration form then delegates to the repository. */
class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): DataResult<AuthSession> {
        if (!Validators.validateName(name).isValid) {
            return DataResult.Error(AppError.Validation("Name is required"))
        }
        if (!Validators.validateEmail(email).isValid) {
            return DataResult.Error(AppError.Validation("Invalid email"))
        }
        if (!Validators.validatePassword(password).isValid) {
            return DataResult.Error(AppError.Validation("Invalid password"))
        }
        if (!Validators.validatePasswordConfirmation(password, confirmPassword).isValid) {
            return DataResult.Error(AppError.Validation("Passwords do not match"))
        }
        return repository.register(name.trim(), email.trim(), password)
    }
}
