
package ui;

import javax.swing.*;
import java.awt.*;

import model.Item;
import model.LostItem;
import model.FoundItem;
import service.ItemManager;

public class ReportItemForm extends JFrame {

    private ItemManager manager;
    private String itemType;

    private JTextField nameField;
    private JComboBox<String> categoryBox;
    private JTextArea descriptionArea;
    private JTextField locationField;
    private JTextField dateField;
    private JTextField contactField;

    public ReportItemForm(ItemManager manager, String itemType) {

        this.manager = manager;
        this.itemType = itemType;

        setTitle("Report " + itemType + " Item");
        setSize(450, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Create form components
        nameField = new JTextField();

        String[] categories = {
                "Electronics", "Documents",
                "Accessories", "Clothing", "Other"
        };

        categoryBox = new JComboBox<>(categories);

        descriptionArea = new JTextArea(3, 20);
        locationField = new JTextField();
        dateField = new JTextField();
        contactField = new JTextField();

        // Form panel
        JPanel formPanel = new JPanel(
                new GridLayout(6, 2, 10, 10)
        );

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        formPanel.add(new JLabel("Item Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryBox);

        formPanel.add(new JLabel("Description:"));
        formPanel.add(new JScrollPane(descriptionArea));

        formPanel.add(new JLabel("Location:"));
        formPanel.add(locationField);

        formPanel.add(new JLabel("Date:"));
        formPanel.add(dateField);

        formPanel.add(new JLabel("Contact Number:"));
        formPanel.add(contactField);

        // Submit button
        JButton submitButton = new JButton("Submit");

        submitButton.addActionListener(e -> submitItem());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(submitButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Saves the reported item
    private void submitItem() {

        String name = nameField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String description = descriptionArea.getText().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();
        String contact = contactField.getText().trim();

        // Validate required fields
        if (name.isEmpty() || location.isEmpty()
                || date.isEmpty() || contact.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all required fields."
            );

            return;
        }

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

        // Add item and save it to file
        manager.addItem(item);
        manager.saveAllItems();

        JOptionPane.showMessageDialog(
                this,
                "Item reported successfully!"
        );

        dispose();
    }
}

