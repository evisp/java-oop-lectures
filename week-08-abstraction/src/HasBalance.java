/*
 * Week 8, session 2 - Interfaces
 *
 * An account, a customer and the bank can each answer two questions: what
 * should I call you, and how much money do you hold? They share nothing
 * else. A customer is not a kind of account, and a bank is not a kind of
 * customer, so a common parent class would be a lie.
 *
 * An interface is a promise without code: a list of methods a class agrees
 * to provide. A class extends at most one class, and it can implement as
 * many interfaces as it needs. Account, Customer and Bank all implement
 * this one, so BankConsole can print any mix of them with one method.
 *
 * You have used an interface since week 4: in
 *
 *     List<Account> accounts = new ArrayList<>();
 *
 * List is an interface and ArrayList is one class that implements it.
 */
public interface HasBalance {

    // What a report prints in front of the amount.
    String getLabel();

    // The money this object holds, in EUR.
    double getBalance();
}
