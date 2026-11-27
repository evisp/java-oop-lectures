# Week 7. Inheritance and polymorphism

The pages linked below go live when the course reaches this week.

[Inheritance](https://evisp.github.io/java-oop-course/02-designing-with-objects/inheritance/): `InheritanceApp`, and three new subclasses of `Account`.

[Polymorphism](https://evisp.github.io/java-oop-course/02-designing-with-objects/polymorphism/): `PolymorphismApp`, `CompositionApp`, and the class you should not write.

## Where week 6 left off

Week 6 put every withdrawal rule in one switch expression inside
`Account.withdraw`. It was safe: the compiler checks that every account
type has a case.

This week one kind of account needs more than a different rule. A current
account now allows three free withdrawals a month and charges 0.50 EUR
after that, so it has to count. A counter is a field, and a field in
`Account` would belong to every account, savings and term deposits
included.

## Session 1. Inheritance

Three new classes, each built on `Account` with `extends`. Each one holds
only what makes it different.

| Class | What it adds or changes |
|---|---|
| `CheckingAccount` | A field of its own, `withdrawalsThisMonth`. Three free withdrawals, then 0.50 EUR each |
| `SavingsAccount` | Must keep 100 EUR in |
| `TermDepositAccount` | Refuses every withdrawal |

What did not move:

- **The label and the interest rate** stay on `AccountType`. They are data,
  and `Account.applyMonthlyInterest` is unchanged from week 6.
- **`balance` stays `private`.** The subclasses change it through
  `super.withdraw` and `deposit`, like every other class. Read the comment
  above the field.
- **`deposit` is `final`.** No subclass may change how money goes in.

The one switch left is in `Customer.openAccount`. It turns the type the
user chose into the right class, and nothing after that asks which kind of
account it holds.

Run `InheritanceApp`. It needs no input.

```
--- Three free withdrawals, then a fee ---
Withdrawal 1: Current account AC-1001: 550.00 EUR (free withdrawals left: 2)
Withdrawal 2: Current account AC-1001: 500.00 EUR (free withdrawals left: 1)
Withdrawal 3: Current account AC-1001: 450.00 EUR (free withdrawals left: 0)
Withdrawal 4: Current account AC-1001: 399.50 EUR (free withdrawals left: 0)
```

## Session 2. Polymorphism

Run `PolymorphismApp`. One loop over a list of `Account`, and each object
runs its own `withdraw`:

```
--- One call, three behaviours ---
Current account, 950 out: true
Savings account, 950 out: false
Term deposit, 950 out: false
```

Now open `TermDepositAccount`, comment out version 1 of `withdraw`,
uncomment version 2, and run `PolymorphismApp` again without touching it.
It crashes, in a loop written for `Account`, because of a class that loop
never mentions. A subclass may make a rule stricter. It must keep the
promise its parent made to every caller.

Then run `CompositionApp`. `CustomerAsList` extends `ArrayList<Account>`,
so anyone can call `clear()` on a customer. `Customer` holds its list
instead, so it can refuse.

## Things to try

1. Add a `StudentAccount`: no fees, at most 300 EUR out per withdrawal.
   Which files do you change? (Hint: add a constant to `AccountType` first,
   and let the compiler show you the rest.)
2. Make `balance` `protected` and write a subclass that sets it to a
   million. What stopped you before?
3. In `CheckingAccount`, remove `@Override` and misspell `withdraw` as
   `withdrow`. What does `PolymorphismApp` print now, and why?
