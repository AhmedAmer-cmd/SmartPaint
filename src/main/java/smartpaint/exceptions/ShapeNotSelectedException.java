package smartpaint.exceptions;

/**
 * Unchecked exception: an operation needs a selected shape but there is none.
 */
public class ShapeNotSelectedException extends RuntimeException {

    public ShapeNotSelectedException(String message) {
        super(message);
    }
}
