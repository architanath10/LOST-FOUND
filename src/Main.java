import model.Item;
import model.LostItem;
import model.FoundItem;

public class Main {
    public static void main(String[] args) {

        Item lost = new LostItem(
                1, "Wallet", "Personal",
                "Black leather wallet",
                "Library", "2026-12-02",
                "01700000000", "LOST"
        );

        Item found = new FoundItem(
                2, "Mobile Phone", "Electronics",
                "Samsung phone",
                "Cafeteria", "2026-12-02",
                "01800000000", "FOUND"
        );

        System.out.println("Item 1: " + lost.getItemType());
        System.out.println("Item 2: " + found.getItemType());
    }
}
