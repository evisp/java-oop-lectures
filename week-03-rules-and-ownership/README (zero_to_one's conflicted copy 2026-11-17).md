# Week 3. Rules and ownership

[Objects that refuse](https://evisp.github.io/java-oop-course/01-objects-and-state/objects-that-refuse/) — the constructor becomes a gate. Bad data in, no object out.

[What belongs to whom](https://evisp.github.io/java-oop-course/01-objects-and-state/what-belongs-to-whom/) — `final` for what never changes, `static` for what belongs to the class.

## What is in this folder

| File | What it is for |
|---|---|
| `Account.java` | The same class as week 2, now impossible to break. |
| `BankApp.java` | Shows the gate holding, and the two kinds of no. |

## What changed from week 2

| | Week 2 | Week 3 |
|---|---|---|
| Constructor | takes the account number | issues its own |
| `accountNumber` | a normal field | `final`, assigned once |
| Bad data | accepted silently | throws, no object created |
| `deposit` | returns `boolean` | returns `void`, throws on a bad amount |
| `withdraw` | `false` for everything | throws for a bug, `false` for no money |
| `ownerName` | no setter | `setOwnerName`, validated |
| Counting | not possible | `Account.getAccountsOpened()` |

The constructor signature changed, so anything that called it had to change
too. That is normal. The design got better as the requirements got clearer,
and that is exactly what Sprint 2 will ask you to do to your own code.

## The class now

```mermaid
classDiagram
    class Account {
        -int lastNumberIssued$
        -String accountNumber
        -String ownerName
        -double balance
        +Account(String ownerName, double openingBalance)
        +getAccountNumber() String
        +getOwnerName() String
        +setOwnerName(String)
        +getBalance() double
        +deposit(double)
        +withdraw(double) boolean
        +getAccountsOpened()$ int
        -requireText(String, String)$ String
    }
```

`$` marks the static members. `accountNumber` is also `final`, which Mermaid
has no way to show.

## Two kinds of no

```mermaid
flowchart TD
    A["withdraw(amount)"] --> B{"amount &lt;= 0 ?"}
    B -->|yes| C["throw IllegalArgumentException<br/><i>the caller has a bug</i>"]
    B -->|no| D{"amount &gt; balance ?"}
    D -->|yes| E["return false<br/><i>a normal outcome</i>"]
    D -->|no| F["subtract, return true"]
```

Return a value for outcomes the caller should expect. Throw for situations the
caller should have prevented.

## One counter, three balances

```mermaid
flowchart LR
    A1["Account AC-1001<br/>balance 300.00"] --> C
    A2["Account AC-1002<br/>balance 2600.00"] --> C
    A3["Account AC-1003<br/>balance 1500.00"] --> C
    C[("static<br/>lastNumberIssued<br/>= 1003")]
```

Three balances, one counter. Every account reads and updates the same one.

## Run it

**`BankApp`**

```text
=== Three accounts, one counter ===
  Account AC-1001 (Ada Lovelace): 500.00 EUR
  Account AC-1002 (Alan Turing): 2500.00 EUR
  Account AC-1003 (Grace Hopper): 1500.00 EUR
  Accounts opened: 3

=== The counter is shared, the balances are not ===
  Account AC-1001 (Ada Lovelace): 500.00 EUR
  Account AC-1002 (Alan Turing): 2600.00 EUR

=== The gate: no object is created ===
  Refused: Owner name is required
  Refused: Owner name is required
  Refused: Opening balance cannot be negative: -5000.0
  Accounts opened is still 3

=== Two kinds of no ===
  Withdraw 200 from Ada: true
  Withdraw 900 from Ada: false
  Account AC-1001 (Ada Lovelace): 300.00 EUR
  Now withdrawing -50, which no customer would ask for:
  Withdrawal must be positive: -50.0

=== A setter that earned its place ===
  Account AC-1001 (Ada Lovelace-Byron): 300.00 EUR

  Accounts opened: 3
```

Two lines are worth stopping on.

`Accounts opened is still 3` after three refused attempts. The counter is
incremented **after** validation, so an account that was never created does
not use up a number. Move that line to the top of the constructor and the
count goes to 6.

`Refused: Opening balance cannot be negative: -5000.0` contains the bad value.
`Invalid input` would tell you nothing at 2am.

## Try this

**Run `BankApp` twice.** Both runs start at `AC-1001`. The counter lives in
memory and resets every time the program starts.

In week 11 you will save accounts to a file and load them back, and the next
account you open will be handed a number that already belongs to somebody.
That is not a bug in this code. It is the honest limit of a counter, and real
systems get identifiers from something that survives a restart.

**Uncomment the two lines at the bottom of `BankApp`**, one at a time. Neither
compiles, and they fail for different reasons. Read both messages.

## Next

Week 4 holds many accounts in a list, and gives them an owner who keeps that
list to itself.