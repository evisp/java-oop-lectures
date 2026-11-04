/*
 * Week 8, session 2 - Many classes, one call
 *
 * Runs with no input. Four things, and the first one is a debt from week 4.
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

public class InterfaceApp {

    public static void main(String[] args) {
        theDeclarationFromWeekFour();
        theSortRuleFromWeekFour();
        threeClassesOneLoop();
        whichToolWhen();
    }

    /*
     * Week 4 told you to write this and said week 8 would explain it.
     */
    private static void theDeclarationFromWeekFour() {
        System.out.println("--- List is an interface ---");

        List<Account> accounts = new ArrayList<>();
        accounts.add(new SavingsAccount(500.00));
        accounts.add(new CheckingAccount(1500.00));

        System.out.println("an ArrayList: " + accounts.size() + " accounts");

        // The same declaration, a completely different class on the right.
        // LinkedList stores things in a different way for different reasons.
        // Not one line below this changes.
        List<Account> same = new LinkedList<>();
        same.add(new SavingsAccount(500.00));
        same.add(new CheckingAccount(1500.00));

        System.out.println("a LinkedList: " + same.size() + " accounts");

        // That is what you were buying. The left side says what you need.
        // The right side says who is doing it today, and it can change
        // without anything that uses the list noticing.
        //
        // Swap List for ArrayList on the left of both and the program still
        // runs. It also now insists on an ArrayList for ever, in every
        // method you pass it to.

        System.out.println();
    }

    /*
     * And week 4 showed you one line of sorting and promised the rule later.
     */
    private static void theSortRuleFromWeekFour() {
        System.out.println("--- Sorting, two ways ---");

        List<Account> accounts = new ArrayList<>();
        accounts.add(new SavingsAccount(1500.00));
        accounts.add(new CheckingAccount(200.00));
        accounts.add(new TermDepositAccount(900.00));

        // Way one. No rule passed in, because Account implements
        // Comparable and carries its own. Open Account.compareTo.
        Collections.sort(accounts);
        System.out.println("by the account's own rule, lowest first:");
        for (Account account : accounts) {
            System.out.println("  " + account);
        }

        // Way two, which is what week 4 actually showed you. The rule is
        // supplied at the call instead of living in the class, which is how
        // you sort by something the class never thought of.
        accounts.sort(Comparator.comparing(Account::getAccountNumber).reversed());
        System.out.println("by number, backwards, decided right here:");
        for (Account account : accounts) {
            System.out.println("  " + account);
        }

        // One class, one natural order, built in. Any number of other
        // orders, supplied by whoever needs them.

        System.out.println();
    }

    /*
     * The thing an abstract class could never have done.
     */
    private static void threeClassesOneLoop() {
        System.out.println("--- Three unrelated classes, one list ---");

        Bank bank = new Bank("Bank of Tirana");

        Customer ada = bank.addCustomer("Ada Lovelace");
        ada.openAccount(AccountType.CHECKING, 500.00);
        ada.openAccount(AccountType.SAVINGS, 2000.00);

        Customer alan = bank.addCustomer("Alan Turing");
        alan.openAccount(AccountType.TERM_DEPOSIT, 5000.00);

        // A Bank, two Customers and three Accounts in one list.
        //
        // There is no class all six of those could extend. A Customer is
        // not a kind of Account. A Bank is not a kind of Customer. Writing
        // a parent for them would have been inventing a family that does
        // not exist, and a class only gets one parent anyway.
        List<HasBalance> everything = new ArrayList<>();
        everything.add(bank);
        for (Customer customer : bank.getCustomers()) {
            everything.add(customer);
            everything.addAll(customer.getAccounts());
        }

        for (HasBalance item : everything) {
            System.out.printf("%-34s %10.2f%n", item.getLabel(), item.getBalance());
        }

        // The loop asks two questions. It has no idea what it is holding
        // and no way of finding out without going out of its way. Six
        // objects, three classes, one loop, no if and no switch.

        System.out.println();
    }

    private static void whichToolWhen() {
        System.out.println("--- Which one to reach for ---");
        System.out.println("Account is an abstract class because the three kinds of");
        System.out.println("account share real code: a number, a balance, deposit,");
        System.out.println("and the arithmetic in withdraw. Sharing code is the job.");
        System.out.println();
        System.out.println("HasBalance is an interface because Account, Customer and");
        System.out.println("Bank share no code at all. They share one question they");
        System.out.println("can each answer in their own way.");
        System.out.println();
        System.out.println("Shared code, one family       -> abstract class");
        System.out.println("Shared question, no family    -> interface");
    }
}
