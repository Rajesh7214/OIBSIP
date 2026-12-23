import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {
    private final String userId;
    private final String holderName;
    private final String pin;
    private double balance;
    private final ArrayList<Transaction> transactions;

    public Account(String userId, String holderName, String pin, double initialBalance) {
        this.userId = userId;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    public String getUserId() {
        return userId;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    public boolean verifyPin(String enteredPin) {
        return this.pin.equals(enteredPin);
    }

    public void deposit(double amount) {
        balance += amount;
        transactions.add(new Transaction("Deposit", amount, "Cash deposit"));
    }

    public boolean withdraw(double amount) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        transactions.add(new Transaction("Withdraw", amount, "Cash withdrawal"));
        return true;
    }

    public boolean transferTo(Account recipient, double amount) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        recipient.balance += amount;
        transactions.add(new Transaction("Transfer Out", amount, "To " + recipient.getUserId()));
        recipient.transactions.add(new Transaction("Transfer In", amount, "From " + this.userId));
        return true;
    }

    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(transactions);
    }
}
