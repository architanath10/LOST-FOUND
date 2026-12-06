
import service.ItemManager;
import ui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // Create the ItemManager
        ItemManager manager = new ItemManager();

        // Load previously saved items
        manager.loadAllItems();

        // Launch the GUI Dashboard
        SwingUtilities.invokeLater(() -> {

            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);

        });
    }
}
