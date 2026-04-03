package vrms.model;

public class Vehicle {
    private int    vehicleID;
    private String brand;
    private String model;
    private String licensePlate;
    private double dailyRate;
    private int    yearOfManuf;
    private String vehicleType;
    private Integer supplierID;
    private Integer fleetManagerID;

    public Vehicle() {}

    public Vehicle(int vehicleID, String brand, String model, String licensePlate,
                   double dailyRate, int yearOfManuf, String vehicleType) {
        this.vehicleID   = vehicleID;
        this.brand       = brand;
        this.model       = model;
        this.licensePlate = licensePlate;
        this.dailyRate   = dailyRate;
        this.yearOfManuf = yearOfManuf;
        this.vehicleType = vehicleType;
    }

    // Getters
    public int     getVehicleID()      { return vehicleID; }
    public String  getBrand()          { return brand; }
    public String  getModel()          { return model; }
    public String  getLicensePlate()   { return licensePlate; }
    public double  getDailyRate()      { return dailyRate; }
    public int     getYearOfManuf()    { return yearOfManuf; }
    public String  getVehicleType()    { return vehicleType; }
    public Integer getSupplierID()     { return supplierID; }
    public Integer getFleetManagerID() { return fleetManagerID; }

    // Setters
    public void setVehicleID(int id)          { this.vehicleID = id; }
    public void setBrand(String b)            { this.brand = b; }
    public void setModel(String m)            { this.model = m; }
    public void setLicensePlate(String lp)    { this.licensePlate = lp; }
    public void setDailyRate(double r)        { this.dailyRate = r; }
    public void setYearOfManuf(int y)         { this.yearOfManuf = y; }
    public void setVehicleType(String t)      { this.vehicleType = t; }
    public void setSupplierID(Integer sid)    { this.supplierID = sid; }
    public void setFleetManagerID(Integer fid){ this.fleetManagerID = fid; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s (%s) | %s | R%.2f/day",
                vehicleID, brand, model, vehicleType, licensePlate, dailyRate);
    }
}
