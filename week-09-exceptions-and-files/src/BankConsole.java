/*
 * Week 9 - Exceptions and files
 *
 * Session 1. transfer no longer checks everything in advance and guesses
 * the reason afterwards. It asks the bank, and catches what the bank
 * throws. The most specific catch comes first: InsufficientFundsException
 * gets its own message with the shortfall, and every other BankException
 * is caught by its parent class.
 *
 * Session 2. Two new menu options:
 *
 *   8  Save                  writes the bank three ways and reads each
 *                            file back, to compare sizes
 *   9  Import transactions   applies a CSV of transactions and reports
 *                            what was applied, refused or broken
 *
 * Still the only class that reads input or prints anything.
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class BankConsole {

    private final Bank bank;
    private final BankStorage storage;
    private final Scanner input;

    public BankConsole(Bank bank, BankStorage storage, Scanner input) {
        this.bank = bank;
        this.storage = storage;
        this.input = input;
    }

    public void run() {
        System.out.println("Welcome to " + bank.getName() + ".");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = input.nextLine().trim();
            switch (choice) {
                case "1" -> listCustomers();
                case "2" -> openAccount();
                case "3" -> transfer();
                case "4" -> payInterest();
                case "5" -> accountsByBalance();
                case "6" -> accountsByNumber();
                case "7" -> balanceSummary();
                case "8" -> save();
                case "9" -> importTransactions();
                case "0" -> running = false;
                default -> System.out.println(
                        "There is no option " + choice + ".");
            }
            System.out.println();
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println("1  List customers");
        System.out.println("2  Open an account");
        System.out.println("3  Transfer money");
        System.out.println("4  Pay monthly interest");
        System.out.println("5  Accounts by balance");
        System.out.println("6  Accounts by number");
        System.out.println("7  Balance summary");
        System.out.println("8  Save");
        System.out.println("9  Import transactions");
        System.out.println("0  Quit");
        System.out.print("> ");
    }

    private void listCustomers() {
        for (Customer customer : bank.getCustomers()) {
            System.out.println(customer);
            for (Account account : customer.getAccounts()) {
                System.out.println("    " + account);
            }
        }
        System.out.printf("Total on deposit: %.2f EUR%n",
                bank.getBalance());
    }

    // The natural order, from Account.compareTo: smallest balance first.
    private void accountsByBalance() {
        List<Account> accounts = bank.getAllAccounts();
        Collections.sort(accounts);
        printAccounts(accounts);
    }

    // Another order, supplied by a Comparator.
    private void accountsByNumber() {
        List<Account> accounts = bank.getAllAccounts();
        accounts.sort(new ByAccountNumber());
        printAccounts(accounts);
    }

    private void printAccounts(List<Account> accounts) {
        for (Account account : accounts) {
            System.out.println(account);
        }
    }

    /*
     * The bank, every customer and every account in one list. They have no
     * common parent, but all three are HasBalance, so one method prints
     * them all.
     */
    private void balanceSummary() {
        List<HasBalance> items = new ArrayList<>();
        items.add(bank);
        for (Customer customer : bank.getCustomers()) {
            items.add(customer);
            items.addAll(customer.getAccounts());
        }
        for (HasBalance item : items) {
            printBalance(item);
        }
    }

    private void printBalance(HasBalance item) {
        System.out.printf("%-28s %10.2f EUR%n",
                item.getLabel(), item.getBalance());
    }

    private void openAccount() {
        Customer customer = askForCustomer();
        if (customer == null) {
            return;
        }

        AccountType type = askForType();
        if (type == null) {
            return;
        }

        double opening = askForAmount("Opening balance: ");
        if (opening < 0) {
            System.out.println("That is not an amount.");
            return;
        }

        Account account = customer.openAccount(type, opening);
        System.out.println("Opened " + account);
    }

    /*
     * The console checks only what it read from the keyboard: an amount
     * that is not positive. Everything else is the bank's decision, and the
     * bank's exception says what went wrong. The console only reports it.
     */
    private void transfer() {
        System.out.print("From account number: ");
        String from = input.nextLine().trim().toUpperCase();
        System.out.print("To account number: ");
        String to = input.nextLine().trim().toUpperCase();
        double amount = askForAmount("Amount: ");

        if (amount <= 0) {
            System.out.println("A transfer has to be a positive amount.");
            return;
        }

        try {
            bank.transfer(from, to, amount);
            System.out.printf("Sent %.2f EUR.%n", amount);
        } catch (InsufficientFundsException e) {
            System.out.println(e.getMessage());
            System.out.printf("It is %.2f EUR short.%n", e.getShortfall());
        } catch (BankException e) {
            System.out.println(e.getMessage());
        }
    }

    /*
     * Saves the bank three ways, then reads each file back, to show that
     * every format gives back the same bank, and how big each file is.
     */
    private void save() {
        try {
            storage.saveText(bank);
            storage.saveBinary(bank);
            storage.saveSnapshot(bank);

            System.out.println("Saved the bank three ways:");
            report(storage.getTextFile(), storage.loadText());
            report(storage.getBinaryFile(), storage.loadBinary());
            report(storage.getSnapshotFile(), storage.loadSnapshot());
        } catch (IOException e) {
            System.out.println("Could not save: " + e);
        }
    }

    private void report(Path file, Bank readBack) throws IOException {
        System.out.printf("  %-14s %5d bytes   read back: %d customers, "
                + "%.2f EUR%n", file, Files.size(file),
                readBack.getCustomerCount(), readBack.getBalance());
    }

    private void importTransactions() {
        System.out.print("File (Enter for data/transactions.csv): ");
        String answer = input.nextLine().trim();
        Path file = Path.of(answer.isEmpty() ? "data/transactions.csv"
                                             : answer);
        try {
            ImportReport report = storage.importTransactions(bank, file);
            System.out.println(report);
            printLines("Refused", report.getRefused());
            printLines("Broken", report.getBroken());
        } catch (IOException e) {
            System.out.println("Could not read " + file + ": " + e);
        }
    }

    private void printLines(String heading, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        System.out.println(heading + ":");
        for (String line : lines) {
            System.out.println("  " + line);
        }
    }

    private void payInterest() {
        double paid = bank.applyMonthlyInterest();
        System.out.printf("Paid %.2f EUR of interest.%n", paid);
    }

    private Customer askForCustomer() {
        System.out.print("Customer id: ");
        String id = input.nextLine().trim();
        Customer customer = bank.findCustomer(id);
        if (customer == null) {
            System.out.println("No customer with id " + id + ".");
        }
        return customer;
    }

    /*
     * values() returns every constant of the enum, in the order they are
     * declared. The menu is built from it, so a new account type appears
     * here without any change to this class.
     */
    private AccountType askForType() {
        AccountType[] types = AccountType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.println("  " + (i + 1) + "  " + types[i].getLabel());
        }
        System.out.print("Type: ");

        String answer = input.nextLine().trim();
        int choice = toInt(answer);
        if (choice < 1 || choice > types.length) {
            System.out.println("There is no type " + answer + ".");
            return null;
        }
        return types[choice - 1];
    }

    private double askForAmount(String prompt) {
        System.out.print(prompt);
        String answer = input.nextLine().trim();
        try {
            return Double.parseDouble(answer);
        } catch (NumberFormatException wasNotANumber) {
            // Reading what somebody typed is this class's job, so handling
            // a typing mistake is too. -1 is not a valid amount, and every
            // caller already rejects amounts that are not positive.
            return -1;
        }
    }

    private int toInt(String answer) {
        try {
            return Integer.parseInt(answer);
        } catch (NumberFormatException wasNotANumber) {
            return -1;
        }
    }
}
