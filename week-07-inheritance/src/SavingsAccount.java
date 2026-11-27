/*
 * Week 7, session 1 - Inheritance
 *
 * A savings account must always keep 100 EUR in. That is a stricter
 * withdrawal rule, and nothing else.
 *
 * The interest rate is not here. It is data, so it stays on
 * AccountType.SAVINGS, and Account.applyMonthlyInterest already uses it.
 */
public class SavingsAccount extends Account {

    private static final double MINIMUM_BALANCE = 100.00;

    public SavingsAccount(double openingBalance) {
        super(AccountType.SAVINGS, openingBalance);
    }

    public SavingsAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.SAVINGS, balance);
    }

    /*
     * This class cannot see balance; it is private to Account. It asks
     * through getBalance, like any other class would, and then lets
     * super.withdraw move the money.
     *
     * The order matters. A negative amount must still throw, and the
     * check below would turn it into a quiet false. So a negative amount
     * goes straight to super.withdraw, which refuses it the usual way.
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && getBalance() - amount < MINIMUM_BALANCE) {
            return false;
        }
        return super.withdraw(amount);
    }
}
