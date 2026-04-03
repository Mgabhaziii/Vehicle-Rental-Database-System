package vrms.dao;

import vrms.model.Vehicle;
import vrms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for VEHICLE table and subtypes.
 */
public class VehicleDAO {

    // ─── CREATE ────────────────────────────────────────────────────────────────

    public int createVehicle(Vehicle v) throws SQLException {
        String sql = "INSERT INTO VEHICLE (Brand, Model, LicensePlate, DailyRate, YearOfManuf, VehicleType, SupplierID, FleetManagerID) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getBrand());
            ps.setString(2, v.getModel());
            ps.setString(3, v.getLicensePlate());
            ps.setDouble(4, v.getDailyRate());
            ps.setInt(5, v.getYearOfManuf());
            ps.setString(6, v.getVehicleType());
            if (v.getSupplierID() != null) ps.setInt(7, v.getSupplierID()); else ps.setNull(7, Types.INTEGER);
            if (v.getFleetManagerID() != null) ps.setInt(8, v.getFleetManagerID()); else ps.setNull(8, Types.INTEGER);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    public void createCar(int vehicleID, int numSeats, String fuelType) throws SQLException {
        String sql = "INSERT INTO CAR (VehicleID, NumSeats, FuelType) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, vehicleID); ps.setInt(2, numSeats); ps.setString(3, fuelType);
            ps.executeUpdate();
        }
    }

    public void createMotorcycle(int vehicleID, double engineCC) throws SQLException {
        String sql = "INSERT INTO MOTORCYCLE (VehicleID, EngineCapacity) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, vehicleID); ps.setDouble(2, engineCC);
            ps.executeUpdate();
        }
    }

    public void createVan(int vehicleID, double storageSpace) throws SQLException {
        String sql = "INSERT INTO VAN (VehicleID, StorageSpace) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, vehicleID); ps.setDouble(2, storageSpace);
            ps.executeUpdate();
        }
    }

    public void createTruck(int vehicleID, double loadCapacity) throws SQLException {
        String sql = "INSERT INTO TRUCK (VehicleID, LoadCapacity) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, vehicleID); ps.setDouble(2, loadCapacity);
            ps.executeUpdate();
        }
    }

    // ─── READ ──────────────────────────────────────────────────────────────────

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT VehicleID, Brand, Model, LicensePlate, DailyRate, YearOfManuf, VehicleType, SupplierID, FleetManagerID FROM VEHICLE ORDER BY VehicleID";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Vehicle getVehicleByID(int id) throws SQLException {
        String sql = "SELECT VehicleID, Brand, Model, LicensePlate, DailyRate, YearOfManuf, VehicleType, SupplierID, FleetManagerID FROM VEHICLE WHERE VehicleID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────────

    public boolean updateVehicle(Vehicle v) throws SQLException {
        String sql = "UPDATE VEHICLE SET Brand=?, Model=?, LicensePlate=?, DailyRate=?, YearOfManuf=?, VehicleType=? WHERE VehicleID=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, v.getBrand());
            ps.setString(2, v.getModel());
            ps.setString(3, v.getLicensePlate());
            ps.setDouble(4, v.getDailyRate());
            ps.setInt(5, v.getYearOfManuf());
            ps.setString(6, v.getVehicleType());
            ps.setInt(7, v.getVehicleID());
            return ps.executeUpdate() > 0;
        }
    }

    // ─── DELETE ────────────────────────────────────────────────────────────────

    public boolean deleteVehicle(int id) throws SQLException {
        String sql = "DELETE FROM VEHICLE WHERE VehicleID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── HELPER ────────────────────────────────────────────────────────────────

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle(
            rs.getInt("VehicleID"),
            rs.getString("Brand"),
            rs.getString("Model"),
            rs.getString("LicensePlate"),
            rs.getDouble("DailyRate"),
            rs.getInt("YearOfManuf"),
            rs.getString("VehicleType")
        );
        int sid = rs.getInt("SupplierID"); if (!rs.wasNull()) v.setSupplierID(sid);
        int fid = rs.getInt("FleetManagerID"); if (!rs.wasNull()) v.setFleetManagerID(fid);
        return v;
    }
}
