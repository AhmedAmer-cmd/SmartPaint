package smartpaint.model;

import java.util.ArrayList;
import smartpaint.exceptions.ShapeNotSelectedException;
import smartpaint.shapes.Shape;

/** All shapes of the current picture, kept in the order they were drawn. */
public class Drawing {

    private final ArrayList<Shape> shapes = new ArrayList<>();

    public void add(Shape shape) {
        shapes.add(shape);
    }

    public void remove(Shape shape) {
        shapes.remove(shape);
    }

    public void clear() {
        shapes.clear();
    }

    /** Returns the selected shape, or null if nothing is selected. */
    public Shape getSelected() {
        for (Shape shape : shapes) {
            if (shape.isSelected()) {
                return shape;
            }
        }
        return null;
    }

    /** Like getSelected(), but throws an exception if nothing is selected. */
    public Shape requireSelected() {
        Shape shape = getSelected();
        if (shape == null) {
            throw new ShapeNotSelectedException("No shape selected");
        }
        return shape;
    }

    /** Selects one shape and deselects all the others. */
    public void select(Shape shape) {
        deselectAll();
        shape.select();
    }

    public void deselectAll() {
        for (Shape shape : shapes) {
            shape.deselect();
        }
    }

    /**
     * Returns the top-most shape at (x, y), or null. The list is searched from
     * the end because shapes added last are drawn on top.
     */
    public Shape findShapeAt(double x, double y) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(x, y)) {
                return shapes.get(i);
            }
        }
        return null;
    }

    /** Returns a copy of the list, so only this class can change the original. */
    public ArrayList<Shape> getShapes() {
        return new ArrayList<>(shapes);
    }
}
