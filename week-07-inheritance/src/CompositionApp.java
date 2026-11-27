/*
 * Week 7, session 2 - Holding an object instead of extending it
 *
 * Run it. It needs no input.
 */
public class CompositionApp {

    public static void main(String[] args) {
        System.out.println("--- A customer that is a list ---");
        CustomerAsList grace = new CustomerAsList("Grace Hopper");
        grace.add(new SavingsAccount(1200.00));
        System.out.println(grace.getName() + " has " + grace.size()
                + " account(s)");

        // Both compile. ArrayList has these methods, so this class has
        // them, and no rule of ours is asked.
        grace.add(new CheckingAccount("AC-9999", 50000.00));
        grace.clear();
        System.out.println("After add and clear: " + grace.size()
                + " account(s). Her 1200 EUR is gone.");

        System.out.println();
        System.out.println("--- A customer that has a list ---");
        Customer ada = new Customer("Ada Lovelace");
        Account savings = ada.openAccount(AccountType.SAVINGS, 1200.00);
        // ada.clear();          does not compile: Customer has no clear
        // ada.add(somebody's);  does not compile: Customer has no add
        boolean closed = ada.closeAccount(savings.getAccountNumber());
        System.out.println("Close an account holding money: " + closed);
        System.out.println(ada);
    }
}
