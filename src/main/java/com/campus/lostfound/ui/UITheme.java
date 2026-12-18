package com.campus.lostfound.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Centralized styling, colors, fonts, and component factories for a
 * clean, cohesive, and professional university desktop interface.
 */
public class UITheme {

    // University Brand Color Palette
    public static final Color PRIMARY = new Color(26, 54, 93);         // Deep Navy (#1A365D)
    public static final Color PRIMARY_DARK = new Color(15, 33, 58);    // Midnight Navy
    public static final Color PRIMARY_LIGHT = new Color(43, 108, 176); // Accent Blue (#2B6CB0)
    public static final Color BACKGROUND = new Color(248, 250, 252);   // Slate Light Background (#F8FAFC)
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(226, 232, 240); // Soft Slate Border (#E2E8F0)
    public static final Color TEXT_PRIMARY = new Color(30, 41, 59);    // Charcoal (#1E293B)
    public static final Color TEXT_MUTED = new Color(100, 116, 139);   // Slate Gray (#64748B)

    // Status / Feedback Colors
    public static final Color SUCCESS = new Color(22, 101, 52);        // Forest Green (#166534)
    public static final Color SUCCESS_BG = new Color(220, 252, 231);   // Light Green (#DCFCE7)
    public static final Color WARNING = new Color(180, 83, 9);         // Amber (#B45309)
    public static final Color WARNING_BG = new Color(254, 243, 199);   // Light Amber (#FEF3C7)
    public static final Color DANGER = new Color(185, 28, 28);         // Crimson (#B91C1C)
    public static final Color DANGER_BG = new Color(254, 226, 226);    // Light Red (#FEE2E2)
    public static final Color INFO_BG = new Color(224, 242, 254);      // Light Blue

    // Standard Typography
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_METRIC = new Font("Segoe UI", Font.BOLD, 26);

    /**
     * Cross-platform button UI renderer ensuring proper background rendering,
     * crisp text contrast, and robust visual state feedback across Windows and other platforms.
     */
    public static class StyledButtonUI extends javax.swing.plaf.basic.BasicButtonUI {
        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            if (b.isContentAreaFilled()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!b.isEnabled()) {
                    g2.setColor(new Color(241, 245, 249)); // Disabled soft slate
                } else {
                    g2.setColor(b.getBackground());
                }
                g2.fillRect(0, 0, b.getWidth(), b.getHeight());
                g2.dispose();
            }
            super.paint(g, c);
        }

        @Override
        protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
            AbstractButton b = (AbstractButton) c;
            FontMetrics fm = g.getFontMetrics();
            int mnemonicIndex = b.getDisplayedMnemonicIndex();
            if (b.isEnabled()) {
                g.setColor(b.getForeground());
            } else {
                g.setColor(new Color(148, 163, 184)); // Slate 400 for disabled text
            }
            javax.swing.plaf.basic.BasicGraphicsUtils.drawStringUnderlineCharAt(
                    g, text, mnemonicIndex, textRect.x, textRect.y + fm.getAscent());
        }
    }

    /**
     * Configures the system look and feel with fallbacks.
     */
    public static void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("ButtonUI", StyledButtonUI.class.getName());
        UIManager.put("Button.font", FONT_BODY_BOLD);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_BODY_BOLD);
    }

    /**
     * Creates a styled primary button.
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setUI(new StyledButtonUI());
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(PRIMARY_DARK, 1),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(PRIMARY_LIGHT);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(PRIMARY);
                }
            }
        });
        return btn;
    }

    /**
     * Creates a styled success button (Green).
     */
    public static JButton createSuccessButton(String text) {
        JButton btn = new JButton(text);
        btn.setUI(new StyledButtonUI());
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(new Color(34, 139, 34));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(new Color(20, 100, 20), 1),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(new Color(46, 160, 46));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(new Color(34, 139, 34));
                }
            }
        });
        return btn;
    }

    /**
     * Creates a styled danger button (Red).
     */
    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setUI(new StyledButtonUI());
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(new Color(200, 35, 51));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(new Color(160, 20, 30), 1),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(new Color(220, 53, 69));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(new Color(200, 35, 51));
                }
            }
        });
        return btn;
    }

    /**
     * Creates a secondary/neutral button.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setUI(new StyledButtonUI());
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_PRIMARY);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(new Color(241, 245, 249));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(Color.WHITE);
                }
            }
        });
        return btn;
    }

    /**
     * Creates a standardized JTable with custom empty-state rendering
     * and uniform styling across all frames.
     */
    public static JTable createStyledTable(javax.swing.table.DefaultTableModel model, String emptyMessage) {
        JTable table = new JTable(model) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(FONT_BODY);
                    g2.setColor(TEXT_MUTED);
                    String msg = (emptyMessage != null && !emptyMessage.isEmpty())
                            ? emptyMessage : "No matching records found.";
                    FontMetrics fm = g2.getFontMetrics();
                    int x = (getWidth() - fm.stringWidth(msg)) / 2;
                    int y = Math.max(fm.getAscent() + 24, getHeight() / 3);
                    g2.drawString(msg, Math.max(10, x), y);
                    g2.dispose();
                }
            }
        };
        styleTable(table);
        return table;
    }

    /**
     * Standardizes JTable appearance with alternate row colors and padding.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_HEADER);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(PRIMARY_DARK);
        header.setPreferredSize(new Dimension(0, 32));
        header.setReorderingAllowed(false);

        // Center-align columns like ID, Date, Status
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        // Apply alternate row shading
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    /**
     * Creates a card panel with standard border and background.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));
        return panel;
    }
}

