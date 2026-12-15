/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Connect {

       private static final String URL = "jdbc:sqlite:mamcelebrations.db";

    public static Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(URL);
    }

    public static void createTables() 
    {
        try (Connection con = getConnection();
             Statement st = con.createStatement()) 
        {

            st.execute("CREATE TABLE IF NOT EXISTS clients ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "first_name TEXT NOT NULL,"
                    + "last_name TEXT NOT NULL,"
                    + "phone TEXT,"
                    + "email TEXT,"
                    + "address TEXT)");

            st.execute("CREATE TABLE IF NOT EXISTS events ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "client_id INTEGER REFERENCES clients(id),"
                    + "type TEXT NOT NULL,"
                    + "honoree_name TEXT NOT NULL,"
                    + "event_date TEXT,"
                    + "location TEXT,"
                    + "guests INTEGER,"
                    + "budget REAL,"
                    + "status TEXT,"
                    + "age INTEGER,"
                    + "school TEXT)");

            st.execute("CREATE TABLE IF NOT EXISTS suppliers ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "type TEXT,"
                    + "phone TEXT,"
                    + "email TEXT)");

            st.execute("CREATE TABLE IF NOT EXISTS services ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "category TEXT,"
                    + "price REAL,"
                    + "event_type TEXT,"
                    + "description TEXT,"
                    + "status TEXT DEFAULT 'Активна',"
                    + "supplier_id INTEGER REFERENCES suppliers(id))");
                    addColumnIfMissing(con, "category", "TEXT");
                    addColumnIfMissing(con, "event_type", "TEXT");
                    addColumnIfMissing(con, "description", "TEXT");
                    addColumnIfMissing(con, "status", "TEXT DEFAULT 'Активна'");
            
            st.execute("CREATE TABLE IF NOT EXISTS event_services ("
                    + "event_id INTEGER REFERENCES events(id),"
                    + "service_id INTEGER REFERENCES services(id),"
                    + "PRIMARY KEY (event_id, service_id))");

        } catch (SQLException e) 
        {
            System.out.println("Грешка в базата: " + e.getMessage());
        }
    }
        private static void addColumnIfMissing(
        Connection con, String column, String type)
        throws SQLException {

    try (Statement st = con.createStatement();
         java.sql.ResultSet rs =
                 st.executeQuery("PRAGMA table_info(services)")) {

        while (rs.next()) {
            if (column.equalsIgnoreCase(rs.getString("name"))) {
                return;
            }
        }
    }

    try (Statement st = con.createStatement()) {
        st.execute("ALTER TABLE services ADD COLUMN "
                + column + " " + type);
    }

    }
}
