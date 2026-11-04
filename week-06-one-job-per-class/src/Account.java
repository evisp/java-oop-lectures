/*
 * Week 6 - One job per class
 *
 * Two changes from week 5.
 *
 * An account now has a type, and the type is an AccountType rather than a
 * String. Open AccountType.java first, because that is the lesson.
 *
 * And nothing in this file talks to a screen. Grep the whole class for
 * "out" and you get nothing. This class holds money and enforces rules.
 * Saying things out loud is somebody else's job, and in week 13 that
 * somebody becomes a window.
 */
import java.util.Objects;

public class Account {

    private static int lastNumberIssued = 1000;

    private final String accountNumber;
    private final AccountType type;
    private double balance;

    public Account(AccountType type, double openingBalance) {
        if (type == null) {
            throw new IllegalArgumentException("An account needs a type.");
        }
        if (openingBalance < 0) {
            throw new IllegalArgumentException(
                    "An account cannot open with a negative balance: " + openingBalance);
        }
        lastNumberIssued++;
        this.accountNumber = "AC-" + lastNumberIssued;
        this.type = type;
        this.balance = openingBalance;
    }

    // For an account that already has a number, because it came back from
    // somewhere outside the program. Does not touch the counter.
    public Account(String accountNumber, AccountType type, double balance) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("An account number cannot be blank.");
        }
        if (type == null) {
            throw new IllegalArgumentException("An account needs a type.");
        }
        if (balance < 0) {
            throw new IllegalArgumentException(
                    "An account cannot hold a negative balance: " + balance);
        }
        this.accountNumber = accountNumber;
        this.type = type;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getType() {
        return type;
    }

    public double getBalance() {
        return balance;
    }

    public static int getAccountsOpened() {
        return lastNumberIssued - 1000;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A deposit must be positive: " + amount);
        }
        balance += amount;
    }

    /*
     * Here is what the enum bought you.
     *
     * The rate is data, and data fits in a field, so it lives on the type
     * and this method is one line. Add a fourth account type and this
     * method does not change at all.
     */
    public double applyMonthlyInterest() {
        double interest = balance * type.getMonthlyInterestRate();
        balance += interest;
        return interest;
    }

    /*
     * And here is what it could not buy you.
     *
     * How much may be taken out is not a number you can store. CHECKING
     * stops at zero, SAVINGS has to keep a hundred in it, and a term
     * deposit refuses outright. Three different rules, not three different
     * values, so no field can hold them.
     *
     * So there is a switch. Read the default branch below and ask what it
     * is really telling you. Every account type is listed, yet the compiler
     * still cannot promise you covered them all, so you are forced to write
     * a branch you hope never runs. Add a fourth type and this method
     * silently takes the default and refuses every withdrawal.
     *
     * That is the problem week 7 exists to solve.
     */
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A withdrawal must be positive: " + amount);
        }

        // The arrow form. No break, and no falling through to the next case.
        double lowestAllowed;
        switch (type) {
            case CHECKING -> lowestAllowed = 0.00;
            case SAVINGS -> lowestAllowed = 100.00;
            case TERM_DEPOSIT -> {
                return false;
            }
            default -> {
                return false;
            }
        }

        if (balance - amount < lowestAllowed) {
            return false;
        }
        balance -= amount;
        return true;
    }

    // Same account when the numbers match. The balance and the type do not
    // come into it.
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

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }

    // The type prints its own label, so there is no switch here either.
    @Override
    public String toString() {
        return String.format("%s %s: %.2f EUR", type.getLabel(), accountNumber, balance);
    }
}
