package com.kasirapotek.ui;

import com.kasirapotek.service.AuthService;
import com.kasirapotek.ui.panel.*;
import com.kasirapotek.ui.theme.AppTheme;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private List<JPanel> menuItems = new ArrayList<>();
    private String currentPanel = "dashboard";

    private DashboardPanel dashboardPanel;
    private MedicinePanel medicinePanel;
    private TransactionPanel transactionPanel;
    private HistoryPanel historyPanel;
    private ReportPanel reportPanel;
    private UserPanel userPanel;
    private ExpiryAlertPanel expiryAlertPanel;
    private PurchasePanel purchasePanel;

    public MainFrame() {
        setTitle("Kasir Apotek");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100, 700));
        setLayout(new BorderLayout());

        initComponents();
    }

    private void initComponents() {
        // Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // Content area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppTheme.BG_MAIN);

        dashboardPanel    = new DashboardPanel();
        medicinePanel     = new MedicinePanel();
        transactionPanel  = new TransactionPanel();
        historyPanel      = new HistoryPanel();
        reportPanel       = new ReportPanel();
        userPanel         = new UserPanel();
        expiryAlertPanel  = new ExpiryAlertPanel();
        purchasePanel     = new PurchasePanel();

        contentPanel.add(dashboardPanel,   "dashboard");
        contentPanel.add(medicinePanel,    "medicine");
        contentPanel.add(transactionPanel, "transaction");
        contentPanel.add(historyPanel,     "history");
        contentPanel.add(reportPanel,      "report");
        contentPanel.add(userPanel,        "user");
        contentPanel.add(expiryAlertPanel, "expiry");
        contentPanel.add(purchasePanel,    "purchase");

        add(contentPanel, BorderLayout.CENTER);

        showPanel("dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(AppTheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setLayout(new BorderLayout());

        // ── Top section ──────────────────────────────────────────────────────
        JPanel topSection = new JPanel();
        topSection.setBackground(AppTheme.BG_SIDEBAR);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBorder(BorderFactory.createEmptyBorder(20, 16, 12, 16));

        // App brand row
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brandRow.setBackground(AppTheme.BG_SIDEBAR);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel appTitle = new JLabel(" Kasir Apotek");
        appTitle.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/logo.svg", 24, 24));
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        appTitle.setForeground(Color.WHITE);
        brandRow.add(appTitle);

        // User info
        String userName = AuthService.getInstance().getCurrentUser().getFullName();
        String userRole = AuthService.getInstance().getCurrentUser().getRole();
        String branchCode = AuthService.getInstance().getCurrentUser().getBranchCode();

        JLabel userInfo = new JLabel(userName);
        userInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userInfo.setForeground(AppTheme.TEXT_SIDEBAR);
        userInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Role + branch badge
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        badgeRow.setBackground(AppTheme.BG_SIDEBAR);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel roleLabel = makeBadge(userRole.toUpperCase(), AppTheme.PRIMARY);
        badgeRow.add(roleLabel);
        if (!"ALL".equals(branchCode)) {
            badgeRow.add(makeBadge(branchCode, new Color(6, 182, 212)));
        }

        topSection.add(brandRow);
        topSection.add(Box.createVerticalStrut(14));
        topSection.add(userInfo);
        topSection.add(Box.createVerticalStrut(4));
        topSection.add(badgeRow);

        // ── Separator ────────────────────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(51, 65, 85));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // ── Menu section ─────────────────────────────────────────────────────
        JPanel menuSection = new JPanel();
        menuSection.setBackground(AppTheme.BG_SIDEBAR);
        menuSection.setLayout(new BoxLayout(menuSection, BoxLayout.Y_AXIS));
        menuSection.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));

        menuSection.add(createMenuItemWithIcon("Dashboard",  "dashboard",  "icons/dashboard.svg"));
        menuSection.add(Box.createVerticalStrut(2));
        menuSection.add(createMenuItemWithIcon("Data Obat",  "medicine",   "icons/medicine.svg"));
        menuSection.add(Box.createVerticalStrut(2));
        menuSection.add(createMenuItemWithIcon("Transaksi",  "transaction","icons/cart.svg"));
        menuSection.add(Box.createVerticalStrut(2));
        menuSection.add(createMenuItemWithIcon("Riwayat",    "history",    "icons/history.svg"));
        menuSection.add(Box.createVerticalStrut(2));
        menuSection.add(createMenuItemWithIcon("Laporan",    "report",     "icons/report.svg"));
        menuSection.add(Box.createVerticalStrut(2));
        menuSection.add(createMenuItemWithIcon("Kadaluarsa", "expiry",     "icons/expiry.svg"));
        menuSection.add(Box.createVerticalStrut(2));
        menuSection.add(createMenuItemWithIcon("Pembelian",  "purchase",   "icons/purchase.svg"));
        if (AuthService.getInstance().isAdmin()) {
            menuSection.add(Box.createVerticalStrut(2));
            menuSection.add(createMenuItemWithIcon("Kelola User", "user", "icons/users.svg"));
        }
        menuSection.add(Box.createVerticalGlue());

        // ── Assemble upper panel ──────────────────────────────────────────────
        JPanel upperPanel = new JPanel();
        upperPanel.setBackground(AppTheme.BG_SIDEBAR);
        upperPanel.setLayout(new BoxLayout(upperPanel, BoxLayout.Y_AXIS));
        upperPanel.add(topSection);
        upperPanel.add(sep);
        upperPanel.add(menuSection);

        sidebar.add(upperPanel, BorderLayout.CENTER);

        // ── Logout button at bottom ───────────────────────────────────────────
        JPanel bottomSection = new JPanel(new BorderLayout());
        bottomSection.setBackground(AppTheme.BG_SIDEBAR);
        bottomSection.setBorder(BorderFactory.createEmptyBorder(8, 12, 16, 12));

        JButton logoutBtn = new JButton("Keluar");
        logoutBtn.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon("icons/logout.svg", 18, 18));
        logoutBtn.setFont(AppTheme.FONT_SIDEBAR);
        logoutBtn.setForeground(AppTheme.TEXT_SIDEBAR);
        logoutBtn.setBackground(new Color(51, 65, 85));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setPreferredSize(new Dimension(0, 38));
        logoutBtn.addActionListener(e -> performLogout());
        bottomSection.add(logoutBtn, BorderLayout.CENTER);

        sidebar.add(bottomSection, BorderLayout.SOUTH);

        return sidebar;
    }

    /** Small pill badge label */
    private JLabel makeBadge(String text, Color color) {
        JLabel badge = new JLabel(text);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(color);
        badge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        return badge;
    }

    private JPanel createMenuItemWithIcon(String text, String panelName, String iconPath) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(AppTheme.BG_SIDEBAR);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.setPreferredSize(new Dimension(200, 40));
        item.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        item.putClientProperty("panelName", panelName);

        JLabel label = new JLabel(text);
        label.setIcon(new com.formdev.flatlaf.extras.FlatSVGIcon(iconPath, 18, 18));
        label.setIconTextGap(12);
        label.setFont(AppTheme.FONT_SIDEBAR);
        label.setForeground(AppTheme.TEXT_SIDEBAR);
        item.add(label, BorderLayout.CENTER);

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showPanel(panelName);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!panelName.equals(currentPanel)) {
                    item.setBackground(new Color(51, 65, 85));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!panelName.equals(currentPanel)) {
                    item.setBackground(AppTheme.BG_SIDEBAR);
                }
            }
        });

        menuItems.add(item);
        return item;
    }

    public void showPanel(String name) {
        currentPanel = name;
        cardLayout.show(contentPanel, name);
        updateMenuHighlight();
        refreshCurrentPanel();
    }

    private void updateMenuHighlight() {
        for (JPanel item : menuItems) {
            String panelName = (String) item.getClientProperty("panelName");
            boolean active = panelName.equals(currentPanel);
            item.setBackground(active ? AppTheme.PRIMARY : AppTheme.BG_SIDEBAR);
            // Update icon and text label colors
            for (Component comp : item.getComponents()) {
                if (comp instanceof JLabel lbl) {
                    lbl.setForeground(active ? Color.WHITE : AppTheme.TEXT_SIDEBAR);
                }
            }
        }
    }

    private void refreshCurrentPanel() {
        switch (currentPanel) {
            case "dashboard"  -> dashboardPanel.refreshData();
            case "medicine"   -> medicinePanel.refreshData();
            case "transaction"-> transactionPanel.refreshData();
            case "history"    -> historyPanel.refreshData();
            case "report"     -> reportPanel.refreshData();
            case "user"       -> userPanel.refreshData();
            case "expiry"     -> expiryAlertPanel.refreshData();
            case "purchase"   -> purchasePanel.refreshData();
        }
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin keluar?",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            AuthService.getInstance().logout();
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }
}
