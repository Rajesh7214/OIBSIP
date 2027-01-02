# Android Task 2 — To-Do App with Login

A secure multi-user Android task manager built with **Java**, **XML**, and **SQLite** featuring salted SHA-256 password hashing and user-specific task lists.

## Features Checklist
- [x] Login screen with email & password fields + Login button
- [x] Registration screen with name, email & password fields + duplicate email check
- [x] Passwords stored securely as salted **SHA-256** hashes (`salt:hash`) — never plain text
- [x] Logout button with confirmation dialog that clears the session and returns to login
- [x] Task list screen displaying only the logged-in user's tasks (`user_id` foreign key)
- [x] `"Add Task"` Floating Action Button opens a dialog for task name and optional notes
- [x] Mark tasks complete (strikethrough + dimmed visual state, persisted in SQLite)
- [x] Delete tasks permanently with confirmation dialog
- [x] Friendly empty state message when no tasks exist

## Project Structure
- `LoginActivity.java` / `RegisterActivity.java` — Authentication screens
- `TodoListActivity.java` — Main task list screen, Add Task dialog, Logout flow
- `TaskAdapter.java` — `RecyclerView` adapter with strikethrough toggle & delete action
- `DatabaseHelper.java` — `SQLiteOpenHelper` managing `users` and `tasks` tables
- `PasswordHasher.java` — Pure Java salted SHA-256 hashing utility
- `SessionManager.java` — `SharedPreferences` login session persistence
- `TaskItem.java` — Task data model

## How to Run
1. Open `Android-Task2-TodoAppWithLogin` in **Android Studio**.
2. Let Gradle sync (`compileSdk 34`, `minSdk 24`, JDK 17).
3. Run on an emulator or physical Android device.

## Screenshots
*(Add screenshots here before final submission.)*
