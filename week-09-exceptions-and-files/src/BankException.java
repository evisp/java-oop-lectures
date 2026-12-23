/*
 * Week 9, session 1 - Exceptions
 *
 * The parent of every refusal the bank can give. It extends Exception, so
 * it is a checked exception: a method that can throw one must say so with
 * "throws", and the code that calls it must either catch it or pass it on.
 * The compiler checks both.
 *
 * These are the failures a bank expects: an account that does not exist,
 * not enough money, a rule that says no. They are part of normal banking,
 * so the caller has to have a plan for them.
 *
 * Mistakes in the program itself, such as a negative amount, stay
 * unchecked (IllegalArgumentException). A program should not plan for its
 * own bugs. It should fix them.
 */
public class BankException extends Exception {

    // Exception can be saved to a file, so every subclass carries a
    // version number. Week 9, session 2 explains why.
    private static final long serialVersionUID = 1L;

    public BankException(String message) {
        super(message);
    }
}
