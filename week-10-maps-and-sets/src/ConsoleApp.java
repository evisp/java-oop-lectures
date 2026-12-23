/*
 * Week 10 - Maps and sets
 *
 * Unchanged since week 9, apart from seed: accounts are now opened through
 * the bank, which keeps its index of accounts up to date.
 *
 * At start, ConsoleApp loads the bank saved in data/bank.csv. The first
 * time, there is no such file yet, and it starts with three sample
 * customers instead.
 *
 * The two catch blocks are in order: NoSuchFileException is one kind of
 * IOException, so it has to come first. The other way round, the general
 * catch would take every IOException and the compiler would reject the
 * specific one as unreachable.
 *
 * Run it with the week folder as the working directory, so that the
 * relative path data/ points at the data folder next to src.
 */
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Scanner;

public class ConsoleApp {

    public static void main(String[] args) {
        BankStorage storage = new BankStorage(Path.of("data"));
        Bank bank = loadOrStart(storage);

        Scanner input = new Scanner(System.in);
        BankConsole console = new BankConsole(bank, storage, input);
        console.run();
    }

    private static Bank loadOrStart(BankStorage storage) {
        try {
            Bank bank = storage.loadText();
            System.out.println("Loaded " + bank + " from "
                    + storage.getTextFile() + ".");
            System.out.println();
            return bank;
        } catch (NoSuchFileException e) {
            System.out.println("No saved bank yet. Starting with three "
                    + "sample customers.");
        } catch (IOException e) {
            System.out.println("Could not read the saved bank: "
                    + e.getMessage());
            System.out.println("Starting with three sample customers.");
        }
        Bank bank = new Bank("Bank of Tirana");
        seed(bank);
        return bank;
    }

    // A few customers so there is something to look at. The ids are printed
    // so you know what to type when the menu asks for one.
    private static void seed(Bank bank) {
        String ada = bank.addCustomer("Ada Lovelace").getCustomerId();
        bank.openAccount(ada, AccountType.CHECKING, 500.00);
        bank.openAccount(ada, AccountType.SAVINGS, 2000.00);

        String alan = bank.addCustomer("Alan Turing").getCustomerId();
        bank.openAccount(alan, AccountType.CHECKING, 2500.00);
        bank.openAccount(alan, AccountType.TERM_DEPOSIT, 5000.00);

        String grace = bank.addCustomer("Grace Hopper").getCustomerId();
        bank.openAccount(grace, AccountType.SAVINGS, 1200.00);

        for (Customer customer : bank.getCustomers()) {
            System.out.println(customer.getName() + " is "
                    + customer.getCustomerId());
        }
        System.out.println();
    }
}
