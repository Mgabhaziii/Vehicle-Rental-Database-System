package vrms.ui;

import vrms.dao.AuthDAO;
import vrms.util.Session;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 *  sign-in screen for both Customer and Staff portals.
 */
public class LoginScreen extends JFrame {

    private final JFrame      parent;
    private final boolean     isStaff;
    private final AuthDAO     authDAO = new AuthDAO();
    private JTextField        tfUsername;
    private JPasswordField    tfPassword;
    private JLabel            lblError;
    private JButton           btnLogin;
    private boolean           loginSuccess = false;

    public LoginScreen(JFrame parent, boolean isStaff) {
        super(isStaff ? "Staff Sign In — Mgabhazi" : "Customer Sign In — Mgabhazi");
        this.parent  = parent;
        this.isStaff = isStaff;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                if (!loginSuccess) parent.setVisible(true);
            }
        });
        buildUI();
    }

    private void buildUI() {
        Color accent = isStaff ? UITheme.GREEN : UITheme.BLUE;

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UITheme.PAGE_BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.SEPARATOR, 1),
            BorderFactory.createEmptyBorder(36, 40, 36, 40)));
        card.setPreferredSize(new Dimension(600,480));

        // App name
        JLabel appName = new JLabel("Mgabhazi");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        appName.setForeground(accent);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roleTag = new JLabel(isStaff ? "Staff Portal" : "Customer Portal");
        roleTag.setFont(UITheme.F_CALLOUT);
        roleTag.setForeground(UITheme.LABEL_TER);
        roleTag.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Title
        JLabel title = new JLabel("Sign In");
        title.setFont(UITheme.F_LARGE_TITLE);
        title.setForeground(UITheme.LABEL_PRI);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(appName);
        card.add(Box.createRigidArea(new Dimension(0, 2)));
        card.add(roleTag);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 28)));

        // Username
        JLabel lu = UITheme.fieldLabel("USERNAME");
        lu.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lu);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        tfUsername = UITheme.inputField();
        tfUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tfUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(tfUsername);
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        // Password
        JLabel lp = UITheme.fieldLabel("PASSWORD");
        lp.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lp);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        tfPassword = UITheme.passwordField();
        tfPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tfPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(tfPassword);
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        // Error label
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.F_SUBHEAD);
        lblError.setForeground(UITheme.RED);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblError);
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        // Sign In button — full width
        btnLogin = UITheme.btn("Sign In", accent);
        btnLogin.setPreferredSize(new Dimension(300, 42));
        btnLogin.setMinimumSize(new Dimension(200, 42));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> attemptLogin());
        card.add(btnLogin);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        // Divider with OR text
        card.add(makeDivider());
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        // "Create account" link — only for customers
        if (!isStaff) {
            JButton btnRegister = UITheme.linkBtn("Don't have an account with us? Create one");
            btnRegister.setFont(UITheme.F_CALLOUT);
            btnRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnRegister.addActionListener(e -> openRegister());
            card.add(btnRegister);
            card.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        // Back to portal selection
        JButton btnBack = UITheme.linkBtn("< Back to Portal Selection");
        btnBack.setFont(UITheme.F_CALLOUT);
        btnBack.setForeground(UITheme.LABEL_TER);
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBack.addActionListener(e -> goBack());
        card.add(btnBack);

        root.add(card);
        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
        tfPassword.addActionListener(e -> attemptLogin());
    }

    /** Thin horizontal rule with centered text */
    private JPanel makeDivider() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JSeparator l = new JSeparator(); l.setForeground(UITheme.SEPARATOR);
        JSeparator r = new JSeparator(); r.setForeground(UITheme.SEPARATOR);
        JLabel or = new JLabel("OR"); or.setFont(UITheme.F_FOOTNOTE); or.setForeground(UITheme.LABEL_TER);
        p.add(l, BorderLayout.WEST); p.add(or, BorderLayout.CENTER); p.add(r, BorderLayout.EAST);
        return p;
    }

    private void attemptLogin() {
        String user = tfUsername.getText().trim();
        String pass = new String(tfPassword.getPassword());
        lblError.setText(" ");
        if (user.isEmpty() || pass.isEmpty()) { lblError.setText("Please enter your username and password."); return; }
        btnLogin.setEnabled(false); btnLogin.setText("Signing in...");

        SwingWorker<Integer, Void> w = new SwingWorker<>() {
            protected Integer doInBackground() throws Exception {
                return isStaff ? authDAO.loginStaff(user, pass) : authDAO.loginCustomer(user, pass);
            }
            protected void done() {
                try {
                    int id = get();
                    if (id < 0) {
                        lblError.setText("Incorrect username or password. Please try again.");
                        tfPassword.setText("");
                        btnLogin.setEnabled(true); btnLogin.setText("Sign In");
                    } else {
                        loginSuccess = true;
                        parent.dispose();
                        if (isStaff) {
                            Session.loginAsStaff(id, authDAO.getStaffName(id), authDAO.getStaffRole(id));
                            dispose(); new StaffDashboard().setVisible(true);
                        } else {
                            Session.loginAsCustomer(id, authDAO.getCustomerName(id));
                            dispose(); new CustomerDashboard().setVisible(true);
                        }
                    }
                } catch (Exception ex) {
                    lblError.setText("Connection error: " + ex.getMessage());
                    btnLogin.setEnabled(true); btnLogin.setText("Sign In");
                }
            }
        };
        w.execute();
    }

    private void openRegister() {
        loginSuccess = true;          // don't show landing on dispose
        dispose();
        new RegisterScreen(this).setVisible(true);
    }

    private void goBack() { loginSuccess = false; dispose(); }
}
