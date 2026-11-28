package com.example.lab_lecture_hallreservation.util

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Provides secure salted password hashing and constant-time verification using PBKDF2WithHmacSHA256.
 */
object PasswordUtils {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    data class HashedPassword(
        val hashHex: String,
        val saltHex: String
    )

    fun hashPassword(password: String): HashedPassword {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = pbkdf2(password.toCharArray(), salt)
        return HashedPassword(
            hashHex = bytesToHex(hash),
            saltHex = bytesToHex(salt)
        )
    }

    fun verifyPassword(password: String, storedHashHex: String, storedSaltHex: String): Boolean {
        if (storedHashHex.isBlank() || storedSaltHex.isBlank()) return false
        return try {
            val salt = hexToBytes(storedSaltHex)
            val expectedHash = hexToBytes(storedHashHex)
            val actualHash = pbkdf2(password.toCharArray(), salt)
            MessageDigest.isEqual(actualHash, expectedHash)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun pbkdf2(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = CharArray(bytes.size * 2)
        val digits = "0123456789abcdef"
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            hexChars[i * 2] = digits[v ushr 4]
            hexChars[i * 2 + 1] = digits[v and 0x0F]
        }
        return String(hexChars)
    }

    private fun hexToBytes(hex: String): ByteArray {
        require(hex.length % 2 == 0) { "Invalid hex string length" }
        val result = ByteArray(hex.length / 2)
        for (i in result.indices) {
            val index = i * 2
            val high = hex[index].digitToInt(16)
            val low = hex[index + 1].digitToInt(16)
            result[i] = ((high shl 4) or low).toByte()
        }
        return result
    }
}
