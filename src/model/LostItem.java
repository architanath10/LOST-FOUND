
package model;

public class LostItem extends Item {

    public LostItem(int id, String name, String category,
                    String description, String location,
                    String date, String contactNumber,
                    String status) {

        super(id, name, category, description,
                location, date, contactNumber, status);
    }

    @Override
    public String getItemType() {
        return "LOST";
    }
}

