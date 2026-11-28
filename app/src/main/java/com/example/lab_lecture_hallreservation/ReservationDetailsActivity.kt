package com.example.lab_lecture_hallreservation

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lab_lecture_hallreservation.data.ReservationDbHelper
import com.example.lab_lecture_hallreservation.databinding.ActivityReservationDetailsBinding
import com.example.lab_lecture_hallreservation.model.Reservation
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

/**
 * Screen 5: Reservation Details Screen displaying complete information for a selected reservation
 * with SQLite-backed Check-In and Cancel Reservation actions.
 */
class ReservationDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReservationDetailsBinding
    private lateinit var dbHelper: ReservationDbHelper
    private var reservationId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityReservationDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.detailsRoot) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = ReservationDbHelper(this)
        reservationId = intent.getLongExtra(EXTRA_RESERVATION_ID, -1L)

        if (reservationId == -1L) {
            Toast.makeText(this, "Reservation not found.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        loadReservationDetails()
    }

    private fun loadReservationDetails() {
        val reservation = dbHelper.getReservationById(reservationId)
        if (reservation == null) {
            Toast.makeText(this, "Reservation no longer exists.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        bindReservation(reservation)
    }

    private fun bindReservation(reservation: Reservation) {
        binding.tvDetailsCourseBadge.text = reservation.courseCode
        binding.tvDetailsSubject.text = reservation.subject
        binding.tvDetailsRefId.text = String.format(Locale.getDefault(), "#RES-%04d", reservation.id)
        binding.tvDetailsDate.text = reservation.reservationDate
        binding.tvDetailsTime.text = reservation.timeSlot
        binding.tvDetailsLocation.text = reservation.location
        binding.tvDetailsAcademicYear.text = reservation.academicYear
        binding.tvDetailsLecturer.text = reservation.lecturerName
        binding.tvDetailsCapacity.text = "${reservation.capacity} Seats"
        binding.tvDetailsReservedBy.text = reservation.reservedBy
        binding.tvDetailsNotes.text = reservation.notes

        applyStatusStyle(reservation.status)

        val isCheckedIn = reservation.status == ReservationDbHelper.STATUS_CHECKED_IN
        binding.btnCheckIn.isEnabled = !isCheckedIn
        binding.btnCheckIn.text = if (isCheckedIn) {
            getString(R.string.btn_checked_in)
        } else {
            getString(R.string.btn_check_in)
        }
        binding.btnCheckIn.alpha = if (isCheckedIn) 0.7f else 1.0f

        binding.btnCheckIn.setOnClickListener {
            confirmCheckIn()
        }

        binding.btnCancelReservation.setOnClickListener {
            confirmCancelReservation(reservation)
        }
    }

    private fun applyStatusStyle(status: String) {
        binding.tvDetailsStatus.text = status
        when (status) {
            ReservationDbHelper.STATUS_CHECKED_IN -> {
                binding.tvDetailsStatus.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_checked_in_bg)
                )
                binding.tvDetailsStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_checked_in_text)
                )
            }
            ReservationDbHelper.STATUS_PENDING -> {
                binding.tvDetailsStatus.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_pending_bg)
                )
                binding.tvDetailsStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_pending_text)
                )
            }
            else -> {
                binding.tvDetailsStatus.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_confirmed_bg)
                )
                binding.tvDetailsStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_confirmed_text)
                )
            }
        }
    }

    private fun confirmCheckIn() {
        try {
            val updated = dbHelper.updateReservationStatus(
                reservationId,
                ReservationDbHelper.STATUS_CHECKED_IN
            )
            if (updated) {
                Toast.makeText(this, "Checked in successfully!", Toast.LENGTH_SHORT).show()
                loadReservationDetails()
            } else {
                Toast.makeText(this, "Could not update status.", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Database error while checking in.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmCancelReservation(reservation: Reservation) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Cancel Reservation?")
            .setMessage("Are you sure you want to remove ${reservation.courseCode} (${reservation.subject}) from the schedule?")
            .setNegativeButton("Keep", null)
            .setPositiveButton("Cancel Booking") { _, _ ->
                try {
                    if (dbHelper.deleteReservation(reservation.id)) {
                        Toast.makeText(this, "Reservation cancelled.", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Unable to cancel reservation.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Database error while cancelling.", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    companion object {
        const val EXTRA_RESERVATION_ID = "extra_reservation_id"
    }
}
