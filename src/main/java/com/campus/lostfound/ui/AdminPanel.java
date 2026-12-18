package com.campus.lostfound.ui;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.UserDAO;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.ClaimService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Administrative panel for staff/administrators:
 * - Claim verification workflow (inspection of private identifying details, approval/rejection)
 * - Item moderation and audit
 * - User and student account management
 */
public class AdminPanel extends JPanel {

    private final MainFrame mainFrame;
    private final User currentUser;
    private final ClaimDAO claimDAO;
    private final ItemDAO itemDAO;
    private final UserDAO userDAO;

    // Tab 1: Pending Claims
    private JTable pendingClaimsTable;
    private DefaultTableModel pendingModel;
    private List<Claim> pendingClaimsList = new ArrayList<>();
    private JTextArea privateDetailsArea;
    private JTextField adminNoteField;
    private JLabel selectedClaimLabel;
    private JButton approveClaimBtn;
    private JButton rejectClaimBtn;

    // Tab 2: All Items
    private JTable allItemsTable;
    private DefaultTableModel allItemsModel;
    private List<Item> allItemsList = new ArrayList<>();
    private JTextField itemSearchField;
    private JButton deleteItemBtn;

    // Tab 3: Users
    private JTable usersTable;
    private DefaultTableModel usersModel;
    private List<User> allUsersList = new ArrayList<>();
    private JTextField userSearchField;
    private JButton toggleRoleBtn;

    // Tab 4: Claims History
    private JTable allClaimsTable;
    private DefaultTableModel allClaimsModel;
    private List<Claim> allClaimsList = new ArrayList<>();

    public AdminPanel(MainFrame mainFrame, User currentUser) {
        this.mainFrame = mainFrame;
        this.currentUser = currentUser;
        this.claimDAO = new ClaimDAO();
        this.itemDAO = new ItemDAO();
        this.userDAO = new UserDAO();

        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        initUI();
        refreshAllAdminData();
    }

    private void initUI() {
        // Header Banner
        JPanel headerCard = UITheme.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);

        JLabel titleLabel = new JLabel("Administrator Control Center");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel("Verify claims, moderate campus items, inspect private details, and manage student accounts.");
        subtitleLabel.setFont(UITheme.FONT_BODY);
        subtitleLabel.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerCard.add(titleBox, BorderLayout.WEST);

        JButton refreshAllBtn = UITheme.createSecondaryButton("Refresh All Admin Data");
        refreshAllBtn.addActionListener(e -> refreshAllAdminData());
        headerCard.add(refreshAllBtn, BorderLayout.EAST);

        add(headerCard, BorderLayout.NORTH);

        // Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_HEADER);
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab("Pending Claims Verification", createPendingClaimsTab());
        tabbedPane.addTab("Manage All Items", createManageItemsTab());
        tabbedPane.addTab("Registered Accounts", createUsersTab());
        tabbedPane.addTab("All Claims History", createClaimsHistoryTab());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // TAB 1: PENDING CLAIMS (Verification Workflow)

    private JPanel createPendingClaimsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top table card
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 8));

        JLabel tTitle = new JLabel("Pending Claims Awaiting Verification");
        tTitle.setFont(UITheme.FONT_HEADER);
        tTitle.setForeground(UITheme.PRIMARY);
        tableCard.add(tTitle, BorderLayout.NORTH);

        String[] cols = {"Claim ID", "Item ID", "Item Name", "Category", "Location", "Claimant Name", "Student ID", "Email", "Phone", "Date Filed"};
        pendingModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        pendingClaimsTable = UITheme.createStyledTable(pendingModel, "No pending claims awaiting verification.");
        JScrollPane scrollTable = new JScrollPane(pendingClaimsTable);
        scrollTable.setPreferredSize(new Dimension(0, 180));
        scrollTable.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1));
        tableCard.add(scrollTable, BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.NORTH);

        // Bottom Inspection & Decision Card
        JPanel reviewCard = UITheme.createCardPanel();
        reviewCard.setLayout(new BorderLayout(0, 10));

        JPanel reviewHeader = new JPanel(new GridLayout(2, 1, 0, 4));
        reviewHeader.setOpaque(false);

        selectedClaimLabel = new JLabel("Select a pending claim above to inspect submitted verification details.");
        selectedClaimLabel.setFont(UITheme.FONT_BODY_BOLD);
        selectedClaimLabel.setForeground(UITheme.PRIMARY_DARK);

        JLabel lockNotice = new JLabel("CONFIDENTIAL: The verification information below is submitted privately by the claimant.");
        lockNotice.setFont(UITheme.FONT_SMALL);
        lockNotice.setForeground(UITheme.DANGER);

        reviewHeader.add(selectedClaimLabel);
        reviewHeader.add(lockNotice);
        reviewCard.add(reviewHeader, BorderLayout.NORTH);

        // Text area for private identifying details
        privateDetailsArea = new JTextArea(5, 20);
        privateDetailsArea.setEditable(false);
        privateDetailsArea.setLineWrap(true);
        privateDetailsArea.setWrapStyleWord(true);
        privateDetailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        privateDetailsArea.setBackground(new Color(254, 252, 232)); // Subtle yellow highlight
        privateDetailsArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane detailsScroll = new JScrollPane(privateDetailsArea);
        detailsScroll.setBorder(new LineBorder(new Color(253, 224, 71), 1));
        reviewCard.add(detailsScroll, BorderLayout.CENTER);

        // Decision bar
        JPanel decisionBar = new JPanel(new BorderLayout(8, 0));
        decisionBar.setOpaque(false);

        JPanel notePanel = new JPanel(new BorderLayout(6, 0));
        notePanel.setOpaque(false);
        JLabel noteLbl = new JLabel("Admin Review Note (Optional):");
        noteLbl.setFont(UITheme.FONT_BODY_BOLD);
        notePanel.add(noteLbl, BorderLayout.WEST);

        adminNoteField = new JTextField();
        adminNoteField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        notePanel.add(adminNoteField, BorderLayout.CENTER);
        decisionBar.add(notePanel, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);

        rejectClaimBtn = UITheme.createDangerButton("Reject Claim");
        rejectClaimBtn.setEnabled(false);
        rejectClaimBtn.addActionListener(e -> handleRejectClaim());
        btns.add(rejectClaimBtn);

        approveClaimBtn = UITheme.createSuccessButton("Approve Claim & Mark Item Claimed");
        approveClaimBtn.setEnabled(false);
        approveClaimBtn.addActionListener(e -> handleApproveClaim());
        btns.add(approveClaimBtn);

        decisionBar.add(btns, BorderLayout.EAST);
        reviewCard.add(decisionBar, BorderLayout.SOUTH);

        panel.add(reviewCard, BorderLayout.CENTER);

        // Selection Listener
        pendingClaimsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = pendingClaimsTable.getSelectedRow();
                if (r >= 0 && r < pendingClaimsList.size()) {
                    Claim c = pendingClaimsList.get(r);
                    selectedClaimLabel.setText("Verifying Claim #" + c.getClaimId() + " for Item: " + c.getItemName() +
                            " | Claimant: " + c.getClaimantName() + " (" + c.getClaimantStudentId() + ")");
                    privateDetailsArea.setText(c.getIdentifyingDetails());
                    approveClaimBtn.setEnabled(true);
                    rejectClaimBtn.setEnabled(true);
                } else {
                    selectedClaimLabel.setText("Select a pending claim above to inspect submitted verification details.");
                    privateDetailsArea.setText("");
                    approveClaimBtn.setEnabled(false);
                    rejectClaimBtn.setEnabled(false);
                }
            }
        });

        return panel;
    }

    private void handleApproveClaim() {
        int r = pendingClaimsTable.getSelectedRow();
        if (r < 0 || r >= pendingClaimsList.size()) return;
        Claim claim = pendingClaimsList.get(r);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to APPROVE this claim?\n\n" +
                "Item: #" + claim.getItemId() + " - " + claim.getItemName() + "\n" +
                "Claimant: " + claim.getClaimantName() + " (" + claim.getClaimantStudentId() + ")\n\n" +
                "Effect:\n" +
                "1. Item status will permanently change to 'CLAIMED'.\n" +
                "2. This claim will be marked 'APPROVED'.\n" +
                "3. Any other pending claims for this item will automatically be rejected.",
                "Confirm Claim Approval",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            String note = adminNoteField.getText().trim();
            try {
                ClaimService.getInstance().approveClaim(claim.getClaimId(), currentUser, note.isEmpty() ? null : note);
                JOptionPane.showMessageDialog(this,
                        "Claim #" + claim.getClaimId() + " successfully APPROVED!\nItem #" + claim.getItemId() + " is now marked CLAIMED.",
                        "Approval Successful",
                        JOptionPane.INFORMATION_MESSAGE);
                adminNoteField.setText("");
                mainFrame.refreshAllViews();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Approval failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleRejectClaim() {
        int r = pendingClaimsTable.getSelectedRow();
        if (r < 0 || r >= pendingClaimsList.size()) return;
        Claim claim = pendingClaimsList.get(r);

        String note = adminNoteField.getText().trim();
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to REJECT this claim?\n\n" +
                "Item: #" + claim.getItemId() + " - " + claim.getItemName() + "\n" +
                "Claimant: " + claim.getClaimantName() + "\n\n" +
                "Effect: The item will remain in 'FOUND' status for other potential claimants.",
                "Confirm Claim Rejection",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                ClaimService.getInstance().rejectClaim(claim.getClaimId(), currentUser, note.isEmpty() ? "Details could not be verified." : note);
                JOptionPane.showMessageDialog(this, "Claim #" + claim.getClaimId() + " was rejected.", "Claim Rejected", JOptionPane.INFORMATION_MESSAGE);
                adminNoteField.setText("");
                mainFrame.refreshAllViews();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Rejection failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    // TAB 2: MANAGE ALL ITEMS
    private JPanel createManageItemsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel topCard = UITheme.createCardPanel();
        topCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

        JLabel lbl = new JLabel("Filter Items:");
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        topCard.add(lbl);

        itemSearchField = new JTextField(20);
        itemSearchField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        topCard.add(itemSearchField);

        JButton searchBtn = UITheme.createPrimaryButton("Search");
        searchBtn.addActionListener(e -> loadAllItems(itemSearchField.getText().trim()));
        topCard.add(searchBtn);

        JButton resetBtn = UITheme.createSecondaryButton("Show All");
        resetBtn.addActionListener(e -> {
            itemSearchField.setText("");
            loadAllItems(null);
        });
        topCard.add(resetBtn);

        panel.add(topCard, BorderLayout.NORTH);

        // Table
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        String[] cols = {"ID", "Item Name", "Category", "Location", "Date", "Status", "Reporter Name", "Reporter Student ID", "Reporter Email"};
        allItemsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        allItemsTable = UITheme.createStyledTable(allItemsModel, "No items found matching the filter.");
        tableCard.add(new JScrollPane(allItemsTable), BorderLayout.CENTER);

        // Bottom Actions
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bot.setOpaque(false);

        deleteItemBtn = UITheme.createDangerButton("Administrative Delete Item");
        deleteItemBtn.setEnabled(false);
        deleteItemBtn.addActionListener(e -> handleDeleteAdminItem());
        bot.add(deleteItemBtn);

        tableCard.add(bot, BorderLayout.SOUTH);
        panel.add(tableCard, BorderLayout.CENTER);

        allItemsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = allItemsTable.getSelectedRow();
                deleteItemBtn.setEnabled(r >= 0 && r < allItemsList.size());
            }
        });

        itemSearchField.addActionListener(e -> loadAllItems(itemSearchField.getText().trim()));

        return panel;
    }

    private void handleDeleteAdminItem() {
        int r = allItemsTable.getSelectedRow();
        if (r < 0 || r >= allItemsList.size()) return;
        Item item = allItemsList.get(r);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "ADMIN MODERATION: Delete item record #" + item.getItemId() + " (" + item.getItemName() + ")?\n" +
                "This will also delete any related claims.",
                "Confirm Moderation Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                itemDAO.deleteItem(item.getItemId());
                JOptionPane.showMessageDialog(this, "Item record deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                mainFrame.refreshAllViews();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting item: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // TAB 3: REGISTERED ACCOUNTS & ROLE PROMOTION
    private JPanel createUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel topCard = UITheme.createCardPanel();
        topCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

        JLabel lbl = new JLabel("Filter Users:");
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        topCard.add(lbl);

        userSearchField = new JTextField(20);
        userSearchField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        topCard.add(userSearchField);

        JButton searchBtn = UITheme.createPrimaryButton("Search");
        searchBtn.addActionListener(e -> filterUsers(userSearchField.getText().trim()));
        topCard.add(searchBtn);

        JButton resetBtn = UITheme.createSecondaryButton("Show All");
        resetBtn.addActionListener(e -> {
            userSearchField.setText("");
            loadAllUsers();
        });
        topCard.add(resetBtn);

        panel.add(topCard, BorderLayout.NORTH);

        // Table
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        String[] cols = {"User ID", "Full Name", "Student ID", "Email", "Phone", "Role", "Registered At"};
        usersModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        usersTable = UITheme.createStyledTable(usersModel, "No registered user accounts found.");
        tableCard.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        // Bottom Actions
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bot.setOpaque(false);

        toggleRoleBtn = UITheme.createPrimaryButton("Toggle Role (STUDENT <-> ADMIN)");
        toggleRoleBtn.setEnabled(false);
        toggleRoleBtn.addActionListener(e -> handleToggleRole());
        bot.add(toggleRoleBtn);

        tableCard.add(bot, BorderLayout.SOUTH);
        panel.add(tableCard, BorderLayout.CENTER);

        usersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = usersTable.getSelectedRow();
                toggleRoleBtn.setEnabled(r >= 0 && r < allUsersList.size());
            }
        });

        userSearchField.addActionListener(e -> filterUsers(userSearchField.getText().trim()));

        return panel;
    }

    private void handleToggleRole() {
        int r = usersTable.getSelectedRow();
        if (r < 0 || r >= allUsersList.size()) return;
        User target = allUsersList.get(r);

        if (target.getUserId() == currentUser.getUserId()) {
            JOptionPane.showMessageDialog(this, "You cannot alter your own administrative role.", "Action Prohibited", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String newRole = target.isAdmin() ? "STUDENT" : "ADMIN";

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Change role for " + target.getFullName() + " (" + target.getEmail() + ") to '" + newRole + "'?",
                "Confirm Role Change",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                userDAO.updateUserRole(target.getUserId(), newRole);
                JOptionPane.showMessageDialog(this, "User role successfully changed to " + newRole, "Updated", JOptionPane.INFORMATION_MESSAGE);
                loadAllUsers();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Failed to update role: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // TAB 4: CLAIMS HISTORY AUDIT
    private JPanel createClaimsHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 8));

        JLabel title = new JLabel("All Claims Audit History (Pending, Approved, Rejected)");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.PRIMARY);
        tableCard.add(title, BorderLayout.NORTH);

        String[] cols = {"Claim ID", "Item ID", "Item Name", "Claimant Name", "Student ID", "Status", "Date Submitted", "Reviewer", "Admin Note"};
        allClaimsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        allClaimsTable = UITheme.createStyledTable(allClaimsModel, "No claim history records found.");
        tableCard.add(new JScrollPane(allClaimsTable), BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    // DATA REFRESH METHODS
    public void refreshAllAdminData() {
        loadPendingClaims();
        loadAllItems(null);
        loadAllUsers();
        loadAllClaimsHistory();
    }

    private void loadPendingClaims() {
        try {
            pendingClaimsList = claimDAO.getPendingClaims();
            pendingModel.setRowCount(0);
            for (Claim c : pendingClaimsList) {
                pendingModel.addRow(new Object[]{
                        c.getClaimId(),
                        c.getItemId(),
                        c.getItemName(),
                        c.getItemCategory(),
                        c.getItemLocation(),
                        c.getClaimantName(),
                        c.getClaimantStudentId(),
                        c.getClaimantEmail(),
                        c.getClaimantPhone(),
                        c.getCreatedAt() != null ? c.getCreatedAt().toString() : "—"
                });
            }
            approveClaimBtn.setEnabled(false);
            rejectClaimBtn.setEnabled(false);
            privateDetailsArea.setText("");
            selectedClaimLabel.setText("Select a pending claim above to inspect submitted verification details.");
        } catch (SQLException e) {
            // Ignore or log
        }
    }

    private void loadAllItems(String keyword) {
        try {
            allItemsList = itemDAO.searchAndFilterItems(keyword, null, null, null);
            allItemsModel.setRowCount(0);
            for (Item i : allItemsList) {
                allItemsModel.addRow(new Object[]{
                        i.getItemId(),
                        i.getItemName(),
                        i.getCategoryName(),
                        i.getLocation(),
                        i.getItemDate().toString(),
                        i.getStatus(),
                        i.getReporterName(),
                        i.getReporterStudentId(),
                        i.getReporterEmail()
                });
            }
            deleteItemBtn.setEnabled(false);
        } catch (SQLException e) {
            // Ignore
        }
    }

    private void loadAllUsers() {
        try {
            allUsersList = userDAO.getAllUsers();
            populateUsersTable(allUsersList);
        } catch (SQLException e) {
            // Ignore
        }
    }

    private void filterUsers(String search) {
        if (search == null || search.trim().isEmpty()) {
            loadAllUsers();
            return;
        }
        String term = search.toLowerCase();
        List<User> filtered = new ArrayList<>();
        for (User u : allUsersList) {
            if (u.getFullName().toLowerCase().contains(term) ||
                u.getStudentId().toLowerCase().contains(term) ||
                u.getEmail().toLowerCase().contains(term)) {
                filtered.add(u);
            }
        }
        populateUsersTable(filtered);
    }

    private void populateUsersTable(List<User> list) {
        usersModel.setRowCount(0);
        for (User u : list) {
            usersModel.addRow(new Object[]{
                    u.getUserId(),
                    u.getFullName(),
                    u.getStudentId(),
                    u.getEmail(),
                    u.getPhone(),
                    u.getRole(),
                    u.getCreatedAt() != null ? u.getCreatedAt().toString() : "—"
            });
        }
        toggleRoleBtn.setEnabled(false);
    }

    private void loadAllClaimsHistory() {
        try {
            allClaimsList = claimDAO.getAllClaims();
            allClaimsModel.setRowCount(0);
            for (Claim c : allClaimsList) {
                allClaimsModel.addRow(new Object[]{
                        c.getClaimId(),
                        c.getItemId(),
                        c.getItemName(),
                        c.getClaimantName(),
                        c.getClaimantStudentId(),
                        c.getClaimStatus(),
                        c.getCreatedAt() != null ? c.getCreatedAt().toString() : "—",
                        c.getReviewerName() != null ? c.getReviewerName() : "—",
                        c.getAdminNote() != null ? c.getAdminNote() : "—"
                });
            }
        } catch (SQLException e) {
            // Ignore
        }
    }
}

