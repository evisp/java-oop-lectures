/*
 * Week 8 - Promises a class must keep
 *
 * Not one line of code changed this week. The two versions of withdraw are
 * still here and still worth the argument.
 *
 * The best rate in the bank, and you cannot touch the money.
 *
 * This is the file session 2 is about. Read the two versions of withdraw
 * below, run SubstitutionApp with the first one, then swap them over and
 * run it again.
 */
public class TermDepositAccount extends Account {

    private static final double MONTHLY_RATE = 0.0040;

    public TermDepositAccount(double openingBalance) {
        super(AccountType.TERM_DEPOSIT, openingBalance);
    }

    public TermDepositAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.TERM_DEPOSIT, balance);
    }

    /*
     * Version 1. The one that is in use.
     *
     * Account promised its callers that withdraw either moves the money and
     * returns true, or moves nothing and returns false. This keeps that
     * promise. It always returns false, which is a boring answer but an
     * honest one, and every piece of code written against Account keeps
     * working without knowing this class exists.
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A withdrawal must be positive: " + amount);
        }
        return false;
    }

    /*
     * Version 2. The one you will be tempted to write.
     *
     * Comment out version 1, uncomment this, and run SubstitutionApp.
     *
     * It is not unreasonable. A term deposit really cannot be withdrawn
     * from, and an exception says so loudly instead of returning a quiet
     * false that a careless caller might ignore.
     *
     * It is also a trap, and the reason is worth more than the syntax of
     * this whole week. A method that takes an Account was written against
     * Account's promises. It never asked for this class and cannot see it.
     * When this version throws, that method crashes over a subclass it was
     * never told about, and the only way to protect it is to start asking
     * what kind of account it is holding, which is the switch you spent
     * week 7 removing.
     *
     * The test, in one line: anywhere an Account works, every subclass of
     * Account has to work. If yours does not, it is not a kind of Account,
     * whatever the word "is" suggests in English.
     */
    // @Override
    // public boolean withdraw(double amount) {
    //     throw new UnsupportedOperationException(
    //             "A term deposit cannot be withdrawn from before maturity.");
    // }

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
