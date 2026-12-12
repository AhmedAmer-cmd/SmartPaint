package smartpaint.exceptions;

/**
 * Checked exception: a shape size or a resize factor is not allowed.
 * The compiler forces the caller to handle it.
 */
public class InvalidShapeException extends Exception {

    public InvalidShapeException(String message) {
        super(message);
    }
}
