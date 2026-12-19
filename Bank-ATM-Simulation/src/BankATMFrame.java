import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Main Java Swing desktop application frame for the Bank Account & ATM
 * Simulation Engine.
 * Connects directly to the existing OOP banking model classes with CardLayout
 * navigation
 * and a modern navy-blue and white banking theme.
 */
public class BankATMFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";
    private static final String CARD_APP = "APP";

    private static final String VIEW_DASHBOARD = "DASHBOARD";
    private static final String VIEW_DEPOSIT = "DEPOSIT";
    private static final String VIEW_WITHDRAW = "WITHDRAW";
    private static final String VIEW_TRANSFER = "TRANSFER";
    private static final String VIEW_HISTORY = "HISTORY";
    private static final String VIEW_ACTIVITY = "ACTIVITY_HISTORY";
    private static final String VIEW_INTEREST = "INTEREST";
    private static final String VIEW_PIN = "CHANGE_PIN";

    private static final String[] HISTORY_COLUMNS = {
            "TXN ID", "Date & Time", "Type", "Amount", "Balance After", "Description"
    };

    private static final String[] ACTIVITY_COLUMNS = {
            "ID", "Date & Time", "Account #", "Activity Type", "Amount", "Status", "Description"
    };

    private static final DateTimeFormatter CLOCK_FORMATTER = DateTimeFormatter
            .ofPattern("EEE, MMM dd, yyyy  |  HH:mm:ss");

    private final Bank bank;
    private final ActivityHistoryManager activityHistory;
    private BankAccount currentAccount;

    // Root navigation
    private final CardLayout rootLayout;
    private final JPanel rootPanel;

    // App inner navigation
    private final CardLayout appLayout;
    private final JPanel appContentPanel;
    private final Map<String, ATMTheme.StyledButton> navButtons;
    private JLabel topBarTitleLabel;
    private JLabel topBarBadgeLabel;
    private JLabel clockLabel;
    private JLabel sidebarNameLabel;
    private JLabel sidebarAccountLabel;
    private Timer clockTimer;

    // Login components
    private JTextField loginAccountField;
    private JPasswordField loginPinField;
    private JLabel loginStatusLabel;
    private ATMTheme.StyledButton loginSubmitButton;

    // Register components
    private JComboBox<String> regTypeCombo;
    private JTextField regCustomerIdField;
    private JTextField regNameField;
    private JTextField regAccountNumberField;
    private JPasswordField regPinField;
    private JPasswordField regConfirmPinField;
    private JTextField regInitialDepositField;
    private JLabel regExtraLabel;
    private JTextField regExtraField;
    private JLabel regStatusLabel;
    private ATMTheme.StyledButton regSubmitButton;

    // Dashboard components
    private JLabel dashHolderLabel;
    private JLabel dashAccountLabel;
    private JLabel dashTypeLabel;
    private JLabel dashStatusBadge;
    private JLabel dashBalanceValue;
    private JLabel dashAvailableValue;
    private JLabel dashExtraTitle;
    private JLabel dashExtraValue;
    private JLabel dashTxnCountValue;
    private DefaultTableModel dashRecentModel;

    // Deposit components
    private JLabel depositBalanceLabel;
    private JTextField depositAmountField;
    private JLabel depositStatusLabel;

    // Withdraw components
    private JLabel withdrawBalanceLabel;
    private JLabel withdrawAvailableLabel;
    private JPasswordField withdrawPinField;
    private JTextField withdrawAmountField;
    private JLabel withdrawStatusLabel;

    // Transfer components
    private JLabel transferSourceLabel;
    private JLabel transferAvailableLabel;
    private JComboBox<String> transferPickCombo;
    private JTextField transferRecipientField;
    private JTextField transferAmountField;
    private JPasswordField transferPinField;
    private JLabel transferStatusLabel;

    // History components
    private JComboBox<String> historyFilterCombo;
    private DefaultTableModel historyModel;
    private JLabel historySummaryLabel;

    // Activity History components
    private JComboBox<String> activityTypeCombo;
    private JComboBox<String> activityDateCombo;
    private JTextField activitySearchField;
    private DefaultTableModel activityModel;
    private JLabel activitySummaryLabel;
    private boolean updatingActivityDates;

    // Savings Interest components
    private JPanel interestContentWrapper;
    private CardLayout interestCardLayout;
    private JLabel interestBalanceLabel;
    private JLabel interestRateLabel;
    private JTextField interestMonthsField;
    private JLabel interestPreviewLabel;
    private JLabel interestNewBalanceLabel;
    private JLabel interestStatusLabel;
    private JLabel interestNotSavingsDesc;

    // Change PIN components
    private JPasswordField oldPinField;
    private JPasswordField newPinField;
    private JPasswordField confirmNewPinField;
    private JLabel pinStatusLabel;

    public BankATMFrame(Bank bank) {
        this(bank, new ActivityHistoryManager());
    }

    public BankATMFrame(Bank bank, ActivityHistoryManager activityHistory) {
        this.bank = (bank != null) ? bank : new Bank();
        this.activityHistory = (activityHistory != null)
                ? activityHistory
                : new ActivityHistoryManager();
        this.currentAccount = null;
        this.navButtons = new HashMap<String, ATMTheme.StyledButton>();
        this.updatingActivityDates = false;

        setTitle("Bank Account & ATM Simulation Engine");
        setSize(1120, 710);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        rootLayout = new CardLayout();
        rootPanel = new JPanel(rootLayout);

        appLayout = new CardLayout();
        appContentPanel = new JPanel(appLayout);
        appContentPanel.setBackground(ATMTheme.BG_LIGHT);

        rootPanel.add(buildLoginCard(), CARD_LOGIN);
        rootPanel.add(buildRegisterCard(), CARD_REGISTER);
        rootPanel.add(buildAppCard(), CARD_APP);

        setContentPane(rootPanel);
        startClock();
        showLoginCard(null);
    }

    // -------------------------------------------------------------------------
    // Top-level Navigation
    // -------------------------------------------------------------------------

    private void showLoginCard(String prefillAccountNumber) {
        currentAccount = null;
        loginPinField.setText("");
        if (prefillAccountNumber != null && !prefillAccountNumber.trim().isEmpty()) {
            loginAccountField.setText(prefillAccountNumber.trim().toUpperCase());
            clearStatus(loginStatusLabel);
            loginPinField.requestFocusInWindow();
        } else {
            clearStatus(loginStatusLabel);
        }
        getRootPane().setDefaultButton(loginSubmitButton);
        rootLayout.show(rootPanel, CARD_LOGIN);
    }

    private void showRegisterCard() {
        regCustomerIdField.setText("");
        regNameField.setText("");
        regAccountNumberField.setText(bank.peekNextAccountNumber());
        regPinField.setText("");
        regConfirmPinField.setText("");
        regInitialDepositField.setText("0.00");
        regTypeCombo.setSelectedIndex(0);
        updateRegisterExtraField();
        clearStatus(regStatusLabel);
        getRootPane().setDefaultButton(regSubmitButton);
        rootLayout.show(rootPanel, CARD_REGISTER);
        regCustomerIdField.requestFocusInWindow();
    }

    private void enterAuthenticatedWorkspace(BankAccount account) {
        this.currentAccount = account;
        getRootPane().setDefaultButton(null);
        refreshAllAccountViews();
        rootLayout.show(rootPanel, CARD_APP);
        showAppView(VIEW_DASHBOARD);
    }

    private void showAppView(String viewKey) {
        if (currentAccount == null) {
            showLoginCard(null);
            return;
        }

        refreshAllAccountViews();

        // Update sidebar active highlight
        for (Map.Entry<String, ATMTheme.StyledButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(viewKey);
            if (active) {
                entry.getValue().setColors(ATMTheme.ACCENT_BLUE, ATMTheme.ACCENT_HOVER, Color.WHITE);
            } else {
                entry.getValue().setColors(ATMTheme.NAVY_DARK, ATMTheme.NAVY_HOVER, ATMTheme.TEXT_ON_NAVY);
            }
        }

        // Update top bar title & clear stale banners
        if (VIEW_DASHBOARD.equals(viewKey)) {
            topBarTitleLabel.setText("Account Dashboard");
        } else if (VIEW_DEPOSIT.equals(viewKey)) {
            topBarTitleLabel.setText("Deposit Money");
            clearStatus(depositStatusLabel);
            depositAmountField.setText("");
        } else if (VIEW_WITHDRAW.equals(viewKey)) {
            topBarTitleLabel.setText("Withdraw Money");
            clearStatus(withdrawStatusLabel);
            withdrawAmountField.setText("");
            withdrawPinField.setText("");
        } else if (VIEW_TRANSFER.equals(viewKey)) {
            topBarTitleLabel.setText("Transfer Money");
            clearStatus(transferStatusLabel);
            transferAmountField.setText("");
            transferPinField.setText("");
            refreshTransferRecipientSuggestions();
        } else if (VIEW_HISTORY.equals(viewKey)) {
            topBarTitleLabel.setText("Transaction History");
            refreshHistoryTable();
        } else if (VIEW_ACTIVITY.equals(viewKey)) {
            topBarTitleLabel.setText("Activity History");
            refreshActivityDateOptions();
            refreshActivityTable();
        } else if (VIEW_INTEREST.equals(viewKey)) {
            topBarTitleLabel.setText("Savings Interest Calculator");
            clearStatus(interestStatusLabel);
            updateInterestView();
        } else if (VIEW_PIN.equals(viewKey)) {
            topBarTitleLabel.setText("Change PIN");
            clearStatus(pinStatusLabel);
            oldPinField.setText("");
            newPinField.setText("");
            confirmNewPinField.setText("");
        }

        appLayout.show(appContentPanel, viewKey);
    }

    // -------------------------------------------------------------------------
    // LOGIN Card
    // -------------------------------------------------------------------------

    private JPanel buildLoginCard() {
        JPanel split = new JPanel(new GridLayout(1, 2));
        split.add(buildBrandHeroPanel(
                "BANK ATM SYSTEM",
                "Secure Desktop Banking & Simulation Engine",
                new String[] {
                        "Checking accounts with overdraft protection",
                        "Savings accounts with configurable annual interest",
                        "Instant account-to-account transfers",
                        "3-attempt PIN lockout & live transaction ledger"
                }));

        JPanel rightBg = new JPanel(new GridBagLayout());
        rightBg.setBackground(ATMTheme.BG_LIGHT);

        ATMTheme.RoundedPanel card = new ATMTheme.RoundedPanel(
                18, ATMTheme.SURFACE_WHITE, ATMTheme.BORDER_SUBTLE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(38, 42, 38, 42));
        card.setPreferredSize(new Dimension(420, 490));

        JLabel title = new JLabel("Welcome Back");
        title.setFont(ATMTheme.FONT_TITLE);
        title.setForeground(ATMTheme.NAVY_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in with your account number and 4-digit PIN");
        subtitle.setFont(ATMTheme.FONT_SMALL);
        subtitle.setForeground(ATMTheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginAccountField = ATMTheme.createTextField();
        loginAccountField.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginPinField = ATMTheme.createPasswordField();
        loginPinField.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JCheckBox showPinBox = new JCheckBox("Show PIN");
        showPinBox.setFont(ATMTheme.FONT_SMALL);
        showPinBox.setForeground(ATMTheme.TEXT_SECONDARY);
        showPinBox.setOpaque(false);
        showPinBox.setFocusPainted(false);
        showPinBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        final char defaultEcho = loginPinField.getEchoChar();
        showPinBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginPinField.setEchoChar(showPinBox.isSelected() ? (char) 0 : defaultEcho);
            }
        });

        loginStatusLabel = createStatusLabel();
        loginStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginSubmitButton = ATMTheme.createPrimaryButton("Sign In");
        loginSubmitButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginSubmitButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        ATMTheme.StyledButton registerBtn = ATMTheme.createSecondaryButton("Create New Account");
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRegisterCard();
            }
        });

        ATMTheme.StyledButton exitBtn = ATMTheme.createDangerButton("Exit Application");
        exitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        exitBtn.setFont(ATMTheme.FONT_SMALL_BOLD);
        exitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        exitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmExit();
            }
        });

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(26));
        card.add(leftAlignedLabel("Account Number (e.g., ACC100001)"));
        card.add(Box.createVerticalStrut(6));
        card.add(loginAccountField);
        card.add(Box.createVerticalStrut(16));
        card.add(leftAlignedLabel("4-Digit PIN"));
        card.add(Box.createVerticalStrut(6));
        card.add(loginPinField);
        card.add(Box.createVerticalStrut(6));
        card.add(showPinBox);
        card.add(Box.createVerticalStrut(12));
        card.add(loginStatusLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(loginSubmitButton);
        card.add(Box.createVerticalStrut(10));
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(16));
        card.add(exitBtn);

        rightBg.add(card);
        split.add(rightBg);
        return split;
    }

    // -------------------------------------------------------------------------
    // REGISTER Card
    // -------------------------------------------------------------------------

    private JPanel buildRegisterCard() {
        JPanel split = new JPanel(new GridLayout(1, 2));
        split.add(buildBrandHeroPanel(
                "OPEN AN ACCOUNT",
                "Register in seconds and start banking immediately",
                new String[] {
                        "Checking: Flexible spending with overdraft limit",
                        "Savings: Earn annual simple interest automatically",
                        "Unique Customer ID & Account Number protection",
                        "All transactions recorded live in your ledger"
                }));

        JPanel rightBg = new JPanel(new BorderLayout());
        rightBg.setBackground(ATMTheme.BG_LIGHT);

        JPanel formHolder = new JPanel(new GridBagLayout());
        formHolder.setBackground(ATMTheme.BG_LIGHT);
        formHolder.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ATMTheme.RoundedPanel card = new ATMTheme.RoundedPanel(
                18, ATMTheme.SURFACE_WHITE, ATMTheme.BORDER_SUBTLE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26, 36, 26, 36));
        card.setPreferredSize(new Dimension(440, 610));

        JLabel title = new JLabel("Customer Registration");
        title.setFont(ATMTheme.FONT_TITLE);
        title.setForeground(ATMTheme.NAVY_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Fill in your details to create a new bank account");
        subtitle.setFont(ATMTheme.FONT_SMALL);
        subtitle.setForeground(ATMTheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        regTypeCombo = new JComboBox<String>(new String[] { "Checking Account", "Savings Account" });
        regTypeCombo.setFont(ATMTheme.FONT_BODY);
        regTypeCombo.setBackground(Color.WHITE);
        regTypeCombo.setPreferredSize(new Dimension(260, 38));
        regTypeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        regTypeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        regTypeCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateRegisterExtraField();
            }
        });

        regCustomerIdField = createCompactTextField();
        regNameField = createCompactTextField();
        regAccountNumberField = createCompactTextField();
        regPinField = createCompactPasswordField();
        regConfirmPinField = createCompactPasswordField();
        regInitialDepositField = createCompactTextField();
        regExtraLabel = leftAlignedLabel("Overdraft Limit ($)");
        regExtraField = createCompactTextField();

        regStatusLabel = createStatusLabel();
        regStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pinRow = new JPanel(new GridLayout(1, 2, 12, 0));
        pinRow.setOpaque(false);
        pinRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pinRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        pinRow.add(wrapLabeledField("4-Digit PIN", regPinField));
        pinRow.add(wrapLabeledField("Confirm PIN", regConfirmPinField));

        JPanel amountRow = new JPanel(new GridLayout(1, 2, 12, 0));
        amountRow.setOpaque(false);
        amountRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        amountRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        amountRow.add(wrapLabeledField("Initial Deposit ($)", regInitialDepositField));
        amountRow.add(wrapLabeledField(regExtraLabel, regExtraField));

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        ATMTheme.StyledButton backBtn = ATMTheme.createSecondaryButton("Back to Login");
        backBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showLoginCard(null);
            }
        });

        regSubmitButton = ATMTheme.createPrimaryButton("Create Account");
        regSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });

        btnRow.add(backBtn);
        btnRow.add(regSubmitButton);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(14));
        card.add(leftAlignedLabel("Account Type"));
        card.add(Box.createVerticalStrut(4));
        card.add(regTypeCombo);
        card.add(Box.createVerticalStrut(10));
        card.add(leftAlignedLabel("Customer ID (unique, e.g., C001)"));
        card.add(Box.createVerticalStrut(4));
        card.add(regCustomerIdField);
        card.add(Box.createVerticalStrut(10));
        card.add(leftAlignedLabel("Full Name"));
        card.add(Box.createVerticalStrut(4));
        card.add(regNameField);
        card.add(Box.createVerticalStrut(10));
        card.add(leftAlignedLabel("Account Number (unique, auto-suggested)"));
        card.add(Box.createVerticalStrut(4));
        card.add(regAccountNumberField);
        card.add(Box.createVerticalStrut(10));
        card.add(pinRow);
        card.add(Box.createVerticalStrut(10));
        card.add(amountRow);
        card.add(Box.createVerticalStrut(10));
        card.add(regStatusLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(btnRow);

        formHolder.add(card);
        JScrollPane scrollPane = new JScrollPane(formHolder);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        rightBg.add(scrollPane, BorderLayout.CENTER);

        split.add(rightBg);
        return split;
    }

    private JPanel buildBrandHeroPanel(String heading, String subtitle, String[] highlights) {
        JPanel hero = new JPanel(new GridBagLayout());
        hero.setBackground(ATMTheme.NAVY_DARK);

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(BorderFactory.createEmptyBorder(40, 48, 40, 48));

        ATMTheme.BankLogoPanel logo = new ATMTheme.BankLogoPanel(68);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("<html>" + subtitle + "</html>");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sub.setForeground(ATMTheme.TEXT_MUTED_NV);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel divider = new JPanel();
        divider.setBackground(ATMTheme.ACCENT_BLUE);
        divider.setMaximumSize(new Dimension(72, 4));
        divider.setPreferredSize(new Dimension(72, 4));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);

        inner.add(logo);
        inner.add(Box.createVerticalStrut(22));
        inner.add(title);
        inner.add(Box.createVerticalStrut(10));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(22));
        inner.add(divider);
        inner.add(Box.createVerticalStrut(28));

        for (String item : highlights) {
            JLabel bullet = new JLabel("\u2022  " + item);
            bullet.setFont(ATMTheme.FONT_BODY);
            bullet.setForeground(ATMTheme.TEXT_ON_NAVY);
            bullet.setAlignmentX(Component.LEFT_ALIGNMENT);
            inner.add(bullet);
            inner.add(Box.createVerticalStrut(12));
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        hero.add(inner, gbc);
        return hero;
    }

    // -------------------------------------------------------------------------
    // APP Card (Sidebar + Top Header + Inner CardLayout)
    // -------------------------------------------------------------------------

    private JPanel buildAppCard() {
        JPanel app = new JPanel(new BorderLayout());
        app.add(buildSidebar(), BorderLayout.WEST);

        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.setBackground(ATMTheme.BG_LIGHT);
        rightSide.add(buildTopHeaderBar(), BorderLayout.NORTH);

        appContentPanel.add(buildDashboardView(), VIEW_DASHBOARD);
        appContentPanel.add(buildDepositView(), VIEW_DEPOSIT);
        appContentPanel.add(buildWithdrawView(), VIEW_WITHDRAW);
        appContentPanel.add(buildTransferView(), VIEW_TRANSFER);
        appContentPanel.add(buildHistoryView(), VIEW_HISTORY);
        appContentPanel.add(buildActivityHistoryView(), VIEW_ACTIVITY);
        appContentPanel.add(buildInterestView(), VIEW_INTEREST);
        appContentPanel.add(buildChangePinView(), VIEW_PIN);

        rightSide.add(appContentPanel, BorderLayout.CENTER);
        app.add(rightSide, BorderLayout.CENTER);
        return app;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(ATMTheme.NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        // Top Brand + User Card
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(new ATMTheme.BankLogoPanel(38));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel appName = new JLabel("BANK ATM");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        appName.setForeground(Color.WHITE);
        JLabel appSub = new JLabel("Simulation Engine");
        appSub.setFont(ATMTheme.FONT_SMALL);
        appSub.setForeground(ATMTheme.TEXT_MUTED_NV);
        brandText.add(appName);
        brandText.add(appSub);
        brandRow.add(brandText);

        ATMTheme.RoundedPanel userBox = new ATMTheme.RoundedPanel(12, ATMTheme.NAVY_MID, null);
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        userBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebarNameLabel = new JLabel("Customer Name");
        sidebarNameLabel.setFont(ATMTheme.FONT_BODY_BOLD);
        sidebarNameLabel.setForeground(Color.WHITE);
        sidebarAccountLabel = new JLabel("ACC000000");
        sidebarAccountLabel.setFont(ATMTheme.FONT_SMALL);
        sidebarAccountLabel.setForeground(ATMTheme.TEXT_MUTED_NV);
        userBox.add(sidebarNameLabel);
        userBox.add(Box.createVerticalStrut(2));
        userBox.add(sidebarAccountLabel);

        top.add(brandRow);
        top.add(Box.createVerticalStrut(20));
        top.add(userBox);
        top.add(Box.createVerticalStrut(18));

        // Navigation buttons
        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        addNavButton(navPanel, VIEW_DASHBOARD, "Dashboard");
        addNavButton(navPanel, VIEW_DEPOSIT, "Deposit Money");
        addNavButton(navPanel, VIEW_WITHDRAW, "Withdraw Money");
        addNavButton(navPanel, VIEW_TRANSFER, "Transfer Money");
        addNavButton(navPanel, VIEW_HISTORY, "Transaction History");
        addNavButton(navPanel, VIEW_ACTIVITY, "Activity History");
        addNavButton(navPanel, VIEW_INTEREST, "Savings Interest");
        addNavButton(navPanel, VIEW_PIN, "Change PIN");

        top.add(navPanel);
        sidebar.add(top, BorderLayout.NORTH);

        // Bottom Logout + Exit
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        ATMTheme.StyledButton logoutBtn = new ATMTheme.StyledButton(
                "Logout", ATMTheme.NAVY_MID, ATMTheme.NAVY_HOVER, Color.WHITE, null);
        logoutBtn.setFont(ATMTheme.FONT_NAV);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });

        ATMTheme.StyledButton exitBtn = ATMTheme.createDangerButton("Exit");
        exitBtn.setFont(ATMTheme.FONT_NAV);
        exitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        exitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmExit();
            }
        });

        bottom.add(logoutBtn);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(exitBtn);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavButton(JPanel container, final String viewKey, String label) {
        ATMTheme.StyledButton btn = new ATMTheme.StyledButton(
                label, ATMTheme.NAVY_DARK, ATMTheme.NAVY_HOVER, ATMTheme.TEXT_ON_NAVY, null);
        btn.setFont(ATMTheme.FONT_NAV);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(212, 40));
        btn.setArc(10);
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAppView(viewKey);
            }
        });
        navButtons.put(viewKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    private JPanel buildTopHeaderBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(ATMTheme.SURFACE_WHITE);
        bar.setPreferredSize(new Dimension(0, 66));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ATMTheme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(0, 28, 0, 28)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        left.setOpaque(false);
        topBarTitleLabel = new JLabel("Account Dashboard");
        topBarTitleLabel.setFont(ATMTheme.FONT_TITLE);
        topBarTitleLabel.setForeground(ATMTheme.NAVY_DARK);

        topBarBadgeLabel = new JLabel("Account");
        topBarBadgeLabel.setFont(ATMTheme.FONT_SMALL_BOLD);
        topBarBadgeLabel.setForeground(ATMTheme.ACCENT_BLUE);
        topBarBadgeLabel.setOpaque(true);
        topBarBadgeLabel.setBackground(ATMTheme.BADGE_BLUE_BG);
        topBarBadgeLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        left.add(topBarTitleLabel);
        left.add(topBarBadgeLabel);

        clockLabel = new JLabel();
        clockLabel.setFont(ATMTheme.FONT_SMALL);
        clockLabel.setForeground(ATMTheme.TEXT_SECONDARY);
        clockLabel.setVerticalAlignment(SwingConstants.CENTER);

        bar.add(left, BorderLayout.WEST);
        bar.add(clockLabel, BorderLayout.EAST);
        return bar;
    }

    // -------------------------------------------------------------------------
    // Inner View 1: DASHBOARD
    // -------------------------------------------------------------------------

    private JPanel buildDashboardView() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(ATMTheme.BG_LIGHT);
        page.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // Top section: Hero Balance Card + Metric Cards + Quick Actions
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        // Navy Balance Hero Card
        ATMTheme.RoundedPanel hero = new ATMTheme.RoundedPanel(16, ATMTheme.NAVY_DARK, null);
        hero.setLayout(new BorderLayout(20, 0));
        hero.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        JLabel balTitle = new JLabel("CURRENT BALANCE");
        balTitle.setFont(ATMTheme.FONT_SMALL_BOLD);
        balTitle.setForeground(ATMTheme.TEXT_MUTED_NV);

        dashBalanceValue = new JLabel("$0.00");
        dashBalanceValue.setFont(ATMTheme.FONT_HERO);
        dashBalanceValue.setForeground(Color.WHITE);

        dashHolderLabel = new JLabel("Account Holder");
        dashHolderLabel.setFont(ATMTheme.FONT_BODY);
        dashHolderLabel.setForeground(ATMTheme.TEXT_ON_NAVY);

        heroLeft.add(balTitle);
        heroLeft.add(Box.createVerticalStrut(4));
        heroLeft.add(dashBalanceValue);
        heroLeft.add(Box.createVerticalStrut(6));
        heroLeft.add(dashHolderLabel);

        JPanel heroRight = new JPanel();
        heroRight.setOpaque(false);
        heroRight.setLayout(new BoxLayout(heroRight, BoxLayout.Y_AXIS));

        dashStatusBadge = new JLabel("ACTIVE");
        dashStatusBadge.setFont(ATMTheme.FONT_SMALL_BOLD);
        dashStatusBadge.setForeground(ATMTheme.SUCCESS_GREEN);
        dashStatusBadge.setOpaque(true);
        dashStatusBadge.setBackground(ATMTheme.SUCCESS_BG);
        dashStatusBadge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        dashStatusBadge.setAlignmentX(Component.RIGHT_ALIGNMENT);

        dashAccountLabel = new JLabel("Account: ACC000000");
        dashAccountLabel.setFont(ATMTheme.FONT_BODY_BOLD);
        dashAccountLabel.setForeground(Color.WHITE);
        dashAccountLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        dashTypeLabel = new JLabel("Account Type");
        dashTypeLabel.setFont(ATMTheme.FONT_SMALL);
        dashTypeLabel.setForeground(ATMTheme.TEXT_MUTED_NV);
        dashTypeLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        heroRight.add(dashStatusBadge);
        heroRight.add(Box.createVerticalStrut(18));
        heroRight.add(dashAccountLabel);
        heroRight.add(Box.createVerticalStrut(4));
        heroRight.add(dashTypeLabel);

        hero.add(heroLeft, BorderLayout.WEST);
        hero.add(heroRight, BorderLayout.EAST);

        // 3 Metric Cards
        JPanel metricsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        metricsRow.setOpaque(false);
        metricsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        dashAvailableValue = new JLabel("$0.00");
        dashExtraTitle = new JLabel("Overdraft Limit");
        dashExtraValue = new JLabel("$0.00");
        dashTxnCountValue = new JLabel("0");

        metricsRow.add(createMetricCard("Available Funds", dashAvailableValue, ATMTheme.ACCENT_BLUE));
        metricsRow.add(createMetricCard(dashExtraTitle, dashExtraValue, ATMTheme.NAVY_MID));
        metricsRow.add(createMetricCard("Total Transactions", dashTxnCountValue, ATMTheme.SUCCESS_GREEN));

        // Quick Actions Row
        JPanel quickRow = new JPanel(new GridLayout(1, 6, 10, 0));
        quickRow.setOpaque(false);
        quickRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        quickRow.add(createQuickActionButton("Deposit", VIEW_DEPOSIT, true));
        quickRow.add(createQuickActionButton("Withdraw", VIEW_WITHDRAW, false));
        quickRow.add(createQuickActionButton("Transfer", VIEW_TRANSFER, false));
        quickRow.add(createQuickActionButton("Transactions", VIEW_HISTORY, false));
        quickRow.add(createQuickActionButton("Activity History", VIEW_ACTIVITY, false));
        quickRow.add(createQuickActionButton("Change PIN", VIEW_PIN, false));

        topSection.add(hero);
        topSection.add(Box.createVerticalStrut(16));
        topSection.add(metricsRow);
        topSection.add(Box.createVerticalStrut(16));
        topSection.add(quickRow);

        page.add(topSection, BorderLayout.NORTH);

        // Bottom Card: Recent Transactions JTable (latest 5 real transactions)
        ATMTheme.RoundedPanel recentCard = new ATMTheme.RoundedPanel(
                14, ATMTheme.SURFACE_WHITE, ATMTheme.BORDER_SUBTLE);
        recentCard.setLayout(new BorderLayout(0, 10));
        recentCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        JLabel recentTitle = new JLabel("Recent Transactions");
        recentTitle.setFont(ATMTheme.FONT_SUBTITLE);
        recentTitle.setForeground(ATMTheme.NAVY_DARK);

        ATMTheme.StyledButton viewAllBtn = ATMTheme.createSecondaryButton("View Full History");
        viewAllBtn.setPreferredSize(new Dimension(150, 32));
        viewAllBtn.setFont(ATMTheme.FONT_SMALL_BOLD);
        viewAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAppView(VIEW_HISTORY);
            }
        });
        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(viewAllBtn, BorderLayout.EAST);

        dashRecentModel = createReadOnlyTableModel();
        JTable recentTable = new JTable(dashRecentModel);
        ATMTheme.styleTransactionTable(recentTable);
        configureHistoryColumnWidths(recentTable);

        JScrollPane scroll = new JScrollPane(recentTable);
        scroll.setBorder(BorderFactory.createLineBorder(ATMTheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(Color.WHITE);

        recentCard.add(recentHeader, BorderLayout.NORTH);
        recentCard.add(scroll, BorderLayout.CENTER);
        page.add(recentCard, BorderLayout.CENTER);

        return page;
    }

    private ATMTheme.RoundedPanel createMetricCard(String titleText, JLabel valueLabel, Color accent) {
        JLabel title = new JLabel(titleText);
        title.setFont(ATMTheme.FONT_SMALL_BOLD);
        title.setForeground(ATMTheme.TEXT_SECONDARY);
        return createMetricCard(title, valueLabel, accent);
    }

    private ATMTheme.RoundedPanel createMetricCard(JLabel titleLabel, JLabel valueLabel, Color accent) {
        ATMTheme.RoundedPanel card = new ATMTheme.RoundedPanel(
                14, ATMTheme.SURFACE_WHITE, ATMTheme.BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        titleLabel.setFont(ATMTheme.FONT_SMALL_BOLD);
        titleLabel.setForeground(ATMTheme.TEXT_SECONDARY);

        valueLabel.setFont(ATMTheme.FONT_METRIC);
        valueLabel.setForeground(accent);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private ATMTheme.StyledButton createQuickActionButton(String text, final String viewKey, boolean primary) {
        ATMTheme.StyledButton btn = primary
                ? ATMTheme.createPrimaryButton(text)
                : ATMTheme.createSecondaryButton(text);
        btn.setFont(ATMTheme.FONT_SMALL_BOLD);
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAppView(viewKey);
            }
        });
        return btn;
    }

    // -------------------------------------------------------------------------
    // Inner View 2: DEPOSIT
    // -------------------------------------------------------------------------

    private JPanel buildDepositView() {
        JPanel wrapper = createCenteredFormWrapper();
        ATMTheme.RoundedPanel card = createFormCard(480);

        JLabel title = createCardHeading("Deposit Funds");
        JLabel desc = createCardSubtitle("Add money securely to your current account.");

        depositBalanceLabel = new JLabel("Current Balance: $0.00");
        depositBalanceLabel.setFont(ATMTheme.FONT_BODY_BOLD);
        depositBalanceLabel.setForeground(ATMTheme.NAVY_MID);
        depositBalanceLabel.setOpaque(true);
        depositBalanceLabel.setBackground(ATMTheme.INFO_BG);
        depositBalanceLabel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        depositBalanceLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        depositBalanceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        depositAmountField = ATMTheme.createTextField();
        depositAmountField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel chips = createAmountChips(depositAmountField);

        depositStatusLabel = createStatusLabel();
        depositStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ATMTheme.StyledButton submit = ATMTheme.createPrimaryButton("Deposit Money");
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDeposit();
            }
        });

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(18));
        card.add(depositBalanceLabel);
        card.add(Box.createVerticalStrut(18));
        card.add(leftAlignedLabel("Deposit Amount ($)"));
        card.add(Box.createVerticalStrut(6));
        card.add(depositAmountField);
        card.add(Box.createVerticalStrut(10));
        card.add(chips);
        card.add(Box.createVerticalStrut(14));
        card.add(depositStatusLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(submit);

        wrapper.add(card);
        return wrapper;
    }

    // -------------------------------------------------------------------------
    // Inner View 3: WITHDRAW
    // -------------------------------------------------------------------------

    private JPanel buildWithdrawView() {
        JPanel wrapper = createCenteredFormWrapper();
        ATMTheme.RoundedPanel card = createFormCard(480);

        JLabel title = createCardHeading("Withdraw Funds");
        JLabel desc = createCardSubtitle("PIN confirmation is required to authorize withdrawals.");

        JPanel infoBox = new JPanel(new GridLayout(2, 1, 0, 4));
        infoBox.setBackground(ATMTheme.INFO_BG);
        infoBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        withdrawBalanceLabel = new JLabel("Current Balance: $0.00");
        withdrawBalanceLabel.setFont(ATMTheme.FONT_BODY_BOLD);
        withdrawBalanceLabel.setForeground(ATMTheme.NAVY_MID);
        withdrawAvailableLabel = new JLabel("Available to Withdraw: $0.00");
        withdrawAvailableLabel.setFont(ATMTheme.FONT_SMALL);
        withdrawAvailableLabel.setForeground(ATMTheme.TEXT_SECONDARY);
        infoBox.add(withdrawBalanceLabel);
        infoBox.add(withdrawAvailableLabel);

        withdrawAmountField = ATMTheme.createTextField();
        withdrawAmountField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel chips = createAmountChips(withdrawAmountField);

        withdrawPinField = ATMTheme.createPasswordField();
        withdrawPinField.setAlignmentX(Component.LEFT_ALIGNMENT);

        withdrawStatusLabel = createStatusLabel();
        withdrawStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ATMTheme.StyledButton submit = ATMTheme.createDangerButton("Withdraw Money");
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleWithdraw();
            }
        });

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(16));
        card.add(infoBox);
        card.add(Box.createVerticalStrut(16));
        card.add(leftAlignedLabel("Withdrawal Amount ($)"));
        card.add(Box.createVerticalStrut(6));
        card.add(withdrawAmountField);
        card.add(Box.createVerticalStrut(10));
        card.add(chips);
        card.add(Box.createVerticalStrut(14));
        card.add(leftAlignedLabel("Confirm 4-Digit PIN"));
        card.add(Box.createVerticalStrut(6));
        card.add(withdrawPinField);
        card.add(Box.createVerticalStrut(12));
        card.add(withdrawStatusLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(submit);

        wrapper.add(card);
        return wrapper;
    }

    // -------------------------------------------------------------------------
    // Inner View 4: TRANSFER
    // -------------------------------------------------------------------------

    private JPanel buildTransferView() {
        JPanel wrapper = createCenteredFormWrapper();
        ATMTheme.RoundedPanel card = createFormCard(500);

        JLabel title = createCardHeading("Transfer Money");
        JLabel desc = createCardSubtitle("Send funds instantly to another registered account.");

        JPanel infoBox = new JPanel(new GridLayout(2, 1, 0, 4));
        infoBox.setBackground(ATMTheme.INFO_BG);
        infoBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        transferSourceLabel = new JLabel("From Account: ACC000000");
        transferSourceLabel.setFont(ATMTheme.FONT_BODY_BOLD);
        transferSourceLabel.setForeground(ATMTheme.NAVY_MID);
        transferAvailableLabel = new JLabel("Available Funds: $0.00");
        transferAvailableLabel.setFont(ATMTheme.FONT_SMALL);
        transferAvailableLabel.setForeground(ATMTheme.TEXT_SECONDARY);
        infoBox.add(transferSourceLabel);
        infoBox.add(transferAvailableLabel);

        transferPickCombo = new JComboBox<String>();
        transferPickCombo.setFont(ATMTheme.FONT_SMALL);
        transferPickCombo.setBackground(Color.WHITE);
        transferPickCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        transferPickCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        transferPickCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object selected = transferPickCombo.getSelectedItem();
                if (selected != null) {
                    String text = selected.toString();
                    int sep = text.indexOf(" - ");
                    if (sep > 0) {
                        transferRecipientField.setText(text.substring(0, sep).trim());
                    }
                }
            }
        });

        transferRecipientField = createCompactTextField();
        transferAmountField = createCompactTextField();
        transferPinField = createCompactPasswordField();

        transferStatusLabel = createStatusLabel();
        transferStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ATMTheme.StyledButton submit = ATMTheme.createPrimaryButton("Send Transfer");
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleTransfer();
            }
        });

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(14));
        card.add(infoBox);
        card.add(Box.createVerticalStrut(14));
        card.add(leftAlignedLabel("Select Registered Recipient (optional)"));
        card.add(Box.createVerticalStrut(4));
        card.add(transferPickCombo);
        card.add(Box.createVerticalStrut(10));
        card.add(leftAlignedLabel("Recipient Account Number"));
        card.add(Box.createVerticalStrut(4));
        card.add(transferRecipientField);
        card.add(Box.createVerticalStrut(10));
        card.add(leftAlignedLabel("Transfer Amount ($)"));
        card.add(Box.createVerticalStrut(4));
        card.add(transferAmountField);
        card.add(Box.createVerticalStrut(10));
        card.add(leftAlignedLabel("Confirm 4-Digit PIN"));
        card.add(Box.createVerticalStrut(4));
        card.add(transferPinField);
        card.add(Box.createVerticalStrut(12));
        card.add(transferStatusLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(submit);

        wrapper.add(card);
        return wrapper;
    }

    // -------------------------------------------------------------------------
    // Inner View 5: TRANSACTION HISTORY (JTable)
    // -------------------------------------------------------------------------

    private JPanel buildHistoryView() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(ATMTheme.BG_LIGHT);
        page.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        ATMTheme.RoundedPanel card = new ATMTheme.RoundedPanel(
                14, ATMTheme.SURFACE_WHITE, ATMTheme.BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Full Transaction Ledger");
        title.setFont(ATMTheme.FONT_SUBTITLE);
        title.setForeground(ATMTheme.NAVY_DARK);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);
        JLabel filterLabel = new JLabel("Filter Type:");
        filterLabel.setFont(ATMTheme.FONT_SMALL_BOLD);
        filterLabel.setForeground(ATMTheme.TEXT_SECONDARY);

        historyFilterCombo = new JComboBox<String>(new String[] {
                "ALL", "DEPOSIT", "WITHDRAWAL", "TRANSFER IN", "TRANSFER OUT", "INTEREST"
        });
        historyFilterCombo.setFont(ATMTheme.FONT_SMALL);
        historyFilterCombo.setBackground(Color.WHITE);
        historyFilterCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshHistoryTable();
            }
        });

        ATMTheme.StyledButton refreshBtn = ATMTheme.createSecondaryButton("Refresh");
        refreshBtn.setPreferredSize(new Dimension(96, 30));
        refreshBtn.setFont(ATMTheme.FONT_SMALL_BOLD);
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshHistoryTable();
            }
        });

        filterPanel.add(filterLabel);
        filterPanel.add(historyFilterCombo);
        filterPanel.add(refreshBtn);

        header.add(title, BorderLayout.WEST);
        header.add(filterPanel, BorderLayout.EAST);

        historyModel = createReadOnlyTableModel();
        JTable historyTable = new JTable(historyModel);
        ATMTheme.styleTransactionTable(historyTable);
        configureHistoryColumnWidths(historyTable);

        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setBorder(BorderFactory.createLineBorder(ATMTheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(Color.WHITE);

        historySummaryLabel = new JLabel("Transactions: 0");
        historySummaryLabel.setFont(ATMTheme.FONT_SMALL_BOLD);
        historySummaryLabel.setForeground(ATMTheme.NAVY_MID);
        historySummaryLabel.setOpaque(true);
        historySummaryLabel.setBackground(ATMTheme.INFO_BG);
        historySummaryLabel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(historySummaryLabel, BorderLayout.SOUTH);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    // -------------------------------------------------------------------------
    // Inner View 5b: ACTIVITY HISTORY MANAGEMENT (Persistent JTable)
    // -------------------------------------------------------------------------

    private JPanel buildActivityHistoryView() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(ATMTheme.BG_LIGHT);
        page.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        ATMTheme.RoundedPanel card = new ATMTheme.RoundedPanel(
                14, ATMTheme.SURFACE_WHITE, ATMTheme.BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // Top section: Title + Back to Dashboard + Filter Toolbar
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Persistent Activity History");
        title.setFont(ATMTheme.FONT_SUBTITLE);
        title.setForeground(ATMTheme.NAVY_DARK);

        ATMTheme.StyledButton backBtn = ATMTheme.createSecondaryButton("Back to Dashboard");
        backBtn.setPreferredSize(new Dimension(168, 34));
        backBtn.setFont(ATMTheme.FONT_SMALL_BOLD);
        backBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAppView(VIEW_DASHBOARD);
            }
        });

        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(backBtn, BorderLayout.EAST);

        // Filter toolbar
        ATMTheme.RoundedPanel filterBar = new ATMTheme.RoundedPanel(
                10, ATMTheme.BG_LIGHT, ATMTheme.BORDER_SUBTLE);
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel typeLbl = new JLabel("Type:");
        typeLbl.setFont(ATMTheme.FONT_SMALL_BOLD);
        typeLbl.setForeground(ATMTheme.TEXT_SECONDARY);

        activityTypeCombo = new JComboBox<String>(ActivityHistoryManager.ALL_ACTIVITY_TYPES);
        activityTypeCombo.setFont(ATMTheme.FONT_SMALL);
        activityTypeCombo.setBackground(Color.WHITE);
        activityTypeCombo.setPreferredSize(new Dimension(132, 30));
        activityTypeCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshActivityTable();
            }
        });

        JLabel dateLbl = new JLabel("Date:");
        dateLbl.setFont(ATMTheme.FONT_SMALL_BOLD);
        dateLbl.setForeground(ATMTheme.TEXT_SECONDARY);

        activityDateCombo = new JComboBox<String>(new String[] { "ALL" });
        activityDateCombo.setFont(ATMTheme.FONT_SMALL);
        activityDateCombo.setBackground(Color.WHITE);
        activityDateCombo.setEditable(true);
        activityDateCombo.setPreferredSize(new Dimension(118, 30));
        activityDateCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!updatingActivityDates) {
                    refreshActivityTable();
                }
            }
        });

        JLabel searchLbl = new JLabel("Account #:");
        searchLbl.setFont(ATMTheme.FONT_SMALL_BOLD);
        searchLbl.setForeground(ATMTheme.TEXT_SECONDARY);

        activitySearchField = new JTextField();
        activitySearchField.setFont(ATMTheme.FONT_SMALL);
        activitySearchField.setPreferredSize(new Dimension(138, 30));
        activitySearchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ATMTheme.BORDER_SUBTLE, 1, true),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        activitySearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshActivityTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshActivityTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshActivityTable();
            }
        });

        ATMTheme.StyledButton refreshBtn = ATMTheme.createPrimaryButton("Refresh");
        refreshBtn.setPreferredSize(new Dimension(88, 30));
        refreshBtn.setFont(ATMTheme.FONT_SMALL_BOLD);
        refreshBtn.setArc(8);
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                activityHistory.reloadFromDisk();
                refreshActivityDateOptions();
                refreshActivityTable();
            }
        });

        ATMTheme.StyledButton clearBtn = ATMTheme.createSecondaryButton("Clear");
        clearBtn.setPreferredSize(new Dimension(76, 30));
        clearBtn.setFont(ATMTheme.FONT_SMALL_BOLD);
        clearBtn.setArc(8);
        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                activityTypeCombo.setSelectedIndex(0);
                updatingActivityDates = true;
                activityDateCombo.setSelectedItem("ALL");
                updatingActivityDates = false;
                activitySearchField.setText("");
                refreshActivityTable();
            }
        });

        filterBar.add(typeLbl);
        filterBar.add(activityTypeCombo);
        filterBar.add(dateLbl);
        filterBar.add(activityDateCombo);
        filterBar.add(searchLbl);
        filterBar.add(activitySearchField);
        filterBar.add(refreshBtn);
        filterBar.add(clearBtn);

        top.add(titleRow);
        top.add(Box.createVerticalStrut(10));
        top.add(filterBar);

        activityModel = createReadOnlyTableModel(ACTIVITY_COLUMNS);
        JTable activityTable = new JTable(activityModel);
        ATMTheme.styleActivityTable(activityTable);
        configureActivityColumnWidths(activityTable);

        JScrollPane scroll = new JScrollPane(activityTable);
        scroll.setBorder(BorderFactory.createLineBorder(ATMTheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(Color.WHITE);

        activitySummaryLabel = new JLabel("Activity Records: 0");
        activitySummaryLabel.setFont(ATMTheme.FONT_SMALL_BOLD);
        activitySummaryLabel.setForeground(ATMTheme.NAVY_MID);
        activitySummaryLabel.setOpaque(true);
        activitySummaryLabel.setBackground(ATMTheme.INFO_BG);
        activitySummaryLabel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        card.add(top, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(activitySummaryLabel, BorderLayout.SOUTH);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    // -------------------------------------------------------------------------
    // Inner View 6: SAVINGS INTEREST
    // -------------------------------------------------------------------------

    private JPanel buildInterestView() {
        JPanel wrapper = createCenteredFormWrapper();
        interestCardLayout = new CardLayout();
        interestContentWrapper = new JPanel(interestCardLayout);
        interestContentWrapper.setOpaque(false);

        // Savings card
        ATMTheme.RoundedPanel savingsCard = createFormCard(500);
        JLabel title = createCardHeading("Savings Interest Calculator");
        JLabel desc = createCardSubtitle("Preview and optionally credit simple interest to your savings balance.");

        JPanel infoBox = new JPanel(new GridLayout(2, 1, 0, 4));
        infoBox.setBackground(ATMTheme.INFO_BG);
        infoBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        interestBalanceLabel = new JLabel("Current Balance: $0.00");
        interestBalanceLabel.setFont(ATMTheme.FONT_BODY_BOLD);
        interestBalanceLabel.setForeground(ATMTheme.NAVY_MID);
        interestRateLabel = new JLabel("Annual Interest Rate: 0.00%");
        interestRateLabel.setFont(ATMTheme.FONT_SMALL);
        interestRateLabel.setForeground(ATMTheme.TEXT_SECONDARY);
        infoBox.add(interestBalanceLabel);
        infoBox.add(interestRateLabel);

        interestMonthsField = ATMTheme.createTextField();
        interestMonthsField.setText("12");
        interestMonthsField.setAlignmentX(Component.LEFT_ALIGNMENT);

        ATMTheme.RoundedPanel previewBox = new ATMTheme.RoundedPanel(
                10, ATMTheme.SUCCESS_BG, new Color(184, 226, 204));
        previewBox.setLayout(new GridLayout(2, 1, 0, 4));
        previewBox.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        previewBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        previewBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        interestPreviewLabel = new JLabel("Projected Interest: $0.00");
        interestPreviewLabel.setFont(ATMTheme.FONT_BODY_BOLD);
        interestPreviewLabel.setForeground(ATMTheme.SUCCESS_GREEN);
        interestNewBalanceLabel = new JLabel("Projected Balance After Interest: $0.00");
        interestNewBalanceLabel.setFont(ATMTheme.FONT_SMALL);
        interestNewBalanceLabel.setForeground(ATMTheme.TEXT_PRIMARY);
        previewBox.add(interestPreviewLabel);
        previewBox.add(interestNewBalanceLabel);

        interestStatusLabel = createStatusLabel();
        interestStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        ATMTheme.StyledButton calcBtn = ATMTheme.createSecondaryButton("Calculate Preview");
        calcBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCalculateInterest(false);
            }
        });

        ATMTheme.StyledButton applyBtn = ATMTheme.createPrimaryButton("Credit Interest");
        applyBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCalculateInterest(true);
            }
        });

        btnRow.add(calcBtn);
        btnRow.add(applyBtn);

        savingsCard.add(title);
        savingsCard.add(Box.createVerticalStrut(4));
        savingsCard.add(desc);
        savingsCard.add(Box.createVerticalStrut(16));
        savingsCard.add(infoBox);
        savingsCard.add(Box.createVerticalStrut(16));
        savingsCard.add(leftAlignedLabel("Time Period in Months (1 - 120)"));
        savingsCard.add(Box.createVerticalStrut(6));
        savingsCard.add(interestMonthsField);
        savingsCard.add(Box.createVerticalStrut(14));
        savingsCard.add(previewBox);
        savingsCard.add(Box.createVerticalStrut(12));
        savingsCard.add(interestStatusLabel);
        savingsCard.add(Box.createVerticalStrut(14));
        savingsCard.add(btnRow);

        // Not-savings informational card
        ATMTheme.RoundedPanel notSavingsCard = createFormCard(500);
        JLabel nsTitle = createCardHeading("Savings Interest Unavailable");
        interestNotSavingsDesc = new JLabel(
                "<html>Interest calculation is available only for Savings Accounts.<br>"
                        + "Your current account is a Checking Account with overdraft protection.</html>");
        interestNotSavingsDesc.setFont(ATMTheme.FONT_BODY);
        interestNotSavingsDesc.setForeground(ATMTheme.TEXT_SECONDARY);
        interestNotSavingsDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        ATMTheme.StyledButton backDashBtn = ATMTheme.createPrimaryButton("Return to Dashboard");
        backDashBtn.setMaximumSize(new Dimension(220, 42));
        backDashBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backDashBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAppView(VIEW_DASHBOARD);
            }
        });

        notSavingsCard.add(nsTitle);
        notSavingsCard.add(Box.createVerticalStrut(12));
        notSavingsCard.add(interestNotSavingsDesc);
        notSavingsCard.add(Box.createVerticalStrut(22));
        notSavingsCard.add(backDashBtn);

        interestContentWrapper.add(savingsCard, "SAVINGS");
        interestContentWrapper.add(notSavingsCard, "CHECKING");
        wrapper.add(interestContentWrapper);
        return wrapper;
    }

    // -------------------------------------------------------------------------
    // Inner View 7: CHANGE PIN
    // -------------------------------------------------------------------------

    private JPanel buildChangePinView() {
        JPanel wrapper = createCenteredFormWrapper();
        ATMTheme.RoundedPanel card = createFormCard(480);

        JLabel title = createCardHeading("Change Account PIN");
        JLabel desc = createCardSubtitle("Verify your current 4-digit PIN before setting a new one.");

        oldPinField = ATMTheme.createPasswordField();
        oldPinField.setAlignmentX(Component.LEFT_ALIGNMENT);

        newPinField = ATMTheme.createPasswordField();
        newPinField.setAlignmentX(Component.LEFT_ALIGNMENT);

        confirmNewPinField = ATMTheme.createPasswordField();
        confirmNewPinField.setAlignmentX(Component.LEFT_ALIGNMENT);

        final char defaultEcho = oldPinField.getEchoChar();
        final JCheckBox showPins = new JCheckBox("Show PINs");
        showPins.setFont(ATMTheme.FONT_SMALL);
        showPins.setForeground(ATMTheme.TEXT_SECONDARY);
        showPins.setOpaque(false);
        showPins.setFocusPainted(false);
        showPins.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPins.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                char echo = showPins.isSelected() ? (char) 0 : defaultEcho;
                oldPinField.setEchoChar(echo);
                newPinField.setEchoChar(echo);
                confirmNewPinField.setEchoChar(echo);
            }
        });

        pinStatusLabel = createStatusLabel();
        pinStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ATMTheme.StyledButton submit = ATMTheme.createPrimaryButton("Update PIN");
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleChangePin();
            }
        });

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(20));
        card.add(leftAlignedLabel("Current 4-Digit PIN"));
        card.add(Box.createVerticalStrut(6));
        card.add(oldPinField);
        card.add(Box.createVerticalStrut(14));
        card.add(leftAlignedLabel("New 4-Digit PIN"));
        card.add(Box.createVerticalStrut(6));
        card.add(newPinField);
        card.add(Box.createVerticalStrut(14));
        card.add(leftAlignedLabel("Confirm New 4-Digit PIN"));
        card.add(Box.createVerticalStrut(6));
        card.add(confirmNewPinField);
        card.add(Box.createVerticalStrut(8));
        card.add(showPins);
        card.add(Box.createVerticalStrut(12));
        card.add(pinStatusLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(submit);

        wrapper.add(card);
        return wrapper;
    }

    // -------------------------------------------------------------------------
    // Action Handlers (Connected to Existing OOP Banking Model)
    // -------------------------------------------------------------------------

    private void handleLogin() {
        String accountNumber = loginAccountField.getText().trim();
        char[] pinChars = loginPinField.getPassword();
        String pin = new String(pinChars).trim();
        Arrays.fill(pinChars, '\0');

        if (accountNumber.isEmpty()) {
            setError(loginStatusLabel, "Please enter your account number.");
            loginAccountField.requestFocusInWindow();
            return;
        }
        if (pin.isEmpty()) {
            setError(loginStatusLabel, "Please enter your 4-digit PIN.");
            loginPinField.requestFocusInWindow();
            return;
        }

        BankAccount target = bank.findAccount(accountNumber);
        if (target == null) {
            logActivity(accountNumber, ActivityRecord.TYPE_FAILED_LOGIN, null,
                    ActivityRecord.STATUS_FAILED, "Login failed: account not found");
            setError(loginStatusLabel, "Account '" + accountNumber + "' was not found. Register first.");
            return;
        }

        if (target.getCustomer().isLocked()) {
            logActivity(target.getAccountNumber(), ActivityRecord.TYPE_FAILED_LOGIN, null,
                    ActivityRecord.STATUS_FAILED, "Login blocked: account is locked");
            setError(loginStatusLabel, "Account locked after " + Customer.MAX_PIN_ATTEMPTS
                    + " failed PIN attempts. Contact support.");
            return;
        }

        try {
            BankAccount authenticated = bank.authenticate(accountNumber, pin);
            logActivity(authenticated.getAccountNumber(), ActivityRecord.TYPE_LOGIN, null,
                    ActivityRecord.STATUS_SUCCESS,
                    "Customer '" + authenticated.getCustomer().getName() + "' logged in");
            loginPinField.setText("");
            clearStatus(loginStatusLabel);
            enterAuthenticatedWorkspace(authenticated);
        } catch (InvalidPINException e) {
            loginPinField.setText("");
            logActivity(target.getAccountNumber(), ActivityRecord.TYPE_FAILED_LOGIN, null,
                    ActivityRecord.STATUS_FAILED,
                    e.isAccountLocked()
                            ? "Login failed: account locked after 3 consecutive invalid PIN attempts"
                            : "Login failed: " + e.getMessage());
            setError(loginStatusLabel, e.getMessage());
        } catch (IllegalArgumentException e) {
            logActivity(accountNumber, ActivityRecord.TYPE_FAILED_LOGIN, null,
                    ActivityRecord.STATUS_FAILED, "Login failed: " + e.getMessage());
            setError(loginStatusLabel, e.getMessage());
        }
    }

    private void handleRegister() {
        boolean isChecking = (regTypeCombo.getSelectedIndex() == 0);
        String customerId = regCustomerIdField.getText().trim();
        String name = regNameField.getText().trim();
        String accountNumber = regAccountNumberField.getText().trim().toUpperCase();

        char[] pinChars = regPinField.getPassword();
        char[] confirmChars = regConfirmPinField.getPassword();
        String pin = new String(pinChars).trim();
        String confirmPin = new String(confirmChars).trim();
        Arrays.fill(pinChars, '\0');
        Arrays.fill(confirmChars, '\0');

        if (customerId.isEmpty()) {
            setError(regStatusLabel, "Customer ID cannot be empty.");
            return;
        }
        if (bank.isCustomerIdTaken(customerId)) {
            logActivity(accountNumber.isEmpty() ? "N/A" : accountNumber, ActivityRecord.TYPE_REGISTRATION,
                    null, ActivityRecord.STATUS_FAILED,
                    "Registration failed: duplicate Customer ID '" + customerId + "'");
            setError(regStatusLabel, "Customer ID '" + customerId + "' is already registered.");
            return;
        }
        if (name.isEmpty()) {
            setError(regStatusLabel, "Full name cannot be empty.");
            return;
        }
        if (!name.matches(".*\\p{L}.*")) {
            setError(regStatusLabel, "Customer name must contain at least one letter.");
            return;
        }
        if (!Bank.isValidAccountNumberFormat(accountNumber)) {
            setError(regStatusLabel, "Account number must be 4-20 letters, digits, or hyphens.");
            return;
        }
        if (bank.isAccountNumberTaken(accountNumber)) {
            logActivity(accountNumber, ActivityRecord.TYPE_REGISTRATION,
                    null, ActivityRecord.STATUS_FAILED,
                    "Registration failed: account number already exists");
            setError(regStatusLabel, "Account number '" + accountNumber + "' is already taken.");
            return;
        }
        if (!Customer.isValidPinFormat(pin)) {
            setError(regStatusLabel, "PIN must be exactly 4 numeric digits (0-9).");
            return;
        }
        if (!pin.equals(confirmPin)) {
            setError(regStatusLabel, "PIN and Confirm PIN do not match.");
            return;
        }

        double initialDeposit;
        try {
            initialDeposit = parseFiniteDouble(regInitialDepositField.getText(), "Initial deposit");
            if (initialDeposit < 0) {
                setError(regStatusLabel, "Initial deposit cannot be negative.");
                return;
            }
        } catch (IllegalArgumentException e) {
            setError(regStatusLabel, e.getMessage());
            return;
        }

        double extraValue;
        try {
            extraValue = parseFiniteDouble(
                    regExtraField.getText(),
                    isChecking ? "Overdraft limit" : "Annual interest rate");
        } catch (IllegalArgumentException e) {
            setError(regStatusLabel, e.getMessage());
            return;
        }

        try {
            BankAccount created;
            if (isChecking) {
                created = bank.createCheckingAccountWithNumber(
                        customerId, name, accountNumber, pin, initialDeposit, extraValue);
            } else {
                created = bank.createSavingsAccountWithNumber(
                        customerId, name, accountNumber, pin, initialDeposit, extraValue);
            }

            Double loggedAmount = (created.getBalance() > 0)
                    ? Double.valueOf(created.getBalance())
                    : null;
            logActivity(created.getAccountNumber(), ActivityRecord.TYPE_REGISTRATION,
                    loggedAmount, ActivityRecord.STATUS_SUCCESS,
                    "Registered " + created.getAccountType()
                            + " for '" + created.getCustomer().getName()
                            + "' (Customer ID: " + created.getCustomer().getCustomerId() + ")");

            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!\n\n"
                            + "Account Holder : " + created.getCustomer().getName() + "\n"
                            + "Customer ID    : " + created.getCustomer().getCustomerId() + "\n"
                            + "Account Number : " + created.getAccountNumber() + "\n"
                            + "Account Type   : " + created.getAccountType() + "\n"
                            + "Opening Balance: " + BankAccount.formatCurrency(created.getBalance()),
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);

            showLoginCard(created.getAccountNumber());
        } catch (IllegalArgumentException e) {
            logActivity(accountNumber, ActivityRecord.TYPE_REGISTRATION, null,
                    ActivityRecord.STATUS_FAILED, "Registration failed: " + e.getMessage());
            setError(regStatusLabel, e.getMessage());
        }
    }

    private void handleDeposit() {
        double amount;
        try {
            amount = parseFiniteDouble(depositAmountField.getText(), "Deposit amount");
        } catch (IllegalArgumentException e) {
            setError(depositStatusLabel, e.getMessage());
            return;
        }

        try {
            currentAccount.deposit(amount);
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_DEPOSIT,
                    Double.valueOf(amount), ActivityRecord.STATUS_SUCCESS,
                    "Cash deposit (New balance: " + BankAccount.formatCurrency(currentAccount.getBalance()) + ")");
            depositAmountField.setText("");
            refreshAllAccountViews();
            setSuccess(depositStatusLabel,
                    "Deposited " + BankAccount.formatCurrency(amount)
                            + ". New balance: " + BankAccount.formatCurrency(currentAccount.getBalance()));
        } catch (IllegalArgumentException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_DEPOSIT,
                    Double.valueOf(amount), ActivityRecord.STATUS_FAILED,
                    "Deposit rejected: " + e.getMessage());
            setError(depositStatusLabel, e.getMessage());
        }
    }

    private void handleWithdraw() {
        double amount;
        try {
            amount = parseFiniteDouble(withdrawAmountField.getText(), "Withdrawal amount");
        } catch (IllegalArgumentException e) {
            setError(withdrawStatusLabel, e.getMessage());
            return;
        }

        String pin = readAndClearPassword(withdrawPinField);
        if (pin.isEmpty()) {
            setError(withdrawStatusLabel, "Please enter your 4-digit PIN to authorize withdrawal.");
            return;
        }

        try {
            currentAccount.verifyPin(pin);
        } catch (InvalidPINException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_WITHDRAWAL,
                    Double.valueOf(amount), ActivityRecord.STATUS_FAILED,
                    "Withdrawal unauthorized: PIN verification failed");
            handlePinFailure(e, withdrawStatusLabel);
            return;
        }

        try {
            currentAccount.withdraw(amount);
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_WITHDRAWAL,
                    Double.valueOf(amount), ActivityRecord.STATUS_SUCCESS,
                    "Cash withdrawal (New balance: " + BankAccount.formatCurrency(currentAccount.getBalance()) + ")");
            withdrawAmountField.setText("");
            refreshAllAccountViews();
            setSuccess(withdrawStatusLabel,
                    "Withdrew " + BankAccount.formatCurrency(amount)
                            + ". New balance: " + BankAccount.formatCurrency(currentAccount.getBalance()));
        } catch (InsufficientFundsException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_WITHDRAWAL,
                    Double.valueOf(amount), ActivityRecord.STATUS_FAILED,
                    "Withdrawal failed: insufficient funds");
            setError(withdrawStatusLabel, e.getMessage());
        } catch (IllegalArgumentException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_WITHDRAWAL,
                    Double.valueOf(amount), ActivityRecord.STATUS_FAILED,
                    "Withdrawal rejected: " + e.getMessage());
            setError(withdrawStatusLabel, e.getMessage());
        }
    }

    private void handleTransfer() {
        String recipientNumber = transferRecipientField.getText().trim().toUpperCase();
        if (recipientNumber.isEmpty()) {
            setError(transferStatusLabel, "Please enter a recipient account number.");
            return;
        }

        double amount;
        try {
            amount = parseFiniteDouble(transferAmountField.getText(), "Transfer amount");
        } catch (IllegalArgumentException e) {
            setError(transferStatusLabel, e.getMessage());
            return;
        }

        String pin = readAndClearPassword(transferPinField);
        if (pin.isEmpty()) {
            setError(transferStatusLabel, "Please enter your 4-digit PIN to authorize transfer.");
            return;
        }

        try {
            currentAccount.verifyPin(pin);
        } catch (InvalidPINException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_TRANSFER,
                    Double.valueOf(amount), ActivityRecord.STATUS_FAILED,
                    "Transfer to " + recipientNumber + " unauthorized: PIN verification failed");
            handlePinFailure(e, transferStatusLabel);
            return;
        }

        try {
            bank.transfer(currentAccount.getAccountNumber(), recipientNumber, amount);
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_TRANSFER,
                    Double.valueOf(amount), ActivityRecord.STATUS_SUCCESS,
                    "Transferred to " + recipientNumber
                            + " (New balance: " + BankAccount.formatCurrency(currentAccount.getBalance()) + ")");
            transferAmountField.setText("");
            refreshAllAccountViews();
            setSuccess(transferStatusLabel,
                    "Transferred " + BankAccount.formatCurrency(amount)
                            + " to " + recipientNumber
                            + ". New balance: " + BankAccount.formatCurrency(currentAccount.getBalance()));
        } catch (InsufficientFundsException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_TRANSFER,
                    Double.valueOf(amount), ActivityRecord.STATUS_FAILED,
                    "Transfer to " + recipientNumber + " failed: insufficient funds");
            setError(transferStatusLabel, e.getMessage());
        } catch (IllegalArgumentException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_TRANSFER,
                    Double.valueOf(amount), ActivityRecord.STATUS_FAILED,
                    "Transfer failed: " + e.getMessage());
            setError(transferStatusLabel, e.getMessage());
        }
    }

    private void handleCalculateInterest(boolean applyToBalance) {
        if (!(currentAccount instanceof SavingsAccount)) {
            return;
        }
        SavingsAccount savings = (SavingsAccount) currentAccount;

        int months;
        try {
            months = Integer.parseInt(interestMonthsField.getText().trim());
            if (months < 1 || months > 120) {
                setError(interestStatusLabel, "Please enter a whole number of months between 1 and 120.");
                return;
            }
        } catch (NumberFormatException e) {
            setError(interestStatusLabel, "Please enter a valid whole number of months (1-120).");
            return;
        }

        double interest = savings.calculateInterest(months);
        interestPreviewLabel.setText("Projected Interest (" + months
                + (months == 1 ? " month): " : " months): ")
                + BankAccount.formatCurrency(interest));
        interestNewBalanceLabel.setText("Projected Balance After Interest: "
                + BankAccount.formatCurrency(savings.getBalance() + interest));

        if (applyToBalance) {
            double credited = savings.applyInterest(months);
            refreshAllAccountViews();
            updateInterestView();
            if (credited > 0) {
                setSuccess(interestStatusLabel,
                        "Credited " + BankAccount.formatCurrency(credited)
                                + " interest! Updated balance: "
                                + BankAccount.formatCurrency(savings.getBalance()));
            } else {
                setInfo(interestStatusLabel, "Calculated interest is $0.00. No credit applied.");
            }
        } else {
            setInfo(interestStatusLabel, "Preview updated. Balance was not modified.");
        }
    }

    private void handleChangePin() {
        String oldPin = readAndClearPassword(oldPinField);
        String newPin = readAndClearPassword(newPinField);
        String confirmNew = readAndClearPassword(confirmNewPinField);

        if (oldPin.isEmpty()) {
            setError(pinStatusLabel, "Please enter your current 4-digit PIN.");
            return;
        }
        if (!Customer.isValidPinFormat(newPin)) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_PIN_CHANGE,
                    null, ActivityRecord.STATUS_FAILED,
                    "PIN change failed: new PIN format invalid");
            setError(pinStatusLabel, "New PIN must be exactly 4 numeric digits (0-9).");
            return;
        }
        if (!newPin.equals(confirmNew)) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_PIN_CHANGE,
                    null, ActivityRecord.STATUS_FAILED,
                    "PIN change failed: confirmation PIN did not match");
            setError(pinStatusLabel, "New PIN and Confirm New PIN do not match.");
            return;
        }

        try {
            currentAccount.changePin(oldPin, newPin);
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_PIN_CHANGE,
                    null, ActivityRecord.STATUS_SUCCESS,
                    "Account PIN changed successfully");
            setSuccess(pinStatusLabel, "Your PIN has been updated successfully.");
            JOptionPane.showMessageDialog(
                    this,
                    "Your 4-digit PIN has been changed successfully.",
                    "PIN Updated",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidPINException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_PIN_CHANGE,
                    null, ActivityRecord.STATUS_FAILED,
                    e.isAccountLocked()
                            ? "PIN change failed: account locked after 3 invalid attempts"
                            : "PIN change failed: current PIN verification failed");
            handlePinFailure(e, pinStatusLabel);
        } catch (IllegalArgumentException e) {
            logActivity(currentAccount.getAccountNumber(), ActivityRecord.TYPE_PIN_CHANGE,
                    null, ActivityRecord.STATUS_FAILED,
                    "PIN change failed: " + e.getMessage());
            setError(pinStatusLabel, e.getMessage());
        }
    }

    private void handlePinFailure(InvalidPINException e, JLabel statusLabel) {
        if (e.isAccountLocked()) {
            String accNum = currentAccount.getAccountNumber();
            logActivity(accNum, ActivityRecord.TYPE_LOGOUT,
                    null, ActivityRecord.STATUS_SUCCESS,
                    "Auto-logged out for security after account lockout");
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage() + "\n\nYou have been logged out for security.",
                    "Account Locked",
                    JOptionPane.ERROR_MESSAGE);
            showLoginCard(accNum);
        } else {
            setError(statusLabel, e.getMessage());
        }
    }

    private void handleLogout() {
        if (currentAccount == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out of " + currentAccount.getAccountNumber() + "?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            String lastAcc = currentAccount.getAccountNumber();
            logActivity(lastAcc, ActivityRecord.TYPE_LOGOUT,
                    null, ActivityRecord.STATUS_SUCCESS,
                    "Customer '" + currentAccount.getCustomer().getName() + "' logged out");
            showLoginCard(lastAcc);
        }
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit the Bank ATM System?",
                "Exit Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            if (clockTimer != null) {
                clockTimer.stop();
            }
            dispose();
            System.exit(0);
        }
    }

    // -------------------------------------------------------------------------
    // Live View Refresh Helpers
    // -------------------------------------------------------------------------

    private void refreshAllAccountViews() {
        if (currentAccount == null) {
            return;
        }

        String name = currentAccount.getCustomer().getName();
        String accNum = currentAccount.getAccountNumber();
        String type = currentAccount.getAccountType();
        String balanceText = BankAccount.formatCurrency(currentAccount.getBalance());
        String availableText = BankAccount.formatCurrency(currentAccount.getAvailableFunds());

        // Sidebar & top bar
        sidebarNameLabel.setText(name);
        sidebarAccountLabel.setText(accNum);
        topBarBadgeLabel.setText(type);

        // Dashboard hero
        dashBalanceValue.setText(balanceText);
        dashHolderLabel.setText(name + "  \u2022  Customer ID: " + currentAccount.getCustomer().getCustomerId());
        dashAccountLabel.setText("Account: " + accNum);
        dashTypeLabel.setText(type + "  \u2022  Opened " + currentAccount.getCreatedDate());

        boolean locked = currentAccount.getCustomer().isLocked();
        dashStatusBadge.setText(locked ? "LOCKED" : "ACTIVE");
        dashStatusBadge.setForeground(locked ? ATMTheme.DANGER_RED : ATMTheme.SUCCESS_GREEN);
        dashStatusBadge.setBackground(locked ? ATMTheme.DANGER_BG : ATMTheme.SUCCESS_BG);

        // Dashboard metrics
        dashAvailableValue.setText(availableText);
        if (currentAccount instanceof CheckingAccount) {
            CheckingAccount chk = (CheckingAccount) currentAccount;
            dashExtraTitle.setText("Overdraft Limit");
            dashExtraValue.setText(BankAccount.formatCurrency(chk.getOverdraftLimit()));
        } else if (currentAccount instanceof SavingsAccount) {
            SavingsAccount sav = (SavingsAccount) currentAccount;
            dashExtraTitle.setText("Annual Interest Rate");
            dashExtraValue.setText(String.format("%.2f%% p.a.", sav.getAnnualInterestRate()));
        }

        List<Transaction> txns = currentAccount.getTransactionHistory();
        dashTxnCountValue.setText(String.valueOf(txns.size()));

        // Dashboard recent 5 transactions (newest first)
        dashRecentModel.setRowCount(0);
        int start = Math.max(0, txns.size() - 5);
        for (int i = txns.size() - 1; i >= start; i--) {
            dashRecentModel.addRow(toTableRow(txns.get(i)));
        }

        // Deposit / Withdraw / Transfer labels
        depositBalanceLabel.setText("Current Balance: " + balanceText);
        withdrawBalanceLabel.setText("Current Balance: " + balanceText);
        withdrawAvailableLabel.setText("Available to Withdraw: " + availableText);
        transferSourceLabel.setText("From Account: " + accNum + " (" + balanceText + ")");
        transferAvailableLabel.setText("Available Funds: " + availableText);

        refreshHistoryTable();
        refreshActivityDateOptions();
        refreshActivityTable();
    }

    private void logActivity(String accountNumber, String activityType,
            Double amount, String status, String description) {
        activityHistory.log(accountNumber, activityType, amount, status, description);
    }

    private void refreshActivityDateOptions() {
        if (activityDateCombo == null) {
            return;
        }
        Object currentSelection = activityDateCombo.getSelectedItem();
        String prev = (currentSelection == null) ? "ALL" : currentSelection.toString().trim();
        if (prev.isEmpty()) {
            prev = "ALL";
        }

        updatingActivityDates = true;
        try {
            activityDateCombo.removeAllItems();
            activityDateCombo.addItem("ALL");
            List<String> dates = activityHistory.getAvailableDates();
            for (String d : dates) {
                activityDateCombo.addItem(d);
            }
            activityDateCombo.setSelectedItem(prev);
        } finally {
            updatingActivityDates = false;
        }
    }

    private void refreshActivityTable() {
        if (activityModel == null) {
            return;
        }
        String typeFilter = (activityTypeCombo == null || activityTypeCombo.getSelectedItem() == null)
                ? "ALL"
                : activityTypeCombo.getSelectedItem().toString();
        String dateFilter = (activityDateCombo == null || activityDateCombo.getSelectedItem() == null)
                ? "ALL"
                : activityDateCombo.getSelectedItem().toString();
        String accountQuery = (activitySearchField == null)
                ? ""
                : activitySearchField.getText();

        List<ActivityRecord> filtered = activityHistory.filter(typeFilter, dateFilter, accountQuery);
        activityModel.setRowCount(0);

        int successCount = 0;
        int failedCount = 0;
        for (ActivityRecord r : filtered) {
            if (ActivityRecord.STATUS_SUCCESS.equals(r.getStatus())) {
                successCount++;
            } else {
                failedCount++;
            }
            activityModel.addRow(new Object[] {
                    r.getRecordId(),
                    r.getFormattedTimestamp(),
                    r.getAccountNumber(),
                    r.getActivityType(),
                    r.getFormattedAmount(),
                    r.getStatus(),
                    r.getDescription()
            });
        }

        String storageNote = (activityHistory.getLastStorageError() == null)
                ? "Saved to: " + activityHistory.getStoragePath().toString()
                : "Storage Warning: " + activityHistory.getLastStorageError();
        activitySummaryLabel.setText(String.format(
                "Showing %d of %d records  |  Success: %d  |  Failed: %d  |  %s",
                filtered.size(),
                activityHistory.getTotalCount(),
                successCount,
                failedCount,
                storageNote));
    }

    private void refreshTransferRecipientSuggestions() {
        transferPickCombo.removeAllItems();
        if (currentAccount == null) {
            return;
        }
        Collection<BankAccount> all = bank.getAllAccounts();
        List<String> items = new ArrayList<String>();
        for (BankAccount acc : all) {
            if (!acc.getAccountNumber().equals(currentAccount.getAccountNumber())) {
                items.add(acc.getAccountNumber() + " - " + acc.getCustomer().getName()
                        + " (" + acc.getAccountType() + ")");
            }
        }
        if (items.isEmpty()) {
            transferPickCombo.addItem("No other accounts registered yet");
            transferPickCombo.setEnabled(false);
        } else {
            transferPickCombo.addItem("-- Select an account --");
            for (String item : items) {
                transferPickCombo.addItem(item);
            }
            transferPickCombo.setEnabled(true);
        }
    }

    private void refreshHistoryTable() {
        if (currentAccount == null || historyModel == null) {
            return;
        }

        String filter = (historyFilterCombo == null || historyFilterCombo.getSelectedItem() == null)
                ? "ALL"
                : historyFilterCombo.getSelectedItem().toString();

        List<Transaction> txns = currentAccount.getTransactionHistory();
        historyModel.setRowCount(0);

        int shown = 0;
        double deposits = 0.0;
        double withdrawals = 0.0;
        double interest = 0.0;
        double transferIn = 0.0;
        double transferOut = 0.0;

        for (int i = txns.size() - 1; i >= 0; i--) {
            Transaction t = txns.get(i);
            if ("DEPOSIT".equals(t.getType())) {
                deposits += t.getAmount();
            } else if ("WITHDRAWAL".equals(t.getType())) {
                withdrawals += t.getAmount();
            } else if ("INTEREST".equals(t.getType())) {
                interest += t.getAmount();
            } else if ("TRANSFER IN".equals(t.getType())) {
                transferIn += t.getAmount();
            } else if ("TRANSFER OUT".equals(t.getType())) {
                transferOut += t.getAmount();
            }

            if ("ALL".equals(filter) || filter.equals(t.getType())) {
                historyModel.addRow(toTableRow(t));
                shown++;
            }
        }

        historySummaryLabel.setText(String.format(
                "Showing %d of %d  |  Deposits: %s  |  Withdrawals: %s  |  Transfers In: %s  |  Transfers Out: %s  |  Interest: %s",
                shown, txns.size(),
                BankAccount.formatCurrency(deposits),
                BankAccount.formatCurrency(withdrawals),
                BankAccount.formatCurrency(transferIn),
                BankAccount.formatCurrency(transferOut),
                BankAccount.formatCurrency(interest)));
    }

    private void updateInterestView() {
        if (currentAccount instanceof SavingsAccount) {
            SavingsAccount sav = (SavingsAccount) currentAccount;
            interestBalanceLabel.setText("Current Balance: " + BankAccount.formatCurrency(sav.getBalance()));
            interestRateLabel.setText(String.format("Annual Interest Rate: %.2f%% per annum",
                    sav.getAnnualInterestRate()));
            double annual = sav.calculateAnnualInterest();
            interestPreviewLabel.setText("Projected Interest (12 months): "
                    + BankAccount.formatCurrency(annual));
            interestNewBalanceLabel.setText("Projected Balance After Interest: "
                    + BankAccount.formatCurrency(sav.getBalance() + annual));
            interestCardLayout.show(interestContentWrapper, "SAVINGS");
        } else {
            interestCardLayout.show(interestContentWrapper, "CHECKING");
        }
    }

    private void updateRegisterExtraField() {
        boolean isChecking = (regTypeCombo.getSelectedIndex() == 0);
        if (isChecking) {
            regExtraLabel.setText("Overdraft Limit ($)");
            regExtraField.setText(String.format("%.2f", CheckingAccount.DEFAULT_OVERDRAFT_LIMIT));
        } else {
            regExtraLabel.setText("Annual Interest Rate (%)");
            regExtraField.setText(String.format("%.2f", SavingsAccount.DEFAULT_ANNUAL_INTEREST_RATE));
        }
    }

    // -------------------------------------------------------------------------
    // Small UI Utilities
    // -------------------------------------------------------------------------

    @Override
    public void dispose() {
        if (clockTimer != null) {
            clockTimer.stop();
        }
        super.dispose();
    }

    private void startClock() {
        updateClockLabel();
        clockTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateClockLabel();
            }
        });
        clockTimer.start();
    }

    private void updateClockLabel() {
        clockLabel.setText(LocalDateTime.now().format(CLOCK_FORMATTER));
    }

    private static Object[] toTableRow(Transaction t) {
        return new Object[] {
                t.getTransactionId(),
                t.getFormattedTimestamp(),
                t.getType(),
                BankAccount.formatCurrency(t.getAmount()),
                BankAccount.formatCurrency(t.getBalanceAfter()),
                t.getDescription()
        };
    }

    private static DefaultTableModel createReadOnlyTableModel() {
        return createReadOnlyTableModel(HISTORY_COLUMNS);
    }

    private static DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static void configureHistoryColumnWidths(JTable table) {
        int[] minWidths = { 78, 142, 122, 92, 108, 180 };
        int[] prefWidths = { 82, 148, 126, 96, 112, 260 };
        for (int i = 0; i < prefWidths.length; i++) {
            table.getColumnModel().getColumn(i).setMinWidth(minWidths[i]);
            table.getColumnModel().getColumn(i).setPreferredWidth(prefWidths[i]);
        }
    }

    private static void configureActivityColumnWidths(JTable table) {
        int[] minWidths = { 86, 138, 86, 108, 82, 74, 180 };
        int[] prefWidths = { 90, 144, 92, 114, 88, 80, 260 };
        for (int i = 0; i < prefWidths.length; i++) {
            table.getColumnModel().getColumn(i).setMinWidth(minWidths[i]);
            table.getColumnModel().getColumn(i).setPreferredWidth(prefWidths[i]);
        }
    }

    private JPanel createCenteredFormWrapper() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(ATMTheme.BG_LIGHT);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return wrapper;
    }

    private ATMTheme.RoundedPanel createFormCard(final int width) {
        ATMTheme.RoundedPanel card = new ATMTheme.RoundedPanel(
                16, ATMTheme.SURFACE_WHITE, ATMTheme.BORDER_SUBTLE) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                return new Dimension(width, d.height);
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 34, 28, 34));
        card.setMaximumSize(new Dimension(width, Integer.MAX_VALUE));
        return card;
    }

    private JPanel createAmountChips(final JTextField targetField) {
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        int[] presets = { 50, 100, 250, 500 };
        for (final int preset : presets) {
            ATMTheme.StyledButton chip = ATMTheme.createChipButton("+$" + preset);
            chip.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    targetField.setText(String.valueOf(preset));
                }
            });
            chips.add(chip);
        }
        return chips;
    }

    private JTextField createCompactTextField() {
        JTextField field = ATMTheme.createTextField();
        field.setPreferredSize(new Dimension(180, 36));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JPasswordField createCompactPasswordField() {
        JPasswordField field = ATMTheme.createPasswordField();
        field.setPreferredSize(new Dimension(180, 36));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JPanel wrapLabeledField(String labelText, JTextField field) {
        return wrapLabeledField(leftAlignedLabel(labelText), field);
    }

    private JPanel wrapLabeledField(JLabel label, JTextField field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(label);
        p.add(Box.createVerticalStrut(4));
        p.add(field);
        return p;
    }

    private JLabel leftAlignedLabel(String text) {
        JLabel label = ATMTheme.createFieldLabel(text);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel createCardHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ATMTheme.FONT_TITLE);
        label.setForeground(ATMTheme.NAVY_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel createCardSubtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ATMTheme.FONT_SMALL);
        label.setForeground(ATMTheme.TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel createStatusLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(ATMTheme.FONT_SMALL_BOLD);
        label.setOpaque(false);
        label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        return label;
    }

    private void clearStatus(JLabel label) {
        label.setText(" ");
        label.setOpaque(false);
        label.setForeground(ATMTheme.TEXT_SECONDARY);
    }

    private void setError(JLabel label, String message) {
        label.setText("<html>" + escapeHtml(message) + "</html>");
        label.setForeground(ATMTheme.DANGER_RED);
        label.setBackground(ATMTheme.DANGER_BG);
        label.setOpaque(true);
    }

    private void setSuccess(JLabel label, String message) {
        label.setText("<html>" + escapeHtml(message) + "</html>");
        label.setForeground(ATMTheme.SUCCESS_GREEN);
        label.setBackground(ATMTheme.SUCCESS_BG);
        label.setOpaque(true);
    }

    private void setInfo(JLabel label, String message) {
        label.setText("<html>" + escapeHtml(message) + "</html>");
        label.setForeground(ATMTheme.NAVY_MID);
        label.setBackground(ATMTheme.INFO_BG);
        label.setOpaque(true);
    }

    private static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String readAndClearPassword(JPasswordField field) {
        char[] chars = field.getPassword();
        String value = new String(chars).trim();
        Arrays.fill(chars, '\0');
        field.setText("");
        return value;
    }

    private static double parseFiniteDouble(String raw, String fieldName) {
        String trimmed = (raw == null) ? "" : raw.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        try {
            double value = Double.parseDouble(trimmed);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new IllegalArgumentException(fieldName + " must be a valid finite number.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid numeric value.");
        }
    }
}
