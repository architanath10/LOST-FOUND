package model;

public abstract class Item {

    // Status values used across the application
    public static final String STATUS_LOST = "LOST";
    public static final String STATUS_FOUND = "FOUND";
    public static final String STATUS_CLAIMED = "CLAIMED";
    public static final String STATUS_RETURNED = "RETURNED";
    public static final String STATUS_RESOLVED = "RESOLVED";
    
    private int id;
    private String name;
    private String category;
    private String description;
    private String location;
    private String date;
    private String contactNumber;
    private String status;

    public Item(int id, String name, String category,
                String description, String location,
                String date, String contactNumber,
                String status) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.contactNumber = contactNumber;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public abstract String getItemType();
}
