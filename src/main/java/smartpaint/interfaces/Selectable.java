package smartpaint.interfaces;

/** Something that the user can select and deselect. */
public interface Selectable {

    void select();

    void deselect();

    boolean isSelected();
}
