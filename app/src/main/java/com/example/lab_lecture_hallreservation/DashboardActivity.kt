package com.example.lab_lecture_hallreservation

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lab_lecture_hallreservation.adapter.ScheduleAdapter
import com.example.lab_lecture_hallreservation.data.ReservationDbHelper
import com.example.lab_lecture_hallreservation.databinding.ActivityDashboardBinding
import com.example.lab_lecture_hallreservation.model.Reservation
import com.example.lab_lecture_hallreservation.util.SessionManager
import java.util.Calendar
import java.util.Locale

/**
 * Screen 4: Dashboard Screen showing Today's Schedule, Course dropdown filter,
 * interactive Schedule cards, Book Hall form, and Profile management via Bottom Navigation.
 */
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var dbHelper: ReservationDbHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var scheduleAdapter: ScheduleAdapter

    private var selectedCourseFilter: String = "All Courses"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.dashboardRoot) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            binding.bottomNav.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }

        dbHelper = ReservationDbHelper(this)
        sessionManager = SessionManager(this)

        val currentUserId = sessionManager.getLoggedInUserId()
        if (currentUserId.isNullOrBlank()) {
            redirectToWelcome()
            return
        }

        setupHeader(currentUserId)
        setupScheduleTab()
        setupBookHallTab(currentUserId)
        setupProfileTab(currentUserId)
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        refreshCourseDropdown()
        loadTodaySchedules()
        sessionManager.getLoggedInUserId()?.let { refreshProfileStats(it) }
    }

    private fun setupHeader(userId: String) {
        val firstName = sessionManager.getLoggedInFullName().split(" ").firstOrNull() ?: "User"
        binding.tvGreeting.text = "Hello, $firstName"
        binding.tvHeaderSubtitle.text =
            "ID: $userId • Today: ${ReservationDbHelper.getTodayDateString()}"
    }

    private fun setupScheduleTab() {
        scheduleAdapter = ScheduleAdapter { reservation ->
            val intent = Intent(this, ReservationDetailsActivity::class.java).apply {
                putExtra(ReservationDetailsActivity.EXTRA_RESERVATION_ID, reservation.id)
            }
            startActivity(intent)
        }

        binding.tabSchedule.rvSchedules.apply {
            layoutManager = LinearLayoutManager(this@DashboardActivity)
            adapter = scheduleAdapter
        }

        binding.tabSchedule.actvCourseFilter.setOnItemClickListener { parent, _, position, _ ->
            selectedCourseFilter = parent.getItemAtPosition(position).toString()
            loadTodaySchedules()
        }

        refreshCourseDropdown()
        loadTodaySchedules()
    }

    private fun refreshCourseDropdown() {
        val options = mutableListOf(getString(R.string.all_courses))
        options.addAll(dbHelper.getAllCourseCodes())

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            options
        )
        binding.tabSchedule.actvCourseFilter.setAdapter(adapter)
        if (!options.contains(selectedCourseFilter)) {
            selectedCourseFilter = getString(R.string.all_courses)
        }
        binding.tabSchedule.actvCourseFilter.setText(selectedCourseFilter, false)
    }

    private fun loadTodaySchedules() {
        val schedules = dbHelper.getTodayReservations(selectedCourseFilter)
        scheduleAdapter.submitList(schedules)

        val countLabel = if (schedules.size == 1) "1 Session" else "${schedules.size} Sessions"
        binding.tabSchedule.tvScheduleCount.text = countLabel

        if (schedules.isEmpty()) {
            binding.tabSchedule.rvSchedules.visibility = View.GONE
            binding.tabSchedule.layoutEmptySchedule.visibility = View.VISIBLE
        } else {
            binding.tabSchedule.rvSchedules.visibility = View.VISIBLE
            binding.tabSchedule.layoutEmptySchedule.visibility = View.GONE
        }
    }

    private fun setupBookHallTab(userId: String) {
        val book = binding.tabBookHall
        book.etBookDate.setText(ReservationDbHelper.getTodayDateString())
        book.etBookLecturer.setText(sessionManager.getLoggedInFullName())

        val timeSlots = listOf(
            "08:00 AM - 10:00 AM",
            "10:30 AM - 12:30 PM",
            "01:00 PM - 03:00 PM",
            "03:30 PM - 05:30 PM",
            "06:00 PM - 08:00 PM"
        )
        val locations = listOf(
            "Computing Lab A • Block C, 2nd Floor",
            "Computing Lab B • Block C, 3rd Floor",
            "Systems Lab 03 • IT Center",
            "Networking Lab • Block B, Ground Floor",
            "Lecture Hall 01 • Main Building",
            "Lecture Hall 02 • Engineering Wing"
        )
        val academicYears = listOf(
            "2026/2027 (Year 1)",
            "2026/2027 (Year 2)",
            "2026/2027 (Year 3)",
            "2026/2027 (Year 4)"
        )

        book.actvBookTimeSlot.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, timeSlots)
        )
        book.actvBookTimeSlot.setText(timeSlots.first(), false)

        book.actvBookLocation.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, locations)
        )
        book.actvBookLocation.setText(locations.first(), false)

        book.actvBookAcademicYear.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, academicYears)
        )
        book.actvBookAcademicYear.setText(academicYears.first(), false)

        book.etBookDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val formatted = String.format(
                        Locale.getDefault(),
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        dayOfMonth
                    )
                    book.etBookDate.setText(formatted)
                    book.tilBookDate.error = null
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).apply {
                datePicker.minDate = System.currentTimeMillis() - 1000
                show()
            }
        }

        book.etBookCourseCode.doAfterTextChanged { book.tilBookCourseCode.error = null }
        book.etBookSubject.doAfterTextChanged { book.tilBookSubject.error = null }
        book.etBookLecturer.doAfterTextChanged { book.tilBookLecturer.error = null }

        book.btnSubmitBooking.setOnClickListener {
            submitNewReservation(userId)
        }
    }

    private fun submitNewReservation(userId: String) {
        val book = binding.tabBookHall
        val courseCode = book.etBookCourseCode.text?.toString()?.trim().orEmpty()
        val subject = book.etBookSubject.text?.toString()?.trim().orEmpty()
        val date = book.etBookDate.text?.toString()?.trim().orEmpty()
        val timeSlot = book.actvBookTimeSlot.text?.toString()?.trim().orEmpty()
        val location = book.actvBookLocation.text?.toString()?.trim().orEmpty()
        val academicYear = book.actvBookAcademicYear.text?.toString()?.trim().orEmpty()
        val lecturer = book.etBookLecturer.text?.toString()?.trim().orEmpty()
        val notes = book.etBookNotes.text?.toString()?.trim()
            ?.ifEmpty { "Standard projector & lab equipment ready." }
            ?: "Standard projector & lab equipment ready."

        var hasError = false
        if (courseCode.length < 3) {
            book.tilBookCourseCode.error = "Enter a valid course code (e.g. CS201)"
            hasError = true
        }
        if (subject.length < 3) {
            book.tilBookSubject.error = "Enter a subject or lab session name"
            hasError = true
        }
        if (date.isEmpty()) {
            book.tilBookDate.error = "Select a reservation date"
            hasError = true
        }
        if (lecturer.length < 3) {
            book.tilBookLecturer.error = "Enter lecturer or coordinator name"
            hasError = true
        }
        if (hasError) return

        val capacity = if (location.contains("Lecture Hall")) 110 else 45
        val reservation = Reservation(
            courseCode = courseCode.uppercase(Locale.getDefault()),
            subject = subject,
            reservationDate = date,
            timeSlot = timeSlot,
            location = location,
            academicYear = academicYear,
            lecturerName = lecturer,
            capacity = capacity,
            status = ReservationDbHelper.STATUS_CONFIRMED,
            notes = notes,
            reservedBy = userId
        )

        try {
            val rowId = dbHelper.insertReservation(reservation)
            if (rowId == -1L) {
                Toast.makeText(this, "Could not save reservation.", Toast.LENGTH_SHORT).show()
                return
            }

            book.etBookCourseCode.setText("")
            book.etBookSubject.setText("")
            book.etBookNotes.setText("")
            book.etBookDate.setText(ReservationDbHelper.getTodayDateString())

            selectedCourseFilter = getString(R.string.all_courses)
            refreshCourseDropdown()
            loadTodaySchedules()
            refreshProfileStats(userId)

            Toast.makeText(this, "Reservation saved to SQLite!", Toast.LENGTH_SHORT).show()
            binding.bottomNav.selectedItemId = R.id.nav_schedule
        } catch (e: Exception) {
            Toast.makeText(this, "Database error while saving reservation.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupProfileTab(userId: String) {
        val profile = binding.tabProfile
        val user = dbHelper.getUserByUserId(userId)
        profile.tvProfileFullName.text = user?.fullName ?: sessionManager.getLoggedInFullName()
        profile.tvProfileUserId.text = user?.userId ?: userId
        profile.tvProfileEmail.text = user?.email ?: sessionManager.getLoggedInEmail()
        profile.tvProfileJoined.text = user?.createdAt?.substringBefore(" ") ?: "-"
        refreshProfileStats(userId)

        profile.btnSignOut.setOnClickListener {
            sessionManager.logout()
            redirectToWelcome()
        }
    }

    private fun refreshProfileStats(userId: String) {
        val count = dbHelper.countReservationsByUser(userId)
        binding.tabProfile.tvProfileReservationCount.text = count.toString()
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_schedule -> {
                    binding.tabSchedule.root.visibility = View.VISIBLE
                    binding.tabBookHall.root.visibility = View.GONE
                    binding.tabProfile.root.visibility = View.GONE
                    loadTodaySchedules()
                    true
                }
                R.id.nav_book -> {
                    binding.tabSchedule.root.visibility = View.GONE
                    binding.tabBookHall.root.visibility = View.VISIBLE
                    binding.tabProfile.root.visibility = View.GONE
                    true
                }
                R.id.nav_profile -> {
                    binding.tabSchedule.root.visibility = View.GONE
                    binding.tabBookHall.root.visibility = View.GONE
                    binding.tabProfile.root.visibility = View.VISIBLE
                    sessionManager.getLoggedInUserId()?.let { refreshProfileStats(it) }
                    true
                }
                else -> false
            }
        }
    }

    private fun redirectToWelcome() {
        val intent = Intent(this, WelcomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
