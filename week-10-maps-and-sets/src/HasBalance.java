/*
 * Week 9 - unchanged since week 8, session 2
 *
 * An account, a customer and the bank can each answer two questions: what
 * should I call you, and how much money do you hold? They share nothing
 * else, so they share this interface instead of a parent class.
 */
public interface HasBalance {

    // What a report prints in front of the amount.
    String getLabel();

    // The money this object holds, in EUR.
    double getBalance();
}
