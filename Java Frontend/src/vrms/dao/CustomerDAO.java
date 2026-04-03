package vrms.dao;

import vrms.model.Customer;
import vrms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for CUSTOMER table operations.
 */
public class CustomerDAO {

    // ─── CREATE ────────────────────────────────────────────────────────────────

    /**
     * Inserts a new customer into the database.
     * Returns the generated CustomerID.
     */
    public int createCustomer(Customer c) throws SQLException {
        String sql = "INSERT INTO CUSTOMER (Name, Phone, Email, Address, RegDateTime, CustomerType) " +
                     "VALUES (?, ?, ?, ?, NOW(), ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getAddress());
            ps.setString(5, c.getCustomerType());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    /**
     * Inserts subtype row for Individual customer.
     */
    public void createIndividual(int customerID, String dob) throws SQLException {
        String sql = "INSERT INTO INDIVIDUAL_CUSTOMER (CustomerID, DOB) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerID);
            ps.setString(2, dob);
            ps.executeUpdate();
        }
    }

    /**
     * Inserts subtype row for Corporate customer.
     */
    public void createCorporate(int customerID, String companyName, String taxID) throws SQLException {
        String sql = "INSERT INTO CORPORATE_CUSTOMER (CustomerID, CompanyName, TaxID) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerID);
            ps.setString(2, companyName);
            ps.setString(3, taxID);
            ps.executeUpdate();
        }
    }

    /**
     * Inserts subtype rows for VIP customer + loyalty program entry.
     */
    public void createVIP(int customerID, String membershipLevel) throws SQLException {
        String sql1 = "INSERT INTO VIP_CUSTOMER (CustomerID, MembershipLevel) VALUES (?, ?)";
        String sql2 = "INSERT INTO LOYALTY_PROGRAM (VIPID, MembershipLevel) " +
                      "SELECT VIPID, MembershipLevel FROM VIP_CUSTOMER WHERE CustomerID = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps1 = conn.prepareStatement(sql1)) {
            ps1.setInt(1, customerID);
            ps1.setString(2, membershipLevel);
            ps1.executeUpdate();
        }
        try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
            ps2.setInt(1, customerID);
            ps2.executeUpdate();
        }
    }

    // ─── READ ──────────────────────────────────────────────────────────────────

    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT CustomerID, Name, Phone, Email, Address, RegDateTime, CustomerType FROM CUSTOMER ORDER BY CustomerID";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Customer getCustomerByID(int id) throws SQLException {
        String sql = "SELECT CustomerID, Name, Phone, Email, Address, RegDateTime, CustomerType FROM CUSTOMER WHERE CustomerID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────────

    public boolean updateCustomer(Customer c) throws SQLException {
        String sql = "UPDATE CUSTOMER SET Name=?, Phone=?, Email=?, Address=? WHERE CustomerID=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getAddress());
            ps.setInt(5, c.getCustomerID());
            return ps.executeUpdate() > 0;
        }
    }

    // ─── DELETE ────────────────────────────────────────────────────────────────

    public boolean deleteCustomer(int id) throws SQLException {
        String sql = "DELETE FROM CUSTOMER WHERE CustomerID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── HELPER ────────────────────────────────────────────────────────────────

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
            rs.getInt("CustomerID"),
            rs.getString("Name"),
            rs.getString("Phone"),
            rs.getString("Email"),
            rs.getString("Address"),
            rs.getString("RegDateTime"),
            rs.getString("CustomerType")
        );
    }
}
