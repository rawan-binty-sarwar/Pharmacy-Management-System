import java.awt.*;
import javax.swing.*;

public class DashboardFrame extends JFrame {
    private UserManager userManager;

    public DashboardFrame(UserManager userManager) {
        this.userManager = userManager;

        setTitle("Pharmacy Management System - Dashboard");
        setSize(520, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));

        JLabel lblTitle = new JLabel("Pharmacy Dashboard", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel lblUser = new JLabel("User: " + userManager.getCurrentUsername() + " | Role: " + userManager.getCurrentRole(), SwingConstants.CENTER);
        lblUser.setFont(new Font("Arial", Font.BOLD, 14));
        lblUser.setForeground(new Color(0, 102, 204));

        headerPanel.add(lblTitle);
        headerPanel.add(lblUser);
        add(headerPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 12, 12));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 70, 25, 70));

        JButton btnManageMedicine = new JButton("1. Manage Medicines (Admin Inventory)");
        JButton btnBilling = new JButton("2. Buy Medicine & Payment (POS)");
        JButton btnFeatures = new JButton("3. Features & Real-Life Comparison");
        JButton btnLogout = new JButton("4. Logout");

        if (!userManager.getCurrentRole().equalsIgnoreCase("Admin")) {
            btnManageMedicine.setEnabled(false);
            btnManageMedicine.setText("1. Manage Medicines (Admin Only)");
        }

        buttonPanel.add(btnManageMedicine);
        buttonPanel.add(btnBilling);
        buttonPanel.add(btnFeatures);
        buttonPanel.add(btnLogout);
        add(buttonPanel, BorderLayout.CENTER);

        btnManageMedicine.addActionListener(e -> {
            new MedicineFrame(userManager).setVisible(true);
            this.dispose();
        });

        btnBilling.addActionListener(e -> {
            new BillingFrame(userManager).setVisible(true);
            this.dispose();
        });

        btnFeatures.addActionListener(e -> {
            String info = "--- Project Features & Real-Life Comparison ---\n"+
                    "Compared with: Arogga & Lazz Pharma POS\n\n" +
                    "1. User Authentication (Login, Register & Forget Password)\n" +
                    "2. Pre-loaded Inventory + Add/Remove Medicines\n" +
                    "3. Dynamic Stock Increase & Decrease\n" +
                    "4. Prescription Check for Special Medicine\n" +
                    "5. Expiry Date Check (Blocks expired medicine)\n" +
                    "6. Low Stock Alert (< 5 units)\n" +
                    "7. Discount Payment System (5% off >= 500 Tk)";
            JOptionPane.showMessageDialog(this, info, "Features & Comparison", JOptionPane.INFORMATION_MESSAGE);
        });

        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
    }
}
