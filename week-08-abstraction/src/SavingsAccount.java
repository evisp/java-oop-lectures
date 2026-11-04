/*
 * Week 8 - Promises a class must keep
 *
 * Not one line of code changed this week.
 *
 * A savings account pays interest and has to keep a hundred euros in it.
 *
 * This file is the one to compare against week 6. Both of these branches
 *
 *     case SAVINGS -> lowestAllowed = 100.00;
 *     SAVINGS("Savings account", 0.0025)
 *
 * are now in the same place, which is the class they were always about.
 */
public class SavingsAccount extends Account {

    private static final double MINIMUM_BALANCE = 100.00;
    private static final double MONTHLY_RATE = 0.0025;

    public SavingsAccount(double openingBalance) {
        super(AccountType.SAVINGS, openingBalance);
    }

    public SavingsAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.SAVINGS, balance);
    }

    /*
     * Its own rule first, then the common part.
     *
     * Note that it still returns false rather than throwing. A caller that
     * only knows about Account was promised "false means it did not happen",
     * and this class keeps that promise. It is a stricter account, not a
     * differently behaved one. That distinction is session 2.
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A withdrawal must be positive: " + amount);
        }
        if (getBalance() - amount < MINIMUM_BALANCE) {
            return false;
        }
        return super.withdraw(amount);
    }

    /*
     * deposit is final in Account. That stops a subclass changing what
     * depositing means. It does not stop one calling it, and calling it is
     * exactly right here: the money has to go in, and there is already one
     * tested way to put money in.
     *
     * The guard is there because deposit refuses a non-positive amount, and
     * an account with nothing in it earns nothing. Zero interest is an
     * ordinary month, not a caller mistake.
     */
    @Override
    public double applyMonthlyInterest() {
        double interest = getBalance() * MONTHLY_RATE;
        if (interest <= 0) {
            return 0.00;
        }
        deposit(interest);
        return interest;
    }
}
