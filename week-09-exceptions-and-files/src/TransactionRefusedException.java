/*
 * Week 9, session 1 - Exceptions
 *
 * Thrown when a rule says no, although the money is there: a savings
 * account that must keep its minimum, a term deposit that is locked, or a
 * transfer from an account to itself. The message says which rule.
 */
public class TransactionRefusedException extends BankException {

    private static final long serialVersionUID = 1L;

    public TransactionRefusedException(String message) {
        super(message);
    }
}
