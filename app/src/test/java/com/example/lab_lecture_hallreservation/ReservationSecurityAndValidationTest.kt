package com.example.lab_lecture_hallreservation

import com.example.lab_lecture_hallreservation.util.PasswordUtils
import com.example.lab_lecture_hallreservation.util.ValidationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReservationSecurityAndValidationTest {

    @Test
    fun hashPassword_createsUniqueSaltsAndVerifiesCorrectPassword() {
        val firstHash = PasswordUtils.hashPassword("Campus2026")
        val secondHash = PasswordUtils.hashPassword("Campus2026")

        assertNotEquals(firstHash.saltHex, secondHash.saltHex)
        assertNotEquals(firstHash.hashHex, secondHash.hashHex)
        assertTrue(PasswordUtils.verifyPassword("Campus2026", firstHash.hashHex, firstHash.saltHex))
        assertFalse(PasswordUtils.verifyPassword("WrongPass1", firstHash.hashHex, firstHash.saltHex))
    }

    @Test
    fun verifyPassword_returnsFalseForBlankOrMalformedInputs() {
        assertFalse(PasswordUtils.verifyPassword("Campus2026", "", "abcd"))
        assertFalse(PasswordUtils.verifyPassword("Campus2026", "abcd", ""))
        assertFalse(PasswordUtils.verifyPassword("Campus2026", "not_hex!", "1234"))
    }

    @Test
    fun validationUtils_checksRegistrationAndLoginRules() {
        assertNull(ValidationUtils.validateFullName("Kavinda Perera"))
        assertNotNull(ValidationUtils.validateFullName("Ka"))

        assertNull(ValidationUtils.validateUserId("CS2026001"))
        assertNotNull(ValidationUtils.validateUserId("ab"))
        assertNotNull(ValidationUtils.validateUserId("CS 2026"))

        assertNull(ValidationUtils.validateEmail("student@university.edu"))
        assertNotNull(ValidationUtils.validateEmail("invalid-email"))

        assertNull(ValidationUtils.validatePassword("UniPass1"))
        assertNotNull(ValidationUtils.validatePassword("short"))
        assertNotNull(ValidationUtils.validatePassword("onlyletters"))

        assertNull(ValidationUtils.validateConfirmPassword("UniPass1", "UniPass1"))
        assertEquals("Passwords do not match", ValidationUtils.validateConfirmPassword("UniPass1", "UniPass2"))
    }
}
