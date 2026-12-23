/*
 * Week 9 - Exceptions
 *
 * A term deposit: the money stays in until the term ends, so every
 * withdrawal is refused.
 *
 * In week 7 one version of this class threw an exception from withdraw,
 * and code written for Account crashed. Throwing was not the mistake. The
 * mistake was throwing something the method had never declared, so no
 * caller was ready for it. In week 9 the refusal is a checked exception
 * that withdraw declares, and the compiler makes every caller handle it.
 */
public class TermDepositAccount extends Account {

    private static final long serialVersionUID = 1L;

    public TermDepositAccount(double openingBalance) {
        super(AccountType.TERM_DEPOSIT, openingBalance);
    }

    public TermDepositAccount(String accountNumber, double balance) {
        super(accountNumber, AccountType.TERM_DEPOSIT, balance);
    }

    @Override
    protected boolean allowsWithdrawal(double total) {
        return false;
    }

    @Override
    protected String refusalReason() {
        return "a term deposit is locked until the end of its term";
    }
}
