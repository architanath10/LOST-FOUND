
import service.ItemManager;
import ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;

public class Main {

    public static void main(String[] args) {

        // Create one shared ItemManager for the whole application
        ItemManager manager = new ItemManager();

        // Load previously saved items
        manager.loadAllItems();

        // Launch the GUI Dashboard
        SwingUtilities.invokeLater(() -> {

            styleDialogs();

            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);

            // Tell the user if the data file had problems
            if (!manager.getLoadWarning().isEmpty()) {

                JOptionPane.showMessageDialog(
                        frame,
                        manager.getLoadWarning(),
                        "Data File Warning",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });
    }

    // Gives all message dialogs the same fonts and colors as the application
    private static void styleDialogs() {

        UIManager.put("OptionPane.messageFont",
                new FontUIResource(new Font("Arial", Font.PLAIN, 14)));

        UIManager.put("OptionPane.buttonFont",
                new FontUIResource(new Font("Arial", Font.BOLD, 13)));

        UIManager.put("OptionPane.messageForeground",
                new Color(45, 55, 72));
    }
}