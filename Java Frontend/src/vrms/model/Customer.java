package vrms.model;

public class Customer {
    private int    customerID;
    private String name;
    private String phone;
    private String email;
    private String address;
    private String regDateTime;
    private String customerType;

    public Customer() {}

    public Customer(int customerID, String name, String phone, String email,
                    String address, String regDateTime, String customerType) {
        this.customerID   = customerID;
        this.name         = name;
        this.phone        = phone;
        this.email        = email;
        this.address      = address;
        this.regDateTime  = regDateTime;
        this.customerType = customerType;
    }

    // Getters
    public int    getCustomerID()   { return customerID; }
    public String getName()         { return name; }
    public String getPhone()        { return phone; }
    public String getEmail()        { return email; }
    public String getAddress()      { return address; }
    public String getRegDateTime()  { return regDateTime; }
    public String getCustomerType() { return customerType; }

    // Setters
    public void setCustomerID(int id)         { this.customerID = id; }
    public void setName(String n)             { this.name = n; }
    public void setPhone(String p)            { this.phone = p; }
    public void setEmail(String e)            { this.email = e; }
    public void setAddress(String a)          { this.address = a; }
    public void setRegDateTime(String dt)     { this.regDateTime = dt; }
    public void setCustomerType(String t)     { this.customerType = t; }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s) | %s | %s", customerID, name, customerType, phone, email);
    }
}
