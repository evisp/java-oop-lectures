# Week 9. Exceptions and files

The first week of Module 3. The pages linked below go live when the course
reaches this week.

[Exceptions](https://evisp.github.io/java-oop-course/03-robust-and-modern-java/exceptions/)

[Files](https://evisp.github.io/java-oop-course/03-robust-and-modern-java/files/)

## Running it

The program reads and writes files in the `data` folder, next to `src`.
Java finds that folder through the **working directory**, so run the
program from this week's folder.

**Eclipse.** Create a Java project whose location is this folder
(`week-09-exceptions-and-files`), with `src` as the source folder. Eclipse
uses the project folder as the working directory, so `data/` is found.
If your project is the whole repository instead, set it by hand:
*Run Configurations > Arguments > Working directory > Other*, and choose
this week's folder.

**Command line.**

```
cd week-09-exceptions-and-files
javac -d out src/*.java
java -cp out ConsoleApp
```

The first run says `No saved bank yet` and starts with three sample
customers. Option 8 saves the bank, and from then on it is loaded at
start. Delete `data/bank.csv` to start again from the samples.

| File | What changed |
|---|---|
| `BankException` and three subclasses | **New.** The bank's refusals, as checked exceptions |
| `Account` | `withdraw` returns nothing and throws. New hook `refusalReason`. `Serializable` |
| `SavingsAccount`, `TermDepositAccount` | Each gives its own `refusalReason` |
| `Bank` | `transfer` throws. New `requireAccount`, `deposit`, `withdraw`, `restoreCustomer` |
| `Customer` | Rebuilt from a file with its own id. `withdrawFrom` throws |
| `BankStorage` | **New.** Saves and loads the bank three ways, imports transactions |
| `ImportReport` | **New.** What an import applied, refused, or could not read |
| `BankConsole` | `try`/`catch` in `transfer`. Options 8 *Save* and 9 *Import transactions* |
| `ConsoleApp` | Loads the saved bank at start, or starts with the samples |
| `data/transactions.csv` | **New.** 299 transactions from December, a few of them broken on purpose |

## Session 1. Exceptions

In week 8, `transfer` returned `false` for five different reasons: an
account that does not exist (either one), the same account twice, not
enough money, or a rule that says no. The console had to look the
accounts up again to guess which.

Now a method that fails **throws an exception that says why**, and a
method that returns has done its job:

```
BankException                   checked: extends Exception
├── AccountNotFoundException    keeps the account number
├── InsufficientFundsException  keeps what was needed and what there was
└── TransactionRefusedException a rule said no, and the message says which
```

| | Checked | Unchecked |
|---|---|---|
| Extends | `Exception` | `RuntimeException` |
| The compiler makes the caller | catch it or declare it | nothing |
| In the bank | refusals a bank expects | bugs: `IllegalArgumentException` for a negative amount |

`withdraw` keeps the week 8 steps, written once and `final`, and now
throws where it used to return `false`:

```java
public final void withdraw(double amount)
        throws InsufficientFundsException, TransactionRefusedException {
    ...
    if (total > balance) {
        throw new InsufficientFundsException(getLabel(), total, balance);
    }
    if (!allowsWithdrawal(total)) {
        throw new TransactionRefusedException(
                getLabel() + " refused: " + refusalReason() + ".");
    }
    balance -= total;
    recordWithdrawal();
}
```

The console asks, and reports what the bank says. The most specific catch
comes first:

```java
try {
    bank.transfer(from, to, amount);
    System.out.printf("Sent %.2f EUR.%n", amount);
} catch (InsufficientFundsException e) {
    System.out.println(e.getMessage());
    System.out.printf("It is %.2f EUR short.%n", e.getShortfall());
} catch (BankException e) {
    System.out.println(e.getMessage());
}
```

Five transfers, five reasons:

```
Current account AC-1001 holds 500.00 EUR, and this needs 600.00 EUR.
It is 100.00 EUR short.
Savings account AC-1002 refused: a savings account must keep 100.00 EUR.
Term deposit AC-1004 refused: a term deposit is locked until the end of its term.
A transfer needs two different accounts.
There is no account AC-1099.
```

In week 7 a term deposit threw from `withdraw` and crashed the program.
Throwing was not the mistake. Throwing something the method never
declared was: no caller was ready for it.

## Session 2. Files

Saving is a job of its own, so it has a class of its own: `BankStorage`.
Option 8 saves the bank three ways and reads each file back:

```
Saved the bank three ways:
  data/bank.csv    307 bytes   read back: 3 customers, 11200.00 EUR
  data/bank.dat    234 bytes   read back: 3 customers, 11200.00 EUR
  data/bank.ser    790 bytes   read back: 3 customers, 11200.00 EUR
```

On Windows the paths print as `data\bank.csv`, and the CSV file is a few
bytes bigger, because each line ends with two characters instead of one.

| File | Written with | You get | You pay |
|---|---|---|---|
| `bank.csv` | `BufferedWriter`, one line per record | A file any person or program can read and fix | Every number turned into text and back |
| `bank.dat` | `DataOutputStream`, one value at a time | A small file. A `double` is always 8 bytes | Unreadable to people. Read in exactly the order you wrote |
| `bank.ser` | `ObjectOutputStream`, the whole bank at once | The shortest code | Every class must be `Serializable`, and the file breaks when the classes change |

The CSV file has three kinds of line. The first field says which:

```
BANK,Bank of Tirana
CUSTOMER,C-1001,Ada Lovelace
ACCOUNT,C-1001,AC-1001,CHECKING,400.00
```

Every stream is opened with **try-with-resources**, which closes it when
the block ends, whether it ends normally or with an exception:

```java
try (BufferedWriter out = Files.newBufferedWriter(textFile)) {
    out.write("BANK," + bank.getName());
    ...
}
```

Things that can go wrong with a file are outside the program, so Java
reports them with `IOException`, a checked exception. A damaged line in
`bank.csv` becomes an `IOException` that names the file and the line:

```
Could not read the saved bank: data/bank.csv, line 6: not a number: 26OO.00
```

The id counters are `static`, so no file holds them. After a whole bank
has loaded, and only then, `BankStorage` moves them past every id in it.

**Real data.** Option 9 applies `data/transactions.csv`, 299 rows from
December. Each line gets its own `try`, so one bad line does not stop the
rest. A refusal and a broken line are kept apart: one is a real
transaction the bank said no to, the other is bad data.

```
280 applied, 14 refused, 5 broken
Refused:
  line 3: Savings account AC-1005 refused: a savings account must keep 100.00 EUR.
  line 28: Term deposit AC-1004 refused: a term deposit is locked until the end of its term.
  line 34: Current account AC-1001 holds 47.00 EUR, and this needs 373.00 EUR.
  ...
Broken:
  line 100: not a number: 12O.00
  line 157: unknown transaction type: REFUND
  line 209: expected 5 fields, found 4
  line 266: not a positive amount: -20.00
  line 292: the amount is missing
```

These are the numbers when the import starts from the three sample
customers. Running it twice applies every transaction twice, as a bank
would.

## Things to try

1. In `ConsoleApp`, swap the two `catch` blocks. Read the compiler's
   answer, and explain it with the word *subclass*:

   ```
   error: exception NoSuchFileException has already been caught
   ```

2. In `BankConsole.transfer`, delete the `catch (BankException e)` block:

   ```
   error: unreported exception AccountNotFoundException; must be caught
          or declared to be thrown
   ```

3. In `BankStorage.loadBinary`, read the type before the number. Save, and
   see what reading the bytes in the wrong order gives you.
4. Remove `Serializable` from `Customer` and save. Which of the three files
   still works, and why?
5. Write a `CustomerNotFoundException` and use it when the console asks for
   a customer id that does not exist.
