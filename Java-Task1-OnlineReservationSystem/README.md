# Online Reservation System

Java Swing desktop app backed by SQLite (JDBC) for booking and cancelling train tickets. Built for Oasis Infobyte Java Development Task 1.

## Features

- Login screen backed by SQLite (`users` table, SHA-256 hashed password)
- Booking form with auto-populated train name from train number
- Input validation for empty fields, numeric train number, and `YYYY-MM-DD` date format
- Unique PNR generation (`PNR` + 6 digits) with confirmation popup
- Cancellation tab to fetch a booking by PNR and delete it after confirmation
- Uses `PreparedStatement` for all SQL queries

## Default Login & Sample Trains

- **Username:** `admin`
- **Password:** `admin123`
- **Train numbers:** `12301` (Howrah Rajdhani), `12951` (Mumbai Rajdhani), `12627` (Karnataka Express), `12002` (Bhopal Shatabdi), `12430` (Lucknow AC Superfast)

## Setup

1. Install Java 17 (or newer).
2. Download `sqlite-jdbc-*.jar` from [xerial/sqlite-jdbc releases](https://github.com/xerial/sqlite-jdbc/releases) and place it inside `lib/`.
   *(If you use a recent 3.4x+ build, also place `slf4j-api-*.jar` in `lib/` if Java asks for it.)*
3. Compile and run from this folder:

```powershell
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" Main
```

The database file `reservation.db` is created automatically on first run (matching `schema.sql`).

## Project Files

- `src/Main.java` - Starts the app and checks the database connection
- `src/Database.java` - SQLite connection, table setup, seed data, and queries
- `src/Reservation.java` - Simple data class for a booking
- `src/LoginFrame.java` - Login window
- `src/MainFrame.java` - Main window with Book and Cancel tabs
- `src/ReservationPanel.java` - Ticket booking form
- `src/CancelPanel.java` - PNR lookup and cancellation screen
- `schema.sql` - SQL table definitions and sample trains

## Screenshots

Screenshots will be placed in `screenshots/`.
