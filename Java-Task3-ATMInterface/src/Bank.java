import java.util.HashMap;
import java.util.Map;

public class Bank {
    private final Map<String, Account> accounts = new HashMap<>();

    public Bank() {
        addAccount(new Account("user101", "Aarav Sharma", "1234", 10000.00));
        addAccount(new Account("user102", "Priya Nair", "5678", 5000.00));
        addAccount(new Account("user103", "Rohan Verma", "4321", 2500.00));
    }

    public void addAccount(Account account) {
        accounts.put(account.getUserId(), account);
    }

    public Account findAccount(String userId) {
        return accounts.get(userId);
    }

    public Account authenticate(String userId, String pin) {
        Account account = accounts.get(userId);
        if (account != null && account.verifyPin(pin)) {
            return account;
        }
        return null;
    }
}
