package com.example.loginsystem.core.util

/**
 * Pure, side-effect-free form validators. Kept framework-free so they can be
 * unit tested on the JVM and reused by every ViewModel.
 */
object Validators {

    const val MIN_PASSWORD_LENGTH = 8

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
    )

    fun validateEmail(email: String): ValidationResult = when {
        email.isBlank() -> ValidationResult.Invalid(ValidationError.EmailEmpty)
        !EMAIL_REGEX.matches(email.trim()) -> ValidationResult.Invalid(ValidationError.EmailInvalid)
        else -> ValidationResult.Valid
    }

    fun validatePassword(password: String): ValidationResult = when {
        password.isEmpty() -> ValidationResult.Invalid(ValidationError.PasswordEmpty)
        password.length < MIN_PASSWORD_LENGTH -> ValidationResult.Invalid(ValidationError.PasswordTooShort)
        else -> ValidationResult.Valid
    }

    fun validatePasswordConfirmation(password: String, confirm: String): ValidationResult = when {
        confirm.isEmpty() -> ValidationResult.Invalid(ValidationError.PasswordEmpty)
        password != confirm -> ValidationResult.Invalid(ValidationError.PasswordMismatch)
        else -> ValidationResult.Valid
    }

    fun validateName(name: String): ValidationResult =
        if (name.isBlank()) ValidationResult.Invalid(ValidationError.NameEmpty) else ValidationResult.Valid
}

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val error: ValidationError) : ValidationResult

    val isValid: Boolean get() = this is Valid
    val errorOrNull: ValidationError? get() = (this as? Invalid)?.error
}

enum class ValidationError {
    EmailEmpty,
    EmailInvalid,
    PasswordEmpty,
    PasswordTooShort,
    PasswordMismatch,
    NameEmpty,
}
