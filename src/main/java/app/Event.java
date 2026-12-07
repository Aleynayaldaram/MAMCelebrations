
package app;

import java.time.LocalDate;

public class Event {
    private int id;
    private int clientId;
    private String clientName;   
    private String type;
    private String honoreeName;
    private LocalDate date;
    private String location;
    private int guests;
    private double budget;
    private String status;
    private Integer age;         
    private String school;       

    public Event(int id, int clientId, String clientName, String type, String honoreeName,
                 LocalDate date, String location, int guests, double budget,
                 String status, Integer age, String school)
    {
        this.id = id;
        this.clientId = clientId;
        this.clientName = clientName;
        this.type = type;
        this.honoreeName = honoreeName;
        this.date = date;
        this.location = location;
        this.guests = guests;
        this.budget = budget;
        this.status = status;
        this.age = age;
        this.school = school;
    }

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public String getClientName() { return clientName; }
    public String getType() { return type; }
    public String getHonoreeName() { return honoreeName; }
    public LocalDate getDate() { return date; }
    public String getLocation() { return location; }
    public int getGuests() { return guests; }
    public double getBudget() { return budget; }
    public String getStatus() { return status; }
    public Integer getAge() { return age; }
    public String getSchool() { return school; }

    @Override
    public String toString()
    {
        return type + " - " + honoreeName;
    }
}
