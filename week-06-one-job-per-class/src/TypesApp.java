/*
 * Week 6, session 2 - A fixed set of values
 *
 * Runs without typing anything, so you can watch the enum work before you
 * go near the menu.
 */
public class TypesApp {

    public static void main(String[] args) {
        Bank bank = new Bank("Bank of Tirana");
        Customer ada = bank.addCustomer("Ada Lovelace");

        Account current = ada.openAccount(AccountType.CHECKING, 500.00);
        Account savings = ada.openAccount(AccountType.SAVINGS, 2000.00);
        Account deposit = ada.openAccount(AccountType.TERM_DEPOSIT, 5000.00);

        System.out.println("--- Every type, once, in one place ---");
        for (AccountType type : AccountType.values()) {
            System.out.printf("%-14s %-18s %.2f%% a month%n",
                    type.name(), type.getLabel(), type.getMonthlyInterestRate() * 100);
        }

        // name() is the constant as written in the source. getLabel() is what
        // a person should read. Keep those two jobs apart.

        System.out.println();
        System.out.println("--- Interest, with no switch anywhere ---");
        System.out.println(current);
        System.out.println(savings);
        System.out.println(deposit);

        System.out.printf("Paid %.2f EUR of interest%n", bank.applyMonthlyInterest());

        System.out.println(current);
        System.out.println(savings);
        System.out.println(deposit);

        // Add a fourth account type and not one line above changes. The rate
        // is data, and the data lives on the type.

        System.out.println();
        System.out.println("--- Withdrawing, where the switch still is ---");
        System.out.println("500 from the current account : " + current.withdraw(500.00));
        System.out.println("2000 from the savings account: " + savings.withdraw(2000.00));
        System.out.println("100 from the savings account : " + savings.withdraw(100.00));
        System.out.println("100 from the term deposit    : " + deposit.withdraw(100.00));

        // Three different answers, and no field could have held them. Open
        // Account.withdraw and read the comment above the switch.

        System.out.println();
        System.out.println("--- What a String could never do ---");

        AccountType fromText = AccountType.valueOf("SAVINGS");
        System.out.println("valueOf(\"SAVINGS\")  : " + fromText);

        try {
            AccountType.valueOf("CRYPTO");
        } catch (IllegalArgumentException notAType) {
            System.out.println("valueOf(\"CRYPTO\")   : " + notAType.getMessage());
        }

        // The important half is what you cannot see here. There is no line
        // anywhere in this program that compiles with a misspelt account
        // type in it, because AccountType.CHEKING is not something you can
        // write. The old List<String> let you write it and find out later.
    }
}
