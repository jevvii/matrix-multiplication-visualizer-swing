import javax.swing.*;
import java.awt.*;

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

    public MatrixMultiplicationApp() {
        super("Matrix Multiplication Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 750));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_START);

        // Pages
        landingPage = new LandingPage(ctx, () -> show(PROCESS));
        processPage = new ProcessPage(ctx, () -> show(LANDING), () -> show(RESULT));
        resultPage  = new ResultPage(ctx, () -> { ctx.reset(); show(LANDING); });

        cardPanel.setOpaque(false);
        cardPanel.add(landingPage, LANDING);
        cardPanel.add(processPage, PROCESS);
        cardPanel.add(resultPage, RESULT);

        setContentPane(cardPanel);
        show(LANDING);

        // First-visit tutorial
        if (!TutorialOverlay.hasVisited()) {
            SwingUtilities.invokeLater(this::launchTutorial);
        }
    }

    private void show(String page) {
        switch (page) {
            case LANDING:
                landingPage.refresh();
                break;
            case PROCESS:
                processPage.start();
                break;
            case RESULT:
                resultPage.showResult();
                break;
        }
        cards.show(cardPanel, page);
    }

    private void launchTutorial() {
        tutorial = new TutorialOverlay(getRootPane());

        // Spotlight each major UI element on the landing page
        tutorial.addSpot(landingPage.getTitleLabel(),
                "Welcome!",
                "This is the Matrix Multiplication Visualizer.\nLet's walk through the interface!",
                TutorialOverlay.PopupPosition.BELOW);

        tutorial.addSpot(landingPage.getGridA(),
                "Matrix A",
                "Edit cell values by clicking them.\nDrag the right pill to add columns,\nbottom pill to add rows.",
                TutorialOverlay.PopupPosition.BELOW);

        tutorial.addSpot(landingPage.getMulSign(),
                "Multiplication Operator",
                "A \u00D7 B \u2014 columns of A must equal\nrows of B for valid multiplication.",
                TutorialOverlay.PopupPosition.BELOW);

        tutorial.addSpot(landingPage.getGridB(),
                "Matrix B",
                "Same controls as Matrix A.\nResizing its rows auto-adjusts\nA's columns to stay valid.",
                TutorialOverlay.PopupPosition.BELOW);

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

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            MatrixMultiplicationApp app = new MatrixMultiplicationApp();
            app.setVisible(true);
        });
    }
}
