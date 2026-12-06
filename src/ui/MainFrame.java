
package ui;

import javax.swing.*;
import java.awt.*;
import service.ItemManager;

public class MainFrame extends JFrame {

    // Shared ItemManager for the application
    private ItemManager manager;

    public MainFrame(ItemManager manager) {

        this.manager = manager;

        setTitle("Lost & Found Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel(
                "Lost & Found Management System",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 26));
        add(heading, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(
                new GridLayout(2, 2, 20, 20)
        );

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(80, 100, 80, 100)
        );

        JButton lostButton = new JButton("Report Lost Item");
        JButton foundButton = new JButton("Report Found Item");
        JButton viewButton = new JButton("View All Items");
        JButton searchButton = new JButton("Search Items");

        // Open the Lost Item form
        lostButton.addActionListener(e -> {
            new ReportItemForm(manager, "LOST").setVisible(true);
        });

        // Open the Found Item form
        foundButton.addActionListener(e -> {
            new ReportItemForm(manager, "FOUND").setVisible(true);
        });
        // Open the All Items table
        viewButton.addActionListener(e -> {
            new ItemListFrame(manager).setVisible(true);
        });

        buttonPanel.add(lostButton);
        buttonPanel.add(foundButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(searchButton);

        add(buttonPanel, BorderLayout.CENTER);
    }
}
