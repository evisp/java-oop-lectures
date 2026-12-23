/*
 * Week 9 - Exceptions and files
 *
 * Session 1. In week 8, transfer returned false for five different
 * reasons, and the console had to look the accounts up again to find out
 * which. Now transfer returns nothing when it works and throws when it
 * does not, and the exception says why:
 *
 *   AccountNotFoundException     a number that belongs to no account
 *   TransactionRefusedException  the same account twice, or a rule
 *   InsufficientFundsException   not enough money, fee included
 *
 * requireAccount turns "not found" into an exception in one place, and
 * deposit and withdraw are new, for the transactions file in session 2.
 *
 * Session 2. restoreCustomer rebuilds a customer from a file. Bank
 * implements Serializable, so the whole bank can be written as objects.
 */
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Bank implements HasBalance, Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    // The object is an ArrayList, which can be saved. The declared type,
    // List, does not promise that, so the compiler warns. We know which
    // list we created, so the warning is silenced for this field only.
    @SuppressWarnings("serial")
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

    // From HasBalance.
    @Override
    public String getLabel() {
        return name;
    }

    // Same shape as openAccount on Customer. The bank makes the customer
    // rather than accepting one, so it can never hold somebody else's.
    public Customer addCustomer(String customerName) {
        Customer customer = new Customer(customerName);
        customers.add(customer);
        return customer;
    }

    // A customer that came back from a file, with the id it already had.
    public Customer restoreCustomer(String customerId, String customerName) {
        Customer customer = new Customer(customerId, customerName);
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
     * findAccount answers null when there is no such account, and every
     * caller has to remember to check. requireAccount never returns null:
     * it returns the account or throws. Code that needs an account calls
     * this one, and cannot forget the check.
     */
    public Account requireAccount(String accountNumber)
            throws AccountNotFoundException {
        Account account = findAccount(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        return account;
    }

    /*
     * The order of the steps keeps the total correct:
     *
     * 1. A zero or negative amount is a bug in the caller: unchecked.
     * 2. Both accounts must exist, and be two different accounts.
     * 3. The withdrawal runs first, because it is the step that can fail.
     *    If it throws, the exception leaves this method at once, and the
     *    deposit below never runs.
     * 4. The deposit runs last. It cannot fail, because step 1 already
     *    rejected every amount deposit would refuse.
     *
     * When this method returns, everything has moved. When it throws,
     * nothing has.
     */
    public void transfer(String fromNumber, String toNumber, double amount)
            throws AccountNotFoundException, InsufficientFundsException,
                   TransactionRefusedException {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "A transfer must be positive: " + amount);
        }

        Account from = requireAccount(fromNumber);
        Account to = requireAccount(toNumber);

        if (from.equals(to)) {
            throw new TransactionRefusedException(
                    "A transfer needs two different accounts.");
        }
        from.withdraw(amount);
        to.deposit(amount);
    }

    public void deposit(String accountNumber, double amount)
            throws AccountNotFoundException {
        requireAccount(accountNumber).deposit(amount);
    }

    public void withdraw(String accountNumber, double amount)
            throws AccountNotFoundException, InsufficientFundsException,
                   TransactionRefusedException {
        requireAccount(accountNumber).withdraw(amount);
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

    // From HasBalance: everything the bank holds. A transfer leaves this
    // number alone, unless a current account pays a fee on the way out.
    @Override
    public double getBalance() {
        double total = 0;
        for (Customer customer : customers) {
            total += customer.getBalance();
        }
        return total;
    }

    public int getCustomerCount() {
        return customers.size();
    }

    public List<Customer> getCustomers() {
        return List.copyOf(customers);
    }

    // Every account of every customer, in a new list the caller may sort.
    // Each customer hands over its own accounts; the bank only collects.
    public List<Account> getAllAccounts() {
        List<Account> all = new ArrayList<>();
        for (Customer customer : customers) {
            all.addAll(customer.getAccounts());
        }
        return all;
    }

    @Override
    public String toString() {
        return String.format("%s: %d customer(s), %.2f EUR on deposit",
                name, customers.size(), getBalance());
    }
}
