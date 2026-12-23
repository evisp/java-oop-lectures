/*
 * Week 9, session 1 - Exceptions
 *
 * Thrown when a withdrawal, fee included, is more than the balance. An
 * exception is an object, so it can carry data: here, how much was needed
 * and how much there was. The console uses them to say how much is
 * missing.
 */
public class InsufficientFundsException extends BankException {

    private static final long serialVersionUID = 1L;

    private final double needed;
    private final double available;

    public InsufficientFundsException(String accountLabel, double needed,
                                      double available) {
        super(String.format("%s holds %.2f EUR, and this needs %.2f EUR.",
                accountLabel, available, needed));
        this.needed = needed;
        this.available = available;
    }

    public double getNeeded() {
        return needed;
    }

    public double getAvailable() {
        return available;
    }

    public double getShortfall() {
        return needed - available;
    }
}
