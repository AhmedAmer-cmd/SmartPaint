package smartpaint.model;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import smartpaint.interfaces.Colorable;
import smartpaint.interfaces.Movable;

/**
 * A piece of text on the canvas. It is NOT a Shape, but it can still be
 * moved and colored because it implements the same interfaces.
 */
public class TextLabel implements Movable, Colorable {

    private final String text;
    private double x;
    private double y;
    private Color fillColor = Color.GRAY;
    private Color strokeColor = Color.TRANSPARENT;

    public TextLabel(String text, double x, double y) {
        this.text = text;
        this.x = x;
        this.y = y;
    }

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

    /** Draws the text centered on (x, y). */
    public void draw(GraphicsContext gc) {
        gc.setFont(Font.font(18));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setFill(fillColor);
        gc.fillText(text, x, y);
        gc.setStroke(strokeColor);
        gc.setLineWidth(0.5);
        gc.strokeText(text, x, y);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
