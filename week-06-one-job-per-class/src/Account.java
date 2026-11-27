/*
 * Week 6 - One job per class
 *
 * Two changes from week 5.
 *
 * An account now has a type, and the type is an AccountType, not a String.
 * Read AccountType.java first.
 *
 * Nothing in this class talks to a screen. Search it for System.out and you
 * will find nothing. It holds a balance and enforces the rules about it.
 * Telling a person what happened is BankConsole's job.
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
                    "An account cannot open with a negative balance: "
                    + openingBalance);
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
            throw new IllegalArgumentException(
                    "An account number cannot be blank.");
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
            throw new IllegalArgumentException(
                    "A deposit must be positive: " + amount);
        }
        balance += amount;
    }

    // The rate is data, so it lives on the type. This method asks the type
    // for it and never needs to know which type it is. A fourth account
    // type would not change a line here.
    public double applyMonthlyInterest() {
        double interest = balance * type.getMonthlyInterestRate();
        balance += interest;
        return interest;
    }

    /*
     * How much may be taken out is a rule, not a number. A current account
     * stops at zero, a savings account keeps 100 in, and a term deposit
     * refuses every withdrawal. No field on the enum can hold that, so the
     * rules are written here, one per type.
     *
     * This is a switch expression: it produces a value, and the compiler
     * checks that every constant of AccountType has a case. Add a fourth
     * constant and this method stops compiling until you write its rule.
     *
     * Notice what that means, though. The rules for a savings account live
     * here, inside Account, next to the rules for every other type. Each
     * new method that depends on the type would need its own switch.
     * Week 7 gives each type a class of its own instead.
     */
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A withdrawal must be positive: " + amount);
        }

        boolean allowed = switch (type) {
            case CHECKING -> balance - amount >= 0.00;
            case SAVINGS -> balance - amount >= 100.00;
            case TERM_DEPOSIT -> false;
        };

        if (!allowed) {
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

    // The type supplies its own label, so this needs no switch.
    @Override
    public String toString() {
        return String.format("%s %s: %.2f EUR",
                type.getLabel(), accountNumber, balance);
    }
}
