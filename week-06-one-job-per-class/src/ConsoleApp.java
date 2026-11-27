/*
 * Week 6, session 1 - The Single Responsibility Principle
 *
 * This is the whole program. It builds the model, builds the class that
 * talks to the user, and hands one to the other.
 *
 * Compare it with your own Sprint 1 main method, which probably reads
 * input, does arithmetic, makes decisions and prints results, all in one
 * place. Everything it did still happens in this program, but each job now
 * sits in a class whose name says what it is for.
 *
 * In week 13 one line here changes: the one that builds a BankConsole
 * builds a window instead.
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

    // A few customers so there is something to look at. The ids are printed
    // so you know what to type when the menu asks for one.
    private static void seed(Bank bank) {
        Customer ada = bank.addCustomer("Ada Lovelace");
        ada.openAccount(AccountType.CHECKING, 500.00);
        ada.openAccount(AccountType.SAVINGS, 2000.00);

        Customer alan = bank.addCustomer("Alan Turing");
        alan.openAccount(AccountType.CHECKING, 2500.00);
        alan.openAccount(AccountType.TERM_DEPOSIT, 5000.00);

        Customer grace = bank.addCustomer("Grace Hopper");
        grace.openAccount(AccountType.SAVINGS, 1200.00);

        for (Customer customer : bank.getCustomers()) {
            System.out.println(customer.getName() + " is "
                    + customer.getCustomerId());
        }
        System.out.println();
    }
}
