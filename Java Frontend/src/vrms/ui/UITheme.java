package vrms.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

/**
 * UI Theme
 */
public class UITheme {

    // ── Colour system ─────────────────────────────────────────────────────────
    public static final Color PAGE_BG      = new Color(242, 242, 247);   
    public static final Color CARD_BG      = Color.WHITE;
    public static final Color SIDEBAR_BG   = new Color(28,  28,  30);    
    public static final Color TOPBAR_BG    = new Color(28,  28,  30);

    public static final Color BLUE         = new Color(0,  122, 255);   
    public static final Color GREEN        = new Color(52, 199, 89);     
    public static final Color RED          = new Color(255, 59, 48);     
    public static final Color ORANGE       = new Color(255,149, 0);      
    public static final Color PURPLE       = new Color(88,  86, 214);    
    public static final Color TEAL         = new Color(90, 200, 250);    

    public static final Color LABEL_PRI    = new Color(28,  28,  30);    
    public static final Color LABEL_SEC    = new Color(60,  60,  67);    
    public static final Color LABEL_TER    = new Color(99,  99, 102);    
    public static final Color LABEL_QUAT   = new Color(174,174,178);     
    public static final Color SEPARATOR    = new Color(198,198,200);
    public static final Color FILL_PRI     = new Color(120,120,128, 36); 
    public static final Color FILL_SEC     = new Color(120,120,128, 20);

    public static final Color ROW_ODD      = new Color(250,250,252);
    public static final Color ROW_EVEN     = Color.WHITE;
    public static final Color SEL_BG       = new Color(0, 122, 255, 30);

    // Aliases for backward compat
    public static final Color BG           = PAGE_BG;
    public static final Color SUCCESS      = GREEN;
    public static final Color DANGER       = RED;
    public static final Color WARNING      = ORANGE;
    public static final Color CORP_BLUE    = BLUE;
    public static final Color CORP_DARK    = SIDEBAR_BG;
    public static final Color CORP_MID     = new Color(44, 44, 46);
    public static final Color TEXT_DARK    = LABEL_PRI;
    public static final Color TEXT_MID     = LABEL_SEC;
    public static final Color TEXT_LIGHT   = LABEL_QUAT;
    public static final Color DIVIDER      = SEPARATOR;

    // ── Typography ────────────────────────────────────────────────────────────
    public static final Font F_LARGE_TITLE = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font F_TITLE1      = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font F_TITLE2      = new Font("Segoe UI", Font.BOLD,  18);
    public static final Font F_TITLE3      = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font F_HEADLINE    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font F_BODY        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font F_CALLOUT     = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font F_SUBHEAD     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font F_FOOTNOTE    = new Font("Segoe UI", Font.PLAIN, 10);
    public static final Font F_CAPTION     = new Font("Segoe UI", Font.PLAIN,  9);

    // Aliases
    public static final Font F_APPNAME  = F_TITLE2;
    public static final Font F_HEADING  = F_HEADLINE;
    public static final Font F_SMALL    = F_SUBHEAD;
    public static final Font F_LABEL    = F_HEADLINE;
    public static final Font F_NAV      = F_CALLOUT;
    public static final Font F_TITLE    = F_TITLE1;

    public static void apply() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        UIManager.put("Panel.background",       PAGE_BG);
        UIManager.put("Button.font",            F_BODY);
        UIManager.put("Label.font",             F_BODY);
        UIManager.put("Label.foreground",       LABEL_PRI);
        UIManager.put("TextField.font",         F_BODY);
        UIManager.put("TextField.foreground",   LABEL_PRI);
        UIManager.put("PasswordField.font",     F_BODY);
        UIManager.put("ComboBox.font",          F_BODY);
        UIManager.put("ComboBox.foreground",    LABEL_PRI);
        UIManager.put("TextArea.font",          F_BODY);
        UIManager.put("Table.font",             F_BODY);
        UIManager.put("TableHeader.font",       F_HEADLINE);
        UIManager.put("TabbedPane.font",        F_BODY);
        UIManager.put("OptionPane.background",  PAGE_BG);
        UIManager.put("ScrollPane.background",  PAGE_BG);
    }

    // ── Buttons ───────────────────────────────────────────────────────────────
    public static JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setFont(F_HEADLINE);
        b.setBackground(bg);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(160, 50));
        b.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        return b;
    }
    public static JButton primaryBtn(String t) { return btn(t, BLUE); }
    public static JButton successBtn(String t) { return btn(t, GREEN); }
    public static JButton accentBtn(String t)  { return btn(t, PURPLE); }
    public static JButton dangerBtn(String t)  { return btn(t, RED); }
    public static JButton warningBtn(String t) { return btn(t, ORANGE); }
    public static JButton darkBtn(String t)    { return btn(t, new Color(72,72,74)); }

    /** Ghost / text-style link button */
    public static JButton linkBtn(String t) {
        JButton b = new JButton(t);
        b.setFont(F_CALLOUT); b.setForeground(BLUE);
        b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Input fields ──────────────────────────────────────────────────────────
    public static JTextField inputField() {
        JTextField f = new JTextField();
        f.setFont(F_BODY); f.setForeground(LABEL_PRI); f.setBackground(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SEPARATOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }
    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(F_BODY); f.setBackground(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SEPARATOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }
    public static JComboBox<String> comboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(F_BODY); cb.setBackground(Color.WHITE); cb.setForeground(LABEL_PRI);
        return cb;
    }

    // ── Table ─────────────────────────────────────────────────────────────────
    public static void styleTable(JTable t) {
        t.setRowHeight(30); t.setFont(F_BODY); t.setGridColor(new Color(230,230,235));
        t.setSelectionBackground(SEL_BG); t.setSelectionForeground(LABEL_PRI);
        t.setShowGrid(true); t.setIntercellSpacing(new Dimension(0,1));
        t.setFillsViewportHeight(true); t.setBackground(Color.WHITE);

        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(248,248,250));
        h.setForeground(LABEL_SEC);
        h.setFont(F_SUBHEAD);
        h.setPreferredSize(new Dimension(0, 32));
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            { setHorizontalAlignment(SwingConstants.LEFT); setOpaque(true); }
            public Component getTableCellRendererComponent(JTable tbl,Object val,boolean sel,boolean foc,int row,int col) {
                setText(val==null?"":val.toString().toUpperCase());
                setBackground(new Color(248,248,250));
                setForeground(LABEL_TER);
                setFont(new Font("Segoe UI", Font.BOLD, 10));
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,1,0,SEPARATOR),
                    BorderFactory.createEmptyBorder(0,10,0,10)));
                return this;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl,Object val,boolean sel,boolean foc,int row,int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                if (!sel) { setBackground(row%2==0?ROW_EVEN:ROW_ODD); setForeground(LABEL_PRI); }
                setBorder(BorderFactory.createEmptyBorder(0,10,0,10));
                return this;
            }
        });
    }

    public static JScrollPane tableScroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(SEPARATOR, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    // ── Labels ────────────────────────────────────────────────────────────────
    public static JLabel titleLabel(String t)   { JLabel l=new JLabel(t); l.setFont(F_TITLE1);   l.setForeground(LABEL_PRI); return l; }
    public static JLabel sectionLabel(String t) { JLabel l=new JLabel(t); l.setFont(F_HEADLINE);  l.setForeground(LABEL_PRI); return l; }
    public static JLabel fieldLabel(String t)   { JLabel l=new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,11)); l.setForeground(LABEL_TER); return l; }

    public static JSeparator divider() { JSeparator s=new JSeparator(); s.setForeground(SEPARATOR); return s; }
    public static Border emptyBorder(int v,int h) { return BorderFactory.createEmptyBorder(v,h,v,h); }
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SEPARATOR,1),
            BorderFactory.createEmptyBorder(14,16,14,16));
    }

    /** Apple-style grouped section panel (white card on grey bg) */
    public static JPanel groupedSection() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SEPARATOR,1),
            BorderFactory.createEmptyBorder(16,18,16,18)));
        return p;
    }

    /** Dark header bar */
    public static JPanel panelHeader(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(TOPBAR_BG);
        p.setBorder(BorderFactory.createEmptyBorder(12,20,12,20));
        p.setPreferredSize(new Dimension(0,50));
        JLabel lbl = new JLabel(title); lbl.setFont(F_TITLE3); lbl.setForeground(Color.WHITE);
        p.add(lbl, BorderLayout.WEST);
        return p;
    }
}
