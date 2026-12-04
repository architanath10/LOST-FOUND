
package service;

import model.Item;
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

}

