/*
 * Week 9 - Exceptions and files
 *
 * A current account: three free withdrawals a month, then 0.50 EUR each.
 * Unchanged in week 9. It never refuses by its own rule, so it does not
 * override refusalReason. When the balance does not cover the amount and
 * the fee, Account throws InsufficientFundsException for it.
 *
 * withdrawalsThisMonth is not written to the CSV or binary file, so it
 * starts at zero after a restart. Choosing what to save is part of the
 * design.
 */
public class CheckingAccount extends Account {

    private static final long serialVersionUID = 1L;

    private static final int FREE_WITHDRAWALS = 3;
    private static final double FEE = 0.50;

    private int withdrawalsThisMonth;

    public CheckingAccount(double openingBalance) {
        super(AccountType.CHECKING, openingBalance);
    }

    public CheckingAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.CHECKING, balance);
    }

    public int getFreeWithdrawalsLeft() {
        return Math.max(0, FREE_WITHDRAWALS - withdrawalsThisMonth);
    }

    // A current account may go down to zero, and Account already checked
    // that the balance covers the withdrawal. No extra rule.
    @Override
    protected boolean allowsWithdrawal(double total) {
        return true;
    }

    @Override
    protected double feeFor(double amount) {
        return withdrawalsThisMonth < FREE_WITHDRAWALS ? 0.00 : FEE;
    }

    // Called by Account only after the money has left, so a failed
    // withdrawal never uses up a free one.
    @Override
    protected void recordWithdrawal() {
        withdrawalsThisMonth++;
    }

    // The bank calls this once a month, so the count starts again here.
    @Override
    public double applyMonthlyInterest() {
        double interest = super.applyMonthlyInterest();
        withdrawalsThisMonth = 0;
        return interest;
    }

    @Override
    public String toString() {
        return super.toString()
                + " (free withdrawals left: " + getFreeWithdrawalsLeft() + ")";
    }
}
