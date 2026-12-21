package exception;

public class AccountNotFoundException extends Exception {
    public AccountNotFoundException() {
        super("Requested account was not found.");
    }

    public AccountNotFoundException(String message) {
        super(message);
    }

    public AccountNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}