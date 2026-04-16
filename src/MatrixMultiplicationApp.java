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

    private JButton hintBtn;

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
        show(LANDING);

        installHintButton();

        if (!TutorialOverlay.hasVisited()) {
            SwingUtilities.invokeLater(this::showLandingTutorial);
        }
    }

    // ── Hint button ──
    private void installHintButton() {
        JPanel glass = new JPanel(null) {
            @Override public boolean contains(int x, int y) {
                return hintBtn != null && hintBtn.getBounds().contains(x, y);
            }
        };
        glass.setOpaque(false);

        hintBtn = new JButton("?");
        hintBtn.setFont(Theme.FONT_BTN.deriveFont(Font.BOLD, 16));
        hintBtn.setForeground(Theme.TEXT);
        hintBtn.setContentAreaFilled(false);
        hintBtn.setBorderPainted(false);
        hintBtn.setFocusPainted(false);
        hintBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        hintBtn.setToolTipText("Show tutorial guide");
        hintBtn.setOpaque(false);
        hintBtn.setMargin(new Insets(0, 0, 0, 0));
        hintBtn.setBounds(0, 0, 44, 36);
        hintBtn.addActionListener(e -> onHintClicked());

        glass.add(hintBtn);
        glass.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                hintBtn.setBounds(glass.getWidth() - 56, 10, 44, 36);
            }
        });

        setGlassPane(glass);
        glass.setVisible(true);
    }

    private void onHintClicked() {
        if (tutorial != null && tutorial.isShowing()) {
            tutorial.forceRemove();
            tutorial = null;
        }
        showLandingTutorial();
    }

    // ── Tutorial ──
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

    // ── page switching ──
    private void show(String page) {
        switch (page) {
            case LANDING:
                landingPage.refresh();
                break;
            case PROCESS:
                processPage.start(true);
                break;
            case RESULT:
                resultPage.showResult();
                break;
        }
        cards.show(cardPanel, page);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            MatrixMultiplicationApp app = new MatrixMultiplicationApp();
            app.setVisible(true);
        });
    }
}
