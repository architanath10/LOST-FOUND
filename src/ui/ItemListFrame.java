
package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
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

    private final Color DARK_BLUE = new Color(24, 40, 75);
    private final Color ACCENT_BLUE = new Color(47, 107, 255);
    private final Color BACKGROUND = new Color(244, 247, 252);

    public ItemListFrame(ItemManager manager) {

        this.manager = manager;

        setTitle("All Lost & Found Items");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Heading
        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setBackground(BACKGROUND);

        JLabel heading = new JLabel("All Reported Items");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(DARK_BLUE);

        JLabel subtitle = new JLabel(
                "Browse, search and manage lost and found belongings."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(subtitle);

        // Search field and buttons
        searchField = new JTextField(22);

        JButton searchButton = createButton("Search", ACCENT_BLUE);
        JButton clearButton = createButton("Clear", new Color(100, 116, 139));
        JButton refreshButton = createButton("Refresh", DARK_BLUE);

        searchButton.addActionListener(e -> filterItems());

        searchField.addActionListener(e -> filterItems());

        clearButton.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
        });

        refreshButton.addActionListener(e -> loadItems());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        searchPanel.setBackground(BACKGROUND);

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        searchPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(BACKGROUND);

        topPanel.add(headingPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        // Table columns
        String[] columns = {
                "ID", "Name", "Type", "Category",
                "Location", "Date", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(tableModel);

        itemTable.setRowHeight(32);
        itemTable.setFont(new Font("Arial", Font.PLAIN, 13));
        itemTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        itemTable.setFillsViewportHeight(true);
        itemTable.setGridColor(new Color(225, 230, 240));

        // Style table header
        itemTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        itemTable.getTableHeader().setBackground(DARK_BLUE);
        itemTable.getTableHeader().setForeground(Color.WHITE);
        itemTable.getTableHeader().setPreferredSize(
                new Dimension(100, 38)
        );

        // Enable sorting and filtering
        sorter = new TableRowSorter<>(tableModel);
        itemTable.setRowSorter(sorter);

        // Set column widths
        itemTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        itemTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        itemTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        itemTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        itemTable.getColumnModel().getColumn(4).setPreferredWidth(140);
        itemTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        itemTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        // Color-code the Status column
        itemTable.getColumnModel().getColumn(6).setCellRenderer(
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {

                        Component cell = super.getTableCellRendererComponent(
                                table, value, isSelected, hasFocus, row, column
                        );

                        if (!isSelected) {

                            String status = value.toString();

                            if (status.equalsIgnoreCase("FOUND")) {
                                cell.setForeground(new Color(22, 130, 70));

                            } else if (status.equalsIgnoreCase("CLAIMED")) {
                                cell.setForeground(new Color(210, 130, 20));

                            } else if (status.equalsIgnoreCase("RETURNED")) {
                                cell.setForeground(new Color(47, 107, 255));

                            } else {
                                cell.setForeground(new Color(190, 55, 55));
                            }

                        } else {
                            cell.setForeground(table.getSelectionForeground());
                        }

                        setHorizontalAlignment(SwingConstants.CENTER);
                        return cell;
                    }
                }
        );

        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235))
        );

        // Action buttons
        JButton claimButton = createButton(
                "Claim Selected Item", new Color(22, 130, 70)
        );

        JButton returnButton = createButton(
                "Mark as Returned", new Color(47, 107, 255)
        );

        JButton matchButton = createButton(
                "Find Matching Items", new Color(125, 75, 190)
        );

        claimButton.addActionListener(e -> claimSelectedItem());
        returnButton.addActionListener(e -> returnSelectedItem());
        matchButton.addActionListener(e -> showMatchingItems());

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 5)
        );

        actionPanel.setBackground(BACKGROUND);

        actionPanel.add(claimButton);
        actionPanel.add(returnButton);
        actionPanel.add(matchButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Load data into table
        loadItems();
    }

    // Creates styled buttons
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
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

    // Load all items into the table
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

    // Get selected item ID
    private Integer getSelectedItemId() {

        int selectedRow = itemTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item first."
            );

            return null;
        }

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

        if (item == null) {
            return;
        }

        if (!"FOUND".equalsIgnoreCase(item.getItemType())
                || !"FOUND".equalsIgnoreCase(item.getStatus())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only available Found Items can be claimed."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to claim this item?",
                "Confirm Claim",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        manager.claimItem(id);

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

        if (item == null) {
            return;
        }

        if (!"CLAIMED".equalsIgnoreCase(item.getStatus())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only claimed items can be marked as returned."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Mark this item as returned?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        manager.markAsReturned(id);

        if ("RETURNED".equalsIgnoreCase(item.getStatus())) {

            manager.saveAllItems();

            JOptionPane.showMessageDialog(
                    this,
                    "Item returned successfully!"
            );

            loadItems();
        }
    }

    // Find possible matching items
    // Displays possible matching items in a styled window
    private void showMatchingItems() {

        Integer id = getSelectedItemId();

        if (id == null) {
            return;
        }

        Item selectedItem = manager.findItemById(id);

        if (selectedItem == null) {
            return;
        }

        // Matching is available for Lost Items only
        if (!"LOST".equalsIgnoreCase(selectedItem.getItemType())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a Lost Item to find matching items."
            );

            return;
        }

        // Find possible matches
        ArrayList<Item> matches =
                manager.findMatchingItems(selectedItem);

        if (matches.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No matching Found Items were found."
            );

            return;
        }

        // Create matching results window
        JFrame matchFrame = new JFrame("Matching Results");

        matchFrame.setSize(850, 450);
        matchFrame.setLocationRelativeTo(this);
        matchFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        matchFrame.setLayout(new BorderLayout());

        Color darkBlue = new Color(24, 40, 75);
        Color background = new Color(244, 247, 252);

        // Header section
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(darkBlue);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JLabel title = new JLabel("Possible Matching Items");

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Possible matches for your lost item: "
                        + selectedItem.getName()
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(220, 230, 245));

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // Table columns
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

        matchTable.setRowHeight(32);
        matchTable.setFont(new Font("Arial", Font.PLAIN, 13));
        matchTable.setFillsViewportHeight(true);
        matchTable.setGridColor(new Color(225, 230, 240));

        // Style table header
        matchTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        matchTable.getTableHeader().setBackground(darkBlue);
        matchTable.getTableHeader().setForeground(Color.WHITE);

        matchTable.getTableHeader().setPreferredSize(
                new Dimension(100, 38)
        );

        // Matching count
        JLabel resultCount = new JLabel(
                "  " + matches.size() + " possible matching item(s) found."
        );

        resultCount.setFont(new Font("Arial", Font.BOLD, 13));
        resultCount.setForeground(darkBlue);
        resultCount.setBorder(new EmptyBorder(12, 15, 12, 15));

        // Main content
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(background);
        content.setBorder(new EmptyBorder(20, 25, 15, 25));

        content.add(new JScrollPane(matchTable), BorderLayout.CENTER);

        // Close button
        JButton closeButton = new JButton("Close");

        closeButton.setFont(new Font("Arial", Font.BOLD, 13));
        closeButton.setBackground(darkBlue);
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setPreferredSize(new Dimension(110, 38));

        closeButton.addActionListener(e -> matchFrame.dispose());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.setBackground(background);
        buttonPanel.add(closeButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(background);
        bottomPanel.add(resultCount, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        // Add components to window
        matchFrame.add(header, BorderLayout.NORTH);
        matchFrame.add(content, BorderLayout.CENTER);
        matchFrame.add(bottomPanel, BorderLayout.SOUTH);

        matchFrame.setVisible(true);
    }

}
