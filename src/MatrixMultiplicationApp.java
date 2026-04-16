import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Main application window — dark gradient frame with CardLayout navigation
 * between Landing / Process / Result pages.
 */
public class MatrixMultiplicationApp extends JFrame {

    private static final String LANDING = "landing";
    private static final String PROCESS = "process";
    private static final String RESULT  = "result";

    private final MatrixContext ctx = new MatrixContext();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    private LandingPage landingPage;
    private ProcessPage processPage;
    private ResultPage resultPage;
    private TutorialOverlay tutorial;

    private JButton landingHintBtn;
    private JButton processHintBtn;

    public MatrixMultiplicationApp() {
        super("Matrix Multiplication Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 750));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_START);

        landingPage = new LandingPage(ctx, () -> show(PROCESS));
        processPage = new ProcessPage(ctx, () -> show(LANDING), () -> show(RESULT));
        resultPage  = new ResultPage(ctx, () -> { ctx.reset(); show(LANDING); });

        cardPanel.setOpaque(false);
        cardPanel.add(landingPage, LANDING);
        cardPanel.add(processPage, PROCESS);
        cardPanel.add(resultPage, RESULT);

        setContentPane(cardPanel);
        installGlassPane();

        show(LANDING);

        if (!TutorialOverlay.hasVisited()) {
            SwingUtilities.invokeLater(this::showLandingTutorial);
        }
    }

    // ── Shared glass pane with hint button ──
    private void installGlassPane() {
        JPanel glass = new JPanel(null) {
            @Override public boolean contains(int x, int y) {
                // Only claim the hint button area so cursor events pass through
                JButton btn = getCurrentHintBtn();
                return btn != null && btn.isVisible() && btn.getBounds().contains(x, y);
            }
        };
        glass.setOpaque(false);

        // Landing hint button
        landingHintBtn = createHintButton();
        glass.add(landingHintBtn);

        // Process hint button
        processHintBtn = createHintButton();
        processHintBtn.setForeground(Theme.TEXT_SECONDARY);
        processHintBtn.setVisible(false);
        glass.add(processHintBtn);

        glass.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                int bx = glass.getWidth() - 56;
                landingHintBtn.setBounds(bx, 10, 36, 36);
                processHintBtn.setBounds(bx, 10, 36, 36);
            }
        });

        setGlassPane(glass);
        glass.setVisible(true);
    }

    private JButton createHintButton() {
        JButton btn = new JButton("?") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // Draw circle background
                g2.setColor(new Color(0x3A, 0x3A, 0x5C, 180));
                g2.fillOval(2, 2, getWidth() - 5, getHeight() - 5);
                // Draw circle border
                g2.setColor(new Color(0x60, 0x70, 0x90));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(2, 2, getWidth() - 5, getHeight() - 5);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean contains(int x, int y) {
                // Circular hit test
                int cx = getWidth() / 2, cy = getHeight() / 2, r = (Math.min(getWidth(), getHeight()) - 5) / 2;
                return (x - cx) * (x - cx) + (y - cy) * (y - cy) <= r * r;
            }
        };
        btn.setFont(Theme.FONT_BTN.deriveFont(Font.BOLD, 14));
        btn.setForeground(Theme.TEXT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Show tutorial guide");
        btn.setOpaque(false);
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setBounds(0, 0, 36, 36);
        btn.addActionListener(e -> onHintClicked());
        return btn;
    }

    private JButton getCurrentHintBtn() {
        if (processPage != null && processPage.isVisible()) return processHintBtn;
        return landingHintBtn;
    }

    // ── Hint click ──
    private void onHintClicked() {
        if (tutorial != null && tutorial.isShowing()) {
            tutorial.forceRemove();
            tutorial = null;
        }
        if (processPage.isVisible()) {
            showProcessTutorial();
        } else {
            showLandingTutorial();
        }
    }

    // ── Landing tutorial ──
    private void showLandingTutorial() {
        tutorial = new TutorialOverlay(getRootPane());
        tutorial.setOnDone(() -> tutorial = null);

        tutorial.addSpot(landingPage.getTitleLabel(),
                "Welcome!",
                "This is the Matrix Multiplication Visualizer.\nLet's walk through the interface!",
                TutorialOverlay.PopupPosition.BELOW);

        tutorial.addSpot(landingPage.getGridA(),
                "Matrix A",
                "Click cells to edit values.\nDrag the right pill to add columns,\nbottom pill to add rows.",
                TutorialOverlay.PopupPosition.BELOW);

        tutorial.addSpot(landingPage.getMulSign(),
                "Multiplication",
                "A \u00D7 B \u2014 columns of A must equal\nrows of B for valid multiplication.",
                TutorialOverlay.PopupPosition.ABOVE);

        tutorial.addSpot(landingPage.getGridB(),
                "Matrix B",
                "Same controls as Matrix A.\nResizing its rows auto-adjusts\nA's columns to stay valid.",
                TutorialOverlay.PopupPosition.ABOVE);

        tutorial.addSpot(landingPage.getCalcButton(),
                "Calculate",
                "Press to start the step-by-step\nmultiplication visualization!",
                TutorialOverlay.PopupPosition.ABOVE);

        tutorial.addSpot(landingPage.getHelpText(),
                "Need Help?",
                "This hint bar reminds you how\nresize and dimension linking work.\n\nEnjoy the app!",
                TutorialOverlay.PopupPosition.ABOVE);

        tutorial.showTutorial();
    }

    // ── Process tutorial ──
    private void showProcessTutorial() {
        // Always pause autoplay while tutorial is active
        processPage.stop();

        tutorial = new TutorialOverlay(getRootPane());
        tutorial.setProcessTutorial(true);
        // Do NOT resume autoplay after — user must press Play themselves
        tutorial.setOnDone(() -> tutorial = null);

        tutorial.addSpot(processPage.getHeaderTitle(),
                "Process Page",
                "This is where the multiplication\nhappens step by step!",
                TutorialOverlay.PopupPosition.BELOW);

        tutorial.addSpot(processPage.getGridA(),
                "Matrix A",
                "Watch as each row is multiplied\nwith columns of Matrix B.",
                TutorialOverlay.PopupPosition.BELOW);

        tutorial.addSpot(processPage.getGridB(),
                "Matrix B",
                "Each step highlights the cell\nbeing multiplied from Matrix B.",
                TutorialOverlay.PopupPosition.ABOVE);

        tutorial.addSpot(processPage.getCardViz(),
                "Visualization",
                "The equation and running sum\nare shown here for each step.",
                TutorialOverlay.PopupPosition.ABOVE);

        tutorial.addSpot(processPage.getControls(),
                "Playback Controls",
                "Use Previous/Next to step manually,\nor Play/Pause to auto-advance.",
                TutorialOverlay.PopupPosition.ABOVE);

        tutorial.showTutorial();
    }

    // ── page switching ──
    private void show(String page) {
        // Toggle hint button visibility
        landingHintBtn.setVisible(LANDING.equals(page));
        processHintBtn.setVisible(PROCESS.equals(page));

        switch (page) {
            case LANDING:
                landingPage.refresh();
                break;
            case PROCESS:
                processPage.start(true);
                // First-visit process tutorial
                if (!TutorialOverlay.hasVisitedProcess()) {
                    SwingUtilities.invokeLater(this::showProcessTutorial);
                }
                break;
            case RESULT:
                resultPage.showResult();
                break;
        }
        cards.show(cardPanel, page);
    }

    public static void main(String[] args) {
        // ── Platform-aware L&F setup ──
        // System L&F gives native window chrome, but we override
        // UIManager defaults so internal components match the dark theme.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Override defaults for consistent dark rendering
        // (critical on Windows L&F which defaults to light system colors)
        Color darkBg = Theme.BG_START;
        for (String key : new String[]{
                "Panel.background", "ScrollPane.background",
                "Viewport.background",
                "TextField.background", "Label.background",
                "Button.background", "TextArea.background"}) {
            UIManager.put(key, darkBg);
        }
        UIManager.put("Panel.foreground",     Theme.TEXT);
        UIManager.put("ScrollPane.foreground", Theme.TEXT);
        UIManager.put("Viewport.foreground",  Theme.TEXT);
        UIManager.put("TextField.foreground",  Theme.TEXT);
        UIManager.put("Label.foreground",     Theme.TEXT);
        UIManager.put("Button.foreground",    Theme.TEXT);
        UIManager.put("TextField.caretForeground", Theme.GRAD_BLUE);
        UIManager.put("ScrollPane.border",     BorderFactory.createEmptyBorder());
        UIManager.put("TextField.border",      BorderFactory.createEmptyBorder());

        SwingUtilities.invokeLater(() -> {
            MatrixMultiplicationApp app = new MatrixMultiplicationApp();
            app.setVisible(true);
        });
    }
}
