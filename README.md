# Matrix Multiplication Visualizer

A Swing-based step-by-step matrix multiplication visualizer with a dark Gemini-inspired UI, sound effects, and an interactive tutorial overlay.

## Build & Run

```bash
# Compile
javac -d out src/*.java

# Run
java -cp out MatrixMultiplicationApp

# Build executable JAR
jar cfm MatrixMultiplicationVisualizer.jar MANIFEST.MF -C out .
# Then: java -jar MatrixMultiplicationVisualizer.jar
```

**MANIFEST.MF** contents:
```
Manifest-Version: 1.0
Main-Class: MatrixMultiplicationApp
```

## Requirements

- Java 11+ (tested on OpenJDK 24)
- No external dependencies

## Project Structure

```
src/
  MatrixMultiplicationApp.java   — Main window, card layout, navigation
  LandingPage.java               — Matrix input with drag-pill resize
  ProcessPage.java               — Step-by-step multiplication viz + sound
  ResultPage.java                — Result display with gradient cells
  MatrixGridPanel.java           — Editable grid with highlight + resize
  MatrixContext.java              — Shared matrix state
  Theme.java                     — Colors, fonts, component factories
  TutorialOverlay.java           — Spotlight-style tutorial overlay
  SoundEffects.java              — Synthesised tone effects (no audio files)
```

## Knowledge Graph

The `graphify-out/` directory contains an auto-generated knowledge graph:

- **graph.html** — interactive visualisation, open in any browser
- **graph.json** — raw graph data (173 nodes, 335 edges, 8 communities)
- **GRAPH_REPORT.md** — audit report with god nodes and community analysis

Rebuild the graph after code changes:
```bash
pip install graphifyy
graphify .
```
