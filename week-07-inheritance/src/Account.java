/*
 * Week 7 - Inheritance
 *
 * Week 6 ended with every account rule inside this class, in one switch.
 * That worked until one kind of account needed something the others do
 * not: a current account now counts its withdrawals, and charges a fee
 * after the third one in a month. A counter is a field, and a field in
 * this class would belong to every account, savings and term deposits
 * included, where it means nothing.
 *
 * So each kind of account becomes a class of its own, built on this one:
 * CheckingAccount, SavingsAccount and TermDepositAccount. This class keeps
 * what every account shares. Each subclass adds or changes only what makes
 * it different.
 *
 * What stayed: the type and its data. The label and the interest rate are
 * still on AccountType, because they are data, and applyMonthlyInterest
 * below did not change.
 */
import java.util.Objects;

public class Account {

    private static int lastNumberIssued = 1000;

    private final String accountNumber;
    private final AccountType type;

    /*
     * Still private. Three subclasses need to change the balance and none
     * of them can reach this field. They go through deposit and withdraw
     * like every other class.
     *
     * protected would be easier, and it would let every subclass anyone
     * ever writes set the balance to anything. The rules in this class
     * would stop being rules.
     */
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

    /*
     * final: no subclass may change how a deposit works. Putting money in
     * is the same for every kind of account, and saying so costs one word.
     * Whoever reads this method has now read every deposit in the program.
     */
    public final void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A deposit must be positive: " + amount);
        }
        balance += amount;
    }

    // Unchanged from week 6. The rate is data, so it lives on the type.
    public double applyMonthlyInterest() {
        double interest = balance * type.getMonthlyInterestRate();
        balance += interest;
        return interest;
    }

    /*
     * The rule every account shares, and the only code that takes money
     * out of the balance.
     *
     * A withdrawal must be positive, and it cannot take more than there
     * is. Each subclass adds its own rule on top, then calls this method
     * to move the money. The subtraction is written once.
     *
     * The promise every caller relies on: either the money moves and this
     * returns true, or nothing moves and it returns false. A subclass may
     * make the rule stricter. It must keep that promise.
     */
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A withdrawal must be positive: " + amount);
        }
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        return true;
    }

    // Same account when the numbers match. A CheckingAccount and an Account
    // with the same number are the same account.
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

    @Override
    public String toString() {
        return String.format("%s %s: %.2f EUR",
                type.getLabel(), accountNumber, balance);
    }
}
