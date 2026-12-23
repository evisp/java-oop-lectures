/*
 * Week 9 - Exceptions and files
 *
 * Unchanged since week 6. Enums can be written to a file as objects
 * without any extra code, and name() and valueOf() turn a type into text
 * for the CSV file and back.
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
