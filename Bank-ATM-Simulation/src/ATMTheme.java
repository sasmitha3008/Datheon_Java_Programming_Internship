import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Shared navy-blue and white visual theme and reusable Swing/AWT components
 * for the Bank Account & ATM Simulation Engine desktop application.
 */
public final class ATMTheme {

    // Core navy blue & white banking palette
    public static final Color NAVY_DARK      = new Color(11, 31, 58);
    public static final Color NAVY_MID       = new Color(22, 50, 91);
    public static final Color NAVY_HOVER     = new Color(32, 68, 120);
    public static final Color ACCENT_BLUE    = new Color(29, 99, 184);
    public static final Color ACCENT_HOVER   = new Color(21, 78, 150);
    public static final Color BG_LIGHT       = new Color(244, 247, 251);
    public static final Color SURFACE_WHITE  = Color.WHITE;
    public static final Color BORDER_SUBTLE  = new Color(215, 224, 236);
    public static final Color ROW_ALT        = new Color(247, 250, 253);
    public static final Color TEXT_PRIMARY   = new Color(20, 33, 61);
    public static final Color TEXT_SECONDARY = new Color(92, 107, 130);
    public static final Color TEXT_ON_NAVY   = new Color(230, 238, 248);
    public static final Color TEXT_MUTED_NV  = new Color(158, 179, 207);
    public static final Color SUCCESS_GREEN  = new Color(24, 134, 83);
    public static final Color SUCCESS_BG     = new Color(232, 247, 239);
    public static final Color DANGER_RED     = new Color(192, 57, 43);
    public static final Color DANGER_HOVER   = new Color(161, 44, 31);
    public static final Color DANGER_BG      = new Color(253, 237, 235);
    public static final Color INFO_BG        = new Color(232, 241, 252);
    public static final Color BADGE_BLUE_BG  = new Color(226, 238, 252);

    // Typography
    private static final String FONT_FAMILY = "Segoe UI";

    public static final Font FONT_HERO       = new Font(FONT_FAMILY, Font.BOLD, 34);
    public static final Font FONT_TITLE      = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE   = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_BODY       = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD  = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_LABEL      = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL      = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_METRIC     = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_BUTTON     = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_NAV        = new Font(FONT_FAMILY, Font.BOLD, 13);

    private ATMTheme() {
        // Utility class
    }

    /**
     * Creates a styled JTextField with comfortable padding and crisp border.
     */
    public static JTextField createTextField() {
        JTextField field = new JTextField();
        styleInput(field);
        return field;
    }

    /**
     * Creates a styled JPasswordField with comfortable padding and crisp border.
     */
    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        styleInput(field);
        return field;
    }

    private static void styleInput(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE_WHITE);
        field.setCaretColor(ACCENT_BLUE);
        field.setPreferredSize(new Dimension(260, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        Border outer = BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true);
        Border inner = BorderFactory.createEmptyBorder(6, 12, 6, 12);
        field.setBorder(BorderFactory.createCompoundBorder(outer, inner));
    }

    /**
     * Creates a crisp field label.
     */
    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates a rounded primary accent button.
     */
    public static StyledButton createPrimaryButton(String text) {
        return new StyledButton(text, ACCENT_BLUE, ACCENT_HOVER, Color.WHITE, null);
    }

    /**
     * Creates a rounded secondary outlined white button.
     */
    public static StyledButton createSecondaryButton(String text) {
        return new StyledButton(text, SURFACE_WHITE, new Color(235, 241, 248), NAVY_DARK, BORDER_SUBTLE);
    }

    /**
     * Creates a rounded danger button (used for withdrawals / exit / destructive actions).
     */
    public static StyledButton createDangerButton(String text) {
        return new StyledButton(text, DANGER_RED, DANGER_HOVER, Color.WHITE, null);
    }

    /**
     * Creates a rounded quick-amount preset chip button.
     */
    public static StyledButton createChipButton(String text) {
        StyledButton btn = new StyledButton(
                text, BADGE_BLUE_BG, new Color(206, 226, 249), NAVY_MID, new Color(185, 210, 240));
        btn.setFont(FONT_SMALL_BOLD);
        btn.setPreferredSize(new Dimension(80, 32));
        btn.setArc(10);
        return btn;
    }

    /**
     * Styles a JTable with a navy header, alternating rows, and color-coded transaction types.
     */
    public static void styleTransactionTable(JTable table) {
        table.setFont(FONT_SMALL);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(SURFACE_WHITE);
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 236, 244));
        table.setSelectionBackground(new Color(224, 236, 250));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setBackground(NAVY_DARK);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_SMALL_BOLD);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_BLUE));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBackground(NAVY_DARK);
                setForeground(Color.WHITE);
                setFont(FONT_SMALL_BOLD);
                setHorizontalAlignment((column == 3 || column == 4)
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer baseRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? SURFACE_WHITE : ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }

                // Alignment
                if (column == 3 || column == 4) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                // Color coding for transaction type and amount
                Object typeObj = tbl.getValueAt(row, 2);
                String type = typeObj == null ? "" : typeObj.toString();
                if (!isSelected && (column == 2 || column == 3)) {
                    if ("DEPOSIT".equals(type) || "INTEREST".equals(type) || "TRANSFER IN".equals(type)) {
                        c.setForeground(SUCCESS_GREEN);
                        setFont(FONT_SMALL_BOLD);
                    } else if ("WITHDRAWAL".equals(type) || "TRANSFER OUT".equals(type)) {
                        c.setForeground(DANGER_RED);
                        setFont(FONT_SMALL_BOLD);
                    }
                } else {
                    setFont(FONT_SMALL);
                }

                if (column == 5 && value != null) {
                    setToolTipText(value.toString());
                } else {
                    setToolTipText(null);
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(baseRenderer);
        }
    }

    /**
     * Styles the Activity History JTable with a navy header, alternating rows,
     * right-aligned Amount column, and color-coded Status and Activity Type cells.
     */
    public static void styleActivityTable(JTable table) {
        table.setFont(FONT_SMALL);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(SURFACE_WHITE);
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 236, 244));
        table.setSelectionBackground(new Color(224, 236, 250));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setBackground(NAVY_DARK);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_SMALL_BOLD);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_BLUE));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBackground(NAVY_DARK);
                setForeground(Color.WHITE);
                setFont(FONT_SMALL_BOLD);
                if (column == 4) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (column == 5) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer rowRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? SURFACE_WHITE : ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }

                if (column == 4) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (column == 5) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                Object typeObj = tbl.getValueAt(row, 3);
                Object statusObj = tbl.getValueAt(row, 5);
                String type = typeObj == null ? "" : typeObj.toString();
                String status = statusObj == null ? "" : statusObj.toString();

                if (!isSelected && column == 5) {
                    setFont(FONT_SMALL_BOLD);
                    c.setForeground("SUCCESS".equals(status) ? SUCCESS_GREEN : DANGER_RED);
                } else if (!isSelected && column == 3) {
                    setFont(FONT_SMALL_BOLD);
                    if ("FAILED_LOGIN".equals(type)) {
                        c.setForeground(DANGER_RED);
                    } else if ("DEPOSIT".equals(type) || "LOGIN".equals(type) || "REGISTRATION".equals(type)) {
                        c.setForeground(SUCCESS_GREEN);
                    } else {
                        c.setForeground(NAVY_MID);
                    }
                } else {
                    setFont(FONT_SMALL);
                }

                if (column == 6 && value != null) {
                    setToolTipText(value.toString());
                } else {
                    setToolTipText(null);
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(rowRenderer);
        }
    }

    /**
     * Rounded card panel with optional subtle border.
     */
    public static class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        private final int arc;
        private Color fillColor;
        private Color borderColor;

        public RoundedPanel(int arc, Color fillColor, Color borderColor) {
            this.arc = arc;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setFillColor(Color fillColor) {
            this.fillColor = fillColor;
            repaint();
        }

        public void setStrokeColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, arc, arc);
            g2.setColor(fillColor);
            g2.fill(shape);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Modern flat rounded button with smooth hover color feedback.
     */
    public static class StyledButton extends JButton {
        private static final long serialVersionUID = 1L;

        private Color normalBg;
        private Color hoverBg;
        private Color borderColor;
        private int arc = 12;
        private boolean hovering = false;

        public StyledButton(String text, Color normalBg, Color hoverBg, Color fg, Color borderColor) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.borderColor = borderColor;
            setFont(FONT_BUTTON);
            setForeground(fg);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(160, 42));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        public void setColors(Color normalBg, Color hoverBg, Color fg) {
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            setForeground(fg);
            repaint();
        }

        public void setArc(int arc) {
            this.arc = arc;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Color bg = !isEnabled()
                    ? new Color(185, 196, 212)
                    : (getModel().isPressed() ? hoverBg.darker() : (hovering ? hoverBg : normalBg));
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, arc, arc);
            g2.setColor(bg);
            g2.fill(shape);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(shape);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(getText());
            int x;
            if (getHorizontalAlignment() == SwingConstants.LEFT) {
                x = 18;
            } else {
                x = (w - textWidth) / 2;
            }
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(isEnabled() ? getForeground() : Color.WHITE);
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    /**
     * Crisp vector bank building logo drawn using Java 2D.
     */
    public static class BankLogoPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        private final int size;

        public BankLogoPanel(int size) {
            this.size = size;
            setOpaque(false);
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double s = size;
            // Badge circle/rounded square
            g2.setColor(ACCENT_BLUE);
            g2.fill(new RoundRectangle2D.Double(0, 0, s, s, s * 0.28, s * 0.28));

            g2.setColor(Color.WHITE);
            // Roof triangle
            Path2D roof = new Path2D.Double();
            roof.moveTo(s * 0.18, s * 0.40);
            roof.lineTo(s * 0.50, s * 0.18);
            roof.lineTo(s * 0.82, s * 0.40);
            roof.closePath();
            g2.fill(roof);

            // Pillars
            double pillarY = s * 0.45;
            double pillarH = s * 0.27;
            double pillarW = s * 0.10;
            g2.fillRect((int) Math.round(s * 0.24), (int) Math.round(pillarY),
                    (int) Math.round(pillarW), (int) Math.round(pillarH));
            g2.fillRect((int) Math.round(s * 0.45), (int) Math.round(pillarY),
                    (int) Math.round(pillarW), (int) Math.round(pillarH));
            g2.fillRect((int) Math.round(s * 0.66), (int) Math.round(pillarY),
                    (int) Math.round(pillarW), (int) Math.round(pillarH));

            // Base plinth
            g2.fill(new RoundRectangle2D.Double(s * 0.18, s * 0.74, s * 0.64, s * 0.08, 3, 3));
            g2.dispose();
        }
    }
}
