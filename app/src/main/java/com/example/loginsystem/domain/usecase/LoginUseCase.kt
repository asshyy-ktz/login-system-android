package com.example.loginsystem.domain.usecase

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.core.util.Validators
import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.repository.AuthRepository
import javax.inject.Inject

/** Validates credentials then delegates to the repository for email/password login. */
class LoginUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        rememberMe: Boolean,
    ): DataResult<AuthSession> {
        val emailResult = Validators.validateEmail(email)
        if (!emailResult.isValid) {
            return DataResult.Error(AppError.Validation("Invalid email"))
        }
        val passwordResult = Validators.validatePassword(password)
        if (!passwordResult.isValid) {
            return DataResult.Error(AppError.Validation("Invalid password"))
        }
        return repository.login(email.trim(), password, rememberMe)
    }
}
