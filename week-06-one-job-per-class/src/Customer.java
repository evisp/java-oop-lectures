/*
 * Week 6 - One job per class
 *
 * Two changes from week 5. openAccount now takes an AccountType, and there
 * is a new applyMonthlyInterest that asks each account to pay its own.
 *
 * Nothing here talks to a screen either. This class keeps a list and
 * answers questions about it.
 */
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Customer {

    private static int lastIdIssued = 1000;

    private final String customerId;
    private String name;

    // private, so nothing outside can touch it.
    // final, so this customer always has exactly this list.
    // created here, so no customer exists without one.
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String name) {
        this.name = requireText(name, "customer name");
        lastIdIssued++;
        this.customerId = "C-" + lastIdIssued;
    }

    // One rule, one place. Static because it touches no fields.
    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "A " + label + " cannot be blank.");
        }
        return value.trim();
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    // Allowed, because people change their names. The id never changes.
    public void setName(String name) {
        this.name = requireText(name, "customer name");
    }

    // The customer makes the account rather than accepting one, so it can
    // never end up holding an account that belongs to somebody else.
    public Account openAccount(AccountType type, double openingBalance) {
        Account account = new Account(type, openingBalance);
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
    // rules here. If the overdraft policy changes next year, this does not.
    public boolean withdrawFrom(String accountNumber, double amount) {
        Account account = findAccount(accountNumber);
        if (account == null) {
            return false;
        }
        return account.withdraw(amount);
    }

    // Calculated, never stored. Two copies of one number would disagree.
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

    // Ask each account to pay its own interest. The customer does not know
    // the rates and does not want to. Returns what was paid in total.
    public double applyMonthlyInterest() {
        double paid = 0;
        for (Account account : accounts) {
            paid += account.applyMonthlyInterest();
        }
        return paid;
    }

    // A new list holding the same accounts. Nobody can change which accounts
    // this customer has. They can still deposit into one, and that is correct.
    public List<Account> getAccounts() {
        return List.copyOf(accounts);
    }

    // Same decision as Account. The id says who this is. The name does not,
    // because two people can share a name and one person can change theirs.
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Customer)) {
            return false;
        }
        Customer that = (Customer) other;
        return customerId.equals(that.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }

    @Override
    public String toString() {
        return String.format("Customer %s (%s): %d account(s), %.2f EUR",
                customerId, name, accounts.size(), getTotalBalance());
    }
}
