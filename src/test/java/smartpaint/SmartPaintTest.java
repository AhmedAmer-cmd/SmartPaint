package smartpaint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import smartpaint.enums.ShapeType;
import smartpaint.exceptions.DrawingFileException;
import smartpaint.exceptions.InvalidShapeException;
import smartpaint.exceptions.ShapeNotSelectedException;
import smartpaint.model.Drawing;
import smartpaint.shapes.CircleShape;
import smartpaint.shapes.LineShape;
import smartpaint.shapes.RectangleShape;
import smartpaint.shapes.Shape;
import smartpaint.utils.DrawingFileManager;

/** Automatic tests for the parts of SmartPaint that do not need a window. */
class SmartPaintTest {

    private final DrawingFileManager files = new DrawingFileManager();

    @Test
    void everyShapeTypeCreatesItsOwnShape() throws InvalidShapeException {
        for (ShapeType type : ShapeType.values()) {
            Shape shape = type.create(100, 100);
            assertEquals(type, shape.getType());
        }
    }

    @Test
    void everyShapeCanBeClickedAndMoved() throws InvalidShapeException {
        for (ShapeType type : ShapeType.values()) {
            Shape shape = type.create(200, 200);
            // a point that is on each default shape
            double px = 205;
            double py = type == ShapeType.LINE ? 200 : 210;
            assertTrue(shape.contains(px, py), type + " should contain the point");
            shape.moveBy(300, 0);
            assertFalse(shape.contains(px, py), type + " should have moved away");
            assertTrue(shape.contains(px + 300, py), type + " should be at the new place");
        }
    }

    @Test
    void resizeChangesAreaBySquareOfFactor() throws InvalidShapeException {
        for (ShapeType type : ShapeType.values()) {
            Shape shape = type.create(100, 100);
            double before = shape.area();
            shape.resize(2);
            assertEquals(before * 4, shape.area(), 1e-6, type.toString());
        }
    }

    @Test
    void badResizeFactorsAreRejected() throws InvalidShapeException {
        for (ShapeType type : ShapeType.values()) {
            Shape shape = type.create(100, 100);
            String before = shape.toFileLine();
            double[] bad = {0, -1, 0.09, 10.01, Double.NaN, Double.POSITIVE_INFINITY};
            for (double factor : bad) {
                assertThrows(InvalidShapeException.class, () -> shape.resize(factor));
            }
            assertEquals(before, shape.toFileLine(), "shape must not change");
            shape.resize(0.1);
            shape.resize(10);
        }
    }

    @Test
    void zeroAndNegativeSizesAreRejected() {
        assertThrows(InvalidShapeException.class, () -> new CircleShape(0, 0, 0));
        assertThrows(InvalidShapeException.class, () -> new RectangleShape(0, 0, -5, 10));
        assertThrows(InvalidShapeException.class, () -> new LineShape(3, 3, 3, 3));
    }

    @Test
    void topMostShapeIsFoundFirst() throws InvalidShapeException {
        Drawing drawing = new Drawing();
        Shape bottom = new CircleShape(50, 50, 30);
        Shape top = new CircleShape(60, 50, 30);
        drawing.add(bottom);
        drawing.add(top);
        assertSame(top, drawing.findShapeAt(55, 50));
        assertNull(drawing.findShapeAt(500, 500));
        assertThrows(ShapeNotSelectedException.class, drawing::requireSelected);
    }

    @Test
    void circleLineUsesRequiredFormat() throws InvalidShapeException {
        Shape circle = new CircleShape(120, 80, 40);
        circle.setFill(Color.web("#FF0000"));
        circle.setStroke(Color.BLACK);
        assertEquals("CIRCLE;120;80;40;#FF0000;#000000;2", circle.toFileLine());
    }

    @Test
    void saveAndOpenKeepsShapesOrderAndColors(@TempDir Path folder) throws Exception {
        Drawing drawing = new Drawing();
        for (ShapeType type : ShapeType.values()) {
            Shape shape = type.create(123.5, 87.25);
            shape.setFill(Color.web("#12AB34", 0.5));
            shape.setStroke(Color.web("#FEDCBA"));
            drawing.add(shape);
        }
        File file = folder.resolve("all.txt").toFile();
        files.save(drawing, file);
        DrawingFileManager.LoadResult result = files.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(drawing.getShapes().size(), result.getShapes().size());
        for (int i = 0; i < result.getShapes().size(); i++) {
            assertEquals(drawing.getShapes().get(i).toFileLine(),
                    result.getShapes().get(i).toFileLine());
        }
    }

    @Test
    void badLinesAreReportedWithLineNumberAndCause(@TempDir Path folder) throws Exception {
        String text = "CIRCLE;120;80;40;#FF0000;#000000;2\n"
                + "CIRCLE;abc;80;40;#FF0000;#000000;2\n"
                + "HEXAGON;1;2;3;#FF0000;#000000;2\n"
                + "RECTANGLE;1;2;-3;4;#FF0000;#000000;2\n"
                + "CIRCLE;1;2;3;red?;#000000;2\n"
                + "CIRCLE;1;2\n"
                + "LINE;0;0;10;10;#FF0000;#000000;2\n";
        Path file = folder.resolve("damaged.txt");
        Files.writeString(file, text, StandardCharsets.UTF_8);

        DrawingFileManager.LoadResult result = files.load(file.toFile());

        assertEquals(2, result.getShapes().size());
        assertEquals(5, result.getErrors().size());
        for (int i = 0; i < 5; i++) {
            DrawingFileException error = result.getErrors().get(i);
            assertTrue(error.getMessage().startsWith("Line " + (i + 2) + ":"));
            assertTrue(error.getCause() != null);
        }
        assertInstanceOf(NumberFormatException.class, result.getErrors().get(0).getCause());
    }

    @Test
    void missingFileGivesChainedIoException(@TempDir Path folder) {
        File missing = folder.resolve("nothing.txt").toFile();
        DrawingFileException error =
                assertThrows(DrawingFileException.class, () -> files.load(missing));
        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void savingToAFolderGivesChainedIoException(@TempDir Path folder) {
        DrawingFileException error = assertThrows(DrawingFileException.class,
                () -> files.save(new Drawing(), folder.toFile()));
        assertInstanceOf(IOException.class, error.getCause());
    }
}
