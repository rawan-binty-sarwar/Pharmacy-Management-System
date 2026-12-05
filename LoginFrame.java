import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private UserManager userManager = new UserManager();

    public LoginFrame() {
        setTitle("Pharmacy Management System - Authentication");
        setSize(450, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel loginPanel = new JPanel(new GridLayout(3, 2, 10, 15));
        loginPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JTextField txtLoginUser = new JTextField();
        JPasswordField txtLoginPass = new JPasswordField();
        JButton btnLogin = new JButton("Login");

        loginPanel.add(new JLabel("Username:"));
        loginPanel.add(txtLoginUser);
        loginPanel.add(new JLabel("Password:"));
        loginPanel.add(txtLoginPass);
        loginPanel.add(new JLabel(""));
        loginPanel.add(btnLogin);

        btnLogin.addActionListener(e -> {
            String u = txtLoginUser.getText().trim();
            String p = new String(txtLoginPass.getPassword()).trim();

            if (userManager.login(u, p)) {
                JOptionPane.showMessageDialog(this, "Welcome " + userManager.getCurrentUsername() + "!");
                new DashboardFrame(userManager).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Wrong username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel regPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        regPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        JTextField txtRegUser = new JTextField();
        JPasswordField txtRegPass = new JPasswordField();
        JTextField txtRegEmail = new JTextField();
        JTextField txtRegPhone = new JTextField();
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"Customer", "Pharmacist", "Admin"});
        JButton btnRegister = new JButton("Register");

        regPanel.add(new JLabel("Username:"));
        regPanel.add(txtRegUser);
        regPanel.add(new JLabel("Password:"));
        regPanel.add(txtRegPass);
        regPanel.add(new JLabel("Email:"));
        regPanel.add(txtRegEmail);
        regPanel.add(new JLabel("Phone:"));
        regPanel.add(txtRegPhone);
        regPanel.add(new JLabel("Role:"));
        regPanel.add(cmbRole);
        regPanel.add(new JLabel(""));
        regPanel.add(btnRegister);

        btnRegister.addActionListener(e -> {
            String u = txtRegUser.getText().trim();
            String p = new String(txtRegPass.getPassword()).trim();
            String em = txtRegEmail.getText().trim();
            String ph = txtRegPhone.getText().trim();
            String role = cmbRole.getSelectedItem().toString();

            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and Password are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            userManager.setRoleForRegistration(role);
            userManager.registerUser(u, p, em, ph);
            JOptionPane.showMessageDialog(this, "Registration Successful! Please Login.");
            tabbedPane.setSelectedIndex(0);
        });

        JPanel resetPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        resetPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JTextField txtResetUser = new JTextField();
        JTextField txtResetContact = new JTextField();
        JPasswordField txtNewPass = new JPasswordField();
        JButton btnReset = new JButton("Reset Password");

        resetPanel.add(new JLabel("Username:"));
        resetPanel.add(txtResetUser);
        resetPanel.add(new JLabel("Email or Phone:"));
        resetPanel.add(txtResetContact);
        resetPanel.add(new JLabel("New Password:"));
        resetPanel.add(txtNewPass);
        resetPanel.add(new JLabel(""));
        resetPanel.add(btnReset);

        btnReset.addActionListener(e -> {
            String u = txtResetUser.getText().trim();
            String contact = txtResetContact.getText().trim();
            String newP = new String(txtNewPass.getPassword()).trim();

            userManager.resetPassword(u, contact, newP);
            JOptionPane.showMessageDialog(this, "If details matched, password has been updated!");
            tabbedPane.setSelectedIndex(0);
        });

        tabbedPane.addTab("Login", loginPanel);
        tabbedPane.addTab("Register", regPanel);
        tabbedPane.addTab("Reset Password", resetPanel);

        add(tabbedPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}



