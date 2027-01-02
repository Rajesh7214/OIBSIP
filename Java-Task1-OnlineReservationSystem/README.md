# Java Task 1 — Online Reservation System

A **Java Swing GUI** railway reservation system featuring login authentication, ticket booking with automatic train-name lookup, unique PNR generation, PNR cancellation, and JDBC/SQLite persistence (`PreparedStatement`).

## Features Checklist
- [x] Login Form with username & password validation (denies invalid credentials)
- [x] Reservation Form: passenger name, train number, **auto-populated train name**, class type, date of journey (`YYYY-MM-DD`), source station, destination station
- [x] Insert/Book button generating a unique PNR number (`PNR` + 7 digits)
- [x] Booking confirmation dialog showing complete reservation details
- [x] Cancellation tab: PNR input + **Fetch Booking** button displaying full details
- [x] **Confirm Cancellation** button with `"Are you sure?"` dialog removing the record
- [x] Input validation: required fields, numeric train number, known train lookup, strict `YYYY-MM-DD` date validation, distinct source & destination
- [x] `schema.sql` included for SQLite / MySQL setup

## Demo Credentials
| Username | Password |
|---|---|
| `admin` | `admin123` |
| `user` | `pass123` |

## Sample Train Numbers
`12301` (Rajdhani Express), `12951` (Mumbai Rajdhani Express), `12002` (Shatabdi Express), `12627` (Karnataka Express), `12860` (Gitanjali Express), `12259` (Sealdah Duronto Express), `12424` (Dibrugarh Rajdhani Express), `12723` (Telangana Express)

## How to Compile & Run
### Quick Run (works immediately with JDK — automatic in-memory fallback)
```bash
cd Java-Task1-OnlineReservationSystem
javac *.java
java Main
```

### Persistent SQLite Mode (JDBC + `PreparedStatement`)
Download `sqlite-jdbc-<version>.jar` and run with it on the classpath:
```bash
javac *.java
java -cp ".;sqlite-jdbc.jar" Main   # Windows
# java -cp ".:sqlite-jdbc.jar" Main  # Linux / macOS
```

## Screenshots
*(Add screenshots of Login, Booking, and Cancellation tabs here before final submission.)*
