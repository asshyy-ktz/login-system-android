package com.example.loginsystem.domain.usecase

import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.repository.AuthRepository
import javax.inject.Inject

/** Silently refreshes the session using the stored refresh token (auto-login). */
class RefreshTokenUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): DataResult<AuthSession> = repository.refreshSession()
}
