/*
 * Week 10 - Maps and sets
 *
 * One movement of money, as an object. In week 9 a transaction was a line
 * of text that BankStorage read and forgot. Now it is something the bank
 * can keep: in its history, in a queue of transfers waiting to run, and on
 * a stack of things that can be undone.
 *
 * Immutable: every field is final and there are no setters. A transaction
 * describes something that happened, and that does not change. The class
 * is final too, so no subclass can add a field that changes.
 *
 * The id says which transaction this is, so equals and hashCode use the id
 * only, the same decision as Account and Customer. That matters as soon as
 * a transaction is put in a HashSet or used as a key in a HashMap.
 */
import java.time.LocalDate;
import java.util.Objects;

public final class Transaction {

    private final String id;
    private final LocalDate date;
    private final TransactionKind kind;
    private final String from;      // null for a deposit
    private final String to;        // null for a withdrawal
    private final double amount;

    /*
     * private: the three static methods below are the only way to make a
     * transaction. Each has a name that says what it makes, and each asks
     * for exactly the accounts its kind needs, so nobody passes a null by
     * mistake.
     */
    private Transaction(String id, LocalDate date, TransactionKind kind,
                        String from, String to, double amount) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("the id is missing");
        }
        if (date == null) {
            throw new IllegalArgumentException("the date is missing");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "not a positive amount: " + amount);
        }
        this.id = id.trim();
        this.date = date;
        this.kind = kind;
        this.from = from;
        this.to = to;
        this.amount = amount;
    }

    public static Transaction deposit(String id, LocalDate date, String to,
                                      double amount) {
        return new Transaction(id, date, TransactionKind.DEPOSIT, null,
                requireNumber(to, "a deposit"), amount);
    }

    public static Transaction withdrawal(String id, LocalDate date,
                                         String from, double amount) {
        return new Transaction(id, date, TransactionKind.WITHDRAWAL,
                requireNumber(from, "a withdrawal"), null, amount);
    }

    public static Transaction transfer(String id, LocalDate date, String from,
                                       String to, double amount) {
        return new Transaction(id, date, TransactionKind.TRANSFER,
                requireNumber(from, "a transfer"),
                requireNumber(to, "a transfer"), amount);
    }

    private static String requireNumber(String number, String what) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException(
                    what + " needs an account number");
        }
        return number.trim();
    }

    /*
     * The transaction that puts the money back: a deposit becomes a
     * withdrawal, and a transfer runs the other way. It gets its own id and
     * date, because it is a new transaction, made later. Used by undo.
     */
    public Transaction reversed(String newId, LocalDate newDate) {
        return switch (kind) {
            case DEPOSIT -> withdrawal(newId, newDate, to, amount);
            case WITHDRAWAL -> deposit(newId, newDate, from, amount);
            case TRANSFER -> transfer(newId, newDate, to, from, amount);
        };
    }

    // True when money left or arrived in this account.
    public boolean involves(String accountNumber) {
        return accountNumber.equals(from) || accountNumber.equals(to);
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public TransactionKind getKind() {
        return kind;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Transaction)) {
            return false;
        }
        Transaction that = (Transaction) other;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // PAY-0003  2026-12-01  Transfer    AC-1001 -> AC-1002     327.50 EUR
    @Override
    public String toString() {
        String route = (from == null ? "" : from + " ")
                + "->" + (to == null ? "" : " " + to);
        return String.format("%-9s %s  %-11s %-19s %9.2f EUR",
                id, date, kind.getLabel(), route, amount);
    }
}
