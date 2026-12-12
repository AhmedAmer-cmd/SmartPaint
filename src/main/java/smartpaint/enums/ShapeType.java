package smartpaint.enums;

import smartpaint.exceptions.InvalidShapeException;
import smartpaint.shapes.CircleShape;
import smartpaint.shapes.EllipseShape;
import smartpaint.shapes.LineShape;
import smartpaint.shapes.RectangleShape;
import smartpaint.shapes.Shape;
import smartpaint.shapes.TriangleShape;

/**
 * The kinds of shapes. Each constant knows its label and how to create
 * a new shape of its own kind, so no if/switch is needed anywhere else.
 */
public enum ShapeType {

    CIRCLE("Circle") {
        @Override
        public Shape create(double x, double y) throws InvalidShapeException {
            return new CircleShape(x, y, 40);
        }
    },
    RECTANGLE("Rectangle") {
        @Override
        public Shape create(double x, double y) throws InvalidShapeException {
            return new RectangleShape(x, y, 100, 60);
        }
    },
    LINE("Line") {
        @Override
        public Shape create(double x, double y) throws InvalidShapeException {
            return new LineShape(x, y, x + 100, y);
        }
    },
    TRIANGLE("Triangle") {
        @Override
        public Shape create(double x, double y) throws InvalidShapeException {
            return new TriangleShape(x, y, x - 50, y + 80, x + 50, y + 80);
        }
    },
    ELLIPSE("Ellipse") {
        @Override
        public Shape create(double x, double y) throws InvalidShapeException {
            return new EllipseShape(x, y, 60, 35);
        }
    };

    private final String label;

    ShapeType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Creates a new shape at (x, y) with a default size and default colors. */
    public abstract Shape create(double x, double y) throws InvalidShapeException;
}
