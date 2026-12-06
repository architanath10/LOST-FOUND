
package service;

import model.Item;
import storage.FileManager;
import java.util.ArrayList;

public class ItemManager {

    private ArrayList<Item> items = new ArrayList<>();

    // Add a new item
    public void addItem(Item item) {
        items.add(item);
        System.out.println("Item added successfully!");
    }

    // Display all items
    public void displayItems() {

        if (items.isEmpty()) {
            System.out.println("No items available.");
            return;
        }

        for (Item item : items) {
            System.out.println("ID: " + item.getId());
            System.out.println("Name: " + item.getName());
            System.out.println("Type: " + item.getItemType());
            System.out.println("Location: " + item.getLocation());
            System.out.println("----------------------");
        }
    }

    // Find item by ID
    public Item findItemById(int id) {

        for (Item item : items) {
            if (item.getId() == id) {
                return item;
            }
        }

        return null;
    }

    // Search items by name
    public ArrayList<Item> searchByName(String name) {

        ArrayList<Item> results = new ArrayList<>();

        for (Item item : items) {

            if (item.getName().toLowerCase()
                    .contains(name.toLowerCase())) {

                results.add(item);
            }
        }

        return results;
    }
    // Finds possible matches for a lost or found item
    public ArrayList<Item> findMatchingItems(Item target) {

        ArrayList<Item> matches = new ArrayList<>();

        for (Item item : items) {

            // Skip the same item
            if (item.getId() == target.getId()) {
                continue;
            }

            // Check if the items have opposite types
            if (!item.getItemType().equals(target.getItemType())) {

                // Compare item names without considering uppercase/lowercase
                String name1 = item.getName().toLowerCase();
                String name2 = target.getName().toLowerCase();

                if (name1.contains(name2) || name2.contains(name1)) {
                    matches.add(item);
                }
            }
        }

        return matches;
    }
    // Allows a user to claim a found item
    public boolean claimItem(int id) {

        Item item = findItemById(id);

        if (item == null) {
            System.out.println("Item not found.");
            return false;
        }

        if (!item.getItemType().equals("FOUND")) {
            System.out.println("Only found items can be claimed.");
            return false;
        }

        if (!item.getStatus().equals("FOUND")) {
            System.out.println("Item is not available for claiming.");
            return false;
        }

        item.setStatus("CLAIMED");

        System.out.println("Item claimed successfully!");
        return true;
    }
    // Marks a claimed item as returned
    public boolean markAsReturned(int id) {

        Item item = findItemById(id);

        if (item == null) {
            System.out.println("Item not found.");
            return false;
        }

        if (!item.getStatus().equals("CLAIMED")) {
            System.out.println("Item must be claimed first.");
            return false;
        }

        item.setStatus("RETURNED");

        System.out.println("Item returned successfully!");
        return true;
    }

    // Saves all items into a file
    public void saveAllItems() {

        FileManager fileManager = new FileManager();

        fileManager.saveItems(items);
    }

    // Loads items from a file
    public void loadAllItems() {

        FileManager fileManager = new FileManager();

        items.clear();

        items.addAll(fileManager.loadItems());
    }
    // Generates a new ID for the next item
    public int getNextId() {
        int maxId = 0;

        for (Item item : items) {
            if (item.getId() > maxId) {
                maxId = item.getId();
            }
        }

        return maxId + 1;
    }
    // Returns all items for displaying in the table
    public ArrayList<Item> getAllItems() {
        return new ArrayList<>(items);
    }
}

