/*
 * Week 4 - Objects that own other objects
 *
 * The customer owns the list. The list holds arrows. Neither is handed out.
 */
import java.util.ArrayList;
import java.util.List;

public class Customer {

    private static int lastIdIssued = 1000;

    private final String customerId;
    private String name;

    // private, so nobody outside can touch it.
    // final, so the customer always has exactly this list. What is in it
    // changes; which list it is does not.
    // Created here rather than in the constructor, so there is no path
    // through the code where a customer exists with no list at all.
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String name) {
        String checkedName = requireText(name, "Customer name");
        lastIdIssued++;
        this.customerId = "C-" + lastIdIssued;
        this.name = checkedName;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
        return value;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "Customer name");
    }

    // The customer makes the account rather than accepting one, so there is
    // no way to end up holding an account that belongs to somebody else.
    // Returning it is fine: the account is not secret. The list is.
    public Account openAccount(double openingBalance) {
        Account account = new Account(openingBalance);
        accounts.add(account);
        return account;
    }

    public Account findAccount(String accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }
        return null;
    }

    // A rule about the relationship between a customer and an account, so it
    // lives in the class that owns the relationship. It returns false rather
    // than throwing: trying to close a funded account is a normal thing to
    // attempt, not a bug.
    public boolean closeAccount(String accountNumber) {
        Account account = findAccount(accountNumber);
        if (account == null) {
            return false;
        }
        if (account.getBalance() > 0) {
            return false;
        }
        accounts.remove(account);
        return true;
    }

    // Find the right account and ask it. No arithmetic here, and no balance
    // rules here. If the overdraft policy changes next year, this method does
    // not change.
    public boolean withdrawFrom(String accountNumber, double amount) {
        Account account = findAccount(accountNumber);
        if (account == null) {
            return false;
        }
        return account.withdraw(amount);
    }

    // Calculated, never stored. A stored total would be a second fact that
    // has to agree with the first, and one of them would be wrong by Friday.
    public double getTotalBalance() {
        double total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

    public int getAccountCount() {
        return accounts.size();
    }

    // List.copyOf hands back a separate, unchangeable list. Returning
    // `accounts` itself would let the caller call clear() on it, and every
    // guarantee the methods above make would be gone.
    //
    // Be precise: the LIST is new. The accounts in it are the same accounts,
    // because a list holds arrows. Somebody with the copy can still deposit
    // into one. What is protected is which accounts this customer has.
    public List<Account> getAccounts() {
        return List.copyOf(accounts);
    }

    @Override
    public String toString() {
        return String.format("Customer %s %s (%d accounts, %.2f EUR)",
                customerId, name, accounts.size(), getTotalBalance());
    }
}