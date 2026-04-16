import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Result page — dark gradient background, gradient checkmark,
 * vibrant result matrix, and gradient CTA.
 */
public class ResultPage extends JPanel {

    private final MatrixContext ctx;
    private final Runnable onBackToMenu;

    public ResultPage(MatrixContext ctx, Runnable onBackToMenu) {
        this.ctx = ctx;
        this.onBackToMenu = onBackToMenu;
    }

    @Override protected void paintComponent(Graphics g) {
        Theme.paintVGradient(g, 0, 0, getWidth(), getHeight(),
                Theme.BG_START, Theme.BG_END);
        super.paintComponent(g);
    }

    public void showResult() {
        buildUI();
    }

    private void buildUI() {
        removeAll();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // Success icon — gradient circle
        JPanel iconWrap = new JPanel();
        iconWrap.setOpaque(false);
        iconWrap.setAlignmentX(CENTER_ALIGNMENT);
        iconWrap.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        JPanel iconCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Theme.paintGradRoundRect(g, 0, 0, getWidth(), getHeight(),
                        48, new Color(0x34, 0xD3, 0x99),
                        new Color(0x06, 0xB6, 0xD4));
                super.paintComponent(g);
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(96, 96));
        JLabel check = new JLabel("\u2713");
        check.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 52));
        check.setForeground(Theme.TEXT);
        iconCircle.add(check);
        iconWrap.add(iconCircle);
        add(iconWrap);

        add(Box.createVerticalStrut(24));

        // Title
        JLabel title = new JLabel("Calculation Complete!");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(CENTER_ALIGNMENT);
        add(title);

        JLabel subtitle = new JLabel("Here's the result of your matrix multiplication");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        add(subtitle);

        add(Box.createVerticalStrut(48));

        // Matrices row: A × B = Result
        int[][] a = ctx.getMatrixA();
        int[][] b = ctx.getMatrixB();
        int[][] result = multiply(a, b);

        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setAlignmentX(CENTER_ALIGNMENT);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));

        row.add(matrixCard("Matrix A", a, Theme.CELL_BG, Theme.CELL_BORDER));

        row.add(Box.createHorizontalStrut(12));
        row.add(Theme.operatorCircle("\u00D7", Theme.GRAD_BLUE, Theme.GRAD_PURPLE));
        row.add(Box.createHorizontalStrut(12));

        row.add(matrixCard("Matrix B", b, Theme.CELL_BG, Theme.CELL_BORDER));

        row.add(Box.createHorizontalStrut(12));
        row.add(Theme.operatorCircle("=", Theme.GRAD_CYAN, Theme.GRAD_TEAL));
        row.add(Box.createHorizontalStrut(12));

        row.add(resultCard("Result", result));

        add(row);

        add(Box.createVerticalStrut(48));

        // Back to Menu
        JButton backBtn = Theme.primaryButton("\u2302 Back to Menu");
        backBtn.setAlignmentX(CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> onBackToMenu.run());
        add(backBtn);

        add(Box.createVerticalStrut(12));

        // Dimensions text
        JLabel dims = new JLabel(String.format(
                "Matrix dimensions: (%d \u00D7 %d) \u00D7 (%d \u00D7 %d) = (%d \u00D7 %d)",
                a.length, a[0].length, b.length, b[0].length,
                result.length, result[0].length));
        dims.setFont(Theme.FONT_SMALL);
        dims.setForeground(Theme.TEXT_MUTED);
        dims.setAlignmentX(CENTER_ALIGNMENT);
        add(dims);

        revalidate();
        repaint();
    }

    // ---- matrix multiplication ----
    static int[][] multiply(int[][] a, int[][] b) {
        int[][] r = new int[a.length][b[0].length];
        for (int i = 0; i < a.length; i++)
            for (int j = 0; j < b[0].length; j++) {
                int sum = 0;
                for (int k = 0; k < a[0].length; k++) sum += a[i][k] * b[k][j];
                r[i][j] = sum;
            }
        return r;
    }

    // ---- small helpers ----

    private JPanel matrixCard(String label, int[][] m, Color cellBg, Color cellBorder) {
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        JLabel t = new JLabel(label, SwingConstants.CENTER);
        t.setFont(Theme.FONT_SMALL);
        t.setForeground(Theme.TEXT_SECONDARY);
        t.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        card.add(t, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(m.length, m[0].length,
                Theme.GAP, Theme.GAP));
        grid.setOpaque(false);
        for (int[] r : m)
            for (int v : r) {
                Theme.RoundCellLabel cell = new Theme.RoundCellLabel(
                        String.valueOf(v));
                cell.setBackground(cellBg);
                cell.setCellBorder(cellBorder);
                cell.setFont(Theme.FONT_CELL);
                grid.add(cell);
            }
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel resultCard(String label, int[][] m) {
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        JLabel t = new JLabel(label, SwingConstants.CENTER);
        t.setFont(Theme.FONT_SMALL);
        t.setForeground(Theme.TEXT_SECONDARY);
        t.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        card.add(t, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(m.length, m[0].length,
                Theme.GAP, Theme.GAP));
        grid.setOpaque(false);
        for (int[] r : m)
            for (int v : r) {
                Theme.RoundCellLabel cell = new Theme.RoundCellLabel(
                        String.valueOf(v)) {
                    @Override protected void paintComponent(Graphics g) {
                        Theme.paintGradRoundRect(g, 0, 0, getWidth(), getHeight(),
                                Theme.CELL_RADIUS, Theme.GRAD_BLUE, Theme.GRAD_PURPLE);
                        super.paintComponent(g);
                    }
                    @Override protected void paintBorder(Graphics g) {
                        // no separate border — gradient fill is the border
                    }
                };
                cell.setForeground(Theme.TEXT);
                cell.setFont(Theme.FONT_CELL_RES);
                grid.add(cell);
            }
        card.add(grid, BorderLayout.CENTER);
        return card;
    }
}
