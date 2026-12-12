package smartpaint.enums;

/** What the mouse does when it is used on the canvas. */
public enum Tool {

    DRAW("Draw"),
    SELECT("Select"),
    MOVE("Move"),
    RECOLOR("Recolor");

    private final String label;

    Tool(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
