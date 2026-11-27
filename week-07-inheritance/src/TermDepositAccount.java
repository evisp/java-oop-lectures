/*
 * Week 7 - Inheritance
 *
 * A term deposit: the money stays in until the term ends, so every
 * withdrawal is refused.
 *
 * Session 2 is about this file. There are two versions of withdraw below.
 * Run PolymorphismApp with version 1, then swap them over and run it
 * again. PolymorphismApp itself does not change.
 */
public class TermDepositAccount extends Account {

    public TermDepositAccount(double openingBalance) {
        super(AccountType.TERM_DEPOSIT, openingBalance);
    }

    public TermDepositAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.TERM_DEPOSIT, balance);
    }

    /*
     * Version 1. Keeps Account's promise.
     *
     * Account promised every caller that withdraw either moves the money
     * and returns true, or moves nothing and returns false. This always
     * returns false. A dull answer, and an honest one: code written for
     * Account keeps working without knowing this class exists.
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A withdrawal must be positive: " + amount);
        }
        return false;
    }

    /*
     * Version 2. The one you will be tempted to write.
     *
     * Comment out version 1, uncomment this, and run PolymorphismApp.
     *
     * It looks reasonable: a term deposit really cannot be withdrawn from,
     * and an exception says so loudly. But a method that takes an Account
     * was written against Account's promise, and that promise never said
     * "may throw for a valid amount". The method cannot see this class.
     * When this version throws, it crashes over a subclass it was never
     * told about. Protecting it would mean checking for this class by name
     * in every caller, and then a TermDepositAccount can no longer be used
     * wherever an Account is expected.
     */
    // @Override
    // public boolean withdraw(double amount) {
    //     throw new UnsupportedOperationException(
    //             "A term deposit does not allow withdrawals.");
    // }
}
