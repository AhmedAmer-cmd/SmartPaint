package smartpaint.interfaces;

import smartpaint.exceptions.InvalidShapeException;

/** Something that can be made bigger or smaller. */
public interface Resizable {

    void resize(double factor) throws InvalidShapeException;
}
