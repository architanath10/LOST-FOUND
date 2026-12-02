
package model;

public class FoundItem extends Item {

    public FoundItem(int id, String name, String category,
                     String description, String location,
                     String date, String contactNumber,
                     String status) {

        super(id, name, category, description,
                location, date, contactNumber, status);
    }

    @Override
    public String getItemType() {
        return "FOUND";
    }
}

