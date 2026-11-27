/*
 * Week 5, session 2 - Telling objects apart
 *
 * Since week 2 you have known that == on objects compares arrows, not
 * contents. This is the other half of that: deciding, for your own class,
 * what "the same one" means, and then making the library agree with you.
 */
import java.util.List;

public class EqualityApp {

    public static void main(String[] args) {
        Bank bank = new Bank("Bank of Tirana");
        Customer ada = bank.addCustomer("Ada Lovelace");

        Account account = ada.openAccount(500.00);
        String number = account.getAccountNumber();

        // The same account, arriving from somewhere outside the program.
        // Same number, so it is the same account. A second object, so it is
        // not the same arrow.
        Account restored = new Account(number, 500.00);

        System.out.println("--- Two objects, one account ---");
        System.out.println(account);
        System.out.println(restored);
        System.out.println("account == restored      : " + (account == restored));
        System.out.println("account.equals(restored) : " + account.equals(restored));

        System.out.println();
        System.out.println("--- What that buys you ---");

        List<Account> accounts = ada.getAccounts();
        System.out.println("contains(restored)       : "
                + accounts.contains(restored));
        System.out.println("indexOf(restored)        : "
                + accounts.indexOf(restored));

        // Before equals, both of those said false and -1, because the only
        // question the list could ask was "is this the same object". Finding
        // an account meant writing the loop yourself and comparing the
        // numbers by hand, every time.

        System.out.println();
        System.out.println("--- The contract ---");
        System.out.println("equal objects            : " + account.equals(restored));
        System.out.println("equal hash codes         : "
                + (account.hashCode() == restored.hashCode()));

        // Those two lines must never disagree. Change equals and forget
        // hashCode and nothing breaks today. It breaks later, somewhere
        // else, in a collection that uses hashing to find things fast.

        System.out.println();
        System.out.println("--- The balance is not part of it ---");

        restored.deposit(1000.00);
        System.out.println(restored);
        System.out.println("still equal              : " + account.equals(restored));

        // An account with 500 in it this morning and 1500 in it this
        // afternoon is the same account. Equality is a decision about
        // identity, not a comparison of everything the object happens to
        // hold right now.

        System.out.println();
        System.out.println("--- And the same decision on Customer ---");

        Customer alan = bank.addCustomer("Alan Turing");
        System.out.println("ada.equals(alan)         : " + ada.equals(alan));
        System.out.println("ada.equals(ada)          : " + ada.equals(ada));

        ada.setName("Ada Byron");
        Customer found = bank.findCustomer(ada.getCustomerId());
        System.out.println("after a name change      : " + ada.equals(found));

        // She changed her name. She is still the same customer, because the
        // id is what says who she is.
    }
}
