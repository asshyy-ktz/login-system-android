package com.example.loginsystem.core.util

import android.content.Context
import androidx.annotation.StringRes
import com.example.loginsystem.R

/**
 * A string that may originate either from resources or from a server message,
 * resolved to a [String] only at render time with a [Context].
 */
sealed interface UiText {
    data class Dynamic(val value: String) : UiText
    data class Resource(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText

    fun asString(context: Context): String = when (this) {
        is Dynamic -> value
        is Resource -> context.getString(id, *args.toTypedArray())
    }

    companion object {
        fun res(@StringRes id: Int, vararg args: Any): UiText = Resource(id, args.toList())
    }
}

fun ValidationError.toUiText(): UiText = UiText.res(
    when (this) {
        ValidationError.EmailEmpty -> R.string.error_email_empty
        ValidationError.EmailInvalid -> R.string.error_email_invalid
        ValidationError.PasswordEmpty -> R.string.error_password_empty
        ValidationError.PasswordTooShort -> R.string.error_password_short
        ValidationError.PasswordMismatch -> R.string.error_password_mismatch
        ValidationError.NameEmpty -> R.string.error_name_empty
    },
)

fun AppError.toUiText(): UiText = when (this) {
    AppError.Network -> UiText.res(R.string.error_network)
    is AppError.Http -> message?.let { UiText.Dynamic(it) } ?: UiText.res(R.string.error_generic)
    is AppError.Validation -> message?.let { UiText.Dynamic(it) } ?: UiText.res(R.string.error_generic)
    is AppError.Unknown -> message?.let { UiText.Dynamic(it) } ?: UiText.res(R.string.error_generic)
    AppError.Unauthorized -> UiText.res(R.string.error_generic)
    AppError.NotFound -> UiText.res(R.string.error_generic)
}
