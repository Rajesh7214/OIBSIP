# Android Task 3 — Calculator Application

A dark-themed Android calculator app built with Java and XML featuring a `GridLayout` keypad and a custom recursive-descent expression parser (no `eval`).

## Features Checklist
- [x] Display `TextView` showing current input/result plus expression history preview
- [x] Number buttons (`0–9`) and decimal point (`.`)
- [x] Operator buttons: `+`, `−`, `×`, `÷`
- [x] Equals (`=`) button evaluating expressions with standard operator precedence (`×`/`÷` before `+`/`−`)
- [x] Clear (`C`) button to reset the display
- [x] Backspace (`⌫`) button to remove the last entered character
- [x] Safe division-by-zero handling (displays `"Error"`)
- [x] Keypad arranged with `GridLayout` in XML
- [x] Handles rapid/repeated taps safely (prevents duplicate decimals, replaces trailing operators, handles unary minus)

## Project Structure
- `app/src/main/java/com/oasis/calculator/MainActivity.java` — Button listeners and display updates
- `app/src/main/java/com/oasis/calculator/CalculatorEngine.java` — Pure Java `StringBuilder`-backed state and expression evaluator
- `app/src/main/res/layout/activity_main.xml` — `GridLayout` button grid and dark display panel
- `app/src/main/res/values/` — Colors, strings, and button styles

## How to Run
1. Open the `Android-Task3-Calculator` folder in **Android Studio**.
2. Let Gradle sync (compileSdk 34, minSdk 24, JDK 17).
3. Launch on an Android emulator or physical device.

## Screenshots
*(Add screenshots or screen recording captures here before final submission.)*
