/*
 * Week 8 - Promises a class must keep
 *
 * Three words changed at the top of this file and they change what the
 * class is.
 *
 * abstract. You can no longer write new Account(...). Last week you could,
 * and the thing you got back was an account of no kind in particular, which
 * is not something any bank opens. A class you cannot answer basic
 * questions about should not be a class you can build.
 *
 * implements Comparable<Account>. Week 4 showed you accounts.sort() in one
 * line and said the rule came later. This is the rule.
 *
 * implements HasBalance. Read HasBalance.java, then InterfaceApp.
 *
 * And look at applyMonthlyInterest near the bottom. It has no body now.
 */
import java.util.Objects;

public abstract class Account implements Comparable<Account>, HasBalance {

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

    /*
     * protected, not public.
     *
     * Only a subclass can call this, which is the only thing that was ever
     * going to call it. An abstract class exists to be built on, and its
     * constructor exists to be called by super(...) one line into the
     * constructor of something concrete.
     */
    protected Account(AccountType type, double openingBalance) {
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
    protected Account(String accountNumber, AccountType type, double balance) {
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
     * No body. No braces. A semicolon.
     *
     * Last week this returned zero, and that was a lie waiting to happen:
     * write a new subclass, forget to override it, and the account silently
     * pays no interest for ever. Nothing complains, because returning zero
     * is a perfectly legal thing to do.
     *
     * Declared abstract, it is a promise with no default. Every concrete
     * subclass has to answer it, and a subclass that does not will not
     * compile. The mistake is now impossible rather than unlikely.
     *
     * This is the whole argument for abstract methods. Not "the parent does
     * not know how", but "the parent must not be allowed to guess".
     */
    public abstract double applyMonthlyInterest();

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

    /*
     * From HasBalance. getBalance was already here and already the right
     * shape, so implementing that interface cost this class exactly one
     * method.
     *
     * That happens a lot. An interface usually describes something your
     * class could already nearly do.
     */
    @Override
    public String getLabel() {
        return type.getLabel() + " " + accountNumber;
    }

    /*
     * From Comparable. Sort a list of accounts and this decides the order.
     *
     * Return a negative number if this one comes first, zero if they tie,
     * a positive number if the other one comes first. Double.compare does
     * that for you and gets the awkward cases right, which is why nobody
     * should write balance - other.balance by hand.
     *
     * The second line is the part people leave out. Sorting by balance
     * alone means two different accounts holding the same money tie, and a
     * tie says "these are the same" to anything that sorts. They are not
     * the same: equals says so, and it goes by the number. So the number
     * breaks the tie, and compareTo and equals now agree.
     */
    @Override
    public int compareTo(Account other) {
        int byBalance = Double.compare(balance, other.balance);
        if (byBalance != 0) {
            return byBalance;
        }
        return accountNumber.compareTo(other.accountNumber);
    }

    @Override
    public String toString() {
        return String.format("%s: %.2f EUR", getLabel(), balance);
    }
}
