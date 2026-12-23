# ATM Interface

Console-based Java ATM simulation using object-oriented design across five classes. Built for Oasis Infobyte Java Development Task 3.

## Features

- User ID and PIN login (access denied after 3 incorrect attempts)
- Menu options:
  1. Transaction History (stored in an `ArrayList` per account)
  2. Withdraw (with `Insufficient Funds` check)
  3. Deposit
  4. Transfer (validates recipient and balance, updates and logs both accounts)
  5. Quit
- Rejects negative, zero, and non-numeric amounts

## Classes

- `src/Main.java` - Starts the ATM app
- `src/Bank.java` - Holds sample accounts and handles authentication
- `src/Account.java` - Manages balance, PIN verification, and transaction history
- `src/Transaction.java` - Represents a single timestamped transaction
- `src/ATM.java` - Handles login prompts, menu loop, and user input

## Sample Accounts

| User ID | Name | PIN | Starting Balance |
| :--- | :--- | :--- | :--- |
| `user101` | Aarav Sharma | `1234` | Rs. 10,000.00 |
| `user102` | Priya Nair | `5678` | Rs. 5,000.00 |
| `user103` | Rohan Verma | `4321` | Rs. 2,500.00 |

## Compile & Run

Uses only standard Java (no external libraries).

```powershell
javac -d out src/*.java
java -cp out Main
```

## Screenshots

Screenshots will be placed in `screenshots/`.
