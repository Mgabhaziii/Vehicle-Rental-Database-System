package vrms.ui;

import vrms.dao.VehicleDAO;
import vrms.model.Vehicle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Staff panel — Vehicle Fleet Management.
 * Staff can add new vehicles (immediately visible to customers for booking).
 */
public class VehiclePanel extends JPanel {

    private final VehicleDAO dao = new VehicleDAO();
    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField  tfBrand, tfModel, tfPlate, tfRate, tfYear, tfSupplierID, tfFleetMgrID;
    private JComboBox<String> cbType;
    private JPanel      subtypePanel;
    private JTextField  tfSeats, tfFuel, tfEngine, tfStorage, tfLoad;
    private JLabel      lblSeats, lblFuel, lblEngine, lblStorage, lblLoad;
    private static final String[] COLS = {"ID","Brand","Model","Type","License Plate","Daily Rate (R)","Year","Supplier","Fleet Mgr"};

    public VehiclePanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG);
        add(buildHeader(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        loadTable();
    }

    private JPanel buildHeader() {
        JPanel h = UITheme.panelHeader("Vehicle Fleet Management");
        JLabel sub = new JLabel("  Vehicles added here are immediately available for customer booking");
        sub.setFont(UITheme.F_SMALL); sub.setForeground(new Color(150, 190, 230));
        h.add(sub, BorderLayout.EAST);
        return h;
    }

    private JSplitPane buildCenter() {
        // Top: table; Bottom: form
        JPanel tablePanel = new JPanel(new BorderLayout(0, 0));
        tablePanel.setBackground(UITheme.BG);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 0, 14));

        JPanel tbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        tbar.setBackground(Color.WHITE);
        tbar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.DIVIDER));
        tbar.add(UITheme.sectionLabel("Fleet Inventory"));
        JButton btnRef = UITheme.primaryBtn("Refresh");
        btnRef.setPreferredSize(new Dimension(110, 28));
        btnRef.addActionListener(e -> loadTable());
        tbar.add(Box.createHorizontalStrut(16));
        tbar.add(btnRef);
        JLabel note = new JLabel("   Click a row to populate the form below for editing");
        note.setFont(UITheme.F_SMALL); note.setForeground(UITheme.TEXT_LIGHT);
        tbar.add(note);

        tableModel = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) populateForm(); });

        tablePanel.add(tbar, BorderLayout.NORTH);
        tablePanel.add(UITheme.tableScroll(table), BorderLayout.CENTER);

        // Form panel
        JPanel formPanel = buildFormPanel();
        formPanel.setBorder(BorderFactory.createEmptyBorder(0, 14, 10, 14));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, formPanel);
        split.setDividerLocation(320);
        split.setDividerSize(5);
        split.setBorder(null);
        split.setBackground(UITheme.BG);
        return split;
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout(10, 6));
        outer.setBackground(UITheme.BG);
        outer.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        // Section label bar
        JPanel labelBar = new JPanel(new BorderLayout());
        labelBar.setBackground(UITheme.BG);
        labelBar.add(UITheme.sectionLabel("Add / Edit Vehicle"), BorderLayout.WEST);
        JLabel hint = new JLabel("*  New vehicles are immediately bookable by customers");
        hint.setFont(UITheme.F_SMALL); hint.setForeground(UITheme.SUCCESS);
        labelBar.add(hint, BorderLayout.EAST);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.DIVIDER,1),
            BorderFactory.createEmptyBorder(14,16,14,16)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5,8,5,8);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        tfBrand      = UITheme.inputField(); tfBrand.setPreferredSize(new Dimension(130,30));
        tfModel      = UITheme.inputField(); tfModel.setPreferredSize(new Dimension(130,30));
        tfPlate      = UITheme.inputField(); tfPlate.setPreferredSize(new Dimension(120,30));
        tfRate       = UITheme.inputField(); tfRate.setPreferredSize(new Dimension(100,30));
        tfYear       = UITheme.inputField(); tfYear.setPreferredSize(new Dimension(80,30));
        tfSupplierID = UITheme.inputField(); tfSupplierID.setPreferredSize(new Dimension(70,30));
        tfFleetMgrID = UITheme.inputField(); tfFleetMgrID.setPreferredSize(new Dimension(70,30));
        cbType       = UITheme.comboBox(new String[]{"Car","Motorcycle","Van","Truck"});
        cbType.addActionListener(e -> updateSubtype());

        af(fields,gc,"Brand:",        tfBrand,      0,0);
        af(fields,gc,"Model:",        tfModel,      0,2);
        af(fields,gc,"License Plate:",tfPlate,      1,0);
        af(fields,gc,"Daily Rate (R):",tfRate,      1,2);
        af(fields,gc,"Year:",         tfYear,       2,0);
        af(fields,gc,"Type:",         cbType,       2,2);
        af(fields,gc,"Supplier ID:",  tfSupplierID, 3,0);
        af(fields,gc,"Fleet Mgr ID:", tfFleetMgrID, 3,2);

        subtypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        subtypePanel.setOpaque(false);
        tfSeats  = UITheme.inputField(); tfSeats.setPreferredSize(new Dimension(50,28));  lblSeats  = UITheme.fieldLabel("Seats:");
        tfFuel   = UITheme.inputField(); tfFuel.setPreferredSize(new Dimension(140,28));  lblFuel   = UITheme.fieldLabel("Fuel (Petrol/Diesel/Electric/Hybrid):");
        tfEngine = UITheme.inputField(); tfEngine.setPreferredSize(new Dimension(90,28)); lblEngine = UITheme.fieldLabel("Engine (cc):");
        tfStorage= UITheme.inputField(); tfStorage.setPreferredSize(new Dimension(90,28));lblStorage= UITheme.fieldLabel("Storage (m³):");
        tfLoad   = UITheme.inputField(); tfLoad.setPreferredSize(new Dimension(90,28));   lblLoad   = UITheme.fieldLabel("Load Cap (kg):");

        gc.gridx=0; gc.gridy=4; gc.gridwidth=4;
        fields.add(subtypePanel, gc);
        updateSubtype();

        // Buttons
        JPanel btns = new JPanel(new GridLayout(2, 2, 8, 8));
        btns.setOpaque(false);
        btns.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        JButton btnAdd    = UITheme.successBtn("+ Add to Fleet");
        JButton btnUpdate = UITheme.primaryBtn("Update");
        JButton btnDelete = UITheme.dangerBtn( "Remove");
        JButton btnClear  = UITheme.darkBtn(   "Clear");
        btnAdd.setPreferredSize(new Dimension(150, 36));
        btnUpdate.setPreferredSize(new Dimension(150, 36));
        btnDelete.setPreferredSize(new Dimension(150, 36));
        btnClear.setPreferredSize(new Dimension(150, 36));
        btnAdd.addActionListener(e -> addVehicle());
        btnUpdate.addActionListener(e -> updateVehicle());
        btnDelete.addActionListener(e -> deleteVehicle());
        btnClear.addActionListener(e -> clearForm());
        btns.add(btnAdd); btns.add(btnUpdate); btns.add(btnDelete); btns.add(btnClear);

        outer.add(labelBar, BorderLayout.NORTH);
        outer.add(fields,   BorderLayout.CENTER);
        outer.add(btns,     BorderLayout.EAST);
        return outer;
    }

    private void af(JPanel p, GridBagConstraints gc, String lbl, JComponent comp, int row, int col) {
        gc.gridwidth=1; gc.gridx=col;   gc.gridy=row; gc.weightx=0; JLabel _lbl=new JLabel(lbl); _lbl.setForeground(UITheme.TEXT_DARK); p.add(_lbl,gc);
        gc.gridx=col+1; gc.weightx=1;  p.add(comp, gc);
    }

    private void updateSubtype() {
        subtypePanel.removeAll();
        switch ((String)cbType.getSelectedItem()) {
            case "Car":        subtypePanel.add(lblSeats); subtypePanel.add(tfSeats); subtypePanel.add(lblFuel); subtypePanel.add(tfFuel); break;
            case "Motorcycle": subtypePanel.add(lblEngine); subtypePanel.add(tfEngine); break;
            case "Van":        subtypePanel.add(lblStorage); subtypePanel.add(tfStorage); break;
            case "Truck":      subtypePanel.add(lblLoad); subtypePanel.add(tfLoad); break;
        }
        subtypePanel.revalidate(); subtypePanel.repaint();
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            for (Vehicle v : dao.getAllVehicles())
                tableModel.addRow(new Object[]{
                    v.getVehicleID(), v.getBrand(), v.getModel(), v.getVehicleType(),
                    v.getLicensePlate(), String.format("R %.2f",v.getDailyRate()),
                    v.getYearOfManuf(), v.getSupplierID(), v.getFleetManagerID()
                });
        } catch (SQLException ex) { err("Load failed: "+ex.getMessage()); }
    }

    private void addVehicle() {
        if (!validateForm()) return;
        try {
            Vehicle v = fromForm();
            int id = dao.createVehicle(v);
            if (id < 0) { err("Insert failed."); return; }
            switch ((String)cbType.getSelectedItem()) {
                case "Car":        dao.createCar(id, tfSeats.getText().isBlank()?5:Integer.parseInt(tfSeats.getText().trim()), tfFuel.getText().isBlank()?"Petrol":tfFuel.getText().trim()); break;
                case "Motorcycle": dao.createMotorcycle(id, Double.parseDouble(tfEngine.getText().trim())); break;
                case "Van":        dao.createVan(id, Double.parseDouble(tfStorage.getText().trim())); break;
                case "Truck":      dao.createTruck(id, Double.parseDouble(tfLoad.getText().trim())); break;
            }
            JOptionPane.showMessageDialog(this,
                "Vehicle added to fleet! ID: " + id + "\nCustomers can now see and book this vehicle.",
                "Vehicle Added", JOptionPane.INFORMATION_MESSAGE);
            clearForm(); loadTable();
        } catch (Exception ex) { err("Error: "+ex.getMessage()); }
    }

    private void updateVehicle() {
        int row = table.getSelectedRow();
        if (row<0) { err("Select a vehicle to update."); return; }
        if (!validateForm()) return;
        try {
            Vehicle v = fromForm(); v.setVehicleID((int)tableModel.getValueAt(row,0));
            if (dao.updateVehicle(v)) { ok("Vehicle updated."); loadTable(); }
            else err("Update failed.");
        } catch (Exception ex) { err("Error: "+ex.getMessage()); }
    }

    private void deleteVehicle() {
        int row = table.getSelectedRow();
        if (row<0) { err("Select a vehicle to remove."); return; }
        int id = (int)tableModel.getValueAt(row,0);
        if (JOptionPane.showConfirmDialog(this,"Remove Vehicle ID "+id+" from fleet?","Confirm",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION) return;
        try {
            if (dao.deleteVehicle(id)) { ok("Vehicle removed."); clearForm(); loadTable(); }
            else err("Cannot remove — vehicle may be on an active rental.");
        } catch (SQLException ex) { err("Error: "+ex.getMessage()); }
    }

    private Vehicle fromForm() {
        Vehicle v = new Vehicle();
        v.setBrand(tfBrand.getText().trim()); v.setModel(tfModel.getText().trim());
        v.setLicensePlate(tfPlate.getText().trim()); v.setDailyRate(Double.parseDouble(tfRate.getText().trim()));
        v.setYearOfManuf(Integer.parseInt(tfYear.getText().trim())); v.setVehicleType((String)cbType.getSelectedItem());
        if (!tfSupplierID.getText().isBlank()) v.setSupplierID(Integer.parseInt(tfSupplierID.getText().trim()));
        if (!tfFleetMgrID.getText().isBlank()) v.setFleetManagerID(Integer.parseInt(tfFleetMgrID.getText().trim()));
        return v;
    }

    private void populateForm() {
        int row = table.getSelectedRow(); if (row<0) return;
        tfBrand.setText((String)tableModel.getValueAt(row,1));
        tfModel.setText((String)tableModel.getValueAt(row,2));
        cbType.setSelectedItem(tableModel.getValueAt(row,3));
        tfPlate.setText((String)tableModel.getValueAt(row,4));
        tfRate.setText(tableModel.getValueAt(row,5).toString().replace("R","").trim());
        tfYear.setText(String.valueOf(tableModel.getValueAt(row,6)));
        Object sid=tableModel.getValueAt(row,7); if(sid!=null) tfSupplierID.setText(String.valueOf(sid));
        Object fid=tableModel.getValueAt(row,8); if(fid!=null) tfFleetMgrID.setText(String.valueOf(fid));
    }

    private boolean validateForm() {
        if (tfBrand.getText().isBlank()||tfModel.getText().isBlank()||tfPlate.getText().isBlank()||tfRate.getText().isBlank()||tfYear.getText().isBlank()) {
            err("Brand, Model, Plate, Rate and Year are required."); return false;
        }
        try { Double.parseDouble(tfRate.getText().trim()); } catch(NumberFormatException e){ err("Invalid rate."); return false; }
        try { Integer.parseInt(tfYear.getText().trim()); }  catch(NumberFormatException e){ err("Invalid year."); return false; }
        return true;
    }

    private void clearForm() {
        for (JTextField f : new JTextField[]{tfBrand,tfModel,tfPlate,tfRate,tfYear,tfSupplierID,tfFleetMgrID,tfSeats,tfFuel,tfEngine,tfStorage,tfLoad}) f.setText("");
        cbType.setSelectedIndex(0); table.clearSelection();
    }

    private void err(String m) { JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE); }
    private void ok(String m)  { JOptionPane.showMessageDialog(this,m,"Success",JOptionPane.INFORMATION_MESSAGE); }
}
