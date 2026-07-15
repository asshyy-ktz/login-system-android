package com.example.loginsystem.domain.model

/** Access/refresh token pair issued by the backend. */
data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
)

/** Result of a successful authentication: the user plus their token pair. */
data class AuthSession(
    val user: User,
    val token: AuthToken,
)
