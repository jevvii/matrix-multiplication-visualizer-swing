import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

/**
 * Landing / Setup page — scrollable dark gradient with Gemini-style
 * vibrant accents. Two editable matrices with drag-pill resize,
 * a gradient "×" badge, and a gradient "Calculate" CTA.
 */
public class LandingPage extends JPanel {

    private final MatrixContext ctx;
    private final Runnable onNavigateToProcess;
    private MatrixGridPanel gridA;
    private MatrixGridPanel gridB;

    // Exposed for tutorial spotlighting
    private JLabel titleLabel;
    private JPanel mulWrap;
    private JButton calcBtn;
    private JLabel helpLabel;

    public LandingPage(MatrixContext ctx, Runnable onNavigateToProcess) {
        this.ctx = ctx;
        this.onNavigateToProcess = onNavigateToProcess;
        setLayout(new BorderLayout());
        setOpaque(false);
    }

    @Override protected void paintComponent(Graphics g) {
        Theme.paintVGradient(g, 0, 0, getWidth(), getHeight(),
                Theme.BG_START, Theme.BG_END);
        super.paintComponent(g);
    }

    public void refresh() {
        buildUI();
    }

    // ── Component accessors for tutorial ──
    public JLabel getTitleLabel()   { return titleLabel; }
    public MatrixGridPanel getGridA() { return gridA; }
    public MatrixGridPanel getGridB() { return gridB; }
    public JPanel getMulSign()       { return mulWrap; }
    public JButton getCalcButton()   { return calcBtn; }
    public JLabel getHelpText()      { return helpLabel; }

    private void buildUI() {
        removeAll();

        // Scrollable content panel
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Title
        titleLabel = new JLabel("Matrix Multiplication Visualizer");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        content.add(titleLabel);

        content.add(Box.createVerticalStrut(48));

        // Matrix A (top)
        gridA = new MatrixGridPanel()
                .title("Matrix A")
                .matrix(ctx.getMatrixA())
                .onChange(m -> ctx.setMatrixA(m))
                .onResize((rows, cols) -> handleAResize(rows, cols))
                .highlightColor(Theme.CELL_HL_A_BG)
                .highlightBorderColor(Theme.CELL_HL_A_BORDER);
        gridA.setAlignmentX(CENTER_ALIGNMENT);
        gridA.rebuild();
        content.add(gridA);

        content.add(Box.createVerticalStrut(32));

        // Multiplication sign — gradient circle
        mulWrap = new JPanel();
        mulWrap.setOpaque(false);
        mulWrap.setAlignmentX(CENTER_ALIGNMENT);
        mulWrap.add(Theme.operatorCircle("\u00D7", Theme.GRAD_BLUE, Theme.GRAD_PURPLE));
        content.add(mulWrap);

        content.add(Box.createVerticalStrut(32));

        // Matrix B (bottom)
        gridB = new MatrixGridPanel()
                .title("Matrix B")
                .matrix(ctx.getMatrixB())
                .onChange(m -> ctx.setMatrixB(m))
                .onResize((rows, cols) -> handleBResize(rows, cols))
                .highlightColor(Theme.CELL_HL_B_BG)
                .highlightBorderColor(Theme.CELL_HL_B_BORDER);
        gridB.setAlignmentX(CENTER_ALIGNMENT);
        gridB.rebuild();
        content.add(gridB);

        content.add(Box.createVerticalStrut(40));

        // Calculate button — gradient CTA
        calcBtn = Theme.primaryButton("Calculate Multiplication");
        calcBtn.setAlignmentX(CENTER_ALIGNMENT);
        calcBtn.addActionListener(e -> onNavigateToProcess.run());
        content.add(calcBtn);

        content.add(Box.createVerticalStrut(24));

        // Help text
        helpLabel = new JLabel("<html><div style='text-align:center;max-width:520px;margin:0 auto;color:#a0b0d0;'>"
                + "Drag the translucent pills on the edges of each matrix to resize them. "
                + "Matrix dimensions will auto-adjust to ensure valid multiplication."
                + "</div></html>");
        helpLabel.setFont(Theme.FONT_SMALL);
        helpLabel.setAlignmentX(CENTER_ALIGNMENT);
        helpLabel.setHorizontalAlignment(SwingConstants.CENTER);
        helpLabel.setMaximumSize(new Dimension(600, 80));
        content.add(helpLabel);

        content.add(Box.createVerticalStrut(24));

        // Wrap in scroll pane
        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                this.thumbColor = Theme.SURFACE_BORDER;
                this.trackColor = Theme.BG_START;
            }
        });
        add(scroll, BorderLayout.CENTER);

        // Prevent the first matrix cell from grabbing initial focus
        SwingUtilities.invokeLater(() -> calcBtn.requestFocusInWindow());

        revalidate();
        repaint();
    }

    private void handleAResize(int rows, int cols) {
        int[][] oldA = ctx.getMatrixA();
        int[][] newA = MatrixContext.createMatrix(rows, cols, 0);
        for (int i = 0; i < Math.min(rows, oldA.length); i++)
            for (int j = 0; j < Math.min(cols, oldA[0].length); j++)
                newA[i][j] = oldA[i][j];
        ctx.setMatrixA(newA);

        if (cols != oldA[0].length) {
            int[][] oldB = ctx.getMatrixB();
            int bCols = oldB[0].length;
            int[][] newB = MatrixContext.createMatrix(cols, bCols, 0);
            for (int i = 0; i < Math.min(cols, oldB.length); i++)
                for (int j = 0; j < Math.min(bCols, oldB[0].length); j++)
                    newB[i][j] = oldB[i][j];
            ctx.setMatrixB(newB);
        }
        refresh();
    }

    private void handleBResize(int rows, int cols) {
        int[][] oldB = ctx.getMatrixB();
        int[][] newB = MatrixContext.createMatrix(rows, cols, 0);
        for (int i = 0; i < Math.min(rows, oldB.length); i++)
            for (int j = 0; j < Math.min(cols, oldB[0].length); j++)
                newB[i][j] = oldB[i][j];
        ctx.setMatrixB(newB);

        if (rows != oldB.length) {
            int[][] oldA = ctx.getMatrixA();
            int aRows = oldA.length;
            int[][] newA = MatrixContext.createMatrix(aRows, rows, 0);
            for (int i = 0; i < Math.min(aRows, oldA.length); i++)
                for (int j = 0; j < Math.min(rows, oldA[0].length); j++)
                    newA[i][j] = oldA[i][j];
            ctx.setMatrixA(newA);
        }
        refresh();
    }
}
