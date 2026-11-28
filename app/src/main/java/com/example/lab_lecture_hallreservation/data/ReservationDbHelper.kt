package com.example.lab_lecture_hallreservation.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.lab_lecture_hallreservation.model.Reservation
import com.example.lab_lecture_hallreservation.model.User
import com.example.lab_lecture_hallreservation.util.PasswordUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Manages the SQLite database for users and lab/lecture hall reservations.
 */
class ReservationDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FULL_NAME TEXT NOT NULL,
                $COL_USER_ID TEXT NOT NULL UNIQUE,
                $COL_EMAIL TEXT NOT NULL UNIQUE,
                $COL_PASSWORD_HASH TEXT NOT NULL,
                $COL_PASSWORD_SALT TEXT NOT NULL,
                $COL_CREATED_AT TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_RESERVATIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_COURSE_CODE TEXT NOT NULL,
                $COL_SUBJECT TEXT NOT NULL,
                $COL_RESERVATION_DATE TEXT NOT NULL,
                $COL_TIME_SLOT TEXT NOT NULL,
                $COL_LOCATION TEXT NOT NULL,
                $COL_ACADEMIC_YEAR TEXT NOT NULL,
                $COL_LECTURER_NAME TEXT NOT NULL,
                $COL_CAPACITY INTEGER NOT NULL,
                $COL_STATUS TEXT NOT NULL,
                $COL_NOTES TEXT NOT NULL,
                $COL_RESERVED_BY TEXT NOT NULL
            )
            """.trimIndent()
        )

        seedInitialReservations(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RESERVATIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // -------------------------------------------------------------------------
    // User Operations
    // -------------------------------------------------------------------------

    fun isUserIdExists(userId: String): Boolean {
        val db = readableDatabase
        db.rawQuery(
            "SELECT 1 FROM $TABLE_USERS WHERE LOWER($COL_USER_ID) = LOWER(?) LIMIT 1",
            arrayOf(userId.trim())
        ).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    fun isEmailExists(email: String): Boolean {
        val db = readableDatabase
        db.rawQuery(
            "SELECT 1 FROM $TABLE_USERS WHERE LOWER($COL_EMAIL) = LOWER(?) LIMIT 1",
            arrayOf(email.trim())
        ).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    fun registerUser(fullName: String, userId: String, email: String, rawPassword: String): Long {
        val hashed = PasswordUtils.hashPassword(rawPassword)
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put(COL_FULL_NAME, fullName.trim())
            put(COL_USER_ID, userId.trim().uppercase(Locale.getDefault()))
            put(COL_EMAIL, email.trim().lowercase(Locale.getDefault()))
            put(COL_PASSWORD_HASH, hashed.hashHex)
            put(COL_PASSWORD_SALT, hashed.saltHex)
            put(COL_CREATED_AT, now)
        }
        return writableDatabase.insert(TABLE_USERS, null, values)
    }

    fun authenticateUser(userId: String, rawPassword: String): User? {
        val db = readableDatabase
        db.rawQuery(
            """
            SELECT $COL_ID, $COL_FULL_NAME, $COL_USER_ID, $COL_EMAIL,
                   $COL_PASSWORD_HASH, $COL_PASSWORD_SALT, $COL_CREATED_AT
            FROM $TABLE_USERS
            WHERE LOWER($COL_USER_ID) = LOWER(?)
            LIMIT 1
            """.trimIndent(),
            arrayOf(userId.trim())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            val storedHash = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD_HASH))
            val storedSalt = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD_SALT))
            if (!PasswordUtils.verifyPassword(rawPassword, storedHash, storedSalt)) {
                return null
            }
            return User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_FULL_NAME)),
                userId = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT))
            )
        }
    }

    fun getUserByUserId(userId: String): User? {
        val db = readableDatabase
        db.rawQuery(
            """
            SELECT $COL_ID, $COL_FULL_NAME, $COL_USER_ID, $COL_EMAIL, $COL_CREATED_AT
            FROM $TABLE_USERS
            WHERE LOWER($COL_USER_ID) = LOWER(?)
            LIMIT 1
            """.trimIndent(),
            arrayOf(userId.trim())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_FULL_NAME)),
                userId = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT))
            )
        }
    }

    fun resetPassword(userId: String, email: String, newRawPassword: String): Boolean {
        val db = writableDatabase
        db.rawQuery(
            """
            SELECT $COL_ID FROM $TABLE_USERS
            WHERE LOWER($COL_USER_ID) = LOWER(?) AND LOWER($COL_EMAIL) = LOWER(?)
            LIMIT 1
            """.trimIndent(),
            arrayOf(userId.trim(), email.trim())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return false
            val rowId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID))
            val hashed = PasswordUtils.hashPassword(newRawPassword)
            val values = ContentValues().apply {
                put(COL_PASSWORD_HASH, hashed.hashHex)
                put(COL_PASSWORD_SALT, hashed.saltHex)
            }
            val updated = db.update(TABLE_USERS, values, "$COL_ID = ?", arrayOf(rowId.toString()))
            return updated > 0
        }
    }

    // -------------------------------------------------------------------------
    // Reservation Operations
    // -------------------------------------------------------------------------

    fun getAllCourseCodes(): List<String> {
        val courses = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT DISTINCT $COL_COURSE_CODE FROM $TABLE_RESERVATIONS ORDER BY $COL_COURSE_CODE ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                courses.add(cursor.getString(0))
            }
        }
        return courses
    }

    fun getTodayReservations(courseFilter: String? = null): List<Reservation> {
        val today = getTodayDateString()
        val list = mutableListOf<Reservation>()
        val hasFilter = !courseFilter.isNullOrBlank() && courseFilter != "All Courses"

        val query = if (hasFilter) {
            """
            SELECT * FROM $TABLE_RESERVATIONS
            WHERE $COL_RESERVATION_DATE = ? AND $COL_COURSE_CODE = ?
            ORDER BY $COL_TIME_SLOT ASC
            """.trimIndent()
        } else {
            """
            SELECT * FROM $TABLE_RESERVATIONS
            WHERE $COL_RESERVATION_DATE = ?
            ORDER BY $COL_TIME_SLOT ASC
            """.trimIndent()
        }

        val args = if (hasFilter) arrayOf(today, courseFilter!!) else arrayOf(today)
        readableDatabase.rawQuery(query, args).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(cursorToReservation(cursor))
            }
        }
        return list
    }

    fun getReservationById(id: Long): Reservation? {
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_RESERVATIONS WHERE $COL_ID = ? LIMIT 1",
            arrayOf(id.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return cursorToReservation(cursor)
        }
    }

    fun insertReservation(reservation: Reservation): Long {
        val values = ContentValues().apply {
            put(COL_COURSE_CODE, reservation.courseCode.trim().uppercase(Locale.getDefault()))
            put(COL_SUBJECT, reservation.subject.trim())
            put(COL_RESERVATION_DATE, reservation.reservationDate.trim())
            put(COL_TIME_SLOT, reservation.timeSlot.trim())
            put(COL_LOCATION, reservation.location.trim())
            put(COL_ACADEMIC_YEAR, reservation.academicYear.trim())
            put(COL_LECTURER_NAME, reservation.lecturerName.trim())
            put(COL_CAPACITY, reservation.capacity)
            put(COL_STATUS, reservation.status.trim())
            put(COL_NOTES, reservation.notes.trim())
            put(COL_RESERVED_BY, reservation.reservedBy.trim())
        }
        return writableDatabase.insert(TABLE_RESERVATIONS, null, values)
    }

    fun updateReservationStatus(id: Long, newStatus: String): Boolean {
        val values = ContentValues().apply {
            put(COL_STATUS, newStatus)
        }
        return writableDatabase.update(
            TABLE_RESERVATIONS,
            values,
            "$COL_ID = ?",
            arrayOf(id.toString())
        ) > 0
    }

    fun deleteReservation(id: Long): Boolean {
        return writableDatabase.delete(
            TABLE_RESERVATIONS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        ) > 0
    }

    fun countReservationsByUser(userId: String): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_RESERVATIONS WHERE LOWER($COL_RESERVED_BY) = LOWER(?)",
            arrayOf(userId.trim())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    private fun cursorToReservation(cursor: Cursor): Reservation {
        return Reservation(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
            courseCode = cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE_CODE)),
            subject = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)),
            reservationDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_RESERVATION_DATE)),
            timeSlot = cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME_SLOT)),
            location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
            academicYear = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACADEMIC_YEAR)),
            lecturerName = cursor.getString(cursor.getColumnIndexOrThrow(COL_LECTURER_NAME)),
            capacity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CAPACITY)),
            status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)),
            notes = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES)),
            reservedBy = cursor.getString(cursor.getColumnIndexOrThrow(COL_RESERVED_BY))
        )
    }

    private fun seedInitialReservations(db: SQLiteDatabase) {
        val today = getTodayDateString()
        val tomorrow = getOffsetDateString(1)

        val initialSchedules = listOf(
            Reservation(
                courseCode = "CS101",
                subject = "Data Structures & Algorithms Lab",
                reservationDate = today,
                timeSlot = "08:30 AM - 10:30 AM",
                location = "Computing Lab A • Block C, 2nd Floor",
                academicYear = "2026/2027 (Year 1)",
                lecturerName = "Dr. Sarah Jenkins",
                capacity = 45,
                status = STATUS_CONFIRMED,
                notes = "Workstations 1-45 equipped with IntelliJ IDEA and JDK 21. Please bring student ID.",
                reservedBy = "DEPT_CS"
            ),
            Reservation(
                courseCode = "SE204",
                subject = "Mobile Application Development",
                reservationDate = today,
                timeSlot = "11:00 AM - 01:00 PM",
                location = "Lecture Hall 02 • Engineering Wing",
                academicYear = "2026/2027 (Year 2)",
                lecturerName = "Prof. David Perera",
                capacity = 120,
                status = STATUS_CONFIRMED,
                notes = "Projector, dual wireless microphones, and Android emulator demo setup reserved.",
                reservedBy = "DEPT_SE"
            ),
            Reservation(
                courseCode = "CS305",
                subject = "Database Management Systems",
                reservationDate = today,
                timeSlot = "02:00 PM - 04:00 PM",
                location = "Systems Lab 03 • IT Center",
                academicYear = "2026/2027 (Year 3)",
                lecturerName = "Ms. Nadia Fernando",
                capacity = 50,
                status = STATUS_PENDING,
                notes = "SQLite & PostgreSQL practical assessment session. Lab assistant requested.",
                reservedBy = "DEPT_CS"
            ),
            Reservation(
                courseCode = "NW210",
                subject = "Computer Networks & Security",
                reservationDate = today,
                timeSlot = "04:15 PM - 06:00 PM",
                location = "Networking Lab • Block B, Ground Floor",
                academicYear = "2026/2027 (Year 2)",
                lecturerName = "Mr. Alex Wickrama",
                capacity = 35,
                status = STATUS_CONFIRMED,
                notes = "Cisco router racks and packet tracer stations powered on prior to session.",
                reservedBy = "DEPT_NW"
            ),
            Reservation(
                courseCode = "CS101",
                subject = "Discrete Mathematics Tutorial",
                reservationDate = tomorrow,
                timeSlot = "09:00 AM - 11:00 AM",
                location = "Lecture Hall 01 • Main Building",
                academicYear = "2026/2027 (Year 1)",
                lecturerName = "Dr. Sarah Jenkins",
                capacity = 100,
                status = STATUS_CONFIRMED,
                notes = "Whiteboard markers and tutorial handouts arranged.",
                reservedBy = "DEPT_CS"
            )
        )

        for (item in initialSchedules) {
            val values = ContentValues().apply {
                put(COL_COURSE_CODE, item.courseCode)
                put(COL_SUBJECT, item.subject)
                put(COL_RESERVATION_DATE, item.reservationDate)
                put(COL_TIME_SLOT, item.timeSlot)
                put(COL_LOCATION, item.location)
                put(COL_ACADEMIC_YEAR, item.academicYear)
                put(COL_LECTURER_NAME, item.lecturerName)
                put(COL_CAPACITY, item.capacity)
                put(COL_STATUS, item.status)
                put(COL_NOTES, item.notes)
                put(COL_RESERVED_BY, item.reservedBy)
            }
            db.insert(TABLE_RESERVATIONS, null, values)
        }
    }

    companion object {
        private const val DATABASE_NAME = "campus_reservations.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_RESERVATIONS = "reservations"

        const val COL_ID = "id"
        const val COL_FULL_NAME = "full_name"
        const val COL_USER_ID = "user_id"
        const val COL_EMAIL = "email"
        const val COL_PASSWORD_HASH = "password_hash"
        const val COL_PASSWORD_SALT = "password_salt"
        const val COL_CREATED_AT = "created_at"

        const val COL_COURSE_CODE = "course_code"
        const val COL_SUBJECT = "subject"
        const val COL_RESERVATION_DATE = "reservation_date"
        const val COL_TIME_SLOT = "time_slot"
        const val COL_LOCATION = "location"
        const val COL_ACADEMIC_YEAR = "academic_year"
        const val COL_LECTURER_NAME = "lecturer_name"
        const val COL_CAPACITY = "capacity"
        const val COL_STATUS = "status"
        const val COL_NOTES = "notes"
        const val COL_RESERVED_BY = "reserved_by"

        const val STATUS_CONFIRMED = "Confirmed"
        const val STATUS_CHECKED_IN = "Checked In"
        const val STATUS_PENDING = "Pending"

        fun getTodayDateString(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }

        fun getOffsetDateString(daysOffset: Int): String {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, daysOffset)
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
        }
    }
}
