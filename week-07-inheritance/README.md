# Week 7. Inheritance

The pages linked below go live when the course reaches this week.

[Building on another class](https://evisp.github.io/java-oop-course/02-designing-with-objects/inheritance/) — `InheritanceApp`, and three new subclasses.

[When inheritance hurts](https://evisp.github.io/java-oop-course/02-designing-with-objects/inheritance-hurts/) — `SubstitutionApp`, and the one you should not write.

## The problem this week starts with

Week 6 left a switch in `Account.withdraw`, with a `default` branch that
could never run and that the compiler made you write anyway. Add a fourth
account type and that method silently takes the default and refuses every
withdrawal.

That is what gets fixed here, and the fix is not a better switch.

## Session 1. One object, two layers

Three new files. Each one is short, because each one holds only what makes
it different.

| Class | What it adds |
|---|---|
| `CheckingAccount` | Three free withdrawals a month, then fifty cents. Has a field of its own |
| `SavingsAccount` | Has to keep a hundred euros in it. Pays 0.25% a month |
| `TermDepositAccount` | No withdrawals at all. Pays 0.40% a month |

Run `InheritanceApp`. It needs no input.

The second section of its output is the week in one place:

```
Current account AC-1002: 1000.00 EUR   paid 0.00
Savings account AC-1003: 1002.50 EUR   paid 2.50
Term deposit AC-1004: 1004.00 EUR      paid 4.00
```

One loop, written against `Account`, and three different methods ran. No
`if`, no `switch`, no `getType`. The object decides, because the method
belongs to the object rather than to the loop.

**`balance` is still private.** Three subclasses need to change it and none
of them can reach it. They go through `super.withdraw` and `deposit` like
everybody else. Making it `protected` is the easy answer and it hands the
balance to every subclass anybody ever writes, which ends the rules in
`Account` as rules. Read the comment above the field.

**`deposit` is `final`.** Nothing about putting money in differs by kind of
account, so no subclass may change it. One word, and now reading `deposit`
in `Account` means you have read every deposit in the program.

## Session 2. The one you should not write

Run `SubstitutionApp` as it is. Three kinds of account, one method, no
crash.

Now open `TermDepositAccount`, comment out version 1 of `withdraw`,
uncomment version 2, and run it again. Nothing in `SubstitutionApp` changes.

```
Current account AC-1001: 500.00 EUR    took 500.00
Savings account AC-1002: 500.00 EUR    would not give it up
Exception in thread "main" java.lang.UnsupportedOperationException
	at TermDepositAccount.withdraw
	at SubstitutionApp.emptyAccount
```

Look at where it broke. Not in the subclass. In `emptyAccount`, which was
written against `Account`, has no `try`, no `catch` and no check for what it
is holding, and which was correct until a class it has never heard of
appeared.

Version 2 is not stupid. A term deposit really cannot be withdrawn from, and
throwing says so loudly instead of returning a quiet `false`. It is still
wrong, and the test is one line:

> Anywhere an `Account` works, every subclass of `Account` has to work.

Fail that and the only way to protect the caller is to start asking what
kind of account it is holding, which is the switch you just spent a week
removing.

## The switch that survives, and why that is fine

There is exactly one left, in `Customer.openAccount`. Somewhere a choice a
person made has to turn into an object, and that now happens once, in one
place, instead of in every method that cared about account type.

Look at it closely:

```java
Account account = switch (type) {
    case CHECKING -> new CheckingAccount(openingBalance);
    case SAVINGS -> new SavingsAccount(openingBalance);
    case TERM_DEPOSIT -> new TermDepositAccount(openingBalance);
};
```

That is a switch **expression**, not a statement. It produces a value, every
constant is listed, so the compiler can prove it is complete. There is no
`default` and none is allowed. Compare that with week 6, where you were made
to write a branch that could never run.

Then add a fourth constant to `AccountType`. This file stops compiling until
you deal with it. Week 6 compiled and quietly did the wrong thing.

## Composition, when inheritance is the wrong tool

Inheritance ties two classes together for the life of the program. Use it
when the subclass really is a kind of the parent and keeps all its promises.
When it is not, hold the other object instead of extending it:

```java
// Not this
public class AccountHistory extends Account { ... }

// This
public class AccountHistory {
    private final Account account;      // it has one, it is not one

    public AccountHistory(Account account) {
        this.account = account;
    }
}
```

You have been doing this since week 4 without a name for it. `Customer` holds
a `List<Account>`. `Bank` holds a `List<Customer>`. Neither one extends
anything.

## What changed in the old files

| File | What moved |
|---|---|
| `Account.java` | The switch left `withdraw`. `deposit` became `final`. `applyMonthlyInterest` returns zero as a default |
| `AccountType.java` | The interest rate left. Each class holds its own rate now. The label stayed |
| `Customer.java` | `openAccount` is a switch expression over three constructors |
| `Bank.java` | Nothing. Only the comment at the top |
| `BankConsole.java` | Nothing. Only the comment at the top |
| `ConsoleApp.java` | Nothing. Only the comment at the top |
| `CheckingAccount.java` | New |
| `SavingsAccount.java` | New |
| `TermDepositAccount.java` | New |
| `InheritanceApp.java` | New. Session 1, runs with no input |
| `SubstitutionApp.java` | New. Session 2, runs with no input |

Three of those files did not change at all. Three new classes appeared in the
program and `Bank`, `BankConsole` and `ConsoleApp` never found out. That is
what you are buying this week, and it is easier to see as an absence than as
a feature.

## Things to try

1. Add a fourth account type. Find out how many files stop compiling, and
   compare that with the same exercise in week 6.
2. Delete `@Override` from `SavingsAccount.withdraw` and spell the method
   `withDraw`. It compiles. Run `InheritanceApp` and work out what the
   savings account does now.
3. Make `balance` `protected` in `Account` and set it directly from
   `SavingsAccount`. It works. Then write down what you have just given
   away, and put it back.
4. `InheritanceApp` opens a plain `Account` in its second section. Say what
   that object is supposed to be, and what should have stopped you.
