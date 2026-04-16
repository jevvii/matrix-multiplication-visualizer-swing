import javax.swing.*;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import java.util.prefs.Preferences;

/**
 * Spotlight-style tutorial overlay that dims the entire window except
 * a rounded cutout around the current feature.  Tooltip bubbles show
 * instructional text with Next / Back / Skip controls.
 * <p>
 * First-visit flag is persisted via {@link Preferences}
 * so the tutorial only auto-launches once.
 */
public class TutorialOverlay extends JPanel {

    // ── persistence ──
    private static final String PREF_KEY = "tutorialDone";
    private static final Preferences PREFS = Preferences.userNodeForPackage(TutorialOverlay.class);

    public static boolean hasVisited() {
        return PREFS.getBoolean(PREF_KEY, false);
    }

    public static void markVisited() {
        PREFS.putBoolean(PREF_KEY, true);
    }

    // ── step model ──
    static class Spot {
        final String title;
        final String body;
        final Rectangle target;
        final PopupPosition popupPos;

        Spot(String title, String body, Rectangle target, PopupPosition pos) {
            this.title = title; this.body = body; this.target = target; this.popupPos = pos;
        }
    }

    enum PopupPosition { ABOVE, BELOW, LEFT, RIGHT }

    // ── instance state ──
    private final JRootPane rootPane;
    private java.util.List<Spot> spots = new java.util.ArrayList<>();
    private int current = 0;
    private float alpha = 0f;
    private boolean dismissing = false;
    private java.util.Timer animTimer;

    // cached for painting
    private Rectangle spotRect;
    private String tipTitle, tipBody;
    private PopupPosition tipPos;

    // button hit regions (recalculated every paint)
    private Rectangle backBtnRect, nextBtnRect, skipBtnRect;

    // ── constructor ──
    public TutorialOverlay(JRootPane rootPane) {
        this.rootPane = rootPane;
        setOpaque(false);
        setLayout(null);
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    // ── build steps ──
    public void addSpot(Component c, String title, String body) {
        addSpot(c, title, body, PopupPosition.BELOW);
    }

    public void addSpot(Component c, String title, String body, PopupPosition pos) {
        Point p = SwingUtilities.convertPoint(c, 0, 0, rootPane);
        Dimension d = c.getSize();
        if (d.width == 0 || d.height == 0) d = c.getPreferredSize();
        Rectangle r = new Rectangle(p.x - 10, p.y - 10, d.width + 20, d.height + 20);
        spots.add(new Spot(title, body, r, pos));
    }

    // ── show / dismiss ──
    public void showTutorial() {
        if (spots.isEmpty()) return;
        current = 0;
        dismissing = false;
        alpha = 0f;
        backBtnRect = nextBtnRect = skipBtnRect = null;
        rootPane.getLayeredPane().add(this, JLayeredPane.POPUP_LAYER);
        setBounds(0, 0, rootPane.getWidth(), rootPane.getHeight());
        applyStep();
        startFadeIn();
    }

    public void dismiss() {
        dismissing = true;
        startFadeOut();
    }

    // ── navigation ──
    private void next() {
        if (current < spots.size() - 1) { current++; backBtnRect = nextBtnRect = skipBtnRect = null; applyStep(); repaint(); }
        else dismiss();
    }

    private void prev() {
        if (current > 0) { current--; backBtnRect = nextBtnRect = skipBtnRect = null; applyStep(); repaint(); }
    }

    private void skip() { dismiss(); }

    private void applyStep() {
        Spot s = spots.get(current);
        this.spotRect = s.target;
        this.tipTitle = s.title;
        this.tipBody  = s.body;
        this.tipPos   = s.popupPos;
    }

    // ── fade animation ──
    private void startFadeIn() {
        stopAnim();
        animTimer = new java.util.Timer("tutorialFade", true);
        animTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override public void run() {
                SwingUtilities.invokeLater(() -> {
                    alpha = Math.min(1f, alpha + 0.06f);
                    repaint();
                    if (alpha >= 1f) stopAnim();
                });
            }
        }, 0, 16);
    }

    private void startFadeOut() {
        stopAnim();
        animTimer = new java.util.Timer("tutorialFade", true);
        animTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override public void run() {
                SwingUtilities.invokeLater(() -> {
                    alpha = Math.max(0f, alpha - 0.08f);
                    repaint();
                    if (alpha <= 0f) {
                        stopAnim();
                        removeFromLayeredPane();
                    }
                });
            }
        }, 0, 16);
    }

    private void stopAnim() {
        if (animTimer != null) { animTimer.cancel(); animTimer = null; }
    }

    private void removeFromLayeredPane() {
        Container parent = getParent();
        if (parent != null) parent.remove(this);
        markVisited();
    }

    // ── painting ──
    @Override protected void paintComponent(Graphics g) {
        if (spotRect == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Dim layer with cutout
        Area dim = new Area(new Rectangle(0, 0, w, h));
        Area cutout = new Area(new RoundRectangle2D.Float(
                spotRect.x, spotRect.y, spotRect.width, spotRect.height, 16, 16));
        dim.subtract(cutout);

        g2.setColor(new Color(0, 0, 0, (int) (180 * alpha)));
        g2.fill(dim);

        // Spotlight glow border
        g2.setColor(new Color(0x42, 0x85, 0xF4, (int) (200 * alpha)));
        g2.setStroke(new BasicStroke(2.5f));
        g2.draw(new RoundRectangle2D.Float(
                spotRect.x, spotRect.y, spotRect.width, spotRect.height, 16, 16));

        // Tooltip bubble
        paintTooltip(g2, w, h);
        g2.dispose();
    }

    private void paintTooltip(Graphics2D g2, int panelW, int panelH) {
        FontMetrics fmTitle = g2.getFontMetrics(Theme.FONT_HEADING);
        FontMetrics fmBody  = g2.getFontMetrics(Theme.FONT_BODY);
        FontMetrics fmSmall = g2.getFontMetrics(Theme.FONT_SMALL);

        // Measure text
        String[] lines = tipBody.split("\n");
        int maxLineW = 0;
        for (String ln : lines) maxLineW = Math.max(maxLineW, fmBody.stringWidth(ln));
        int titleW = fmTitle.stringWidth(tipTitle);
        int textW  = Math.max(titleW, maxLineW);

        // Step indicator
        String stepText = (current + 1) + " / " + spots.size();
        int stepW = fmSmall.stringWidth(stepText);

        int pad = 16;
        int btnRowW = 260;
        int bubbleW = Math.max(Math.max(textW, stepW) + pad * 2 + 8, btnRowW + pad * 2);
        int titleH = fmTitle.getHeight() + 6;
        int bodyH  = lines.length * (fmBody.getHeight() + 2);
        int stepH  = fmSmall.getHeight() + 10;
        int btnH   = 34;
        int bubbleH = titleH + bodyH + stepH + btnH + pad * 2 + 8;

        // Position bubble
        int bx, by;
        int arrowSize = 12;
        switch (tipPos) {
            case ABOVE:
                bx = spotRect.x + spotRect.width / 2 - bubbleW / 2;
                by = spotRect.y - bubbleH - arrowSize;
                break;
            case BELOW:
                bx = spotRect.x + spotRect.width / 2 - bubbleW / 2;
                by = spotRect.y + spotRect.height + arrowSize;
                break;
            case LEFT:
                bx = spotRect.x - bubbleW - arrowSize;
                by = spotRect.y + spotRect.height / 2 - bubbleH / 2;
                break;
            case RIGHT:
                bx = spotRect.x + spotRect.width + arrowSize;
                by = spotRect.y + spotRect.height / 2 - bubbleH / 2;
                break;
            default:
                bx = spotRect.x;
                by = spotRect.y + spotRect.height + arrowSize;
        }

        // Clamp to visible area
        bx = Math.max(8, Math.min(panelW - bubbleW - 8, bx));
        by = Math.max(8, Math.min(panelH - bubbleH - 8, by));

        // Bubble background
        int a = (int) (255 * alpha);
        g2.setColor(new Color(0x1E, 0x1E, 0x3A, a));
        g2.fillRoundRect(bx, by, bubbleW, bubbleH, 14, 14);

        // Gradient border
        g2.setPaint(new GradientPaint(bx, by, new Color(0x42, 0x85, 0xF4, a),
                bx + bubbleW, by + bubbleH, new Color(0x9B, 0x72, 0xCB, a)));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(bx, by, bubbleW, bubbleH, 14, 14);

        int cx = bx + pad;
        int cy = by + pad;

        // Title
        g2.setFont(Theme.FONT_HEADING);
        g2.setColor(new Color(0xFF, 0xFF, 0xFF, a));
        g2.drawString(tipTitle, cx, cy + fmTitle.getAscent());
        cy += titleH;

        // Body lines
        g2.setFont(Theme.FONT_BODY);
        g2.setColor(new Color(0xA0, 0xB0, 0xD0, a));
        for (String ln : lines) {
            g2.drawString(ln, cx, cy + fmBody.getAscent());
            cy += fmBody.getHeight() + 2;
        }

        // Step indicator
        cy += 4;
        g2.setFont(Theme.FONT_SMALL);
        g2.setColor(new Color(0x60, 0x70, 0x90, a));
        g2.drawString(stepText, cx, cy + fmSmall.getAscent());
        cy += stepH;

        // ── Navigation buttons ──
        int btnY = cy;
        int btnPad = 8;
        int xCursor = cx;

        // Back button
        if (current > 0) {
            int bw = 80;
            backBtnRect = new Rectangle(xCursor, btnY, bw, btnH);
            drawPillButton(g2, backBtnRect, "\u25C1 Back", a, false);
            xCursor += bw + btnPad;
        } else {
            backBtnRect = null;
        }

        // Next / Done button
        {
            String label = (current == spots.size() - 1) ? "Done \u2713" : "Next \u25B7";
            int bw = 90;
            nextBtnRect = new Rectangle(xCursor, btnY, bw, btnH);
            drawPillButton(g2, nextBtnRect, label, a, true);
            xCursor += bw + btnPad;
        }

        // Skip button
        {
            int bw = 60;
            skipBtnRect = new Rectangle(xCursor, btnY, bw, btnH);
            drawPillButton(g2, skipBtnRect, "Skip", a, false);
        }
    }

    private void drawPillButton(Graphics2D g2, Rectangle r, String text, int alpha, boolean primary) {
        int a = alpha;
        if (primary) {
            g2.setPaint(new GradientPaint(r.x, r.y, new Color(0x42, 0x85, 0xF4, a),
                    r.x + r.width, r.y + r.height, new Color(0x9B, 0x72, 0xCB, a)));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
            g2.setFont(Theme.FONT_BTN);
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, a));
        } else {
            g2.setColor(new Color(0x3A, 0x3A, 0x5C, a));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
            g2.setColor(new Color(0x3A, 0x3A, 0x6A, a));
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(new Color(0xA0, 0xB0, 0xD0, a));
        }
        FontMetrics fm = g2.getFontMetrics();
        int tx = r.x + (r.width - fm.stringWidth(text)) / 2;
        int ty = r.y + (r.height - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
    }

    // ── click handling ──
    private void handleClick(int mx, int my) {
        if (backBtnRect != null && backBtnRect.contains(mx, my))  prev();
        else if (nextBtnRect != null && nextBtnRect.contains(mx, my)) next();
        else if (skipBtnRect != null && skipBtnRect.contains(mx, my)) skip();
    }
}
