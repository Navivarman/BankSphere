package exception;

public class SuspiciousActivityException extends Exception {
    public SuspiciousActivityException() {
        super("Suspicious transaction activity detected and flagged for review.");
    }

    public SuspiciousActivityException(String message) {
        super(message);
    }

    public SuspiciousActivityException(String message, Throwable cause) {
        super(message, cause);
    }
}