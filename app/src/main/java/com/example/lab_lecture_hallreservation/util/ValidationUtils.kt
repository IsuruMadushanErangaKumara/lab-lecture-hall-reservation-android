package com.example.lab_lecture_hallreservation.util

/**
 * Input validation helpers shared across Login, Register, and Booking forms.
 */
object ValidationUtils {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val USER_ID_REGEX = Regex("^[A-Za-z0-9_-]{4,20}$")

    fun validateFullName(fullName: String): String? {
        val trimmed = fullName.trim()
        return when {
            trimmed.isEmpty() -> "Full name is required"
            trimmed.length < 3 -> "Full name must be at least 3 characters"
            else -> null
        }
    }

    fun validateUserId(userId: String): String? {
        val trimmed = userId.trim()
        return when {
            trimmed.isEmpty() -> "User ID is required"
            !USER_ID_REGEX.matches(trimmed) -> "User ID must be 4-20 letters, digits, '-' or '_'"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email address is required"
            !EMAIL_REGEX.matches(trimmed) -> "Enter a valid university email address"
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
                "Password must contain at least one letter and one number"
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Please confirm your password"
            password != confirmPassword -> "Passwords do not match"
            else -> null
        }
    }
}
