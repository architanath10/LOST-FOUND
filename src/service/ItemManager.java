
package service;

import model.Item;
import storage.FileManager;

import java.util.ArrayList;
import java.util.Locale;

public class ItemManager {

    // Names shorter than this must match exactly (avoids false matches)
    private static final int MIN_PARTIAL_MATCH_LENGTH = 3;

    private final ArrayList<Item> items = new ArrayList<>();
    private final FileManager fileManager;

    private String loadWarning = "";

    public ItemManager() {
        this(new FileManager());
    }

    // Allows a different FileManager (used for testing)
    public ItemManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    // Add a new item (returns false for null items or duplicate IDs)
    public boolean addItem(Item item) {

        if (item == null || findItemById(item.getId()) != null) {
            return false;
        }

        items.add(item);
        return true;
    }

    // Display all items (console version)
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

        if (name == null) {
            return results;
        }

        String keyword = name.trim().toLowerCase(Locale.ROOT);

        for (Item item : items) {

            if (item.getName().toLowerCase(Locale.ROOT).contains(keyword)) {
                results.add(item);
            }
        }

        return results;
    }

    public ArrayList<Item> findMatchingItems(Item target) {

        ArrayList<Item> exactMatches = new ArrayList<>();
        ArrayList<Item> partialMatches = new ArrayList<>();

        if (target == null || !isOpen(target)) {
            return exactMatches;
        }

        String targetName = normalize(target.getName());

        if (targetName.isEmpty()) {
            return exactMatches;
        }

        for (Item item : items) {

            // Skip the same item
            if (item.getId() == target.getId()) {
                continue;
            }

            // Only opposite types can match
            if (item.getItemType().equals(target.getItemType())) {
                continue;
            }

            // Ignore claimed / returned / resolved items
            if (!isOpen(item)) {
                continue;
            }

            String itemName = normalize(item.getName());

            if (itemName.equals(targetName)) {

                exactMatches.add(item);

            } else if (itemName.length() >= MIN_PARTIAL_MATCH_LENGTH
                    && targetName.length() >= MIN_PARTIAL_MATCH_LENGTH
                    && (itemName.contains(targetName)
                    || targetName.contains(itemName))) {

                partialMatches.add(item);
            }
        }

        exactMatches.addAll(partialMatches);

        return exactMatches;
    }

    // An open item is a lost item still LOST, or a found item still FOUND
    private boolean isOpen(Item item) {

        return item.getStatus().equals(Item.STATUS_LOST)
                || item.getStatus().equals(Item.STATUS_FOUND);
    }

    // Lower case, trimmed, single spaces
    private String normalize(String text) {

        if (text == null) {
            return "";
        }

        return text.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    // Allows a user to claim a found item (FOUND -> CLAIMED)
    public boolean claimItem(int id) {

        Item item = findItemById(id);

        if (item == null) {
            return false;
        }

        if (!item.getItemType().equals("FOUND")) {
            return false;
        }

        if (!item.getStatus().equals(Item.STATUS_FOUND)) {
            return false;
        }

        item.setStatus(Item.STATUS_CLAIMED);
        return true;
    }

    // Marks a claimed item as returned (CLAIMED -> RETURNED)
    public boolean markAsReturned(int id) {

        Item item = findItemById(id);

        if (item == null) {
            return false;
        }

        if (!item.getStatus().equals(Item.STATUS_CLAIMED)) {
            return false;
        }

        item.setStatus(Item.STATUS_RETURNED);
        return true;
    }

    // Closes a lost item once the owner has recovered it (LOST -> RESOLVED)
    public boolean resolveLostItem(int id) {

        Item item = findItemById(id);

        if (item == null) {
            return false;
        }

        if (!item.getItemType().equals("LOST")) {
            return false;
        }

        if (!item.getStatus().equals(Item.STATUS_LOST)) {
            return false;
        }

        item.setStatus(Item.STATUS_RESOLVED);
        return true;
    }

    // Saves all items into a file (returns false if saving failed)
    public boolean saveAllItems() {
        return fileManager.saveItems(items);
    }

    // Loads items from a file
    public void loadAllItems() {

        items.clear();
        items.addAll(fileManager.loadItems());

        loadWarning = "";

        if (!fileManager.getLastError().isEmpty()) {

            loadWarning = fileManager.getLastError()
                    + "\nA copy of the file was kept as items.txt.bak.";

        } else if (fileManager.getSkippedRecords() > 0) {

            loadWarning = fileManager.getSkippedRecords()
                    + " damaged record(s) in items.txt were skipped.\n"
                    + "The original file was kept as items.txt.bak.";
        }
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

    // Message to show the user if the data file had problems (may be empty)
    public String getLoadWarning() {
        return loadWarning;
    }

    // Error message of the last save/load (may be empty)
    public String getLastError() {
        return fileManager.getLastError();
    }
}