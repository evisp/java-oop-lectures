/*
 * Week 7, session 2 - The class you should not write
 *
 * A customer is a list of accounts, so why not extend ArrayList? Every
 * method of ArrayList comes for free.
 *
 * That is the problem. clear, add, remove and set all come too, and none
 * of them asks this class first. Anyone holding a CustomerAsList can empty
 * it, or add someone else's account to it. The rules Customer enforces in
 * openAccount and closeAccount have nowhere to live.
 *
 * Customer has held a list since week 4 instead of being one, and that is
 * why it can refuse. Compare the two in CompositionApp.
 *
 * Eclipse shows a warning on the class line, about serialVersionUID. That
 * is one more thing ArrayList brought with it.
 */
import java.util.ArrayList;

public class CustomerAsList extends ArrayList<Account> {

    private final String name;

    public CustomerAsList(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
