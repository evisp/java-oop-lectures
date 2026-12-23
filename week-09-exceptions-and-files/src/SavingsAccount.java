/*
 * Week 9 - Exceptions
 *
 * A savings account must always keep 100 EUR in. New in week 9: it also
 * says so. refusalReason is the message Account puts in the exception when
 * allowsWithdrawal says no.
 */
public class SavingsAccount extends Account {

    private static final long serialVersionUID = 1L;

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

    @Override
    protected String refusalReason() {
        return String.format("a savings account must keep %.2f EUR",
                MINIMUM_BALANCE);
    }
}
