/*
 * Week 7 - Inheritance
 *
 * One change from week 6, in openAccount. Everything else works with
 * Account and never asks which kind of account it is holding.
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

    /*
     * The customer makes the account rather than accepting one, so it can
     * never end up holding an account that belongs to somebody else.
     *
     * The one switch left in the program. Somewhere, something has to turn
     * "the user chose savings" into "new SavingsAccount", and this is the
     * place that creates accounts. It is a switch expression, so a fourth
     * constant in AccountType stops this compiling until it has a class.
     *
     * After this line nothing asks which kind of account it is. Every other
     * method holds an Account and calls its methods, and the object runs
     * its own version.
     */
    public Account openAccount(AccountType type, double openingBalance) {
        Account account = switch (type) {
            case CHECKING -> new CheckingAccount(openingBalance);
            case SAVINGS -> new SavingsAccount(openingBalance);
            case TERM_DEPOSIT -> new TermDepositAccount(openingBalance);
        };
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

    // Find the right account and ask it. Which withdraw runs depends on the
    // account: a current account charges its fee, a savings account keeps
    // its 100 EUR. This method does not know and does not need to.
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

    // Ask each account to pay its own interest. A current account also
    // starts its free withdrawals again. Returns what was paid in total.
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
