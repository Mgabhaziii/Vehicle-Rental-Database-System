package vrms.dao;

import vrms.model.Rental;
import vrms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for RENTAL operations including
 * calling stored procedures sp_create_rental and sp_process_late_return.
 */
public class RentalDAO {

    // ─── CREATE via stored procedure ───────────────────────────────────────────

    /**
     * Creates a rental using the stored procedure sp_create_rental.
     * vehicleIDs is a comma-separated string, e.g. "1,3,5"
     * Returns a String summary of the created rental.
     */
    public String createRentalSP(int customerID, int agentID,
                                  String startDate, String endDate,
                                  String vehicleIDs) throws SQLException {
        String sql = "{CALL sp_create_rental(?, ?, ?, ?, ?)}";
        try (CallableStatement cs = DBConnection.getConnection().prepareCall(sql)) {
            cs.setInt(1, customerID);
            cs.setInt(2, agentID);
            cs.setString(3, startDate);
            cs.setString(4, endDate);
            cs.setString(5, vehicleIDs);
            ResultSet rs = cs.executeQuery();
            if (rs.next()) {
                return "Rental created! ID: " + rs.getInt("NewRentalID") +
                       " | Total Cost: R" + String.format("%.2f", rs.getDouble("CalculatedCost"));
            }
        }
        return "Rental creation failed.";
    }

    // ─── PROCESS LATE RETURN via stored procedure ───────────────────────────

    public String processLateReturn(int rentalID, String actualReturnDate) throws SQLException {
        String sql = "{CALL sp_process_late_return(?, ?)}";
        try (CallableStatement cs = DBConnection.getConnection().prepareCall(sql)) {
            cs.setInt(1, rentalID);
            cs.setString(2, actualReturnDate);
            ResultSet rs = cs.executeQuery();
            if (rs.next()) {
                return rs.getString("Message") +
                       " Days overdue: " + rs.getInt("DaysOverdue") +
                       " | Penalty: R" + String.format("%.2f", rs.getDouble("PenaltyAmount"));
            }
        }
        return "Processing failed.";
    }

    // ─── READ ──────────────────────────────────────────────────────────────────

    public List<Rental> getAllRentals() throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT RentalID, CustomerID, AgentID, StartDate, EndDate, Status, TotalCost FROM RENTAL ORDER BY RentalID DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Rental getRentalByID(int id) throws SQLException {
        String sql = "SELECT RentalID, CustomerID, AgentID, StartDate, EndDate, Status, TotalCost FROM RENTAL WHERE RentalID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────────

    public boolean updateRentalStatus(int rentalID, String status) throws SQLException {
        String sql = "UPDATE RENTAL SET Status = ? WHERE RentalID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, rentalID);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── DELETE ────────────────────────────────────────────────────────────────

    public boolean deleteRental(int id) throws SQLException {
        String sql = "DELETE FROM RENTAL WHERE RentalID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── HELPER ────────────────────────────────────────────────────────────────

    private Rental mapRow(ResultSet rs) throws SQLException {
        return new Rental(
            rs.getInt("RentalID"),
            rs.getInt("CustomerID"),
            rs.getInt("AgentID"),
            rs.getString("StartDate"),
            rs.getString("EndDate"),
            rs.getString("Status"),
            rs.getDouble("TotalCost")
        );
    }
}
