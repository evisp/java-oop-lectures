/*
 * Week 8 - Abstract classes and interfaces
 *
 * Two problems were left over from week 7.
 *
 * First, new Account(AccountType.SAVINGS, 500.00) still compiled. It made
 * an account that called itself a savings account and followed none of the
 * savings rules. No bank opens "an account of no particular kind", so this
 * class should not be something you can create. It is abstract now.
 *
 * Second, the promise of withdraw depended on every subclass keeping it.
 * Version 2 of TermDepositAccount broke it by throwing, and a loop written
 * for Account crashed. Now the parent keeps the promise itself: withdraw is
 * final, written once here, and each subclass only answers the questions
 * the parent asks it.
 *
 * This class also implements two interfaces: HasBalance, which it shares
 * with Customer and Bank, and Comparable<Account>, which tells Java how to
 * sort accounts.
 */
import java.util.Objects;

public abstract class Account implements HasBalance, Comparable<Account> {

    private static int lastNumberIssued = 1000;

    private final String accountNumber;
    private final AccountType type;

    // Still private. The subclasses change the balance only through the
    // methods below, like every other class.
    private double balance;

    /*
     * protected: only a subclass can call these. Nothing else can create an
     * Account directly any more, so public would promise something the
     * class can no longer do.
     */
    protected Account(AccountType type, double openingBalance) {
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
    protected Account(String accountNumber, AccountType type,
                      double balance) {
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

    // From HasBalance. What a report prints in front of the amount.
    @Override
    public String getLabel() {
        return type.getLabel() + " " + accountNumber;
    }

    // From HasBalance.
    @Override
    public double getBalance() {
        return balance;
    }

    public static int getAccountsOpened() {
        return lastNumberIssued - 1000;
    }

    // final: putting money in works the same for every kind of account.
    public final void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A deposit must be positive: " + amount);
        }
        balance += amount;
    }

    // The rate is data, so it lives on the type. Unchanged since week 6.
    public double applyMonthlyInterest() {
        double interest = balance * type.getMonthlyInterestRate();
        balance += interest;
        return interest;
    }

    /*
     * The promise, written once: either the money moves and this returns
     * true, or nothing moves and it returns false. final, so no subclass
     * can replace it, and no subclass can break the promise.
     *
     * The steps are fixed here. Two of them ask the subclass:
     *
     *   feeFor            how much extra this withdrawal costs
     *   allowsWithdrawal  whether this kind of account allows it at all
     *
     * and recordWithdrawal tells the subclass it happened.
     */
    public final boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A withdrawal must be positive: " + amount);
        }
        double total = amount + feeFor(amount);
        if (total > balance) {
            return false;
        }
        if (!allowsWithdrawal(total)) {
            return false;
        }
        balance -= total;
        recordWithdrawal();
        return true;
    }

    /*
     * abstract: no body. This class cannot know the rule, and it must not
     * guess one. Every subclass has to answer, and a subclass that does not
     * will not compile.
     *
     * total is the amount that would leave the account, fee included, and
     * the balance already covers it.
     */
    protected abstract boolean allowsWithdrawal(double total);

    /*
     * Two ordinary methods with a sensible default. Most accounts charge
     * nothing and record nothing, so a subclass overrides these only if it
     * has something to add.
     *
     * protected methods are how a parent and its subclasses talk. That is
     * different from a protected field, which would let a subclass skip
     * the parent's rules.
     */
    protected double feeFor(double amount) {
        return 0.00;
    }

    protected void recordWithdrawal() {
    }

    /*
     * From Comparable<Account>: the natural order of accounts, used by
     * Collections.sort with no other information.
     *
     * Smallest balance first. Two accounts with the same balance are then
     * ordered by number, so compareTo returns 0 only for the same account,
     * which is exactly when equals returns true. Without that second line,
     * two different accounts holding the same money would count as equal
     * to anything that sorts.
     */
    @Override
    public int compareTo(Account other) {
        int byBalance = Double.compare(balance, other.balance);
        if (byBalance != 0) {
            return byBalance;
        }
        return accountNumber.compareTo(other.accountNumber);
    }

    // Same account when the numbers match.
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
        return String.format("%s: %.2f EUR", getLabel(), balance);
    }
}
