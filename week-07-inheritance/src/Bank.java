/*
 * Week 7 - Inheritance
 *
 * Unchanged from week 6. Nothing in this class knows that there are three
 * kinds of account, and nothing here had to change when they arrived.
 * transfer calls withdraw, and the account decides what that means.
 *
 * Why this class exists (week 5): a transfer involves two accounts, and
 * neither Account nor Customer can see both. The rule "money that leaves
 * one account arrives in another" belongs to the class that can see every
 * account, and that is the bank.
 */
import java.util.ArrayList;
import java.util.List;

public class Bank {

    private final String name;
    private final List<Customer> customers = new ArrayList<>();

    public Bank(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "A bank cannot have a blank name.");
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
     * The order of the steps keeps the total correct:
     *
     * 1. A zero or negative amount is a bug in the caller, so it throws.
     * 2. A missing account, or the same account twice, returns false.
     * 3. The withdrawal runs first, because it is the step that can fail.
     * 4. The deposit runs last. It cannot fail, because step 1 already
     *    rejected every amount deposit would refuse.
     *
     * At every return, nothing has moved or everything has.
     */
    public boolean transfer(String fromNumber, String toNumber,
                            double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A transfer must be positive: " + amount);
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

    // Delegation again: the bank asks each customer, who asks each account.
    // Nothing here knows an interest rate or an account type.
    public double applyMonthlyInterest() {
        double paid = 0;
        for (Customer customer : customers) {
            paid += customer.applyMonthlyInterest();
        }
        return paid;
    }

    // Everything the bank holds. A transfer moves money between accounts,
    // so it leaves this number alone, unless a current account pays a fee
    // on the way out.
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

    @Override
    public String toString() {
        return String.format("%s: %d customer(s), %.2f EUR on deposit",
                name, customers.size(), getTotalDeposits());
    }
}
