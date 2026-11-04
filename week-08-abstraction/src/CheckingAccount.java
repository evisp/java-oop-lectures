/*
 * Week 8 - Promises a class must keep
 *
 * Not one line of code changed this week. It already overrode
 * applyMonthlyInterest, so making that method abstract in Account cost this
 * file nothing. A class that was already doing the right thing does not
 * notice when the right thing becomes compulsory.
 *
 * The first subclass, and the one that shows a subclass can add state of
 * its own rather than only changing a method.
 *
 * A current account gives you three free withdrawals a month. After that
 * each one costs fifty cents.
 *
 * Look at what is not in this file. No account number. No balance. No
 * deposit. No equals. All of that is in Account and this class has it
 * already, which is the one thing inheritance is genuinely good at.
 */
public class CheckingAccount extends Account {

    private static final int FREE_WITHDRAWALS = 3;
    private static final double FEE = 0.50;

    // This field exists only on current accounts. A savings account has no
    // such thing, and giving it one in Account would have been a lie.
    private int withdrawalsThisMonth = 0;

    /*
     * A constructor is not inherited. Every subclass writes its own, and
     * the first thing it does is call the superclass constructor.
     *
     * super(...) has to be the first statement. The Account part of this
     * object has to exist before the CheckingAccount part can be built on
     * top of it, and Java enforces the order rather than trusting you.
     *
     * Notice what this class decides for the caller: the type. Nobody can
     * open a current account and claim it is a term deposit.
     */
    public CheckingAccount(double openingBalance) {
        super(AccountType.CHECKING, openingBalance);
    }

    public CheckingAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.CHECKING, balance);
    }

    public int getWithdrawalsThisMonth() {
        return withdrawalsThisMonth;
    }

    /*
     * @Override is not decoration. It tells the compiler "there had better
     * be a method with this exact signature in the class above me". Spell
     * the name wrong, or get a parameter type wrong, and you get an error
     * here instead of a program that compiles and never calls your method.
     *
     * The shape to copy: do your own part, then hand the common part up.
     */
    @Override
    public boolean withdraw(double amount) {
        double fee = withdrawalsThisMonth < FREE_WITHDRAWALS ? 0.00 : FEE;

        // One call, taking the money and the fee together. If there is not
        // enough for both, super.withdraw returns false and nothing happens,
        // so nobody is ever charged a fee for a withdrawal that failed.
        if (!super.withdraw(amount + fee)) {
            return false;
        }

        withdrawalsThisMonth++;
        return true;
    }

    /*
     * A current account pays no interest, so the money part of this is
     * nothing. The month ending is still worth knowing about, because the
     * free allowance starts again.
     */
    @Override
    public double applyMonthlyInterest() {
        withdrawalsThisMonth = 0;
        return 0.00;
    }
}
