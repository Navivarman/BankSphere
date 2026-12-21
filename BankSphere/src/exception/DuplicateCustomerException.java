package exception;

public class DuplicateCustomerException extends Exception {
    public DuplicateCustomerException() {
        super("A customer with this national ID already exists.");
    }

    public DuplicateCustomerException(String message) {
        super(message);
    }

    public DuplicateCustomerException(String message, Throwable cause) {
        super(message, cause);
    }
}