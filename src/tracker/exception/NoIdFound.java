package tracker.exception;

public class NoIdFound extends RuntimeException {
    public NoIdFound(String id) {
        super("No student is found for id=%s.".formatted(id));
    }

    public NoIdFound(Long id) {
        super("No student is found for id=%d.".formatted(id));
    }
}
