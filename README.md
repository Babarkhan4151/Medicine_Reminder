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
- SQLite database (medicines, dose_history) with sample data
- RecyclerView custom adapters (MedicineAdapter, HistoryAdapter)
- Options menu (Add, Search, Sort A-Z, Clear History, Logout)
- Context menu (long-press: Edit, Delete)
- Popup menu (Taken, Skipped, Snooze, Details)
- Tabs: Today / All Medicines / History
- Navigation drawer: Dashboard, Today, All Medicines, History, Profile, Logout
- Add/Edit medicine form with date and time pickers and validation
- App launcher icon

Data source: Internal SQLite database (DatabaseHelper).

Navigation flow:
Dashboard -> HomeActivity (tabs + drawer) -> Add/Edit Medicine
