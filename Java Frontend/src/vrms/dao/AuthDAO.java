package vrms.dao;

import vrms.util.DBConnection;
import java.sql.*;

/**
 * Handles authentication for both customers and staff.
 */
public class AuthDAO {

    /**
     * Attempts customer login.
     * Returns CustomerID if successful, -1 if failed.
     */
    public int loginCustomer(String username, String password) throws SQLException {
        String sql = "SELECT cl.CustomerID FROM CUSTOMER_LOGIN cl " +
                     "WHERE cl.Username = ? AND cl.Password = ? AND cl.IsActive = 1";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("CustomerID");
        }
        return -1;
    }

    /**
     * Attempts staff login.
     * Returns AgentID if successful, -1 if failed.
     */
    public int loginStaff(String username, String password) throws SQLException {
        String sql = "SELECT sl.AgentID, sl.Role FROM STAFF_LOGIN sl " +
                     "WHERE sl.Username = ? AND sl.Password = ? AND sl.IsActive = 1";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("AgentID");
        }
        return -1;
    }

    /**
     * Gets full customer name by CustomerID.
     */
    public String getCustomerName(int customerID) throws SQLException {
        String sql = "SELECT Name FROM CUSTOMER WHERE CustomerID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("Name");
        }
        return "Customer";
    }

    /**
     * Gets staff agent name by AgentID.
     */
    public String getStaffName(int agentID) throws SQLException {
        String sql = "SELECT Name FROM RENTAL_AGENT WHERE AgentID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, agentID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("Name");
        }
        return "Staff";
    }

    /**
     * Gets staff role.
     */
    public String getStaffRole(int agentID) throws SQLException {
        String sql = "SELECT Role FROM STAFF_LOGIN WHERE AgentID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, agentID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("Role");
        }
        return "Agent";
    }

    /**
     * Registers a new customer login after customer creation.
     */
    public void registerCustomerLogin(int customerID, String username, String password) throws SQLException {
        String sql = "INSERT INTO CUSTOMER_LOGIN (CustomerID, Username, Password) VALUES (?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerID); ps.setString(2, username); ps.setString(3, password);
            ps.executeUpdate();
        }
    }
}
