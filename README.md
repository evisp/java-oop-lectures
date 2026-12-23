# Java OOP, lecture code

The finished code from each lecture of the Object Oriented Programming course
at University Metropolitan Tirana.

Course site: https://evisp.github.io/java-oop-course/

## How to use it

**One Eclipse project per week.** `Account.java` exists in every folder because
it changes from week to week, so they cannot share a project.

1. In Eclipse: **File**, **New**, **Java Project**. Name it `oop-week-02`.
2. Open that week's `src` folder in Explorer.
3. Drag the `.java` files onto the project's `src` folder in Eclipse.
4. Choose **Copy files** when asked.

Requires **Temurin 25**.

## Read the page first, write it yourself second

This is what the code looked like at the end of the lecture. We build it
together in class, line by line. Looking at the finished version before you
have tried it is the fastest way to feel like you understand something you
cannot yet do.

## Module 1. Objects and State

| Folder | Week | Pages |
|---|---|---|
| `week-01-why-objects` | 1 | Thinking in things, Why objects |
| `week-02-classes-and-references` | 2 | Your first class, What a variable really holds |
| `week-03-rules-and-ownership` | 3 | Objects that refuse, What belongs to whom |
| `week-04-collections` | 4 | Many objects, Objects that own other objects |

## Module 2. Designing with Objects

| Folder | Week | Pages |
|---|---|---|
| `week-05-objects-together` | 5 | Objects working together, Telling objects apart |
| `week-06-one-job-per-class` | 6 | One job per class, A fixed set of values |
| `week-07-inheritance` | 7 | Building on another class, When inheritance hurts |
| `week-08-abstraction` | 8 | Promises a class must keep, Many classes, one call |

## Module 3. Robust and Modern Java

| Folder | Week | Pages |
|---|---|---|
| `week-09-exceptions-and-files` | 9 | Failing with a clear message, Data that outlives the program |
| `week-10-maps-and-sets` | 10 | Maps and Sets, Ordered Collections |

## How Account changes

```mermaid
flowchart LR
    W1["<b>Week 1</b><br/>Account<br/>balance"]
    W2["<b>Week 2</b><br/>+ accountNumber<br/>+ ownerName<br/>+ toString()"]
    W3["<b>Week 3</b><br/>final accountNumber<br/>static counter<br/>rules enforced"]
    W4["<b>Week 4</b><br/>Customer holds<br/>List&lt;Account&gt;<br/>ownerName moves out"]
    W5["<b>Week 5</b><br/>+ equals, hashCode<br/>Bank owns<br/>the transfer"]
    W6["<b>Week 6</b><br/>+ AccountType enum<br/>the model stops<br/>printing"]
    W7["<b>Week 7</b><br/>three subclasses<br/>the switch leaves<br/>withdraw"]
    W8["<b>Week 8</b><br/>abstract Account<br/>Comparable<br/>+ HasBalance"]
    W9["<b>Week 9</b><br/>withdraw throws<br/>+ refusalReason<br/>saved to files"]
    W10["<b>Week 10</b><br/>found by number<br/>in the bank's index<br/>opened by the bank"]

    W1 --> W2 --> W3 --> W4 --> W5 --> W6 --> W7 --> W8 --> W9 --> W10
```

Open two weeks side by side. What changed is usually the lesson.

## Not here

Seminar solutions are in a separate repository, published after each seminar.