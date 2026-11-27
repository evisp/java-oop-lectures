/*
 * Week 6, session 2 - Enumerations
 *
 * Runs without any input, so you can watch the enum work before you use
 * the menu.
 */
public class TypesApp {

    public static void main(String[] args) {
        Bank bank = new Bank("Bank of Tirana");
        Customer ada = bank.addCustomer("Ada Lovelace");

        Account current = ada.openAccount(AccountType.CHECKING, 500.00);
        Account savings = ada.openAccount(AccountType.SAVINGS, 2000.00);
        Account deposit = ada.openAccount(AccountType.TERM_DEPOSIT, 5000.00);

        System.out.println("--- Every type, listed once ---");
        for (AccountType type : AccountType.values()) {
            System.out.printf("%-14s %-17s %.2f%% a month%n",
                    type.name(), type.getLabel(),
                    type.getMonthlyInterestRate() * 100);
        }

        // name() is the constant as written in the source.
        // getLabel() is what a person should read.

        System.out.println();
        System.out.println("--- Interest: the rate is data ---");
        System.out.println(current);
        System.out.println(savings);
        System.out.println(deposit);

        System.out.printf("Paid %.2f EUR of interest%n",
                bank.applyMonthlyInterest());

        System.out.println(current);
        System.out.println(savings);
        System.out.println(deposit);

        System.out.println();
        System.out.println("--- Withdrawing: the rule is behaviour ---");
        System.out.println("500 from the current account : "
                + current.withdraw(500.00));
        System.out.println("2000 from the savings account: "
                + savings.withdraw(2000.00));
        System.out.println("100 from the savings account : "
                + savings.withdraw(100.00));
        System.out.println("100 from the term deposit    : "
                + deposit.withdraw(100.00));

        System.out.println();
        System.out.println("--- From text to a type ---");

        AccountType fromText = AccountType.valueOf("SAVINGS");
        System.out.println("valueOf(\"SAVINGS\")  : " + fromText);

        // valueOf throws an exception for text it does not recognise.
        // try and catch let the program carry on; week 9 explains them.
        try {
            AccountType.valueOf("CRYPTO");
        } catch (IllegalArgumentException notAType) {
            System.out.println("valueOf(\"CRYPTO\")   : "
                    + notAType.getMessage());
        }
    }
}
