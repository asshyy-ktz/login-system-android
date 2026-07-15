package com.example.loginsystem.domain.usecase

import com.example.loginsystem.domain.model.User
import com.example.loginsystem.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Streams the currently signed-in user (or null) for reactive UI. */
class ObserveAuthStateUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke(): Flow<User?> = repository.currentUser
}
