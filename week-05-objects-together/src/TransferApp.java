/*
 * Week 5, session 1 - Ada wants to send 200 to Alan
 *
 * Run this. The first half is the version students write before they are
 * shown anything, and it is wrong in a way the compiler cannot see.
 */
public class TransferApp {

    public static void main(String[] args) {
        theWrongWay();
        System.out.println();
        theRightWay();
    }

    /*
     * No Bank. Just two accounts and the two lines that look obvious.
     */
    private static void theWrongWay() {
        System.out.println("--- Doing it in main ---");

        Customer ada = new Customer("Ada Lovelace");
        Customer alan = new Customer("Alan Turing");

        Account from = ada.openAccount(500.00);
        Account to = alan.openAccount(2500.00);

        System.out.printf("Before: %.2f in the two accounts%n",
                from.getBalance() + to.getBalance());

        // Ada has 500. She tries to send 800.
        from.withdraw(800.00);   // returns false, and nobody looked
        to.deposit(800.00);      // so this runs anyway

        System.out.println(from);
        System.out.println(to);
        System.out.printf("After:  %.2f in the two accounts%n",
                from.getBalance() + to.getBalance());

        System.out.println("800 euros appeared from nowhere.");
        System.out.println("Both classes did exactly what they were told.");
        System.out.println("The rule that was broken belongs to neither of them.");
    }

    /*
     * The same thing with somewhere for the rule to live.
     */
    private static void theRightWay() {
        System.out.println("--- Asking the bank ---");

        Bank bank = new Bank("Bank of Tirana");

        Customer ada = bank.addCustomer("Ada Lovelace");
        Customer alan = bank.addCustomer("Alan Turing");

        Account from = ada.openAccount(500.00);
        Account to = alan.openAccount(2500.00);

        System.out.printf("Total on deposit: %.2f%n", bank.getTotalDeposits());

        boolean tooMuch = bank.transfer(
                from.getAccountNumber(), to.getAccountNumber(), 800.00);
        System.out.println("Sending 800: " + tooMuch);
        System.out.printf("Total on deposit: %.2f   (nothing moved)%n",
                bank.getTotalDeposits());

        boolean sent = bank.transfer(
                from.getAccountNumber(), to.getAccountNumber(), 200.00);
        System.out.println("Sending 200: " + sent);
        System.out.println(from);
        System.out.println(to);
        System.out.printf("Total on deposit: %.2f   (still the same)%n",
                bank.getTotalDeposits());

        System.out.println("Money moved between accounts and the total never changed.");
        System.out.println("That is the rule, and now one class owns it.");

        // An account that does not exist is an ordinary outcome.
        System.out.println("Sending to AC-9999: "
                + bank.transfer(from.getAccountNumber(), "AC-9999", 50.00));

        // Sending to yourself is not a transfer.
        System.out.println("Sending to itself: "
                + bank.transfer(from.getAccountNumber(), from.getAccountNumber(), 50.00));

        // A negative amount is a bug in the caller, so it throws rather than
        // returning false. Uncomment it and read the message.
        // bank.transfer(from.getAccountNumber(), to.getAccountNumber(), -50.00);
    }
}
