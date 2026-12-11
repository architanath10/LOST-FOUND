
package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;

import model.Item;
import model.LostItem;
import model.FoundItem;
import service.ItemManager;

public class ReportItemForm extends JFrame {

    private ItemManager manager;
    private String itemType;

    private JTextField nameField;
    // Input limits
    private static final int MAX_NAME = 60;
    private static final int MAX_LOCATION = 80;
    private static final int MAX_DESCRIPTION = 300;
    private JComboBox<String> categoryBox;
    private JTextArea descriptionArea;
    private JTextField locationField;
    private JTextField dateField;
    private JTextField contactField;

    // Application colors
    private final Color DARK_BLUE = new Color(24, 40, 75);
    private final Color ACCENT_BLUE = new Color(47, 107, 255);
    private final Color BACKGROUND = new Color(244, 247, 252);
    private final Color TEXT_COLOR = new Color(45, 55, 72);

    public ReportItemForm(ItemManager manager, String itemType) {

        this.manager = manager;
        this.itemType = itemType;

        setTitle("Report " + itemType + " Item");
        setSize(560, 650);
        setMinimumSize(new Dimension(520, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);

        // Header section
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(DARK_BLUE);
        header.setBorder(new EmptyBorder(25, 30, 25, 30));

        String headingText = itemType.equals("LOST")
                ? "Report Lost Item"
                : "Report Found Item";

        JLabel heading = new JLabel(headingText);
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Please provide the details of the item."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(220, 230, 245));

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // Create form fields
        nameField = new JTextField();

        String[] categories = {
                "Electronics", "Documents",
                "Accessories", "Clothing", "Other"
        };

        categoryBox = new JComboBox<>(categories);

        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));

        locationField = new JTextField();
        dateField = new JTextField();
        contactField = new JTextField();

        // Style input fields
        styleTextField(nameField);
        styleTextField(locationField);
        styleTextField(dateField);
        styleTextField(contactField);

        categoryBox.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane descriptionScroll =
                new JScrollPane(descriptionArea);

        descriptionScroll.setBorder(
                new LineBorder(new Color(215, 222, 235))
        );

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                new EmptyBorder(20, 25, 20, 25)
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 8, 9, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Add form fields
        addFormRow(formPanel, gbc, 0, "Item Name:", nameField);
        addFormRow(formPanel, gbc, 1, "Category:", categoryBox);
        addFormRow(formPanel, gbc, 2, "Description:", descriptionScroll);
        addFormRow(formPanel, gbc, 3, "Location:", locationField);
        addFormRow(formPanel, gbc, 4, "Date (YYYY-MM-DD):", dateField);
        addFormRow(formPanel, gbc, 5, "Contact Number:", contactField);

        // Buttons
        JButton submitButton = new JButton("Submit Report");
        JButton cancelButton = new JButton("Cancel");

        styleButton(submitButton, ACCENT_BLUE);
        styleButton(cancelButton, new Color(100, 116, 139));

        submitButton.addActionListener(e -> submitItem());
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 15)
        );

        buttonPanel.setBackground(BACKGROUND);
        buttonPanel.setBorder(
                new EmptyBorder(0, 20, 10, 20)
        );

        buttonPanel.add(cancelButton);
        buttonPanel.add(submitButton);

        // Combine form and buttons
        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setBackground(BACKGROUND);
        contentPanel.setBorder(
                new EmptyBorder(20, 25, 15, 25)
        );

        contentPanel.add(formPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    // Adds a label and input component to the form
    private void addFormRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String labelText,
            JComponent component
    ) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(TEXT_COLOR);

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;

        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(component, gbc);
    }

    // Styles text fields
    private void styleTextField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));

        field.setBorder(
                new CompoundBorder(
                        new LineBorder(new Color(215, 222, 235)),
                        new EmptyBorder(8, 10, 8, 10)
                )
        );
    }

    // Styles buttons
    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 40));
    }

    // Saves the reported item
    private void submitItem() {

        String name = nameField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String description = descriptionArea.getText().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();
        String contact = contactField.getText().trim();

        // Check required fields
        if (name.isEmpty() || location.isEmpty()
                || date.isEmpty() || contact.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all required fields."
            );

            return;
        }

        // Validate date
        try {

            LocalDate.parse(date);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date! Use YYYY-MM-DD format."
            );

            return;
        }

        // Validate Bangladesh mobile number
        if (!contact.matches("01[3-9]\\d{8}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid mobile number! Enter a valid 11-digit number."
            );

            return;
        }

        // Generate a new item ID
        int id = manager.getNextId();

        Item item;

        if ("LOST".equals(itemType)) {

            item = new LostItem(
                    id, name, category, description,
                    location, date, contact, "LOST"
            );

        } else {

            item = new FoundItem(
                    id, name, category, description,
                    location, date, contact, "FOUND"
            );
        }

        // Add and save the item
        manager.addItem(item);
        manager.saveAllItems();

        JOptionPane.showMessageDialog(
                this,
                "Item reported successfully!"
        );

        dispose();
    }
}


