package app;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EventRepository {
    public void insert(Event e) throws SQLException
    {
        String sql = "INSERT INTO events(client_id, type, honoree_name, event_date, location, "
                + "guests, budget, status, age, school) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            fill(ps, e);
            ps.executeUpdate();
        }
    }

    public void update(Event e) throws SQLException
    {
        String sql = "UPDATE events SET client_id=?, type=?, honoree_name=?, event_date=?, location=?, "
                + "guests=?, budget=?, status=?, age=?, school=? WHERE id=?";
        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            fill(ps, e);
            ps.setInt(11, e.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException
    {
        try (Connection con = Connect.getConnection())
        {
            // първо махаме услугите към събитието, после самото събитие
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM event_services WHERE event_id=?"))
            {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM events WHERE id=?"))
            {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }

    public List<Event> findAll() throws SQLException
    {
        return search("", "");
    }

    
    public List<Event> search(String text, String type) throws SQLException
    {
        String sql = "SELECT e.*, c.first_name || ' ' || c.last_name AS client_name "
                + "FROM events e LEFT JOIN clients c ON e.client_id = c.id "
                + "WHERE e.honoree_name LIKE ? AND (? = '' OR e.type = ?) "
                + "ORDER BY e.event_date";
        List<Event> list = new ArrayList<>();
        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, "%" + text + "%");
            ps.setString(2, type);
            ps.setString(3, type);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    String d = rs.getString("event_date");
                    int age = rs.getInt("age");
                    Integer ageValue = rs.wasNull() ? null : age;
                    list.add(new Event(rs.getInt("id"), rs.getInt("client_id"),
                            rs.getString("client_name"), rs.getString("type"),
                            rs.getString("honoree_name"),
                            d == null || d.isBlank() ? null : LocalDate.parse(d),
                            rs.getString("location"), rs.getInt("guests"),
                            rs.getDouble("budget"), rs.getString("status"),
                            ageValue, rs.getString("school")));
                }
            }
        }
        return list;
    }

    private void fill(PreparedStatement ps, Event e) throws SQLException
    {
        ps.setInt(1, e.getClientId());
        ps.setString(2, e.getType());
        ps.setString(3, e.getHonoreeName());
        ps.setString(4, e.getDate().toString());   
        ps.setString(5, e.getLocation());
        ps.setInt(6, e.getGuests());
        ps.setDouble(7, e.getBudget());
        ps.setString(8, e.getStatus());
        if (e.getAge() == null)
        {
            ps.setNull(9, Types.INTEGER);
        } else
        {
            ps.setInt(9, e.getAge());
        }
        ps.setString(10, e.getSchool());
    }
}
