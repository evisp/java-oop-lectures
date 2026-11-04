/*
 * Week 8 - Many classes, one call
 *
 * One change from week 7: this class now implements HasBalance too.
 *
 * So an Account, a Customer and a Bank can all go into the same list and
 * be printed by the same loop. There is no parent class any of them could
 * share, and inventing one would have been a lie. An interface asks a
 * question without claiming a family.
 *
 * It holds customers, it moves money between accounts, and it asks for
 * interest to be paid. None of that depends on what kind of account is at
 * either end, so none of it had to be touched when three new classes
 * appeared. That is what you are buying.
 *
 * Why this class exists, from week 5:
 *
 * A transfer needs two accounts. Account knows only its own balance.
 * Customer knows only its own accounts. Neither one can see both sides, so
 * neither one can own the rule that money leaving one place has to arrive
 * somewhere else.
 *
 * So the rule gets a home of its own. That is the whole argument for this
 * class. Not "a bank is a thing in the real world", but "this job had
 * nowhere to live".
 */
import java.util.ArrayList;
import java.util.List;

public class Bank implements HasBalance {

    private final String name;
    private final List<Customer> customers = new ArrayList<>();

    public Bank(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A bank cannot have a blank name.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    // Same shape as openAccount on Customer. The bank makes the customer
    // rather than accepting one, so it can never hold somebody else's.
    public Customer addCustomer(String customerName) {
        Customer customer = new Customer(customerName);
        customers.add(customer);
        return customer;
    }

    public Customer findCustomer(String customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId().equals(customerId)) {
                return customer;
            }
        }
        return null;
    }

    // The bank does not search accounts itself. It asks each customer, and
    // the customer searches its own list. Every class does the part it can
    // see, and no class reaches inside another one.
    public Account findAccount(String accountNumber) {
        for (Customer customer : customers) {
            Account account = customer.findAccount(accountNumber);
            if (account != null) {
                return account;
            }
        }
        return null;
    }

    /*
     * The method the whole week is about.
     *
     * Read the order carefully, because the order is the lesson.
     *
     * 1. A non-positive amount is a bug in the caller, so it throws. This
     *    happens before anything moves.
     * 2. An account that does not exist is an ordinary outcome, so it
     *    returns false. Still nothing has moved.
     * 3. The withdrawal is attempted first. If there is not enough money it
     *    returns false and, again, nothing has moved.
     * 4. Only now is the deposit made, and it cannot fail, because the
     *    amount was checked in step 1.
     *
     * Write it the other way round, deposit first, and a failed withdrawal
     * leaves money that was never taken from anywhere.
     */
    public boolean transfer(String fromNumber, String toNumber, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("A transfer must be positive: " + amount);
        }

        Account from = findAccount(fromNumber);
        Account to = findAccount(toNumber);

        if (from == null || to == null) {
            return false;
        }
        if (from.equals(to)) {
            return false;
        }
        if (!from.withdraw(amount)) {
            return false;
        }
        to.deposit(amount);
        return true;
    }

    // Ask every customer, who asks every account. Three classes, and each
    // one only ever touches what it can see. Nothing here knows an interest
    // rate, and nothing here knows what kind of account it is looking at.
    public double applyMonthlyInterest() {
        double paid = 0;
        for (Customer customer : customers) {
            paid += customer.applyMonthlyInterest();
        }
        return paid;
    }

    // Everything the bank is holding. A successful transfer never changes
    // this number, which is the point of transfer above.
    public double getTotalDeposits() {
        double total = 0;
        for (Customer customer : customers) {
            total += customer.getTotalBalance();
        }
        return total;
    }

    public int getCustomerCount() {
        return customers.size();
    }

    public List<Customer> getCustomers() {
        return List.copyOf(customers);
    }

    // The two methods HasBalance asks for. Same story as Customer: the
    // class already knew both answers under its own names.
    @Override
    public String getLabel() {
        return name;
    }

    @Override
    public double getBalance() {
        return getTotalDeposits();
    }

    @Override
    public String toString() {
        return String.format("%s: %d customer(s), %.2f EUR on deposit",
                name, customers.size(), getTotalDeposits());
    }
}
