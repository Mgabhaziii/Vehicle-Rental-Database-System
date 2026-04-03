package vrms.ui;

import vrms.dao.ReportDAO;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class Report3Panel extends JPanel {
    private final ReportDAO dao = new ReportDAO();
    private JTable table; private DefaultTableModel tableModel;
    private JLabel lblStatus; private JLabel[] kpiLabels;

    public Report3Panel() {
        setLayout(new BorderLayout(0,0)); setBackground(UITheme.BG);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(),  BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel p = UITheme.panelHeader("Report 3 — Fleet Maintenance Cost vs. Rental Revenue");
        JTextArea desc = new JTextArea("Compares maintenance cost vs. rental revenue per vehicle, showing net financial contribution.  |  Tables: VEHICLE → FLEET_MANAGER → MAINTENANCE → RENTAL_VEHICLE → RENTAL");
        desc.setFont(UITheme.F_SMALL); desc.setForeground(new Color(170,200,230));
        desc.setEditable(false); desc.setOpaque(false); desc.setLineWrap(true); desc.setWrapStyleWord(true);

        JPanel kpiBar = new JPanel(new FlowLayout(FlowLayout.LEFT,24,4));
        kpiBar.setBackground(UITheme.CORP_MID);
        kpiLabels = new JLabel[4];
        for(int i=0;i<4;i++){
            kpiLabels[i]=new JLabel(new String[]{"Fleet: —","Maint Cost: —","Revenue: —","Net: —"}[i]);
            kpiLabels[i].setFont(UITheme.F_HEADING); kpiLabels[i].setForeground(new Color(200,220,245));
            kpiBar.add(kpiLabels[i]);
        }

        JButton btnRun = UITheme.successBtn("Run Report");
        btnRun.setPreferredSize(new Dimension(150,34)); btnRun.addActionListener(e->runReport());

        JPanel inner = new JPanel(new BorderLayout(0,4)); inner.setOpaque(false);
        inner.add(desc, BorderLayout.CENTER); inner.add(kpiBar, BorderLayout.SOUTH);
        p.add(inner, BorderLayout.CENTER); p.add(btnRun, BorderLayout.EAST);
        return p;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(ReportDAO.getReport3Headers(),0){public boolean isCellEditable(int r,int c){return false;}};
        table = new JTable(tableModel); UITheme.styleTable(table);
        // Net contribution — green/red
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer(){
            {setHorizontalAlignment(SwingConstants.RIGHT);}
            public Component getTableCellRendererComponent(JTable t,Object val,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(t,val,sel,foc,row,col);
                if(!sel){ setBackground(row%2==0?UITheme.ROW_EVEN:UITheme.ROW_ODD);
                    if(val!=null){ try{ double v=Double.parseDouble(val.toString().replace("R","").trim());
                        setForeground(v>=0?UITheme.SUCCESS:UITheme.DANGER); setFont(UITheme.F_HEADING);
                    }catch(NumberFormatException ignored){ setForeground(UITheme.TEXT_DARK); } }
                } return this;
            }
        });
        DefaultTableCellRenderer right = new DefaultTableCellRenderer(){
            {setHorizontalAlignment(SwingConstants.RIGHT);}
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                if(!s) setBackground(r%2==0?UITheme.ROW_EVEN:UITheme.ROW_ODD); return this;}
        };
        for(int col:new int[]{0,5,6,8}) table.getColumnModel().getColumn(col).setCellRenderer(right);
        return UITheme.tableScroll(table);
    }

    private JPanel buildFooter(){
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT)); p.setBackground(UITheme.BG);
        lblStatus=new JLabel("Press 'Run Report' to load data.");
        lblStatus.setFont(UITheme.F_SMALL); lblStatus.setForeground(UITheme.TEXT_MID);
        p.add(lblStatus); return p;
    }

    private void runReport(){
        lblStatus.setText("Loading..."); tableModel.setRowCount(0);
        new SwingWorker<Object[][],Void>(){
            protected Object[][] doInBackground() throws Exception { return dao.getReport3_FleetFinancials(); }
            protected void done(){
                try{ Object[][] data=get(); double tM=0,tR=0,tN=0;
                    for(Object[] row:data){
                        double m=row[5]==null?0:((Number)row[5]).doubleValue();
                        double r=row[6]==null?0:((Number)row[6]).doubleValue();
                        double n=row[7]==null?0:((Number)row[7]).doubleValue();
                        tM+=m;tR+=r;tN+=n;
                        row[5]="R "+String.format("%.2f",m); row[6]="R "+String.format("%.2f",r); row[7]="R "+String.format("%.2f",n);
                        tableModel.addRow(row);
                    }
                    kpiLabels[0].setText("Fleet: "+data.length);
                    kpiLabels[1].setText("Maint: R "+String.format("%.2f",tM));
                    kpiLabels[2].setText("Revenue: R "+String.format("%.2f",tR));
                    kpiLabels[3].setText("Net: R "+String.format("%.2f",tN));
                    kpiLabels[3].setForeground(tN>=0?UITheme.SUCCESS:UITheme.DANGER);
                    lblStatus.setText("OK  "+data.length+" vehicle(s).  Green = profit, Red = loss."); lblStatus.setForeground(UITheme.SUCCESS);
                }catch(Exception ex){ lblStatus.setText("X  "+ex.getMessage()); lblStatus.setForeground(UITheme.DANGER); }
            }
        }.execute();
    }
}
