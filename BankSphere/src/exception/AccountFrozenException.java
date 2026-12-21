package exception;

public class AccountFrozenException extends Exception {
    public AccountFrozenException() {
        super("Account is frozen or closed and cannot process this operation.");
    }

    public AccountFrozenException(String message) {
        super(message);
    }

    public AccountFrozenException(String message, Throwable cause) {
        super(message, cause);
    }
}