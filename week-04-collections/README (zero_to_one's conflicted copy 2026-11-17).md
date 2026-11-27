# Week 4. Collections

[Many objects](https://evisp.github.io/java-oop-course/01-objects-and-state/many-objects/) — arrays, `List`, `ArrayList`, and what a list of objects contains.

[Objects that own other objects](https://evisp.github.io/java-oop-course/01-objects-and-state/owning-objects/) — a customer with accounts, and delegation.

## What is in this folder

| File | What it is for |
|---|---|
| `Account.java` | Same as week 3, minus `ownerName`. |
| `ManyAccountsApp.java` | Arrays, lists, searching, and three traps. |
| `Customer.java` | Owns a private list and never hands it out. |
| `BankApp.java` | The customer and its accounts, running. |

Two classes have a `main`. They are separate programs, so each starts its
account numbering from `AC-1001`.

## What changed from week 3

`ownerName` has left `Account`. Once `Customer` exists, the owner's name would
live in two places, and two places holding one fact will eventually disagree.
Change the name on the customer and every account would still show the old one.

`Customer` is new, and it is the whole point of the week.

## The relationship

```mermaid
classDiagram
    class Customer {
        -int lastIdIssued$
        -String customerId
        -String name
        -List~Account~ accounts
        +Customer(String name)
        +openAccount(double) Account
        +findAccount(String) Account
        +closeAccount(String) boolean
        +withdrawFrom(String, double) boolean
        +getTotalBalance() double
        +getAccountCount() int
        +getAccounts() List~Account~
    }

    class Account {
        -int lastNumberIssued$
        -String accountNumber
        -double balance
        +Account(double openingBalance)
        +getAccountNumber() String
        +getBalance() double
        +deposit(double)
        +withdraw(double) boolean
    }

    Customer "1" *-- "many" Account : owns
```

`Customer` has no `setAccounts` and no way for anything outside to put an
account into that list. `openAccount` is the only door in.

## Ask, do not take

```mermaid
sequenceDiagram
    participant Main as BankApp
    participant C as Customer
    participant A as Account

    Main->>C: withdrawFrom("AC-1001", 200)
    C->>C: findAccount("AC-1001")
    C->>A: withdraw(200)
    A->>A: checks its own balance
    A-->>C: true
    C-->>Main: true
```

`Customer` does no arithmetic and knows nothing about balance rules. It finds
the right account and asks it. If the overdraft policy changes next year,
`withdrawFrom` does not change.

The version that feels natural and is wrong has `Customer` checking the
balance itself and calling a `setBalance` that week 3 deliberately refused to
build. Two classes would then know the withdrawal rule, which is one too many.

## What a list holds

```mermaid
flowchart LR
    V["accounts"] --> L
    L["ArrayList<br/>0 → •<br/>1 → •<br/>2 → •"]
    L --> A1["Account AC-1001"]
    L --> A2["Account AC-1002"]
    L --> A3["Account AC-1003"]
```

The accounts are not inside the list. The list holds the way to reach them,
which is why `add()` copies nothing.

## Run it

**`ManyAccountsApp`**

```text
=== An array runs out ===
  fixed.length = 3
  fixed[2]     = null
  There is nowhere to put a fourth account.

=== A list grows ===
  size()  = 3
  get(0)  = Account AC-1003: 1500.00 EUR

=== add() copies nothing ===
  before deposit, from the list: 500.0
  after  deposit, from the list: 1500.0

=== Working through them ===
  Account AC-1003: 1500.00 EUR
  Account AC-1004: 80.00 EUR
  Account AC-1005: 3200.00 EUR
  Account AC-1006: 1500.00 EUR
  after 10 into each:
  0: Account AC-1003: 1510.00 EUR
  1: Account AC-1004: 90.00 EUR
  2: Account AC-1005: 3210.00 EUR
  3: Account AC-1006: 1510.00 EUR

=== Searching ===
  looking for AC-1004
  found: Account AC-1004: 90.00 EUR
  looking for AC-9999
  found: null

=== contains() compares identity ===
  accounts.contains(ada)  : true
  accounts.contains(twin) : false

=== Removing while looping ===
  ConcurrentModificationException
  The loop was walking the list while we rearranged it.

=== Collect first, remove afterwards ===
  removed 1, 3 left

=== A list that cannot change ===
  [CHECKING, SAVINGS, DEPOSIT]
  add() on a List.of throws UnsupportedOperationException
```

The first two accounts went into the array, so the list starts at `AC-1003`.
Every `new Account` moves the shared counter, whatever holds the result.

**`BankApp`**

```text
=== A customer with accounts ===
  Customer C-1001 Ada Lovelace (2 accounts, 3000.00 EUR)
    Account AC-1001: 500.00 EUR
    Account AC-1002: 2500.00 EUR

=== The customer asks, it does not reach in ===
  Withdraw 200 from AC-1001: true
  Withdraw 900 from AC-1001: false
  Withdraw 50 from AC-9999: false
  Customer C-1001 Ada Lovelace (2 accounts, 2800.00 EUR)

=== A rule about the relationship ===
  Close AC-1002 with 2500 in it: false
  Close it again, now empty: true
  Customer C-1001 Ada Lovelace (1 accounts, 300.00 EUR)

=== The list is not handed out ===
  getAccounts().clear() throws UnsupportedOperationException
  accounts still: 1
  after a deposit through the copy: 1300.00

=== Two customers ===
  Customer C-1001 Ada Lovelace (1 accounts, 1300.00 EUR)
  Customer C-1002 Alan Turing (1 accounts, 4000.00 EUR)
  Accounts opened in total: 3
```

## The two lines that matter

`getAccounts().clear()` throws, and the count stays at 1.

`fromCopy.deposit(1000)` works, and the total changes.

Both are correct. `List.copyOf` gave you a new list, so nobody can change
which accounts the customer has. The accounts in it are the same accounts,
because a list holds arrows, so a deposit lands on the real thing.

If you can explain that pair in one sentence, you have understood both this
week and week 2.

## Try this

**Three withdrawals in `BankApp`** return `true`, `false` and `false`, and the
last two are false for completely different reasons: one had no money, the
other did not exist. Whoever called it cannot tell them apart. Decide whether
that matters, and what you would return instead. You now have four weeks of
tools and none of them is quite right, which is the honest state of things
until week 9.

**Make `Customer.getAccounts()` return `accounts` directly**, then run
`BankApp` again. The `clear()` succeeds, the count drops to 0, and the class
has undone its own guarantees in one line. Put it back.

## Module 1 is done

Four weeks, one class that grew from ten lines to a small system.

Module 2 starts with a problem this design cannot solve. Ada wants to move
money to Alan's account, and neither `Customer` nor `Account` has anywhere
sensible to put that.