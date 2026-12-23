# Number Guessing Game

Console-based Java game where you try to guess a randomly generated number before running out of attempts. Built for Oasis Infobyte Java Development Task 2.

## Features

- Random number generated each round
- Three difficulty levels (defaults to Medium: `1–100`, `7` attempts)
  - Easy: `1–50`, `10` attempts
  - Medium: `1–100`, `7` attempts
  - Hard: `1–200`, `5` attempts
- Hints after each guess: `Too High!`, `Too Low!`, or `Correct!`
- Visible attempt counter and remaining attempts
- Reveals the answer with `You Lost!` if attempts run out
- Invalid inputs (non-numbers or out-of-range) do not consume an attempt
- Play-again prompt and round-by-round score summary (`Round X — guessed in Y attempts`)

## Compile & Run

Uses only standard Java (no external libraries).

```powershell
javac -d out src/NumberGuessingGame.java
java -cp out NumberGuessingGame
```

## Screenshots

Screenshots will be placed in `screenshots/`.
