# Week 5. Objects working together

Module 2 opens here. The pages linked below go live when the course reaches
this week.

[Objects working together](https://evisp.github.io/java-oop-course/02-designing-with-objects/working-together/) — `TransferApp` and the new `Bank`.

[Telling objects apart](https://evisp.github.io/java-oop-course/02-designing-with-objects/telling-apart/) — `EqualityApp`, and `equals` and `hashCode` on your own classes.

## The problem this week starts with

Module 1 ended on a question. Ada wants to send 200 to Alan.

`Account` knows its own balance and nothing else. `Customer` knows its own
accounts and nothing else. Neither one can see both sides of a transfer, so
neither one can be trusted with the rule that money leaving one place has to
arrive somewhere else.

Run `TransferApp` before you read `Bank`. The first half is the version you
would write without being shown anything, and it invents 800 euros out of
nothing. Both classes behaved perfectly. The rule that broke belonged to
neither of them.

## What is new

`Bank.java` is the first class in this course that exists because a *job*
needed somewhere to live, not because a noun appeared in the problem
description. That is the idea worth taking from this week.

Read `Bank.transfer` line by line. The order of the four checks is the whole
method. Swap the withdrawal and the deposit and it is broken in a way that
only shows up when somebody is short of money.

`equals` and `hashCode` arrive on `Account` and `Customer`. Both decide
identity on the id alone. Two accounts are the same account when the numbers
match, whatever the balances are.

## What changed in the old files

Open week 4 and week 5 side by side.

| File | What moved |
|---|---|
| `Account.java` | A second constructor, for an account that already has a number. `equals` and `hashCode` at the bottom |
| `Customer.java` | `equals` and `hashCode` at the bottom. Nothing else |
| `Bank.java` | New |

The second constructor on `Account` is the only way to end up with two
objects carrying one account number, which is the case `equals` has to get
right. You will need it again when accounts start coming back from a file.

## Things to try

1. In `Bank.transfer`, move `to.deposit(amount)` above the withdrawal. Run
   `TransferApp` and watch the total change.
2. Delete `@Override` from `Account.equals` and change the parameter from
   `Object` to `Account`. It still compiles. Run `EqualityApp` and see what
   `contains` says now.
3. Delete `hashCode` entirely. Nothing breaks. Work out why that is the
   dangerous case rather than the safe one.
4. `Bank.findAccount` asks every customer in turn. Write the version that
   reaches into `customer.getAccounts()` instead, and say which one you would
   rather change in six months.
