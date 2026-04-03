package vrms.ui;

import vrms.dao.VehicleDAO;
import vrms.dao.RentalDAO;
import vrms.model.Vehicle;
import vrms.util.DBConnection;
import vrms.util.Session;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.List;

public class CustomerDashboard extends JFrame {

    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final RentalDAO  rentalDAO  = new RentalDAO();

    public CustomerDashboard() {
        super("Mgabhazi Vehicle Rentals");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAGE_BG);
        root.add(buildTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(UITheme.F_CALLOUT);
        tabs.setBackground(UITheme.PAGE_BG);
        tabs.addTab("  Browse & Book  ",  buildBrowseTab());
        tabs.addTab("  My Rentals  ",     buildMyRentalsTab());
        tabs.addTab("  My Invoices  ",    buildInvoicesTab());
        tabs.addTab("  Promotions  ",     buildPromotionsTab());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.TOPBAR_BG);
        p.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        p.setPreferredSize(new Dimension(0, 50));

        JLabel lbl = new JLabel("Mgabhazi Vehicle Rentals");
        lbl.setFont(UITheme.F_TITLE3); lbl.setForeground(Color.WHITE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 8));
        right.setOpaque(false);
        JLabel usr = new JLabel(Session.getUserName());
        usr.setFont(UITheme.F_CALLOUT); usr.setForeground(new Color(174,174,178));
        JButton btn = UITheme.btn("Sign Out", UITheme.RED);
        btn.setPreferredSize(new Dimension(88, 32)); btn.setFont(UITheme.F_SUBHEAD);
        btn.addActionListener(e -> logout());
        right.add(usr); right.add(btn);

        p.add(lbl, BorderLayout.WEST); p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildBrowseTab() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(UITheme.PAGE_BG);

        // Filter bar
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        bar.setBackground(UITheme.CARD_BG);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.SEPARATOR));
        bar.add(UITheme.fieldLabel("FILTER BY TYPE"));
        JComboBox<String> cbType = UITheme.comboBox(new String[]{"All Types","Car","Motorcycle","Van","Truck"});
        cbType.setPreferredSize(new Dimension(140, 30));
        bar.add(cbType);
        bar.add(Box.createHorizontalStrut(14));
        bar.add(UITheme.fieldLabel("MAX DAILY RATE (R)"));
        JTextField tfMax = UITheme.inputField(); tfMax.setPreferredSize(new Dimension(90, 30));
        bar.add(tfMax);
        JButton btnFilter = UITheme.primaryBtn("Apply Filter");
        btnFilter.setPreferredSize(new Dimension(120, 30)); btnFilter.setFont(UITheme.F_SUBHEAD);
        bar.add(btnFilter);

        // Table
        String[] cols = {"ID","Brand","Model","Type","License Plate","Daily Rate (R)","Year","Details"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); UITheme.styleTable(table);

        // Booking bar
        JPanel bookBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        bookBar.setBackground(UITheme.CARD_BG);
        bookBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.SEPARATOR));
        bookBar.add(UITheme.sectionLabel("Book Selected Vehicle"));
        bookBar.add(Box.createHorizontalStrut(10));
        bookBar.add(UITheme.fieldLabel("START DATE"));
        JTextField tfStart = UITheme.inputField(); tfStart.setPreferredSize(new Dimension(130, 30));
        bookBar.add(tfStart);
        bookBar.add(UITheme.fieldLabel("END DATE"));
        JTextField tfEnd = UITheme.inputField(); tfEnd.setPreferredSize(new Dimension(130, 30));
        bookBar.add(tfEnd);
        bookBar.add(UITheme.fieldLabel("PROMO ID"));
        JTextField tfPromo = UITheme.inputField(); tfPromo.setPreferredSize(new Dimension(70, 30));
        bookBar.add(tfPromo);
        JButton btnBook = UITheme.successBtn("Confirm Booking");
        btnBook.setPreferredSize(new Dimension(150, 34)); btnBook.setFont(UITheme.F_CALLOUT);
        bookBar.add(btnBook);
        JLabel lblEst = new JLabel("  Select a vehicle and dates to see estimated cost.");
        lblEst.setFont(UITheme.F_SUBHEAD); lblEst.setForeground(UITheme.LABEL_TER);
        bookBar.add(lblEst);

        Runnable load = () -> {
            model.setRowCount(0);
            try {
                List<Vehicle> list = vehicleDAO.getAllVehicles();
                String tf = (String) cbType.getSelectedItem();
                double maxR = tfMax.getText().isBlank() ? Double.MAX_VALUE : Double.parseDouble(tfMax.getText().trim());
                for (Vehicle v : list) {
                    if (!"All Types".equals(tf) && !v.getVehicleType().equals(tf)) continue;
                    if (v.getDailyRate() > maxR) continue;
                    model.addRow(new Object[]{ v.getVehicleID(), v.getBrand(), v.getModel(),
                        v.getVehicleType(), v.getLicensePlate(),
                        String.format("R %.2f", v.getDailyRate()), v.getYearOfManuf(),
                        getDetail(v.getVehicleID(), v.getVehicleType()) });
                }
            } catch (Exception ex) { err("Error: " + ex.getMessage()); }
        };

        Runnable estimate = () -> {
            int row = table.getSelectedRow();
            if (row < 0 || tfStart.getText().isBlank() || tfEnd.getText().isBlank()) return;
            try {
                double rate = Double.parseDouble(model.getValueAt(row,5).toString().replace("R","").trim());
                java.time.LocalDate s = java.time.LocalDate.parse(tfStart.getText().trim());
                java.time.LocalDate e2= java.time.LocalDate.parse(tfEnd.getText().trim());
                long days = java.time.temporal.ChronoUnit.DAYS.between(s, e2);
                if (days > 0) lblEst.setText("  Estimated: R " + String.format("%.2f", rate*days) + "  (" + days + " days)");
            } catch (Exception ignored) {}
        };

        btnFilter.addActionListener(e -> load.run());
        tfStart.addActionListener(e -> estimate.run());
        tfEnd.addActionListener(e -> estimate.run());
        table.getSelectionModel().addListSelectionListener(e -> estimate.run());
        load.run();

        btnBook.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { err("Please select a vehicle."); return; }
            if (tfStart.getText().isBlank() || tfEnd.getText().isBlank()) { err("Enter start and end dates."); return; }
            try {
                String result = rentalDAO.createRentalSP(Session.getUserID(), 1,
                    tfStart.getText().trim(), tfEnd.getText().trim(),
                    String.valueOf(model.getValueAt(row, 0)));
                JOptionPane.showMessageDialog(this, "Booking confirmed!\n" + result, "Booking Successful", JOptionPane.INFORMATION_MESSAGE);
                tfStart.setText(""); tfEnd.setText(""); tfPromo.setText("");
                lblEst.setText("  Booking complete.");
            } catch (Exception ex) { err("Booking failed: " + ex.getMessage()); }
        });

        p.add(bar, BorderLayout.NORTH);
        p.add(UITheme.tableScroll(table), BorderLayout.CENTER);
        p.add(bookBar, BorderLayout.SOUTH);
        return p;
    }

    private String getDetail(int vid, String type) {
        try {
            String sql = switch (type) {
                case "Car"        -> "SELECT CONCAT(NumSeats,' seats, ',FuelType) FROM CAR WHERE VehicleID=?";
                case "Motorcycle" -> "SELECT CONCAT(EngineCapacity,' cc') FROM MOTORCYCLE WHERE VehicleID=?";
                case "Van"        -> "SELECT CONCAT(StorageSpace,' m3 storage') FROM VAN WHERE VehicleID=?";
                case "Truck"      -> "SELECT CONCAT(LoadCapacity,' kg capacity') FROM TRUCK WHERE VehicleID=?";
                default           -> null;
            };
            if (sql == null) return "";
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
                ps.setInt(1, vid); ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getString(1);
            }
        } catch (SQLException ignored) {}
        return "";
    }

    private JPanel buildMyRentalsTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.PAGE_BG);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT,14,10));
        bar.setBackground(UITheme.CARD_BG);
        bar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.SEPARATOR));
        bar.add(UITheme.sectionLabel("My Rental History"));
        JButton btnR = UITheme.primaryBtn("Refresh"); btnR.setPreferredSize(new Dimension(100,30)); btnR.setFont(UITheme.F_SUBHEAD);
        bar.add(Box.createHorizontalStrut(16)); bar.add(btnR);

        String[] cols = {"Rental ID","Vehicles","Start Date","End Date","Status","Total Cost"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); UITheme.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c) {
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                if (!s) { setBackground(r%2==0?UITheme.ROW_EVEN:UITheme.ROW_ODD);
                    String st=v==null?"":v.toString();
                    setForeground("Completed".equals(st)?UITheme.GREEN:"Overdue".equals(st)?UITheme.RED:"Active".equals(st)?UITheme.BLUE:UITheme.LABEL_PRI);
                    setFont(UITheme.F_HEADLINE); }
                return this;
            }
        });

        Runnable load = () -> {
            model.setRowCount(0);
            String sql = "SELECT r.RentalID, GROUP_CONCAT(CONCAT(v.Brand,' ',v.Model) SEPARATOR ', ') AS Veh, " +
                "r.StartDate,r.EndDate,r.Status,r.TotalCost FROM RENTAL r " +
                "LEFT JOIN RENTAL_VEHICLE rv ON r.RentalID=rv.RentalID " +
                "LEFT JOIN VEHICLE v ON rv.VehicleID=v.VehicleID " +
                "WHERE r.CustomerID=? GROUP BY r.RentalID ORDER BY r.RentalID DESC";
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
                ps.setInt(1, Session.getUserID()); ResultSet rs = ps.executeQuery();
                while (rs.next()) model.addRow(new Object[]{ rs.getInt("RentalID"), rs.getString("Veh"),
                    rs.getString("StartDate"), rs.getString("EndDate"), rs.getString("Status"),
                    "R "+String.format("%.2f",rs.getDouble("TotalCost")) });
            } catch (SQLException ex) { err("Error: "+ex.getMessage()); }
        };
        btnR.addActionListener(e -> load.run()); load.run();

        p.add(bar, BorderLayout.NORTH); p.add(UITheme.tableScroll(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildInvoicesTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.PAGE_BG);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT,14,10));
        bar.setBackground(UITheme.CARD_BG);
        bar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.SEPARATOR));
        bar.add(UITheme.sectionLabel("Payment History"));
        JButton btnR = UITheme.primaryBtn("Refresh"); btnR.setPreferredSize(new Dimension(100,30)); btnR.setFont(UITheme.F_SUBHEAD);
        bar.add(Box.createHorizontalStrut(16)); bar.add(btnR);

        String[] cols = {"Payment ID","Rental ID","Amount","Date","Reference","Type","Balance"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); UITheme.styleTable(table);

        JPanel payBar = new JPanel(new FlowLayout(FlowLayout.LEFT,14,10));
        payBar.setBackground(UITheme.CARD_BG);
        payBar.setBorder(BorderFactory.createMatteBorder(1,0,0,0,UITheme.SEPARATOR));
        payBar.add(UITheme.fieldLabel("RENTAL ID")); JTextField tfRid = UITheme.inputField(); tfRid.setPreferredSize(new Dimension(80,30)); payBar.add(tfRid);
        payBar.add(UITheme.fieldLabel("AMOUNT (R)")); JTextField tfAmt = UITheme.inputField(); tfAmt.setPreferredSize(new Dimension(100,30)); payBar.add(tfAmt);
        JButton btnPay = UITheme.successBtn("Make Payment"); btnPay.setPreferredSize(new Dimension(140,34)); btnPay.setFont(UITheme.F_CALLOUT); payBar.add(btnPay);

        Runnable load = () -> {
            model.setRowCount(0);
            String sql = "SELECT p.PaymentID,p.RentalID,p.Amount,p.PaymentDate,p.ReferenceNumber,p.PaymentType, " +
                "(r.TotalCost-COALESCE((SELECT SUM(p2.Amount) FROM PAYMENT p2 WHERE p2.RentalID=r.RentalID),0)) AS Bal " +
                "FROM PAYMENT p JOIN RENTAL r ON p.RentalID=r.RentalID WHERE r.CustomerID=? ORDER BY p.PaymentDate DESC";
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
                ps.setInt(1, Session.getUserID()); ResultSet rs = ps.executeQuery();
                while (rs.next()) { double bal=rs.getDouble("Bal");
                    model.addRow(new Object[]{ rs.getInt("PaymentID"),rs.getInt("RentalID"),
                        "R "+String.format("%.2f",rs.getDouble("Amount")),rs.getString("PaymentDate"),
                        rs.getString("ReferenceNumber"),rs.getString("PaymentType"),
                        bal>0?"R "+String.format("%.2f",bal):"Settled" }); }
            } catch (SQLException ex) { err("Error: "+ex.getMessage()); }
        };
        btnR.addActionListener(e -> load.run());
        btnPay.addActionListener(e -> {
            if (tfRid.getText().isBlank()||tfAmt.getText().isBlank()) { err("Enter Rental ID and Amount."); return; }
            try { String ref="PAY-"+System.currentTimeMillis();
                String sql="INSERT INTO PAYMENT(RentalID,Amount,PaymentDate,ReferenceNumber,PaymentType) VALUES(?,?,CURDATE(),?,'Installment')";
                try(PreparedStatement ps=DBConnection.getConnection().prepareStatement(sql)){
                    ps.setInt(1,Integer.parseInt(tfRid.getText().trim())); ps.setDouble(2,Double.parseDouble(tfAmt.getText().trim())); ps.setString(3,ref); ps.executeUpdate(); }
                JOptionPane.showMessageDialog(this,"Payment recorded. Ref: "+ref,"Payment Successful",JOptionPane.INFORMATION_MESSAGE);
                tfRid.setText(""); tfAmt.setText(""); load.run();
            } catch(Exception ex){ err("Error: "+ex.getMessage()); }
        });
        load.run();

        p.add(bar, BorderLayout.NORTH); p.add(UITheme.tableScroll(table), BorderLayout.CENTER); p.add(payBar, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildPromotionsTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.PAGE_BG);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT,14,10));
        bar.setBackground(UITheme.CARD_BG);
        bar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.SEPARATOR));
        bar.add(UITheme.sectionLabel("Available Promotions"));
        JLabel hint = new JLabel("   Enter the Promo ID when booking to apply a discount.");
        hint.setFont(UITheme.F_SUBHEAD); hint.setForeground(UITheme.LABEL_TER); bar.add(hint);

        String[] cols = {"Promo ID","Type","Valid From","Valid Until","Discount %","Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); UITheme.styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c) {
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                if(!s){setBackground(r%2==0?UITheme.ROW_EVEN:UITheme.ROW_ODD);
                    setForeground("Active".equals(v!=null?v.toString():"")?UITheme.GREEN:UITheme.RED); setFont(UITheme.F_HEADLINE);}
                return this;
            }
        });

        try (Statement st=DBConnection.getConnection().createStatement();
             ResultSet rs=st.executeQuery("SELECT PromoID,PromoType,StartDate,EndDate,DiscountAmount, "+
                 "CASE WHEN CURDATE() BETWEEN StartDate AND EndDate THEN 'Active' ELSE 'Expired' END AS Status FROM PROMOTION ORDER BY EndDate DESC")) {
            while (rs.next()) model.addRow(new Object[]{ rs.getInt("PromoID"),rs.getString("PromoType"),
                rs.getString("StartDate"),rs.getString("EndDate"),rs.getDouble("DiscountAmount")+"%",rs.getString("Status") });
        } catch (SQLException ex) { err("Error: "+ex.getMessage()); }

        p.add(bar, BorderLayout.NORTH); p.add(UITheme.tableScroll(table), BorderLayout.CENTER);
        return p;
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this,"Sign out?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            Session.logout(); LandingScreen landing=new LandingScreen(); dispose(); new LoginScreen(landing,false).setVisible(true);
        }
    }
    private void err(String m) { JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE); }
}
