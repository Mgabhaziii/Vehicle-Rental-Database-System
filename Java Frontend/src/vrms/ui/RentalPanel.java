package vrms.ui;

import vrms.dao.RentalDAO;
import vrms.model.Rental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class RentalPanel extends JPanel {

    private final RentalDAO dao = new RentalDAO();
    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField tfCustomerID, tfAgentID, tfStartDate, tfEndDate, tfVehicleIDs;
    private JComboBox<String> cbStatus;
    private JTextField tfLateRentalID, tfActualReturn;
    private static final String[] COLS = {"Rental ID","Customer ID","Agent ID","Start Date","End Date","Status","Total Cost (R)"};

    public RentalPanel() {
        setLayout(new BorderLayout(0,0));
        setBackground(UITheme.BG);
        add(UITheme.panelHeader("Rental Management"), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        loadTable();
    }

    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(0,0));
        p.setBackground(UITheme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(12,14,10,14));

        // Table
        JPanel tbar = new JPanel(new FlowLayout(FlowLayout.LEFT,10,6));
        tbar.setBackground(Color.WHITE);
        tbar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.DIVIDER));
        tbar.add(UITheme.sectionLabel("All Rentals"));
        JButton btnRef = UITheme.primaryBtn("Refresh");
        btnRef.setPreferredSize(new Dimension(110,28));
        btnRef.addActionListener(e -> loadTable());
        tbar.add(Box.createHorizontalStrut(12)); tbar.add(btnRef);

        tableModel = new DefaultTableModel(COLS,0){public boolean isCellEditable(int r,int c){return false;}};
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())populateForm();});

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBackground(UITheme.BG);
        tableWrap.add(tbar, BorderLayout.NORTH);
        tableWrap.add(UITheme.tableScroll(table), BorderLayout.CENTER);
        tableWrap.setPreferredSize(new Dimension(0,240));

        // Bottom: two form panels side by side
        JPanel bottom = new JPanel(new GridLayout(1,2,12,0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(10,0,0,0));
        bottom.add(buildCreatePanel());
        bottom.add(buildLateReturnPanel());

        p.add(tableWrap, BorderLayout.CENTER);
        p.add(bottom,    BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildCreatePanel() {
        JPanel outer = new JPanel(new BorderLayout(0,6));
        outer.setOpaque(false);
        outer.add(UITheme.sectionLabel("Create / Update Rental"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.DIVIDER,1),
            BorderFactory.createEmptyBorder(10,12,10,12)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets=new Insets(5,6,5,6); gc.fill=GridBagConstraints.HORIZONTAL;

        tfCustomerID=UITheme.inputField(); tfAgentID=UITheme.inputField();
        tfStartDate=UITheme.inputField();  tfEndDate=UITheme.inputField();
        tfVehicleIDs=UITheme.inputField(); cbStatus=UITheme.comboBox(new String[]{"Active","Completed","Cancelled","Overdue"});

        af(fields,gc,"Customer ID:",             tfCustomerID, 0,0);
        af(fields,gc,"Agent ID:",                tfAgentID,    0,2);
        af(fields,gc,"Start (YYYY-MM-DD):",      tfStartDate,  1,0);
        af(fields,gc,"End (YYYY-MM-DD):",        tfEndDate,    1,2);
        af(fields,gc,"Vehicle IDs (comma sep):", tfVehicleIDs, 2,0);
        af(fields,gc,"Status:",                  cbStatus,     2,2);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,6));
        btnRow.setOpaque(false);
        JButton btnCreate=UITheme.successBtn("+ Create Rental");
        JButton btnUpdate=UITheme.primaryBtn("Update Status");
        JButton btnDelete=UITheme.dangerBtn("Delete");
        JButton btnClear=UITheme.darkBtn("Clear");
        for(JButton b:new JButton[]{btnCreate,btnUpdate,btnDelete,btnClear}) b.setPreferredSize(new Dimension(150,32));
        btnCreate.addActionListener(e->createRental());
        btnUpdate.addActionListener(e->updateStatus());
        btnDelete.addActionListener(e->deleteRental());
        btnClear.addActionListener(e->clearForm());
        btnRow.add(btnClear); btnRow.add(btnDelete); btnRow.add(btnUpdate); btnRow.add(btnCreate);

        gc.gridx=0;gc.gridy=3;gc.gridwidth=4; fields.add(btnRow,gc);
        outer.add(fields, BorderLayout.CENTER);
        return outer;
    }

    private JPanel buildLateReturnPanel() {
        JPanel outer = new JPanel(new BorderLayout(0,6));
        outer.setOpaque(false);
        outer.add(UITheme.sectionLabel("Process Late Return"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.DIVIDER,1),
            BorderFactory.createEmptyBorder(10,12,10,12)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets=new Insets(8,8,8,8); gc.fill=GridBagConstraints.HORIZONTAL;

        tfLateRentalID=UITheme.inputField(); tfActualReturn=UITheme.inputField();
        af(fields,gc,"Rental ID:", tfLateRentalID, 0,0);
        af(fields,gc,"Actual Return (YYYY-MM-DD):", tfActualReturn, 1,0);

        JLabel note = new JLabel("<html><i>Penalty = 1.5× daily rate × overdue days.<br>Rental status updated automatically.</i></html>");
        note.setFont(UITheme.F_SMALL); note.setForeground(UITheme.TEXT_MID);
        gc.gridx=0;gc.gridy=2;gc.gridwidth=2; fields.add(note,gc);

        JButton btnProcess=UITheme.warningBtn("Process Late Return");
        btnProcess.setPreferredSize(new Dimension(200,34));
        btnProcess.addActionListener(e->processLate());
        gc.gridy=3; fields.add(btnProcess,gc);

        outer.add(fields, BorderLayout.CENTER);
        return outer;
    }

    private void af(JPanel p,GridBagConstraints gc,String lbl,JComponent comp,int row,int col){
        gc.gridwidth=1; gc.gridx=col; gc.gridy=row; gc.weightx=0; JLabel _lbl=new JLabel(lbl); _lbl.setForeground(UITheme.TEXT_DARK); p.add(_lbl,gc);
        gc.gridx=col+1; gc.weightx=1; p.add(comp,gc);
    }

    private void loadTable(){
        tableModel.setRowCount(0);
        try{ for(Rental r:dao.getAllRentals()) tableModel.addRow(new Object[]{r.getRentalID(),r.getCustomerID(),r.getAgentID(),r.getStartDate(),r.getEndDate(),r.getStatus(),String.format("%.2f",r.getTotalCost())}); }
        catch(SQLException ex){err("Load failed: "+ex.getMessage());}
    }

    private void createRental(){
        if(tfCustomerID.getText().isBlank()||tfAgentID.getText().isBlank()||tfStartDate.getText().isBlank()||tfEndDate.getText().isBlank()||tfVehicleIDs.getText().isBlank()){err("All fields required.");return;}
        try{ String res=dao.createRentalSP(Integer.parseInt(tfCustomerID.getText().trim()),Integer.parseInt(tfAgentID.getText().trim()),tfStartDate.getText().trim(),tfEndDate.getText().trim(),tfVehicleIDs.getText().trim());
            ok(res); clearForm(); loadTable(); }catch(Exception ex){err("Error: "+ex.getMessage());}
    }

    private void updateStatus(){
        int row=table.getSelectedRow(); if(row<0){err("Select a rental.");return;}
        try{ if(dao.updateRentalStatus((int)tableModel.getValueAt(row,0),(String)cbStatus.getSelectedItem())){ok("Status updated.");loadTable();}else err("Update failed."); }
        catch(SQLException ex){err("Error: "+ex.getMessage());}
    }

    private void deleteRental(){
        int row=table.getSelectedRow(); if(row<0){err("Select a rental.");return;}
        int id=(int)tableModel.getValueAt(row,0);
        if(JOptionPane.showConfirmDialog(this,"Delete Rental ID "+id+"?","Confirm",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION) return;
        try{ if(dao.deleteRental(id)){ok("Deleted.");clearForm();loadTable();}else err("Delete failed."); }
        catch(SQLException ex){err("Error: "+ex.getMessage());}
    }

    private void processLate(){
        if(tfLateRentalID.getText().isBlank()||tfActualReturn.getText().isBlank()){err("Rental ID and return date required.");return;}
        try{ String res=dao.processLateReturn(Integer.parseInt(tfLateRentalID.getText().trim()),tfActualReturn.getText().trim());
            ok(res); tfLateRentalID.setText(""); tfActualReturn.setText(""); loadTable(); }
        catch(Exception ex){err("Error: "+ex.getMessage());}
    }

    private void populateForm(){
        int row=table.getSelectedRow(); if(row<0) return;
        tfCustomerID.setText(String.valueOf(tableModel.getValueAt(row,1)));
        tfAgentID.setText(String.valueOf(tableModel.getValueAt(row,2)));
        tfStartDate.setText((String)tableModel.getValueAt(row,3));
        tfEndDate.setText((String)tableModel.getValueAt(row,4));
        cbStatus.setSelectedItem(tableModel.getValueAt(row,5));
        tfLateRentalID.setText(String.valueOf(tableModel.getValueAt(row,0)));
    }

    private void clearForm(){
        for(JTextField f:new JTextField[]{tfCustomerID,tfAgentID,tfStartDate,tfEndDate,tfVehicleIDs}) f.setText("");
        cbStatus.setSelectedIndex(0); table.clearSelection();
    }

    private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
    private void ok(String m) {JOptionPane.showMessageDialog(this,m,"Success",JOptionPane.INFORMATION_MESSAGE);}
}
