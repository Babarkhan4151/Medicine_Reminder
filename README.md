# Medicine Reminder System

A personal, offline-first Android medicine reminder app built with Java and XML.

## Part 1 – Assignment 2 (Common Screens)
Features:
- Splash, Login, Register, Forgot Password, Reset Password, Dashboard, Profile
- Input validation (email format, password length, password match)
- Simulated authentication using SharedPreferences
- Dashboard with 6 module cards (GridLayout)
- Light and dark mode (values-night colors)
- LinearLayout, GridLayout and ConstraintLayout used

Navigation flow:
Splash -> Login -> Dashboard -> Profile
Login -> Register -> Login
Login -> Forgot Password -> Reset Password -> Login

Demo login: demo@medicine.com / 123456

## Part 2 – Assignment 3 (Adapters, Data, Menus, Navigation)
New features:
- Internal SQLite Database (`DatabaseHelper` v1) storing `medicines` and `dose_history` tables with sample data.
- RecyclerView custom adapters (`MedicineAdapter`, `HistoryAdapter`) with `MaterialCardView` layouts and custom click listeners.
- Options menu (Add Medicine, SearchView filter, Sort A-Z, Clear History confirmation dialog, Logout).
- Context menu on long-press in All Medicines (Edit & Delete with confirmation dialog).
- Popup menu on 3-dot item overflow (Mark as Taken, Mark as Skipped, Snooze 10 min, Details dialog).
- Tabs: Today, All Medicines, and History (`HomeActivity` with `DrawerLayout`, `MaterialToolbar`, `TabLayout`, and `ViewPager2`).
- Navigation drawer: Dashboard, Today, All Medicines, History, Profile, Logout.
- 2-Column `GridLayout` Dashboard linking cards to specific ViewPager tabs via Intent extras.
- `AddEditMedicineActivity` form with TimePickerDialog and DatePickerDialog for creating/editing medicines and validation.
- Adaptive & Legacy custom app launcher icon (teal `#00796B` background + white capsule).

Data source: Internal SQLite database (`DatabaseHelper`).

Navigation flow:
Dashboard -> HomeActivity (tabs + drawer) -> Add/Edit Medicine

## Part 3 – Assignment 4 (Offline Sync, Web Services, WebView, Notifications & Alarms)
Features:
- **Offline Support & Cloud Sync**:
  - `AppPrefs` helper managing dark mode, reminder toggles, snooze duration, and last sync timestamp.
  - SQLite database upgraded to version 2 with `synced` column via `ALTER TABLE`.
  - `SyncManager`: Offline-first storage (`synced=0`). Sync button uploads unsynced records to JSONPlaceholder API (`HTTP POST https://jsonplaceholder.typicode.com/posts`) and updates status (`synced=1`). Performs `GET` request (`https://jsonplaceholder.typicode.com/posts?_limit=3`) to display two-way connection results.
  - Sync indicator icon on medicine item cards.
- **Web Service Integration (Drug Info)**:
  - `DrugInfoActivity`: OpenFDA API integration (`GET https://api.fda.gov/drug/label.json?search=openfda.generic_name:"<term>"&limit=1`).
  - Background networking via `HttpURLConnection` + `ExecutorService` + `Handler` (UI thread).
  - Displays Brand Name, Generic Name, Manufacturer, Purpose, Indications, Dosage, and Warnings with expand/collapse toggles ("Read more").
  - Postman test guide in `docs/POSTMAN_TESTS.md` and Postman Collection in `docs/MedicineReminder.postman_collection.json`.
- **WebView Mini Browser (Health Tips)**:
  - `HealthTipsActivity`: Address bar, navigation buttons (Back, Forward, Refresh), progress bar, error handling, search fallback to Google, and quick navigation chips (MedlinePlus, WHO, Mayo Clinic).
  - Web back history handling using AndroidX `OnBackPressedCallback`.
- **Notifications & Alarms**:
  - `NotificationHelper`: Notification channel `"medicine_reminders"`, action buttons (`Taken`, `Skipped`, `Snooze`).
  - `ReminderScheduler`: Real daily alarms using `AlarmManager` (`setExactAndAllowWhileIdle`), scheduling next occurrence within start/end dates.
  - `ReminderReceiver`: BroadcastReceiver triggering notifications when alarms fire.
  - `ActionReceiver`: BroadcastReceiver executing direct notification actions (`TAKEN` / `SKIPPED` dose history logging and `SNOOZE` rescheduling).
  - `BootReceiver`: `RECEIVE_BOOT_COMPLETED` restoring all active alarms upon device reboot.
  - Permission requests for `POST_NOTIFICATIONS` (Android 13+) and `SCHEDULE_EXACT_ALARM` (Android 12+).
- **Settings Screen**:
  - `SettingsActivity`: Dark mode selector, reminder notification toggle, snooze duration spinner (5/10/15 mins), manual "Sync now" button, and "Send test notification" button.
- **UI Polish & Design System**:
  - Logo variant `ic_logo_light` for dark/teal headers.
  - Dashboard header with rounded bottom corners, daily summary card (Scheduled, Taken, Pending) with progress bar, and module circle icons.
  - Layout animations (`fade_scale_in`, slide transitions) and design system tokens in `styles.xml` and `dimens.xml`.
