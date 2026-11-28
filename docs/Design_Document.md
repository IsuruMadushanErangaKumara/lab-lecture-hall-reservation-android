# Lab & Lecture Hall Reservation System — Design Document

## 1. Project Overview
The **Lab & Lecture Hall Reservation System** is a native Android application written in **Kotlin** using **XML layouts**, **Material 3** components, **ViewBinding**, and a local **SQLite** database (`SQLiteOpenHelper`). It allows students and university staff to register securely, sign in, view today's lab and lecture hall schedule filtered by course, create new hall bookings, inspect full reservation details, check in to sessions, or cancel reservations.

---

## 2. Visual Design & Color System
The UI follows a clean, responsive university-portal theme defined in `app/src/main/res/values/colors.xml` and `themes.xml`:

| Role | Color Name | Hex Code | Usage |
| :--- | :--- | :--- | :--- |
| Primary Brand | `teal_primary` | `#008B8B` | Headers, primary buttons, icons, dropdown strokes, active navigation |
| Primary Dark | `teal_dark` | `#006666` | Status bar, gradient end, badge text |
| Primary Light | `teal_light` | `#E0F2F2` | Course chips, badge backgrounds, subtle accents |
| Surface | `white` | `#FFFFFF` | Cards, form containers, bottom navigation bar |
| Background | `background_light` | `#F5F7F8` | Screen canvas behind cards |
| Primary Text | `dark_gray` | `#2D3436` | Titles, input text, labels |
| Secondary Text | `medium_gray` | `#5A6570` | Subtitles, metadata captions |
| Error | `error_red` | `#DC2626` | Validation errors, Sign Out & Cancel buttons |

### Responsiveness & Layout Techniques
- **`ScrollView` with `android:fillViewport="true"`** wraps form screens (`WelcomeActivity`, `LoginActivity`, `RegisterActivity`, Book Hall, Profile, Details) so content remains scrollable on smaller screens and with the on-screen keyboard open (`windowSoftInputMode="adjustResize"`).
- **`enableEdgeToEdge()`** paired with `ViewCompat.setOnApplyWindowInsetsListener(...)` pads system status and navigation bars cleanly across Android versions (API 24–37).
- **`MaterialCardView` + `TextInputLayout` (OutlinedBox)** gives consistent 12–20dp rounded corners, inline validation error messages, and password visibility toggles.

---

## 3. UI Implementation (5 Screens)

1. **Screen 1 — Welcome Screen** (`WelcomeActivity.kt`, `activity_welcome.xml`)
   - **UI:** Rounded teal gradient hero header (`bg_welcome_gradient.xml`), university logo badge (`ic_campus_logo.xml`), app title, summary card, **Login** primary button, and **Register** outlined button.
   - **Behavior:** Initializes the SQLite database on launch and checks `SessionManager.shouldAutoLogin()`; if the user previously signed in with **Remember Me**, it skips directly to `DashboardActivity`.

2. **Screen 2 — Login Screen** (`LoginActivity.kt`, `activity_login.xml`, `dialog_forgot_password.xml`)
   - **UI:** Teal header with **Back** button, `TextInputLayout` fields for **User ID** and **Password** (with eye toggle), **Remember Me** checkbox, **Forgot Password?** button, **Sign In** button, and **Register** link.
   - **Behavior:** Pre-fills saved User ID when Remember Me is enabled. Validates credentials against SQLite using salted PBKDF2 verification. **Forgot Password?** opens a real dialog (`dialog_forgot_password.xml`) that matches `User ID + Email` in SQLite and updates the password hash.

3. **Screen 3 — Register Screen** (`RegisterActivity.kt`, `activity_register.xml`)
   - **UI:** Teal header with **Back** button and card form with **Full Name**, **User ID**, **Email**, **Password**, **Confirm Password**, **Create Account** button, and **Sign In** link.
   - **Behavior:** Uses `ValidationUtils` to validate all inputs, checks SQLite for duplicate User IDs or Emails, hashes the password with a random 16-byte salt (`PasswordUtils`), inserts the row into `users`, and routes to `LoginActivity` with the User ID pre-filled.

4. **Screen 4 — Dashboard Screen** (`DashboardActivity.kt`, `activity_dashboard.xml`, `layout_tab_schedule.xml`, `layout_tab_book_hall.xml`, `layout_tab_profile.xml`, `item_schedule_card.xml`, `ScheduleAdapter.kt`)
   - **UI:** Teal greeting header (`Hello, <FirstName>` + User ID + today's date), 3-view tab container, and `BottomNavigationView` (`bottom_nav_dashboard.xml`):
     - **Schedule Tab:** **Today's Schedule** header + session count badge, **Course dropdown** (`MaterialAutoCompleteTextView` with `All Courses` + SQLite course codes), and a `RecyclerView` of schedule cards showing **Course Code**, **Status badge**, **Subject**, **Date**, **Time**, **Location**, **Academic Year**, and a **Check** button.
     - **Book Hall Tab:** Real reservation form with `DatePickerDialog`, time-slot/location/academic-year dropdowns, lecturer, and notes that inserts directly into SQLite and updates Today's Schedule.
     - **Profile Tab:** Displays user profile from SQLite, personal reservation count, and a working **Sign Out** button.

5. **Screen 5 — Reservation Details Screen** (`ReservationDetailsActivity.kt`, `activity_reservation_details.xml`)
   - **UI:** Teal header with **Back** button, status badge, course badge, and subject title; white detail card showing reference ID (`#RES-XXXX`), date, time slot, location, academic year, lecturer, room capacity, reserved-by ID, and session notes; bottom action bar with **Confirm Check-In** and **Cancel Reservation**.
   - **Behavior:** **Confirm Check-In** updates the row's status to `Checked In` in SQLite; **Cancel Reservation** prompts for confirmation and deletes the row from SQLite before returning to the Dashboard.

---

## 4. Navigation Flow

```mermaid
flowchart TD
    Launch(["App Launch: WelcomeActivity"]) --> CheckSession{"Remember Me\nSession Active?"}
    CheckSession -- Yes --> Dashboard["Screen 4: DashboardActivity"]
    CheckSession -- No --> Welcome["Screen 1: WelcomeActivity"]

    Welcome -- "Tap Login" --> Login["Screen 2: LoginActivity"]
    Welcome -- "Tap Register" --> Register["Screen 3: RegisterActivity"]

    Login -- "Tap Register" --> Register
    Login -- "Tap Forgot Password" --> ResetDlg["Reset Password Dialog\n(Updates SQLite)"]
    ResetDlg --> Login
    Register -- "Tap Sign In / Account Created" --> Login

    Login -- "Valid Credentials" --> Dashboard

    Dashboard -- "Bottom Nav: Schedule" --> TabSchedule["Today's Schedule + Course Filter"]
    Dashboard -- "Bottom Nav: Book Hall" --> TabBook["Book Hall Form (Inserts SQLite)"]
    Dashboard -- "Bottom Nav: Profile" --> TabProfile["User Profile + Sign Out"]

    TabSchedule -- "Tap Check / Card" --> Details["Screen 5: ReservationDetailsActivity"]
    Details -- "Back / Cancel Reservation" --> Dashboard
    TabProfile -- "Tap Sign Out" --> Welcome
```

### Back-Stack Handling
- Signing in clears the auth back stack (`FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK`) so pressing Back on the Dashboard exits cleanly instead of returning to the Login form.
- Signing out clears the task stack and returns to `WelcomeActivity`.
- `DashboardActivity.onResume()` reloads the course dropdown, today's schedule list, and reservation count so any Check-In or Cancellation made in `ReservationDetailsActivity` reflects immediately.

---

## 5. Database & Security Architecture
- **SQLite (`ReservationDbHelper.kt`):**
  - `users` table: `id`, `full_name`, `user_id` (UNIQUE), `email` (UNIQUE), `password_hash`, `password_salt`, `created_at`.
  - `reservations` table: `id`, `course_code`, `subject`, `reservation_date`, `time_slot`, `location`, `academic_year`, `lecturer_name`, `capacity`, `status`, `notes`, `reserved_by`. Pre-seeded with realistic lab and lecture hall sessions for today and tomorrow.
  - All queries use parameterized `?` placeholders and `use {}` cursor management.
- **Password Security (`PasswordUtils.kt`):**
  - Uses `PBKDF2WithHmacSHA256` (10,000 iterations, 256-bit key, unique 16-byte `SecureRandom` salt per user) and constant-time comparison (`MessageDigest.isEqual`).
