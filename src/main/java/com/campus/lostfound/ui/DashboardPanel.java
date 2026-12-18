package com.campus.lostfound.ui;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.UserDAO;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Overview dashboard displaying high-level campus statistics, quick action shortcuts,
 * and recent lost and found activity.
 */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final User currentUser;
    private final ItemDAO itemDAO;
    private final UserDAO userDAO;
    private final ClaimDAO claimDAO;

    // Stat metric value labels
    private JLabel totalItemsVal;
    private JLabel lostItemsVal;
    private JLabel foundItemsVal;
    private JLabel claimedItemsVal;
    private JLabel pendingClaimsVal;
    private JLabel totalStudentsVal;

    private JTable recentTable;
    private DefaultTableModel tableModel;

    public DashboardPanel(MainFrame mainFrame, User currentUser) {
        this.mainFrame = mainFrame;
        this.currentUser = currentUser;
        this.itemDAO = new ItemDAO();
        this.userDAO = new UserDAO();
        this.claimDAO = new ClaimDAO();

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // 1. Top Welcome Banner
        JPanel welcomePanel = UITheme.createCardPanel();
        welcomePanel.setLayout(new BorderLayout());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);

        JLabel welcomeTitle = new JLabel("Welcome back, " + currentUser.getFullName() + "!");
        welcomeTitle.setFont(UITheme.FONT_TITLE);
        welcomeTitle.setForeground(UITheme.PRIMARY_DARK);

        JLabel welcomeSubtitle = new JLabel(
                (currentUser.isAdmin() ? "Administrator Control & Overview Dashboard" : "Student Dashboard") +
                "  •  Student ID: " + currentUser.getStudentId() +
                "  •  Email: " + currentUser.getEmail()
        );
        welcomeSubtitle.setFont(UITheme.FONT_BODY);
        welcomeSubtitle.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(welcomeTitle);
        titleBox.add(welcomeSubtitle);
        welcomePanel.add(titleBox, BorderLayout.WEST);

        // Role Badge on Right
        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        badgePanel.setOpaque(false);
        JLabel roleBadge = new JLabel(currentUser.isAdmin() ? " ADMINISTRATOR " : " VERIFIED STUDENT ");
        roleBadge.setFont(UITheme.FONT_BODY_BOLD);
        roleBadge.setOpaque(true);
        if (currentUser.isAdmin()) {
            roleBadge.setBackground(UITheme.WARNING_BG);
            roleBadge.setForeground(UITheme.WARNING);
            roleBadge.setBorder(new CompoundBorder(new LineBorder(UITheme.WARNING, 1), new EmptyBorder(6, 12, 6, 12)));
        } else {
            roleBadge.setBackground(UITheme.INFO_BG);
            roleBadge.setForeground(UITheme.PRIMARY);
            roleBadge.setBorder(new CompoundBorder(new LineBorder(UITheme.PRIMARY_LIGHT, 1), new EmptyBorder(6, 12, 6, 12)));
        }
        badgePanel.add(roleBadge);
        welcomePanel.add(badgePanel, BorderLayout.EAST);

        // 2. Metrics Statistics Cards Grid
        JPanel statsGrid = new JPanel(new GridLayout(1, currentUser.isAdmin() ? 6 : 4, 12, 0));
        statsGrid.setOpaque(false);

        totalItemsVal = new JLabel("0", SwingConstants.CENTER);
        lostItemsVal = new JLabel("0", SwingConstants.CENTER);
        foundItemsVal = new JLabel("0", SwingConstants.CENTER);
        claimedItemsVal = new JLabel("0", SwingConstants.CENTER);

        statsGrid.add(createMetricCard("Total Items", totalItemsVal, UITheme.PRIMARY));
        statsGrid.add(createMetricCard("Lost Items", lostItemsVal, UITheme.DANGER));
        statsGrid.add(createMetricCard("Found Items", foundItemsVal, UITheme.PRIMARY_LIGHT));
        statsGrid.add(createMetricCard("Claimed Items", claimedItemsVal, UITheme.SUCCESS));

        if (currentUser.isAdmin()) {
            pendingClaimsVal = new JLabel("0", SwingConstants.CENTER);
            totalStudentsVal = new JLabel("0", SwingConstants.CENTER);
            statsGrid.add(createMetricCard("Pending Claims", pendingClaimsVal, UITheme.WARNING));
            statsGrid.add(createMetricCard("Total Students", totalStudentsVal, UITheme.PRIMARY_DARK));
        }

        // 3. Quick Action Bar
        JPanel quickActionsCard = UITheme.createCardPanel();
        quickActionsCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));

        JLabel actionsLabel = new JLabel("Quick Actions: ");
        actionsLabel.setFont(UITheme.FONT_HEADER);
        actionsLabel.setForeground(UITheme.TEXT_PRIMARY);
        quickActionsCard.add(actionsLabel);

        JButton reportLostBtn = UITheme.createDangerButton("+ Report Lost Belonging");
        reportLostBtn.addActionListener(e -> mainFrame.showPanel("REPORT_LOST"));
        quickActionsCard.add(reportLostBtn);

        JButton reportFoundBtn = UITheme.createPrimaryButton("+ Report Found Belonging");
        reportFoundBtn.addActionListener(e -> mainFrame.showPanel("REPORT_FOUND"));
        quickActionsCard.add(reportFoundBtn);

        JButton browseBtn = UITheme.createSecondaryButton("Browse All Records");
        browseBtn.addActionListener(e -> mainFrame.showPanel("BROWSE"));
        quickActionsCard.add(browseBtn);

        if (currentUser.isAdmin()) {
            JButton adminBtn = UITheme.createSuccessButton("Verify Pending Claims");
            adminBtn.addActionListener(e -> mainFrame.showPanel("ADMIN"));
            quickActionsCard.add(adminBtn);
        }

        // Combine Top Sections
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);
        topContainer.add(welcomePanel);
        topContainer.add(Box.createVerticalStrut(12));
        topContainer.add(statsGrid);
        topContainer.add(Box.createVerticalStrut(12));
        topContainer.add(quickActionsCard);

        add(topContainer, BorderLayout.NORTH);

        // 4. Center: Recent Activity Table
        JPanel recentCard = UITheme.createCardPanel();
        recentCard.setLayout(new BorderLayout(0, 8));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);

        JLabel recentTitle = new JLabel("Recently Reported Items");
        recentTitle.setFont(UITheme.FONT_HEADER);
        recentTitle.setForeground(UITheme.PRIMARY_DARK);
        recentHeader.add(recentTitle, BorderLayout.WEST);

        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refreshDashboard());
        recentHeader.add(refreshBtn, BorderLayout.EAST);

        recentCard.add(recentHeader, BorderLayout.NORTH);

        String[] cols = {"ID", "Item Name", "Category", "Location", "Date", "Status", "Reported By"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        recentTable = UITheme.createStyledTable(tableModel, "No recent lost or found belongings reported.");

        recentTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(160);
        recentTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        recentTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        recentTable.getColumnModel().getColumn(6).setPreferredWidth(140);

        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1));
        recentCard.add(scrollPane, BorderLayout.CENTER);

        add(recentCard, BorderLayout.CENTER);

        // Initial Load
        refreshDashboard();
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_METRIC);
        valueLabel.setForeground(accentColor);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    /**
     * Refreshes stats and table with latest MySQL database records.
     */
    public void refreshDashboard() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private Map<String, Integer> stats;
            private List<Item> recentItems;
            private int pendingClaims = 0;
            private int totalStudents = 0;

            @Override
            protected Void doInBackground() throws Exception {
                stats = itemDAO.getStatistics();
                recentItems = itemDAO.getRecentItems(8);
                if (currentUser.isAdmin()) {
                    pendingClaims = claimDAO.getPendingClaimsCount();
                    totalStudents = userDAO.getTotalStudentsCount();
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    totalItemsVal.setText(String.valueOf(stats.getOrDefault("TOTAL", 0)));
                    lostItemsVal.setText(String.valueOf(stats.getOrDefault("LOST", 0)));
                    foundItemsVal.setText(String.valueOf(stats.getOrDefault("FOUND", 0)));
                    claimedItemsVal.setText(String.valueOf(stats.getOrDefault("CLAIMED", 0)));

                    if (currentUser.isAdmin()) {
                        pendingClaimsVal.setText(String.valueOf(pendingClaims));
                        totalStudentsVal.setText(String.valueOf(totalStudents));
                    }

                    tableModel.setRowCount(0);
                    for (Item item : recentItems) {
                        tableModel.addRow(new Object[]{
                                item.getItemId(),
                                item.getItemName(),
                                item.getCategoryName(),
                                item.getLocation(),
                                item.getItemDate().toString(),
                                item.getStatus(),
                                item.getReporterName()
                        });
                    }
                } catch (Exception e) {
                    // Suppress or log
                }
            }
        };
        worker.execute();
    }
}

