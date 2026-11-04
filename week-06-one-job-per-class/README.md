# Week 6. One job per class

The pages linked below go live when the course reaches this week.

[One job per class](https://evisp.github.io/java-oop-course/02-designing-with-objects/one-job/) — `ConsoleApp` and `BankConsole`. The model stops talking.

[A fixed set of values](https://evisp.github.io/java-oop-course/02-designing-with-objects/enums/) — `AccountType` and `TypesApp`. Strings that cannot be misspelt.

## Session 1. The model stops talking

Open your own Sprint 1 `main` method. It almost certainly reads input, does
arithmetic and prints results, all in the same place. That is the problem
this session is about, and you wrote it yourself, so it is worth looking at
before you look at this.

Every line of output in this program comes out of `BankConsole`. Every
`Scanner` read is in `BankConsole`. Search `Account`, `Customer`, `Bank` and
`AccountType` for `System.out` and there is nothing to find.

That is not tidiness. It buys three things:

- A method that prints cannot be tested, because a test cannot read the
  screen. Week 10 depends on this.
- A method that prints has already decided it is talking to a terminal. In
  week 13 it is talking to a window, and `BankConsole` is the only file that
  gets thrown away.
- A class that holds money and also formats text has two jobs, and whichever
  one you come back to change, you have to read both.

`ConsoleApp.main` is now nine lines. Build the model, build the thing that
talks, hand one to the other.

## Session 2. A fixed set of values

Week 4 had this, and it was the best you could do at the time:

```java
List<String> accountTypes = List.of("CHECKING", "SAVINGS", "DEPOSIT");
```

`"checking"` compiles and never matches. `"CHEKING"` compiles and never
matches. `"CRYPTO"` compiles and is not an account type at all. Three
mistakes the compiler could have caught and did not.

`AccountType` is a type whose values are listed once and nowhere else. Each
constant carries its own label and its own interest rate, because an enum
constant is an object, not a name.

Run `TypesApp`. It needs no input.

## The switch that is still there, and why it matters

Watch what the enum did and did not fix.

`Account.applyMonthlyInterest` is one line and has no switch, because a rate
is **data** and data fits in a field. Add a fourth account type and that
method does not change.

`Account.withdraw` still has a switch, because how much may be taken out is
**behaviour**. Checking stops at zero, savings has to keep a hundred in,
a term deposit refuses outright. Three different rules, not three different
numbers, so no field can hold them.

Read the `default` branch in that switch and ask what it is telling you.
Every account type is listed above it, and the compiler still cannot promise
you covered them all, so you are made to write a branch you hope never runs.
Add a fourth type and `withdraw` quietly takes the default and refuses
everything.

That is the problem week 7 exists to solve. Leave the switch where it is.

## What changed in the old files

| File | What moved |
|---|---|
| `Account.java` | A `final AccountType type`. `applyMonthlyInterest`. The switch in `withdraw`. `toString` asks the type for its label |
| `Customer.java` | `openAccount` takes a type. `applyMonthlyInterest` asks each account to pay its own |
| `Bank.java` | `applyMonthlyInterest` asks each customer. Nothing here knows a rate |
| `AccountType.java` | New |
| `BankConsole.java` | New. Everything that reads or prints |
| `ConsoleApp.java` | New. Nine lines |
| `TypesApp.java` | New. Session 2, runs with no input |

## Things to try

1. Add a fourth constant to `AccountType` with a rate of its own. Run
   `TypesApp`. The interest still works and you changed one file. Now try to
   withdraw from one, and find out which file you forgot.
2. Put a `System.out.println` in `Account.withdraw` to say why it refused.
   It works. Then say who is going to read it when the program has a window.
3. `BankConsole.askForType` builds its menu from `AccountType.values()`.
   Rewrite it with the three options typed out by hand, then add a fifth
   constant and see which version is still correct.
4. Move `BankConsole`'s `transfer` logic into `Bank` so the bank prints its
   own result. Count how many classes you now have to open to change the
   wording.
