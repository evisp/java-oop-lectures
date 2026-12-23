/*
 * Week 9 - unchanged since week 8, session 2
 *
 * A Comparator: an order for accounts supplied from outside the class.
 */
import java.util.Comparator;

public class ByAccountNumber implements Comparator<Account> {

    @Override
    public int compare(Account first, Account second) {
        return first.getAccountNumber().compareTo(second.getAccountNumber());
    }
}
