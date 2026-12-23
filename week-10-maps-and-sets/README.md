# Week 10. Maps and sets

The second week of Module 3. The pages linked below go live when the course
reaches this week.

[Maps and Sets](https://evisp.github.io/java-oop-course/03-robust-and-modern-java/maps-and-sets/)

[Ordered Collections](https://evisp.github.io/java-oop-course/03-robust-and-modern-java/ordered-collections/)

## Running it

Same as week 9: run the program from this week's folder, so that `data/`
is found.

**Eclipse.** Create a Java project whose location is this folder
(`week-10-maps-and-sets`), with `src` as the source folder.

**Command line.**

```
cd week-10-maps-and-sets
javac -d out src/*.java
java -cp out ConsoleApp
```

The menu now has four groups. Each one opens its own short menu:

```
Bank of Tirana
  1  Customers and accounts
  2  Money
  3  Reports
  4  Files
  0  Quit
```

The first run starts with the three sample customers. *Files > Save*
writes `data/bank.csv`, and from then on the bank is loaded at start.
Delete `data/bank.csv` to start again from the samples.

| File | What changed |
|---|---|
| `Transaction`, `TransactionKind` | **New.** One movement of money, as an immutable object |
| `DuplicateTransactionException` | **New.** A transaction id the bank has already applied |
| `Bank` | Customers and accounts in maps. Applied ids in a set. History, a queue of scheduled transfers, and a stack for undo. Opens and closes accounts |
| `Customer` | Opening and closing go through the bank. `closeAccount` and `withdrawFrom` are gone |
| `Account` and subclasses | No longer `Serializable` |
| `ImportReport` | Counts skipped lines, and refusals by reason |
| `BankStorage` | Text only. Saves the history. Reads transaction ids. Imports from any `BufferedReader` |
| `BankConsole` | Grouped menus, six new options |
| `ConsoleApp` | Opens the sample accounts through the bank |
| `data/transactions.csv` | An id on every line, and three payments sent twice |

## Session 1. Maps and sets

In week 9, `findAccount` asked every customer to search every account.
Now the bank keeps an **index**, a map from number to account:

```java
private final Map<String, Customer> customers = new LinkedHashMap<>();
private final Map<String, Account> accountsByNumber = new HashMap<>();
```

```java
// One get, whatever the number of customers. null when there is none.
public Account findAccount(String accountNumber) {
    return accountsByNumber.get(accountNumber);
}
```

An index is a second copy of the accounts, and two copies can disagree.
So the bank is now the only place that opens and closes accounts, and it
updates the customer's list and the index in the same step:

```java
public Account openAccount(String customerId, AccountType type,
                           double openingBalance) {
    Customer owner = requireCustomer(customerId);
    Account account = owner.openAccount(type, openingBalance);
    accountsByNumber.put(account.getAccountNumber(), account);
    return account;
}
```

A customer's accounts stay in a `List`. A customer has one to four of
them, and nobody searches that list any more. Not every list should
become a map.

**Importing twice.** In week 9, importing `transactions.csv` twice moved
every amount twice. Now every line has an id, every movement of money is
a `Transaction`, and the bank keeps the ids it has applied in a **set**:

```java
public void apply(Transaction transaction) throws BankException {
    if (appliedIds.contains(transaction.getId())) {
        throw new DuplicateTransactionException(transaction.getId());
    }
    move(transaction);
    record(transaction);
    undoStack.push(transaction);
}
```

The file also has three payments that the sender delivered twice, with
the same id. The first import skips the copies:

```
280 applied, 3 skipped, 14 refused, 5 broken
  AccountNotFoundException         2
  InsufficientFundsException       8
  TransactionRefusedException      4
```

The second import skips everything the first one applied:

```
5 applied, 283 skipped, 9 refused, 5 broken
```

Why 5 applied? The set holds the ids that were **applied**. A refused
transaction was never applied, so it is tried again, and by now five of
them fit.

The counts by reason come from a `TreeMap` in `ImportReport`, filled with
the counting pattern:

```java
String kind = reason.getClass().getSimpleName();
refusalsByReason.put(kind, refusalsByReason.getOrDefault(kind, 0) + 1);
```

## Session 2. Order

| Collection | Order you get back | In the bank |
|---|---|---|
| `HashMap` | none promised | `accountsByNumber` |
| `LinkedHashMap` | the order of `put` | `customers`, the refused scheduled transfers |
| `TreeMap` | keys sorted | `totalsByType`, refusals by reason |
| `ArrayDeque` as a queue | first in, first out | scheduled transfers |
| `ArrayDeque` as a stack | last in, first out | undo |

*Reports > Totals by account type* comes out in the order the types are
declared, because a `TreeMap` sorts its keys:

```
Current account      632.50 EUR
Savings account     4874.50 EUR
Term deposit       16871.50 EUR
```

**A queue.** *Money > Schedule a transfer* puts a transfer at the back of
a queue, and *Run scheduled transfers* takes them from the front. The
order decides who gets the money:

```
Running, first in, first out:
  TX-1003   2026-12-23  Transfer    AC-1001 -> AC-1003     600.00 EUR
  TX-1004   2026-12-23  Transfer    AC-1001 -> AC-1005     100.00 EUR
1 ran, 1 refused.
  TX-1004: Current account AC-1001 holds 29.50 EUR, and this needs 100.00 EUR.
```

**A stack.** *Money > Undo the last transaction* takes back the newest
transaction first. The money goes back through a new transaction that
obeys every rule, so an undo can be refused. Undoing a deposit into a
term deposit:

```
Term deposit AC-1004 refused: a term deposit is locked until the end of its term.
```

The stack and the queue are not saved. After a restart there is nothing
to undo and nothing scheduled.

**Saving.** From this week the bank is saved as text only. `bank.csv`
has one more kind of line, the history, so the applied ids survive a
restart:

```
TX,PAY-0003,2026-12-01,TRANSFER,AC-1001,AC-1002,327.50
```

The binary file and the snapshot stay in week 9, as examples.

## Things to try

1. In `BankStorage.importTransactions`, move the
   `catch (DuplicateTransactionException e)` block below
   `catch (BankException e)`. Read the compiler's answer.
2. In `Bank.totalsByType`, replace `new TreeMap<>()` with
   `new HashMap<>()`. Run the report a few times. What does a `HashMap`
   promise about order?
3. Schedule the same two transfers in the other order and run them.
   Which one is refused now?
4. Import `transactions.csv` twice. Should a payment the bank refused be
   tried again on the second import? Argue both sides.
5. In `Bank.restoreCustomer`, delete the `containsKey` check, and copy a
   `CUSTOMER` line in `bank.csv` so it appears twice. Load the bank. What
   does `put` do with a key that is already there?
