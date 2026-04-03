package vrms.dao;

import vrms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the three complex report queries.
 */
public class ReportDAO {

    // ─── REPORT 1 ──────────────────────────────────────────────────────────────
    /**
     * Report 1: Top Revenue-Generating Customers with Rental & Vehicle Details
     *
     * Shows each customer's total spend, number of rentals, average rental cost,
     * and the types of vehicles they have rented. Useful for identifying high-value
     * clients and tailoring marketing strategies.
     *
     * Tables accessed: CUSTOMER, RENTAL, RENTAL_VEHICLE, VEHICLE (4 tables)
     *
     * Returns: Object[][]{CustomerID, Name, Type, TotalRentals, TotalSpend, AvgCost, VehicleTypes}
     */
    public Object[][] getReport1_TopCustomers() throws SQLException {
        String sql =
            "SELECT " +
            "  c.CustomerID, " +
            "  c.Name, " +
            "  c.CustomerType, " +
            "  COUNT(DISTINCT r.RentalID)    AS TotalRentals, " +
            "  SUM(r.TotalCost)               AS TotalSpend, " +
            "  AVG(r.TotalCost)               AS AvgRentalCost, " +
            "  GROUP_CONCAT(DISTINCT v.VehicleType ORDER BY v.VehicleType SEPARATOR ', ') AS VehicleTypes " +
            "FROM CUSTOMER c " +
            "JOIN RENTAL r         ON c.CustomerID  = r.CustomerID " +
            "JOIN RENTAL_VEHICLE rv ON r.RentalID    = rv.RentalID " +
            "JOIN VEHICLE v         ON rv.VehicleID   = v.VehicleID " +
            "WHERE r.Status IN ('Completed', 'Overdue') " +
            "GROUP BY c.CustomerID, c.Name, c.CustomerType " +
            "HAVING TotalRentals >= 1 " +
            "ORDER BY TotalSpend DESC " +
            "LIMIT 20";

        return executeReport(sql, 7);
    }

    // ─── REPORT 2 ──────────────────────────────────────────────────────────────
    /**
     * Report 2: Branch Performance & Agent Productivity
     *
     * Shows each branch with the total rentals handled, total revenue generated,
     * number of active agents, and the average revenue per agent. Identifies
     * high-performing branches and underperforming locations.
     *
     * Tables accessed: BRANCH, REGION, RENTAL_AGENT, RENTAL (4 tables)
     *
     * Returns: Object[][]{BranchID, Location, Region, Country, NumAgents, TotalRentals, TotalRevenue, AvgRevenuePerAgent}
     */
    public Object[][] getReport2_BranchPerformance() throws SQLException {
        String sql =
            "SELECT " +
            "  b.BranchID, " +
            "  b.Location, " +
            "  rg.RegionName, " +
            "  rg.Country, " +
            "  COUNT(DISTINCT ra.AgentID)   AS NumAgents, " +
            "  COUNT(DISTINCT r.RentalID)   AS TotalRentals, " +
            "  COALESCE(SUM(r.TotalCost), 0) AS TotalRevenue, " +
            "  CASE WHEN COUNT(DISTINCT ra.AgentID) > 0 " +
            "    THEN ROUND(COALESCE(SUM(r.TotalCost),0) / COUNT(DISTINCT ra.AgentID), 2) " +
            "    ELSE 0 END AS AvgRevenuePerAgent " +
            "FROM BRANCH b " +
            "JOIN REGION rg         ON b.RegionID  = rg.RegionID " +
            "JOIN RENTAL_AGENT ra   ON b.BranchID  = ra.BranchID " +
            "LEFT JOIN RENTAL r     ON ra.AgentID  = r.AgentID " +
            "GROUP BY b.BranchID, b.Location, rg.RegionName, rg.Country " +
            "ORDER BY TotalRevenue DESC";

        return executeReport(sql, 8);
    }

    // ─── REPORT 3 ──────────────────────────────────────────────────────────────
    /**
     * Report 3: Fleet Maintenance Cost vs. Rental Revenue by Vehicle
     *
     * Compares the maintenance costs incurred per vehicle against the revenue
     * generated through rentals. Highlights vehicles that are costly to maintain
     * relative to their income contribution — essential for fleet management decisions.
     *
     * Tables accessed: VEHICLE, MAINTENANCE, RENTAL_VEHICLE, RENTAL, FLEET_MANAGER (5 tables)
     *
     * Returns: Object[][]{VehicleID, BrandModel, Type, LicensePlate, Manager,
     *                     MaintenanceCost, RentalRevenue, NetContribution, MaintenanceJobs}
     */
    public Object[][] getReport3_FleetFinancials() throws SQLException {
        String sql =
            "SELECT " +
            "  v.VehicleID, " +
            "  CONCAT(v.Brand, ' ', v.Model)       AS BrandModel, " +
            "  v.VehicleType, " +
            "  v.LicensePlate, " +
            "  COALESCE(fm.Name, 'Unassigned')      AS FleetManager, " +
            "  COALESCE(SUM(DISTINCT m.Cost), 0)    AS TotalMaintenanceCost, " +
            "  COALESCE(SUM(DISTINCT r.TotalCost), 0) AS TotalRentalRevenue, " +
            "  (COALESCE(SUM(DISTINCT r.TotalCost), 0) - COALESCE(SUM(DISTINCT m.Cost), 0)) AS NetContribution, " +
            "  COUNT(DISTINCT m.MaintenanceID)       AS MaintenanceJobs " +
            "FROM VEHICLE v " +
            "LEFT JOIN FLEET_MANAGER fm  ON v.FleetManagerID = fm.FleetManagerID " +
            "LEFT JOIN MAINTENANCE m     ON v.VehicleID      = m.VehicleID " +
            "LEFT JOIN RENTAL_VEHICLE rv ON v.VehicleID      = rv.VehicleID " +
            "LEFT JOIN RENTAL r          ON rv.RentalID      = r.RentalID " +
            "GROUP BY v.VehicleID, BrandModel, v.VehicleType, v.LicensePlate, FleetManager " +
            "ORDER BY NetContribution DESC";

        return executeReport(sql, 9);
    }

    // ─── HELPER ────────────────────────────────────────────────────────────────

    private Object[][] executeReport(String sql, int colCount) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs  = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 1; i <= cols; i++) row[i-1] = rs.getObject(i);
                rows.add(row);
            }
        }
        return rows.toArray(new Object[0][]);
    }

    /**
     * Returns column headers for each report.
     */
    public static String[] getReport1Headers() {
        return new String[]{"Customer ID", "Name", "Type", "Total Rentals", "Total Spend (R)", "Avg Cost (R)", "Vehicle Types"};
    }
    public static String[] getReport2Headers() {
        return new String[]{"Branch ID", "Location", "Region", "Country", "Agents", "Rentals", "Revenue (R)", "Avg/Agent (R)"};
    }
    public static String[] getReport3Headers() {
        return new String[]{"Vehicle ID", "Brand & Model", "Type", "License", "Fleet Manager", "Maint. Cost (R)", "Rental Revenue (R)", "Net (R)", "Maint. Jobs"};
    }
}
