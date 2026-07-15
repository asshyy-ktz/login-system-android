package com.example.loginsystem.core.util

/**
 * Domain-level error taxonomy. Data sources translate transport/HTTP failures
 * into these so upper layers never depend on Retrofit/OkHttp types.
 */
sealed class AppError(open val message: String?) {
    data object Network : AppError("No connection")
    data object Unauthorized : AppError("Unauthorized")
    data object NotFound : AppError("Not found")
    data class Http(val code: Int, override val message: String?) : AppError(message)
    data class Validation(override val message: String?) : AppError(message)
    data class Unknown(override val message: String?) : AppError(message)
}
