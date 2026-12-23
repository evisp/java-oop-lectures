/*
 * Week 10 - Maps and sets
 *
 * Saving and loading is still a job of its own. In week 9 the bank was
 * saved three ways, to compare them. From this week it is saved as text
 * only, in bank.csv. The binary file and the snapshot stay in week 9.
 *
 * What is new:
 *
 *   TX lines      bank.csv also holds the history. Loading it rebuilds
 *                 the bank's set of applied ids, so a file imported before
 *                 the restart is still recognised after it.
 *   ids           every line of a transactions file starts with an id.
 *                 The bank refuses an id it has already applied, and the
 *                 import counts that line as skipped.
 *   one parser    a transaction looks the same in bank.csv and in a
 *                 transactions file, so one method reads both.
 *   a reader      importTransactions also accepts a BufferedReader, not
 *                 only a file. Anything that gives lines can be imported.
 *
 * Every method that touches a file declares IOException, and every file
 * is opened in a try-with-resources statement, as in week 9.
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class BankStorage {

    private final Path folder;
    private final Path textFile;

    public BankStorage(Path folder) {
        this.folder = folder;
        this.textFile = folder.resolve("bank.csv");
    }

    public Path getTextFile() {
        return textFile;
    }

    // ------------------------------------------------------------- save

    /*
     * One file, four kinds of line. The first field says which:
     *
     *   BANK,Bank of Tirana
     *   CUSTOMER,C-1001,Ada Lovelace
     *   ACCOUNT,C-1001,AC-1001,CHECKING,500.00
     *   TX,PAY-0003,2026-12-01,TRANSFER,AC-1001,AC-1002,327.50
     *
     * The accounts come after their customer, and the transactions come
     * last, so loading never meets a line that points at something it has
     * not read yet.
     */
    public void saveText(Bank bank) throws IOException {
        Files.createDirectories(folder);
        try (BufferedWriter out = Files.newBufferedWriter(textFile)) {
            out.write("BANK," + bank.getName());
            out.newLine();
            for (Customer customer : bank.getCustomers()) {
                out.write("CUSTOMER," + customer.getCustomerId() + ","
                        + customer.getName());
                out.newLine();
                for (Account account : customer.getAccounts()) {
                    out.write(String.join(",", "ACCOUNT",
                            customer.getCustomerId(),
                            account.getAccountNumber(),
                            account.getType().name(),
                            money(account.getBalance())));
                    out.newLine();
                }
            }
            for (Transaction transaction : bank.getHistory()) {
                out.write("TX," + toLine(transaction));
                out.newLine();
            }
        }
    }

    // id,date,kind,from,to,amount. A missing account is an empty field.
    private static String toLine(Transaction transaction) {
        return String.join(",",
                transaction.getId(),
                transaction.getDate().toString(),
                transaction.getKind().name(),
                transaction.getFrom() == null ? "" : transaction.getFrom(),
                transaction.getTo() == null ? "" : transaction.getTo(),
                money(transaction.getAmount()));
    }

    // ------------------------------------------------------------- load

    public Bank loadText() throws IOException {
        Bank bank = null;
        try (BufferedReader in = Files.newBufferedReader(textFile)) {
            String line;
            int lineNumber = 0;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    bank = readLine(bank, line);
                } catch (IllegalArgumentException e) {
                    throw new IOException(textFile + ", line " + lineNumber
                            + ": " + e.getMessage(), e);
                }
            }
        }
        if (bank == null) {
            throw new IOException(textFile + " has no BANK line.");
        }
        moveCountersPast(bank);
        return bank;
    }

    private Bank readLine(Bank bank, String line) {
        String[] fields = line.split(",", -1);
        switch (fields[0]) {
            case "BANK" -> {
                requireFields(fields, 2);
                return new Bank(fields[1]);
            }
            case "CUSTOMER" -> {
                requireFields(fields, 3);
                requireBank(bank);
                bank.restoreCustomer(fields[1], fields[2]);
                return bank;
            }
            case "ACCOUNT" -> {
                requireFields(fields, 5);
                requireBank(bank);
                bank.restoreAccount(fields[1], fields[2],
                        AccountType.valueOf(fields[3]), toNumber(fields[4]));
                return bank;
            }
            case "TX" -> {
                requireBank(bank);
                // Everything after "TX," is a transaction line.
                bank.restoreTransaction(toTransaction(line.substring(3)));
                return bank;
            }
            default -> throw new IllegalArgumentException(
                    "unknown kind of line: " + fields[0]);
        }
    }

    // ----------------------------------------------- transactions import

    /*
     * Reads a file of transactions and applies each one to the bank:
     *
     *   id,date,type,from,to,amount
     *   PAY-0001,2026-12-01,DEPOSIT,,AC-1004,282.00
     *   PAY-0003,2026-12-01,TRANSFER,AC-1001,AC-1002,327.50
     */
    public ImportReport importTransactions(Bank bank, Path file)
            throws IOException {
        try (BufferedReader in = Files.newBufferedReader(file)) {
            return importTransactions(bank, in);
        }
    }

    /*
     * The same import from any BufferedReader: a file, or text that is
     * already in memory. The caller opened the reader, so the caller
     * closes it.
     *
     * One try per line, as in week 9. The catch blocks go from the most
     * specific to the most general: DuplicateTransactionException is a
     * BankException, so it must come before it.
     */
    public ImportReport importTransactions(Bank bank, BufferedReader in)
            throws IOException {
        ImportReport report = new ImportReport();
        String line = in.readLine();           // the header
        int lineNumber = 1;
        while ((line = in.readLine()) != null) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }
            try {
                bank.apply(toTransaction(line));
                report.recordApplied();
            } catch (DuplicateTransactionException e) {
                report.recordSkipped();
            } catch (BankException e) {
                report.recordRefused(lineNumber, e);
            } catch (IllegalArgumentException e) {
                report.recordBroken(lineNumber, e.getMessage());
            }
        }
        return report;
    }

    /*
     * One transaction line, in bank.csv or in a transactions file. Anything
     * wrong with the line itself is an IllegalArgumentException: the file
     * is broken, and the bank has not been asked yet.
     */
    private static Transaction toTransaction(String line) {
        String[] fields = line.split(",", -1);
        requireFields(fields, 6);
        String id = fields[0];
        LocalDate date = toDate(fields[1]);
        String from = fields[3];
        String to = fields[4];
        double amount = toAmount(fields[5]);
        return switch (fields[2]) {
            case "DEPOSIT" -> Transaction.deposit(id, date, to, amount);
            case "WITHDRAWAL" -> Transaction.withdrawal(id, date, from, amount);
            case "TRANSFER" -> Transaction.transfer(id, date, from, to, amount);
            default -> throw new IllegalArgumentException(
                    "unknown transaction type: " + fields[2]);
        };
    }

    // ---------------------------------------------------------- helpers

    private static void requireFields(String[] fields, int count) {
        if (fields.length != count) {
            throw new IllegalArgumentException("expected " + count
                    + " fields, found " + fields.length);
        }
    }

    private static void requireBank(Bank bank) {
        if (bank == null) {
            throw new IllegalArgumentException(
                    "the BANK line must come first");
        }
    }

    /*
     * The id counters are static fields, so no file holds them. After a
     * whole bank has loaded, and only then, they move past every id in it.
     */
    private static void moveCountersPast(Bank bank) {
        for (Customer customer : bank.getCustomers()) {
            Customer.noteIdInUse(customer.getCustomerId());
            for (Account account : customer.getAccounts()) {
                Account.noteNumberInUse(account.getAccountNumber());
            }
        }
    }

    // Locale.ROOT writes 500.00 with a point on every computer.
    private static String money(double amount) {
        return String.format(Locale.ROOT, "%.2f", amount);
    }

    /*
     * LocalDate.parse reads 2026-12-01. For anything else it throws
     * DateTimeParseException, which is not an IllegalArgumentException,
     * so it is turned into one here, with a message a person can read.
     */
    private static LocalDate toDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("not a date: " + text, e);
        }
    }

    private static double toNumber(String text) {
        if (text.isBlank()) {
            throw new IllegalArgumentException("the amount is missing");
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("not a number: " + text, e);
        }
    }

    // A balance may be zero. An amount that moves money may not.
    private static double toAmount(String text) {
        double amount = toNumber(text);
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "not a positive amount: " + text);
        }
        return amount;
    }
}
