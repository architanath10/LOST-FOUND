
import model.Item;
import model.LostItem;
import model.FoundItem;
import service.ItemManager;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {

        ItemManager manager = new ItemManager();

        Item lost = new LostItem(
                1, "Wallet", "Personal",
                "Black leather wallet", "Library",
                "2026-12-02", "01700000000", "LOST"
        );

        Item found = new FoundItem(
                2, "Mobile Phone", "Electronics",
                "Samsung phone", "Cafeteria",
                "2026-12-02", "01800000000", "FOUND"
        );

        manager.addItem(lost);
        manager.addItem(found);

        System.out.println("\nAll Items:");
        manager.displayItems();

        System.out.println("\nSearching for Item ID 1:");
        Item result = manager.findItemById(1);

        if (result != null) {
            System.out.println("Item found: " + result.getName());
        } else {
            System.out.println("Item not found.");
        }

        System.out.println("\nSearching for 'mob':");

        ArrayList<Item> searchResults =
                manager.searchByName("mob");

        if (searchResults.isEmpty()) {
            System.out.println("No matching items found.");
        } else {
            for (Item item : searchResults) {
                System.out.println(
                        item.getName() + " - " +
                                item.getItemType()
                );
            }
        }

    }

}
