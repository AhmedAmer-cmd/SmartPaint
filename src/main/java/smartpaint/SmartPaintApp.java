package smartpaint;
import java.io.File;
import java.util.ArrayList;
import javafx.application.Application;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import smartpaint.enums.ShapeType;
import smartpaint.enums.Tool;
import smartpaint.exceptions.DrawingFileException;
import smartpaint.exceptions.InvalidShapeException;
import smartpaint.exceptions.ShapeNotSelectedException;
import smartpaint.interfaces.Colorable;
import smartpaint.model.Drawing;
import smartpaint.model.TextLabel;
import smartpaint.shapes.Shape;
import smartpaint.utils.DrawingFileManager;

/** The window: builds the user interface and reacts to the user. */
public class SmartPaintApp extends Application {

    /** The code of one event handler. It may throw our checked exceptions. */
    private interface EventAction {
        void run() throws InvalidShapeException, DrawingFileException;
    }

    /** A mouse movement smaller than this counts as a click, not a drag. */
    private static final double CLICK_TOLERANCE = 3;

    private final Drawing drawing = new Drawing();
    private final DrawingFileManager fileManager = new DrawingFileManager();
    private final TextLabel hint = new TextLabel("Drag on the canvas to draw a shape", 0, 0);

    private ShapeType currentType = ShapeType.CIRCLE;
    private Tool currentTool = Tool.DRAW;

    private Stage stage;
    private Canvas canvas;
    private ColorPicker fillPicker;
    private ColorPicker strokePicker;
    private TextField resizeField;
    private Label statusLabel;
    private final ArrayList<ToggleButton> toolButtons = new ArrayList<>();

    // Information about the mouse drag that is happening now
    private double startX;
    private double startY;
    private double lastX;
    private double lastY;
    private boolean drawingShape;
    private boolean movingShape;
    private boolean shapeMoved;
    private Shape preview;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        statusLabel = new Label("Ready");
        statusLabel.getStyleClass().add("status-bar");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setWrapText(true);
        statusLabel.setMinHeight(Region.USE_PREF_SIZE);

        BorderPane root = new BorderPane();
        root.setTop(createToolbar());
        root.setCenter(createCanvasArea());
        root.setBottom(statusLabel);

        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(
                getClass().getResource("/smartpaint/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("SmartPaint");
        stage.setMinWidth(920);
        stage.setMinHeight(480);
        stage.show();
        redraw();
    }

    // ---------------------------------------------------------------
    // Building the user interface
    // ---------------------------------------------------------------

    private VBox createToolbar() {
        HBox chooseRow = new HBox();
        chooseRow.getStyleClass().add("toolbar");

        // One button per shape type, made by looping through the enum
        ToggleGroup shapeGroup = new ToggleGroup();
        chooseRow.getChildren().add(title("Shape:"));
        for (ShapeType type : ShapeType.values()) {
            ToggleButton button = toggle(type.getLabel(), shapeGroup);
            button.setSelected(type == currentType);
            button.setOnAction(event -> runSafely(() -> chooseShape(type, button)));
            chooseRow.getChildren().add(button);
        }

        // One button per tool, made the same way
        ToggleGroup toolGroup = new ToggleGroup();
        chooseRow.getChildren().addAll(new Separator(javafx.geometry.Orientation.VERTICAL),
                title("Tool:"));
        for (Tool tool : Tool.values()) {
            ToggleButton button = toggle(tool.getLabel(), toolGroup);
            button.setSelected(tool == currentTool);
            button.setOnAction(event -> runSafely(() -> chooseTool(tool)));
            toolButtons.add(button);
            chooseRow.getChildren().add(button);
        }

        fillPicker = new ColorPicker(Color.LIGHTSKYBLUE);
        fillPicker.setOnAction(event -> runSafely(this::colorChosen));
        strokePicker = new ColorPicker(Color.BLACK);
        strokePicker.setOnAction(event -> runSafely(this::colorChosen));

        resizeField = new TextField("1.5");
        resizeField.setPrefColumnCount(5);
        resizeField.setOnAction(event -> runSafely(this::resizeSelected));

        Button resizeButton = button("Resize", this::resizeSelected);
        resizeButton.setTooltip(new Tooltip(
                "Resize the selected shape by this factor (0.1 to 10)"));

        HBox editRow = new HBox(title("Fill:"), fillPicker,
                title("Outline:"), strokePicker,
                new Label("Resize factor:"), resizeField, resizeButton,
                new Separator(javafx.geometry.Orientation.VERTICAL),
                button("Delete", this::deleteSelected),
                button("Save", this::saveDrawing),
                button("Open", this::openDrawing));
        editRow.getStyleClass().add("toolbar");

        VBox toolbar = new VBox(chooseRow, editRow);
        toolbar.getStyleClass().add("toolbar-area");
        return toolbar;
    }

    private Label title(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("group-title");
        return label;
    }

    private ToggleButton toggle(String text, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(group);
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }

    private Button button(String text, EventAction action) {
        Button button = new Button(text);
        button.setMinWidth(Region.USE_PREF_SIZE);
        button.setOnAction(event -> runSafely(action));
        return button;
    }

    private Pane createCanvasArea() {
        canvas = new Canvas();
        Pane area = new Pane(canvas);
        area.setMinSize(0, 0);
        area.setPrefSize(1000, 600);

        // The canvas always has the same size as the area around it
        canvas.widthProperty().bind(area.widthProperty());
        canvas.heightProperty().bind(area.heightProperty());
        canvas.widthProperty().addListener((property, oldValue, newValue) -> redraw());
        canvas.heightProperty().addListener((property, oldValue, newValue) -> redraw());

        canvas.setOnMousePressed(event -> runSafely(() -> mousePressed(event)));
        canvas.setOnMouseDragged(event -> runSafely(() -> mouseDragged(event)));
        canvas.setOnMouseReleased(event -> runSafely(() -> mouseReleased(event)));
        return area;
    }

    // ---------------------------------------------------------------
    // Exception handling used by every event handler
    // ---------------------------------------------------------------

    private void runSafely(EventAction action) {
        try {
            action.run();
        } catch (ShapeNotSelectedException e) {          // unchecked
            showError(e.getMessage());
        } catch (NumberFormatException e) {              // unchecked
            showError("Please enter a valid number.");
        } catch (InvalidShapeException e) {              // checked
            showError(e.getMessage());
        } catch (DrawingFileException e) {               // checked, chained
            showError(e.getMessage() + " (cause: " + describe(e.getCause()) + ")");
        } catch (RuntimeException e) {                   // anything unexpected
            showError("Unexpected problem: " + describe(e));
            e.printStackTrace();
        } finally {
            setCursor(Cursor.DEFAULT);
            redraw();
        }
    }

    private String describe(Throwable error) {
        return error.getClass().getSimpleName() + ": " + error.getMessage();
    }

    private void showStatus(String message) {
        statusLabel.getStyleClass().remove("status-error");
        statusLabel.setText(message);
    }

    private void showError(String message) {
        showStatus("Error: " + message);
        statusLabel.getStyleClass().add("status-error");
    }

    private void setCursor(Cursor cursor) {
        if (stage.getScene() != null) {
            stage.getScene().setCursor(cursor);
        }
    }

    // ---------------------------------------------------------------
    // Toolbar actions
    // ---------------------------------------------------------------

    private void chooseShape(ShapeType type, ToggleButton button) {
        currentType = type;
        button.setSelected(true);   // clicking again must not switch it off
        // Choosing a shape means the user wants to draw it
        currentTool = Tool.DRAW;
        toolButtons.get(Tool.DRAW.ordinal()).setSelected(true);
        showStatus(type.getLabel() + " chosen - drag on the canvas to draw it");
    }

    private void chooseTool(Tool tool) {
        currentTool = tool;
        toolButtons.get(tool.ordinal()).setSelected(true);
        showStatus(tool.getLabel() + " tool active");
    }

    private void colorChosen() {
        Shape selected = drawing.getSelected();
        if (currentTool == Tool.RECOLOR && selected != null) {
            applyColors(selected);
            showStatus("Shape recolored successfully");
        } else {
            showStatus("Color chosen");
        }
    }

    /** Works for anything Colorable: shapes and text labels. */
    private void applyColors(Colorable item) {
        item.setFill(fillPicker.getValue());
        item.setStroke(strokePicker.getValue());
    }

    /** Used by the Resize button and by the Enter key in the factor field. */
    private void resizeSelected() throws InvalidShapeException {
        Shape selected = drawing.getSelected();
        if (selected == null) {
            throw new ShapeNotSelectedException("Please select a shape first.");
        }
        // parseDouble throws NumberFormatException for text such as "abc"
        double factor = Double.parseDouble(resizeField.getText().trim());
        selected.resize(factor);
        showStatus("Shape resized successfully.");
    }

    private void deleteSelected() {
        drawing.remove(drawing.requireSelected());
        showStatus("Shape deleted successfully");
    }

    private void saveDrawing() throws DrawingFileException {
        FileChooser chooser = createFileChooser("Save Drawing");
        chooser.setInitialFileName("drawing.txt");
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            showStatus("Save cancelled");
            return;
        }
        setCursor(Cursor.WAIT);
        fileManager.save(drawing, file);
        showStatus("Drawing saved successfully: " + file.getName());
    }

    private void openDrawing() throws DrawingFileException {
        File file = createFileChooser("Open Drawing").showOpenDialog(stage);
        if (file == null) {
            showStatus("Open cancelled");
            return;
        }
        setCursor(Cursor.WAIT);
        DrawingFileManager.LoadResult result = fileManager.load(file);
        int loaded = result.getShapes().size();
        ArrayList<DrawingFileException> errors = result.getErrors();

        // A file with nothing readable in it must not wipe the current drawing
        if (loaded > 0 || errors.isEmpty()) {
            drawing.clear();
            for (Shape shape : result.getShapes().getAll()) {
                drawing.add(shape);
            }
        }

        if (errors.isEmpty()) {
            showStatus("Drawing opened successfully: " + file.getName());
            return;
        }
        StringBuilder message = new StringBuilder("Opened " + loaded + " shape(s), skipped "
                + errors.size() + " invalid line(s).");
        for (int i = 0; i < errors.size() && i < 4; i++) {
            DrawingFileException error = errors.get(i);
            message.append("  [").append(error.getMessage()).append(" - ")
                    .append(error.getCause().getClass().getSimpleName()).append(']');
        }
        if (errors.size() > 4) {
            message.append("  ... and more, up to ")
                    .append(errors.get(errors.size() - 1).getMessage());
        }
        showError(message.toString());
    }

    private FileChooser createFileChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text files", "*.txt"));
        return chooser;
    }

    // ---------------------------------------------------------------
    // Mouse actions on the canvas
    // ---------------------------------------------------------------

    private void mousePressed(MouseEvent event) throws InvalidShapeException {
        drawingShape = false;
        movingShape = false;
        shapeMoved = false;
        preview = null;
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        startX = event.getX();
        startY = event.getY();
        lastX = startX;
        lastY = startY;

        if (currentTool == Tool.DRAW) {
            drawing.deselectAll();
            drawingShape = true;
            return;
        }

        // All other tools work on an existing shape
        Shape clicked = drawing.findShapeAt(startX, startY);
        if (clicked != null) {
            drawing.select(clicked);
        }

        // The Resize tool only selects; the Resize button does the resizing
    if (currentTool == Tool.SELECT) {
    if (clicked == null) {
                drawing.deselectAll();
                showStatus("No shape at this point");
            } else {
                showStatus("Shape selected: " + clicked);
            }
        } else if (currentTool == Tool.MOVE) {
            drawing.requireSelected();
            movingShape = clicked != null;
            showStatus(movingShape ? "Shape selected" : "Start dragging on a shape to move it");
        } else if (currentTool == Tool.RECOLOR) {
            applyColors(drawing.requireSelected());
            showStatus("Shape recolored successfully");
        }
    }

    private void mouseDragged(MouseEvent event) throws InvalidShapeException {
        double x = event.getX();
        double y = event.getY();
        if (drawingShape && !isClick(x, y)) {
            preview = null;
            preview = createShape(x, y);
            showStatus("Drawing " + currentType.getLabel() + "...");
        } else if (movingShape) {
            drawing.requireSelected().moveBy(x - lastX, y - lastY);
            shapeMoved = true;
            lastX = x;
            lastY = y;
        }
    }

    private void mouseReleased(MouseEvent event) throws InvalidShapeException {
        preview = null;
        if (drawingShape) {
            drawingShape = false;
            drawing.add(createShape(event.getX(), event.getY()));
            showStatus(currentType.getLabel() + " created successfully");
        } else if (shapeMoved) {
            showStatus("Shape moved successfully");
        }
        movingShape = false;
        shapeMoved = false;
    }

    private boolean isClick(double x, double y) {
        return Math.abs(x - startX) < CLICK_TOLERANCE && Math.abs(y - startY) < CLICK_TOLERANCE;
    }

    /** A click gives a default size; a drag gives the dragged size. */
    private Shape createShape(double endX, double endY) throws InvalidShapeException {
        Shape shape = currentType.create(startX, startY);
        if (!isClick(endX, endY)) {
            shape.fitToDrag(startX, startY, endX, endY);
        }
        applyColors(shape);
        return shape;
    }

    // ---------------------------------------------------------------
    // Painting the canvas
    // ---------------------------------------------------------------

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        ArrayList<Shape> shapes = drawing.getShapes();
        if (preview != null) {
            shapes.add(preview);
        }

        // Polymorphism: one loop draws every kind of shape
        for (Shape shape : shapes) {
            shape.draw(gc);
        }

        if (shapes.isEmpty()) {
            hint.moveBy(canvas.getWidth() / 2 - hint.getX(),
                    canvas.getHeight() / 2 - hint.getY());
            hint.draw(gc);
        }
    }
}
