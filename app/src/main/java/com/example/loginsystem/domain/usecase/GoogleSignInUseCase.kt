package com.example.loginsystem.domain.usecase

import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.domain.model.AuthSession
import com.example.loginsystem.domain.repository.AuthRepository
import javax.inject.Inject

/** Exchanges a Google ID token (from Credential Manager) for an app session. */
class GoogleSignInUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(idToken: String): DataResult<AuthSession> =
        repository.loginWithGoogle(idToken)
}
