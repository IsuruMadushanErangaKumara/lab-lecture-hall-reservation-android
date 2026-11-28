package com.example.lab_lecture_hallreservation.model

/**
 * Represents a lab or lecture hall reservation record stored in SQLite.
 */
data class Reservation(
    val id: Long = 0L,
    val courseCode: String,
    val subject: String,
    val reservationDate: String,
    val timeSlot: String,
    val location: String,
    val academicYear: String,
    val lecturerName: String,
    val capacity: Int,
    val status: String,
    val notes: String,
    val reservedBy: String
)
