/*
 * Week 4 - Collections
 *
 * ownerName has left this class.
 *
 * Once Customer exists, the owner's name lives in two places, and two places
 * holding one fact will eventually disagree. Change the name on the customer
 * and every account would still show the old one. One fact, one place.
 */
public class Account {

    private static int lastNumberIssued = 1000;

    private final String accountNumber;
    private double balance;

    public Account(double openingBalance) {
        if (openingBalance < 0) {
            throw new IllegalArgumentException(
                    "Opening balance cannot be negative: " + openingBalance);
        }
        lastNumberIssued++;
        this.accountNumber = "AC-" + lastNumberIssued;
        this.balance = openingBalance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit must be positive: " + amount);
        }
        balance += amount;
    }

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

    public static int getAccountsOpened() {
        return lastNumberIssued - 1000;
    }

    @Override
    public String toString() {
        return String.format("Account %s: %.2f EUR", accountNumber, balance);
    }
}