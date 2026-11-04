/*
 * Week 8, session 1 - Promises a class must keep
 *
 * Runs with no input. Read the commented-out lines as carefully as the ones
 * that run, because the whole session is about what you can no longer do.
 */
public class AbstractApp {

    public static void main(String[] args) {
        whatStoppedCompiling();
        whatAnAbstractClassStillIs();
        theLoopIsUnchanged();
    }

    private static void whatStoppedCompiling() {
        System.out.println("--- The line that no longer compiles ---");

        /*
         * Uncomment this. It is the same line that worked in week 7.
         *
         *     Account account = new Account(AccountType.CHECKING, 1000.00);
         *
         * The error is worth reading in full:
         *
         *     Account is abstract; cannot be instantiated
         *
         * Last week this ran, and it gave you back an account of no kind in
         * particular. It had a number and a balance and no interest rate,
         * no minimum, and no rules. No bank opens one of those. The class
         * existed so the three real ones could share code, and nothing
         * stopped you building it directly by mistake.
         *
         * One word stops it now.
         */

        // The variable type is still Account. That was never the problem.
        Account account = new SavingsAccount(1000.00);
        System.out.println("Declared as Account, built as a SavingsAccount:");
        System.out.println("  " + account);

        /*
         * And the other half. Try writing this in a file of its own:
         *
         *     public class GiftAccount extends Account {
         *         public GiftAccount(double opening) {
         *             super(AccountType.CHECKING, opening);
         *         }
         *     }
         *
         * It will not compile either:
         *
         *     GiftAccount is not abstract and does not override
         *     abstract method applyMonthlyInterest() in Account
         *
         * In week 7 that class compiled happily and silently paid no
         * interest for ever. The abstract method turned a bug you would
         * find in production into an error you cannot get past.
         */

        System.out.println();
    }

    private static void whatAnAbstractClassStillIs() {
        System.out.println("--- An abstract class is still a class ---");

        Account current = new CheckingAccount(1000.00);

        // Fields, a constructor, and ordinary methods with real bodies.
        // Abstract does not mean empty. It means incomplete.
        System.out.println("number from Account      : " + current.getAccountNumber());
        current.deposit(500.00);
        System.out.println("deposit, final in Account: " + current);
        System.out.println("withdraw, shared code    : " + current.withdraw(200.00));
        System.out.println("                           " + current);

        // Exactly one method in Account has no body. Everything else is
        // real, inherited and in use.

        System.out.println();
    }

    private static void theLoopIsUnchanged() {
        System.out.println("--- And the loop from last week still works ---");

        Bank bank = new Bank("Bank of Tirana");
        Customer ada = bank.addCustomer("Ada Lovelace");

        ada.openAccount(AccountType.CHECKING, 1000.00);
        ada.openAccount(AccountType.SAVINGS, 1000.00);
        ada.openAccount(AccountType.TERM_DEPOSIT, 1000.00);

        System.out.printf("Paid %.2f EUR of interest%n", bank.applyMonthlyInterest());

        for (Account account : ada.getAccounts()) {
            System.out.println("  " + account);
        }

        // Nothing in Bank, Customer, BankConsole or ConsoleApp changed this
        // week. Making the parent abstract was a restriction on how the
        // program can be built, not a change to what it does.
    }
}
