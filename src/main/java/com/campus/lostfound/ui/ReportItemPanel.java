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
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Form panel used by students to report either a LOST item or a FOUND item.
 */
public class ReportItemPanel extends JPanel {

    private final MainFrame mainFrame;
    private final User currentUser;
    private final ItemDAO itemDAO;
    private final CategoryDAO categoryDAO;

    private String mode; // "LOST" or "FOUND"

    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel locationFieldLabel;
    private JLabel dateFieldLabel;

    private JTextField itemNameField;
    private JComboBox<Category> categoryComboBox;
    private JTextArea descriptionArea;
    private JTextField locationField;
    private JTextField dateField;
    private JButton submitButton;

    public ReportItemPanel(MainFrame mainFrame, User currentUser, String initialMode) {
        this.mainFrame = mainFrame;
        this.currentUser = currentUser;
        this.itemDAO = new ItemDAO();
        this.categoryDAO = new CategoryDAO();
        this.mode = initialMode != null ? initialMode.toUpperCase() : "LOST";

        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        initUI();
        loadCategories();
        setMode(this.mode);
    }

    private void initUI() {
        // Container
        JPanel container = new JPanel(new BorderLayout(0, 16));
        container.setOpaque(false);

        // Header Panel
        JPanel headerCard = UITheme.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);

        titleLabel = new JLabel("Report Lost Belonging");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.PRIMARY_DARK);

        subtitleLabel = new JLabel("Fill out this form to record a missing item on the campus directory.");
        subtitleLabel.setFont(UITheme.FONT_BODY);
        subtitleLabel.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerCard.add(titleBox, BorderLayout.WEST);

        container.add(headerCard, BorderLayout.NORTH);

        // Form Card
        JPanel formCard = UITheme.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 16, 6, 16);
        gbc.weightx = 1.0;

        int row = 0;

        // Item Name
        formCard.add(createLabel("Item Name * (e.g. Dell Inspiron Laptop, Black Leather Wallet)"), setGbc(gbc, row++));
        itemNameField = createTextField();
        formCard.add(itemNameField, setGbc(gbc, row++));

        // Category Dropdown
        formCard.add(createLabel("Category *"), setGbc(gbc, row++));
        categoryComboBox = new JComboBox<>();
        categoryComboBox.setFont(UITheme.FONT_BODY);
        categoryComboBox.setBackground(Color.WHITE);
        formCard.add(categoryComboBox, setGbc(gbc, row++));

        // Description
        formCard.add(createLabel("Item Description * (Brand, model, color, distinguishable characteristics)"), setGbc(gbc, row++));
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setFont(UITheme.FONT_BODY);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1));
        formCard.add(descScroll, setGbc(gbc, row++));

        // Location
        locationFieldLabel = createLabel("Last Seen Location * (e.g. Central Library 2nd Floor, Room 302)");
        formCard.add(locationFieldLabel, setGbc(gbc, row++));
        locationField = createTextField();
        formCard.add(locationField, setGbc(gbc, row++));

        // Date
        dateFieldLabel = createLabel("Date Lost * (Format: YYYY-MM-DD)");
        formCard.add(dateFieldLabel, setGbc(gbc, row++));
        dateField = createTextField();
        dateField.setText(LocalDate.now().toString());
        formCard.add(dateField, setGbc(gbc, row++));

        gbc.gridy = row++;
        formCard.add(Box.createVerticalStrut(10), gbc);

        // Buttons
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonRow.setOpaque(false);

        JButton resetBtn = UITheme.createSecondaryButton("Clear Form");
        resetBtn.addActionListener(e -> resetForm());
        buttonRow.add(resetBtn);

        submitButton = UITheme.createPrimaryButton("Submit Report");
        submitButton.addActionListener(e -> handleSubmit());
        buttonRow.add(submitButton);

        formCard.add(buttonRow, setGbc(gbc, row++));

        container.add(formCard, BorderLayout.CENTER);
        add(container, BorderLayout.NORTH);
    }

    private GridBagConstraints setGbc(GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        return gbc;
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        return lbl;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField(20);
        tf.setFont(UITheme.FONT_BODY);
        tf.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(8, 8, 8, 8)
        ));
        return tf;
    }

    public void setMode(String newMode) {
        this.mode = "FOUND".equalsIgnoreCase(newMode) ? "FOUND" : "LOST";
        if ("FOUND".equalsIgnoreCase(this.mode)) {
            titleLabel.setText("Report Found Belonging");
            titleLabel.setForeground(UITheme.PRIMARY);
            subtitleLabel.setText("Help reunite lost property by detailing an item you discovered on campus.");
            locationFieldLabel.setText("Found Location * (e.g. Science Complex Bench, Cafeteria Table)");
            dateFieldLabel.setText("Date Found * (Format: YYYY-MM-DD)");
            submitButton.setText("Submit Found Report");
        } else {
            titleLabel.setText("Report Lost Belonging");
            titleLabel.setForeground(UITheme.DANGER);
            subtitleLabel.setText("Fill out this form to record a missing item on the campus directory.");
            locationFieldLabel.setText("Last Seen Location * (e.g. Central Library 2nd Floor, Room 302)");
            dateFieldLabel.setText("Date Lost * (Format: YYYY-MM-DD)");
            submitButton.setText("Submit Lost Report");
        }
    }

    public void loadCategories() {
        categoryComboBox.removeAllItems();
        try {
            List<Category> list = categoryDAO.getAllCategories();
            for (Category cat : list) {
                categoryComboBox.addItem(cat);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load categories: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        itemNameField.setText("");
        descriptionArea.setText("");
        locationField.setText("");
        dateField.setText(LocalDate.now().toString());
        if (categoryComboBox.getItemCount() > 0) {
            categoryComboBox.setSelectedIndex(0);
        }
    }

    private void handleSubmit() {
        String itemName = itemNameField.getText().trim();
        Category selectedCategory = (Category) categoryComboBox.getSelectedItem();
        String description = descriptionArea.getText().trim();
        String location = locationField.getText().trim();
        String dateStr = dateField.getText().trim();

        if (ValidationUtil.isNullOrEmpty(itemName)) {
            showError("Please enter the item name.");
            itemNameField.requestFocus();
            return;
        }

        if (selectedCategory == null) {
            showError("Please select an item category.");
            return;
        }

        if (ValidationUtil.isNullOrEmpty(description)) {
            showError("Please enter a description for the item.");
            descriptionArea.requestFocus();
            return;
        }

        if (ValidationUtil.isNullOrEmpty(location)) {
            showError("Please enter the location.");
            locationField.requestFocus();
            return;
        }

        Date itemDate;
        try {
            LocalDate parsedDate = LocalDate.parse(dateStr);
            if (parsedDate.isAfter(LocalDate.now())) {
                showError("The date cannot be in the future.");
                return;
            }
            itemDate = Date.valueOf(parsedDate);
        } catch (DateTimeParseException e) {
            showError("Invalid date format. Please use YYYY-MM-DD (e.g. " + LocalDate.now() + ").");
            dateField.requestFocus();
            return;
        }

        try {
            Item item = new Item(
                    currentUser.getUserId(),
                    selectedCategory.getCategoryId(),
                    itemName,
                    description,
                    location,
                    itemDate,
                    this.mode // "LOST" or "FOUND"
            );

            int newItemId = itemDAO.createItem(item);

            JOptionPane.showMessageDialog(
                    this,
                    "Report submitted successfully!\n" +
                    "Assigned Item Tracking ID: #" + newItemId + "\n" +
                    "Initial Status: " + this.mode,
                    "Submission Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            resetForm();
            mainFrame.refreshAllViews();
            mainFrame.showPanel("BROWSE");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to record item: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}

