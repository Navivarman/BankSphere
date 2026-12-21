package exception;

public class InvalidTransactionAmountException extends Exception {
    public InvalidTransactionAmountException() {
        super("Transaction amount must be greater than zero.");
    }

    public InvalidTransactionAmountException(String message) {
        super(message);
    }

    public InvalidTransactionAmountException(String message, Throwable cause) {
        super(message, cause);
    }
}