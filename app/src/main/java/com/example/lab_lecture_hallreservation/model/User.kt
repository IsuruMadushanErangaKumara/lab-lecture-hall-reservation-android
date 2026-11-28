package com.example.lab_lecture_hallreservation.model

/**
 * Represents a registered university user (student or lecturer) stored in SQLite.
 */
data class User(
    val id: Long = 0L,
    val fullName: String,
    val userId: String,
    val email: String,
    val createdAt: String
)
