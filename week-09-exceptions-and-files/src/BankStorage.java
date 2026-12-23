/*
 * Week 9, session 2 - Files
 *
 * Saving and loading is a job of its own, so it gets a class of its own
 * (the single responsibility principle, week 6). Bank, Customer and
 * Account know nothing about files.
 *
 * The bank is saved three ways, to compare them:
 *
 *   bank.csv  text. One line per bank, customer and account, readable in
 *             any editor. Every value is turned into characters and back.
 *   bank.dat  binary, with DataOutputStream. Each value is written as its
 *             bytes: a double is always 8 bytes. Smaller and faster, and
 *             unreadable to a person. You choose the order, and you must
 *             read it back in exactly that order.
 *   bank.ser  a snapshot, with ObjectOutputStream. Java writes the whole
 *             object graph for you, as long as every class in it
 *             implements Serializable. The shortest code, and the file
 *             only works with these exact classes.
 *
 * Every method that touches a file can fail for reasons outside the
 * program: a missing file, a full disk, no permission. Java reports these
 * with IOException, a checked exception, so every method here declares it.
 *
 * Every stream is opened in a try-with-resources statement. Java closes it
 * when the block ends, normally or with an exception.
 */
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class BankStorage {

    private final Path folder;
    private final Path textFile;
    private final Path binaryFile;
    private final Path snapshotFile;

    public BankStorage(Path folder) {
        this.folder = folder;
        this.textFile = folder.resolve("bank.csv");
        this.binaryFile = folder.resolve("bank.dat");
        this.snapshotFile = folder.resolve("bank.ser");
    }

    public Path getTextFile() {
        return textFile;
    }

    public Path getBinaryFile() {
        return binaryFile;
    }

    public Path getSnapshotFile() {
        return snapshotFile;
    }

    // ------------------------------------------------------------- text

    /*
     * One file, three kinds of line. The first field says which:
     *
     *   BANK,Bank of Tirana
     *   CUSTOMER,C-1001,Ada Lovelace
     *   ACCOUNT,C-1001,AC-1001,CHECKING,500.00
     *
     * Locale.ROOT writes 500.00 with a point everywhere. On a computer set
     * to Albanian, plain String.format would write 500,00, and the comma
     * would split the amount into two fields.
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
        }
    }

    /*
     * Reads the file line by line. A line that cannot be read is not a
     * refusal by the bank: the file itself is damaged. That is reported as
     * an IOException that names the file and the line, and carries the
     * original exception as its cause.
     */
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
                Customer owner = bank.findCustomer(fields[1]);
                if (owner == null) {
                    throw new IllegalArgumentException(
                            "no customer " + fields[1]);
                }
                owner.restoreAccount(fields[2],
                        AccountType.valueOf(fields[3]), toNumber(fields[4]));
                return bank;
            }
            default -> throw new IllegalArgumentException(
                    "unknown kind of line: " + fields[0]);
        }
    }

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

    // ----------------------------------------------------------- binary

    /*
     * The same data as bytes. Before each list, its size, so the reader
     * knows how many to expect. loadBinary reads exactly these calls, in
     * exactly this order.
     */
    public void saveBinary(Bank bank) throws IOException {
        Files.createDirectories(folder);
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(binaryFile)))) {
            out.writeUTF(bank.getName());
            List<Customer> customers = bank.getCustomers();
            out.writeInt(customers.size());
            for (Customer customer : customers) {
                out.writeUTF(customer.getCustomerId());
                out.writeUTF(customer.getName());
                List<Account> accounts = customer.getAccounts();
                out.writeInt(accounts.size());
                for (Account account : accounts) {
                    out.writeUTF(account.getAccountNumber());
                    out.writeUTF(account.getType().name());
                    out.writeDouble(account.getBalance());
                }
            }
        }
    }

    public Bank loadBinary() throws IOException {
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(binaryFile)))) {
            Bank bank = new Bank(in.readUTF());
            int customerCount = in.readInt();
            for (int c = 0; c < customerCount; c++) {
                Customer customer = bank.restoreCustomer(
                        in.readUTF(), in.readUTF());
                int accountCount = in.readInt();
                for (int a = 0; a < accountCount; a++) {
                    String number = in.readUTF();
                    AccountType type = AccountType.valueOf(in.readUTF());
                    customer.restoreAccount(number, type, in.readDouble());
                }
            }
            moveCountersPast(bank);
            return bank;
        } catch (IllegalArgumentException e) {
            throw new IOException(binaryFile + " is damaged: "
                    + e.getMessage(), e);
        }
    }

    // --------------------------------------------------------- snapshot

    public void saveSnapshot(Bank bank) throws IOException {
        Files.createDirectories(folder);
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(
                        Files.newOutputStream(snapshotFile)))) {
            out.writeObject(bank);
        }
    }

    // readObject builds the objects without calling their constructors.
    public Bank loadSnapshot() throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(
                        Files.newInputStream(snapshotFile)))) {
            Bank bank = (Bank) in.readObject();
            moveCountersPast(bank);
            return bank;
        } catch (ClassNotFoundException e) {
            throw new IOException(snapshotFile
                    + " holds a class this program does not have.", e);
        }
    }

    // ----------------------------------------------- transactions import

    /*
     * Reads a file of transactions and applies each one to the bank:
     *
     *   date,type,from,to,amount
     *   2026-12-01,DEPOSIT,,AC-1001,250.00
     *   2026-12-01,TRANSFER,AC-1003,AC-1001,120.00
     *   2026-12-02,WITHDRAWAL,AC-1002,,50.00
     *
     * One bad line must not stop the other three hundred. Each line gets
     * its own try. A BankException means the bank refused a real
     * transaction. An IllegalArgumentException means the line itself is
     * broken. Both are written in the report, and the loop goes on.
     *
     * An IOException, such as a missing file, is not caught here: nothing
     * in this method can fix it, so it goes to the caller.
     */
    public ImportReport importTransactions(Bank bank, Path file)
            throws IOException {
        ImportReport report = new ImportReport();
        try (BufferedReader in = Files.newBufferedReader(file)) {
            String line = in.readLine();       // the header
            int lineNumber = 1;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    apply(bank, line);
                    report.recordApplied();
                } catch (BankException e) {
                    report.recordRefused(lineNumber, e.getMessage());
                } catch (IllegalArgumentException e) {
                    report.recordBroken(lineNumber, e.getMessage());
                }
            }
        }
        return report;
    }

    // The date is kept in the file for people. The bank does not use it.
    private static void apply(Bank bank, String line) throws BankException {
        String[] fields = line.split(",", -1);
        requireFields(fields, 5);
        double amount = toAmount(fields[4]);
        switch (fields[1]) {
            case "DEPOSIT" -> bank.deposit(fields[3], amount);
            case "WITHDRAWAL" -> bank.withdraw(fields[2], amount);
            case "TRANSFER" -> bank.transfer(fields[2], fields[3], amount);
            default -> throw new IllegalArgumentException(
                    "unknown transaction type: " + fields[1]);
        }
    }

    // ---------------------------------------------------------- helpers

    /*
     * The id counters are static fields, so no file holds them. After a
     * whole bank has loaded, and only then, they move past every id in it,
     * so the next customer or account gets an id nobody has. A file that
     * fails halfway leaves the counters as they were.
     */
    private static void moveCountersPast(Bank bank) {
        for (Customer customer : bank.getCustomers()) {
            Customer.noteIdInUse(customer.getCustomerId());
            for (Account account : customer.getAccounts()) {
                Account.noteNumberInUse(account.getAccountNumber());
            }
        }
    }

    private static String money(double amount) {
        return String.format(Locale.ROOT, "%.2f", amount);
    }

    /*
     * Double.parseDouble throws NumberFormatException for "abc". That is a
     * subclass of IllegalArgumentException, so it could pass straight
     * through. Catching it here gives a message a person can read.
     */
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
