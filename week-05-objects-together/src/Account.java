/*
 * Week 5 - Objects working together
 *
 * Almost all of this is week 4. Put the two files side by side and the only
 * new things are a second constructor and, at the bottom, equals and hashCode.
 */
import java.util.Objects;

public class Account {

    private static int lastNumberIssued = 1000;

    private final String accountNumber;
    private double balance;

    /*
     * The normal way to make an account. The number is issued here and can
     * never change afterwards, which is what final says.
     */
    public Account(double openingBalance) {
        if (openingBalance < 0) {
            throw new IllegalArgumentException(
                    "An account cannot open with a negative balance: " + openingBalance);
        }
        lastNumberIssued++;
        this.accountNumber = "AC-" + lastNumberIssued;
        this.balance = openingBalance;
    }

    /*
     * The other way. Use this when the account already has a number, which
     * happens when it comes back from somewhere outside the program. It does
     * not touch the counter, because that number was issued once already.
     *
     * This is also the only way to end up with two Account objects carrying
     * the same number, which is exactly the case equals has to get right.
     */
    public Account(String accountNumber, double balance) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("An account number cannot be blank.");
        }
        if (balance < 0) {
            throw new IllegalArgumentException(
                    "An account cannot hold a negative balance: " + balance);
        }
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    // Counts the accounts this program opened. Restored accounts were opened
    // some other time, so they are not counted here.
    public static int getAccountsOpened() {
        return lastNumberIssued - 1000;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A deposit must be positive: " + amount);
        }
        balance += amount;
    }

    // Two kinds of no. A non-positive amount is a bug in the caller, so it
    // throws. Not enough money is an ordinary outcome, so it returns false.
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A withdrawal must be positive: " + amount);
        }
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        return true;
    }

    /*
     * Two accounts are the same account when the numbers match. The balance
     * does not come into it. An account with 300 in it this morning and 500
     * in it this afternoon is the same account, not a different one.
     *
     * Equality is a decision you make about your own class, not a fact Java
     * can work out for you.
     *
     * The parameter has to be Object. This compiles too:
     *
     *     public boolean equals(Account other)
     *
     * and it is a different method that happens to share a name. The library
     * never calls it, so contains() and remove() quietly go back to comparing
     * identity. The @Override below is what stops you shipping that bug: the
     * compiler refuses it if the signature is wrong.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Account)) {
            return false;
        }
        Account that = (Account) other;
        return accountNumber.equals(that.accountNumber);
    }

    /*
     * The contract: two objects that are equal must return the same hash code.
     * Break it and the collections that use hashing to find things fast will
     * lose your object, and the bug will not look like this method.
     *
     * The rule that keeps you safe is simple. Build the hash from exactly the
     * fields equals compares, and no others.
     */
    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }

    @Override
    public String toString() {
        return String.format("Account %s: %.2f EUR", accountNumber, balance);
    }
}
