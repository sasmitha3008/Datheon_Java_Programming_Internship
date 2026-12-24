package library.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Shared visual theme, colors, fonts, styled controls, cards, and renderers.
 */
public final class UITheme {
    // Palette
    public static final Color SIDEBAR_BG = new Color(20, 33, 61);
    public static final Color SIDEBAR_HOVER = new Color(32, 48, 84);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color SIDEBAR_TEXT = new Color(214, 224, 240);
    public static final Color SIDEBAR_MUTED = new Color(138, 155, 184);

    public static final Color CONTENT_BG = new Color(244, 246, 250);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(220, 226, 235);
    public static final Color TABLE_ALT_ROW = new Color(248, 250, 252);
    public static final Color TABLE_HEADER_BG = new Color(238, 242, 248);
    public static final Color TABLE_SELECTION_BG = new Color(219, 234, 254);

    public static final Color TEXT_PRIMARY = new Color(23, 32, 48);
    public static final Color TEXT_SECONDARY = new Color(92, 106, 128);

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color SUCCESS_BG = new Color(220, 252, 231);
    public static final Color WARNING = new Color(180, 83, 9);
    public static final Color WARNING_BG = new Color(254, 243, 199);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_BG = new Color(254, 226, 226);
    public static final Color INFO = new Color(2, 132, 199);
    public static final Color INFO_BG = new Color(224, 242, 254);
    public static final Color NEUTRAL_BG = new Color(241, 245, 249);
    public static final Color PURPLE = new Color(124, 58, 237);

    // Typography
    public static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_NAV = new Font("Segoe UI", Font.BOLD, 13);

    private UITheme() {
    }

    public static Border cardBorder(int padding) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(padding, padding, padding, padding));
    }

    public static JPanel createCardPanel(int padding) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(cardBorder(padding));
        return panel;
    }

    public static JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL_BOLD);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(5, 8, 5, 8)));
        return field;
    }

    public static <T> void styleComboBox(JComboBox<T> combo) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
    }

    public static JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = isEnabled() ? getBackground() : NEUTRAL_BG;
                if (isEnabled() && getModel().isPressed()) {
                    base = base.darker();
                } else if (isEnabled() && getModel().isRollover()) {
                    base = blend(base, Color.WHITE, 0.10f);
                }
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (background.equals(Color.WHITE) || background.equals(NEUTRAL_BG)) {
                    g2.setColor(BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BODY_BOLD);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(7, 14, 7, 14));
        button.setBorder(new EmptyBorder(7, 14, 7, 14));
        return button;
    }

    public static JButton createPrimaryButton(String text) {
        return createButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return createButton(text, SUCCESS, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createButton(text, DANGER, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text, NEUTRAL_BG, TEXT_PRIMARY);
    }

    public static JPanel createStatCard(String label, JLabel valueLabel, JLabel subtitleLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(accent);
                g2.fillRect(0, 0, 4, getHeight());
                g2.dispose();
            }
        };
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(12, 16, 12, 14)));

        JLabel title = new JLabel(label.toUpperCase());
        title.setFont(FONT_SMALL_BOLD);
        title.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(FONT_KPI);
        valueLabel.setForeground(TEXT_PRIMARY);

        subtitleLabel.setFont(FONT_SMALL);
        subtitleLabel.setForeground(TEXT_SECONDARY);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subtitleLabel, BorderLayout.SOUTH);
        return card;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(235, 240, 246));
        table.setSelectionBackground(TABLE_SELECTION_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setForeground(TEXT_PRIMARY);
        header.setBackground(TABLE_HEADER_BG);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        table.setDefaultRenderer(Object.class, new StripedCellRenderer());
        table.setDefaultRenderer(Integer.class, new StripedNumberRenderer());
        table.setDefaultRenderer(Long.class, new StripedNumberRenderer());
        table.setDefaultRenderer(Double.class, new StripedNumberRenderer());
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public static class StripedCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            if (!isSelected) {
                comp.setBackground((row % 2 == 0) ? Color.WHITE : TABLE_ALT_ROW);
                comp.setForeground(TEXT_PRIMARY);
            }
            return comp;
        }
    }

    public static class StripedNumberRenderer extends StripedCellRenderer {
        public StripedNumberRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }
    }

    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        public StatusBadgeRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(FONT_SMALL_BOLD);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = (value == null) ? "" : value.toString();
            setText(text);
            setBorder(new EmptyBorder(0, 6, 0, 6));
            if (isSelected) {
                return comp;
            }
            String lower = text.toLowerCase();
            if (lower.contains("overdue") || lower.contains("out of stock") || lower.contains("unpaid")) {
                comp.setBackground(DANGER_BG);
                comp.setForeground(DANGER);
            } else if (lower.contains("expired") || lower.contains("partially") || lower.contains("inactive")) {
                comp.setBackground(WARNING_BG);
                comp.setForeground(WARNING);
            } else if (lower.contains("available") || lower.contains("active") || lower.contains("returned") || lower.contains("paid")) {
                comp.setBackground(SUCCESS_BG);
                comp.setForeground(SUCCESS);
            } else if (lower.contains("checked out")) {
                comp.setBackground(INFO_BG);
                comp.setForeground(INFO);
            } else {
                comp.setBackground((row % 2 == 0) ? Color.WHITE : TABLE_ALT_ROW);
                comp.setForeground(TEXT_PRIMARY);
            }
            return comp;
        }
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmAction(Component parent, String title, String message) {
        int result = JOptionPane.showConfirmDialog(
                parent, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    public static void setPadding(JComponent comp, int top, int left, int bottom, int right) {
        comp.setBorder(new EmptyBorder(top, left, bottom, right));
    }

    private static Color blend(Color c1, Color c2, float ratio) {
        float inv = 1.0f - ratio;
        int r = Math.min(255, Math.round(c1.getRed() * inv + c2.getRed() * ratio));
        int g = Math.min(255, Math.round(c1.getGreen() * inv + c2.getGreen() * ratio));
        int b = Math.min(255, Math.round(c1.getBlue() * inv + c2.getBlue() * ratio));
        return new Color(r, g, b);
    }
}
