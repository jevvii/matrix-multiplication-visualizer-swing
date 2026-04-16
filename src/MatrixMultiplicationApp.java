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

    // Hint button lives in the glass pane overlay (top-right corner)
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

        // Hint button — always visible top-right
        installHintButton();

        // First-visit tutorial
        if (!TutorialOverlay.hasVisited()) {
            SwingUtilities.invokeLater(this::showLandingTutorial);
        }
    }

    // ── Hint button ──
    private void installHintButton() {
        JPanel glass = new JPanel(null);
        glass.setOpaque(false);

        hintBtn = new JButton("?");
        hintBtn.setFont(Theme.FONT_BTN.deriveFont(Font.BOLD, 16));
        hintBtn.setForeground(Theme.TEXT);
        hintBtn.setContentAreaFilled(false);
        hintBtn.setBorderPainted(false);
        hintBtn.setFocusPainted(false);
        hintBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        hintBtn.setToolTipText("Show tutorial guide");
        hintBtn.setBounds(0, 0, 36, 36);   // will be repositioned
        hintBtn.addActionListener(e -> showCurrentTutorial());

        glass.add(hintBtn);
        glass.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                hintBtn.setBounds(glass.getWidth() - 48, 8, 36, 36);
            }
        });

        setGlassPane(glass);
        glass.setVisible(true);
    }

    // ── Tutorial dispatch ──
    private void showCurrentTutorial() {
        // Determine which page is currently showing and build appropriate tutorial
        Component visible = null;
        for (Component c : cardPanel.getComponents()) {
            if (c.isVisible()) { visible = c; break; }
        }
        if (visible == processPage) showProcessTutorial();
        else showLandingTutorial();
    }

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
                TutorialOverlay.PopupPosition.ABOVE);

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

    private void showProcessTutorial() {
        // Pause autoplay while tutorial is active
        processPage.stop();

        tutorial = new TutorialOverlay(getRootPane());
        tutorial.setOnDone(() -> {
            tutorial = null;
            // Resume autoplay after tutorial finishes
            processPage.resumeAutoPlay();
        });

        tutorial.addSpot(processPage.getHeaderTitle(),
                "Process Page",
                "This is where the multiplication\nhappens step by step!",
                TutorialOverlay.PopupPosition.BELOW);

        tutorial.addSpot(processPage.getGridA(),
                "Matrix A",
                "Watch as each row is multiplied\nwith columns of Matrix B.",
                TutorialOverlay.PopupPosition.ABOVE);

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
