package vrms.util;

/**
 * Holds the current logged-in user's session data.
 * Simple singleton — reset on logout.
 */
public class Session {

    public enum Role { CUSTOMER, STAFF }

    private static int    userID   = -1;
    private static String userName = "";
    private static Role   role     = null;
    private static String staffRole = "";

    public static void loginAsCustomer(int customerID, String name) {
        userID   = customerID;
        userName = name;
        role     = Role.CUSTOMER;
        staffRole = "";
    }

    public static void loginAsStaff(int agentID, String name, String sRole) {
        userID    = agentID;
        userName  = name;
        role      = Role.STAFF;
        staffRole = sRole;
    }

    public static void logout() {
        userID = -1; userName = ""; role = null; staffRole = "";
    }

    public static int    getUserID()    { return userID; }
    public static String getUserName()  { return userName; }
    public static Role   getRole()      { return role; }
    public static String getStaffRole() { return staffRole; }
    public static boolean isLoggedIn()  { return role != null; }
    public static boolean isCustomer()  { return role == Role.CUSTOMER; }
    public static boolean isStaff()     { return role == Role.STAFF; }
}
