
package app;

public class Service {

    private int id;
    private String name;
    private String category;
    private double price;
    private String eventType;
    private String description;
    private String status;

    public Service(int id, String name, String category,
                   double price, String eventType,
                   String description, String status) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.eventType = eventType;
        this.description = description;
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

    public double getPrice() {
        return price;
    }

    public String getEventType() {
        return eventType;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return name;
    }
}
