
package app;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceRepository {

    public void insert(Service s) throws SQLException {

        String sql = "INSERT INTO services "
                + "(name, category, price, event_type, description, status) "
                + "VALUES(?,?,?,?,?,?)";

        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            fill(ps, s);
            ps.executeUpdate();
        }
    }

    public void update(Service s) throws SQLException {

        String sql = "UPDATE services SET name=?, category=?, "
                + "price=?, event_type=?, description=?, status=? "
                + "WHERE id=?";

        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            fill(ps, s);
            ps.setInt(7, s.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {

        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM services WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Service> findAll() throws SQLException {
        return searchByName("");
    }

    public List<Service> searchByName(String text)
            throws SQLException {

        String sql = "SELECT * FROM services WHERE name LIKE ?";

        List<Service> list = new ArrayList<>();

        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + text + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    list.add(new Service(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getString("event_type"),
                            rs.getString("description"),
                            rs.getString("status")
                    ));
                }
            }
        }

        return list;
    }

    private void fill(PreparedStatement ps, Service s)
            throws SQLException {

        ps.setString(1, s.getName());
        ps.setString(2, s.getCategory());
        ps.setDouble(3, s.getPrice());
        ps.setString(4, s.getEventType());
        ps.setString(5, s.getDescription());
        ps.setString(6, s.getStatus());
    }
}
