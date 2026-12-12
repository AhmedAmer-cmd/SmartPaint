package smartpaint.model;

import java.util.ArrayList;
import smartpaint.shapes.Shape;

/**
 * A generic list of shapes. T can be Shape or any subclass of Shape, for
 * example Layer<CircleShape> only accepts circles.
 */
public class Layer<T extends Shape> {

    private final ArrayList<T> items = new ArrayList<>();

    public void add(T shape) {
        items.add(shape);
    }

    public boolean remove(T shape) {
        return items.remove(shape);
    }

    public ArrayList<T> getAll() {
        return new ArrayList<>(items);
    }

    public T get(int index) {
        return items.get(index);
    }

    public int size() {
        return items.size();
    }
}
