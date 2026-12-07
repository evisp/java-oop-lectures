/*
 * Week 8, session 2 - Interfaces
 *
 * Accounts already have a natural order, by balance, from compareTo in
 * Account. Sometimes a person wants a different order. A Comparator is an
 * object whose only job is to compare two others, and it is Java's own
 * interface: implement compare, and List.sort can use it.
 *
 * One class has one natural order. It can be sorted in any number of other
 * orders, each supplied by a small class like this one.
 */
import java.util.Comparator;

public class ByAccountNumber implements Comparator<Account> {

    @Override
    public int compare(Account first, Account second) {
        return first.getAccountNumber().compareTo(second.getAccountNumber());
    }
}
