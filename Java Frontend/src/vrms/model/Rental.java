package vrms.model;

public class Rental {
    private int    rentalID;
    private int    customerID;
    private int    agentID;
    private String startDate;
    private String endDate;
    private String status;
    private double totalCost;

    public Rental() {}

    public Rental(int rentalID, int customerID, int agentID, String startDate,
                  String endDate, String status, double totalCost) {
        this.rentalID   = rentalID;
        this.customerID = customerID;
        this.agentID    = agentID;
        this.startDate  = startDate;
        this.endDate    = endDate;
        this.status     = status;
        this.totalCost  = totalCost;
    }

    public int    getRentalID()   { return rentalID; }
    public int    getCustomerID() { return customerID; }
    public int    getAgentID()    { return agentID; }
    public String getStartDate()  { return startDate; }
    public String getEndDate()    { return endDate; }
    public String getStatus()     { return status; }
    public double getTotalCost()  { return totalCost; }

    public void setRentalID(int id)      { this.rentalID = id; }
    public void setCustomerID(int cid)   { this.customerID = cid; }
    public void setAgentID(int aid)      { this.agentID = aid; }
    public void setStartDate(String sd)  { this.startDate = sd; }
    public void setEndDate(String ed)    { this.endDate = ed; }
    public void setStatus(String s)      { this.status = s; }
    public void setTotalCost(double tc)  { this.totalCost = tc; }

    @Override
    public String toString() {
        return String.format("[%d] Customer %d | %s → %s | %s | R%.2f",
                rentalID, customerID, startDate, endDate, status, totalCost);
    }
}
