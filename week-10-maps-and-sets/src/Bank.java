/*
 * Week 10 - Maps and sets
 *
 * Session 1. Maps and sets.
 *
 *   customers         a Map from id to customer. findCustomer is one get,
 *                     not a loop over every customer.
 *   accountsByNumber  a second Map, from number to account: an index.
 *                     findAccount used to ask every customer to search its
 *                     list. Now it is one get.
 *   appliedIds        a Set of the transaction ids the bank has applied.
 *                     In week 9, importing the same file twice moved every
 *                     amount twice. Now an id the set already holds is
 *                     refused.
 *
 * An index is a second copy of the accounts, and two copies can disagree.
 * So the bank is now the only place that opens and closes accounts, and it
 * changes the customer's list and the index together.
 *
 * Every movement of money is a Transaction, and apply is the one method
 * that moves money. deposit, withdraw and transfer build a transaction and
 * call it. The bank does not read the clock: whoever calls says which day.
 *
 * Session 2. Order.
 *
 *   customers         a LinkedHashMap, so customers come out in the order
 *                     they joined. A HashMap promises no order at all.
 *   totalsByType      a TreeMap, which keeps its keys sorted.
 *   scheduled         a Queue: transfers wait and run first in, first out.
 *   undoStack         a stack: undo takes back the newest transaction first.
 *
 * Bank, Customer and Account are no longer Serializable. From this week
 * the bank is saved as text only. The binary file and the snapshot stay in
 * week 9 as examples.
 */
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;

public class Bank implements HasBalance {

    private final String name;

    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, Account> accountsByNumber = new HashMap<>();

    private final List<Transaction> history = new ArrayList<>();
    private final Set<String> appliedIds = new HashSet<>();

    private final Queue<Transaction> scheduled = new ArrayDeque<>();
    private final Deque<Transaction> undoStack = new ArrayDeque<>();

    // An ordinary field, not static: each bank numbers its own
    // transactions, and the number is rebuilt from the history on load.
    private int lastTransactionNumber = 1000;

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

    // ------------------------------------------------------- customers

    public Customer addCustomer(String customerName) {
        Customer customer = new Customer(customerName);
        customers.put(customer.getCustomerId(), customer);
        return customer;
    }

    /*
     * A customer that came back from a file, with the id it already had.
     * A map holds one value per key: put with a key that is already there
     * replaces the old customer without a word. A file that names the same
     * customer twice is damaged, so this refuses instead.
     */
    public Customer restoreCustomer(String customerId, String customerName) {
        if (customers.containsKey(customerId)) {
            throw new IllegalArgumentException(
                    "customer " + customerId + " appears twice");
        }
        Customer customer = new Customer(customerId, customerName);
        customers.put(customerId, customer);
        return customer;
    }

    // get returns null when the key is not in the map.
    public Customer findCustomer(String customerId) {
        return customers.get(customerId);
    }

    // -------------------------------------------------------- accounts

    /*
     * The bank opens every account, so it can put the new account in the
     * customer's list and in the index in the same step. Customer still
     * makes the account. The bank only makes sure both copies agree.
     */
    public Account openAccount(String customerId, AccountType type,
                               double openingBalance) {
        Customer owner = requireCustomer(customerId);
        Account account = owner.openAccount(type, openingBalance);
        accountsByNumber.put(account.getAccountNumber(), account);
        return account;
    }

    // An account that came back from a file, with its number and balance.
    public Account restoreAccount(String customerId, String accountNumber,
                                  AccountType type, double balance) {
        Customer owner = requireCustomer(customerId);
        if (accountsByNumber.containsKey(accountNumber)) {
            throw new IllegalArgumentException(
                    "account " + accountNumber + " appears twice");
        }
        Account account = owner.restoreAccount(accountNumber, type, balance);
        accountsByNumber.put(accountNumber, account);
        return account;
    }

    /*
     * In week 9, Customer.closeAccount answered false for two different
     * reasons. Now closing throws, and the exception says which. The
     * account leaves the customer's list and the index together.
     */
    public void closeAccount(String accountNumber) throws BankException {
        Account account = requireAccount(accountNumber);
        if (account.getBalance() > 0) {
            throw new TransactionRefusedException(String.format(
                    "%s still holds %.2f EUR. Move the money out first.",
                    account.getLabel(), account.getBalance()));
        }
        for (Customer customer : customers.values()) {
            if (customer.removeAccount(account)) {
                break;
            }
        }
        accountsByNumber.remove(accountNumber);
    }

    // One get, whatever the number of customers. null when there is none.
    public Account findAccount(String accountNumber) {
        return accountsByNumber.get(accountNumber);
    }

    // Returns the account or throws. Never returns null.
    public Account requireAccount(String accountNumber)
            throws AccountNotFoundException {
        Account account = accountsByNumber.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        return account;
    }

    // A wrong customer id here is a bug in the caller, who should have
    // checked with findCustomer: unchecked.
    private Customer requireCustomer(String customerId) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new IllegalArgumentException(
                    "no customer " + customerId);
        }
        return customer;
    }

    // ---------------------------------------------------- moving money

    /*
     * The one method that moves money. Every deposit, withdrawal and
     * transfer comes through here, typed at the console, read from a file,
     * or run from the queue.
     *
     * The id goes into appliedIds only after the money has moved. A
     * transaction the bank refused was never applied, so the same id may
     * be tried again later.
     */
    public void apply(Transaction transaction) throws BankException {
        if (appliedIds.contains(transaction.getId())) {
            throw new DuplicateTransactionException(transaction.getId());
        }
        move(transaction);
        record(transaction);
        undoStack.push(transaction);
    }

    /*
     * The week 9 rules, unchanged. The withdrawal runs first, because it is
     * the step that can fail. When this method throws, nothing has moved.
     */
    private void move(Transaction transaction) throws BankException {
        double amount = transaction.getAmount();
        switch (transaction.getKind()) {
            case DEPOSIT -> requireAccount(transaction.getTo())
                    .deposit(amount);
            case WITHDRAWAL -> requireAccount(transaction.getFrom())
                    .withdraw(amount);
            case TRANSFER -> {
                Account from = requireAccount(transaction.getFrom());
                Account to = requireAccount(transaction.getTo());
                if (from.equals(to)) {
                    throw new TransactionRefusedException(
                            "A transfer needs two different accounts.");
                }
                from.withdraw(amount);
                to.deposit(amount);
            }
        }
    }

    private void record(Transaction transaction) {
        appliedIds.add(transaction.getId());
        history.add(transaction);
    }

    public Transaction deposit(String toNumber, double amount,
                               LocalDate date) throws BankException {
        Transaction transaction =
                Transaction.deposit(nextId(), date, toNumber, amount);
        apply(transaction);
        return transaction;
    }

    public Transaction withdraw(String fromNumber, double amount,
                                LocalDate date) throws BankException {
        Transaction transaction =
                Transaction.withdrawal(nextId(), date, fromNumber, amount);
        apply(transaction);
        return transaction;
    }

    public Transaction transfer(String fromNumber, String toNumber,
                                double amount, LocalDate date)
            throws BankException {
        Transaction transaction =
                Transaction.transfer(nextId(), date, fromNumber, toNumber,
                        amount);
        apply(transaction);
        return transaction;
    }

    private String nextId() {
        lastTransactionNumber++;
        return "TX-" + lastTransactionNumber;
    }

    /*
     * A transaction that came back from the saved file. It goes into the
     * history and the set of applied ids. It moves no money: the balances
     * in the file already include it.
     */
    public void restoreTransaction(Transaction transaction) {
        if (!appliedIds.add(transaction.getId())) {
            throw new IllegalArgumentException(
                    "transaction " + transaction.getId() + " appears twice");
        }
        history.add(transaction);
        String id = transaction.getId();
        if (id.startsWith("TX-")) {
            try {
                int number = Integer.parseInt(id.substring(3));
                lastTransactionNumber = Math.max(lastTransactionNumber,
                        number);
            } catch (NumberFormatException e) {
                // Not one of ours. Nothing to move past.
            }
        }
    }

    // ------------------------------------------- the queue: scheduled

    /*
     * A transfer to run later. Both accounts must exist now, so a typing
     * mistake is reported at once rather than at the end of the day.
     * offer adds at the back of the queue.
     */
    public Transaction schedule(String fromNumber, String toNumber,
                                double amount, LocalDate date)
            throws AccountNotFoundException {
        requireAccount(fromNumber);
        requireAccount(toNumber);
        Transaction transaction =
                Transaction.transfer(nextId(), date, fromNumber, toNumber,
                        amount);
        scheduled.offer(transaction);
        return transaction;
    }

    /*
     * Runs every waiting transfer, first in, first out: poll takes from
     * the front. The order matters. Two transfers out of one account may
     * not both fit, and the one scheduled first gets the money.
     *
     * Returns the transfers the bank refused, each with its reason. A
     * LinkedHashMap keeps them in the order they ran.
     */
    public Map<Transaction, String> runScheduled() {
        Map<Transaction, String> refused = new LinkedHashMap<>();
        while (!scheduled.isEmpty()) {
            Transaction transaction = scheduled.poll();
            try {
                apply(transaction);
            } catch (BankException e) {
                refused.put(transaction, e.getMessage());
            }
        }
        return refused;
    }

    public List<Transaction> getScheduled() {
        return List.copyOf(scheduled);
    }

    // ---------------------------------------------- the stack: undo

    /*
     * Takes back the newest transaction: peek looks at the top of the
     * stack, pop removes it. The money goes back through a new transaction
     * that obeys every rule, so an undo can be refused: the money may
     * already have been spent. Then the transaction stays on the stack.
     *
     * A fee that was paid is not given back. The reversal itself is not
     * pushed, so undo never takes back an undo.
     */
    public Transaction undoLast(LocalDate date) throws BankException {
        Transaction last = undoStack.peek();
        if (last == null) {
            throw new TransactionRefusedException(
                    "There is nothing to undo.");
        }
        Transaction reversal = last.reversed(nextId(), date);
        move(reversal);
        undoStack.pop();
        record(reversal);
        return reversal;
    }

    // --------------------------------------------------------- reports

    public List<Transaction> getHistory() {
        return List.copyOf(history);
    }

    // The transactions that touched one account, oldest first.
    public List<Transaction> historyOf(String accountNumber) {
        List<Transaction> found = new ArrayList<>();
        for (Transaction transaction : history) {
            if (transaction.involves(accountNumber)) {
                found.add(transaction);
            }
        }
        return found;
    }

    /*
     * The money held in each kind of account. getOrDefault answers 0.0 for
     * a type that has no total yet, so the first account of each type needs
     * no special case. A TreeMap keeps its keys sorted, and an enum sorts
     * in the order its constants are declared.
     */
    public Map<AccountType, Double> totalsByType() {
        Map<AccountType, Double> totals = new TreeMap<>();
        for (Account account : accountsByNumber.values()) {
            AccountType type = account.getType();
            totals.put(type, totals.getOrDefault(type, 0.0)
                    + account.getBalance());
        }
        return totals;
    }

    // Asks each customer, who asks each account. Unchanged since week 6.
    public double applyMonthlyInterest() {
        double paid = 0;
        for (Customer customer : customers.values()) {
            paid += customer.applyMonthlyInterest();
        }
        return paid;
    }

    // From HasBalance: everything the bank holds.
    @Override
    public double getBalance() {
        double total = 0;
        for (Account account : accountsByNumber.values()) {
            total += account.getBalance();
        }
        return total;
    }

    public int getCustomerCount() {
        return customers.size();
    }

    // values() is a view of the map, in the map's order. List.copyOf
    // hands out a copy, so nobody outside can add or remove customers.
    public List<Customer> getCustomers() {
        return List.copyOf(customers.values());
    }

    // In no particular order: a HashMap keeps none. The caller sorts.
    public List<Account> getAllAccounts() {
        return new ArrayList<>(accountsByNumber.values());
    }

    @Override
    public String toString() {
        return String.format("%s: %d customer(s), %.2f EUR on deposit",
                name, customers.size(), getBalance());
    }
}
