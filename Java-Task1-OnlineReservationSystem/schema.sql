-- Schema for Task 1: Online Reservation System (SQLite)

CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS trains (
    train_number INTEGER PRIMARY KEY,
    train_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS reservations (
    pnr TEXT PRIMARY KEY,
    passenger_name TEXT NOT NULL,
    train_number INTEGER NOT NULL,
    train_name TEXT NOT NULL,
    class_type TEXT NOT NULL,
    journey_date TEXT NOT NULL,
    source_station TEXT NOT NULL,
    destination_station TEXT NOT NULL,
    FOREIGN KEY (train_number) REFERENCES trains (train_number)
);

-- Sample trains (used to auto-populate train name from train number)
INSERT OR IGNORE INTO trains (train_number, train_name) VALUES
    (12301, 'Howrah Rajdhani'),
    (12951, 'Mumbai Rajdhani'),
    (12627, 'Karnataka Express'),
    (12002, 'Bhopal Shatabdi'),
    (12430, 'Lucknow AC Superfast');
