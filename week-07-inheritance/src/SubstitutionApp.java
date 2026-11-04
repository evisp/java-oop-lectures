/*
 * Week 7, session 2 - When inheritance hurts
 *
 * Run this as it is. Everything works.
 *
 * Then open TermDepositAccount, swap version 1 of withdraw for version 2,
 * and run it again. Nothing in this file changes, and it crashes.
 *
 * That is the lesson. The damage does not happen in the subclass. It
 * happens in code that was written before the subclass existed and that
 * cannot see it.
 */
import java.util.ArrayList;
import java.util.List;

public class SubstitutionApp {

    public static void main(String[] args) {
        List<Account> accounts = new ArrayList<>();
        accounts.add(new CheckingAccount(500.00));
        accounts.add(new SavingsAccount(500.00));
        accounts.add(new TermDepositAccount(500.00));

        System.out.println("--- Closing down the branch ---");
        System.out.println("Take out whatever each account will give us.");
        System.out.println();

        double collected = 0;
        for (Account account : accounts) {
            collected += emptyAccount(account);
        }

        System.out.printf("%nCollected %.2f EUR in total.%n", collected);
        System.out.println("Three kinds of account, one method, no crash.");
        System.out.println();
        System.out.println("Now go and read version 2 in TermDepositAccount.");
    }

    /*
     * This is the method that matters.
     *
     * It takes an Account. It was written against what Account promises:
     * getBalance tells you what is in there, and withdraw either takes the
     * money and says true or takes nothing and says false.
     *
     * It knows nothing about current accounts, savings accounts or term
     * deposits, and it should not have to. Nobody will come back and update
     * it when a fourth kind of account is added.
     *
     * It has no try, no catch, and no check for what kind of object it was
     * handed. All three of those absences are deliberate.
     */
    private static double emptyAccount(Account account) {
        // Taken before the withdrawal, so the line below describes the
        // account as it was when we asked.
        String before = account.toString();
        double available = account.getBalance();

        if (available <= 0) {
            System.out.printf("%-38s nothing in it%n", before);
            return 0.00;
        }

        if (account.withdraw(available)) {
            System.out.printf("%-38s took %.2f%n", before, available);
            return available;
        }

        System.out.printf("%-38s would not give it up%n", before);
        return 0.00;
    }
}
