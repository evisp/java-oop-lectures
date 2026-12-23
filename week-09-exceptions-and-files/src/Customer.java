/*
 * Week 9 - Exceptions and files
 *
 * Session 1. withdrawFrom passes the bank's exceptions on: it declares
 * "throws BankException" instead of answering false, so the caller learns
 * why a withdrawal failed. Declaring the parent class covers every kind of
 * refusal, the same way a List<Account> holds every kind of account.
 *
 * Session 2. A customer can be rebuilt from a file with the id it already
 * had, and its accounts with theirs. Customer implements Serializable, so
 * a whole bank can also be written as objects.
 */
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Customer implements HasBalance, Serializable {

    private static final long serialVersionUID = 1L;

    private static int lastIdIssued = 1000;

    private final String customerId;
    private String name;

    // private, so nothing outside can touch it.
    // final, so this customer always has exactly this list.
    // created here, so no customer exists without one.
    // The object is an ArrayList, which can be saved. The declared type,
    // List, does not promise that, so the compiler warns. We know which
    // list we created, so the warning is silenced for this field only.
    @SuppressWarnings("serial")
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String name) {
        this.name = requireText(name, "customer name");
        lastIdIssued++;
        this.customerId = "C-" + lastIdIssued;
    }

    // For a customer that came back from a file, with the id it already had.
    // Does not touch the counter: BankStorage moves it once the whole file
    // has loaded.
    public Customer(String customerId, String name) {
        this.name = requireText(name, "customer name");
        this.customerId = requireText(customerId, "customer id");
    }

    // Static fields are not saved with objects, so after a load BankStorage
    // calls this for every customer.
    public static void noteIdInUse(String customerId) {
        try {
            int number = Integer.parseInt(customerId.substring(2));
            lastIdIssued = Math.max(lastIdIssued, number);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            // Not in the usual C-1234 form. Nothing to move past.
        }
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

    // From HasBalance.
    @Override
    public String getLabel() {
        return name + " (" + customerId + ")";
    }

    // Allowed, because people change their names. The id never changes.
    public void setName(String name) {
        this.name = requireText(name, "customer name");
    }

    /*
     * The customer makes the account rather than accepting one, so it can
     * never end up holding an account that belongs to somebody else.
     *
     * The one switch left in the program: it turns the type the user chose
     * into the right class. new Account(...) is not an option any more,
     * because Account is abstract.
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

    // An account that came back from a file, with its number and balance.
    public Account restoreAccount(String accountNumber, AccountType type,
                                  double balance) {
        Account account = switch (type) {
            case CHECKING -> new CheckingAccount(accountNumber, balance);
            case SAVINGS -> new SavingsAccount(accountNumber, balance);
            case TERM_DEPOSIT ->
                    new TermDepositAccount(accountNumber, balance);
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

    // Find the right account and ask it. A missing account is now an
    // exception too, and so is anything the account refuses.
    public void withdrawFrom(String accountNumber, double amount)
            throws BankException {
        Account account = findAccount(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        account.withdraw(amount);
    }

    // From HasBalance. Calculated, never stored: two copies of one number
    // would disagree.
    @Override
    public double getBalance() {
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
                customerId, name, accounts.size(), getBalance());
    }
}
