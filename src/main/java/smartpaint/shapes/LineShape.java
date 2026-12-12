package smartpaint.shapes;

import javafx.scene.canvas.GraphicsContext;
import smartpaint.enums.ShapeType;
import smartpaint.exceptions.InvalidShapeException;

/** A straight line. (x, y) is the start point. */
public class LineShape extends Shape {

    /** How close (in pixels) a click must be to select the line. */
    private static final double CLICK_DISTANCE = 6;

    private double endX;
    private double endY;

    public LineShape(double startX, double startY, double endX, double endY)
            throws InvalidShapeException {
        super(startX, startY);
        requirePositive(Math.hypot(endX - startX, endY - startY), "Line length");
        this.endX = endX;
        this.endY = endY;
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        gc.strokeLine(x, y, endX, endY);
        drawSelection(gc, Math.min(x, endX), Math.min(y, endY),
                Math.max(x, endX), Math.max(y, endY));
    }

    /** True if the distance from the point to the line is small. */
    @Override
    public boolean contains(double px, double py) {
        double dx = endX - x;
        double dy = endY - y;
        // t says where the closest point is: 0 = start, 1 = end
        double t = ((px - x) * dx + (py - y) * dy) / (dx * dx + dy * dy);
        t = Math.max(0, Math.min(1, t));
        double distance = Math.hypot(px - (x + t * dx), py - (y + t * dy));
        return distance <= Math.max(CLICK_DISTANCE, strokeWidth / 2);
    }

    /** Moves both end points. */
    @Override
    public void moveBy(double dx, double dy) {
        super.moveBy(dx, dy);
        endX += dx;
        endY += dy;
    }

    /** Makes the line longer or shorter around its middle point. */
    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        requirePositive(Math.hypot(endX - x, endY - y) * factor, "Line length");
        double middleX = (x + endX) / 2;
        double middleY = (y + endY) / 2;
        x = middleX + (x - middleX) * factor;
        y = middleY + (y - middleY) * factor;
        endX = middleX + (endX - middleX) * factor;
        endY = middleY + (endY - middleY) * factor;
    }

    /** A line has no inside, so its area is zero. */
    @Override
    public double area() {
        return 0;
    }

    @Override
    public ShapeType getType() {
        return ShapeType.LINE;
    }

    @Override
    public String toFileLine() {
        return buildFileLine(x, y, endX, endY);
    }

    @Override
    public void loadGeometry(double[] values) throws InvalidShapeException {
        requireValues(values, 4);
        requirePositive(Math.hypot(values[2] - values[0], values[3] - values[1]),
                "Line length");
        x = values[0];
        y = values[1];
        endX = values[2];
        endY = values[3];
    }

    @Override
    public void fitToDrag(double startX, double startY, double newEndX, double newEndY)
            throws InvalidShapeException {
        loadGeometry(new double[] {startX, startY, newEndX, newEndY});
    }

    public double getEndX() {
        return endX;
    }

    public double getEndY() {
        return endY;
    }
}
