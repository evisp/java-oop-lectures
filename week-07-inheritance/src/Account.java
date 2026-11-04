/*
 * Week 7 - Building on another class
 *
 * This class barely changed. What changed is that it now has children.
 *
 * The switch is gone from withdraw. Everything that was in those branches
 * moved into CheckingAccount, SavingsAccount and TermDepositAccount, and
 * what is left here is the part that was the same in all three: reject a
 * non-positive amount, refuse if there is not enough, otherwise subtract.
 *
 * Read withdraw and applyMonthlyInterest below. Those two methods are the
 * promises this class makes to anyone holding an Account. A subclass may
 * keep a promise differently. It may not break one.
 */
import java.util.Objects;

public class Account {

    private static int lastNumberIssued = 1000;

    private final String accountNumber;
    private final AccountType type;

    /*
     * Still private, even though three subclasses need to change it.
     *
     * The easy answer is to make it protected and let them reach it. Do not.
     * protected means every subclass anyone ever writes can set the balance
     * to anything, and the rules in this file stop being rules. A field is
     * private or it is public to people you have not met.
     *
     * The subclasses go through withdraw and deposit like everybody else.
     * Look at how they call super.withdraw.
     */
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

    // For an account that already has a number. Does not touch the counter.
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

    /*
     * final, so no subclass can change it.
     *
     * Nothing about putting money in differs by kind of account. Saying so
     * out loud costs one word and removes a whole class of surprise: when
     * you read deposit here, you have read every deposit in the program.
     */
    public final void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A deposit must be positive: " + amount);
        }
        balance += amount;
    }

    /*
     * The part that is the same for every account.
     *
     * Each subclass decides whether a withdrawal is allowed at all, and then
     * calls this to do the arithmetic. Nobody duplicates the subtraction and
     * nobody can get it wrong in only one of the three files.
     */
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
     * The default answer: nothing.
     *
     * A plain Account is not a kind of account anybody opens, so it has no
     * rate to apply. Returning zero is a reasonable thing for it to do, and
     * it is also a lie waiting to happen: forget to override this in a new
     * subclass and it silently pays nothing rather than refusing to compile.
     *
     * Week 8 fixes that properly.
     */
    public double applyMonthlyInterest() {
        return 0.00;
    }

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
        return String.format("%s %s: %.2f EUR", type.getLabel(), accountNumber, balance);
    }
}
