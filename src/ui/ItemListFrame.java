
package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.regex.Pattern;

import model.Item;
import service.ItemManager;

public class ItemListFrame extends JFrame {

    private ItemManager manager;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JTable itemTable;

    public ItemListFrame(ItemManager manager) {

        this.manager = manager;

        setTitle("All Lost & Found Items");
        setSize(1100, 550);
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

        // Create non-editable table
        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(tableModel);
        itemTable.setRowHeight(28);
        itemTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        // Enable sorting and filtering
        sorter = new TableRowSorter<>(tableModel);
        itemTable.setRowSorter(sorter);

        // Search components
        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        searchButton.addActionListener(e -> filterItems());

        searchField.addActionListener(e -> filterItems());

        clearButton.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
        });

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

        // Claim and Return buttons
        JButton claimButton = new JButton("Claim Selected Item");
        JButton returnButton = new JButton("Mark as Returned");
        // Button to find possible matching items
        JButton matchButton = new JButton("Find Matching Items");

        claimButton.addActionListener(e -> claimSelectedItem());

        returnButton.addActionListener(e -> returnSelectedItem());
        matchButton.addActionListener(e -> showMatchingItems());

        JPanel actionPanel = new JPanel();

        actionPanel.add(claimButton);
        actionPanel.add(returnButton);
        actionPanel.add(matchButton);

        // Add components to frame
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(itemTable), BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        loadItems();
    }

    // Search across all table columns
    private void filterItems() {

        String text = searchField.getText().trim();

        if (text.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(text)
                    )
            );
        }
    }

    // Load items into the table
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

    // Get the ID of the selected item
    private Integer getSelectedItemId() {

        int selectedRow = itemTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item first."
            );

            return null;
        }

        // Convert view row to model row because sorting is enabled
        int modelRow = itemTable.convertRowIndexToModel(selectedRow);

        return Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString()
        );
    }

    // Claim a selected Found Item
    private void claimSelectedItem() {

        Integer id = getSelectedItemId();

        if (id == null) {
            return;
        }

        Item item = manager.findItemById(id);

        if (!"FOUND".equalsIgnoreCase(item.getItemType())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only Found Items can be claimed."
            );

            return;
        }

        if (!"FOUND".equalsIgnoreCase(item.getStatus())) {

            JOptionPane.showMessageDialog(
                    this,
                    "This item is not available for claiming."
            );

            return;
        }

        manager.claimItem(id);

        // Check whether the claim was successful
        if ("CLAIMED".equalsIgnoreCase(item.getStatus())) {

            manager.saveAllItems();

            JOptionPane.showMessageDialog(
                    this,
                    "Item claimed successfully!"
            );

            loadItems();
        }
    }

    // Mark a claimed item as returned
    private void returnSelectedItem() {

        Integer id = getSelectedItemId();

        if (id == null) {
            return;
        }

        Item item = manager.findItemById(id);

        if (!"CLAIMED".equalsIgnoreCase(item.getStatus())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only claimed items can be marked as returned."
            );

            return;
        }

        manager.markAsReturned(id);

        // Check whether the return was successful
        if ("RETURNED".equalsIgnoreCase(item.getStatus())) {

            manager.saveAllItems();

            JOptionPane.showMessageDialog(
                    this,
                    "Item returned successfully!"
            );

            loadItems();
        }
    }
    // Finds possible matches for a selected Lost Item
    private void showMatchingItems() {

        Integer id = getSelectedItemId();

        if (id == null) {
            return;
        }

        Item selectedItem = manager.findItemById(id);

        // Matching is performed for Lost Items only
        if (!"LOST".equalsIgnoreCase(selectedItem.getItemType())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a Lost Item to find matching items."
            );

            return;
        }

        // Find possible matching items
        ArrayList<Item> matches =
                manager.findMatchingItems(selectedItem);

        if (matches.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No matching Found Items were found."
            );

            return;
        }

        // Create a table for matching items
        String[] columns = {
                "ID", "Name", "Category",
                "Location", "Date", "Status"
        };

        DefaultTableModel matchModel =
                new DefaultTableModel(columns, 0) {

                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        // Add matching items to the table
        for (Item item : matches) {

            Object[] row = {
                    item.getId(),
                    item.getName(),
                    item.getCategory(),
                    item.getLocation(),
                    item.getDate(),
                    item.getStatus()
            };

            matchModel.addRow(row);
        }

        JTable matchTable = new JTable(matchModel);
        matchTable.setRowHeight(28);

        // Display matching items in a new window
        JFrame matchFrame = new JFrame("Possible Matching Items");

        matchFrame.setSize(800, 350);
        matchFrame.setLocationRelativeTo(this);
        matchFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        matchFrame.add(new JScrollPane(matchTable));

        matchFrame.setVisible(true);
    }
}
