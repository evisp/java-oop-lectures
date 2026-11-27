/*
 * Week 4 - Objects that own other objects
 */
public class BankApp {

    public static void main(String[] args) {

        System.out.println("=== A customer with accounts ===");
        Customer ada = new Customer("Ada Lovelace");

        Account savings  = ada.openAccount(500.00);
        Account checking = ada.openAccount(2500.00);

        System.out.println("  " + ada);
        for (Account account : ada.getAccounts()) {
            System.out.println("    " + account);
        }

        System.out.println();
        System.out.println("=== The customer asks, it does not reach in ===");
        System.out.println("  Withdraw 200 from " + savings.getAccountNumber()
                + ": " + ada.withdrawFrom(savings.getAccountNumber(), 200.00));
        System.out.println("  Withdraw 900 from " + savings.getAccountNumber()
                + ": " + ada.withdrawFrom(savings.getAccountNumber(), 900.00));
        System.out.println("  Withdraw 50 from AC-9999: "
                + ada.withdrawFrom("AC-9999", 50.00));
        System.out.println("  " + ada);

        System.out.println();
        System.out.println("=== A rule about the relationship ===");
        System.out.println("  Close " + checking.getAccountNumber()
                + " with 2500 in it: " + ada.closeAccount(checking.getAccountNumber()));
        checking.withdraw(2500.00);
        System.out.println("  Close it again, now empty: "
                + ada.closeAccount(checking.getAccountNumber()));
        System.out.println("  " + ada);

        System.out.println();
        System.out.println("=== The list is not handed out ===");
        try {
            ada.getAccounts().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("  getAccounts().clear() throws UnsupportedOperationException");
        }
        System.out.println("  accounts still: " + ada.getAccountCount());

        // But the accounts inside the copy are the real accounts, because a
        // list holds arrows. This changes the customer's total, and it should.
        Account fromCopy = ada.getAccounts().get(0);
        fromCopy.deposit(1000.00);
        System.out.println("  after a deposit through the copy: " + ada.getTotalBalance());

        System.out.println();
        System.out.println("=== Two customers ===");
        Customer alan = new Customer("Alan Turing");
        alan.openAccount(4000.00);
        System.out.println("  " + ada);
        System.out.println("  " + alan);
        System.out.println("  Accounts opened in total: " + Account.getAccountsOpened());
    }
}