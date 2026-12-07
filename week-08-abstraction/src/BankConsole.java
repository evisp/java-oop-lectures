/*
 * Week 8 - Interfaces
 *
 * Three new menu options, each using an interface:
 *
 *   5  Accounts by balance   Collections.sort uses Comparable<Account>
 *   6  Accounts by number    List.sort uses a Comparator, ByAccountNumber
 *   7  Balance summary       one method prints anything that HasBalance
 *
 * Still the only class that reads input or prints anything.
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class BankConsole {

    private final Bank bank;
    private final Scanner input;

    public BankConsole(Bank bank, Scanner input) {
        this.bank = bank;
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
     * The bank answers only true or false, so before asking it the console
     * checks what it can explain to a person: an account number that does
     * not exist, or the same account twice. If the bank still says no, the
     * sending account refused the withdrawal, by its own rule.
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
        if (bank.findAccount(from) == null) {
            System.out.println("There is no account " + from + ".");
            return;
        }
        if (bank.findAccount(to) == null) {
            System.out.println("There is no account " + to + ".");
            return;
        }
        if (from.equals(to)) {
            System.out.println("Both account numbers are the same.");
            return;
        }

        // The console asks, the bank decides, the console reports.
        if (bank.transfer(from, to, amount)) {
            System.out.printf("Sent %.2f EUR.%n", amount);
        } else {
            System.out.println(bank.findAccount(from)
                    + " did not allow that withdrawal.");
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
            // a typing mistake is too. Week 9 covers try and catch.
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
