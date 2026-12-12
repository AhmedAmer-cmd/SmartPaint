package smartpaint.interfaces;

import javafx.scene.paint.Color;

/** Something that has a fill color and an outline color. */
public interface Colorable {

    void setFill(Color color);

    void setStroke(Color color);
}
