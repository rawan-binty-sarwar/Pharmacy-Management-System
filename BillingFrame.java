import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BillingFrame extends JFrame {
    private UserManager userManager;
    private JTable medTable, cartTable;
    private DefaultTableModel medModel, cartModel;
    private JTextField txtQty;
    private JLabel lblSubtotal, lblDiscount, lblGrandTotal;
    private double subtotal = 0.0;

    public BillingFrame(UserManager userManager) {
        this.userManager = userManager;

        setTitle("Pharmacy POS - Buy Medicine & Payment");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        JButton btnBack = new JButton("<- Back to Dashboard");
        JLabel lblInfo = new JLabel("Note: 5% Discount applies automatically on orders >= 500 Tk!");
        lblInfo.setForeground(new Color(0, 128, 0));
        lblInfo.setFont(new Font("Arial", Font.BOLD, 13));

        topPanel.add(btnBack);
        topPanel.add(lblInfo);
        add(topPanel, BorderLayout.NORTH);

        
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("1. Select Available Medicine"));
        medModel = new DefaultTableModel(new String[]{"ID", "Name", "Type", "Price", "Stock", "Expiry"}, 0);
        medTable = new JTable(medModel);
        leftPanel.add(new JScrollPane(medTable), BorderLayout.CENTER);

        JPanel addCartPanel = new JPanel(new FlowLayout());
        addCartPanel.add(new JLabel("Quantity:"));
        txtQty = new JTextField("1", 5);
        JButton btnAddToCart = new JButton("Add to Cart ->");
        addCartPanel.add(txtQty);
        addCartPanel.add(btnAddToCart);
        leftPanel.add(addCartPanel, BorderLayout.SOUTH);

       
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("2. Customer Cart"));
        cartModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Qty", "Total"}, 0);
        cartTable = new JTable(cartModel);
        rightPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JButton btnClearCart = new JButton("Clear Cart");
        rightPanel.add(btnClearCart, BorderLayout.SOUTH);

        centerPanel.add(leftPanel);
        centerPanel.add(rightPanel);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        bottomPanel.setBorder(BorderFactory.createEtchedBorder());

        lblSubtotal = new JLabel("Subtotal: 0.00 Tk");
        lblDiscount = new JLabel("Discount (5%): 0.00 Tk");
        lblGrandTotal = new JLabel("Payable: 0.00 Tk");
        lblGrandTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblGrandTotal.setForeground(Color.BLUE);

        JButton btnPay = new JButton("Confirm Payment & Generate Receipt");
        btnPay.setBackground(new Color(0, 153, 76));
        btnPay.setForeground(Color.WHITE);
        btnPay.setFont(new Font("Arial", Font.BOLD, 14));

        bottomPanel.add(lblSubtotal);
        bottomPanel.add(lblDiscount);
        bottomPanel.add(lblGrandTotal);
        bottomPanel.add(btnPay);
        add(bottomPanel, BorderLayout.SOUTH);

        loadMedicines();



        btnBack.addActionListener(e -> {
            new DashboardFrame(userManager).setVisible(true);
            this.dispose();
        });

        
        btnAddToCart.addActionListener(e -> {
            int row = medTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a medicine first!");
                return;
            }
            try {
                int id = (int) medModel.getValueAt(row, 0);
                String name = (String) medModel.getValueAt(row, 1);
                String type = (String) medModel.getValueAt(row, 2);
                double price = (double) medModel.getValueAt(row, 3);
                int stock = (int) medModel.getValueAt(row, 4);
                String exp = (String) medModel.getValueAt(row, 5);
                int qty = Integer.parseInt(txtQty.getText().trim());

                
                if (LocalDate.parse(exp).isBefore(LocalDate.now())) {
                    JOptionPane.showMessageDialog(this, "Blocked! This medicine is EXPIRED (" + exp + ").", "Expired Medicine", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (qty <= 0 || qty > stock) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity or insufficient stock!", "Stock Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

        
                if (type.equalsIgnoreCase("Special")) {
                    int confirm = JOptionPane.showConfirmDialog(this, name + " is a Special Medicine.\nDoes the customer have a valid Doctor Prescription?", "Prescription Check", JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) {
                        JOptionPane.showMessageDialog(this, "Cannot sell Special Medicine without prescription!", "Blocked", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                double itemTotal = price * qty;
                cartModel.addRow(new Object[]{id, name, price, qty, itemTotal});
                updateTotals();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for quantity!");
            }
        });

        btnClearCart.addActionListener(e -> {
            cartModel.setRowCount(0);
            updateTotals();
        });

        btnPay.addActionListener(e -> {
            if (cartModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Cart is empty!");
                return;
            }

            List<Medicine> list = InventoryManager.loadMedicines();
            StringBuilder receipt = new StringBuilder("=== PHARMACY PAYMENT RECEIPT ===\n");
            receipt.append("Customer: ").append(userManager.getCurrentUsername()).append("\n");
            receipt.append("Date: ").append(LocalDate.now()).append("\n----------------------------------------\n");

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                int id = (int) cartModel.getValueAt(i, 0);
                String name = (String) cartModel.getValueAt(i, 1);
                int qty = (int) cartModel.getValueAt(i, 3);
                double total = (double) cartModel.getValueAt(i, 4);

                receipt.append(name).append(" x ").append(qty).append(" = ").append(total).append(" Tk\n");

                for (Medicine m : list) {
                    if (m.getId() == id) {
                        m.reduceQuantity(qty);
                        break;
                    }
                }
            }
            InventoryManager.saveMedicines(list);

            double discount = (subtotal >= 500) ? subtotal * 0.05 : 0.0;
            double grandTotal = subtotal - discount;

            receipt.append("----------------------------------------\n");
            receipt.append(String.format("Subtotal: %.2f Tk\n", subtotal));
            receipt.append(String.format("Discount (5%%): -%.2f Tk\n", discount));
            receipt.append(String.format("Total Paid: %.2f Tk\n", grandTotal));
            receipt.append("========================================\nThank you for your purchase!");

            JOptionPane.showMessageDialog(this, new JTextArea(receipt.toString()), "Payment Successful", JOptionPane.INFORMATION_MESSAGE);

            cartModel.setRowCount(0);
            updateTotals();
            loadMedicines(); 
        });
    }

    private void loadMedicines() {
        medModel.setRowCount(0);
        for (Medicine m : InventoryManager.loadMedicines()) {
            medModel.addRow(new Object[]{m.getId(), m.getName(), m.getType(), m.getPrice(), m.getQuantity(), m.getExpiryDate()});
        }
    }

    private void updateTotals() {
        subtotal = 0.0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            subtotal += (double) cartModel.getValueAt(i, 4);
        }
        double discount = (subtotal >= 500) ? subtotal * 0.05 : 0.0;
        double grandTotal = subtotal - discount;

        lblSubtotal.setText(String.format("Subtotal: %.2f Tk", subtotal));
        lblDiscount.setText(String.format("Discount (5%%): %.2f Tk", discount));
        lblGrandTotal.setText(String.format("Payable: %.2f Tk", grandTotal));
    }
}
