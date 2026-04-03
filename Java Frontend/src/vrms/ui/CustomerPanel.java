package vrms.ui;

import vrms.dao.CustomerDAO;
import vrms.model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerPanel extends JPanel {

    private final CustomerDAO dao = new CustomerDAO();
    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField  tfName, tfPhone, tfEmail, tfAddress;
    private JComboBox<String> cbType;
    private JTextField  tfDOB, tfCompany, tfTaxID;
    private JComboBox<String> cbMembership;
    private JLabel      lblDOB, lblCompany, lblTaxID, lblMembership;
    private JPanel      subtypePanel;
    private static final String[] COLS = {"ID","Name","Phone","Email","Address","Registered","Type"};

    public CustomerPanel() {
        setLayout(new BorderLayout(0,0));
        setBackground(UITheme.BG);
        add(UITheme.panelHeader("Customer Management"), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        loadTable();
    }

    private JSplitPane buildCenter() {
        // Table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BG);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(12,14,0,14));

        JPanel tbar = new JPanel(new FlowLayout(FlowLayout.LEFT,10,6));
        tbar.setBackground(Color.WHITE);
        tbar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.DIVIDER));
        tbar.add(UITheme.sectionLabel("All Customers"));
        JButton btnRef = UITheme.primaryBtn("Refresh");
        btnRef.setPreferredSize(new Dimension(110,28));
        btnRef.addActionListener(e -> loadTable());
        tbar.add(Box.createHorizontalStrut(12)); tbar.add(btnRef);

        tableModel = new DefaultTableModel(COLS,0){public boolean isCellEditable(int r,int c){return false;}};
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())populateForm();});
        tablePanel.add(tbar, BorderLayout.NORTH);
        tablePanel.add(UITheme.tableScroll(table), BorderLayout.CENTER);

        // Form
        JPanel formPanel = buildForm();
        formPanel.setBorder(BorderFactory.createEmptyBorder(0,14,10,14));

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, formPanel);
        sp.setDividerLocation(300); sp.setDividerSize(5); sp.setBorder(null);
        return sp;
    }

    private JPanel buildForm() {
        JPanel outer = new JPanel(new BorderLayout(10,6));
        outer.setBackground(UITheme.BG);
        outer.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        outer.add(UITheme.sectionLabel("Add / Edit Customer"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.DIVIDER,1),
            BorderFactory.createEmptyBorder(12,14,12,14)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets=new Insets(5,8,5,8); gc.fill=GridBagConstraints.HORIZONTAL;

        tfName    = UITheme.inputField(); tfPhone   = UITheme.inputField();
        tfEmail   = UITheme.inputField(); tfAddress = UITheme.inputField();
        cbType    = UITheme.comboBox(new String[]{"Individual","Corporate","VIP"});
        cbType.addActionListener(e->updateSubtype());

        af(fields,gc,"Name:",    tfName,    0,0); af(fields,gc,"Phone:", tfPhone,   0,2);
        af(fields,gc,"Email:",   tfEmail,   1,0); af(fields,gc,"Address:",tfAddress,1,2);
        af(fields,gc,"Type:",    cbType,    2,0);

        subtypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        subtypePanel.setOpaque(false);
        tfDOB=UITheme.inputField();     lblDOB=UITheme.fieldLabel("Date of Birth (YYYY-MM-DD):");
        tfCompany=UITheme.inputField(); lblCompany=UITheme.fieldLabel("Company Name:");
        tfTaxID=UITheme.inputField();   lblTaxID=UITheme.fieldLabel("Tax ID:");
        cbMembership=UITheme.comboBox(new String[]{"Silver","Gold","Platinum"});
        lblMembership=UITheme.fieldLabel("Membership Level:");

        gc.gridx=0;gc.gridy=3;gc.gridwidth=4; fields.add(subtypePanel,gc);
        updateSubtype();

        JPanel btns = new JPanel(new GridLayout(2,2,8,8));
        btns.setOpaque(false); btns.setBorder(BorderFactory.createEmptyBorder(0,8,0,0));
        JButton btnAdd=UITheme.successBtn("+ Add");
        JButton btnUpd=UITheme.primaryBtn("Update");
        JButton btnDel=UITheme.dangerBtn("Delete");
        JButton btnClr=UITheme.darkBtn("Clear");
        btnAdd.setPreferredSize(new Dimension(140,36)); btnUpd.setPreferredSize(new Dimension(140,36));
        btnDel.setPreferredSize(new Dimension(140,36)); btnClr.setPreferredSize(new Dimension(140,36));
        btnAdd.addActionListener(e->addCustomer()); btnUpd.addActionListener(e->updateCustomer());
        btnDel.addActionListener(e->deleteCustomer()); btnClr.addActionListener(e->clearForm());
        btns.add(btnAdd); btns.add(btnUpd); btns.add(btnDel); btns.add(btnClr);

        outer.add(fields, BorderLayout.CENTER);
        outer.add(btns,   BorderLayout.EAST);
        return outer;
    }

    private void af(JPanel p,GridBagConstraints gc,String lbl,JComponent comp,int row,int col){
        gc.gridwidth=1; gc.gridx=col; gc.gridy=row; gc.weightx=0; JLabel _lbl=new JLabel(lbl); _lbl.setForeground(UITheme.TEXT_DARK); p.add(_lbl,gc);
        gc.gridx=col+1; gc.weightx=1; p.add(comp,gc);
    }

    private void updateSubtype(){
        subtypePanel.removeAll();
        switch((String)cbType.getSelectedItem()){
            case "Individual": subtypePanel.add(lblDOB); subtypePanel.add(tfDOB); break;
            case "Corporate":  subtypePanel.add(lblCompany); subtypePanel.add(tfCompany); subtypePanel.add(lblTaxID); subtypePanel.add(tfTaxID); break;
            default:           subtypePanel.add(lblMembership); subtypePanel.add(cbMembership); break;
        }
        subtypePanel.revalidate(); subtypePanel.repaint();
    }

    private void loadTable(){
        tableModel.setRowCount(0);
        try{ for(Customer c:dao.getAllCustomers()) tableModel.addRow(new Object[]{c.getCustomerID(),c.getName(),c.getPhone(),c.getEmail(),c.getAddress(),c.getRegDateTime(),c.getCustomerType()}); }
        catch(SQLException ex){ err("Load failed: "+ex.getMessage()); }
    }

    private void addCustomer(){
        if(!validateCommon()) return;
        try{
            Customer c=buildFromForm(); int id=dao.createCustomer(c);
            if(id<0){err("Insert failed.");return;}
            String t=(String)cbType.getSelectedItem();
            if("Individual".equals(t)){if(tfDOB.getText().isBlank()){err("DOB required.");return;} dao.createIndividual(id,tfDOB.getText().trim());}
            else if("Corporate".equals(t)){if(tfCompany.getText().isBlank()||tfTaxID.getText().isBlank()){err("Company & Tax ID required.");return;} dao.createCorporate(id,tfCompany.getText().trim(),tfTaxID.getText().trim());}
            else dao.createVIP(id,(String)cbMembership.getSelectedItem());
            ok("Customer added! ID: "+id); clearForm(); loadTable();
        }catch(SQLException ex){err("Error: "+ex.getMessage());}
    }

    private void updateCustomer(){
        int row=table.getSelectedRow(); if(row<0){err("Select a customer to update.");return;}
        if(!validateCommon()) return;
        try{ Customer c=buildFromForm(); c.setCustomerID((int)tableModel.getValueAt(row,0));
            if(dao.updateCustomer(c)){ok("Updated.");loadTable();}else err("Update failed."); }
        catch(SQLException ex){err("Error: "+ex.getMessage());}
    }

    private void deleteCustomer(){
        int row=table.getSelectedRow(); if(row<0){err("Select a customer to delete.");return;}
        int id=(int)tableModel.getValueAt(row,0);
        if(JOptionPane.showConfirmDialog(this,"Delete Customer ID "+id+"?","Confirm",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION) return;
        try{ if(dao.deleteCustomer(id)){ok("Deleted."); clearForm(); loadTable();}else err("Delete failed."); }
        catch(SQLException ex){err("Error: "+ex.getMessage());}
    }

    private Customer buildFromForm(){
        Customer c=new Customer(); c.setName(tfName.getText().trim()); c.setPhone(tfPhone.getText().trim());
        c.setEmail(tfEmail.getText().trim()); c.setAddress(tfAddress.getText().trim()); c.setCustomerType((String)cbType.getSelectedItem()); return c;
    }

    private void populateForm(){
        int row=table.getSelectedRow(); if(row<0) return;
        tfName.setText((String)tableModel.getValueAt(row,1)); tfPhone.setText((String)tableModel.getValueAt(row,2));
        tfEmail.setText((String)tableModel.getValueAt(row,3)); tfAddress.setText((String)tableModel.getValueAt(row,4));
        cbType.setSelectedItem(tableModel.getValueAt(row,6));
    }

    private boolean validateCommon(){
        if(tfName.getText().isBlank()||tfPhone.getText().isBlank()||tfEmail.getText().isBlank()||tfAddress.getText().isBlank()){err("Name, Phone, Email, Address required.");return false;} return true;
    }

    private void clearForm(){
        for(JTextField f:new JTextField[]{tfName,tfPhone,tfEmail,tfAddress,tfDOB,tfCompany,tfTaxID}) f.setText("");
        cbType.setSelectedIndex(0); cbMembership.setSelectedIndex(0); table.clearSelection();
    }

    private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
    private void ok(String m) {JOptionPane.showMessageDialog(this,m,"Success",JOptionPane.INFORMATION_MESSAGE);}
}
