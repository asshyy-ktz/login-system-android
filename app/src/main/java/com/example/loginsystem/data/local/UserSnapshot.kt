package com.example.loginsystem.data.local

import com.example.loginsystem.domain.model.User
import kotlinx.serialization.Serializable

/** Serializable snapshot of [User] for caching in DataStore. */
@Serializable
data class UserSnapshot(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String? = null,
) {
    fun toDomain(): User = User(id, email, name, avatarUrl)

    companion object {
        fun from(user: User): UserSnapshot =
            UserSnapshot(user.id, user.email, user.name, user.avatarUrl)
    }
}
