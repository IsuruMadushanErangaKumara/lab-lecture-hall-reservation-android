# Lab & Lecture Hall Reservation System — 2-Minute Presentation

> **Target Duration:** 2 minutes (~275 spoken words, 5 slides)

---

## Slide-by-Slide Deck Outline

### Slide 1: Title & Problem Statement *(0:00 – 0:20)*
- **Title:** Lab & Lecture Hall Reservation System
- **Tech Stack:** Kotlin • XML (Material 3) • SQLite • ViewBinding
- **Problem:** Students and lecturers need a quick, reliable mobile way to check today's lab/lecture hall schedule and manage room bookings without manual spreadsheets.

### Slide 2: User Onboarding & Security *(0:20 – 0:45)*
- **Screens:** Welcome Screen → Register Screen → Login Screen
- **Features:**
  - Consistent **Teal Green (`#008B8B`)**, **White**, and **Dark Gray** Material 3 UI.
  - Full form validation (`ValidationUtils`) + duplicate User ID/Email checks in SQLite.
  - **Remember Me** session persistence (`SessionManager`) and a working **Forgot Password** reset dialog.
  - Passwords secured with **PBKDF2WithHmacSHA256** and unique per-user random salts (`PasswordUtils`).

### Slide 3: Dashboard & Booking Workflow *(0:45 – 1:15)*
- **Screen:** Dashboard (`DashboardActivity`)
- **Features:**
  - **Today's Schedule** populated from SQLite with a live **Course dropdown** filter (`All Courses`, `CS101`, `SE204`, etc.).
  - Schedule cards display Date, Subject, Time, Location, Academic Year, Status badge, and a **Check** action button.
  - **3-Tab Bottom Navigation:** **Schedule**, **Book Hall** (creates real SQLite bookings with date picker & dropdowns), and **Profile** (user details + Sign Out).

### Slide 4: Reservation Details & Architecture *(1:15 – 1:45)*
- **Screen:** Reservation Details (`ReservationDetailsActivity`)
- **Features:**
  - Displays full booking metadata (Reference ID, Room Capacity, Lecturer, Equipment Notes).
  - **Confirm Check-In** updates the status in SQLite to `Checked In`.
  - **Cancel Reservation** deletes the record after confirmation and refreshes the Dashboard.
- **Clean Architecture:** Separation across `model/`, `data/` (`ReservationDbHelper`), `adapter/` (`ScheduleAdapter`), and `util/` (`PasswordUtils`, `SessionManager`, `ValidationUtils`).

### Slide 5: Testing & Conclusion *(1:45 – 2:00)*
- **Verification:** Unit tests (`ReservationSecurityAndValidationTest`) verify password hashing, salt uniqueness, and validation rules; full debug APK built cleanly (`assembleDebug`).
- **Conclusion:** Zero dummy buttons — every control performs real SQLite and navigation operations.

---

## 2-Minute Spoken Script

> **[0:00 – 0:20 | Slide 1]**  
> "Hello everyone. Today I am presenting my Android application, the **Lab & Lecture Hall Reservation System**, built with **Kotlin**, **XML layouts**, and a local **SQLite** database. Universities manage dozens of labs and lecture halls every day, so this app gives students and lecturers one clean mobile portal to check daily room schedules and manage reservations."
>
> **[0:20 – 0:45 | Slide 2]**  
> "The app uses a **Teal Green, White, and Dark Gray** Material 3 interface. Users start at the **Welcome Screen**, where they can navigate to **Register** or **Login**. During registration, all fields are validated—checking email format, password strength, and duplicate IDs in SQLite. For security, passwords are never stored in plain text; they are hashed using **PBKDF2WithHmacSHA256** with a unique random salt per user. On the Login screen, users also have a working **Remember Me** option and a **Forgot Password** dialog that verifies their User ID and Email before resetting their password in SQLite."
>
> **[0:45 – 1:15 | Slide 3]**  
> "Once signed in, users land on the **Dashboard**. It displays **Today's Schedule** backed by SQLite, with a dynamic **Course dropdown** to filter sessions by course code. Each card clearly shows the date, subject, time slot, location, academic year, and a **Check** button. Using the **Bottom Navigation**, users can also switch to **Book Hall** to reserve a new lab or lecture hall into SQLite, or open **Profile** to view their account statistics and sign out."
>
> **[1:15 – 1:45 | Slide 4]**  
> "Tapping **Check** on any schedule card opens the **Reservation Details** screen. Here, users can view the complete booking details—including lecturer, room capacity, and equipment notes—and either **Confirm Check-In**, which updates the status in SQLite, or **Cancel Reservation**, which removes the booking with a confirmation prompt."
>
> **[1:45 – 2:00 | Slide 5]**  
> "Under the hood, the codebase is organized cleanly into models, utilities, adapters, and `ReservationDbHelper`, with unit tests verifying password hashing and input validation. Every button in the app performs a real SQLite or navigation action. Thank you for watching!"
