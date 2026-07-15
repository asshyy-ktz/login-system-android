package com.example.loginsystem.core.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class ValidatorsTest {

    @ParameterizedTest
    @ValueSource(strings = ["user@example.com", "a.b+tag@sub.domain.co", "x@y.io"])
    fun `valid emails pass`(email: String) {
        assertTrue(Validators.validateEmail(email).isValid)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "not-an-email", "missing@domain", "@example.com", "a@b.c "])
    fun `invalid emails fail`(email: String) {
        assertFalse(Validators.validateEmail(email).isValid)
    }

    @Test
    fun `blank email reports EmailEmpty`() {
        assertEquals(
            ValidationError.EmailEmpty,
            Validators.validateEmail("   ").errorOrNull,
        )
    }

    @Test
    fun `short password reports PasswordTooShort`() {
        assertEquals(
            ValidationError.PasswordTooShort,
            Validators.validatePassword("1234567").errorOrNull,
        )
    }

    @Test
    fun `password of exactly min length passes`() {
        assertTrue(Validators.validatePassword("12345678").isValid)
    }

    @Test
    fun `empty password reports PasswordEmpty`() {
        assertEquals(
            ValidationError.PasswordEmpty,
            Validators.validatePassword("").errorOrNull,
        )
    }

    @Test
    fun `mismatched confirmation fails`() {
        assertEquals(
            ValidationError.PasswordMismatch,
            Validators.validatePasswordConfirmation("password1", "password2").errorOrNull,
        )
    }

    @Test
    fun `matching confirmation passes`() {
        assertTrue(Validators.validatePasswordConfirmation("password1", "password1").isValid)
    }

    @Test
    fun `blank name fails`() {
        assertEquals(ValidationError.NameEmpty, Validators.validateName("  ").errorOrNull)
    }
}
