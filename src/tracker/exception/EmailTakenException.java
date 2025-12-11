package tracker.exception;

public class EmailTakenException extends RuntimeException {
    public EmailTakenException(String message) {
        super(message);
    }

    public EmailTakenException() {
        super("This email is already taken.");
    }
}
