package smartpaint.shapes;

import javafx.scene.canvas.GraphicsContext;
import smartpaint.enums.ShapeType;
import smartpaint.exceptions.InvalidShapeException;

/** A circle. (x, y) is the center. */
public class CircleShape extends Shape {

    private double radius;

    public CircleShape(double centerX, double centerY, double radius)
            throws InvalidShapeException {
        super(centerX, centerY);
        requirePositive(radius, "Circle radius");
        this.radius = radius;
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        gc.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
        gc.strokeOval(x - radius, y - radius, 2 * radius, 2 * radius);
        drawSelection(gc, x - radius, y - radius, x + radius, y + radius);
    }

    @Override
    public boolean contains(double px, double py) {
        return Math.hypot(px - x, py - y) <= radius;
    }

    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        requirePositive(radius * factor, "Circle radius");
        radius *= factor;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public ShapeType getType() {
        return ShapeType.CIRCLE;
    }

    @Override
    public String toFileLine() {
        return buildFileLine(x, y, radius);
    }

    @Override
    public void loadGeometry(double[] values) throws InvalidShapeException {
        requireValues(values, 3);
        requirePositive(values[2], "Circle radius");
        x = values[0];
        y = values[1];
        radius = values[2];
    }

    /** The drag starts at the center and ends on the edge. */
    @Override
    public void fitToDrag(double startX, double startY, double endX, double endY)
            throws InvalidShapeException {
        loadGeometry(new double[] {startX, startY, Math.hypot(endX - startX, endY - startY)});
    }

    public double getRadius() {
        return radius;
    }
}
