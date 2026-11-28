# Lab & Lecture Hall Reservation System

An Android application built with **Kotlin**, **XML Layouts (Material 3)**, **ViewBinding**, and **SQLite** for managing university laboratory and lecture hall schedules and reservations.

---

## Screenshots

Project details

| Welcome | Login | Register |
| :---: | :---: | :---: |
| <img src="screenshots/welcome.jpeg" width="220" alt="Welcome Screen"/> | <img src="screenshots/login.jpeg" width="220" alt="Login Screen"/> | <img src="screenshots/register.jpeg" width="220" alt="Register Screen"/> |

| Dashboard | Reservation Details |
| :---: | :---: |
| <img src="screenshots/dashboard.jpeg" width="220" alt="Dashboard Screen"/> | <img src="screenshots/details.jpeg" width="220" alt="Reservation Details Screen"/> |

---

=======
>>>>>>> 701c7d5057a4f0d82e5657b8dbe6b9b6df42b3c9
## Features

### 1. Welcome Screen (`WelcomeActivity`)
- Displays the app title, university logo badge, and quick navigation to **Login** or **Register**.
- Automatically routes signed-in users to the Dashboard when **Remember Me** is active.

### 2. Login Screen (`LoginActivity`)
- Authenticates **User ID** and **Password** against the local SQLite database.
- **Remember Me** saves session state and pre-fills your User ID using `SharedPreferences`.
- **Forgot Password?** opens a reset dialog that verifies your registered User ID and Email in SQLite and updates your password hash.

### 3. Register Screen (`RegisterActivity`)
- Collects **Full Name**, **User ID**, **Email**, **Password**, and **Confirm Password**.
- Validates input format and checks SQLite to prevent duplicate User IDs or Emails.
- Secures passwords with **PBKDF2WithHmacSHA256** (10,000 iterations and a unique 16-byte random salt per user) before saving.

### 4. Dashboard Screen (`DashboardActivity`)
- **Today's Schedule:** Displays reservations for the current date from SQLite with a live **Course dropdown** filter (`All Courses` or specific course codes like `CS101`, `SE204`, `CS305`, `NW210`).
- **Schedule Cards:** Show Course Code, Status badge, Subject, Date, Time Slot, Location, Academic Year, and a **Check** button.
- **Bottom Navigation:**
  - **Schedule:** View and filter today's lab and lecture hall sessions.
  - **Book Hall:** Create new reservations with a date picker, time slot, location, and academic year dropdowns stored directly in SQLite.
  - **Profile:** View account details, total reservations count, and **Sign Out**.

### 5. Reservation Details Screen (`ReservationDetailsActivity`)
- Displays complete reservation information (Reference ID, Course Code, Subject, Date, Time Slot, Location, Academic Year, Lecturer, Room Capacity, Reserved By, and Session Notes).
- **Confirm Check-In:** Updates the booking status to `Checked In` in SQLite.
- **Cancel Reservation:** Prompts for confirmation and removes the booking from SQLite.

---

## Visual Theme
- **Teal Green:** `#008B8B` (and `#006666` dark accent)
- **White:** `#FFFFFF` (cards and surfaces)
- **Dark Gray:** `#2D3436` (primary text)

---

## Tech Stack
- **Language:** Kotlin
- **UI:** XML Layouts, Material Components (`1.14.0`), `ConstraintLayout`, `RecyclerView`, ViewBinding
- **Database:** Native Android SQLite (`SQLiteOpenHelper`)
- **Security:** `PBKDF2WithHmacSHA256` + `SecureRandom` salt + constant-time `MessageDigest.isEqual`
- **SDK Configuration:** `minSdk 24` | `compileSdk 37` | `targetSdk 37` | Java 11

---

## Project Structure

```text
app/src/main/java/com/example/lab_lecture_hallreservation/
├── adapter/
│   └── ScheduleAdapter.kt              # RecyclerView adapter for schedule cards
├── data/
│   └── ReservationDbHelper.kt          # SQLite schema, CRUD queries, seeded schedules
├── model/
│   ├── Reservation.kt                  # Reservation data model
│   └── User.kt                         # User data model
├── util/
│   ├── PasswordUtils.kt                # Salted PBKDF2 password hashing & verification
│   ├── SessionManager.kt               # SharedPreferences session & Remember Me helper
│   └── ValidationUtils.kt              # Input validation rules
├── WelcomeActivity.kt                  # Screen 1: Welcome
├── LoginActivity.kt                    # Screen 2: Login + Forgot Password dialog
├── RegisterActivity.kt                 # Screen 3: Registration
├── DashboardActivity.kt                # Screen 4: Today's Schedule, Book Hall, Profile
└── ReservationDetailsActivity.kt       # Screen 5: Reservation Details, Check-In, Cancel

docs/
├── Design_Document.docx                # Word Design Document (UI & navigation flow)
├── Design_Document.md                  # Markdown Design Document
├── Presentation_2Min.pptx              # 5-slide 2-minute PowerPoint presentation
└── Presentation_2Min.md                # Presentation outline & spoken script
```

---

## How to Build & Run

1. Clone this repository and open the project folder in **Android Studio**.
2. Sync Gradle and run the `app` configuration on an Android emulator or physical device (Android 7.0 / API 24 or higher).
3. Or build and test from the terminal:

```powershell
# Run unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK
.\gradlew.bat assembleDebug
```

The debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`
