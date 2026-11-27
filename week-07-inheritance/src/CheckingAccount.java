/*
 * Week 7, session 1 - Inheritance
 *
 * A current account: three free withdrawals a month, then 0.50 EUR each.
 *
 * Read what is not here. No balance, no account number, no deposit, no
 * interest, no equals. All of that is in Account, and this class has it
 * because a CheckingAccount is an Account. This file holds only what
 * makes a current account different, and that is one field and one rule.
 */
public class CheckingAccount extends Account {

    private static final int FREE_WITHDRAWALS = 3;
    private static final double FEE = 0.50;

    // The reason this class exists. Only a current account counts its
    // withdrawals, so only a current account has this field.
    private int withdrawalsThisMonth;

    /*
     * A constructor is not inherited. Every subclass writes its own, and
     * the first thing it does is call a constructor of the class above.
     * super(...) must be the first statement: the Account part of this
     * object is built before the CheckingAccount part.
     *
     * The caller does not choose the type. A CheckingAccount is always a
     * current account.
     */
    public CheckingAccount(double openingBalance) {
        super(AccountType.CHECKING, openingBalance);
    }

    public CheckingAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.CHECKING, balance);
    }

    public int getFreeWithdrawalsLeft() {
        return Math.max(0, FREE_WITHDRAWALS - withdrawalsThisMonth);
    }

    /*
     * @Override asks the compiler to check that Account has a method with
     * exactly this signature. Misspell the name or change a parameter and
     * this line stops compiling, instead of quietly adding a second method.
     *
     * The money and the fee leave in one call to super.withdraw. If there
     * is not enough for both, nothing moves, so nobody pays a fee for a
     * withdrawal that failed.
     *
     * The fee is only added to a positive amount. Adding it to -0.20 would
     * make 0.30, and a mistake that should throw would go through.
     */
    @Override
    public boolean withdraw(double amount) {
        boolean free = withdrawalsThisMonth < FREE_WITHDRAWALS;
        double fee = (amount > 0 && !free) ? FEE : 0.00;

        if (!super.withdraw(amount + fee)) {
            return false;
        }
        withdrawalsThisMonth++;
        return true;
    }

    // The bank calls this once a month, so it is also where the count
    // starts again. super does the interest; this class adds the reset.
    @Override
    public double applyMonthlyInterest() {
        double interest = super.applyMonthlyInterest();
        withdrawalsThisMonth = 0;
        return interest;
    }

    // What Account prints, followed by what only this class knows.
    @Override
    public String toString() {
        return super.toString()
                + " (free withdrawals left: " + getFreeWithdrawalsLeft() + ")";
    }
}
