package com.example.loginsystem.core.util

/**
 * Lightweight result wrapper used across the data and domain layers so that
 * expected failures (network, auth) are modelled as values rather than thrown
 * exceptions. Presentation maps these onto per-screen UI state.
 */
sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Error(val error: AppError) : DataResult<Nothing>
}

inline fun <T, R> DataResult<T>.map(transform: (T) -> R): DataResult<R> = when (this) {
    is DataResult.Success -> DataResult.Success(transform(data))
    is DataResult.Error -> this
}

inline fun <T> DataResult<T>.onSuccess(action: (T) -> Unit): DataResult<T> {
    if (this is DataResult.Success) action(data)
    return this
}

inline fun <T> DataResult<T>.onError(action: (AppError) -> Unit): DataResult<T> {
    if (this is DataResult.Error) action(error)
    return this
}
