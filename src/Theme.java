import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Centralised theme — Gemini-inspired gradient palette, fonts,
 * and reusable component factories for the dark UI.
 */
public final class Theme {

    private Theme() {}

    // ── Gradient palette (Gemini blue → purple → pink) ──
    public static final Color GRAD_BLUE   = new Color(0x42, 0x85, 0xF4);
    public static final Color GRAD_PURPLE = new Color(0x9B, 0x72, 0xCB);
    public static final Color GRAD_PINK   = new Color(0xD9, 0x65, 0x70);
    public static final Color GRAD_CYAN   = new Color(0x4F, 0xAC, 0xFE);
    public static final Color GRAD_TEAL   = new Color(0x00, 0xE5, 0xFF);

    // ── Surfaces ──
    public static final Color BG_START       = new Color(0x0F, 0x0C, 0x29);
    public static final Color BG_END         = new Color(0x1A, 0x1A, 0x2E);
    public static final Color SURFACE        = new Color(0x1E, 0x1E, 0x3A);
    public static final Color SURFACE_LIGHT  = new Color(0x28, 0x28, 0x48);
    public static final Color SURFACE_BORDER = new Color(0x3A, 0x3A, 0x5C);

    // ── Text ──
    public static final Color TEXT           = Color.WHITE;
    public static final Color TEXT_SECONDARY = new Color(0xA0, 0xB0, 0xD0);
    public static final Color TEXT_MUTED     = new Color(0x60, 0x70, 0x90);

    // ── Cell sizing ──
    public static final int CELL_SIZE   = 56;
    public static final int CELL_RADIUS = 12;
    public static final int CELL_PAD_H  = 10;
    public static final int GAP         = 10;
    public static final int MAX_DIM    = 8;

    // ── Cell colours ──
    public static final Color CELL_BG              = new Color(0x25, 0x25, 0x50);
    public static final Color CELL_BORDER          = new Color(0x3A, 0x3A, 0x6A);
    public static final Color CELL_FOCUS           = new Color(0x66, 0x7E, 0xEA);
    public static final Color CELL_HL_A_BG         = new Color(0x3A, 0x2E, 0x6E);
    public static final Color CELL_HL_A_BORDER     = GRAD_PURPLE;
    public static final Color CELL_HL_B_BG         = new Color(0x1A, 0x3A, 0x5E);
    public static final Color CELL_HL_B_BORDER     = GRAD_BLUE;
    public static final Color CELL_HL_CUR_BG       = new Color(0x4A, 0x2E, 0x20);
    public static final Color CELL_HL_CUR_BORDER   = GRAD_PINK;
    public static final Color CELL_HL_RESULT_BG    = new Color(0x1A, 0x35, 0x3A);
    public static final Color CELL_HL_RESULT_BORDER= GRAD_TEAL;

    // ── Fonts (runtime detection) ──
    public static final String FONT_FAMILY;
    static {
        String family = "SansSerif";
        try {
            String[] avail = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames();
            for (String c : new String[]{
                    "Inter", "Segoe UI", "SF Pro Display", "Roboto", "Ubuntu"}) {
                for (String a : avail) {
                    if (a.equals(c)) { family = c; break; }
                }
                if (!family.equals("SansSerif")) break;
            }
        } catch (Exception ignored) {}
        FONT_FAMILY = family;
    }

    public static final Font FONT_TITLE     = new Font(FONT_FAMILY, Font.BOLD, 36);
    public static final Font FONT_SUBTITLE  = new Font(FONT_FAMILY, Font.PLAIN, 16);
    public static final Font FONT_HEADING   = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_BODY      = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_SMALL     = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BTN       = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BTN_BIG   = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_CELL      = new Font("Monospaced", Font.PLAIN, 16);
    public static final Font FONT_CELL_BOLD = new Font("Monospaced", Font.BOLD, 16);
    public static final Font FONT_CELL_RES  = new Font("Monospaced", Font.BOLD, 18);

    // ── Gradient painting helpers ──

    public static void paintVGradient(Graphics g, int x, int y, int w, int h,
                                       Color start, Color end) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(x, y, start, x, y + h, end));
        g2.fillRect(x, y, w, h);
        g2.dispose();
    }

    public static void paintGradRoundRect(Graphics g, int x, int y, int w, int h,
                                           int r, Color start, Color end) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(x, y, start, x + w, y + h, end));
        g2.fillRoundRect(x, y, w, h, r, r);
        g2.dispose();
    }

    // ── Component factories ──

    /** Rounded gradient button with hover colour shift. */
    public static JButton gradientButton(String text, int radius) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color s = getModel().isRollover() ? GRAD_CYAN : GRAD_BLUE;
                Color e = getModel().isRollover() ? GRAD_PINK : GRAD_PURPLE;
                g2.setPaint(new GradientPaint(0, 0, s, getWidth(), getHeight(), e));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        radius, radius);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean contains(int x, int y) {
                return new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(),
                        radius, radius).contains(x, y);
            }
        };
        btn.setFont(FONT_BTN);
        btn.setForeground(TEXT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Large primary CTA button. */
    public static JButton primaryButton(String text) {
        JButton btn = gradientButton(text, 28);
        btn.setFont(FONT_BTN_BIG);
        return btn;
    }

    /** Small control button. */
    public static JButton controlButton(String text) {
        return gradientButton(text, 20);
    }

    /** Outlined button (border-only, fill on hover). */
    public static JButton outlineButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setPaint(new GradientPaint(0, 0, GRAD_BLUE,
                            getWidth(), getHeight(), GRAD_PURPLE));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                            20, 20);
                }
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, GRAD_BLUE,
                        getWidth(), getHeight(), GRAD_PURPLE));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3,
                        20, 20);
                g2.dispose();
            }
            @Override public boolean contains(int x, int y) {
                return new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(),
                        20, 20).contains(x, y);
            }
        };
        btn.setFont(FONT_BTN);
        btn.setForeground(TEXT_SECONDARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** JPanel that paints a vertical gradient background. */
    public static JPanel gradientPanel(LayoutManager layout, Color start, Color end) {
        return new JPanel(layout) {
            @Override protected void paintComponent(Graphics g) {
                paintVGradient(g, 0, 0, getWidth(), getHeight(), start, end);
                super.paintComponent(g);
            }
        };
    }

    /** Dark surface card with rounded corners. */
    public static JPanel surfaceCard(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        16, 16);
                g2.setColor(SURFACE_BORDER);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                        16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        return p;
    }

    public static JPanel surfaceCard() {
        return surfaceCard(new BorderLayout());
    }

    /** Operator circle (×, =) with gradient fill. */
    public static JPanel operatorCircle(String text, Color start, Color end) {
        JPanel c = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                paintGradRoundRect(g, 0, 0, getWidth(), getHeight(), 28,
                        start, end);
                super.paintComponent(g);
            }
        };
        c.setOpaque(false);
        c.setPreferredSize(new Dimension(56, 56));
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT_FAMILY, Font.BOLD, 24));
        l.setForeground(TEXT);
        c.add(l);
        return c;
    }

    // ── Rounded cell components ──

    /** Editable rounded text-field cell for matrix grids. */
    public static class RoundCellField extends JTextField {
        private Color cellBg = CELL_BG;
        private Color cellBorder = CELL_BORDER;

        public RoundCellField(String text) {
            super(text);
            setOpaque(false);
            setHorizontalAlignment(CENTER);
            setFont(FONT_CELL);
            setForeground(TEXT);
            setCaretColor(GRAD_BLUE);
            setMargin(new Insets(0, CELL_PAD_H, 0, CELL_PAD_H));
            setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? cellBg : new Color(0x1A, 0x1A, 0x3A));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    CELL_RADIUS, CELL_RADIUS);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Color border = hasFocus() ? CELL_FOCUS : cellBorder;
            g2.setColor(border);
            g2.setStroke(new BasicStroke(hasFocus() ? 2f : 1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    CELL_RADIUS, CELL_RADIUS);
            g2.dispose();
        }

        @Override public void setBackground(Color bg) { this.cellBg = bg; repaint(); }
        @Override public Color getBackground()        { return cellBg; }
        public void setCellBorderColor(Color c)       { this.cellBorder = c; repaint(); }
    }

    /** Read-only rounded label cell for result / display grids. */
    public static class RoundCellLabel extends JLabel {
        private Color cellBg    = CELL_BG;
        private Color cellBord  = CELL_BORDER;

        public RoundCellLabel(String text) {
            super(text, SwingConstants.CENTER);
            setOpaque(false);
            setFont(FONT_CELL);
            setForeground(TEXT);
            setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(cellBg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    CELL_RADIUS, CELL_RADIUS);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(cellBord);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    CELL_RADIUS, CELL_RADIUS);
            g2.dispose();
        }

        @Override public void setBackground(Color bg) { this.cellBg = bg; repaint(); }
        @Override public Color getBackground()        { return cellBg; }
        public void setCellBorder(Color c)             { this.cellBord = c; repaint(); }
    }
}
