# Digital Library Management System

Web-based library system built with Java 17's built-in `HttpServer`, SQLite (JDBC), and plain HTML/CSS. Runs directly with `javac` / `java` without needing Maven or Tomcat. Built for Oasis Infobyte Java Development Task 5.

## Features

### Admin Module
- Admin login with full access to `/admin`
- Add new books (title, author, ISBN, category, quantity)
- Edit or delete existing books (blocks deleting books with active loans)
- View all issued books and due dates
- View and remove registered member accounts (protects admins and members with active loans)
- Mark overdue fines as paid
- View contact/query messages submitted by users

### User Module
- Register and log in
- Browse catalogue by category and search by title or author
- Issue available books (decrements stock and sets a 14-day due date)
- Return books (increments stock, updates next waiting reservation to `READY`)
- Automatic overdue fine calculation (`Rs. 5` per day late)
- Advance booking / reserve books that are currently out of stock
- Contact/query form saved to SQLite

## Default Accounts

- **Admin:** `admin` / `admin123`
- **Member:** `student1` / `pass123`

## Setup & Run

1. Install Java 17 (or newer).
2. Download `sqlite-jdbc-*.jar` from [xerial/sqlite-jdbc releases](https://github.com/xerial/sqlite-jdbc/releases) and place it inside `lib/` (recent 3.4x+ versions may also require `slf4j-api-*.jar` in `lib/`).
3. From this folder:

```powershell
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" Main
```

Open `http://localhost:8080` in your browser. `library.db` is created automatically on first run.

## Project Files

- `src/Main.java` - Starts the server and initializes SQLite
- `src/LibraryServer.java` - HTTP routes for user and admin views
- `src/LibraryDatabase.java` - SQLite schema, seed data, and `PreparedStatement` queries
- `src/SessionStore.java` - In-memory cookie session store
- `src/Html.java` - HTML escaping, page layout, and form parsing helpers
- `public/style.css` - Page styling
- `schema.sql` - SQL table definitions

## Screenshots

Screenshots will be placed in `screenshots/`.
