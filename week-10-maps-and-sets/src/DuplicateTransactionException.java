/*
 * Week 10 - Maps and sets
 *
 * A transaction whose id the bank has already applied. Without this check,
 * importing the same file twice moved every amount twice. The bank keeps
 * the ids it has applied in a Set, and refuses an id it has seen.
 */
public class DuplicateTransactionException extends BankException {

    private static final long serialVersionUID = 1L;

    private final String transactionId;

    public DuplicateTransactionException(String transactionId) {
        super("Transaction " + transactionId + " was already applied.");
        this.transactionId = transactionId;
    }

    public String getTransactionId() {
        return transactionId;
    }
}
