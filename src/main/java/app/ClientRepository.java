/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository 
{
    public void insert(Client c) throws SQLException {
        String sql = "INSERT INTO clients(first_name, last_name, phone, email, address) VALUES(?,?,?,?,?)";
        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, c);
            ps.executeUpdate();
        }
    }

    public void update(Client c) throws SQLException {
        String sql = "UPDATE clients SET first_name=?, last_name=?, phone=?, email=?, address=? WHERE id=?";
        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, c);
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM clients WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Client> findAll() throws SQLException {
        return searchByName("");
    }

    public List<Client> searchByName(String text) throws SQLException
    {
        String sql = "SELECT * FROM clients WHERE first_name LIKE ? OR last_name LIKE ?";
        List<Client> list = new ArrayList<>();
        try (Connection con = Connect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, "%" + text + "%");
            ps.setString(2, "%" + text + "%");
            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    list.add(new Client(rs.getInt("id"),
                            rs.getString("first_name"), rs.getString("last_name"),
                            rs.getString("phone"), rs.getString("email"),
                            rs.getString("address")));
                }
            }
        }
        return list;
    }

    private void fill(PreparedStatement ps, Client c) throws SQLException
    {
        ps.setString(1, c.getFirstName());
        ps.setString(2, c.getLastName());
        ps.setString(3, c.getPhone());
        ps.setString(4, c.getEmail());
        ps.setString(5, c.getAddress());
    }
}
