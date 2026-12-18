package com.campus.lostfound.ui;

import com.campus.lostfound.dao.CategoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Category;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen displaying reports submitted by the logged-in student, allowing
 * them to edit, delete, or mark recovered items as FOUND.
 */
public class MyReportsPanel extends JPanel {

    private final MainFrame mainFrame;
    private final User currentUser;
    private final ItemDAO itemDAO;
    private final CategoryDAO categoryDAO;

    private JTable reportTable;
    private DefaultTableModel tableModel;
    private List<Item> myReports = new ArrayList<>();

    private JButton editBtn;
    private JButton deleteBtn;
    private JButton markFoundBtn;
    private JButton viewDetailsBtn;

    public MyReportsPanel(MainFrame mainFrame, User currentUser) {
        this.mainFrame = mainFrame;
        this.currentUser = currentUser;
        this.itemDAO = new ItemDAO();
        this.categoryDAO = new CategoryDAO();

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        initUI();
        refreshReports();
    }

    private void initUI() {
        // Top Header
        JPanel headerCard = UITheme.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);

        JLabel titleLabel = new JLabel("My Reported Belongings");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel("Manage your reported lost and found items. Claimed items cannot be altered.");
        subtitleLabel.setFont(UITheme.FONT_BODY);
        subtitleLabel.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerCard.add(titleBox, BorderLayout.WEST);

        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refreshReports());
        headerCard.add(refreshBtn, BorderLayout.EAST);

        add(headerCard, BorderLayout.NORTH);

        // Center Table Card
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        String[] cols = {"ID", "Item Name", "Category", "Location", "Date", "Status", "Last Updated"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        reportTable = UITheme.createStyledTable(tableModel, "You have not submitted any item reports yet.");

        reportTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        reportTable.getColumnModel().getColumn(3).setPreferredWidth(170);
        reportTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        reportTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        reportTable.getColumnModel().getColumn(6).setPreferredWidth(140);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);

        viewDetailsBtn = UITheme.createSecondaryButton("View Details");
        viewDetailsBtn.setEnabled(false);
        viewDetailsBtn.addActionListener(e -> showDetails());
        actionBar.add(viewDetailsBtn);

        markFoundBtn = UITheme.createSuccessButton("Mark as Recovered (FOUND)");
        markFoundBtn.setEnabled(false);
        markFoundBtn.addActionListener(e -> handleMarkAsFound());
        actionBar.add(markFoundBtn);

        editBtn = UITheme.createPrimaryButton("Edit Report");
        editBtn.setEnabled(false);
        editBtn.addActionListener(e -> showEditDialog());
        actionBar.add(editBtn);

        deleteBtn = UITheme.createDangerButton("Delete Report");
        deleteBtn.setEnabled(false);
        deleteBtn.addActionListener(e -> handleDeleteReport());
        actionBar.add(deleteBtn);

        tableCard.add(actionBar, BorderLayout.SOUTH);
        add(tableCard, BorderLayout.CENTER);

        reportTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonStates();
            }
        });
    }

    private void updateButtonStates() {
        int row = reportTable.getSelectedRow();
        if (row >= 0 && row < myReports.size()) {
            Item item = myReports.get(row);
            viewDetailsBtn.setEnabled(true);

            boolean isClaimed = item.isClaimed();
            // Claimed items cannot be edited or deleted
            editBtn.setEnabled(!isClaimed);
            deleteBtn.setEnabled(!isClaimed);

            // "Mark as Recovered" is enabled only if the item is currently LOST
            markFoundBtn.setEnabled(item.isLost());
        } else {
            viewDetailsBtn.setEnabled(false);
            editBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            markFoundBtn.setEnabled(false);
        }
    }

    public void refreshReports() {
        try {
            myReports = itemDAO.getItemsByReporter(currentUser.getUserId());
            tableModel.setRowCount(0);
            for (Item item : myReports) {
                tableModel.addRow(new Object[]{
                        item.getItemId(),
                        item.getItemName(),
                        item.getCategoryName(),
                        item.getLocation(),
                        item.getItemDate().toString(),
                        item.getStatus(),
                        item.getUpdatedAt() != null ? item.getUpdatedAt().toString() : "—"
                });
            }
            updateButtonStates();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load your reports: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDetails() {
        int row = reportTable.getSelectedRow();
        if (row < 0 || row >= myReports.size()) return;
        Item item = myReports.get(row);

        JDialog dialog = new JDialog(mainFrame, "Report Details - #" + item.getItemId(), true);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.CARD_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel grid = new JPanel(new GridLayout(5, 2, 8, 8));
        grid.setOpaque(false);
        grid.add(new JLabel("Item Name:"));
        grid.add(new JLabel(item.getItemName()));
        grid.add(new JLabel("Category:"));
        grid.add(new JLabel(item.getCategoryName()));
        grid.add(new JLabel("Location:"));
        grid.add(new JLabel(item.getLocation()));
        grid.add(new JLabel("Recorded Date:"));
        grid.add(new JLabel(item.getItemDate().toString()));
        grid.add(new JLabel("Status:"));
        grid.add(new JLabel(item.getStatus()));
        panel.add(grid, BorderLayout.NORTH);

        JTextArea desc = new JTextArea(item.getDescription());
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        panel.add(new JScrollPane(desc), BorderLayout.CENTER);

        JButton close = UITheme.createSecondaryButton("Close");
        close.addActionListener(e -> dialog.dispose());
        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btm.setOpaque(false);
        btm.add(close);
        panel.add(btm, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void handleMarkAsFound() {
        int row = reportTable.getSelectedRow();
        if (row < 0 || row >= myReports.size()) return;
        Item item = myReports.get(row);

        if (!item.isLost()) {
            JOptionPane.showMessageDialog(this, "Only LOST items can be marked as recovered/FOUND.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Have you recovered this item?\nUpdating its status will mark it as 'FOUND' across the campus platform.",
                "Confirm Recovery",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                itemDAO.updateStatus(item.getItemId(), "FOUND");
                JOptionPane.showMessageDialog(this, "Item status successfully updated to FOUND!", "Updated", JOptionPane.INFORMATION_MESSAGE);
                mainFrame.refreshAllViews();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Failed to update item status: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditDialog() {
        int row = reportTable.getSelectedRow();
        if (row < 0 || row >= myReports.size()) return;
        Item item = myReports.get(row);

        if (item.isClaimed()) {
            JOptionPane.showMessageDialog(this, "Claimed items are locked and cannot be edited.", "Operation Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "Edit Report - #" + item.getItemId(), true);
        dialog.setSize(500, 520);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_BG);
        form.setBorder(new EmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.weightx = 1.0;

        int r = 0;

        gbc.gridx = 0; gbc.gridy = r++;
        form.add(new JLabel("Item Name:"), gbc);
        JTextField nameF = new JTextField(item.getItemName());
        gbc.gridy = r++;
        form.add(nameF, gbc);

        gbc.gridy = r++;
        form.add(new JLabel("Category:"), gbc);
        JComboBox<Category> catBox = new JComboBox<>();
        try {
            List<Category> cats = categoryDAO.getAllCategories();
            for (Category c : cats) {
                catBox.addItem(c);
                if (c.getCategoryId() == item.getCategoryId()) {
                    catBox.setSelectedItem(c);
                }
            }
        } catch (SQLException ignored) {}
        gbc.gridy = r++;
        form.add(catBox, gbc);

        gbc.gridy = r++;
        form.add(new JLabel("Location:"), gbc);
        JTextField locF = new JTextField(item.getLocation());
        gbc.gridy = r++;
        form.add(locF, gbc);

        gbc.gridy = r++;
        form.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        JTextField dateF = new JTextField(item.getItemDate().toString());
        gbc.gridy = r++;
        form.add(dateF, gbc);

        gbc.gridy = r++;
        form.add(new JLabel("Description:"), gbc);
        JTextArea descA = new JTextArea(item.getDescription(), 4, 20);
        descA.setLineWrap(true);
        descA.setWrapStyleWord(true);
        gbc.gridy = r++;
        form.add(new JScrollPane(descA), gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setOpaque(false);

        JButton cancelBtn = UITheme.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        btnRow.add(cancelBtn);

        JButton saveBtn = UITheme.createPrimaryButton("Save Changes");
        saveBtn.addActionListener(e -> {
            String newName = nameF.getText().trim();
            Category newCat = (Category) catBox.getSelectedItem();
            String newLoc = locF.getText().trim();
            String newDateStr = dateF.getText().trim();
            String newDesc = descA.getText().trim();

            if (ValidationUtil.isNullOrEmpty(newName) || newCat == null ||
                ValidationUtil.isNullOrEmpty(newLoc) || ValidationUtil.isNullOrEmpty(newDesc)) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Date newDate;
            try {
                newDate = Date.valueOf(LocalDate.parse(newDateStr));
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            item.setItemName(newName);
            item.setCategoryId(newCat.getCategoryId());
            item.setLocation(newLoc);
            item.setItemDate(newDate);
            item.setDescription(newDesc);

            try {
                itemDAO.updateItem(item);
                JOptionPane.showMessageDialog(dialog, "Report updated successfully!", "Saved", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                mainFrame.refreshAllViews();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Failed to update: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnRow.add(saveBtn);

        gbc.gridy = r++;
        form.add(btnRow, gbc);

        dialog.setContentPane(form);
        dialog.setVisible(true);
    }

    private void handleDeleteReport() {
        int row = reportTable.getSelectedRow();
        if (row < 0 || row >= myReports.size()) return;
        Item item = myReports.get(row);

        if (item.isClaimed()) {
            JOptionPane.showMessageDialog(this, "Claimed items are part of permanent campus records and cannot be deleted.", "Operation Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this report?\n\nItem: #" + item.getItemId() + " - " + item.getItemName() + "\nThis action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                itemDAO.deleteItem(item.getItemId());
                JOptionPane.showMessageDialog(this, "Report deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                mainFrame.refreshAllViews();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Failed to delete: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

