/*
 * Week 8 - Abstract classes and interfaces
 *
 * Unchanged since week 6. Each kind of account has a class of its own,
 * and this enum still has a job:
 *
 *   - the label and the interest rate are data, and they stay here;
 *   - the console builds its menu from values();
 *   - Customer.openAccount turns a type into the right class.
 *
 * The behaviour that differs by type, the withdrawal rule, lives in the
 * subclasses, each answering Account.allowsWithdrawal.
 */
public enum AccountType {

    CHECKING("Current account", 0.0000),
    SAVINGS("Savings account", 0.0025),
    TERM_DEPOSIT("Term deposit", 0.0040);

    // Each constant is an object, created once when the program starts, so
    // it can hold fields. The label and the rate travel with the type, and
    // no other class has to look them up.
    private final String label;
    private final double monthlyInterestRate;

    // Only the three lines above can call this constructor. It may be
    // marked private, or left without a modifier as here; public and
    // protected are not allowed.
    AccountType(String label, double monthlyInterestRate) {
        this.label = label;
        this.monthlyInterestRate = monthlyInterestRate;
    }

    public String getLabel() {
        return label;
    }

    public double getMonthlyInterestRate() {
        return monthlyInterestRate;
    }

    // Printing a type shows its label. name() still gives the constant as it
    // is written in the source, for code that needs it.
    @Override
    public String toString() {
        return label;
    }
}
