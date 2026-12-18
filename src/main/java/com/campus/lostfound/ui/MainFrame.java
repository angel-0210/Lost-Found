package com.campus.lostfound.ui;

import com.campus.lostfound.model.User;
import com.campus.lostfound.service.AuthService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Main application window hosting top header, navigation sidebar,
 * and content cards for all modules.
 */
public class MainFrame extends JFrame {

    private final User currentUser;

    private JPanel contentContainer;
    private CardLayout cardLayout;

    // View panels
    private DashboardPanel dashboardPanel;
    private ReportItemPanel reportLostPanel;
    private ReportItemPanel reportFoundPanel;
    private BrowseItemsPanel browsePanel;
    private MyReportsPanel myReportsPanel;
    private MyClaimsPanel myClaimsPanel;
    private ProfilePanel profilePanel;
    private AdminPanel adminPanel;

    // Navigation buttons mapping
    private final Map<String, JButton> navButtons = new HashMap<>();
    private String currentActiveKey = "DASHBOARD";

    private JLabel userDisplayLabel;
    private JLabel roleBadgeLabel;

    public MainFrame(User user) {
        this.currentUser = user;

        setTitle("Campus Lost & Found Management System - University Academic Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 680));
        setLocationRelativeTo(null);

        initUI();
        showPanel("DASHBOARD");
    }

    private void initUI() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UITheme.BACKGROUND);

        // 1. Top Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.PRIMARY);
        headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);

        JLabel brandTitle = new JLabel("CAMPUS LOST & FOUND");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brandTitle.setForeground(Color.WHITE);

        JLabel brandDivider = new JLabel("|");
        brandDivider.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        brandDivider.setForeground(new Color(147, 197, 253));

        JLabel brandSub = new JLabel("University Property Recovery Network");
        brandSub.setFont(UITheme.FONT_BODY);
        brandSub.setForeground(new Color(226, 232, 240));

        brandPanel.add(brandTitle);
        brandPanel.add(brandDivider);
        brandPanel.add(brandSub);
        headerPanel.add(brandPanel, BorderLayout.WEST);

        // Header User Information
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userInfoPanel.setOpaque(false);

        userDisplayLabel = new JLabel(currentUser.getFullName() + " (" + currentUser.getStudentId() + ")");
        userDisplayLabel.setFont(UITheme.FONT_BODY_BOLD);
        userDisplayLabel.setForeground(Color.WHITE);

        roleBadgeLabel = new JLabel(" " + currentUser.getRole() + " ");
        roleBadgeLabel.setFont(UITheme.FONT_SMALL);
        roleBadgeLabel.setOpaque(true);
        if (currentUser.isAdmin()) {
            roleBadgeLabel.setBackground(UITheme.WARNING_BG);
            roleBadgeLabel.setForeground(UITheme.WARNING);
        } else {
            roleBadgeLabel.setBackground(UITheme.INFO_BG);
            roleBadgeLabel.setForeground(UITheme.PRIMARY);
        }
        roleBadgeLabel.setBorder(new EmptyBorder(3, 6, 3, 6));

        userInfoPanel.add(userDisplayLabel);
        userInfoPanel.add(roleBadgeLabel);
        headerPanel.add(userInfoPanel, BorderLayout.EAST);

        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. Navigation Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(241, 245, 249));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(16, 12, 16, 12)
        ));

        JLabel navHeading = new JLabel("MAIN MENU");
        navHeading.setFont(new Font("Segoe UI", Font.BOLD, 11));
        navHeading.setForeground(UITheme.TEXT_MUTED);
        navHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(navHeading);
        sidebar.add(Box.createVerticalStrut(10));

        // Sidebar Navigation Buttons
        addNavButton(sidebar, "Dashboard", "DASHBOARD");
        addNavButton(sidebar, "Report Lost Item", "REPORT_LOST");
        addNavButton(sidebar, "Report Found Item", "REPORT_FOUND");
        addNavButton(sidebar, "Browse Items", "BROWSE");
        addNavButton(sidebar, "My Reports", "MY_REPORTS");
        addNavButton(sidebar, "My Claims", "MY_CLAIMS");
        addNavButton(sidebar, "My Profile", "PROFILE");

        // Administrator section (rendered only for ADMIN users)
        if (currentUser.isAdmin()) {
            sidebar.add(Box.createVerticalStrut(16));
            JLabel adminHeading = new JLabel("ADMINISTRATION");
            adminHeading.setFont(new Font("Segoe UI", Font.BOLD, 11));
            adminHeading.setForeground(UITheme.WARNING);
            adminHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(adminHeading);
            sidebar.add(Box.createVerticalStrut(10));

            addNavButton(sidebar, "Admin Control Panel", "ADMIN");
        }

        sidebar.add(Box.createVerticalGlue());

        // Logout Button
        JButton logoutBtn = UITheme.createSecondaryButton("Sign Out");
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logoutBtn.setPreferredSize(new Dimension(196, 38));
        logoutBtn.setMinimumSize(new Dimension(196, 38));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> handleLogout());
        sidebar.add(logoutBtn);

        rootPanel.add(sidebar, BorderLayout.WEST);

        // 3. Central Content Cards
        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setBackground(UITheme.BACKGROUND);

        dashboardPanel = new DashboardPanel(this, currentUser);
        reportLostPanel = new ReportItemPanel(this, currentUser, "LOST");
        reportFoundPanel = new ReportItemPanel(this, currentUser, "FOUND");
        browsePanel = new BrowseItemsPanel(this, currentUser);
        myReportsPanel = new MyReportsPanel(this, currentUser);
        myClaimsPanel = new MyClaimsPanel(this, currentUser);
        profilePanel = new ProfilePanel(this, currentUser);

        contentContainer.add(dashboardPanel, "DASHBOARD");
        contentContainer.add(reportLostPanel, "REPORT_LOST");
        contentContainer.add(reportFoundPanel, "REPORT_FOUND");
        contentContainer.add(browsePanel, "BROWSE");
        contentContainer.add(myReportsPanel, "MY_REPORTS");
        contentContainer.add(myClaimsPanel, "MY_CLAIMS");
        contentContainer.add(profilePanel, "PROFILE");

        if (currentUser.isAdmin()) {
            adminPanel = new AdminPanel(this, currentUser);
            contentContainer.add(adminPanel, "ADMIN");
        }

        rootPanel.add(contentContainer, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    private void addNavButton(JPanel sidebar, String label, String panelKey) {
        JButton btn = new JButton(label);
        btn.setUI(new UITheme.StyledButtonUI());
        btn.setFont(UITheme.FONT_BODY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setPreferredSize(new Dimension(196, 36));
        btn.setMinimumSize(new Dimension(196, 36));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(Color.WHITE);
        btn.setForeground(UITheme.TEXT_PRIMARY);
        btn.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!panelKey.equals(currentActiveKey)) {
                    btn.setBackground(new Color(241, 245, 249));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!panelKey.equals(currentActiveKey)) {
                    btn.setBackground(Color.WHITE);
                }
            }
        });

        btn.addActionListener(e -> showPanel(panelKey));

        navButtons.put(panelKey, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    /**
     * Switches the active content panel and refreshes state.
     */
    public void showPanel(String panelKey) {
        // Enforce role security: Students cannot access ADMIN panel
        if ("ADMIN".equals(panelKey) && !currentUser.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Access Denied: Administrator role required.", "Unauthorized", JOptionPane.ERROR_MESSAGE);
            return;
        }

        this.currentActiveKey = panelKey;
        cardLayout.show(contentContainer, panelKey);

        // Highlight active sidebar button
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(panelKey)) {
                btn.setBackground(UITheme.PRIMARY);
                btn.setForeground(Color.WHITE);
                btn.setFont(UITheme.FONT_BODY_BOLD);
                btn.setBorder(new CompoundBorder(
                        new LineBorder(UITheme.PRIMARY_DARK, 1),
                        new EmptyBorder(8, 12, 8, 12)
                ));
            } else {
                btn.setBackground(Color.WHITE);
                btn.setForeground(UITheme.TEXT_PRIMARY);
                btn.setFont(UITheme.FONT_BODY);
                btn.setBorder(new CompoundBorder(
                        new LineBorder(UITheme.BORDER_COLOR, 1),
                        new EmptyBorder(8, 12, 8, 12)
                ));
            }
        }

        // Refresh panel specific data upon opening
        switch (panelKey) {
            case "DASHBOARD" -> dashboardPanel.refreshDashboard();
            case "REPORT_LOST" -> {
                reportLostPanel.setMode("LOST");
                reportLostPanel.loadCategories();
            }
            case "REPORT_FOUND" -> {
                reportFoundPanel.setMode("FOUND");
                reportFoundPanel.loadCategories();
            }
            case "BROWSE" -> {
                browsePanel.loadCategories();
                browsePanel.refreshItems();
            }
            case "MY_REPORTS" -> myReportsPanel.refreshReports();
            case "MY_CLAIMS" -> myClaimsPanel.refreshClaims();
            case "ADMIN" -> {
                if (adminPanel != null) {
                    adminPanel.refreshAllAdminData();
                }
            }
        }
    }

    /**
     * Refreshes all child panels after an update or submission.
     */
    public void refreshAllViews() {
        dashboardPanel.refreshDashboard();
        browsePanel.refreshItems();
        myReportsPanel.refreshReports();
        myClaimsPanel.refreshClaims();
        if (adminPanel != null) {
            adminPanel.refreshAllAdminData();
        }
    }

    public void updateHeaderUser() {
        userDisplayLabel.setText(currentUser.getFullName() + " (" + currentUser.getStudentId() + ")");
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out of your session?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            AuthService.getInstance().logout();
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }
}

