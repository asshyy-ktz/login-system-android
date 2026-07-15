package com.example.loginsystem.domain.model

/** Domain representation of an authenticated user. Free of any transport types. */
data class User(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String? = null,
)
