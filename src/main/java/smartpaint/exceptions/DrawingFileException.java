package smartpaint.exceptions;

/**
 * Checked exception: a drawing could not be saved or opened.
 * The original error is kept as the "cause" (exception chaining).
 */
public class DrawingFileException extends Exception {

    public DrawingFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
