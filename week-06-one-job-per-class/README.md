# Week 6. One job per class

The pages linked below go live when the course reaches this week.

[The Single Responsibility Principle](https://evisp.github.io/java-oop-course/02-designing-with-objects/one-job/): `ConsoleApp` and `BankConsole`. The model stops talking to the user.

[Enumerations](https://evisp.github.io/java-oop-course/02-designing-with-objects/enums/): `AccountType` and `TypesApp`. Account types the compiler checks.

## Session 1. The Single Responsibility Principle

Open your own Sprint 1 `main` method first. It probably reads input, does
arithmetic, makes decisions and prints results, all in one place.

In this program every line of output comes from `BankConsole`, and every
`Scanner` read is in `BankConsole`. Search `Account`, `Customer`, `Bank` and
`AccountType` for `System.out` and you will find nothing.

Each class now has one reason to change:

- The rules about money change: `Account`, `Customer` or `Bank`.
- The wording or the language changes: `BankConsole`.
- The program gets a window in week 13: `BankConsole` is replaced, and
  nothing else moves.

`ConsoleApp.main` builds the model, builds the console, and hands one to the
other. Run it and use the ids it prints at the start.

## Session 2. Enumerations

Week 4 kept account types as strings:

```java
List<String> accountTypes = List.of("CHECKING", "SAVINGS", "DEPOSIT");
```

`"checking"`, `"CHEKING"` and `"CRYPTO"` all compile, and none of them is
right. `AccountType` lists the three types once, and each constant carries
its own label and monthly interest rate.

Run `TypesApp`. It needs no input.

## Data and behaviour

`Account.applyMonthlyInterest` is one line, because a rate is data and the
data lives on the type. A fourth account type would not change it.

`Account.withdraw` still decides by type, because how much may be taken out
is a rule. It uses a switch expression, so the compiler checks that every
type has a case: add a fourth constant and `withdraw` stops compiling until
you write its rule. The rules for every type still sit together inside
`Account`, though. Week 7 gives each type a class of its own.

## What changed from week 5

| File | Change |
|---|---|
| `Account.java` | A `final AccountType type`. `applyMonthlyInterest`. `withdraw` decides by type with a switch expression. `toString` uses the type's label |
| `Customer.java` | `openAccount` takes a type. `applyMonthlyInterest` asks each account |
| `Bank.java` | `applyMonthlyInterest` asks each customer |
| `AccountType.java` | New |
| `BankConsole.java` | New. Everything that reads input or prints |
| `ConsoleApp.java` | New. Builds the model and the console |
| `TypesApp.java` | New. Session 2, runs with no input |

## Things to try

1. Add a fourth constant to `AccountType` with its own rate. Read the
   compiler error, then write the missing rule in `withdraw`. Count the
   files you had to open.
2. Put a `System.out.println` in `Account.withdraw` that says why it
   refused. Then decide who will read it once the program has a window.
3. `BankConsole.askForType` builds its menu from `AccountType.values()`.
   Rewrite it with the three options typed out by hand, add a fourth
   constant, and see which version is still correct.
4. Move the sentence "Sent 200.00 EUR." from `BankConsole` into
   `Bank.transfer`. Count how many classes you now have to open to
   translate the program.
