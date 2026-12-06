
package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import model.Item;
import service.ItemManager;

public class ItemListFrame extends JFrame {

    private ItemManager manager;
    private DefaultTableModel tableModel;

    public ItemListFrame(ItemManager manager) {

        this.manager = manager;

        setTitle("All Lost & Found Items");
        setSize(1000, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Table heading
        JLabel heading = new JLabel(
                "All Reported Items",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));

        // Table columns
        String[] columns = {
                "ID", "Name", "Type", "Category",
                "Location", "Date", "Status"
        };

        // Create a non-editable table model
        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable itemTable = new JTable(tableModel);

        itemTable.setRowHeight(28);
        itemTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        // Refresh button
        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> loadItems());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15)
        );

        topPanel.add(heading, BorderLayout.CENTER);
        topPanel.add(refreshButton, BorderLayout.EAST);

        // Add components to frame
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(itemTable), BorderLayout.CENTER);

        // Load items when the window opens
        loadItems();
    }

    // Loads all items into the table
    private void loadItems() {

        tableModel.setRowCount(0);

        for (Item item : manager.getAllItems()) {

            Object[] row = {
                    item.getId(),
                    item.getName(),
                    item.getItemType(),
                    item.getCategory(),
                    item.getLocation(),
                    item.getDate(),
                    item.getStatus()
            };

            tableModel.addRow(row);
        }
    }
}

