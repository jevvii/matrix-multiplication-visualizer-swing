import javax.swing.*;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import java.util.prefs.Preferences;

/**
 * Spotlight-style tutorial overlay.  Dims the entire window except
 * a rounded cutout around the current feature.  Tooltip bubble with
 * Next / Back / Skip controls.
 */
public class TutorialOverlay extends JPanel {

    private static final String PREF_KEY = "tutorialDone";
    private static final String PREF_PROCESS_KEY = "tutorialProcessDone";
    private static final Preferences PREFS = Preferences.userNodeForPackage(TutorialOverlay.class);

    public static boolean hasVisited()    { return PREFS.getBoolean(PREF_KEY, false); }
    public static void markVisited()      { PREFS.putBoolean(PREF_KEY, true); }
    public static void resetVisited()     { PREFS.putBoolean(PREF_KEY, false); }

    public static boolean hasVisitedProcess()    { return PREFS.getBoolean(PREF_PROCESS_KEY, false); }
    public static void markVisitedProcess()      { PREFS.putBoolean(PREF_PROCESS_KEY, true); }
    public static void resetVisitedProcess()     { PREFS.putBoolean(PREF_PROCESS_KEY, false); }

    static class Spot {
        final String title, body;
        final Rectangle target;
        final PopupPosition popupPos;
        Spot(String t, String b, Rectangle r, PopupPosition p) { title=t; body=b; target=r; popupPos=p; }
    }

    enum PopupPosition { ABOVE, BELOW, LEFT, RIGHT }

    private final JRootPane rootPane;
    private final java.util.List<Spot> spots = new java.util.ArrayList<>();
    private int current = 0;
    private float alpha = 0f;
    private boolean dismissing = false;
    private java.util.Timer animTimer;
    private Rectangle spotRect;
    private String tipTitle, tipBody;
    private PopupPosition tipPos;
    private Rectangle backBtnRect, nextBtnRect, skipBtnRect;
    private Runnable onDone;
    private boolean isProcessTutorial = false;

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

    public void setOnDone(Runnable r)      { this.onDone = r; }
    public void clearSpots()               { spots.clear(); current = 0; }
    public boolean isShowing()              { return getParent() != null; }
    public void setProcessTutorial(boolean v) { this.isProcessTutorial = v; }

    public void addSpot(Component c, String title, String body) {
        addSpot(c, title, body, PopupPosition.ABOVE);
    }

    public void addSpot(Component c, String title, String body, PopupPosition pos) {
        Point p = SwingUtilities.convertPoint(c, 0, 0, rootPane);
        Dimension d = c.getSize();
        if (d.width == 0 || d.height == 0) d = c.getPreferredSize();
        Rectangle r = new Rectangle(p.x - 8, p.y - 8, d.width + 16, d.height + 16);
        spots.add(new Spot(title, body, r, pos));
    }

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

    /** Force immediate removal without animation (for page transitions). */
    public void forceRemove() {
        stopAnim();
        alpha = 0f;
        Container p = getParent();
        if (p != null) {
            p.remove(this);
            p.revalidate();
            p.repaint();
        }
    }

    private void next() {
        if (current < spots.size() - 1) {
            current++; backBtnRect = nextBtnRect = skipBtnRect = null; applyStep(); repaint();
        } else dismiss();
    }

    private void prev() {
        if (current > 0) { current--; backBtnRect = nextBtnRect = skipBtnRect = null; applyStep(); repaint(); }
    }

    private void skip() { dismiss(); }

    private void applyStep() {
        Spot s = spots.get(current);
        spotRect = s.target; tipTitle = s.title; tipBody = s.body; tipPos = s.popupPos;
    }

    // ── fade ──
    private void startFadeIn() {
        stopAnim();
        animTimer = new java.util.Timer("tutFade", true);
        animTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override public void run() { SwingUtilities.invokeLater(() -> { alpha = Math.min(1f, alpha+0.06f); repaint(); if(alpha>=1f) stopAnim(); }); }
        }, 0, 16);
    }

    private void startFadeOut() {
        stopAnim();
        animTimer = new java.util.Timer("tutFade", true);
        animTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override public void run() { SwingUtilities.invokeLater(() -> { alpha = Math.max(0f, alpha-0.08f); repaint(); if(alpha<=0f){ stopAnim(); removeFromLayeredPane(); } }); }
        }, 0, 16);
    }

    private void stopAnim() { if (animTimer!=null) { animTimer.cancel(); animTimer=null; } }

    private void removeFromLayeredPane() {
        Container p = getParent();
        if (p != null) {
            p.remove(this);
            p.revalidate();
            p.repaint();
        }
        markVisited();
        if (isProcessTutorial) markVisitedProcess();
        if (onDone != null) onDone.run();
    }

    // ── painting ──
    @Override protected void paintComponent(Graphics g) {
        if (spotRect == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        Area dim = new Area(new Rectangle(0, 0, w, h));
        dim.subtract(new Area(new RoundRectangle2D.Float(spotRect.x, spotRect.y, spotRect.width, spotRect.height, 16, 16)));
        g2.setColor(new Color(0, 0, 0, (int)(180*alpha)));
        g2.fill(dim);

        g2.setColor(new Color(0x42, 0x85, 0xF4, (int)(200*alpha)));
        g2.setStroke(new BasicStroke(2.5f));
        g2.draw(new RoundRectangle2D.Float(spotRect.x, spotRect.y, spotRect.width, spotRect.height, 16, 16));

        paintTooltip(g2, w, h);
        g2.dispose();
    }

    private void paintTooltip(Graphics2D g2, int panelW, int panelH) {
        FontMetrics fmTitle = g2.getFontMetrics(Theme.FONT_HEADING);
        FontMetrics fmBody  = g2.getFontMetrics(Theme.FONT_BODY);
        FontMetrics fmSmall = g2.getFontMetrics(Theme.FONT_SMALL);

        String[] lines = tipBody.split("\n");
        int maxLineW = 0;
        for (String ln : lines) maxLineW = Math.max(maxLineW, fmBody.stringWidth(ln));
        int textW = Math.max(fmTitle.stringWidth(tipTitle), maxLineW);
        String stepText = (current+1) + " / " + spots.size();

        int pad = 18, btnRowW = 260;
        int bubbleW = Math.max(textW + pad*2 + 8, btnRowW + pad*2);
        int titleH = fmTitle.getHeight() + 6;
        int bodyH  = lines.length * (fmBody.getHeight() + 2);
        int stepH  = fmSmall.getHeight() + 10;
        int btnH   = 34;
        int bubbleH = titleH + bodyH + stepH + btnH + pad*2 + 8;
        int arrowSize = 14;

        int bx, by;
        switch (tipPos) {
            case ABOVE:
                bx = spotRect.x + spotRect.width/2 - bubbleW/2;
                by = spotRect.y - bubbleH - arrowSize;
                break;
            case BELOW:
                bx = spotRect.x + spotRect.width/2 - bubbleW/2;
                by = spotRect.y + spotRect.height + arrowSize;
                break;
            case LEFT:
                bx = spotRect.x - bubbleW - arrowSize;
                by = spotRect.y + spotRect.height/2 - bubbleH/2;
                break;
            case RIGHT:
                bx = spotRect.x + spotRect.width + arrowSize;
                by = spotRect.y + spotRect.height/2 - bubbleH/2;
                break;
            default:
                bx = spotRect.x; by = spotRect.y - bubbleH - arrowSize;
        }

        // Smart fallback: if ABOVE goes off-screen top, flip to BELOW
        if (tipPos == PopupPosition.ABOVE && by < 4) {
            by = spotRect.y + spotRect.height + arrowSize;
        }
        // If BELOW goes off-screen bottom, flip to ABOVE
        if (tipPos == PopupPosition.BELOW && by + bubbleH > panelH - 4) {
            by = spotRect.y - bubbleH - arrowSize;
        }

        bx = Math.max(8, Math.min(panelW - bubbleW - 8, bx));
        by = Math.max(8, Math.min(panelH - bubbleH - 8, by));

        int a = (int)(255*alpha);

        g2.setColor(new Color(0x1E, 0x1E, 0x3A, a));
        g2.fillRoundRect(bx, by, bubbleW, bubbleH, 14, 14);
        g2.setPaint(new GradientPaint(bx, by, new Color(0x42,0x85,0xF4,a), bx+bubbleW, by+bubbleH, new Color(0x9B,0x72,0xCB,a)));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(bx, by, bubbleW, bubbleH, 14, 14);

        int cx = bx + pad, cy = by + pad;

        g2.setFont(Theme.FONT_HEADING); g2.setColor(new Color(0xFF,0xFF,0xFF,a));
        g2.drawString(tipTitle, cx, cy + fmTitle.getAscent()); cy += titleH;

        g2.setFont(Theme.FONT_BODY); g2.setColor(new Color(0xA0,0xB0,0xD0,a));
        for (String ln : lines) { g2.drawString(ln, cx, cy+fmBody.getAscent()); cy += fmBody.getHeight()+2; }

        cy += 4;
        g2.setFont(Theme.FONT_SMALL); g2.setColor(new Color(0x60,0x70,0x90,a));
        g2.drawString(stepText, cx, cy + fmSmall.getAscent()); cy += stepH;

        int btnY = cy, xCur = cx, btnPad = 8;
        backBtnRect = nextBtnRect = skipBtnRect = null;

        if (current > 0) {
            backBtnRect = new Rectangle(xCur, btnY, 80, btnH);
            drawPillBtn(g2, backBtnRect, "\u25C1 Back", a, false);
            xCur += 80 + btnPad;
        }
        String label = (current == spots.size()-1) ? "Done \u2713" : "Next \u25B7";
        nextBtnRect = new Rectangle(xCur, btnY, 90, btnH);
        drawPillBtn(g2, nextBtnRect, label, a, true); xCur += 90 + btnPad;
        skipBtnRect = new Rectangle(xCur, btnY, 60, btnH);
        drawPillBtn(g2, skipBtnRect, "Skip", a, false);
    }

    private void drawPillBtn(Graphics2D g2, Rectangle r, String text, int a, boolean primary) {
        if (primary) {
            g2.setPaint(new GradientPaint(r.x, r.y, new Color(0x42,0x85,0xF4,a), r.x+r.width, r.y+r.height, new Color(0x9B,0x72,0xCB,a)));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
            g2.setFont(Theme.FONT_BTN); g2.setColor(new Color(0xFF,0xFF,0xFF,a));
        } else {
            g2.setColor(new Color(0x3A,0x3A,0x5C,a)); g2.fillRoundRect(r.x,r.y,r.width,r.height,8,8);
            g2.setColor(new Color(0x3A,0x3A,0x6A,a)); g2.setStroke(new BasicStroke(1)); g2.drawRoundRect(r.x,r.y,r.width,r.height,8,8);
            g2.setFont(Theme.FONT_SMALL); g2.setColor(new Color(0xA0,0xB0,0xD0,a));
        }
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, r.x + (r.width - fm.stringWidth(text))/2, r.y + (r.height - fm.getHeight())/2 + fm.getAscent());
    }

    private void handleClick(int mx, int my) {
        if (backBtnRect!=null && backBtnRect.contains(mx,my)) prev();
        else if (nextBtnRect!=null && nextBtnRect.contains(mx,my)) next();
        else if (skipBtnRect!=null && skipBtnRect.contains(mx,my)) skip();
    }
}
