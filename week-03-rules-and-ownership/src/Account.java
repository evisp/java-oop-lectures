/*
 * Week 3 - Rules and ownership
 *
 * Invariant: the balance is never negative.
 *
 * Two ideas in one class. The constructor is a gate, so an invalid account
 * never comes into existence. And some things belong to the class rather
 * than to any one account.
 */
public class Account {

    // One counter, shared by every account ever created. Not one per account.
    private static int lastNumberIssued = 1000;

    // final: assigned once, in the constructor, and the compiler refuses
    // any attempt to change it afterwards. An account number is decided
    // when the account is opened and never again.
    private final String accountNumber;

    private String ownerName;
    private double balance;

    public Account(String ownerName, double openingBalance) {

        // Validate BEFORE touching the counter. If this throws, the object
        // never exists, and no account number is used up on it. Increment
        // first and every refused account silently burns a number.
        String checkedOwner = requireText(ownerName, "Owner name");

        if (openingBalance < 0) {
            throw new IllegalArgumentException(
                    "Opening balance cannot be negative: " + openingBalance);
        }

        lastNumberIssued++;
        this.accountNumber = "AC-" + lastNumberIssued;
        this.ownerName = checkedOwner;
        this.balance = openingBalance;
    }

    // Static because it reads no fields and writes no fields. It just checks
    // a string. One rule, one place, called from the constructor and the
    // setter so the two can never disagree.
    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
        return value;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    // A setter that earned its place. People change their names, the bank
    // records it, and the rule is still enforced. There is still no
    // setBalance and there never will be.
    public void setOwnerName(String ownerName) {
        this.ownerName = requireText(ownerName, "Owner name");
    }

    public double getBalance() {
        return balance;
    }

    // void now. Last week this returned a boolean, and after the throw
    // arrives that boolean could only ever be true. A return value that
    // only means "you passed me rubbish" is better said with an exception.
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit must be positive: " + amount);
        }
        balance += amount;
    }

    // Two kinds of no.
    //   A negative amount is a bug in the caller. Nothing offers a negative
    //   withdrawal, so somebody wrote it wrong. Stop loudly.
    //   Not enough money is a normal thing that happens to customers every
    //   day. Return false and let the caller decide what to say.
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal must be positive: " + amount);
        }
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        return true;
    }

    // Static, because the answer is not about any particular account.
    // Called on the class: Account.getAccountsOpened()
    public static int getAccountsOpened() {
        return lastNumberIssued - 1000;
    }

    @Override
    public String toString() {
        return String.format("Account %s (%s): %.2f EUR",
                accountNumber, ownerName, balance);
    }
}