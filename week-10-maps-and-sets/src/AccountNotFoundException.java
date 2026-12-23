/*
 * Week 9, session 1 - Exceptions
 *
 * Thrown when an account number does not belong to any account. It keeps
 * the number, so the code that catches it can use it, not only print it.
 */
public class AccountNotFoundException extends BankException {

    private static final long serialVersionUID = 1L;

    private final String accountNumber;

    public AccountNotFoundException(String accountNumber) {
        super("There is no account " + accountNumber + ".");
        this.accountNumber = accountNumber;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
