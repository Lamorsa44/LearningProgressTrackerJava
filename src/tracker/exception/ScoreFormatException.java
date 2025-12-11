package tracker.exception;

public class ScoreFormatException extends RuntimeException {
    public ScoreFormatException(String message) {
        super(message);
    }

    public ScoreFormatException() {
        super("Incorrect points format.");
    }
}
