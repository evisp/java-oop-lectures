/*
 * Week 7, session 1 - Building on another class
 *
 * Runs with no input. Four things to see, in order.
 */
import java.util.ArrayList;
import java.util.List;

public class InheritanceApp {

    public static void main(String[] args) {
        oneObjectTwoLayers();
        theLoopThatDoesNotCare();
        whatEachOneDoesDifferently();
        theFreeAllowance();
    }

    /*
     * A SavingsAccount is one object with two layers. The Account layer
     * holds the number and the balance. The SavingsAccount layer holds the
     * rules. There is no second object anywhere.
     */
    private static void oneObjectTwoLayers() {
        System.out.println("--- One object, two layers ---");

        SavingsAccount savings = new SavingsAccount(2000.00);

        // Methods from the Account layer. This class does not define any
        // of them, and it has all of them.
        System.out.println("number    : " + savings.getAccountNumber());
        System.out.printf("balance   : %.2f%n", savings.getBalance());
        System.out.println("toString  : " + savings);

        // Two names for one object. The variable's type decides what you
        // are allowed to ask for. It does not decide what runs.
        Account asAnAccount = savings;
        System.out.println("same object: " + (asAnAccount == savings));

        // The compiler will not allow this through an Account variable,
        // because an Account has no such method:
        // asAnAccount.getWithdrawalsThisMonth();

        System.out.println();
    }

    /*
     * The method that pays interest is written once, against Account, and
     * three different methods run.
     */
    private static void theLoopThatDoesNotCare() {
        System.out.println("--- One loop, three answers ---");

        List<Account> accounts = new ArrayList<>();
        accounts.add(new CheckingAccount(1000.00));
        accounts.add(new SavingsAccount(1000.00));
        accounts.add(new TermDepositAccount(1000.00));
        accounts.add(new Account(AccountType.CHECKING, 1000.00));

        for (Account account : accounts) {
            double paid = account.applyMonthlyInterest();
            System.out.printf("%-38s paid %.2f%n", account, paid);
        }

        // No if. No switch. No getType. The object decides, because the
        // method belongs to the object and not to the loop.
        //
        // The fourth one is a plain Account, which nobody should be able to
        // open. It has no rate of its own, so it pays nothing and says
        // nothing about it. Week 8 is about making that impossible.

        System.out.println();
    }

    /*
     * The same request to three accounts with the same money in them.
     */
    private static void whatEachOneDoesDifferently() {
        System.out.println("--- Taking out 950 from each ---");

        Account current = new CheckingAccount(1000.00);
        Account savings = new SavingsAccount(1000.00);
        Account deposit = new TermDepositAccount(1000.00);

        System.out.printf("current : %-6s %s%n", current.withdraw(950.00), current);
        System.out.printf("savings : %-6s %s%n", savings.withdraw(950.00), savings);
        System.out.printf("deposit : %-6s %s%n", deposit.withdraw(950.00), deposit);

        // The savings account refused because fifty is less than the
        // hundred it has to keep. The term deposit refused because it
        // always does. Both said false, which is what Account promised,
        // so a caller holding an Account can handle all three the same way.

        System.out.println();
    }

    /*
     * A subclass can add state of its own, not just change a method.
     */
    private static void theFreeAllowance() {
        System.out.println("--- Three free, then fifty cents ---");

        CheckingAccount current = new CheckingAccount(100.00);

        for (int i = 1; i <= 5; i++) {
            boolean taken = current.withdraw(10.00);
            System.out.printf("withdrawal %d: %-6s balance %.2f  (used %d)%n",
                    i, taken, current.getBalance(), current.getWithdrawalsThisMonth());
        }

        // 100 - 10 - 10 - 10 - 10.50 - 10.50 = 49.00
        // The fee only appears from the fourth one.

        System.out.println("month ends");
        current.applyMonthlyInterest();
        System.out.println("used now    : " + current.getWithdrawalsThisMonth());
        System.out.println("next one is free again: " + current.withdraw(10.00));
        System.out.printf("balance     : %.2f%n", current.getBalance());
    }
}
