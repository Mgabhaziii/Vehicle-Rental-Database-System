package vrms.ui;

import vrms.util.Session;
import javax.swing.*;
import java.awt.*;

public class StaffDashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel     contentArea;
    private JButton    activeBtn;

    static final String P_HOME="HOME",P_VEH="VEH",P_RENT="RENT",P_CUST="CUST",P_RPT1="RPT1",P_RPT2="RPT2",P_RPT3="RPT3";

    public StaffDashboard() {
        super("Mgabhazi — Staff Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setSize(1200,760); setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAGE_BG);
        root.add(buildTopBar(), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout());
        body.add(buildSidebar(), BorderLayout.WEST);
        body.add(buildContent(), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        showPanel(P_HOME);
    }

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.TOPBAR_BG);
        p.setBorder(BorderFactory.createEmptyBorder(0,24,0,24));
        p.setPreferredSize(new Dimension(0,50));
        JLabel lbl = new JLabel("Mgabhazi Vehicle Rentals — Staff");
        lbl.setFont(UITheme.F_TITLE3); lbl.setForeground(Color.WHITE);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,14,8)); right.setOpaque(false);
        String role = Session.getStaffRole().isEmpty()?"":("  ["+Session.getStaffRole()+"]");
        JLabel usr = new JLabel(Session.getUserName()+role); usr.setFont(UITheme.F_CALLOUT); usr.setForeground(new Color(174,174,178));
        JButton btn = UITheme.btn("Sign Out", UITheme.RED); btn.setPreferredSize(new Dimension(88,32)); btn.setFont(UITheme.F_SUBHEAD);
        btn.addActionListener(e -> logout());
        right.add(usr); right.add(btn);
        p.add(lbl,BorderLayout.WEST); p.add(right,BorderLayout.EAST);
        return p;
    }

    private JPanel buildSidebar() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(new Color(28,28,30)); p.setPreferredSize(new Dimension(196,0));
        p.setBorder(BorderFactory.createEmptyBorder(16,0,16,0));

        addSection(p,"MAIN");       addNav(p,"Dashboard",    P_HOME);
        addSection(p,"OPERATIONS"); addNav(p,"Vehicle Fleet",P_VEH);
                                    addNav(p,"Rentals",      P_RENT);
                                    addNav(p,"Customers",    P_CUST);
        addSection(p,"REPORTS");    addNav(p,"Customer Revenue",   P_RPT1);
                                    addNav(p,"Branch Performance", P_RPT2);
                                    addNav(p,"Fleet Financials",   P_RPT3);
        p.add(Box.createVerticalGlue());
        JLabel ver = new JLabel("  VRMS v2  |  COMP306");
        ver.setFont(UITheme.F_FOOTNOTE); ver.setForeground(new Color(72,72,74));
        ver.setAlignmentX(Component.LEFT_ALIGNMENT); ver.setMaximumSize(new Dimension(196,16));
        p.add(ver);
        return p;
    }

    private void addSection(JPanel p, String title) {
        p.add(Box.createRigidArea(new Dimension(0,16)));
        JLabel l = new JLabel("   "+title);
        l.setFont(new Font("Segoe UI",Font.BOLD,10)); l.setForeground(new Color(99,99,102));
        l.setAlignmentX(Component.LEFT_ALIGNMENT); l.setMaximumSize(new Dimension(196,16));
        p.add(l); p.add(Box.createRigidArea(new Dimension(0,4)));
    }

    private void addNav(JPanel p, String label, String pid) {
        JButton b = new JButton(label);
        b.setFont(UITheme.F_CALLOUT); b.setForeground(new Color(210,210,215));
        b.setBackground(new Color(28,28,30)); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT); b.setMaximumSize(new Dimension(196,36));
        b.setBorder(BorderFactory.createEmptyBorder(6,20,6,8));
        b.addActionListener(e -> {
            if (activeBtn!=null) { activeBtn.setBackground(new Color(28,28,30)); activeBtn.setForeground(new Color(210,210,215)); }
            b.setBackground(UITheme.BLUE); b.setForeground(Color.WHITE); activeBtn=b; showPanel(pid);
        });
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { if(b!=activeBtn) b.setBackground(new Color(44,44,46)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { if(b!=activeBtn) b.setBackground(new Color(28,28,30)); }
        });
        p.add(b); p.add(Box.createRigidArea(new Dimension(0,2)));
    }

    private JPanel buildContent() {
        cardLayout=new CardLayout(); contentArea=new JPanel(cardLayout);
        contentArea.setBackground(UITheme.PAGE_BG);
        contentArea.add(buildHome(),         P_HOME);
        contentArea.add(new VehiclePanel(),  P_VEH);
        contentArea.add(new RentalPanel(),   P_RENT);
        contentArea.add(new CustomerPanel(), P_CUST);
        contentArea.add(new Report1Panel(),  P_RPT1);
        contentArea.add(new Report2Panel(),  P_RPT2);
        contentArea.add(new Report3Panel(),  P_RPT3);
        return contentArea;
    }

    private JPanel buildHome() {
        JPanel p = new JPanel(new BorderLayout(0,24));
        p.setBackground(UITheme.PAGE_BG);
        p.setBorder(BorderFactory.createEmptyBorder(32,40,32,40));

        JLabel welcome = new JLabel("Welcome back, "+Session.getUserName());
        welcome.setFont(UITheme.F_LARGE_TITLE); welcome.setForeground(UITheme.LABEL_PRI);
        JLabel sub = new JLabel("Staff Management Portal  —  "+Session.getStaffRole());
        sub.setFont(UITheme.F_BODY); sub.setForeground(UITheme.LABEL_TER);
        JSeparator sep = UITheme.divider(); sep.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));

        JPanel top = new JPanel(); top.setLayout(new BoxLayout(top,BoxLayout.Y_AXIS)); top.setOpaque(false);
        top.add(welcome); top.add(Box.createRigidArea(new Dimension(0,4))); top.add(sub);
        top.add(Box.createRigidArea(new Dimension(0,16))); top.add(sep);
        p.add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2,3,16,16)); grid.setOpaque(false);
        grid.add(card("Vehicle Fleet",     "Add and manage the full fleet — cars, vans, motorcycles, trucks.",         UITheme.BLUE,   P_VEH));
        grid.add(card("Rentals",           "Create rentals, process late returns and apply penalties.",                UITheme.PURPLE, P_RENT));
        grid.add(card("Customers",         "Full CRUD for individual, corporate and VIP customers.",                   UITheme.GREEN,  P_CUST));
        grid.add(card("Customer Revenue",  "Top-spending customers with rental history and vehicle breakdown.",        UITheme.ORANGE, P_RPT1));
        grid.add(card("Branch Performance","Revenue ranking by branch, agent count and average contribution.",         UITheme.TEAL,   P_RPT2));
        grid.add(card("Fleet Financials",  "Maintenance cost vs. rental revenue — net contribution per vehicle.",     UITheme.RED,    P_RPT3));
        p.add(grid, BorderLayout.CENTER);

        JLabel footer = new JLabel("COMP306: Database Systems  |  University of KwaZulu-Natal", SwingConstants.CENTER);
        footer.setFont(UITheme.F_FOOTNOTE); footer.setForeground(UITheme.LABEL_QUAT);
        p.add(footer, BorderLayout.SOUTH);
        return p;
    }

    private JPanel card(String heading, String desc, Color accent, String pid) {
        JPanel c = new JPanel(new BorderLayout(0,10));
        c.setBackground(UITheme.CARD_BG);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.SEPARATOR,1),
            BorderFactory.createEmptyBorder(18,18,18,18)));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel h = new JLabel(heading); h.setFont(UITheme.F_TITLE3); h.setForeground(accent);
        JLabel d = new JLabel("<html><p style='width:160px'>"+desc+"</p></html>");
        d.setFont(UITheme.F_SUBHEAD); d.setForeground(UITheme.LABEL_TER);
        JLabel arrow = new JLabel("Open  >"); arrow.setFont(UITheme.F_SUBHEAD); arrow.setForeground(accent);

        c.add(h, BorderLayout.NORTH); c.add(d, BorderLayout.CENTER); c.add(arrow, BorderLayout.SOUTH);
        c.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { c.setBackground(new Color(248,248,252)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { c.setBackground(UITheme.CARD_BG); }
            public void mouseClicked(java.awt.event.MouseEvent e) { showPanel(pid); }
        });
        return c;
    }

    void showPanel(String id) { cardLayout.show(contentArea,id); }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this,"Sign out?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            Session.logout(); LandingScreen landing=new LandingScreen(); dispose(); new LoginScreen(landing,true).setVisible(true);
        }
    }
}
