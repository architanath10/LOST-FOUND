
package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
    private JLabel countLabel;

    private final Color DARK_BLUE = new Color(24, 40, 75);
    private final Color ACCENT_BLUE = new Color(47, 107, 255);
    private final Color BACKGROUND = new Color(244, 247, 252);
    private final Color TEXT_COLOR = new Color(45, 55, 72);

    public ItemListFrame(ItemManager manager) {

        this.manager = manager;

        setTitle("All Lost & Found Items");
        setSize(1150, 600);
        setMinimumSize(new Dimension(1000, 500));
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
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setToolTipText(
                "Search by name, location, category, type (Lost/Found) or status"
        );

        JButton searchButton = createButton("Search", ACCENT_BLUE);
        JButton clearButton = createButton("Clear", new Color(100, 116, 139));
        JButton refreshButton = createButton("Refresh", DARK_BLUE);

        searchButton.addActionListener(e -> filterItems());

        searchField.addActionListener(e -> filterItems());

        clearButton.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
            updateCountLabel();
            searchField.requestFocusInWindow();
        });

        refreshButton.addActionListener(e -> loadItems());

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 13));
        searchLabel.setForeground(TEXT_COLOR);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        searchPanel.setBackground(BACKGROUND);

        searchPanel.add(searchLabel);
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
                createStatusRenderer()
        );

        // Double-click a row to see all details
        itemTable.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2
                        && itemTable.getSelectedRow() != -1) {
                    showSelectedItemDetails();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235))
        );

        // Shows the number of items / "no results" message
        countLabel = new JLabel(" ");
        countLabel.setFont(new Font("Arial", Font.BOLD, 13));
        countLabel.setForeground(Color.GRAY);
        countLabel.setBorder(new EmptyBorder(8, 2, 0, 2));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(BACKGROUND);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.add(countLabel, BorderLayout.SOUTH);

        // Update the message whenever the filter changes
        sorter.addRowSorterListener(e -> updateCountLabel());

        // Action buttons
        JButton claimButton = createButton(
                "Claim Selected Item", new Color(22, 130, 70)
        );

        JButton returnButton = createButton(
                "Mark as Returned", new Color(47, 107, 255)
        );

        JButton resolveButton = createButton(
                "Resolve Lost Item", new Color(13, 128, 120)
        );

        JButton matchButton = createButton(
                "Find Matching Items", new Color(125, 75, 190)
        );

        JButton detailsButton = createButton(
                "View Details", new Color(100, 116, 139)
        );

        claimButton.addActionListener(e -> claimSelectedItem());
        returnButton.addActionListener(e -> returnSelectedItem());
        resolveButton.addActionListener(e -> resolveSelectedItem());
        matchButton.addActionListener(e -> showMatchingItems());
        detailsButton.addActionListener(e -> showSelectedItemDetails());

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 5)
        );

        actionPanel.setBackground(BACKGROUND);

        actionPanel.add(claimButton);
        actionPanel.add(returnButton);
        actionPanel.add(resolveButton);
        actionPanel.add(matchButton);
        actionPanel.add(detailsButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Load data into table
        loadItems();

        // Always show the latest data when this window is used again
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowActivated(WindowEvent e) {
                loadItems();
            }
        });
    }

    // Creates styled buttons
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(
                Math.max(button.getPreferredSize().width + 10, 90), 36
        ));

        return button;
    }

    // Creates the colored renderer used for the Status column
    private DefaultTableCellRenderer createStatusRenderer() {

        return new DefaultTableCellRenderer() {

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

                    String status = value == null ? "" : value.toString();

                    if (status.equalsIgnoreCase(Item.STATUS_FOUND)) {
                        cell.setForeground(new Color(22, 130, 70));

                    } else if (status.equalsIgnoreCase(Item.STATUS_CLAIMED)) {
                        cell.setForeground(new Color(210, 130, 20));

                    } else if (status.equalsIgnoreCase(Item.STATUS_RETURNED)) {
                        cell.setForeground(new Color(47, 107, 255));

                    } else if (status.equalsIgnoreCase(Item.STATUS_RESOLVED)) {
                        cell.setForeground(new Color(13, 128, 120));

                    } else {
                        cell.setForeground(new Color(190, 55, 55));
                    }

                } else {
                    cell.setForeground(table.getSelectionForeground());
                }

                setHorizontalAlignment(SwingConstants.CENTER);
                return cell;
            }
        };
    }

    // Shows a message dialog with a title and icon
    private void showMessage(String message, String title, int messageType) {

        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    // Public: reload the table from the shared item list
    public void refresh() {
        loadItems();
    }

    // Public: put the cursor in the search box
    public void focusSearch() {
        searchField.requestFocusInWindow();
        searchField.selectAll();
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

        updateCountLabel();
    }

    // Updates the "N items" / "No items match" message
    private void updateCountLabel() {

        if (countLabel == null) {
            return;
        }

        int total = tableModel.getRowCount();
        int shown = itemTable.getRowCount();

        if (total == 0) {

            countLabel.setText("No items have been reported yet.");
            countLabel.setForeground(Color.GRAY);

        } else if (shown == 0) {

            countLabel.setText(
                    "No items match your search. Click Clear to see all items."
            );
            countLabel.setForeground(new Color(190, 55, 55));

        } else if (shown == total) {

            countLabel.setText(total + " item(s)");
            countLabel.setForeground(Color.GRAY);

        } else {

            countLabel.setText(
                    "Showing " + shown + " of " + total + " item(s)"
            );
            countLabel.setForeground(Color.GRAY);
        }
    }

    // Load all items into the table (keeps the selected row)
    private void loadItems() {

        Integer selectedId = getSelectedItemIdQuietly();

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

        updateCountLabel();

        if (selectedId != null) {
            selectRowById(selectedId);
        }
    }

    // Selects the table row that has the given item ID
    private void selectRowById(int id) {

        for (int modelRow = 0; modelRow < tableModel.getRowCount(); modelRow++) {

            if (Integer.parseInt(tableModel.getValueAt(modelRow, 0).toString()) == id) {

                int viewRow = itemTable.convertRowIndexToView(modelRow);

                if (viewRow >= 0) {
                    itemTable.setRowSelectionInterval(viewRow, viewRow);
                }

                return;
            }
        }
    }

    // Get the selected item ID without showing any message
    private Integer getSelectedItemIdQuietly() {

        int selectedRow = itemTable.getSelectedRow();

        if (selectedRow == -1) {
            return null;
        }

        int modelRow = itemTable.convertRowIndexToModel(selectedRow);

        return Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString()
        );
    }

    // Get selected item ID (asks the user to select a row if none)
    private Integer getSelectedItemId() {

        Integer id = getSelectedItemIdQuietly();

        if (id == null) {

            showMessage(
                    "Please select an item from the table first.",
                    "No Item Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

        return id;
    }

    // Saves the data and shows an error if saving fails
    private boolean saveData() {

        if (manager.saveAllItems()) {
            return true;
        }

        showMessage(
                "The change was made, but it could not be saved to the file.\n"
                        + manager.getLastError(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE
        );

        return false;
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

        if (!"FOUND".equalsIgnoreCase(item.getItemType())) {

            showMessage(
                    "Only Found items can be claimed.\n"
                            + "Lost items cannot be claimed.",
                    "Cannot Claim",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!Item.STATUS_FOUND.equalsIgnoreCase(item.getStatus())) {

            showMessage(
                    "This item is already " + item.getStatus()
                            + " and is not available for claiming.",
                    "Cannot Claim",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to claim \"" + item.getName()
                        + "\" (ID " + item.getId() + ")?",
                "Confirm Claim",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        if (manager.claimItem(id)) {

            saveData();

            showMessage(
                    "Item claimed successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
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

        if (!Item.STATUS_CLAIMED.equalsIgnoreCase(item.getStatus())) {

            showMessage(
                    "Only claimed items can be marked as returned.\n"
                            + "This item's status is " + item.getStatus() + ".",
                    "Cannot Mark as Returned",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Mark \"" + item.getName() + "\" (ID " + item.getId()
                        + ") as returned?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        if (manager.markAsReturned(id)) {

            saveData();

            showMessage(
                    "Item returned successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadItems();
        }
    }

    // Close a lost item after the owner has recovered it
    private void resolveSelectedItem() {

        Integer id = getSelectedItemId();

        if (id == null) {
            return;
        }

        Item item = manager.findItemById(id);

        if (item == null) {
            return;
        }

        if (!"LOST".equalsIgnoreCase(item.getItemType())) {

            showMessage(
                    "Only Lost items can be resolved.\n"
                            + "For Found items use Claim and Mark as Returned.",
                    "Cannot Resolve",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!Item.STATUS_LOST.equalsIgnoreCase(item.getStatus())) {

            showMessage(
                    "This lost item is already " + item.getStatus() + ".",
                    "Cannot Resolve",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Has \"" + item.getName() + "\" (ID " + item.getId()
                        + ") been recovered by its owner?\n"
                        + "It will be marked as RESOLVED.",
                "Confirm Resolve",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        if (manager.resolveLostItem(id)) {

            saveData();

            showMessage(
                    "Lost item marked as resolved!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadItems();
        }
    }

    // Shows all details of the selected item
    private void showSelectedItemDetails() {

        Integer id = getSelectedItemId();

        if (id == null) {
            return;
        }

        Item item = manager.findItemById(id);

        if (item == null) {
            return;
        }

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;

        String[] labels = {
                "ID:", "Type:", "Name:", "Category:",
                "Location:", "Date:", "Contact:", "Status:"
        };

        String[] values = {
                String.valueOf(item.getId()),
                item.getItemType(),
                item.getName(),
                item.getCategory(),
                item.getLocation(),
                item.getDate(),
                item.getContactNumber(),
                item.getStatus()
        };

        for (int i = 0; i < labels.length; i++) {

            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Arial", Font.BOLD, 13));
            label.setForeground(TEXT_COLOR);

            JLabel value = new JLabel(values[i]);
            value.setFont(new Font("Arial", Font.PLAIN, 13));
            value.setForeground(TEXT_COLOR);

            gbc.gridx = 0;
            gbc.gridy = i;
            panel.add(label, gbc);

            gbc.gridx = 1;
            panel.add(value, gbc);
        }

        // Description can be long, so it uses a scrollable text area
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 13));
        descLabel.setForeground(TEXT_COLOR);

        String descriptionText = item.getDescription().trim().isEmpty()
                ? "(no description)"
                : item.getDescription();

        JTextArea descArea = new JTextArea(descriptionText, 4, 26);
        descArea.setFont(new Font("Arial", Font.PLAIN, 13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBackground(BACKGROUND);

        gbc.gridx = 0;
        gbc.gridy = labels.length;
        panel.add(descLabel, gbc);

        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);

        JOptionPane.showMessageDialog(
                this,
                panel,
                "Item Details",
                JOptionPane.PLAIN_MESSAGE
        );
    }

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

            showMessage(
                    "Matching works for Lost items.\n"
                            + "Please select a Lost item to find matching Found items.",
                    "Select a Lost Item",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        // A resolved lost item no longer needs matching
        if (!Item.STATUS_LOST.equalsIgnoreCase(selectedItem.getStatus())) {

            showMessage(
                    "This lost item is already " + selectedItem.getStatus()
                            + ", so matching is not needed.",
                    "Matching Not Needed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        // Find possible matches
        ArrayList<Item> matches =
                manager.findMatchingItems(selectedItem);

        if (matches.isEmpty()) {

            showMessage(
                    "No matching Found items were found for \""
                            + selectedItem.getName() + "\".",
                    "No Matches",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        // Create matching results window
        JFrame matchFrame = new JFrame("Matching Results");

        matchFrame.setSize(900, 450);
        matchFrame.setMinimumSize(new Dimension(750, 380));
        matchFrame.setLocationRelativeTo(this);
        matchFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        matchFrame.setLayout(new BorderLayout());

        Color darkBlue = DARK_BLUE;
        Color background = BACKGROUND;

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
                "Location", "Date", "Contact", "Status"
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
                    item.getContactNumber(),
                    item.getStatus()
            };

            matchModel.addRow(row);
        }

        JTable matchTable = new JTable(matchModel);

        matchTable.setRowHeight(32);
        matchTable.setFont(new Font("Arial", Font.PLAIN, 13));
        matchTable.setFillsViewportHeight(true);
        matchTable.setGridColor(new Color(225, 230, 240));
        matchTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        matchTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        matchTable.getColumnModel().getColumn(6).setCellRenderer(
                createStatusRenderer()
        );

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
                matches.size() + " possible matching item(s) found. "
                        + "(Matching is based on the item name.)"
        );

        resultCount.setFont(new Font("Arial", Font.BOLD, 13));
        resultCount.setForeground(darkBlue);
        resultCount.setBorder(new EmptyBorder(12, 25, 12, 15));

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
        closeButton.setOpaque(true);
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(110, 38));

        closeButton.addActionListener(e -> matchFrame.dispose());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 8)
        );

        buttonPanel.setBackground(background);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 0, 15));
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