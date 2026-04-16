import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Editable, highlightable matrix grid with rounded cells and
 * optional drag-pill resize handles (max 8 rows/cols).
 */
public class MatrixGridPanel extends JPanel {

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

    private Theme.RoundCellField[][] fields;
    private JPanel gridPanel;
    private JPanel colHandle;
    private JPanel rowHandle;

    // cached dimensions for centering
    private int gridPixW, gridPixH, handleW, handleH;

    private boolean draggingRow = false;
    private boolean draggingCol = false;
    private int dragStartY, dragStartX, dragStartRows, dragStartCols;

    public interface Consumer<T> { void accept(T t); }
    public interface BiConsumer<A, B> { void accept(A a, B b); }

    public MatrixGridPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
    }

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

    public void rebuild() {
        removeAll();

        int rows = matrix.length;
        int cols = matrix[0].length;

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        if (showTitle && title != null && !title.isEmpty()) {
            JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
            titleLabel.setFont(Theme.FONT_HEADING);
            titleLabel.setForeground(Theme.TEXT);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
            wrapper.add(titleLabel, BorderLayout.NORTH);
        }

        gridPanel = new JPanel(new Theme.FixedGridLayout(cols, Theme.GAP));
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

        // Compute exact pixel sizes for the grid
        gridPixW = cols * Theme.CELL_SIZE + (cols - 1) * Theme.GAP;
        gridPixH = rows * Theme.CELL_SIZE + (rows - 1) * Theme.GAP;
        handleW = canResize ? 14 : 0;
        handleH = canResize ? 16 : 0;

        colHandle = null;
        rowHandle = null;

        // Centre panel uses null layout for precise handle placement,
        // but repositions children to stay centred when it resizes.
        JPanel centre = new JPanel(null) {
            @Override public void doLayout() {
                super.doLayout();
                int cw = getWidth(), ch = getHeight();
                int tw = gridPixW + handleW, th = gridPixH + handleH;
                int ox = Math.max(0, (cw - tw) / 2);
                int oy = Math.max(0, (ch - th) / 2);
                if (gridPanel != null)  gridPanel.setBounds(ox, oy, gridPixW, gridPixH);
                if (colHandle != null)  colHandle.setBounds(ox + gridPixW, oy, handleW, gridPixH);
                if (rowHandle != null)  rowHandle.setBounds(ox, oy + gridPixH, gridPixW, handleH);
            }
        };
        centre.setOpaque(false);
        int totalW = gridPixW + handleW, totalH = gridPixH + handleH;
        centre.setPreferredSize(new Dimension(totalW, totalH));
        centre.setMinimumSize(new Dimension(totalW, totalH));

        centre.add(gridPanel);

        if (canResize && onResize != null) {
            // Column handle — flush right of grid
            colHandle = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(new GradientPaint(0, getHeight() / 2 - 28,
                            Theme.GRAD_BLUE, 0, getHeight() / 2 + 28,
                            Theme.GRAD_PURPLE));
                    g2.fillRoundRect(2, getHeight() / 2 - 28, 10, 56, 10, 10);
                    g2.dispose();
                }
            };
            colHandle.setOpaque(false);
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
            centre.add(colHandle);

            // Row handle — flush below grid, same width as grid
            rowHandle = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(new GradientPaint(gridPixW / 2 - 28, 0,
                            Theme.GRAD_BLUE, gridPixW / 2 + 28, 0,
                            Theme.GRAD_PURPLE));
                    g2.fillRoundRect(gridPixW / 2 - 28, 2, 56, 12, 12, 12);
                    g2.dispose();
                }
            };
            rowHandle.setOpaque(false);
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
            centre.add(rowHandle);
        }

        wrapper.add(centre, BorderLayout.CENTER);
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

    public void refreshHighlights() {
        if (fields == null) return;
        for (int r = 0; r < fields.length; r++)
            for (int c = 0; c < fields[r].length; c++)
                applyHighlight(fields[r][c], r, c);
    }
}
