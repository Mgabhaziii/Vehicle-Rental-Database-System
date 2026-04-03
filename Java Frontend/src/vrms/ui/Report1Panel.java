package vrms.ui;

import vrms.dao.ReportDAO;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class Report1Panel extends JPanel {
    private final ReportDAO dao = new ReportDAO();
    private JTable table; private DefaultTableModel tableModel; private JLabel lblStatus;

    public Report1Panel() {
        setLayout(new BorderLayout(0,0)); setBackground(UITheme.BG);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(),  BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel p = UITheme.panelHeader("Report 1 — Top Revenue-Generating Customers");
        JTextArea desc = new JTextArea("Shows each customer's total spend, rentals, average cost, and vehicle types rented.  |  Tables: CUSTOMER → RENTAL → RENTAL_VEHICLE → VEHICLE");
        desc.setFont(UITheme.F_SMALL); desc.setForeground(new Color(170,200,230));
        desc.setEditable(false); desc.setOpaque(false); desc.setLineWrap(true); desc.setWrapStyleWord(true);
        JButton btnRun = UITheme.successBtn("Run Report");
        btnRun.setPreferredSize(new Dimension(150,34)); btnRun.addActionListener(e->runReport());
        p.add(desc, BorderLayout.CENTER); p.add(btnRun, BorderLayout.EAST);
        return p;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(ReportDAO.getReport1Headers(),0){public boolean isCellEditable(int r,int c){return false;}};
        table = new JTable(tableModel); UITheme.styleTable(table);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer(){
            {setHorizontalAlignment(SwingConstants.RIGHT);}
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                if(!s) setBackground(r%2==0?UITheme.ROW_EVEN:UITheme.ROW_ODD); return this;}
        };
        for(int col:new int[]{0,3,4,5}) table.getColumnModel().getColumn(col).setCellRenderer(right);
        return UITheme.tableScroll(table);
    }

    private JPanel buildFooter() {
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT)); p.setBackground(UITheme.BG);
        lblStatus=new JLabel("Press 'Run Report' to load data.");
        lblStatus.setFont(UITheme.F_SMALL); lblStatus.setForeground(UITheme.TEXT_MID);
        p.add(lblStatus); return p;
    }

    private void runReport() {
        lblStatus.setText("Loading..."); lblStatus.setForeground(UITheme.TEXT_MID);
        tableModel.setRowCount(0);
        new SwingWorker<Object[][],Void>(){
            protected Object[][] doInBackground() throws Exception { return dao.getReport1_TopCustomers(); }
            protected void done(){
                try{ Object[][] data=get();
                    for(Object[] row:data){
                        if(row[4]!=null) row[4]="R "+String.format("%.2f",((Number)row[4]).doubleValue());
                        if(row[5]!=null) row[5]="R "+String.format("%.2f",((Number)row[5]).doubleValue());
                        tableModel.addRow(row);
                    }
                    lblStatus.setText("OK  "+data.length+" customer(s) found.");
                    lblStatus.setForeground(UITheme.SUCCESS);
                }catch(Exception ex){ lblStatus.setText("X  Error: "+ex.getMessage()); lblStatus.setForeground(UITheme.DANGER); }
            }
        }.execute();
    }
}
