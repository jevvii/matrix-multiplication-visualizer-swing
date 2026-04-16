import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;
import java.awt.geom.RoundRectangle2D;

/**
 * Editable, highlightable matrix grid with rounded cells and
 * optional drag-pill resize handles (max 8 rows/cols).
 */
public class MatrixGridPanel extends JPanel {

    // --- props ---
    private String title;
    private int[][] matrix;
    private Consumer<int[][]> onChange;
    private BiConsumer<Integer, Integer> onResize;
    private Set<Point> highlightedCells = new HashSet<>();
    private Color highlightColor = Theme.CELL_HL_A_BG;
    private Color highlightBorderColor = Theme.CELL_HL_A_BORDER;
    private boolean canResize = true;
    private boolean showTitle = true;
    private boolean isEditable = true;

    // internal grid of rounded text fields
    private Theme.RoundCellField[][] fields;
    private JPanel gridPanel;

    // drag-pill state
    private boolean draggingRow = false;
    private boolean draggingCol = false;
    private int dragStartY, dragStartX, dragStartRows, dragStartCols;

    public interface Consumer<T> { void accept(T t); }
    public interface BiConsumer<A, B> { void accept(A a, B b); }

    public MatrixGridPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
    }

    // --- configuration (call before rebuild) ---

    public MatrixGridPanel title(String t) { this.title = t; return this; }
    public MatrixGridPanel matrix(int[][] m) { this.matrix = MatrixContext.deepCopy(m); return this; }
    public MatrixGridPanel onChange(Consumer<int[][]> c) { this.onChange = c; return this; }
    public MatrixGridPanel onResize(BiConsumer<Integer, Integer> c) { this.onResize = c; return this; }
    public MatrixGridPanel highlightedCells(Set<Point> h) { this.highlightedCells = h != null ? h : new HashSet<>(); return this; }
    public MatrixGridPanel highlightColor(Color c) { this.highlightColor = c; return this; }
    public MatrixGridPanel highlightBorderColor(Color c) { this.highlightBorderColor = c; return this; }
    public MatrixGridPanel canResize(boolean v) { this.canResize = v; return this; }
    public MatrixGridPanel showTitle(boolean v) { this.showTitle = v; return this; }
    public MatrixGridPanel isEditable(boolean v) { this.isEditable = v; return this; }

    /**
     * Rebuilds the entire panel from current props.
     */
    public void rebuild() {
        removeAll();

        int rows = matrix.length;
        int cols = matrix[0].length;

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        // title
        if (showTitle && title != null && !title.isEmpty()) {
            JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
            titleLabel.setFont(Theme.FONT_HEADING);
            titleLabel.setForeground(Theme.TEXT);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
            wrapper.add(titleLabel, BorderLayout.NORTH);
        }

        // grid container (centre)
        gridPanel = new JPanel(new GridLayout(rows, cols, Theme.GAP, Theme.GAP));
        gridPanel.setOpaque(false);
        fields = new Theme.RoundCellField[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Theme.RoundCellField tf = new Theme.RoundCellField(
                        String.valueOf(matrix[r][c]));
                tf.setEnabled(isEditable);

                final int rr = r, cc = c;
                tf.addActionListener(e -> commitCell(rr, cc));
                tf.addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) { tf.selectAll(); }
                    @Override public void focusLost(FocusEvent e) { commitCell(rr, cc); }
                });

                fields[r][c] = tf;
                applyHighlight(tf, r, c);
                gridPanel.add(tf);
            }
        }

        // outer panel to hold grid + drag handles
        JPanel centrePanel = new JPanel(new BorderLayout());
        centrePanel.setOpaque(false);
        centrePanel.add(gridPanel, BorderLayout.CENTER);

        // drag handles
        if (canResize && onResize != null) {
            // column resize (right edge)
            JPanel colHandle = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(new GradientPaint(0, getHeight() / 2 - 32,
                            Theme.GRAD_BLUE, 0, getHeight() / 2 + 32,
                            Theme.GRAD_PURPLE));
                    g2.fillRoundRect(getWidth() / 2 - 8, getHeight() / 2 - 32,
                            16, 64, 16, 16);
                    g2.dispose();
                }
            };
            colHandle.setOpaque(false);
            colHandle.setPreferredSize(new Dimension(24, 0));
            colHandle.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
            colHandle.addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    draggingCol = true;
                    dragStartX = e.getXOnScreen();
                    dragStartCols = cols;
                }
                @Override public void mouseReleased(MouseEvent e) { draggingCol = false; }
            });
            colHandle.addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseDragged(MouseEvent e) {
                    if (!draggingCol) return;
                    int delta = e.getXOnScreen() - dragStartX;
                    int colsToAdd = delta / (Theme.CELL_SIZE + Theme.GAP);
                    int newCols = Math.max(1, Math.min(Theme.MAX_DIM, dragStartCols + colsToAdd));
                    if (newCols != matrix[0].length) onResize.accept(matrix.length, newCols);
                }
            });
            centrePanel.add(colHandle, BorderLayout.EAST);

            // row resize (bottom edge)
            JPanel rowHandle = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(new GradientPaint(getWidth() / 2 - 32, 0,
                            Theme.GRAD_BLUE, getWidth() / 2 + 32, 0,
                            Theme.GRAD_PURPLE));
                    g2.fillRoundRect(getWidth() / 2 - 32, getHeight() / 2 - 8,
                            64, 16, 16, 16);
                    g2.dispose();
                }
            };
            rowHandle.setOpaque(false);
            rowHandle.setPreferredSize(new Dimension(0, 24));
            rowHandle.setCursor(Cursor.getPredefinedCursor(Cursor.S_RESIZE_CURSOR));
            rowHandle.addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    draggingRow = true;
                    dragStartY = e.getYOnScreen();
                    dragStartRows = rows;
                }
                @Override public void mouseReleased(MouseEvent e) { draggingRow = false; }
            });
            rowHandle.addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseDragged(MouseEvent e) {
                    if (!draggingRow) return;
                    int delta = e.getYOnScreen() - dragStartY;
                    int rowsToAdd = delta / (Theme.CELL_SIZE + Theme.GAP);
                    int newRows = Math.max(1, Math.min(Theme.MAX_DIM, dragStartRows + rowsToAdd));
                    if (newRows != matrix.length) onResize.accept(newRows, matrix[0].length);
                }
            });
            centrePanel.add(rowHandle, BorderLayout.SOUTH);
        }

        wrapper.add(centrePanel, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private void commitCell(int r, int c) {
        if (!isEditable) return;
        Theme.RoundCellField tf = fields[r][c];
        String text = tf.getText().trim();
        int val;
        if (text.isEmpty() || text.equals("-")) {
            val = 0;
        } else {
            try { val = Integer.parseInt(text); }
            catch (NumberFormatException ex) { val = matrix[r][c]; }
        }
        matrix[r][c] = val;
        tf.setText(String.valueOf(val));
        if (onChange != null) onChange.accept(MatrixContext.deepCopy(matrix));
    }

    private void applyHighlight(Theme.RoundCellField tf, int r, int c) {
        if (highlightedCells.contains(new Point(r, c))) {
            tf.setBackground(highlightColor);
            tf.setCellBorderColor(highlightBorderColor);
        } else {
            tf.setBackground(Theme.CELL_BG);
            tf.setCellBorderColor(Theme.CELL_BORDER);
        }
    }

    /** Call after updating highlightedCells to refresh cell colours. */
    public void refreshHighlights() {
        if (fields == null) return;
        for (int r = 0; r < fields.length; r++)
            for (int c = 0; c < fields[r].length; c++)
                applyHighlight(fields[r][c], r, c);
    }
}
