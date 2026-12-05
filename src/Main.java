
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
                        item.getName() + " - " + item.getItemType()
                );
            }
        }
        // Test lost and found matching
        System.out.println("\nMatching items for Wallet:");

        FoundItem matchingFound = new FoundItem(
                3, "Wallet", "Personal",
                "Brown leather wallet", "Cafeteria",
                "2026-12-04", "01900000000", "FOUND"
        );

        manager.addItem(matchingFound);

        ArrayList<Item> matches =
                manager.findMatchingItems(lost);

        if (matches.isEmpty()) {
            System.out.println("No matching items found.");
        } else {
            for (Item item : matches) {
                System.out.println(
                        "Possible Match: " + item.getName()
                                + " - " + item.getItemType()
                );
            }
        }
        // Test claim item functionality
        System.out.println("\nTesting Claim Functionality:");

        manager.claimItem(3);

        // Display updated item status
        Item claimedItem = manager.findItemById(3);

        if (claimedItem != null) {
            System.out.println(
                    "Updated Status: " + claimedItem.getStatus()
            );
        }
        // Test return item functionality
        System.out.println("\nTesting Return Functionality:");

        manager.markAsReturned(3);

        Item returnedItem = manager.findItemById(3);

        if (returnedItem != null) {
            System.out.println(
                    "Updated Status: " + returnedItem.getStatus()
            );
        }
        // Test file handling functionality
        System.out.println("\nTesting File Handling:");

        // Save all items
        manager.saveAllItems();

        // Create a new manager to test loading
        ItemManager newManager = new ItemManager();

        // Load saved items
        newManager.loadAllItems();

        // Display loaded items
        System.out.println("\nItems Loaded From File:");
        newManager.displayItems();
    }

}
