
package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import model.Item;
import service.ItemManager;

public class MainFrame extends JFrame {

    private ItemManager manager;
    private ItemListFrame itemListFrame;
    private JLabel footer;

    // Application colors
    private final Color DARK_BLUE = new Color(24, 40, 75);
    private final Color ACCENT_BLUE = new Color(47, 107, 255);
    private final Color BACKGROUND = new Color(244, 247, 252);
    private final Color TEXT_COLOR = new Color(45, 55, 72);

    public MainFrame(ItemManager manager) {

        this.manager = manager;

        setTitle("Lost & Found Management System");
        setSize(950, 650);
        setMinimumSize(new Dimension(800, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        // Create the top header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(DARK_BLUE);
        header.setBorder(
                new EmptyBorder(30, 40, 30, 40)
        );

        JLabel title = new JLabel("Campus Lost & Found");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "A simple way to report and track lost belongings."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(new Color(220, 230, 245));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(10));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // Main content panel
        JPanel content = new JPanel(new BorderLayout(15, 20));
        content.setBackground(BACKGROUND);
        content.setBorder(
                new EmptyBorder(30, 40, 25, 40)
        );

        JLabel sectionTitle = new JLabel(
                "What would you like to do?"
        );

        sectionTitle.setFont(
                new Font("Arial", Font.BOLD, 22)
        );
        sectionTitle.setForeground(TEXT_COLOR);

        // Feature cards: two cards on top, one card of the SAME size centered below.
        // A 4-column grid is used: each top card spans 2 columns,
        // and the bottom card spans the 2 middle columns (so it is centered).
        JPanel cardsPanel = new JPanel(new GridBagLayout());
        cardsPanel.setBackground(BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Top-left: Report Lost
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        cardsPanel.add(createFeatureCard(
                "Report Lost Item",
                "Report an item that you have lost on campus.",
                "Report Lost",
                () -> new ReportItemForm(manager, "LOST").setVisible(true)
        ), gbc);

        // Top-right: Report Found
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        cardsPanel.add(createFeatureCard(
                "Report Found Item",
                "Report an item that you have found on campus.",
                "Report Found",
                () -> new ReportItemForm(manager, "FOUND").setVisible(true)
        ), gbc);

        // Bottom-center: View & Search (same size as the top cards)
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        cardsPanel.add(createFeatureCard(
                "View & Search Items",
                "Browse and search all reported items.",
                "View Items",
                () -> openItemList()
        ), gbc);

        // Invisible fillers: force the 4 columns to be exactly equal width
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        for (int col = 0; col < 4; col++) {
            gbc.gridx = col;
            cardsPanel.add(Box.createHorizontalStrut(0), gbc);
        }

        content.add(sectionTitle, BorderLayout.NORTH);
        content.add(cardsPanel, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        // Footer
        footer = new JLabel();

        footer.setFont(new Font("Arial", Font.PLAIN, 12));
        footer.setForeground(Color.GRAY);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        footer.setBorder(
                new EmptyBorder(10, 10, 18, 10)
        );

        add(footer, BorderLayout.SOUTH);

        updateFooter();

        // Refresh the footer when this window is used again,
        // and make sure the data is saved when the application closes
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowActivated(WindowEvent e) {
                updateFooter();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                manager.saveAllItems();
            }
        });
    }
        // Shows the item list window (one window is reused)
    private void openItemList() {

        if (itemListFrame == null || !itemListFrame.isDisplayable()) {

            itemListFrame = new ItemListFrame(manager);
            itemListFrame.setVisible(true);

        } else {

            itemListFrame.refresh();
            itemListFrame.setState(Frame.NORMAL);
            itemListFrame.toFront();
        }
    }

    // Shows how many items are stored
    private void updateFooter() {

        int lost = 0;
        int found = 0;

        for (Item item : manager.getAllItems()) {

            if ("LOST".equals(item.getItemType())) {
                lost++;
            } else {
                found++;
            }
        }

        footer.setText(
                "Lost & Found Management System | University Campus"
                        + "   |   Reports: " + (lost + found)
                        + " (Lost: " + lost + ", Found: " + found + ")"
        );
    }

    // Creates a reusable feature card
    private JPanel createFeatureCard(
            String heading,
            String description,
            String buttonText,
            Runnable action
    ) {

        JPanel card = new JPanel(new BorderLayout(10, 15));

        card.setBackground(Color.WHITE);

        // Same preferred size for every card
        card.setPreferredSize(new Dimension(400, 200));

        card.setBorder(
                new CompoundBorder(
                        new LineBorder(new Color(225, 230, 240), 1, true),
                        new EmptyBorder(20, 20, 20, 20)
                )
        );

        JLabel cardTitle = new JLabel(heading);
        cardTitle.setFont(
                new Font("Arial", Font.BOLD, 19)
        );
        cardTitle.setForeground(TEXT_COLOR);

        JLabel cardDescription = new JLabel(
                "<html><div style='width:260px;'>"
                        + description +
                        "</div></html>"
        );

        cardDescription.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );
        cardDescription.setForeground(Color.DARK_GRAY);

        JButton actionButton = new JButton(buttonText);

        actionButton.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        actionButton.setBackground(ACCENT_BLUE);
        actionButton.setForeground(Color.WHITE);
        actionButton.setFocusPainted(false);
        actionButton.setBorderPainted(false);
        actionButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        actionButton.setPreferredSize(
                new Dimension(130, 38)
        );

        actionButton.addActionListener(e -> action.run());

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(Color.WHITE);

        textPanel.add(cardTitle);
        textPanel.add(Box.createVerticalStrut(12));
        textPanel.add(cardDescription);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(actionButton, BorderLayout.SOUTH);

        return card;
    }
}