package smartpaint.shapes;

import javafx.scene.canvas.GraphicsContext;
import smartpaint.enums.ShapeType;
import smartpaint.exceptions.InvalidShapeException;

/** A triangle with three corners. (x, y) is the first corner. */
public class TriangleShape extends Shape {

    private double x2;
    private double y2;
    private double x3;
    private double y3;

    public TriangleShape(double x1, double y1, double x2, double y2, double x3, double y3)
            throws InvalidShapeException {
        super(x1, y1);
        requirePositive(areaOf(x1, y1, x2, y2, x3, y3), "Triangle area");
        this.x2 = x2;
        this.y2 = y2;
        this.x3 = x3;
        this.y3 = y3;
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        double[] xs = {x, x2, x3};
        double[] ys = {y, y2, y3};
        gc.fillPolygon(xs, ys, 3);
        gc.strokePolygon(xs, ys, 3);
        drawSelection(gc, Math.min(x, Math.min(x2, x3)), Math.min(y, Math.min(y2, y3)),
                Math.max(x, Math.max(x2, x3)), Math.max(y, Math.max(y2, y3)));
    }

    /** A point is inside if it is on the same side of all three edges. */
    @Override
    public boolean contains(double px, double py) {
        double side1 = side(px, py, x, y, x2, y2);
        double side2 = side(px, py, x2, y2, x3, y3);
        double side3 = side(px, py, x3, y3, x, y);
        boolean hasNegative = side1 < 0 || side2 < 0 || side3 < 0;
        boolean hasPositive = side1 > 0 || side2 > 0 || side3 > 0;
        return !(hasNegative && hasPositive);
    }

    private static double side(double px, double py, double ax, double ay,
            double bx, double by) {
        return (px - bx) * (ay - by) - (ax - bx) * (py - by);
    }

    private static double areaOf(double x1, double y1, double x2, double y2,
            double x3, double y3) {
        return Math.abs(x1 * (y2 - y3) + x2 * (y3 - y1) + x3 * (y1 - y2)) / 2;
    }

    /** Moves all three corners. */
    @Override
    public void moveBy(double dx, double dy) {
        super.moveBy(dx, dy);
        x2 += dx;
        y2 += dy;
        x3 += dx;
        y3 += dy;
    }

    /** Scales the corners around the center of the triangle. */
    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        requirePositive(area() * factor * factor, "Triangle area");
        double cx = (x + x2 + x3) / 3;
        double cy = (y + y2 + y3) / 3;
        x = cx + (x - cx) * factor;
        y = cy + (y - cy) * factor;
        x2 = cx + (x2 - cx) * factor;
        y2 = cy + (y2 - cy) * factor;
        x3 = cx + (x3 - cx) * factor;
        y3 = cy + (y3 - cy) * factor;
    }

    @Override
    public double area() {
        return areaOf(x, y, x2, y2, x3, y3);
    }

    @Override
    public ShapeType getType() {
        return ShapeType.TRIANGLE;
    }

    @Override
    public String toFileLine() {
        return buildFileLine(x, y, x2, y2, x3, y3);
    }

    @Override
    public void loadGeometry(double[] values) throws InvalidShapeException {
        requireValues(values, 6);
        requirePositive(areaOf(values[0], values[1], values[2], values[3],
                values[4], values[5]), "Triangle area");
        x = values[0];
        y = values[1];
        x2 = values[2];
        y2 = values[3];
        x3 = values[4];
        y3 = values[5];
    }

    /** The drag marks a box: top corner in the middle, two corners at the bottom. */
    @Override
    public void fitToDrag(double startX, double startY, double endX, double endY)
            throws InvalidShapeException {
        double left = Math.min(startX, endX);
        double right = Math.max(startX, endX);
        double top = Math.min(startY, endY);
        double bottom = Math.max(startY, endY);
        loadGeometry(new double[] {(left + right) / 2, top, left, bottom, right, bottom});
    }
}
