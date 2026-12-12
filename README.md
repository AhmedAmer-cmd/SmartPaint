# SmartPaint

JavaFX drawing application for Java Programming II, Assignment 2.

## Requirements
- JDK 17 or later
- Maven 3.8+ (IntelliJ and NetBeans include their own)
- Internet access for the first build (Maven downloads JavaFX)

## Run
**Command line** (in the folder that contains `pom.xml`):

    mvn clean javafx:run

**IntelliJ IDEA:** File > Open > select `pom.xml` > Open as Project. Wait for Maven to
load, then in the Maven panel run Plugins > javafx > javafx:run.

**NetBeans:** File > Open Project > select the SmartPaint folder. Right-click > Run.
If NetBeans reports missing JavaFX components, use Run Maven > Goals: `clean javafx:run`.

**Tests and generics demo:**

    mvn test
    mvn compile exec:java -Dexec.mainClass=smartpaint.model.LayerDemo

## How to use
1. Pick a shape and drag on the canvas (a single click gives a default size).
2. **Select**: click a shape. **Move**: drag a shape.
3. **Resize**: click a shape (Select or Resize tool), type a factor (0.1 to 10), then click the
   **Resize** button (or press Enter). The shape stays selected, so you can resize it again.
4. **Recolor**: choose colors, then click a shape.
5. **Delete** removes the selected shape. **Save** / **Open** use text files.

Try `sample-drawings/classroom.txt` and `sample-drawings/damaged.txt`.

## Screenshots for the assignment
Follow the test cases TC01 to TC19 in the report (section 15) in order. After each one,
capture the window: Windows `Win+Shift+S`, macOS `Cmd+Shift+4` then Space, Linux `PrtScn`.
Name the files `TC01.png`, `TC02.png`, ... and replace the pictures in section 16.
For TC15, open any non-text file (choose "All files", or copy a picture and rename it to .txt).

## Create the ZIP file
Delete the `target` folder (or run `mvn clean`), then:
- Windows: right-click the SmartPaint folder > Send to / Compress to > ZIP file
- macOS: right-click > Compress
- Linux: `zip -r SmartPaint.zip SmartPaint -x "*/target/*"`

## Contents
- `src/main/java/smartpaint` - application code
- `src/test/java/smartpaint` - automatic tests
- `docs/SmartPaint_Report.docx` - report (class responsibilities, test plan, criteria checklist)
- `docs/SmartPaint-UML.puml`, `.png`, `.svg` - class diagram
- `docs/screenshots` - screenshots from the test run
- `docs/ellipse-change.diff` - everything that changed to add the fifth shape
  (`shapes/EllipseShape.java` new, `enums/ShapeType.java` edited)

## Criteria checklist
| Code | Implementation | Report section |
|---|---|---|
| P5 | Shape.java, interfaces/, enums/ | 8 |
| P6 | Shape.java, shapes/, enums/, Drawing.java | 9 |
| M3 | TextLabel.java, Layer.java, SmartPaintApp.java | 10 |
| D3 | EllipseShape.java, ShapeType.java | 11 |
| P7 | SmartPaintApp.runSafely, exceptions/ | 12 |
| P8 | SmartPaintApp.java, Shape.java, DrawingFileManager.java | 13 |
| M4 | exceptions/, DrawingFileManager.java | 14 |
| D4 | SmartPaintTest.java, DrawingFileManager.java | 15, 16 |

## What has been verified
Compiled with `javac --release 17` and run on Linux (JDK 21, JavaFX 11.0.11):
11 JUnit tests passed, and 19 GUI cases passed using scripted mouse and keyboard input. **The Maven build itself
(JavaFX 21.0.5) has not been run**, so run `mvn clean test javafx:run` once on your computer.
On Windows and macOS the program has not been run.
