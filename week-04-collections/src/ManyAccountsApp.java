/*
 * Week 4 - Many objects
 *
 * A list of objects is a list of arrows. The accounts sit outside the list.
 */
import java.util.ArrayList;
import java.util.List;

public class ManyAccountsApp {

    public static void main(String[] args) {

        // An array decides its size once, forever.
        System.out.println("=== An array runs out ===");
        Account[] fixed = new Account[3];
        fixed[0] = new Account(500.00);
        fixed[1] = new Account(2500.00);
        System.out.println("  fixed.length = " + fixed.length);
        System.out.println("  fixed[2]     = " + fixed[2]);
        System.out.println("  There is nowhere to put a fourth account.");

        // The variable is a List, which is the promise: something you can add
        // to and look through. The object is an ArrayList, which is one way of
        // keeping that promise. Swap the implementation later and one line
        // changes instead of forty.
        System.out.println();
        System.out.println("=== A list grows ===");
        List<Account> accounts = new ArrayList<>();
        accounts.add(new Account(1500.00));
        accounts.add(new Account(80.00));
        accounts.add(new Account(3200.00));
        System.out.println("  size()  = " + accounts.size());
        System.out.println("  get(0)  = " + accounts.get(0));

        // add() copies nothing. The list and the variable hold arrows to the
        // same account, so a deposit through either is visible through both.
        System.out.println();
        System.out.println("=== add() copies nothing ===");
        Account ada = new Account(500.00);
        accounts.add(ada);
        System.out.println("  before deposit, from the list: " + accounts.get(3).getBalance());
        ada.deposit(1000.00);
        System.out.println("  after  deposit, from the list: " + accounts.get(3).getBalance());

        System.out.println();
        System.out.println("=== Working through them ===");
        for (Account account : accounts) {
            System.out.println("  " + account);
        }

        // The loop variable is another arrow to the same account, so this
        // really does change them.
        for (Account account : accounts) {
            account.deposit(10.00);
        }
        System.out.println("  after 10 into each:");
        for (int i = 0; i < accounts.size(); i++) {
            System.out.println("  " + i + ": " + accounts.get(i));
        }

        System.out.println();
        System.out.println("=== Searching ===");
        String wanted = accounts.get(1).getAccountNumber();
        System.out.println("  looking for " + wanted);
        System.out.println("  found: " + findByNumber(accounts, wanted));
        System.out.println("  looking for AC-9999");
        System.out.println("  found: " + findByNumber(accounts, "AC-9999"));

        // contains() asks each element whether it equals the one passed in,
        // and without any instruction from us "equals" still means "is the
        // same object". Two accounts with identical data are not the same
        // account as far as this method is concerned. Week 5 changes that.
        System.out.println();
        System.out.println("=== contains() compares identity ===");
        Account twin = new Account(510.00);
        System.out.println("  accounts.contains(ada)  : " + accounts.contains(ada));
        System.out.println("  accounts.contains(twin) : " + accounts.contains(twin));

        System.out.println();
        System.out.println("=== Removing while looping ===");
        try {
            for (Account account : accounts) {
                if (account.getBalance() < 100.00) {
                    accounts.remove(account);
                }
            }
        } catch (java.util.ConcurrentModificationException e) {
            System.out.println("  ConcurrentModificationException");
            System.out.println("  The loop was walking the list while we rearranged it.");
        }

        System.out.println();
        System.out.println("=== Collect first, remove afterwards ===");
        List<Account> small = new ArrayList<>();
        for (Account account : accounts) {
            if (account.getBalance() < 100.00) {
                small.add(account);
            }
        }
        accounts.removeAll(small);
        System.out.println("  removed " + small.size() + ", " + accounts.size() + " left");

        // A list that was decided once should not be a list anyone can extend.
        System.out.println();
        System.out.println("=== A list that cannot change ===");
        List<String> types = List.of("CHECKING", "SAVINGS", "DEPOSIT");
        System.out.println("  " + types);
        try {
            types.add("CRYPTO");
        } catch (UnsupportedOperationException e) {
            System.out.println("  add() on a List.of throws UnsupportedOperationException");
        }
    }

    static Account findByNumber(List<Account> accounts, String number) {
        for (Account account : accounts) {
            // .equals on the strings, never ==
            if (account.getAccountNumber().equals(number)) {
                return account;
            }
        }
        return null;
    }
}