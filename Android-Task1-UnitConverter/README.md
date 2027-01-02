# Android Task 1 — Unit Converter Application

An Android app built with Java and XML that converts measurements across **Length**, **Weight**, **Volume**, and **Temperature** with real-time input validation.

## Features Checklist
- [x] Numeric input field (`EditText`) for the value to be converted
- [x] Source unit dropdown (`Spinner`)
- [x] Target unit dropdown (`Spinner`)
- [x] Swap button to reverse source and target units quickly
- [x] Convert and Clear buttons
- [x] Result `TextView` displaying the converted value with its unit label and formula summary
- [x] Supports **4 measurement categories**: Length, Weight, Volume, and Temperature
- [x] Input validation via `Toast` messages for empty, non-numeric, negative (where invalid), and below-absolute-zero temperature inputs
- [x] Category selector (`Spinner`) that resets unit dropdowns automatically

## Project Structure
- `app/src/main/java/com/oasis/unitconverter/MainActivity.java` — UI wiring, Spinners, Toast validation
- `app/src/main/java/com/oasis/unitconverter/UnitConverterEngine.java` — Pure Java conversion engine (Length, Weight, Volume, Temperature)
- `app/src/main/res/layout/activity_main.xml` — Clean Material card-based UI
- `app/src/main/res/values/` — Colors, strings, and theme resources

## How to Run
1. Open the `Android-Task1-UnitConverter` folder in **Android Studio** (Hedgehog / Iguana or newer).
2. Let Gradle sync (compileSdk 34, minSdk 24, JDK 17).
3. Run the app on an Android emulator or physical device.

## Screenshots
*(Add screenshots or screen recording captures here before final submission.)*
