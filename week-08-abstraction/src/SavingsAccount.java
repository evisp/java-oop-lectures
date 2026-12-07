/*
 * Week 8 - Abstract classes
 *
 * A savings account must always keep 100 EUR in. That is the whole class:
 * one answer to the question Account asks.
 */
public class SavingsAccount extends Account {

    private static final double MINIMUM_BALANCE = 100.00;

    public SavingsAccount(double openingBalance) {
        super(AccountType.SAVINGS, openingBalance);
    }

    public SavingsAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.SAVINGS, balance);
    }

    @Override
    protected boolean allowsWithdrawal(double total) {
        return getBalance() - total >= MINIMUM_BALANCE;
    }
}
