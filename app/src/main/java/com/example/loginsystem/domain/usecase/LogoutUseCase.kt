package com.example.loginsystem.domain.usecase

import com.example.loginsystem.domain.repository.AuthRepository
import javax.inject.Inject

/** Clears local session state (tokens, cached user). */
class LogoutUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() = repository.logout()
}
