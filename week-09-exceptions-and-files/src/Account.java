/*
 * Week 9 - Exceptions and files
 *
 * Session 1. In week 8, withdraw answered true or false. false told the
 * caller that something went wrong, but not what: not enough money, or a
 * rule that said no. Now withdraw returns nothing when it works, and
 * throws an exception that names the reason when it does not:
 *
 *   InsufficientFundsException   the balance does not cover it
 *   TransactionRefusedException  this kind of account does not allow it
 *
 * Both are checked, so the method declares them with "throws", and every
 * caller has to deal with them. The steps stay final, written once here,
 * exactly as in week 8.
 *
 * Session 2. Account implements Serializable, so a whole bank can be
 * written to a file as objects. noteNumberInUse moves the number counter
 * past the accounts of a loaded bank, so a new account never gets a
 * number that is already taken.
 */
import java.io.Serializable;
import java.util.Objects;

public abstract class Account
        implements HasBalance, Comparable<Account>, Serializable {

    private static final long serialVersionUID = 1L;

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
    // a file. Does not touch the counter: BankStorage moves it once the
    // whole file has loaded.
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

    /*
     * Static fields belong to the class, not to any object, so they are not
     * saved with the objects. After a load, BankStorage calls this for every
     * account, so the next account opened gets a number nobody has.
     */
    public static void noteNumberInUse(String accountNumber) {
        try {
            int number = Integer.parseInt(accountNumber.substring(3));
            lastNumberIssued = Math.max(lastNumberIssued, number);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            // Not a number in the usual AC-1234 form. Nothing to move past.
        }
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
     * The steps, written once. final, so no subclass can replace them.
     *
     * It returns nothing. If it returns at all, the money has moved. If
     * anything stops it, it throws, and nothing has moved.
     *
     * Three kinds of failure, three kinds of exception:
     *
     *   amount <= 0           IllegalArgumentException (unchecked): a bug
     *                         in the caller, who should have checked
     *   not enough money      InsufficientFundsException (checked)
     *   the account says no   TransactionRefusedException (checked), with
     *                         the reason the account gives
     */
    public final void withdraw(double amount)
            throws InsufficientFundsException, TransactionRefusedException {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A withdrawal must be positive: " + amount);
        }
        double total = amount + feeFor(amount);
        if (total > balance) {
            throw new InsufficientFundsException(getLabel(), total, balance);
        }
        if (!allowsWithdrawal(total)) {
            throw new TransactionRefusedException(
                    getLabel() + " refused: " + refusalReason() + ".");
        }
        balance -= total;
        recordWithdrawal();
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

    // A third hook, new in week 9: the reason this kind of account gives
    // when allowsWithdrawal says no. It ends up in the exception's message.
    protected String refusalReason() {
        return "this account does not allow it";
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
