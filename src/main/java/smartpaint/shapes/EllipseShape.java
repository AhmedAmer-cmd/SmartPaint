package smartpaint.shapes;

import javafx.scene.canvas.GraphicsContext;
import smartpaint.enums.ShapeType;
import smartpaint.exceptions.InvalidShapeException;

/** The fifth shape: an ellipse. (x, y) is the center. */
public class EllipseShape extends Shape {

    private double radiusX;
    private double radiusY;

    public EllipseShape(double centerX, double centerY, double radiusX, double radiusY)
            throws InvalidShapeException {
        super(centerX, centerY);
        requirePositive(radiusX, "Ellipse width");
        requirePositive(radiusY, "Ellipse height");
        this.radiusX = radiusX;
        this.radiusY = radiusY;
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        gc.fillOval(x - radiusX, y - radiusY, 2 * radiusX, 2 * radiusY);
        gc.strokeOval(x - radiusX, y - radiusY, 2 * radiusX, 2 * radiusY);
        drawSelection(gc, x - radiusX, y - radiusY, x + radiusX, y + radiusY);
    }

    /** Uses the ellipse equation: inside if the result is 1 or less. */
    @Override
    public boolean contains(double px, double py) {
        double dx = (px - x) / radiusX;
        double dy = (py - y) / radiusY;
        return dx * dx + dy * dy <= 1;
    }

    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        requirePositive(radiusX * factor, "Ellipse width");
        requirePositive(radiusY * factor, "Ellipse height");
        radiusX *= factor;
        radiusY *= factor;
    }

    @Override
    public double area() {
        return Math.PI * radiusX * radiusY;
    }

    @Override
    public ShapeType getType() {
        return ShapeType.ELLIPSE;
    }

    @Override
    public String toFileLine() {
        return buildFileLine(x, y, radiusX, radiusY);
    }

    @Override
    public void loadGeometry(double[] values) throws InvalidShapeException {
        requireValues(values, 4);
        requirePositive(values[2], "Ellipse width");
        requirePositive(values[3], "Ellipse height");
        x = values[0];
        y = values[1];
        radiusX = values[2];
        radiusY = values[3];
    }

    /** The drag marks the box that the ellipse fits into. */
    @Override
    public void fitToDrag(double startX, double startY, double endX, double endY)
            throws InvalidShapeException {
        loadGeometry(new double[] {(startX + endX) / 2, (startY + endY) / 2,
            Math.abs(endX - startX) / 2, Math.abs(endY - startY) / 2});
    }

    public double getRadiusX() {
        return radiusX;
    }

    public double getRadiusY() {
        return radiusY;
    }
}
