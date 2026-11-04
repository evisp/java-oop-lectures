/*
 * Week 8 - Promises a class must keep
 *
 * Only this comment changed this week. Diff the code against week 6.
 *
 * Week 6, session 1 - One job per class
 *
 * This is the whole program now. It builds the model, builds the thing that
 * talks to the user, and hands one to the other.
 *
 * Compare it with your own Sprint 1 main method. That one almost certainly
 * reads input, does arithmetic and prints results, all in the same place.
 * Everything that was in there is still in this program. It is just in a
 * class that has a name and one job.
 *
 * In week 13 exactly one line of this file changes: the one that builds a
 * BankConsole builds a window instead. Nothing below it moves.
 */
import java.util.Scanner;

public class ConsoleApp {

    public static void main(String[] args) {
        Bank bank = new Bank("Bank of Tirana");
        seed(bank);

        Scanner input = new Scanner(System.in);
        BankConsole console = new BankConsole(bank, input);
        console.run();
    }

    // A couple of customers so there is something to look at. Printing their
    // ids is the only thing main is allowed to say, and even that is a bit
    // of a cheat.
    private static void seed(Bank bank) {
        Customer ada = bank.addCustomer("Ada Lovelace");
        ada.openAccount(AccountType.CHECKING, 500.00);
        ada.openAccount(AccountType.SAVINGS, 2000.00);

        Customer alan = bank.addCustomer("Alan Turing");
        alan.openAccount(AccountType.CHECKING, 2500.00);
        alan.openAccount(AccountType.TERM_DEPOSIT, 5000.00);

        System.out.println(ada.getName() + " is " + ada.getCustomerId());
        System.out.println(alan.getName() + " is " + alan.getCustomerId());
        System.out.println();
    }
}
