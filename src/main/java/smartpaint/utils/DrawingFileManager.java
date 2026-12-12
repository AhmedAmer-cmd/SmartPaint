package smartpaint.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import javafx.scene.paint.Color;
import smartpaint.enums.ShapeType;
import smartpaint.exceptions.DrawingFileException;
import smartpaint.exceptions.InvalidShapeException;
import smartpaint.model.Drawing;
import smartpaint.model.Layer;
import smartpaint.shapes.Shape;

/** Saves drawings to text files and reads them back (one shape per line). */
public class DrawingFileManager {

    /** What load() returns: the good shapes and a message for each bad line. */
    public static class LoadResult {

        private final Layer<Shape> shapes = new Layer<>();
        private final ArrayList<DrawingFileException> errors = new ArrayList<>();

        public Layer<Shape> getShapes() {
            return shapes;
        }

        public ArrayList<DrawingFileException> getErrors() {
            return errors;
        }
    }

    public void save(Drawing drawing, File file) throws DrawingFileException {
        // try-with-resources closes the writer even if something goes wrong
        try (PrintWriter writer = new PrintWriter(file, StandardCharsets.UTF_8)) {
            for (Shape shape : drawing.getShapes()) {
                writer.println(shape.toFileLine());
            }
            // PrintWriter does not throw while writing, so we have to ask
            if (writer.checkError()) {
                throw new IOException("Writing to the file failed");
            }
        } catch (IOException e) {
            throw new DrawingFileException("Could not save " + file.getName(), e);
        }
    }

    public LoadResult load(File file) throws DrawingFileException {
        LoadResult result = new LoadResult();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                // Some editors (Notepad) put an invisible mark at the start of a file
                line = line.replace("﻿", "").trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    result.shapes.add(parseLine(line, lineNumber));
                } catch (DrawingFileException e) {
                    // Remember the bad line and carry on with the next one
                    result.errors.add(e);
                }
            }
        } catch (IOException e) {
            throw new DrawingFileException("Could not open " + file.getName(), e);
        }
        return result;
    }

    /** Turns one line of text back into a shape. */
    public Shape parseLine(String line, int lineNumber) throws DrawingFileException {
        try {
            String[] parts = line.split(";", -1);
            if (parts.length < 4) {
                throw new InvalidShapeException("The line is incomplete");
            }
            int n = parts.length;

            // valueOf finds the enum constant, and the constant creates the shape
            Shape shape = ShapeType.valueOf(parts[0].trim()).create(0, 0);

            double[] geometry = new double[n - 4];
            for (int i = 0; i < geometry.length; i++) {
                geometry[i] = Double.parseDouble(parts[i + 1]);
            }
            shape.loadGeometry(geometry);
            shape.setFill(Color.web(parts[n - 3].trim()));
            shape.setStroke(Color.web(parts[n - 2].trim()));
            shape.setStrokeWidth(Double.parseDouble(parts[n - 1]));
            return shape;
        } catch (NumberFormatException e) {
            // Must be before IllegalArgumentException (its parent class)
            throw new DrawingFileException("Line " + lineNumber + ": invalid number", e);
        } catch (IllegalArgumentException e) {
            throw new DrawingFileException(
                    "Line " + lineNumber + ": unknown shape type or color", e);
        } catch (InvalidShapeException e) {
            throw new DrawingFileException(
                    "Line " + lineNumber + ": " + e.getMessage(), e);
        }
    }
}
