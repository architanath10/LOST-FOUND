
import service.ItemManager;
import ui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // Create manager and load previously saved items
        ItemManager manager = new ItemManager();
        manager.loadAllItems();

        // Launch the GUI
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);
        });
    }
}

