import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.Timer;

/**
 * Process / Step-by-step visualisation page — dark gradient background,
 * surface cards, gradient badges, and vibrant control buttons.
 */
public class ProcessPage extends JPanel {

    // --- step model ---
    static class Step {
        int resultRow, resultCol, matrixARow, matrixACol, matrixBRow, matrixBCol, cellIndex;
        int matrixAValue, matrixBValue, product, runningSum;
        boolean isComplete;
    }

    private final MatrixContext ctx;
    private final Runnable onBackToSetup;
    private final Runnable onNavigateToResult;

    private List<Step> allSteps = new ArrayList<>();
    private Integer[][] resultMatrix;
    private int currentStepIndex = 0;
    private boolean isAutoPlaying = false;
    private Timer autoPlayTimer;

    // UI refs
    private MatrixGridPanel gridA;
    private MatrixGridPanel gridB;
    private JLabel eqLabel;
    private JLabel sumLabel;
    private JLabel posLabel;
    private JLabel rowBadge;
    private JLabel colBadge;
    private JPanel resultGrid;
    private Theme.RoundCellLabel[][] resultCells;
    private JButton prevBtn, nextBtn, playPauseBtn;
    private JPanel cardA, cardB, cardViz, controls;
    private JLabel headerTitle;

    public ProcessPage(MatrixContext ctx, Runnable onBackToSetup, Runnable onNavigateToResult) {
        this.ctx = ctx;
        this.onBackToSetup = onBackToSetup;
        this.onNavigateToResult = onNavigateToResult;
    }

    @Override protected void paintComponent(Graphics g) {
        Theme.paintVGradient(g, 0, 0, getWidth(), getHeight(),
                Theme.BG_START, Theme.BG_END);
        super.paintComponent(g);
    }

    public void start(boolean autoPlay) {
        generateSteps();
        currentStepIndex = 0;
        int aRows = ctx.getMatrixA().length;
        int bCols = ctx.getMatrixB()[0].length;
        resultMatrix = new Integer[aRows][bCols];
        for (Integer[] row : resultMatrix) Arrays.fill(row, null);

        buildUI();
        applyCurrentStep();
        isAutoPlaying = autoPlay;
        if (autoPlay) startAutoPlay();
        updatePlayBtn();
    }

    public void stop() {
        isAutoPlaying = false;
        stopAutoPlay();
        updatePlayBtn();
    }

    public void resumeAutoPlay() {
        if (!isAutoPlaying) {
            isAutoPlaying = true;
            startAutoPlay();
            updatePlayBtn();
        }
    }

    // ---- step generation ----
    private void generateSteps() {
        allSteps.clear();
        int[][] a = ctx.getMatrixA();
        int[][] b = ctx.getMatrixB();
        int aRows = a.length, aCols = a[0].length, bCols = b[0].length;
        for (int i = 0; i < aRows; i++) {
            for (int j = 0; j < bCols; j++) {
                int runningSum = 0;
                for (int k = 0; k < aCols; k++) {
                    Step s = new Step();
                    s.resultRow = i; s.resultCol = j;
                    s.matrixARow = i; s.matrixACol = k;
                    s.matrixBRow = k; s.matrixBCol = j;
                    s.cellIndex = k;
                    s.matrixAValue = a[i][k];
                    s.matrixBValue = b[k][j];
                    s.product = s.matrixAValue * s.matrixBValue;
                    runningSum += s.product;
                    s.runningSum = runningSum;
                    s.isComplete = (k == aCols - 1);
                    allSteps.add(s);
                }
            }
        }
    }

    // ---- UI construction ----
    private void buildUI() {
        removeAll();
        setLayout(new BorderLayout());

        // Header — translucent dark surface
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0,
                Theme.SURFACE_BORDER));
        JLabel backIcon = new JLabel("\u2190");
        backIcon.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 20));
        backIcon.setForeground(Theme.TEXT_SECONDARY);
        backIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backIcon.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                stop(); onBackToSetup.run();
            }
        });
        header.add(backIcon);
        headerTitle = new JLabel("Matrix Multiplication Process");
        headerTitle.setFont(Theme.FONT_HEADING);
        headerTitle.setForeground(new Color(0x1B, 0x2A, 0x4A));
        header.add(headerTitle);
        add(header, BorderLayout.NORTH);

        // Centre content
        JPanel centre = new JPanel();
        centre.setOpaque(false);
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));

        // Top row: Matrix A | Matrix B | Viz panel
        JPanel topRow = new JPanel(new GridLayout(1, 3, 16, 0));
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        topRow.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));

        // Matrix A card
        cardA = surfaceCardWithTitle("Matrix A");
        gridA = new MatrixGridPanel()
                .matrix(ctx.getMatrixA())
                .canResize(false).showTitle(false).isEditable(false)
                .highlightColor(Theme.CELL_HL_A_BG)
                .highlightBorderColor(Theme.CELL_HL_A_BORDER);
        gridA.rebuild();
        cardA.add(gridA, BorderLayout.CENTER);
        topRow.add(cardA);

        // Matrix B card
        cardB = surfaceCardWithTitle("Matrix B");
        gridB = new MatrixGridPanel()
                .matrix(ctx.getMatrixB())
                .canResize(false).showTitle(false).isEditable(false)
                .highlightColor(Theme.CELL_HL_B_BG)
                .highlightBorderColor(Theme.CELL_HL_B_BORDER);
        gridB.rebuild();
        cardB.add(gridB, BorderLayout.CENTER);
        topRow.add(cardB);

        // Visualization card
        cardViz = surfaceCardWithTitle("Visualization");
        cardViz.setLayout(new BoxLayout(cardViz, BoxLayout.Y_AXIS));

        // position
        posLabel = new JLabel("Computing Result[0][0]");
        posLabel.setFont(Theme.FONT_BODY);
        posLabel.setForeground(Theme.TEXT_SECONDARY);
        posLabel.setAlignmentX(CENTER_ALIGNMENT);
        JPanel posPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        posPanel.setOpaque(false);
        posPanel.add(posLabel);
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        badgeRow.setOpaque(false);
        rowBadge = gradientBadge("Row 0", Theme.GRAD_PURPLE);
        colBadge = gradientBadge("Col 0", Theme.GRAD_BLUE);
        JLabel mulSign = new JLabel(" \u00D7 ");
        mulSign.setForeground(Theme.TEXT_MUTED);
        badgeRow.add(rowBadge);
        badgeRow.add(mulSign);
        badgeRow.add(colBadge);
        JPanel posBox = new JPanel(new BorderLayout());
        posBox.setOpaque(false);
        posBox.add(posPanel, BorderLayout.NORTH);
        posBox.add(badgeRow, BorderLayout.CENTER);
        posBox.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        cardViz.add(posBox);
        cardViz.add(Box.createVerticalStrut(8));

        // equation
        eqLabel = new JLabel("", SwingConstants.CENTER);
        eqLabel.setFont(Theme.FONT_CELL_BOLD);
        eqLabel.setForeground(Theme.TEXT);
        eqLabel.setAlignmentX(CENTER_ALIGNMENT);
        JPanel eqBox = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Theme.paintGradRoundRect(g, 0, 0, getWidth(), getHeight(),
                        10, Theme.SURFACE_LIGHT, new Color(0x30, 0x30, 0x58));
                super.paintComponent(g);
            }
        };
        eqBox.setOpaque(false);
        eqBox.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        eqBox.add(eqLabel, BorderLayout.CENTER);
        eqBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        cardViz.add(eqBox);
        cardViz.add(Box.createVerticalStrut(8));

        // running sum
        sumLabel = new JLabel("0", SwingConstants.CENTER);
        sumLabel.setFont(new Font("Monospaced", Font.BOLD, 24));
        sumLabel.setForeground(Theme.TEXT);
        sumLabel.setAlignmentX(CENTER_ALIGNMENT);
        JPanel sumBox = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Theme.paintGradRoundRect(g, 0, 0, getWidth(), getHeight(),
                        10, new Color(0x3A, 0x2E, 0x50), new Color(0x2A, 0x20, 0x40));
                super.paintComponent(g);
            }
        };
        sumBox.setOpaque(false);
        sumBox.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        sumBox.add(sumLabel, BorderLayout.CENTER);
        sumBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        cardViz.add(sumBox);
        cardViz.add(Box.createVerticalGlue());

        topRow.add(cardViz);
        centre.add(topRow);

        // Result matrix
        JPanel resultCard = surfaceCardWithTitle("Result Matrix");
        int rRows = resultMatrix.length, rCols = resultMatrix[0].length;
        resultGrid = new JPanel(new Theme.FixedGridLayout(rCols, Theme.GAP));
        resultGrid.setOpaque(false);
        resultCells = new Theme.RoundCellLabel[rRows][rCols];
        for (int r = 0; r < rRows; r++) {
            for (int c = 0; c < rCols; c++) {
                Theme.RoundCellLabel cell = new Theme.RoundCellLabel("?");
                cell.setFont(Theme.FONT_CELL_BOLD);
                resultCells[r][c] = cell;
                resultGrid.add(cell);
            }
        }
        resultCard.add(resultGrid, BorderLayout.CENTER);
        JPanel resultWrap = new JPanel();
        resultWrap.setOpaque(false);
        resultWrap.add(resultCard);
        resultWrap.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        centre.add(resultWrap);

        JScrollPane scroll = new JScrollPane(centre);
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

        // Bottom controls — dark surface bar
        controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SURFACE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.SURFACE_BORDER);
                g2.drawLine(0, 0, getWidth(), 0);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        controls.setOpaque(false);

        JButton backBtn = Theme.outlineButton("\u2190 Back to Setup");
        backBtn.addActionListener(e -> { SoundEffects.click(); stop(); onBackToSetup.run(); });
        controls.add(backBtn);

        prevBtn = Theme.outlineButton("\u25C1 Previous Step");
        prevBtn.addActionListener(e -> {
            SoundEffects.click();
            stopAutoPlay(); isAutoPlaying = false; updatePlayBtn();
            if (currentStepIndex > 0) { currentStepIndex--; applyCurrentStep(); }
        });
        controls.add(prevBtn);

        playPauseBtn = Theme.controlButton("\u25B6 Play");
        playPauseBtn.addActionListener(e -> { SoundEffects.click(); togglePlay(); });
        controls.add(playPauseBtn);

        nextBtn = Theme.controlButton("Next Step \u25B7");
        nextBtn.addActionListener(e -> {
            SoundEffects.click();
            stopAutoPlay(); isAutoPlaying = false; updatePlayBtn(); advanceStep();
        });
        controls.add(nextBtn);

        add(controls, BorderLayout.SOUTH);
    }

    // ---- apply current step ----
    private void applyCurrentStep() {
        if (allSteps.isEmpty()) return;
        SoundEffects.tick();
        Step s = allSteps.get(currentStepIndex);

        gridA.highlightedCells(Collections.singleton(new Point(s.matrixARow, s.matrixACol)));
        gridA.refreshHighlights();
        gridB.highlightedCells(Collections.singleton(new Point(s.matrixBRow, s.matrixBCol)));
        gridB.refreshHighlights();

        posLabel.setText("Computing Result[" + s.resultRow + "][" + s.resultCol + "]");
        rowBadge.setText("Row " + s.matrixARow);
        colBadge.setText("Col " + s.matrixBCol);

        StringBuilder eq = new StringBuilder();
        for (Step st : allSteps) {
            if (st.resultRow == s.resultRow && st.resultCol == s.resultCol
                    && st.cellIndex <= s.cellIndex) {
                if (eq.length() > 0) eq.append(" + ");
                eq.append(st.matrixAValue).append(" \u00D7 ").append(st.matrixBValue);
            }
        }
        eqLabel.setText(eq.toString());
        sumLabel.setText(String.valueOf(s.runningSum));

        if (s.isComplete) {
            resultMatrix[s.resultRow][s.resultCol] = s.runningSum;
            SoundEffects.cellComplete();
        }
        refreshResultGrid(s);
    }

    private void refreshResultGrid(Step current) {
        int rows = resultMatrix.length, cols = resultMatrix[0].length;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Theme.RoundCellLabel cell = resultCells[r][c];
                Integer val = resultMatrix[r][c];
                boolean isCurrent = (current != null
                        && r == current.resultRow && c == current.resultCol);
                if (val != null) {
                    cell.setText(String.valueOf(val));
                    cell.setFont(Theme.FONT_CELL_BOLD);
                    cell.setBackground(Theme.CELL_HL_RESULT_BG);
                    cell.setCellBorder(Theme.CELL_HL_RESULT_BORDER);
                } else {
                    cell.setText("?");
                    cell.setFont(Theme.FONT_CELL);
                    cell.setBackground(Theme.CELL_BG);
                    cell.setCellBorder(Theme.CELL_BORDER);
                }
                if (isCurrent) {
                    cell.setBackground(Theme.CELL_HL_CUR_BG);
                    cell.setCellBorder(Theme.CELL_HL_CUR_BORDER);
                }
            }
        }
    }

    // ---- auto-play ----
    private void startAutoPlay() {
        stopAutoPlay();
        autoPlayTimer = new Timer("autoPlay", true);
        autoPlayTimer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (isAutoPlaying) advanceStep();
                });
            }
        }, 1000, 1000);
    }

    private void stopAutoPlay() {
        if (autoPlayTimer != null) { autoPlayTimer.cancel(); autoPlayTimer = null; }
    }

    private void advanceStep() {
        if (currentStepIndex < allSteps.size() - 1) {
            currentStepIndex++;
            applyCurrentStep();
        } else {
            isAutoPlaying = false;
            stopAutoPlay();
            updatePlayBtn();
            SoundEffects.allDone();
            Timer t = new Timer("navDelay", true);
            t.schedule(new TimerTask() {
                @Override public void run() {
                    SwingUtilities.invokeLater(() -> onNavigateToResult.run());
                }
            }, 1500);
        }
    }

    private void togglePlay() {
        if (isAutoPlaying) {
            isAutoPlaying = false;
            stopAutoPlay();
        } else {
            isAutoPlaying = true;
            startAutoPlay();
        }
        updatePlayBtn();
    }

    private void updatePlayBtn() {
        if (playPauseBtn != null) {
            playPauseBtn.setText(isAutoPlaying ? "\u23F8 Pause" : "\u25B6 Play");
        }
    }

    // ---- helpers ----

    private JPanel surfaceCardWithTitle(String title) {
        JPanel p = Theme.surfaceCard();
        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_BODY);
        t.setForeground(Theme.TEXT_SECONDARY);
        t.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        p.add(t, BorderLayout.NORTH);
        return p;
    }

    private JLabel gradientBadge(String text, Color gradStart) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(gradStart.getRed(), gradStart.getGreen(),
                        gradStart.getBlue(), 60));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(gradStart);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        10, 10);
                g2.dispose();
            }
        };
        l.setFont(Theme.FONT_SMALL);
        l.setForeground(gradStart);
        l.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        l.setOpaque(false);
        return l;
    }

    // ── Component accessors for tutorial ──
    public JLabel getHeaderTitle() { return headerTitle; }
    public MatrixGridPanel getGridA() { return gridA; }
    public MatrixGridPanel getGridB() { return gridB; }
    public JPanel getCardViz() { return cardViz; }
    public JPanel getControls() { return controls; }
}
