package com.campus.lostfound.ui;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.User;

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
 * Screen displaying claims filed by the logged-in student, showing
 * real-time verification statuses (PENDING, APPROVED, REJECTED) and administrator notes.
 */
public class MyClaimsPanel extends JPanel {

    private final MainFrame mainFrame;
    private final User currentUser;
    private final ClaimDAO claimDAO;

    private JTable claimsTable;
    private DefaultTableModel tableModel;
    private List<Claim> myClaims = new ArrayList<>();

    private JButton viewClaimBtn;

    public MyClaimsPanel(MainFrame mainFrame, User currentUser) {
        this.mainFrame = mainFrame;
        this.currentUser = currentUser;
        this.claimDAO = new ClaimDAO();

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        initUI();
        refreshClaims();
    }

    private void initUI() {
        // Top Header Card
        JPanel headerCard = UITheme.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);

        JLabel titleLabel = new JLabel("My Verification Claims");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel("Track the status of your claims submitted for items found on campus.");
        subtitleLabel.setFont(UITheme.FONT_BODY);
        subtitleLabel.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerCard.add(titleBox, BorderLayout.WEST);

        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refreshClaims());
        headerCard.add(refreshBtn, BorderLayout.EAST);

        add(headerCard, BorderLayout.NORTH);

        // Center Table Card
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        String[] cols = {"Claim ID", "Item ID", "Item Name", "Category", "Location", "Claim Status", "Submitted", "Admin Reviewer", "Admin Notes"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        claimsTable = UITheme.createStyledTable(tableModel, "You have not filed any verification claims yet.");

        claimsTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        claimsTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        claimsTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        claimsTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        claimsTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        claimsTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        claimsTable.getColumnModel().getColumn(6).setPreferredWidth(130);
        claimsTable.getColumnModel().getColumn(7).setPreferredWidth(130);
        claimsTable.getColumnModel().getColumn(8).setPreferredWidth(200);

        JScrollPane scroll = new JScrollPane(claimsTable);
        scroll.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1));
        tableCard.add(scroll, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);

        viewClaimBtn = UITheme.createPrimaryButton("View Full Claim Details");
        viewClaimBtn.setEnabled(false);
        viewClaimBtn.addActionListener(e -> showClaimDetails());
        actionBar.add(viewClaimBtn);

        tableCard.add(actionBar, BorderLayout.SOUTH);
        add(tableCard, BorderLayout.CENTER);

        claimsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = claimsTable.getSelectedRow();
                viewClaimBtn.setEnabled(r >= 0 && r < myClaims.size());
            }
        });
    }

    public void refreshClaims() {
        try {
            myClaims = claimDAO.getClaimsByClaimant(currentUser.getUserId());
            tableModel.setRowCount(0);
            for (Claim c : myClaims) {
                tableModel.addRow(new Object[]{
                        c.getClaimId(),
                        c.getItemId(),
                        c.getItemName(),
                        c.getItemCategory(),
                        c.getItemLocation(),
                        c.getClaimStatus(),
                        c.getCreatedAt() != null ? c.getCreatedAt().toString() : "—",
                        c.getReviewerName() != null ? c.getReviewerName() : "Awaiting Review",
                        c.getAdminNote() != null ? c.getAdminNote() : "—"
                });
            }
            viewClaimBtn.setEnabled(false);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load claims: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showClaimDetails() {
        int r = claimsTable.getSelectedRow();
        if (r < 0 || r >= myClaims.size()) return;
        Claim c = myClaims.get(r);

        JDialog dialog = new JDialog(mainFrame, "Claim Details - #" + c.getClaimId(), true);
        dialog.setSize(520, 500);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.CARD_BG);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel grid = new JPanel(new GridLayout(6, 2, 8, 8));
        grid.setOpaque(false);

        grid.add(new JLabel("Claim ID:"));
        grid.add(new JLabel("#" + c.getClaimId()));

        grid.add(new JLabel("Associated Item:"));
        grid.add(new JLabel(c.getItemName() + " (Item #" + c.getItemId() + ")"));

        grid.add(new JLabel("Current Claim Status:"));
        JLabel statusLbl = new JLabel(c.getClaimStatus());
        statusLbl.setFont(UITheme.FONT_BODY_BOLD);
        if (c.isApproved()) statusLbl.setForeground(UITheme.SUCCESS);
        else if (c.isRejected()) statusLbl.setForeground(UITheme.DANGER);
        else statusLbl.setForeground(UITheme.WARNING);
        grid.add(statusLbl);

        grid.add(new JLabel("Submission Date:"));
        grid.add(new JLabel(c.getCreatedAt() != null ? c.getCreatedAt().toString() : "—"));

        grid.add(new JLabel("Administrator Reviewer:"));
        grid.add(new JLabel(c.getReviewerName() != null ? c.getReviewerName() : "Pending Review"));

        grid.add(new JLabel("Review Decision Date:"));
        grid.add(new JLabel(c.getReviewedAt() != null ? c.getReviewedAt().toString() : "—"));

        panel.add(grid, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        centerPanel.setOpaque(false);

        // Verification details submitted
        JPanel p1 = new JPanel(new BorderLayout(0, 4));
        p1.setOpaque(false);
        JLabel p1Title = new JLabel("Your Submitted Identifying Details:");
        p1Title.setFont(UITheme.FONT_BODY_BOLD);
        p1.add(p1Title, BorderLayout.NORTH);

        JTextArea t1 = new JTextArea(c.getIdentifyingDetails());
        t1.setEditable(false);
        t1.setLineWrap(true);
        t1.setWrapStyleWord(true);
        p1.add(new JScrollPane(t1), BorderLayout.CENTER);
        centerPanel.add(p1);

        // Admin feedback note
        JPanel p2 = new JPanel(new BorderLayout(0, 4));
        p2.setOpaque(false);
        JLabel p2Title = new JLabel("Administrator Note / Review Feedback:");
        p2Title.setFont(UITheme.FONT_BODY_BOLD);
        p2.add(p2Title, BorderLayout.NORTH);

        JTextArea t2 = new JTextArea(c.getAdminNote() != null ? c.getAdminNote() : "(No review note recorded yet)");
        t2.setEditable(false);
        t2.setLineWrap(true);
        t2.setWrapStyleWord(true);
        p2.add(new JScrollPane(t2), BorderLayout.CENTER);
        centerPanel.add(p2);

        panel.add(centerPanel, BorderLayout.CENTER);

        JButton close = UITheme.createSecondaryButton("Close");
        close.addActionListener(e -> dialog.dispose());
        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btm.setOpaque(false);
        btm.add(close);
        panel.add(btm, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }
}

