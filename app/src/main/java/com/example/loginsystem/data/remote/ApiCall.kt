package com.example.loginsystem.data.remote

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import com.example.loginsystem.data.remote.dto.ErrorResponse
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

private val errorJson = Json { ignoreUnknownKeys = true }

/**
 * Runs a Retrofit suspend call and maps transport/HTTP outcomes onto
 * [DataResult] so repositories never leak Retrofit or IO exceptions upward.
 */
suspend fun <T> safeApiCall(block: suspend () -> Response<T>): DataResult<T> = try {
    val response = block()
    val body = response.body()
    when {
        response.isSuccessful && body != null -> DataResult.Success(body)
        response.isSuccessful -> DataResult.Error(AppError.Unknown("Empty response body"))
        response.code() == 401 -> DataResult.Error(AppError.Unauthorized)
        response.code() == 404 -> DataResult.Error(AppError.NotFound)
        else -> DataResult.Error(AppError.Http(response.code(), response.parseErrorMessage()))
    }
} catch (io: IOException) {
    DataResult.Error(AppError.Network)
} catch (t: Throwable) {
    DataResult.Error(AppError.Unknown(t.message))
}

/** Runs a call that returns no meaningful body, mapping success to [Unit]. */
suspend fun <T> safeApiCallUnit(block: suspend () -> Response<T>): DataResult<Unit> =
    when (val result = safeApiCall(block)) {
        is DataResult.Success -> DataResult.Success(Unit)
        is DataResult.Error -> result
    }

private fun Response<*>.parseErrorMessage(): String? = try {
    errorBody()?.string()?.takeIf { it.isNotBlank() }?.let {
        val parsed = errorJson.decodeFromString(ErrorResponse.serializer(), it)
        parsed.message ?: parsed.error
    }
} catch (_: Throwable) {
    null
}
