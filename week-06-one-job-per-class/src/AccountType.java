/*
 * Week 6, session 2 - A fixed set of values
 *
 * Week 4 had this line, and it was the best you could do at the time:
 *
 *     List<String> accountTypes = List.of("CHECKING", "SAVINGS", "DEPOSIT");
 *
 * Three things are wrong with it, and all three are things the compiler
 * could have caught and did not.
 *
 *     "checking"   compiles, and never matches
 *     "CHEKING"    compiles, and never matches
 *     "CRYPTO"     compiles, and is not an account type at all
 *
 * An enum is a type whose values are listed once, here, and nowhere else.
 * There are exactly three account types in this program and there is no way
 * to write a fourth by accident.
 */
public enum AccountType {

    CHECKING("Current account", 0.0000),
    SAVINGS("Savings account", 0.0025),
    TERM_DEPOSIT("Term deposit", 0.0040);

    /*
     * An enum constant is an object, so it can hold fields of its own. This
     * is the part that catches people out: an enum is not a list of names,
     * it is a small fixed set of objects you named.
     *
     * Putting the rate here is what stops it being written out three times
     * in three switches somewhere else in the program.
     */
    private final String label;
    private final double monthlyInterestRate;

    // No modifier, and none is allowed. The only code that can call this is
    // the three lines above.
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

    @Override
    public String toString() {
        return label;
    }
}
