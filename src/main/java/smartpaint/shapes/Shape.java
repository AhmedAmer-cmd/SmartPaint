package smartpaint.shapes;

import java.util.Locale;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import smartpaint.enums.ShapeType;
import smartpaint.exceptions.InvalidShapeException;
import smartpaint.interfaces.Colorable;
import smartpaint.interfaces.Movable;
import smartpaint.interfaces.Resizable;
import smartpaint.interfaces.Selectable;

/**
 * Parent class of every shape. It holds the data and behaviour that all
 * shapes share. Behaviour that differs between shapes is abstract.
 */
public abstract class Shape implements Movable, Resizable, Colorable, Selectable {

    public static final double MIN_FACTOR = 0.1;
    public static final double MAX_FACTOR = 10.0;

    private static int nextId = 1;

    protected int id;
    protected double x;
    protected double y;
    protected Color fillColor;
    protected Color strokeColor;
    protected double strokeWidth;
    protected boolean selected;

    protected Shape(double x, double y) {
        this.id = nextId++;
        this.x = x;
        this.y = y;
        this.fillColor = Color.LIGHTSKYBLUE;
        this.strokeColor = Color.BLACK;
        this.strokeWidth = 2;
        this.selected = false;
    }

    // ----- abstract methods: every subclass has its own version -----

    /** Draws the shape on the canvas. */
    public abstract void draw(GraphicsContext gc);

    /** Returns true if the point (px, py) is on the shape. */
    public abstract boolean contains(double px, double py);

    /** Makes the shape bigger or smaller. */
    @Override
    public abstract void resize(double factor) throws InvalidShapeException;

    /** Returns the area of the shape. */
    public abstract double area();

    /** Returns the enum constant for this shape. */
    public abstract ShapeType getType();

    /** Returns the text line that is written to the drawing file. */
    public abstract String toFileLine();

    /** Restores position and size from the numbers read from a file. */
    public abstract void loadGeometry(double[] values) throws InvalidShapeException;

    /** Sets position and size from a mouse drag (start point to end point). */
    public abstract void fitToDrag(double startX, double startY, double endX, double endY)
            throws InvalidShapeException;

    // ----- common concrete methods -----

    @Override
    public void moveBy(double dx, double dy) {
        x += dx;
        y += dy;
    }

    @Override
    public void setFill(Color color) {
        fillColor = color;
    }

    @Override
    public void setStroke(Color color) {
        strokeColor = color;
    }

    @Override
    public void select() {
        selected = true;
    }

    @Override
    public void deselect() {
        selected = false;
    }

    @Override
    public boolean isSelected() {
        return selected;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s #%d at (%.1f, %.1f), area %.1f",
                getType().getLabel(), id, x, y, area());
    }

    // ----- getters and setters -----

    public int getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Color getFillColor() {
        return fillColor;
    }

    public Color getStrokeColor() {
        return strokeColor;
    }

    public double getStrokeWidth() {
        return strokeWidth;
    }

    public void setStrokeWidth(double width) throws InvalidShapeException {
        requirePositive(width, "Outline width");
        strokeWidth = width;
    }

    // ----- helper methods used by the subclasses -----

    /** Throws an exception if a size is zero, negative or not a real number. */
    protected static void requirePositive(double value, String name)
            throws InvalidShapeException {
        if (!(value > 0) || Double.isInfinite(value)) {
            throw new InvalidShapeException(name + " must be greater than zero");
        }
    }

    /** Throws an exception if the resize factor is outside 0.1 to 10. */
    protected static void checkFactor(double factor) throws InvalidShapeException {
        // Written with "!" so that NaN ("not a number") is rejected too
        if (!(factor >= MIN_FACTOR && factor <= MAX_FACTOR)) {
            throw new InvalidShapeException("Resize factor must be between 0.1 and 10.");
        }
    }

    /** Checks that a file line has the right count of real numbers. */
    protected static void requireValues(double[] values, int count)
            throws InvalidShapeException {
        if (values.length != count) {
            throw new InvalidShapeException("Expected " + count
                    + " position/size values but found " + values.length);
        }
        for (double value : values) {
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new InvalidShapeException("Position/size values must be real numbers");
            }
        }
    }

    /** Applies this shape's colors and outline width before drawing. */
    protected void applyStyle(GraphicsContext gc) {
        gc.setFill(fillColor);
        gc.setStroke(strokeColor);
        gc.setLineWidth(strokeWidth);
        gc.setLineDashes();
    }

    /** Draws a blue dashed box around a selected shape. */
    protected void drawSelection(GraphicsContext gc, double minX, double minY,
            double maxX, double maxY) {
        if (!selected) {
            return;
        }
        double pad = strokeWidth / 2 + 4;
        double left = minX - pad;
        double top = minY - pad;
        double width = maxX - minX + 2 * pad;
        double height = maxY - minY + 2 * pad;

        gc.setStroke(Color.DODGERBLUE);
        gc.setLineWidth(1.5);
        gc.setLineDashes(6, 4);
        gc.strokeRect(left, top, width, height);
        gc.setLineDashes();

        gc.setFill(Color.DODGERBLUE);
        for (double cornerX : new double[] {left, left + width}) {
            for (double cornerY : new double[] {top, top + height}) {
                gc.fillRect(cornerX - 3, cornerY - 3, 6, 6);
            }
        }
    }

    /** Builds "TYPE;numbers...;fill;outline;width". */
    protected String buildFileLine(double... geometry) {
        StringBuilder line = new StringBuilder(getType().name());
        for (double value : geometry) {
            line.append(';').append(formatNumber(value));
        }
        line.append(';').append(toHex(fillColor));
        line.append(';').append(toHex(strokeColor));
        line.append(';').append(formatNumber(strokeWidth));
        return line.toString();
    }

    /** Writes 120.0 as "120" and keeps decimals only when they are needed. */
    private static String formatNumber(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }

    /** Converts a color to #RRGGBB, or #RRGGBBAA if it is see-through. */
    private static String toHex(Color color) {
        String hex = String.format("#%02X%02X%02X",
                Math.round(color.getRed() * 255),
                Math.round(color.getGreen() * 255),
                Math.round(color.getBlue() * 255));
        if (color.getOpacity() < 1) {
            hex += String.format("%02X", Math.round(color.getOpacity() * 255));
        }
        return hex;
    }
}
