package smartpaint.model;

import smartpaint.exceptions.InvalidShapeException;
import smartpaint.shapes.CircleShape;

/** Small console example of the generic Layer class. */
public class LayerDemo {

    public static void main(String[] args) {
        try {
            Layer<CircleShape> circles = new Layer<>();
            circles.add(new CircleShape(50, 50, 10));
            circles.add(new CircleShape(90, 90, 25));
            // circles.add(new RectangleShape(0, 0, 5, 5));  would not compile

            // No cast is needed: get() already returns a CircleShape
            CircleShape second = circles.get(1);
            System.out.println("Circles in layer: " + circles.size());
            System.out.println("Radius of the second circle: " + second.getRadius());
            for (CircleShape circle : circles.getAll()) {
                System.out.println(circle);
            }
        } catch (InvalidShapeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
