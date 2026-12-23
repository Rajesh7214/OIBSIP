import java.util.List;
import java.util.Scanner;

public class ATM {
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final Bank bank;
    private final Scanner scanner;

    public ATM(Bank bank, Scanner scanner) {
        this.bank = bank;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("=========================================");
        System.out.println("             ATM INTERFACE               ");
        System.out.println("=========================================");
        System.out.println("Demo accounts: user101/1234 | user102/5678 | user103/4321");

        Account currentUser = login();
        if (currentUser == null) {
            System.out.println("\nToo many failed attempts. Access denied.");
            return;
        }

        System.out.printf("%nWelcome, %s!%nCurrent Balance: Rs. %.2f%n",
                currentUser.getHolderName(), currentUser.getBalance());
        runMenu(currentUser);
    }

    private Account login() {
        int attempts = 0;
        while (attempts < MAX_LOGIN_ATTEMPTS) {
            System.out.print("\nUser ID: ");
            String userId = scanner.nextLine().trim();
            System.out.print("PIN: ");
            String pin = scanner.nextLine().trim();

            Account account = bank.authenticate(userId, pin);
            if (account != null) {
                return account;
            }

            attempts++;
            int left = MAX_LOGIN_ATTEMPTS - attempts;
            if (left > 0) {
                System.out.println("Invalid User ID or PIN. Attempts left: " + left);
            }
        }
        return null;
    }

    private void runMenu(Account account) {
        boolean active = true;
        while (active) {
            System.out.println("\n-----------------------------------------");
            System.out.println("  1. Transaction History");
            System.out.println("  2. Withdraw");
            System.out.println("  3. Deposit");
            System.out.println("  4. Transfer");
            System.out.println("  5. Quit");
            System.out.println("-----------------------------------------");
            System.out.print("Choose an option (1-5): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showHistory(account);
                case "2" -> handleWithdraw(account);
                case "3" -> handleDeposit(account);
                case "4" -> handleTransfer(account);
                case "5" -> {
                    System.out.println("\nThank you for using the ATM. Goodbye!");
                    active = false;
                }
                default -> System.out.println("Invalid choice. Enter a number from 1 to 5.");
            }
        }
    }

    private void showHistory(Account account) {
        List<Transaction> history = account.getTransactionHistory();
        System.out.println("\n=========================================");
        System.out.printf("Account: %s (%s)%n", account.getHolderName(), account.getUserId());
        System.out.printf("Balance: Rs. %.2f%n", account.getBalance());
        System.out.println("-----------------------------------------");
        if (history.isEmpty()) {
            System.out.println("No transactions yet in this session.");
        } else {
            for (Transaction tx : history) {
                System.out.println("  " + tx);
            }
        }
        System.out.println("=========================================");
    }

    private void handleWithdraw(Account account) {
        double amount = readPositiveAmount("Enter withdrawal amount: Rs. ");
        if (amount < 0) {
            return;
        }

        if (!account.withdraw(amount)) {
            System.out.println("Insufficient Funds");
            return;
        }
        System.out.printf("Withdrew Rs. %.2f. New balance: Rs. %.2f%n", amount, account.getBalance());
    }

    private void handleDeposit(Account account) {
        double amount = readPositiveAmount("Enter deposit amount: Rs. ");
        if (amount < 0) {
            return;
        }

        account.deposit(amount);
        System.out.printf("Deposited Rs. %.2f. New balance: Rs. %.2f%n", amount, account.getBalance());
    }

    private void handleTransfer(Account sender) {
        System.out.print("Enter recipient User ID: ");
        String recipientId = scanner.nextLine().trim();

        if (recipientId.equals(sender.getUserId())) {
            System.out.println("You cannot transfer money to your own account.");
            return;
        }

        Account recipient = bank.findAccount(recipientId);
        if (recipient == null) {
            System.out.println("Recipient account not found.");
            return;
        }

        double amount = readPositiveAmount("Enter transfer amount: Rs. ");
        if (amount < 0) {
            return;
        }

        if (!sender.transferTo(recipient, amount)) {
            System.out.println("Insufficient Funds");
            return;
        }
        System.out.printf("Transferred Rs. %.2f to %s (%s). New balance: Rs. %.2f%n",
                amount, recipient.getHolderName(), recipient.getUserId(), sender.getBalance());
    }

    private double readPositiveAmount(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        double amount;
        try {
            amount = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return -1;
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Amount must be a positive number.");
            return -1;
        }
        return amount;
    }
}
