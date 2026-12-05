import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MedicineFrame extends JFrame {
    private UserManager userManager;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtName, txtPrice, txtQty, txtExpiry, txtRestriction, txtSearch;
    private JComboBox<String> cmbType;

    public MedicineFrame(UserManager userManager) {
        this.userManager = userManager;

        setTitle("Pharmacy Management - Manage Medicines");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnBack = new JButton("<- Back to Dashboard");
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Search (Name/ID)");
        JButton btnRefresh = new JButton("Show All");
        JButton btnAlerts = new JButton("Check Stock & Expiry Alerts");
        btnAlerts.setBackground(new Color(255, 200, 200));

        topPanel.add(btnBack);
        topPanel.add(new JLabel("Search:"));
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        topPanel.add(btnRefresh);
        topPanel.add(btnAlerts);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(9, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add / Manage Medicine"));
        formPanel.setPreferredSize(new Dimension(320, 0));

        txtId = new JTextField();
        txtName = new JTextField();
        cmbType = new JComboBox<>(new String[]{"Regular", "Special"});
        txtRestriction = new JTextField("None");
        txtRestriction.setEnabled(false);
        txtPrice = new JTextField();
        txtQty = new JTextField();
        txtExpiry = new JTextField("2028-12-31");

        cmbType.addActionListener(e -> {
            if (cmbType.getSelectedItem().equals("Special")) {
                txtRestriction.setEnabled(true);
                txtRestriction.setText("Prescription Only");
            } else {
                txtRestriction.setEnabled(false);
                txtRestriction.setText("None");
            }
        });

        formPanel.add(new JLabel("  Medicine ID:"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("  Name:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("  Type:"));
        formPanel.add(cmbType);
        formPanel.add(new JLabel("  Restriction:"));
        formPanel.add(txtRestriction);
        formPanel.add(new JLabel("  Price:"));
        formPanel.add(txtPrice);
        formPanel.add(new JLabel("  Quantity:"));
        formPanel.add(txtQty);
        formPanel.add(new JLabel("  Expiry (YYYY-MM-DD):"));
        formPanel.add(txtExpiry);

        JButton btnAdd = new JButton("Add Medicine");
        JButton btnDelete = new JButton("Remove Selected");
        formPanel.add(btnAdd);
        formPanel.add(btnDelete);

        JButton btnUpdateStock = new JButton("Update Stock (+/-)");
        formPanel.add(btnUpdateStock);

        add(formPanel, BorderLayout.WEST);

        String[] columns = {"ID", "Name", "Type", "Price", "Quantity", "Expiry Date", "Restriction"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadTableData("");

        btnBack.addActionListener(e -> {
            new DashboardFrame(userManager).setVisible(true);
            this.dispose();
        });

        btnAdd.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                String name = txtName.getText().trim();
                String type = cmbType.getSelectedItem().toString();
                String res = txtRestriction.getText().trim();
                double price = Double.parseDouble(txtPrice.getText().trim());
                int qty = Integer.parseInt(txtQty.getText().trim());
                String exp = txtExpiry.getText().trim();
                LocalDate.parse(exp);

                List<Medicine> list = InventoryManager.loadMedicines();
                for (Medicine m : list) {
                    if (m.getId() == id) {
                        JOptionPane.showMessageDialog(this, "ID already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                if (type.equals("Special")) {
                    list.add(new SpecialMedicine(id, name, price, qty, exp, res));
                } else {
                    list.add(new Medicine(id, name, price, qty, exp));
                }

                InventoryManager.saveMedicines(list);
                loadTableData("");
                clearFields();
                JOptionPane.showMessageDialog(this, "Medicine Added Successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input! Check numbers & date (YYYY-MM-DD).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a medicine from the table first!");
                return;
            }
            int id = (int) tableModel.getValueAt(row, 0);
            List<Medicine> list = InventoryManager.loadMedicines();
            if (list.removeIf(m -> m.getId() == id)) {
                InventoryManager.saveMedicines(list);
                loadTableData("");
                JOptionPane.showMessageDialog(this, "Medicine Removed!");
            }
        });

        btnUpdateStock.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a medicine from the table first!");
                return;
            }
            int id = (int) tableModel.getValueAt(row, 0);
            String input = JOptionPane.showInputDialog(this, "Enter quantity to add (use minus like -5 to reduce):");
            if (input != null && !input.isEmpty()) {
                try {
                    int change = Integer.parseInt(input.trim());
                    List<Medicine> list = InventoryManager.loadMedicines();
                    for (Medicine m : list) {
                        if (m.getId() == id) {
                            if (change > 0) m.increaseQuantity(change);
                            else if (change < 0) m.reduceQuantity(Math.abs(change));
                            break;
                        }
                    }
                    InventoryManager.saveMedicines(list);
                    loadTableData("");
                    JOptionPane.showMessageDialog(this, "Stock Updated!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnSearch.addActionListener(e -> loadTableData(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadTableData("");
        });

        btnAlerts.addActionListener(e -> {
            List<Medicine> list = InventoryManager.loadMedicines();
            LocalDate today = LocalDate.now();
            StringBuilder sb = new StringBuilder();
            for (Medicine m : list) {
                if (m.getQuantity() < 5) {
                    sb.append("• Low Stock: ").append(m.getName()).append(" (Only ").append(m.getQuantity()).append(" left)\n");
                }
                if (LocalDate.parse(m.getExpiryDate()).isBefore(today)) {
                    sb.append("• Expired: ").append(m.getName()).append(" (Expired on: ").append(m.getExpiryDate()).append(")\n");
                }
            }
            if (sb.length() == 0) {
                JOptionPane.showMessageDialog(this, "All stocks and expiry dates are fine!", "Alerts", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, sb.toString(), "Stock & Expiry Alerts", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private void loadTableData(String query) {
        tableModel.setRowCount(0);
        List<Medicine> list = InventoryManager.loadMedicines();
        for (Medicine m : list) {
            if (query.isEmpty() || m.getName().toLowerCase().contains(query.toLowerCase()) || String.valueOf(m.getId()).equals(query)) {
                String res = "None";
                if (m instanceof SpecialMedicine) {
                    String[] parts = m.toFileString().split(",");
                    if (parts.length == 7) res = parts[6];
                }
                tableModel.addRow(new Object[]{
                    m.getId(), m.getName(), m.getType(), m.getPrice(), m.getQuantity(), m.getExpiryDate(), res
                });
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtPrice.setText("");
        txtQty.setText("");
    }
}
