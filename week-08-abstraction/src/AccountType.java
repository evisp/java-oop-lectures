/*
 * Week 8 - Promises a class must keep
 *
 * Not one line changed this week.
 *
 * This enum has shrunk, and the part that left is the point.
 *
 * In week 6 it held the monthly interest rate. Now each kind of account is
 * its own class, and each class holds its own rate. The rate left because
 * the class that uses it finally exists.
 *
 * You did not waste a week. An enum is the right tool when the only thing
 * that differs is data. Part of knowing a tool is knowing the edge where it
 * stops being the right one, and the switch in week 6's Account.withdraw
 * was that edge.
 *
 * What is left here is a fixed set of choices to put in front of a person,
 * and a name to show them. An enum is still the best thing for that.
 */
public enum AccountType {

    CHECKING("Current account"),
    SAVINGS("Savings account"),
    TERM_DEPOSIT("Term deposit");

    private final String label;

    AccountType(String label) {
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
