/*
 * Week 7, session 1 - Inheritance
 *
 * Run it. It needs no input.
 *
 * Each section builds one kind of account directly, so you can see what a
 * subclass gets from Account and what it adds. In the real program
 * Customer.openAccount creates them; here we skip it to look closer.
 */
public class InheritanceApp {

    public static void main(String[] args) {
        System.out.println("--- One object, two layers ---");
        CheckingAccount checking = new CheckingAccount(500.00);
        checking.deposit(100.00);                   // written in Account
        System.out.println(checking);
        System.out.println("getBalance, from Account        : "
                + checking.getBalance());
        System.out.println("getFreeWithdrawalsLeft, its own : "
                + checking.getFreeWithdrawalsLeft());

        System.out.println();
        System.out.println("--- Three free withdrawals, then a fee ---");
        for (int i = 1; i <= 4; i++) {
            checking.withdraw(50.00);
            System.out.println("Withdrawal " + i + ": " + checking);
        }

        System.out.println();
        System.out.println("--- Savings keeps 100 in ---");
        SavingsAccount savings = new SavingsAccount(1000.00);
        System.out.println("950 out: " + savings.withdraw(950.00));
        System.out.println("900 out: " + savings.withdraw(900.00));
        System.out.println(savings);

        System.out.println();
        System.out.println("--- A term deposit refuses ---");
        TermDepositAccount deposit = new TermDepositAccount(5000.00);
        System.out.println("10 out : " + deposit.withdraw(10.00));
        System.out.println(deposit);

        System.out.println();
        System.out.println("--- Interest, written once in Account ---");
        System.out.printf("Current account paid %.2f%n",
                checking.applyMonthlyInterest());
        System.out.printf("Savings account paid %.2f%n",
                savings.applyMonthlyInterest());
        System.out.printf("Term deposit paid    %.2f%n",
                deposit.applyMonthlyInterest());
        System.out.println(checking);
    }
}
