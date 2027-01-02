-- Schema for Online Reservation System (SQLite / MySQL compatible)

CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(64) PRIMARY KEY,
    password VARCHAR(128) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservations (
    pnr VARCHAR(16) PRIMARY KEY,
    passenger_name VARCHAR(120) NOT NULL,
    train_number VARCHAR(16) NOT NULL,
    train_name VARCHAR(120) NOT NULL,
    class_type VARCHAR(40) NOT NULL,
    journey_date VARCHAR(10) NOT NULL,
    source_station VARCHAR(80) NOT NULL,
    destination_station VARCHAR(80) NOT NULL
);

-- Default demo accounts
INSERT INTO users (username, password) VALUES ('admin', 'admin123');
INSERT INTO users (username, password) VALUES ('user', 'pass123');
