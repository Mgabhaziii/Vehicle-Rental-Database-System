package vrms.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * This the first screen that pops out when you run the system
 * Left: branding & welcome copy. Right: two stacked portal cards.
 */
public class LandingScreen extends JFrame {

    public LandingScreen() {
        super("Mgabhazi Vehicle Rentals");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        // ── LEFT: Branding ────────────────────────────────────────────────────
        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(UITheme.SIDEBAR_BG);
        left.setBorder(BorderFactory.createEmptyBorder(52, 48, 48, 48));

        // Brand name
        JLabel brand = new JLabel("Mgabhazi", SwingConstants.CENTER);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 36));
        brand.setForeground(Color.WHITE);

       JLabel brandSub = new JLabel("Vehicle Rentals", SwingConstants.CENTER);
        brandSub.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        brandSub.setForeground(new Color(174, 174, 178));

        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandPanel.add(brand);
        brandPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        brandSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandPanel.add(brandSub);
        brandPanel.add(Box.createRigidArea(new Dimension(0, 36)));

        // Separator line
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(58, 58, 60));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        brandPanel.add(sep);
        brandPanel.add(Box.createRigidArea(new Dimension(0, 28)));

        // Welcome copy
        JTextArea copy = new JTextArea(
            "Welcome to Mgabhazi Vehicle Rentals, where we offer a wide range of " +
            "vehicle rentals from Supercars to Sports Cars to Vans to Trucks.\n\n" +
            "Sign in to browse and book your next vehicle rental."
        );
        copy.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        copy.setForeground(new Color(174, 174, 178));
        copy.setOpaque(false); copy.setEditable(false);
        copy.setLineWrap(true); copy.setWrapStyleWord(true);
        copy.setFocusable(false);
        brandPanel.add(copy);

        left.add(brandPanel, BorderLayout.NORTH);

        JLabel footer = new JLabel("Mgabhazi Database Systems");
        footer.setFont(UITheme.F_FOOTNOTE);
        footer.setForeground(new Color(72, 72, 74));
        left.add(footer, BorderLayout.SOUTH);

        // ── RIGHT: Portal cards ───────────────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UITheme.PAGE_BG);
        right.setBorder(BorderFactory.createEmptyBorder(40, 48, 40, 48));

        JPanel cards = new JPanel();
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
        cards.setOpaque(false);

        JLabel heading = new JLabel("Select your portal");
        heading.setFont(UITheme.F_TITLE1);
        heading.setForeground(UITheme.LABEL_PRI);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subhead = new JLabel("Choose how you would like to access the system.");
        subhead.setFont(UITheme.F_BODY);
        subhead.setForeground(UITheme.LABEL_TER);
        subhead.setAlignmentX(Component.LEFT_ALIGNMENT);

        cards.add(heading);
        cards.add(Box.createRigidArea(new Dimension(0, 6)));
        cards.add(subhead);
        cards.add(Box.createRigidArea(new Dimension(0, 32)));
        cards.add(buildPortalCard(
            "Customer Portal",
            "Book vehicles, view rental history,\ninvoices and available promotions.",
            UITheme.BLUE,
            "Enter as Customer",
            e -> openLogin(false)
        ));
        cards.add(Box.createRigidArea(new Dimension(0, 16)));
        cards.add(buildPortalCard(
            "Staff Portal",
            "Manage fleet, customers, rentals,\nbranches and view operational reports.",
            UITheme.GREEN,
            "Enter as Staff",
            e -> openLogin(true)
        ));

        right.add(cards);
        root.add(left);
        root.add(right);
        setContentPane(root);
    }

    private JPanel buildPortalCard(String title, String desc, Color accent,
                                    String btnLabel, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UITheme.CARD_BG);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.SEPARATOR, 1),
            BorderFactory.createEmptyBorder(20, 22, 20, 22)
        ));

        // Title
        JLabel lbl = new JLabel(title);
        lbl.setFont(UITheme.F_TITLE3);
        lbl.setForeground(accent);

        // Description
        JLabel dsc = new JLabel("<html>" + desc.replace("\n", "<br>") + "</html>");
        dsc.setFont(UITheme.F_CALLOUT);
        dsc.setForeground(UITheme.LABEL_TER);

        JPanel textPanel = new JPanel(new BorderLayout(0, 6));
        textPanel.setOpaque(false);
        textPanel.add(lbl, BorderLayout.NORTH);
        textPanel.add(dsc, BorderLayout.CENTER);

        // Button — sits below text, left-aligned, modest size
        JButton btn = UITheme.btn(btnLabel, accent);
        btn.setPreferredSize(new Dimension(180, 36));
        btn.setFont(UITheme.F_CALLOUT);
        btn.addActionListener(action);
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(btn);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(btnWrap,   BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { card.setBackground(new Color(248,248,252)); }
            public void mouseExited(MouseEvent e)  { card.setBackground(UITheme.CARD_BG); }
        });
        return card;
    }

    private void openLogin(boolean isStaff) {
        new LoginScreen(this, isStaff).setVisible(true);
        setVisible(false);
    }
}
