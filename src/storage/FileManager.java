
package storage;

import model.Item;
import model.LostItem;
import model.FoundItem;

import java.io.*;
import java.util.ArrayList;

public class FileManager {

    private static final String FILE_NAME = "items.txt";

    // Saves all items into a file
    public void saveItems(ArrayList<Item> items) {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (Item item : items) {

                writer.write(
                        item.getId() + "," +
                                item.getItemType() + "," +
                                item.getName() + "," +
                                item.getCategory() + "," +
                                item.getDescription() + "," +
                                item.getLocation() + "," +
                                item.getDate() + "," +
                                item.getContactNumber() + "," +
                                item.getStatus()
                );

                writer.newLine();
            }

            System.out.println("Items saved successfully!");

        } catch (IOException e) {
            System.out.println("Error saving items: " + e.getMessage());
        }
    }

    // Loads all items from a file
    public ArrayList<Item> loadItems() {

        ArrayList<Item> items = new ArrayList<>();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return items;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                int id = Integer.parseInt(data[0]);

                Item item;

                if (data[1].equals("LOST")) {

                    item = new LostItem(
                            id, data[2], data[3], data[4],
                            data[5], data[6], data[7], data[8]
                    );

                } else {

                    item = new FoundItem(
                            id, data[2], data[3], data[4],
                            data[5], data[6], data[7], data[8]
                    );
                }

                items.add(item);
            }

            System.out.println("Items loaded successfully!");

        } catch (IOException | NumberFormatException |
                 ArrayIndexOutOfBoundsException e) {

            System.out.println("Error loading items: " + e.getMessage());
        }

        return items;
    }
}

