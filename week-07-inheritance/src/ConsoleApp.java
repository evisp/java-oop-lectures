/*
 * Week 7 - Inheritance
 *
 * Unchanged from week 6. It builds the model, builds the class that talks
 * to the user, and hands one to the other.
 *
 * The seed data asks for account types, as before. Customer.openAccount
 * turns each one into the right class.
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
