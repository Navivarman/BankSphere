package exception;

public class CardExpiredException extends Exception {
    public CardExpiredException() {
        super("The card has expired and cannot be authorized.");
    }

    public CardExpiredException(String message) {
        super(message);
    }

    public CardExpiredException(String message, Throwable cause) {
        super(message, cause);
    }
}
