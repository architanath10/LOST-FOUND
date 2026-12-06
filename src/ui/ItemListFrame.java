
package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

import model.Item;
import service.ItemManager;

public class ItemListFrame extends JFrame {

    private ItemManager manager;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    public ItemListFrame(ItemManager manager) {

        this.manager = manager;

        setTitle("All Lost & Found Items");
        setSize(1000, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Heading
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

        // Enable table sorting and filtering
        sorter = new TableRowSorter<>(tableModel);
        itemTable.setRowSorter(sorter);

        // Search field
        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        // Search button action
        searchButton.addActionListener(e -> filterItems());

        // Press Enter to search
        searchField.addActionListener(e -> filterItems());

        // Clear search
        clearButton.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
        });

        // Refresh table
        refreshButton.addActionListener(e -> loadItems());

        // Search panel
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        searchPanel.add(new JLabel("Search Item:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        searchPanel.add(refreshButton);

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 10, 15)
        );

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        // Add components to frame
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(itemTable), BorderLayout.CENTER);

        // Load items when window opens
        loadItems();
    }

    // Filters items using the search text
    private void filterItems() {

        String text = searchField.getText().trim();

        if (text.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            // Case-insensitive search across all columns
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(text)
                    )
            );
        }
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
