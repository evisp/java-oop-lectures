/*
 * Week 8, session 2 - Many classes, one call
 *
 * An interface is a list of method names with no code behind them. That is
 * all. It says what a class must be able to answer, and says nothing at all
 * about how.
 *
 * You have been using one since week 4 without being told:
 *
 *     List<Account> accounts = new ArrayList<>();
 *
 * List is an interface. There is no code in it. ArrayList is one class that
 * provides the methods it lists, and LinkedList is another. That is why you
 * were told to declare the interface and build the class: the left side is
 * what you need, the right side is who happens to be doing it today.
 *
 * Now the other half. Three classes in this program can tell you a name and
 * an amount of money: an Account, a Customer, and the Bank itself. They
 * have nothing else in common and no shared parent, and there is no honest
 * way to give them one. A Customer is not a kind of Account and a Bank is
 * not a kind of Customer.
 *
 * A class has exactly one parent. It can implement as many interfaces as
 * you like. That is the difference, and it is the reason this file exists
 * rather than a fourth layer of inheritance.
 */
public interface HasBalance {

    // What to call this thing when you print it.
    String getLabel();

    // How much money it represents.
    double getBalance();

    /*
     * No bodies above. No fields either, because an interface holds no
     * state. Any class that says "implements HasBalance" has to supply
     * both methods, and the compiler checks.
     *
     * Anything that can be asked these two questions can go into the same
     * list and be printed by the same loop. Open InterfaceApp.
     */
}
