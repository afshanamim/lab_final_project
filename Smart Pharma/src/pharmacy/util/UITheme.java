package pharmacy.util;

import java.awt.*;

/**
 * Centralized UI theme constants for a consistent, modern look.
 */
public class UITheme {

    // Color Palette
    public static final Color PRIMARY        = new Color(37, 99, 235);    // Blue
    public static final Color PRIMARY_DARK   = new Color(29, 78, 216);    // Darker blue
    public static final Color PRIMARY_LIGHT  = new Color(219, 234, 254);  // Light blue bg
    public static final Color ACCENT         = new Color(16, 185, 129);   // Green (success)
    public static final Color ACCENT_DARK    = new Color(5, 150, 105);
    public static final Color DANGER         = new Color(239, 68, 68);    // Red
    public static final Color DANGER_LIGHT   = new Color(254, 226, 226);
    public static final Color WARNING        = new Color(245, 158, 11);   // Amber
    public static final Color WARNING_LIGHT  = new Color(254, 243, 199);
    public static final Color SIDEBAR_BG     = new Color(15, 23, 42);     // Dark navy
    public static final Color SIDEBAR_HOVER  = new Color(30, 41, 59);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color BODY_BG        = new Color(241, 245, 249);  // Light gray
    public static final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color TEXT_WHITE     = Color.WHITE;
    public static final Color TABLE_HEADER   = new Color(248, 250, 252);
    public static final Color TABLE_STRIPE   = new Color(241, 245, 249);
    public static final Color BORDER         = new Color(226, 232, 240);

    // Fonts
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING    = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEADING = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD       = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SIDEBAR    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SIDEBAR_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    // Dimensions
    public static final int SIDEBAR_WIDTH = 220;
    public static final int TOPBAR_HEIGHT = 60;
    public static final int CARD_RADIUS   = 12;
    public static final Insets CARD_INSETS = new Insets(16, 20, 16, 20);

    // Helper: create styled button
    public static javax.swing.JButton createButton(String text, Color bg, Color fg) {
        javax.swing.JButton btn = new javax.swing.JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 36));
        return btn;
    }

    // Helper: create styled text field
    public static javax.swing.JTextField createTextField() {
        javax.swing.JTextField field = new javax.swing.JTextField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER, 1, true),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setPreferredSize(new Dimension(180, 34));
        return field;
    }
}
