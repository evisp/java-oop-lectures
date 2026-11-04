/*
 * Week 8 - Promises a class must keep
 *
 * Only this comment changed this week. Diff the code against week 6. Four
 * weeks of redesign and the class that talks to people has not moved.
 *
 * Week 6, session 1 - One job per class
 *
 * Every line of output in this program comes from this file. Every Scanner
 * read is in this file. Open Bank, Customer, Account and AccountType and
 * search all four for "System.out". There is nothing to find.
 *
 * That line is not tidiness. It is three things:
 *
 *   - A method that prints cannot be tested, because a test cannot read what
 *     went to the screen. Week 10 depends on this.
 *   - A method that prints has already decided it is talking to a terminal.
 *     In week 13 it is talking to a window instead, and this is the only
 *     file that gets thrown away.
 *   - A class that both holds money and formats text has two jobs, and
 *     whichever one you come back to change, you have to read both.
 *
 * This class has one job: turn what the user typed into a method call, and
 * turn what came back into a sentence.
 */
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
                case "0" -> running = false;
                default -> System.out.println("There is no option " + choice + ".");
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
        System.out.printf("Total on deposit: %.2f EUR%n", bank.getTotalDeposits());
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

    private void transfer() {
        System.out.print("From account number: ");
        String from = input.nextLine().trim();
        System.out.print("To account number: ");
        String to = input.nextLine().trim();
        double amount = askForAmount("Amount: ");

        if (amount <= 0) {
            System.out.println("A transfer has to be a positive amount.");
            return;
        }

        // The console asks. The bank decides. The console says what happened.
        if (bank.transfer(from, to, amount)) {
            System.out.printf("Sent %.2f EUR.%n", amount);
        } else {
            System.out.println("That transfer did not go through.");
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
     * values() gives you every constant in the enum, in the order they were
     * declared. The menu below cannot drift out of step with the enum,
     * because it is built from it. A list of strings could.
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
            // Reading what somebody typed is this class's job, so catching
            // what they typed wrong is this class's job too. Week 9 has a
            // lot more to say about this.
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
