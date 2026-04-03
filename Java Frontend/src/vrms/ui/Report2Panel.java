package vrms.ui;

import vrms.dao.ReportDAO;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class Report2Panel extends JPanel {
    private final ReportDAO dao = new ReportDAO();
    private JTable table; private DefaultTableModel tableModel;
    private JLabel lblStatus; private JLabel[] kpiLabels;

    public Report2Panel() {
        setLayout(new BorderLayout(0,0)); setBackground(UITheme.BG);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(),  BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel p = UITheme.panelHeader("Report 2 — Branch Performance & Agent Productivity");
        JTextArea desc = new JTextArea("Ranks each branch by revenue, rentals, agent count and average revenue per agent.  |  Tables: BRANCH → REGION → RENTAL_AGENT → RENTAL");
        desc.setFont(UITheme.F_SMALL); desc.setForeground(new Color(170,200,230));
        desc.setEditable(false); desc.setOpaque(false); desc.setLineWrap(true); desc.setWrapStyleWord(true);

        JPanel kpiBar = new JPanel(new FlowLayout(FlowLayout.LEFT,20,4));
        kpiBar.setBackground(UITheme.CORP_MID);
        kpiLabels = new JLabel[3];
        for(int i=0;i<3;i++){
            kpiLabels[i]=new JLabel(new String[]{"Branches: —","Total Revenue: —","Top Branch: —"}[i]);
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
        tableModel = new DefaultTableModel(ReportDAO.getReport2Headers(),0){public boolean isCellEditable(int r,int c){return false;}};
        table = new JTable(tableModel); UITheme.styleTable(table);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer(){
            {setHorizontalAlignment(SwingConstants.RIGHT);}
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                if(!s) setBackground(r%2==0?UITheme.ROW_EVEN:UITheme.ROW_ODD); return this;}
        };
        for(int col:new int[]{0,4,5,6,7}) table.getColumnModel().getColumn(col).setCellRenderer(right);
        // Colour revenue column
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer(){
            {setHorizontalAlignment(SwingConstants.RIGHT);}
            public Component getTableCellRendererComponent(JTable t,Object val,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(t,val,sel,foc,row,col);
                if(!sel){ setBackground(row%2==0?UITheme.ROW_EVEN:UITheme.ROW_ODD);
                    if(val!=null){ try{ double v=Double.parseDouble(val.toString().replace("R","").trim());
                        setForeground(v>8000?UITheme.SUCCESS:v>3000?UITheme.CORP_BLUE:UITheme.DANGER);
                    }catch(NumberFormatException ignored){} }
                } return this;
            }
        });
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
            protected Object[][] doInBackground() throws Exception { return dao.getReport2_BranchPerformance(); }
            protected void done(){
                try{ Object[][] data=get(); double tot=0; String top=""; double max=-1;
                    for(Object[] row:data){
                        double rev=row[6]==null?0:((Number)row[6]).doubleValue();
                        double avg=row[7]==null?0:((Number)row[7]).doubleValue();
                        tot+=rev; if(rev>max){max=rev;top=row[1]!=null?row[1].toString():"";}
                        row[6]="R "+String.format("%.2f",rev); row[7]="R "+String.format("%.2f",avg);
                        tableModel.addRow(row);
                    }
                    kpiLabels[0].setText("Branches: "+data.length);
                    kpiLabels[1].setText("Total Revenue: R "+String.format("%.2f",tot));
                    kpiLabels[2].setText("Top Branch: "+top);
                    lblStatus.setText("OK  "+data.length+" branch(es) loaded."); lblStatus.setForeground(UITheme.SUCCESS);
                }catch(Exception ex){ lblStatus.setText("X  "+ex.getMessage()); lblStatus.setForeground(UITheme.DANGER); }
            }
        }.execute();
    }
}
