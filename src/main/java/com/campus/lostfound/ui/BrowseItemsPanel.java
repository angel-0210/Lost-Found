package com.campus.lostfound.ui;

import com.campus.lostfound.dao.CategoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Category;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.util.ValidationUtil;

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
 * Screen enabling students and staff to browse, search, filter, inspect details,
 * and submit verification claims for found belongings.
 */
public class BrowseItemsPanel extends JPanel {

    private final MainFrame mainFrame;
    private final User currentUser;
    private final ItemDAO itemDAO;
    private final CategoryDAO categoryDAO;

    // Filters
    private JTextField searchField;
    private JComboBox<Object> categoryFilterCombo;
    private JComboBox<String> statusFilterCombo;
    private JTextField locationFilterField;
    private boolean isUpdatingFilters = false;

    // Table
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private List<Item> displayedItems = new ArrayList<>();

    // Action buttons
    private JButton claimButton;
    private JButton detailsButton;

    public BrowseItemsPanel(MainFrame mainFrame, User currentUser) {
        this.mainFrame = mainFrame;
        this.currentUser = currentUser;
        this.itemDAO = new ItemDAO();
        this.categoryDAO = new CategoryDAO();

        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        initUI();
        loadCategories();
        refreshItems();
    }

    private void initUI() {
        // 1. Top Header Card
        JPanel headerCard = UITheme.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);

        JLabel titleLabel = new JLabel("Browse Campus Belongings");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel("Search and filter all reported lost and found belongings across university grounds.");
        subtitleLabel.setFont(UITheme.FONT_BODY);
        subtitleLabel.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerCard.add(titleBox, BorderLayout.WEST);

        // 2. Search & Filter Bar Card
        JPanel filterCard = UITheme.createCardPanel();
        filterCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Keyword Search
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        filterCard.add(new JLabel("Search Item Name or Description:"), gbc);

        searchField = new JTextField(15);
        searchField.setFont(UITheme.FONT_BODY);
        searchField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = 1;
        filterCard.add(searchField, gbc);

        // Category Filter
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.6;
        filterCard.add(new JLabel("Category:"), gbc);

        categoryFilterCombo = new JComboBox<>();
        categoryFilterCombo.setFont(UITheme.FONT_BODY);
        categoryFilterCombo.setBackground(Color.WHITE);
        categoryFilterCombo.addActionListener(e -> {
            if (!isUpdatingFilters) {
                refreshItems();
            }
        });
        gbc.gridy = 1;
        filterCard.add(categoryFilterCombo, gbc);

        // Status Filter
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        filterCard.add(new JLabel("Status:"), gbc);

        statusFilterCombo = new JComboBox<>(new String[]{"All Statuses", "LOST", "FOUND", "CLAIMED"});
        statusFilterCombo.setFont(UITheme.FONT_BODY);
        statusFilterCombo.setBackground(Color.WHITE);
        statusFilterCombo.addActionListener(e -> {
            if (!isUpdatingFilters) {
                refreshItems();
            }
        });
        gbc.gridy = 1;
        filterCard.add(statusFilterCombo, gbc);

        // Location Filter
        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 0.8;
        filterCard.add(new JLabel("Location:"), gbc);

        locationFilterField = new JTextField(12);
        locationFilterField.setFont(UITheme.FONT_BODY);
        locationFilterField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = 1;
        filterCard.add(locationFilterField, gbc);

        // Buttons
        JPanel filterButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterButtons.setOpaque(false);

        JButton applyFilterBtn = UITheme.createPrimaryButton("Search / Filter");
        applyFilterBtn.addActionListener(e -> refreshItems());
        filterButtons.add(applyFilterBtn);

        JButton resetFilterBtn = UITheme.createSecondaryButton("Reset");
        resetFilterBtn.addActionListener(e -> resetFilters());
        filterButtons.add(resetFilterBtn);

        gbc.gridx = 4;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        filterCard.add(filterButtons, gbc);

        JPanel topGroup = new JPanel(new BorderLayout(0, 10));
        topGroup.setOpaque(false);
        topGroup.add(headerCard, BorderLayout.NORTH);
        topGroup.add(filterCard, BorderLayout.CENTER);
        add(topGroup, BorderLayout.NORTH);

        // 3. Table of Items
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        String[] columns = {"ID", "Item Name", "Category", "Description", "Location", "Date", "Status", "Reporter"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        itemTable = UITheme.createStyledTable(tableModel, "No matching campus belongings found.");

        itemTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        itemTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        itemTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        itemTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        itemTable.getColumnModel().getColumn(4).setPreferredWidth(140);
        itemTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        itemTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        itemTable.getColumnModel().getColumn(7).setPreferredWidth(130);

        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // 4. Bottom Action Bar
        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setOpaque(false);

        JLabel hintLabel = new JLabel("Tip: Select a 'FOUND' item to submit a claim for administrator verification.");
        hintLabel.setFont(UITheme.FONT_SMALL);
        hintLabel.setForeground(UITheme.TEXT_MUTED);
        actionBar.add(hintLabel, BorderLayout.WEST);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        detailsButton = UITheme.createSecondaryButton("View Full Details");
        detailsButton.setEnabled(false);
        detailsButton.addActionListener(e -> showDetailsDialog());
        buttonsPanel.add(detailsButton);

        claimButton = UITheme.createSuccessButton("Claim This Item");
        claimButton.setEnabled(false);
        claimButton.addActionListener(e -> showClaimDialog());
        buttonsPanel.add(claimButton);

        actionBar.add(buttonsPanel, BorderLayout.EAST);
        tableCard.add(actionBar, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);

        // Table selection listener
        itemTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateActionButtonsState();
            }
        });

        // Search trigger on Enter
        searchField.addActionListener(e -> refreshItems());
        locationFilterField.addActionListener(e -> refreshItems());
    }

    private void updateActionButtonsState() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < displayedItems.size()) {
            Item item = displayedItems.get(selectedRow);
            detailsButton.setEnabled(true);
            // Claim button is enabled only if the item is FOUND and not reported by the logged-in user
            claimButton.setEnabled(item.isFound() && item.getReportedBy() != currentUser.getUserId());
        } else {
            detailsButton.setEnabled(false);
            claimButton.setEnabled(false);
        }
    }

    public void loadCategories() {
        isUpdatingFilters = true;
        try {
            Object selected = categoryFilterCombo.getSelectedItem();
            Integer prevCatId = (selected instanceof Category c) ? c.getCategoryId() : null;

            categoryFilterCombo.removeAllItems();
            categoryFilterCombo.addItem("All Categories");
            Category toReselect = null;
            List<Category> list = categoryDAO.getAllCategories();
            for (Category c : list) {
                categoryFilterCombo.addItem(c);
                if (prevCatId != null && c.getCategoryId() == prevCatId) {
                    toReselect = c;
                }
            }
            if (toReselect != null) {
                categoryFilterCombo.setSelectedItem(toReselect);
            } else {
                categoryFilterCombo.setSelectedIndex(0);
            }
        } catch (SQLException e) {
            // Ignore or log
        } finally {
            isUpdatingFilters = false;
        }
    }

    public void refreshItems() {
        String keyword = searchField.getText().trim();
        Object catObj = categoryFilterCombo.getSelectedItem();
        Integer catId = null;
        if (catObj instanceof Category c) {
            catId = c.getCategoryId();
        }

        String status = (String) statusFilterCombo.getSelectedItem();
        if (status != null && status.trim().toUpperCase().startsWith("ALL")) {
            status = null;
        }
        String location = locationFilterField.getText().trim();

        try {
            displayedItems = itemDAO.searchAndFilterItems(keyword, catId, location, status);
            tableModel.setRowCount(0);
            for (Item item : displayedItems) {
                tableModel.addRow(new Object[]{
                        item.getItemId(),
                        item.getItemName(),
                        item.getCategoryName(),
                        item.getDescription(),
                        item.getLocation(),
                        item.getItemDate().toString(),
                        item.getStatus(),
                        item.getReporterName()
                });
            }
            updateActionButtonsState();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load items: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFilters() {
        isUpdatingFilters = true;
        try {
            searchField.setText("");
            locationFilterField.setText("");
            if (categoryFilterCombo.getItemCount() > 0) categoryFilterCombo.setSelectedIndex(0);
            if (statusFilterCombo.getItemCount() > 0) statusFilterCombo.setSelectedIndex(0);
        } finally {
            isUpdatingFilters = false;
        }
        refreshItems();
    }

    private void showDetailsDialog() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedItems.size()) return;
        Item item = displayedItems.get(selectedRow);

        JDialog dialog = new JDialog(mainFrame, "Item Details - #" + item.getItemId(), true);
        dialog.setSize(520, 500);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(UITheme.CARD_BG);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel infoGrid = new JPanel(new GridLayout(7, 2, 8, 8));
        infoGrid.setOpaque(false);

        addDetailRow(infoGrid, "Tracking ID:", "#" + item.getItemId());
        addDetailRow(infoGrid, "Item Name:", item.getItemName());
        addDetailRow(infoGrid, "Category:", item.getCategoryName());
        addDetailRow(infoGrid, "Current Status:", item.getStatus());
        addDetailRow(infoGrid, "Date Recorded:", item.getItemDate().toString());
        addDetailRow(infoGrid, "Campus Location:", item.getLocation());
        addDetailRow(infoGrid, "Reported By:", item.getReporterName() + " (" + item.getReporterStudentId() + ")");

        content.add(infoGrid, BorderLayout.NORTH);

        JPanel descBox = new JPanel(new BorderLayout(0, 6));
        descBox.setOpaque(false);
        JLabel descTitle = new JLabel("Full Description:");
        descTitle.setFont(UITheme.FONT_BODY_BOLD);
        descBox.add(descTitle, BorderLayout.NORTH);

        JTextArea descArea = new JTextArea(item.getDescription());
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(UITheme.FONT_BODY);
        descArea.setBorder(new EmptyBorder(8, 8, 8, 8));
        descBox.add(new JScrollPane(descArea), BorderLayout.CENTER);

        content.add(descBox, BorderLayout.CENTER);

        JButton closeBtn = UITheme.createSecondaryButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btm.setOpaque(false);
        btm.add(closeBtn);
        content.add(btm, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    /**
     * Opens modal dialog for student to submit private verification details for a FOUND item.
     */
    private void showClaimDialog() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedItems.size()) return;
        Item item = displayedItems.get(selectedRow);

        if (!item.isFound()) {
            JOptionPane.showMessageDialog(this, "Claims can only be filed for items currently marked as 'FOUND'.", "Invalid Operation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (item.getReportedBy() == currentUser.getUserId()) {
            JOptionPane.showMessageDialog(this, "You reported finding this item. You cannot claim an item you reported.", "Invalid Operation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "Claim Verification - #" + item.getItemId() + ": " + item.getItemName(), true);
        dialog.setSize(560, 520);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(UITheme.CARD_BG);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header
        JPanel head = new JPanel(new GridLayout(3, 1, 0, 4));
        head.setOpaque(false);
        JLabel h1 = new JLabel("Submit Property Ownership Claim");
        h1.setFont(UITheme.FONT_SUBTITLE);
        h1.setForeground(UITheme.PRIMARY);

        JLabel h2 = new JLabel("Item: " + item.getItemName() + "  |  Category: " + item.getCategoryName());
        h2.setFont(UITheme.FONT_BODY_BOLD);

        JLabel h3 = new JLabel("Found at: " + item.getLocation() + " on " + item.getItemDate());
        h3.setFont(UITheme.FONT_SMALL);
        h3.setForeground(UITheme.TEXT_MUTED);

        head.add(h1);
        head.add(h2);
        head.add(h3);
        content.add(head, BorderLayout.NORTH);

        // Center: Instructions and Private Details Area
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);

        JLabel promptLabel = new JLabel("<html><b>Private Identifying Verification Details:</b><br/>" +
                "<span style='color:#64748B;'>Please describe unique, non-public details that confirm your ownership.<br/>" +
                "Examples: Specific keychain, internal contents, serial number, lock code, unique stickers, wallpaper, scratches.<br/>" +
                "<i>Note: This information is strictly confidential and only visible to administrators.</i></span></html>");
        promptLabel.setFont(UITheme.FONT_SMALL);
        center.add(promptLabel, BorderLayout.NORTH);

        JTextArea detailsArea = new JTextArea(8, 25);
        detailsArea.setFont(UITheme.FONT_BODY);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane areaScroll = new JScrollPane(detailsArea);
        areaScroll.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1));
        center.add(areaScroll, BorderLayout.CENTER);

        content.add(center, BorderLayout.CENTER);

        // Buttons
        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btm.setOpaque(false);

        JButton cancelBtn = UITheme.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        btm.add(cancelBtn);

        JButton submitClaimBtn = UITheme.createSuccessButton("Submit Claim for Review");
        submitClaimBtn.addActionListener(e -> {
            String details = detailsArea.getText().trim();
            if (ValidationUtil.isNullOrEmpty(details) || details.length() < 10) {
                JOptionPane.showMessageDialog(dialog,
                        "Please provide detailed identifying information (at least 10 characters) to help verify your ownership.",
                        "Insufficient Details",
                        JOptionPane.WARNING_MESSAGE);
                detailsArea.requestFocus();
                return;
            }

            try {
                ClaimService.getInstance().submitClaim(item.getItemId(), currentUser, details);
                JOptionPane.showMessageDialog(dialog,
                        "Your verification claim has been submitted successfully!\n" +
                        "Status: PENDING ADMINISTRATOR REVIEW\n\n" +
                        "You can monitor the progress of your claim in the 'My Claims' section.",
                        "Claim Submitted",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                mainFrame.refreshAllViews();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Claim Error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btm.add(submitClaimBtn);

        content.add(btm, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private void addDetailRow(JPanel panel, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_BODY_BOLD);
        l.setForeground(UITheme.TEXT_MUTED);

        JLabel v = new JLabel(value != null ? value : "—");
        v.setFont(UITheme.FONT_BODY);
        v.setForeground(UITheme.TEXT_PRIMARY);

        panel.add(l);
        panel.add(v);
    }
}

