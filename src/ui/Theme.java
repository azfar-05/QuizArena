package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class Theme {

    /* ---------- ICONS ---------- */

    /** Simple downward arrow used for ComboBox dropdowns. */
    private static class ArrowIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(TEXT);
            int[] xs = {x, x + 8, x + 16};
            int[] ys = {y, y + 10, y};
            g2.fillPolygon(xs, ys, 3);
            g2.dispose();
        }
        @Override public int getIconWidth()  { return 16; }
        @Override public int getIconHeight() { return 10; }
    }


    /* ---------- COLOR PALETTE ---------- */

    public static final Color BG_TOP       = new Color(8, 10, 12);
    public static final Color BG_BOTTOM    = new Color(12, 14, 18);

    public static final Color CARD         = new Color(18, 20, 25, 230);
    public static final Color CARD_BORDER  = new Color(40, 40, 40, 160);

    public static final Color ACCENT       = new Color(46, 255, 94);
    public static final Color ACCENT_DARK  = new Color(28, 180, 60);
    public static final Color ACCENT_GLOW  = new Color(46, 255, 94, 80);

    public static final Color TEXT         = new Color(232, 234, 237);
    public static final Color SUBTEXT      = new Color(154, 160, 165);

    public static final Color DISABLED     = new Color(90, 95, 100);
    public static final Color SUCCESS      = new Color(46, 255, 94);
    public static final Color ERROR        = new Color(255, 90, 90);


    /* ---------- TYPOGRAPHY ---------- */

    public static final Font TITLE  = new Font("SansSerif", Font.BOLD, 26);
    public static final Font HEADER = new Font("SansSerif", Font.BOLD, 18);
    public static final Font BODY   = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BUTTON = new Font("SansSerif", Font.BOLD, 16);
    public static final Font MONO   = new Font("Monospaced", Font.BOLD, 16);


    /* ---------- SHAPE CONSTANTS ---------- */

    public static final int RADIUS_CARD   = 18;
    public static final int RADIUS_BUTTON = 14;


    /* ---------- BACKGROUND PANEL ---------- */

    /**
     * Root panel with vertical gradient + faint grid overlay.
     * Used only on the MainFrame background.
     */
    public static JPanel createBackgroundPanel() {
        return new ThemeBackgroundPanel();
    }

    public static void applyBackground(JComponent comp) {
        comp.setOpaque(true);
        comp.setBackground(BG_BOTTOM);
    }


    /* ---------- LABEL STYLING ---------- */

    public static void styleTitle(JLabel l) {
        l.setFont(TITLE);
        l.setForeground(ACCENT);
        l.setHorizontalAlignment(SwingConstants.CENTER);
    }

    public static void styleHeader(JLabel l) {
        l.setFont(HEADER);
        l.setForeground(TEXT);
    }

    public static void styleBody(JLabel l) {
        l.setFont(BODY);
        l.setForeground(SUBTEXT);
    }


    /* ---------- CARD / PANEL STYLING ---------- */

    public static void styleCard(JComponent c) {
        c.setOpaque(true);
        c.setBackground(CARD);
        c.setForeground(TEXT);
        c.setBorder(createCardBorder());
    }


    /* ---------- BUTTONS ---------- */

    public static void stylePrimaryButton(AbstractButton b) {
        b.setFont(BUTTON);
        b.setForeground(Color.BLACK);
        b.setBackground(ACCENT);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setBorder(createRoundedPadding());
        applyHoverGlow((JButton) b);
    }

    public static void styleSecondaryButton(AbstractButton b) {
        b.setFont(BUTTON);
        b.setForeground(ACCENT);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(createOutlineBorder(ACCENT));
        b.setFocusPainted(false);
        applyHoverGlow((JButton) b);
    }

    public static void styleNeutralButton(AbstractButton b) {
        b.setFont(BUTTON);
        b.setForeground(TEXT);
        b.setBackground(new Color(40, 42, 46));
        b.setOpaque(true);
        b.setBorder(createRoundedPaddingSmall());
        applyHoverGlow((JButton) b);
    }

    public static void styleOptionButton(AbstractButton b) {
        b.setFont(BUTTON);
        b.setForeground(Color.BLACK);
        b.setBackground(new Color(30, 32, 36));
        b.setOpaque(true);
        b.setBorder(createRoundedPaddingOption());
        applyHoverGlow((JButton) b);
    }


    /* ---------- TEXT FIELDS ---------- */

    public static void styleTextField(JTextField f) {
        f.setFont(BODY);
        f.setForeground(TEXT);
        f.setBackground(new Color(24, 26, 30));
        f.setBorder(createOutlineBorder(new Color(70, 70, 70)));
        f.setCaretColor(ACCENT);
        f.setOpaque(true);
    }


    /* ---------- COMBO BOX ---------- */

    public static void styleComboBox(JComboBox<?> cb) {
        cb.setEditable(false);
        cb.putClientProperty("JComboBox.isTableCellEditor", Boolean.TRUE);

        cb.setFont(BODY);
        cb.setForeground(TEXT);
        cb.setBackground(new Color(24, 26, 30));
        cb.setBorder(createOutlineBorder(new Color(70, 70, 70)));

        // Disable typing in the editor
        Component editor = cb.getEditor().getEditorComponent();
        if (editor instanceof JTextField tf) {
            tf.setEditable(false);
            tf.setFocusable(false);
            tf.setForeground(TEXT);
            tf.setBackground(new Color(24, 26, 30));
            tf.setCaretColor(new Color(0, 0, 0, 0));
            tf.setBorder(null);
        }

        // Render dropdown + selected value
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus
            ) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                label.setFont(BODY);
                label.setForeground(TEXT);
                label.setBackground(isSelected && index >= 0
                        ? new Color(40, 42, 46)
                        : new Color(24, 26, 30));

                return label;
            }
        });

        // Replace default macOS “three dots” control with custom arrow
        cb.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton();
                button.setBorder(null);
                button.setContentAreaFilled(false);
                button.setOpaque(false);
                button.setIcon(new ArrowIcon());
                return button;
            }
        });
    }


    /* ---------- TABLE ---------- */

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setForeground(TEXT);
        table.setBackground(new Color(18, 20, 25));
        table.setShowGrid(false);
        table.setRowHeight(28);

        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(new Color(20, 22, 26));
        header.setForeground(ACCENT);
        header.setFont(HEADER);
    }


    /* ---------- TIMER LABEL ---------- */

    public static void styleTimer(JLabel l) {
        l.setFont(MONO);
        l.setForeground(ACCENT);
        l.setHorizontalAlignment(SwingConstants.CENTER);
    }


    /* ---------- HOVER EFFECT ---------- */

    public static void applyHoverGlow(JButton b) {
        Color base = b.getBackground();
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBorder(createOutlineBorder(ACCENT));
                b.setBackground(ACCENT_DARK);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBorder(createRoundedPadding());
                b.setBackground(base);
            }
        });
    }


    /* ---------- BORDERS ---------- */

    private static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
    }

    private static Border createRoundedPadding() {
        return BorderFactory.createEmptyBorder(12, 14, 12, 14);
    }

    private static Border createRoundedPaddingSmall() {
        return BorderFactory.createEmptyBorder(8, 12, 8, 12);
    }

    private static Border createRoundedPaddingOption() {
        return BorderFactory.createEmptyBorder(12, 12, 12, 12);
    }

    private static Border createOutlineBorder(Color c) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(c, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        );
    }


    /* ---------- BACKGROUND PAINTER ---------- */

    private static class ThemeBackgroundPanel extends JPanel {
        ThemeBackgroundPanel() {
            setOpaque(true);
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth(), h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, h, BG_BOTTOM));
            g2.fillRect(0, 0, w, h);

            // faint horizontal glow lines
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.06f));
            g2.setColor(ACCENT_GLOW);

            for (int y = 0; y < h; y += 60) {
                g2.drawLine(0, y, w, y);
            }

            g2.dispose();
        }
    }

    private Theme() {}
}
