# Online Examination System

Java Swing quiz/exam application using `CardLayout`, `ButtonGroup`, and a 30-minute `javax.swing.Timer` countdown. Built for Oasis Infobyte Java Development Task 4.

## Features

- Login screen (`student` / `pass123`)
- Profile update screen to change display name and password before starting
- One MCQ displayed at a time (10 Java/CS questions) with 4 radio button options
- `Next` and `Previous` navigation that preserves selected answers
- Live 30-minute countdown timer that auto-submits when it hits `00:00`
- Manual submit button with a confirmation prompt (warns if any questions are unanswered)
- Result screen showing score (`X / 10`), time taken, and a full correct/incorrect breakdown
- Window-close confirmation dialog during an active exam
- `Logout` button on the result screen returning to login

## Files

- `src/Main.java` - Launches the Swing window
- `src/ExamFrame.java` - Login, profile, exam, and result screens managed via `CardLayout`
- `src/ExamData.java` - List of 10 multiple-choice questions
- `src/Question.java` - Model for a single MCQ
- `src/User.java` - Holds login credentials and display name

## Compile & Run

Uses only standard Java (no external libraries).

```powershell
javac -d out src/*.java
java -cp out Main
```

## Screenshots

Screenshots will be placed in `screenshots/`.
