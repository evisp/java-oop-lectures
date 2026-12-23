/*
 * Week 10 - Maps and sets
 *
 * The menu had grown to ten options, and this week brings six more, so the
 * options are now in four groups:
 *
 *   1  Customers and accounts   list, find, open, close
 *   2  Money                    transfer, schedule, run scheduled, undo,
 *                               interest
 *   3  Reports                  two orders, summary, totals by type,
 *                               history of an account
 *   4  Files                    save, import
 *
 * The console reads the clock and tells the bank the date. The bank never
 * asks for it.
 *
 * Still the only class that reads input or prints anything.
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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
        System.out.println();

        boolean running = true;
        while (running) {
            String choice = choose(bank.getName(), List.of(
                    "Customers and accounts", "Money", "Reports", "Files"),
                    "Quit");
            System.out.println();
            switch (choice) {
                case "1" -> customersAndAccounts();
                case "2" -> money();
                case "3" -> reports();
                case "4" -> files();
                case "0" -> running = false;
                default -> noSuchOption(choice);
            }
            System.out.println();
        }
        System.out.println("Goodbye.");
    }

    // ------------------------------------------------------ the menus

    /*
     * Prints a title and numbered options, then reads the choice. Every
     * menu in the program is drawn by this one method.
     */
    private String choose(String title, List<String> options, String zero) {
        System.out.println(title);
        for (int i = 0; i < options.size(); i++) {
            System.out.println("  " + (i + 1) + "  " + options.get(i));
        }
        System.out.println("  0  " + zero);
        System.out.print("> ");
        return input.nextLine().trim();
    }

    private void noSuchOption(String choice) {
        System.out.println("There is no option " + choice + ".");
    }

    private void customersAndAccounts() {
        String choice = choose("Customers and accounts", List.of(
                "List customers", "Find an account", "Open an account",
                "Close an account"), "Back");
        switch (choice) {
            case "1" -> listCustomers();
            case "2" -> findAccount();
            case "3" -> openAccount();
            case "4" -> closeAccount();
            case "0" -> { }
            default -> noSuchOption(choice);
        }
    }

    private void money() {
        String choice = choose("Money", List.of(
                "Transfer money", "Schedule a transfer",
                "Run scheduled transfers", "Undo the last transaction",
                "Pay monthly interest"), "Back");
        switch (choice) {
            case "1" -> transfer();
            case "2" -> schedule();
            case "3" -> runScheduled();
            case "4" -> undo();
            case "5" -> payInterest();
            case "0" -> { }
            default -> noSuchOption(choice);
        }
    }

    private void reports() {
        String choice = choose("Reports", List.of(
                "Accounts by balance", "Accounts by number",
                "Balance summary", "Totals by account type",
                "History of an account"), "Back");
        switch (choice) {
            case "1" -> accountsByBalance();
            case "2" -> accountsByNumber();
            case "3" -> balanceSummary();
            case "4" -> totalsByType();
            case "5" -> history();
            case "0" -> { }
            default -> noSuchOption(choice);
        }
    }

    private void files() {
        String choice = choose("Files", List.of(
                "Save", "Import transactions"), "Back");
        switch (choice) {
            case "1" -> save();
            case "2" -> importTransactions();
            case "0" -> { }
            default -> noSuchOption(choice);
        }
    }

    // ---------------------------------------- customers and accounts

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

    // One get in the bank's index, however many customers there are.
    private void findAccount() {
        String number = askForNumber("Account number: ");
        Account account = bank.findAccount(number);
        if (account == null) {
            System.out.println("There is no account " + number + ".");
            return;
        }
        System.out.println(account);
        System.out.println(bank.historyOf(number).size()
                + " transaction(s) so far.");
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
        Account account = bank.openAccount(customer.getCustomerId(), type,
                opening);
        System.out.println("Opened " + account);
    }

    private void closeAccount() {
        String number = askForNumber("Account number: ");
        try {
            bank.closeAccount(number);
            System.out.println("Closed " + number + ".");
        } catch (BankException e) {
            System.out.println(e.getMessage());
        }
    }

    // ----------------------------------------------------------- money

    private void transfer() {
        String from = askForNumber("From account number: ");
        String to = askForNumber("To account number: ");
        double amount = askForAmount("Amount: ");
        if (amount <= 0) {
            System.out.println("A transfer has to be a positive amount.");
            return;
        }
        try {
            Transaction done = bank.transfer(from, to, amount, today());
            System.out.printf("Sent %.2f EUR (%s).%n", amount, done.getId());
        } catch (InsufficientFundsException e) {
            System.out.println(e.getMessage());
            System.out.printf("It is %.2f EUR short.%n", e.getShortfall());
        } catch (BankException e) {
            System.out.println(e.getMessage());
        }
    }

    private void schedule() {
        String from = askForNumber("From account number: ");
        String to = askForNumber("To account number: ");
        double amount = askForAmount("Amount: ");
        if (amount <= 0) {
            System.out.println("A transfer has to be a positive amount.");
            return;
        }
        try {
            Transaction waiting = bank.schedule(from, to, amount, today());
            System.out.println("Scheduled " + waiting.getId() + ". "
                    + bank.getScheduled().size() + " transfer(s) waiting.");
        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    /*
     * Shows the queue in order, runs it, then lists what was refused. The
     * refused transfers come back in a map from transaction to reason, so
     * the loop goes over its entries: each entry is one key and its value.
     */
    private void runScheduled() {
        List<Transaction> waiting = bank.getScheduled();
        if (waiting.isEmpty()) {
            System.out.println("Nothing is scheduled.");
            return;
        }
        System.out.println("Running, first in, first out:");
        for (Transaction transaction : waiting) {
            System.out.println("  " + transaction);
        }
        Map<Transaction, String> refused = bank.runScheduled();
        System.out.println((waiting.size() - refused.size()) + " ran, "
                + refused.size() + " refused.");
        for (Map.Entry<Transaction, String> entry : refused.entrySet()) {
            System.out.println("  " + entry.getKey().getId() + ": "
                    + entry.getValue());
        }
    }

    private void undo() {
        try {
            Transaction reversal = bank.undoLast(today());
            System.out.println("Put back with " + reversal);
        } catch (BankException e) {
            System.out.println(e.getMessage());
        }
    }

    private void payInterest() {
        double paid = bank.applyMonthlyInterest();
        System.out.printf("Paid %.2f EUR of interest.%n", paid);
    }

    // --------------------------------------------------------- reports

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

    // The bank, every customer and every account: all of them HasBalance.
    private void balanceSummary() {
        List<HasBalance> items = new ArrayList<>();
        items.add(bank);
        for (Customer customer : bank.getCustomers()) {
            items.add(customer);
            items.addAll(customer.getAccounts());
        }
        for (HasBalance item : items) {
            System.out.printf("%-28s %10.2f EUR%n",
                    item.getLabel(), item.getBalance());
        }
    }

    private void totalsByType() {
        Map<AccountType, Double> totals = bank.totalsByType();
        for (Map.Entry<AccountType, Double> entry : totals.entrySet()) {
            System.out.printf("%-16s %10.2f EUR%n",
                    entry.getKey().getLabel(), entry.getValue());
        }
    }

    private void history() {
        String number = askForNumber("Account number: ");
        if (bank.findAccount(number) == null) {
            System.out.println("There is no account " + number + ".");
            return;
        }
        List<Transaction> found = bank.historyOf(number);
        if (found.isEmpty()) {
            System.out.println("No transactions yet.");
        }
        for (Transaction transaction : found) {
            System.out.println(transaction);
        }
    }

    // ----------------------------------------------------------- files

    private void save() {
        try {
            storage.saveText(bank);
            System.out.printf("Saved to %s: %d bytes, %d transaction(s).%n",
                    storage.getTextFile(),
                    Files.size(storage.getTextFile()),
                    bank.getHistory().size());
        } catch (IOException e) {
            System.out.println("Could not save: " + e);
        }
    }

    private void importTransactions() {
        System.out.print("File (Enter for data/transactions.csv): ");
        String answer = input.nextLine().trim();
        Path file = Path.of(answer.isEmpty() ? "data/transactions.csv"
                                             : answer);
        try {
            ImportReport report = storage.importTransactions(bank, file);
            System.out.println(report);
            Map<String, Integer> byReason = report.getRefusalsByReason();
            for (Map.Entry<String, Integer> entry : byReason.entrySet()) {
                System.out.printf("  %-30s %3d%n", entry.getKey(),
                        entry.getValue());
            }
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

    // ---------------------------------------------------------- input

    private LocalDate today() {
        return LocalDate.now();
    }

    private String askForNumber(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim().toUpperCase();
    }

    private Customer askForCustomer() {
        System.out.print("Customer id: ");
        String id = input.nextLine().trim().toUpperCase();
        Customer customer = bank.findCustomer(id);
        if (customer == null) {
            System.out.println("No customer with id " + id + ".");
        }
        return customer;
    }

    // values() lists every constant of the enum, in declaration order.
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

    // -1 is not a valid amount, and every caller rejects amounts that are
    // not positive, so a typing mistake needs no exception of its own.
    private double askForAmount(String prompt) {
        System.out.print(prompt);
        String answer = input.nextLine().trim();
        try {
            return Double.parseDouble(answer);
        } catch (NumberFormatException wasNotANumber) {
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
