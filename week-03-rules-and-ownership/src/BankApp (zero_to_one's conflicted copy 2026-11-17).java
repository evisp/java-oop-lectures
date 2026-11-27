/*
 * Week 3 - Rules and ownership
 */
public class BankApp {

    public static void main(String[] args) {

        System.out.println("=== Three accounts, one counter ===");
        Account ada   = new Account("Ada Lovelace", 500.00);
        Account alan  = new Account("Alan Turing", 2500.00);
        Account grace = new Account("Grace Hopper", 1500.00);

        System.out.println("  " + ada);
        System.out.println("  " + alan);
        System.out.println("  " + grace);
        System.out.println("  Accounts opened: " + Account.getAccountsOpened());

        System.out.println();
        System.out.println("=== The counter is shared, the balances are not ===");
        alan.deposit(100.00);
        System.out.println("  " + ada);
        System.out.println("  " + alan);

        System.out.println();
        System.out.println("=== The gate: no object is created ===");
        tryToCreate(null, 500.00);
        tryToCreate("   ", 500.00);
        tryToCreate("Nobody", -5000.00);
        System.out.println("  Accounts opened is still " + Account.getAccountsOpened());

        System.out.println();
        System.out.println("=== Two kinds of no ===");
        System.out.println("  Withdraw 200 from Ada: " + ada.withdraw(200.00));
        System.out.println("  Withdraw 900 from Ada: " + ada.withdraw(900.00));
        System.out.println("  " + ada);
        System.out.println("  Now withdrawing -50, which no customer would ask for:");
        try {
            ada.withdraw(-50.00);
        } catch (IllegalArgumentException e) {
            // Catching is week 9. It is here so the rest of the file runs.
            System.out.println("  " + e.getMessage());
        }

        System.out.println();
        System.out.println("=== A setter that earned its place ===");
        ada.setOwnerName("Ada Lovelace-Byron");
        System.out.println("  " + ada);

        // Neither of these compiles. Uncomment them one at a time and read
        // what the compiler says. Both refusals are the design working.
        //
        // ada.accountNumber = "AC-9999";    // final, and private
        // ada.setBalance(1000000.00);       // there is no such method

        System.out.println();
        System.out.println("  Accounts opened: " + Account.getAccountsOpened());
    }

    // Creating an invalid account stops the program, so each attempt is
    // wrapped here to keep the demonstration running.
    static void tryToCreate(String owner, double openingBalance) {
        try {
            Account account = new Account(owner, openingBalance);
            System.out.println("  Created: " + account);
        } catch (IllegalArgumentException e) {
            System.out.println("  Refused: " + e.getMessage());
        }
    }
}