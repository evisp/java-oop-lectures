/*
 * Week 10 - Maps and sets
 *
 * The three ways money moves. Same shape as AccountType: each constant
 * carries the label a person reads.
 */
public enum TransactionKind {

    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal"),
    TRANSFER("Transfer");

    private final String label;

    TransactionKind(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
