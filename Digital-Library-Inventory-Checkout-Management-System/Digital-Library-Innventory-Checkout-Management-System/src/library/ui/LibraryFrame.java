package library.ui;

import library.exception.StorageException;
import library.model.LibraryStatistics;
import library.service.LibraryManager;
import library.util.InputValidator;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main application frame combining sidebar navigation, live status header,
 * and CardLayout hosting all library modules.
 */
public class LibraryFrame extends JFrame {
    public static final String VIEW_DASHBOARD = "dashboard";
    public static final String VIEW_BOOKS = "books";
    public static final String VIEW_MEMBERS = "members";
    public static final String VIEW_CHECKOUT = "checkout";
    public static final String VIEW_RETURN = "return";
    public static final String VIEW_OVERDUE = "overdue";
    public static final String VIEW_REPORTS = "reports";

    private final LibraryManager manager;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);

    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private final Map<String, RefreshablePanel> panels = new LinkedHashMap<>();

    private final ReturnPanel returnPanel;
    private final JLabel lblStatusSummary = new JLabel();
    private String activeView = VIEW_DASHBOARD;

    public LibraryFrame(LibraryManager manager) {
        super("Digital Library Inventory & Checkout Management System");
        this.manager = manager;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 700));
        setSize(new Dimension(1280, 780));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    manager.saveAllToStorage();
                } catch (StorageException ex) {
                    boolean proceed = UITheme.confirmAction(
                            LibraryFrame.this,
                            "Save Error on Exit",
                            "Failed to save latest CSV records:\n" + ex.getMessage() + "\n\nExit anyway?");
                    if (!proceed) {
                        return;
                    }
                }
                dispose();
                System.exit(0);
            }
        });

        Runnable onDataChanged = this::refreshAllViews;

        DashboardPanel dashboardPanel = new DashboardPanel(manager, this::showView);
        BooksPanel booksPanel = new BooksPanel(manager, onDataChanged);
        MembersPanel membersPanel = new MembersPanel(manager, onDataChanged);
        CheckoutPanel checkoutPanel = new CheckoutPanel(manager, onDataChanged);
        returnPanel = new ReturnPanel(manager, onDataChanged);
        OverduePanel overduePanel = new OverduePanel(manager, onDataChanged, this::jumpToReturn);
        ReportsPanel reportsPanel = new ReportsPanel(manager, onDataChanged);

        registerPanel(VIEW_DASHBOARD, dashboardPanel);
        registerPanel(VIEW_BOOKS, booksPanel);
        registerPanel(VIEW_MEMBERS, membersPanel);
        registerPanel(VIEW_CHECKOUT, checkoutPanel);
        registerPanel(VIEW_RETURN, returnPanel);
        registerPanel(VIEW_OVERDUE, overduePanel);
        registerPanel(VIEW_REPORTS, reportsPanel);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.add(buildTopBar(), BorderLayout.NORTH);
        right.add(contentArea, BorderLayout.CENTER);
        root.add(right, BorderLayout.CENTER);

        setContentPane(root);
        refreshAllViews();
        showView(VIEW_DASHBOARD);
    }

    private void registerPanel(String key, JPanel panel) {
        contentArea.add(panel, key);
        if (panel instanceof RefreshablePanel refreshable) {
            panels.put(key, refreshable);
        }
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(228, 700));
        sidebar.setBackground(UITheme.SIDEBAR_BG);

        // Brand header
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(22, 18, 22, 18));

        JLabel title = new JLabel("Digital Library");
        title.setFont(UITheme.FONT_BRAND);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Inventory & Checkout");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.SIDEBAR_MUTED);

        brand.add(title);
        brand.add(Box.createVerticalStrut(3));
        brand.add(subtitle);

        // Navigation links
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(6, 10, 6, 10));

        addNavItem(navList, VIEW_DASHBOARD, "Dashboard");
        addNavItem(navList, VIEW_BOOKS, "Books Inventory");
        addNavItem(navList, VIEW_MEMBERS, "Members");
        addNavItem(navList, VIEW_CHECKOUT, "Checkout Books");
        addNavItem(navList, VIEW_RETURN, "Return Books");
        addNavItem(navList, VIEW_OVERDUE, "Overdue & Fines");
        addNavItem(navList, VIEW_REPORTS, "Reports & Storage");

        // Footer
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(40, 56, 92)),
                new EmptyBorder(12, 18, 16, 18)));
        JLabel storageLabel = new JLabel("CSV Auto-Save: Active");
        storageLabel.setFont(UITheme.FONT_SMALL_BOLD);
        storageLabel.setForeground(new Color(110, 231, 183));
        JLabel dateLabel = new JLabel("Today: " + InputValidator.formatDate(LocalDate.now()));
        dateLabel.setFont(UITheme.FONT_SMALL);
        dateLabel.setForeground(UITheme.SIDEBAR_MUTED);
        footer.add(storageLabel);
        footer.add(Box.createVerticalStrut(3));
        footer.add(dateLabel);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavItem(JPanel container, String key, String label) {
        NavButton btn = new NavButton(label);
        btn.addActionListener(e -> showView(key));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                new EmptyBorder(10, 20, 10, 20)));

        JLabel appNote = new JLabel("Datheon Internship Task 4 — Digital Library Management System");
        appNote.setFont(UITheme.FONT_SMALL_BOLD);
        appNote.setForeground(UITheme.TEXT_SECONDARY);

        lblStatusSummary.setFont(UITheme.FONT_SMALL_BOLD);
        lblStatusSummary.setForeground(UITheme.PRIMARY);

        bar.add(appNote, BorderLayout.WEST);
        bar.add(lblStatusSummary, BorderLayout.EAST);
        return bar;
    }

    public void showView(String viewKey) {
        if (!panels.containsKey(viewKey)) {
            return;
        }
        activeView = viewKey;
        cardLayout.show(contentArea, viewKey);
        panels.get(viewKey).refreshData();
        navButtons.forEach((k, btn) -> btn.setActive(k.equals(viewKey)));
    }

    private void jumpToReturn(String txId) {
        showView(VIEW_RETURN);
        returnPanel.selectTransactionById(txId);
    }

    public void refreshAllViews() {
        for (RefreshablePanel panel : panels.values()) {
            panel.refreshData();
        }
        LibraryStatistics s = manager.getStatistics(LocalDate.now());
        lblStatusSummary.setText(
                s.getTotalBookTitles() + " Titles  |  "
                        + s.getAvailableCopies() + " Available  |  "
                        + s.getTotalMembers() + " Members  |  "
                        + s.getActiveCheckouts() + " Issued  |  "
                        + s.getOverdueCheckouts() + " Overdue");
    }

    public String getActiveView() {
        return activeView;
    }

    /**
     * Custom flat sidebar navigation button with active indicator bar.
     */
    private static class NavButton extends JButton {
        private boolean active;

        NavButton(String text) {
            super(text);
            setFont(UITheme.FONT_NAV);
            setForeground(UITheme.SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(208, 40));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 16, 0, 12));
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : UITheme.SIDEBAR_TEXT);
            setFont(active ? UITheme.FONT_NAV : new Font("Segoe UI", Font.PLAIN, 13));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(UITheme.SIDEBAR_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            } else if (getModel().isRollover()) {
                g2.setColor(UITheme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
