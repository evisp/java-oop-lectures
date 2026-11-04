/*
 * Week 8 - Many classes, one call
 *
 * One change from week 7: this class now implements HasBalance.
 *
 * Nothing was rearranged to make that fit. Two short methods at the bottom
 * and it was done, because the class could already answer both questions.
 * A Customer is not a kind of Account and never will be. It can still be
 * asked the same two questions as one.
 */
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Customer implements HasBalance {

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
            throw new IllegalArgumentException("A " + label + " cannot be blank.");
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
     * The customer still makes the account rather than accepting one, so it
     * can never end up holding an account that belongs to somebody else.
     * What has changed is that there are now three classes it could make.
     *
     * So one switch survives, and this is the right place for it. Somewhere
     * a choice a person made has to turn into an object, and that happens
     * once, here. In week 6 the same decision was being made again in every
     * method that cared about account type.
     *
     * Two things to notice.
     *
     * This is a switch expression, not a switch statement. It produces a
     * value, and because every constant of AccountType is listed, the
     * compiler can prove it is complete. There is no default branch, and
     * none is allowed. Compare that with the default you were forced to
     * write in week 6, the one that could never run.
     *
     * And add a fourth account type now. This file stops compiling until
     * you handle it. In week 6 it compiled and quietly did the wrong thing.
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

    /*
     * This method did not change, and that is the whole of week 7 in one
     * place. It calls applyMonthlyInterest on an Account. Three different
     * methods in three different files run, and this loop cannot tell and
     * does not need to.
     *
     * No if. No switch. No getType. Add a fourth kind of account and this
     * method is already finished.
     */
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

    /*
     * The two methods HasBalance asks for.
     *
     * getTotalBalance was already here and is the better name, because it
     * says the number is added up rather than held. The interface fixes the
     * name it wants, so getBalance calls the one that does the work. There
     * is still exactly one piece of arithmetic in this class.
     *
     * This is normal. An interface is a shared vocabulary, and sometimes
     * your own word for something is clearer than the shared one. Keep
     * both and have one call the other.
     */
    @Override
    public String getLabel() {
        return String.format("Customer %s (%s)", customerId, name);
    }

    @Override
    public double getBalance() {
        return getTotalBalance();
    }

    @Override
    public String toString() {
        return String.format("%s: %d account(s), %.2f EUR",
                getLabel(), accounts.size(), getTotalBalance());
    }
}
