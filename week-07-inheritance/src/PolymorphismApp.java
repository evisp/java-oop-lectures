/*
 * Week 7, session 2 - Polymorphism
 *
 * Run it as it is. Then open TermDepositAccount, swap the two versions of
 * withdraw, and run it again. Nothing in this file changes, and it stops
 * at the first loop that withdraws: code written for Account, crashed by
 * a class it never mentions.
 */
import java.util.List;

public class PolymorphismApp {

    public static void main(String[] args) {
        Customer ada = new Customer("Ada Lovelace");
        ada.openAccount(AccountType.CHECKING, 1000.00);
        ada.openAccount(AccountType.SAVINGS, 1000.00);
        ada.openAccount(AccountType.TERM_DEPOSIT, 1000.00);
        List<Account> accounts = ada.getAccounts();

        System.out.println("--- One list, three kinds of account ---");
        for (Account account : accounts) {
            System.out.println(account);
        }

        // The loop variable is an Account. Each object runs its own
        // withdraw. No if, no switch, no question about the type.
        System.out.println();
        System.out.println("--- One call, three behaviours ---");
        for (Account account : accounts) {
            boolean done = account.withdraw(950.00);
            System.out.println(account.getType() + ", 950 out: " + done);
        }

        // The declared type decides what you may call. The object decides
        // which version runs.
        System.out.println();
        System.out.println("--- Declared type, actual class ---");
        Account account = new SavingsAccount(500.00);
        System.out.println("450 out: " + account.withdraw(450.00));
        // account.getFreeWithdrawalsLeft();   does not compile: the
        //                                     variable is an Account
        System.out.println(account);

        // A method written for Account, long before the subclasses existed.
        // It relies on Account's promise and nothing else.
        System.out.println();
        System.out.println("--- A method written for Account ---");
        for (Account each : accounts) {
            chargeCardFee(each);
        }
    }

    private static void chargeCardFee(Account account) {
        if (account.withdraw(2.00)) {
            System.out.println("Card fee charged to " + account.getType());
        } else {
            System.out.println("No card fee for " + account.getType());
        }
    }
}
