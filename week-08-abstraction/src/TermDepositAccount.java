/*
 * Week 8 - Abstract classes
 *
 * A term deposit: the money stays in until the term ends, so every
 * withdrawal is refused.
 *
 * In week 7 this class had a second version of withdraw that threw an
 * exception and crashed code written for Account. That version cannot be
 * written any more: withdraw is final in Account. The most this class can
 * do is answer the question it is asked, and its answer is no.
 */
public class TermDepositAccount extends Account {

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
}
