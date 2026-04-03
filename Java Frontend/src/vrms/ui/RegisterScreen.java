package vrms.ui;

import vrms.dao.AuthDAO;
import vrms.dao.CustomerDAO;
import vrms.model.Customer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Customer self-registration screen.
 * Collects personal details, creates a CUSTOMER row + subtype + login credentials.
 */
public class RegisterScreen extends JFrame {

    private final JFrame      parent;
    private final AuthDAO     authDAO     = new AuthDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    // Fields
    private JTextField     tfName, tfPhone, tfEmail, tfAddress, tfUsername;
    private JPasswordField tfPassword, tfConfirm;
    private JComboBox<String> cbType;
    private JTextField     tfDOB, tfCompany, tfTaxID;
    private JPanel         subtypePanel;
    private JLabel         lblError;
    private JButton        btnCreate;

    public RegisterScreen(JFrame parent) {
        super("Create an Account — Mgabhazi Vehicle Rentals");
        this.parent = parent;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 680);
        setLocationRelativeTo(null);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) { parent.setVisible(true); }
        });
        buildUI();
    }

    private void buildUI() {
        // Outer scroll in case of small screens
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.PAGE_BG);
        content.setBorder(BorderFactory.createEmptyBorder(36, 44, 36, 44));

        // Header
        JLabel title = new JLabel("Create Account");
        title.setFont(UITheme.F_LARGE_TITLE);
        title.setForeground(UITheme.LABEL_PRI);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Join Mgabhazi Vehicle Rentals today.");
        sub.setFont(UITheme.F_BODY);
        sub.setForeground(UITheme.LABEL_TER);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(title);
        content.add(Box.createRigidArea(new Dimension(0, 4)));
        content.add(sub);
        content.add(Box.createRigidArea(new Dimension(0, 28)));

        // Form card
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.SEPARATOR, 1),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Personal info section
        addSectionHeader(form, "PERSONAL INFORMATION");
        tfName    = addFormField(form, "Full Name");
        tfPhone   = addFormField(form, "Phone Number");
        tfEmail   = addFormField(form, "Email Address");
        tfAddress = addFormField(form, "Physical Address");

        addSectionHeader(form, "ACCOUNT TYPE");
        cbType = UITheme.comboBox(new String[]{"Individual", "Corporate", "VIP"});
        cbType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cbType.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbType.addActionListener(e -> updateSubtype());
        form.add(cbType);
        form.add(Box.createRigidArea(new Dimension(0, 12)));

        // Subtype fields
        subtypePanel = new JPanel();
        subtypePanel.setLayout(new BoxLayout(subtypePanel, BoxLayout.Y_AXIS));
        subtypePanel.setOpaque(false);
        subtypePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfDOB     = new JTextField(); tfDOB.setFont(UITheme.F_BODY);
        tfCompany = new JTextField(); tfCompany.setFont(UITheme.F_BODY);
        tfTaxID   = new JTextField(); tfTaxID.setFont(UITheme.F_BODY);
        styleField(tfDOB); styleField(tfCompany); styleField(tfTaxID);

        form.add(subtypePanel);
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        updateSubtype();

        addSectionHeader(form, "LOGIN CREDENTIALS");
        tfUsername = addFormField(form, "Username");
        tfPassword = addPassField(form, "Password");
        tfConfirm  = addPassField(form, "Confirm Password");

        // Error
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.F_SUBHEAD);
        lblError.setForeground(UITheme.RED);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblError);
        form.add(Box.createRigidArea(new Dimension(0, 8)));

        // Create button
        btnCreate = UITheme.btn("Create Account", UITheme.BLUE);
        btnCreate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnCreate.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCreate.addActionListener(e -> createAccount());
        form.add(btnCreate);
        form.add(Box.createRigidArea(new Dimension(0, 12)));

        // Back link
        JButton btnBack = UITheme.linkBtn("Already have an account? Sign in");
        btnBack.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBack.addActionListener(e -> goBack());
        form.add(btnBack);

        content.add(form);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.PAGE_BG);
        setContentPane(scroll);
    }

    private void addSectionHeader(JPanel p, String text) {
        p.add(Box.createRigidArea(new Dimension(0, 8)));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(UITheme.LABEL_TER);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createRigidArea(new Dimension(0, 6)));
        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.SEPARATOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(sep);
        p.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private JTextField addFormField(JPanel p, String label) {
        JLabel lbl = UITheme.fieldLabel(label);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createRigidArea(new Dimension(0, 4)));
        JTextField f = UITheme.inputField();
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(f);
        p.add(Box.createRigidArea(new Dimension(0, 10)));
        return f;
    }

    private JPasswordField addPassField(JPanel p, String label) {
        JLabel lbl = UITheme.fieldLabel(label);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createRigidArea(new Dimension(0, 4)));
        JPasswordField f = UITheme.passwordField();
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(f);
        p.add(Box.createRigidArea(new Dimension(0, 10)));
        return f;
    }

    private void styleField(JTextField f) {
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.SEPARATOR, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void updateSubtype() {
        subtypePanel.removeAll();
        String type = (String) cbType.getSelectedItem();
        if ("Individual".equals(type)) {
            JLabel l = UITheme.fieldLabel("Date of Birth (YYYY-MM-DD)");
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            subtypePanel.add(l);
            subtypePanel.add(Box.createRigidArea(new Dimension(0, 4)));
            subtypePanel.add(tfDOB);
            subtypePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        } else if ("Corporate".equals(type)) {
            JLabel l1 = UITheme.fieldLabel("Company Name");
            l1.setAlignmentX(Component.LEFT_ALIGNMENT);
            subtypePanel.add(l1);
            subtypePanel.add(Box.createRigidArea(new Dimension(0, 4)));
            subtypePanel.add(tfCompany);
            subtypePanel.add(Box.createRigidArea(new Dimension(0, 10)));
            JLabel l2 = UITheme.fieldLabel("Tax ID");
            l2.setAlignmentX(Component.LEFT_ALIGNMENT);
            subtypePanel.add(l2);
            subtypePanel.add(Box.createRigidArea(new Dimension(0, 4)));
            subtypePanel.add(tfTaxID);
            subtypePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        subtypePanel.revalidate(); subtypePanel.repaint();
    }

    private void createAccount() {
        lblError.setText(" ");

        // Validate required fields
        if (tfName.getText().isBlank() || tfPhone.getText().isBlank() ||
            tfEmail.getText().isBlank() || tfAddress.getText().isBlank() ||
            tfUsername.getText().isBlank()) {
            lblError.setText("Please fill in all required fields.");
            return;
        }
        String pass    = new String(tfPassword.getPassword());
        String confirm = new String(tfConfirm.getPassword());
        if (pass.isBlank()) { lblError.setText("Password cannot be empty."); return; }
        if (!pass.equals(confirm)) { lblError.setText("Passwords do not match."); return; }
        if (pass.length() < 6)    { lblError.setText("Password must be at least 6 characters."); return; }

        String type = (String) cbType.getSelectedItem();
        if ("Individual".equals(type) && tfDOB.getText().isBlank()) {
            lblError.setText("Date of birth is required for individual accounts."); return;
        }
        if ("Corporate".equals(type) && (tfCompany.getText().isBlank() || tfTaxID.getText().isBlank())) {
            lblError.setText("Company name and Tax ID are required."); return;
        }

        btnCreate.setEnabled(false); btnCreate.setText("Creating account...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            protected String doInBackground() throws Exception {
                Customer c = new Customer();
                c.setName(tfName.getText().trim());
                c.setPhone(tfPhone.getText().trim());
                c.setEmail(tfEmail.getText().trim());
                c.setAddress(tfAddress.getText().trim());
                c.setCustomerType(type);

                int id = customerDAO.createCustomer(c);
                if (id < 0) throw new Exception("Failed to create customer record.");

                // Create subtype row
                if ("Individual".equals(type)) {
                    customerDAO.createIndividual(id, tfDOB.getText().trim());
                } else if ("Corporate".equals(type)) {
                    customerDAO.createCorporate(id, tfCompany.getText().trim(), tfTaxID.getText().trim());
                } else {
                    customerDAO.createVIP(id, "Silver");
                }

                // Create login credentials
                authDAO.registerCustomerLogin(id, tfUsername.getText().trim(), pass);
                return tfUsername.getText().trim();
            }
            protected void done() {
                try {
                    String username = get();
                    JOptionPane.showMessageDialog(RegisterScreen.this,
                        "Account created successfully!\n\nYou can now sign in with username: " + username,
                        "Welcome to Mgabhazi!", JOptionPane.INFORMATION_MESSAGE);
                    dispose(); // windowClosed will show parent (LoginScreen)
                } catch (Exception ex) {
                    lblError.setText("Error: " + ex.getMessage());
                    btnCreate.setEnabled(true); btnCreate.setText("Create Account");
                }
            }
        };
        worker.execute();
    }

    private void goBack() { dispose(); }
}
