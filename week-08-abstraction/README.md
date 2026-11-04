# Week 8. Abstraction

The last week of Module 2. **Sprint 2 opens here.**

The pages linked below go live when the course reaches this week.

[Promises a class must keep](https://evisp.github.io/java-oop-course/02-designing-with-objects/abstract-classes/) — `AbstractApp`, and two lines that stop compiling.

[Many classes, one call](https://evisp.github.io/java-oop-course/02-designing-with-objects/interfaces/) — `InterfaceApp`, `HasBalance`, and the declaration from week 4.

## Session 1. The class you should not be able to build

Week 7 ended with a loose end. `InheritanceApp` contained this, and it ran:

```java
accounts.add(new Account(AccountType.CHECKING, 1000.00));
```

An account of no kind in particular. A number, a balance, and no interest
rate, no minimum and no rules. No bank opens one of those. The class existed
so the three real ones could share code, and nothing stopped you building it
by mistake.

One word stops it:

```
Account is abstract; cannot be instantiated
```

The second half matters more. `applyMonthlyInterest` returned `0.00` last
week, as a default. That was a lie waiting to happen: write a new subclass,
forget to override it, and the account quietly pays nothing for ever.
Nothing complains, because returning zero is perfectly legal.

Now it has no body at all:

```java
public abstract double applyMonthlyInterest();
```

Write the subclass in the comment in `AbstractApp` and you get:

```
GiftAccount is not abstract and does not override
abstract method applyMonthlyInterest() in Account
```

A bug you would have found in production is now an error you cannot get
past. That is the argument for abstract methods, and it is not "the parent
does not know how". It is **the parent must not be allowed to guess**.

Note that `Account`'s constructors are `protected` now. Only a subclass was
ever going to call them.

## Session 2. Two debts from week 4, paid

**The declaration.** Week 4 told you to write this and said week 8 would
explain it:

```java
List<Account> accounts = new ArrayList<>();
```

`List` is an interface. There is no code in it, only a list of method names.
`ArrayList` is one class that provides them and `LinkedList` is another.
`InterfaceApp` builds the same thing both ways and nothing else in the
method changes. The left side says what you need, the right side says who is
doing it today.

**The sort rule.** Week 4 showed you one line of sorting and said the rule
came later. `Account` now implements `Comparable<Account>`, so
`Collections.sort(accounts)` works with no rule passed in. Read `compareTo`
and look at the second line, the tiebreaker, which is the part people leave
out. Sorting by balance alone makes two different accounts holding the same
money tie, and a tie says "the same" to anything that sorts. The account
number breaks it, so `compareTo` and `equals` agree.

The week 4 version, `Comparator` supplied at the call, is in there too. One
class, one natural order built in. Any number of other orders, supplied by
whoever needs them.

## The thing an abstract class could never do

`HasBalance` is two method names and no code. `Account`, `Customer` and
`Bank` all implement it, and the last section of `InterfaceApp` puts a bank,
two customers and three accounts into one list:

```
Bank of Tirana                        7500.00
Customer C-1001 (Ada Lovelace)        2500.00
Current account AC-1008                500.00
Savings account AC-1009               2000.00
Customer C-1002 (Alan Turing)         5000.00
Term deposit AC-1010                  5000.00
```

There is no class those six objects could share. A `Customer` is not a kind
of `Account`. A `Bank` is not a kind of `Customer`. Writing a parent for
them would be inventing a family that does not exist, and a class only gets
one parent anyway. It can implement as many interfaces as you like.

The rule, as short as it goes:

> Shared code, one family. Use an abstract class.
>
> Shared question, no family. Use an interface.

`Account` is the first. `HasBalance` is the second.

## What changed in the old files

| File | What moved |
|---|---|
| `Account.java` | `abstract`. `implements Comparable<Account>, HasBalance`. Constructors `protected`. `applyMonthlyInterest` lost its body. New `getLabel` and `compareTo` |
| `Customer.java` | `implements HasBalance`. Two short methods at the bottom |
| `Bank.java` | `implements HasBalance`. Two short methods at the bottom |
| `CheckingAccount.java` | Nothing |
| `SavingsAccount.java` | Nothing |
| `TermDepositAccount.java` | Nothing |
| `AccountType.java` | Nothing |
| `BankConsole.java` | Nothing |
| `ConsoleApp.java` | Nothing |
| `HasBalance.java` | New |
| `AbstractApp.java` | New. Session 1, runs with no input |
| `InterfaceApp.java` | New. Session 2, runs with no input |

Six of the nine files that existed last week did not change at all. The three
subclasses were already overriding `applyMonthlyInterest`, so making it
compulsory cost them nothing. A class already doing the right thing does not
notice when the right thing becomes compulsory.

## Where Module 2 started and where it ended

Open `week-06-one-job-per-class/src/Account.java` and look at `withdraw`.
Then open this week's and look at `Bank.applyMonthlyInterest`.

```java
// week 6, and two more copies of this shape elsewhere
switch (type) {
    case CHECKING -> lowestAllowed = 0.00;
    case SAVINGS -> lowestAllowed = 100.00;
    case TERM_DEPOSIT -> { return false; }
    default -> { return false; }        // can never run, required anyway
}

// week 8
for (Customer customer : customers) {
    paid += customer.applyMonthlyInterest();
}
```

Adding a fourth kind of account used to mean finding every switch and
hoping. It now means writing one file, and the compiler tells you the one
other place to touch.

## Things to try

1. Add that fourth kind of account. Write only the new class. Count how many
   existing files you had to open, and compare that with the same exercise in
   week 6.
2. Make `Customer` implement `Comparable<Customer>` so a list of customers
   sorts by total balance. Then say what your tiebreaker should be.
3. Delete `implements HasBalance` from `Bank`. The error you get is in
   `InterfaceApp`, not in `Bank`, and it names the line that broke.
4. `HasBalance` has no fields and no constructor. Try to add one of each and
   read what the compiler says about why.
