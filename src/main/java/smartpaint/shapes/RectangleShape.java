package smartpaint.shapes;

import javafx.scene.canvas.GraphicsContext;
import smartpaint.enums.ShapeType;
import smartpaint.exceptions.InvalidShapeException;

/** A rectangle. (x, y) is the top-left corner. */
public class RectangleShape extends Shape {

    private double width;
    private double height;

    public RectangleShape(double x, double y, double width, double height)
            throws InvalidShapeException {
        super(x, y);
        requirePositive(width, "Rectangle width");
        requirePositive(height, "Rectangle height");
        this.width = width;
        this.height = height;
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        gc.fillRect(x, y, width, height);
        gc.strokeRect(x, y, width, height);
        drawSelection(gc, x, y, x + width, y + height);
    }

    @Override
    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    /** Resizes around the middle, so the rectangle stays in place. */
    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        double newWidth = width * factor;
        double newHeight = height * factor;
        requirePositive(newWidth, "Rectangle width");
        requirePositive(newHeight, "Rectangle height");
        x -= (newWidth - width) / 2;
        y -= (newHeight - height) / 2;
        width = newWidth;
        height = newHeight;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public ShapeType getType() {
        return ShapeType.RECTANGLE;
    }

    @Override
    public String toFileLine() {
        return buildFileLine(x, y, width, height);
    }

    @Override
    public void loadGeometry(double[] values) throws InvalidShapeException {
        requireValues(values, 4);
        requirePositive(values[2], "Rectangle width");
        requirePositive(values[3], "Rectangle height");
        x = values[0];
        y = values[1];
        width = values[2];
        height = values[3];
    }

    /** The drag goes from one corner to the opposite corner. */
    @Override
    public void fitToDrag(double startX, double startY, double endX, double endY)
            throws InvalidShapeException {
        loadGeometry(new double[] {Math.min(startX, endX), Math.min(startY, endY),
            Math.abs(endX - startX), Math.abs(endY - startY)});
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
