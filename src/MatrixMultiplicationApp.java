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

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            MatrixMultiplicationApp app = new MatrixMultiplicationApp();
            app.setVisible(true);
        });
    }
}
