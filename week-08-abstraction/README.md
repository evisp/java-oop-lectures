# Week 8. Abstract classes and interfaces

The last week of Module 2. The pages linked below go live when the course
reaches this week.

[Abstract Classes](https://evisp.github.io/java-oop-course/02-designing-with-objects/abstract-classes/)

[Interfaces](https://evisp.github.io/java-oop-course/02-designing-with-objects/interfaces/)

Run `ConsoleApp`. The menu has three new options, 5 to 7.

## Session 1. Abstract classes

Week 7 left two problems.

**`new Account(...)` still compiled**, and gave an account of no particular
kind: called "Savings account", following none of the savings rules.
`Account` is now `abstract`, and its constructors are `protected`:

```
error: Account is abstract; cannot be instantiated
```

**The promise of `withdraw` depended on every subclass.** In week 7 a term
deposit could throw from `withdraw` and crash code written for `Account`.
Now `withdraw` is `final` in `Account`. The steps are written once, and at
two points they ask the subclass:

```java
double total = amount + feeFor(amount);
if (total > balance) {
    return false;
}
if (!allowsWithdrawal(total)) {
    return false;
}
balance -= total;
recordWithdrawal();
return true;
```

Three kinds of method, three different promises:

| Kind | In `Account` | A subclass |
|---|---|---|
| `final` | `withdraw`, `deposit` | cannot change it |
| `abstract` | `allowsWithdrawal` | must write it |
| ordinary, with a default | `feeFor`, `recordWithdrawal` | may override it |

Each subclass is now a few lines: a savings account answers "does 100 EUR
stay in?", a term deposit always answers no, and a current account answers
yes, then adds its fee and counts its withdrawals.

A subclass that forgets the abstract method does not compile:

```
error: GiftAccount is not abstract and does not override abstract method
       allowsWithdrawal(double) in Account
```

And the week 7 mistake cannot be written any more:

```
error: withdraw(double) in LoudTermDeposit cannot override withdraw(double)
       in Account
  overridden method is final
```

## Session 2. Interfaces

**`HasBalance`** is a new interface with two methods, `getLabel()` and
`getBalance()`. `Account`, `Customer` and `Bank` all implement it. They
share no parent and should not: a customer is not a kind of account. Menu
option 7 puts all three in one `List<HasBalance>` and prints them with one
method.

To match the interface, `Customer.getTotalBalance()` and
`Bank.getTotalDeposits()` are both renamed `getBalance()`.

**`Comparable<Account>`** gives accounts a natural order: by balance, then
by account number. The second step makes `compareTo` return 0 only for the
same account, which is when `equals` returns true. Menu option 5 sorts with
`Collections.sort(accounts)`.

**`ByAccountNumber`** is a `Comparator<Account>`: another order, supplied
from outside. Menu option 6 sorts with `accounts.sort(new ByAccountNumber())`.

And the line from week 4,

```java
List<Account> accounts = new ArrayList<>();
```

`List` is an interface. `ArrayList` is one class that implements it.

## Things to try

1. Write `new Account(AccountType.SAVINGS, 500.00)` in `ConsoleApp` and read
   the error.
2. Add a `StudentAccount` that allows at most 300 EUR per withdrawal. Which
   methods does the compiler make you write? Which can you leave out?
3. Delete the second half of `compareTo`, the account-number step. Open two
   accounts with the same balance and sort them. What could go wrong in a
   `TreeSet`?
4. Write a `ByType` comparator that puts accounts in the order of
   `AccountType`, and add a menu option that uses it. (Enum constants
   already compare in the order they are declared.)
