import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UserManager userManager = new UserManager();

        while (true) {
            System.out.println("\n=== Pharmacy Management System ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Forget Password");
            System.out.println("4. Features & Real-Life Comparison");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    handleLogin(sc, userManager);
                    break;
                case "2":
                    handleRegister(sc, userManager);
                    break;
                case "3":
                    handleForgetPassword(sc, userManager);
                    break;
                case "4":
                    showComparison(sc);
                    break;
                case "0":
                    System.out.println("Program closed.");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void handleRegister(Scanner sc, UserManager um) {
        System.out.println("\n--- Register ---");
        System.out.print("Username (or 0 to Back): ");
        String u = sc.nextLine().trim();
        if (u.equals("0")) return;

        System.out.print("Password (or 0 to Back): ");
        String p = sc.nextLine().trim();
        if (p.equals("0")) return;

        System.out.print("Email (or 0 to Back): ");
        String e = sc.nextLine().trim();
        if (e.equals("0")) return;

        System.out.print("Phone (or 0 to Back): ");
        String ph = sc.nextLine().trim();
        if (ph.equals("0")) return;

        System.out.println("Role: 1. Admin  2. Customer  0. Back");
        System.out.print("Choice: ");
        String r = sc.nextLine().trim();
        if (r.equals("0")) return;

        um.setRoleForRegistration(r.equals("1") ? "Admin" : "Customer");
        um.registerUser(u, p, e, ph);
    }

    private static void handleLogin(Scanner sc, UserManager um) {
        System.out.println("\n--- Login ---");
        System.out.print("Username (or 0 to Back): ");
        String u = sc.nextLine().trim();
        if (u.equals("0")) return;

        System.out.print("Password (or 0 to Back): ");
        String p = sc.nextLine().trim();
        if (p.equals("0")) return;

        if (um.login(u, p)) {
            if (um.getCurrentRole().equalsIgnoreCase("Admin")) {
                adminMenu(sc);
            } else {
                customerMenu(sc);
            }
        }
    }

    private static void handleForgetPassword(Scanner sc, UserManager um) {
        System.out.println("\n--- Reset Password ---");
        System.out.print("Enter Username (or 0 to Back): ");
        String u = sc.nextLine().trim();
        if (u.equals("0")) return;

        System.out.print("Enter Registered Email or Phone (or 0 to Back): ");
        String verify = sc.nextLine().trim();
        if (verify.equals("0")) return;

        System.out.print("Enter New Password (or 0 to Back): ");
        String newPass = sc.nextLine().trim();
        if (newPass.equals("0")) return;

        um.resetPassword(u, verify, newPass);
    }

    private static void adminMenu(Scanner sc) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add New Medicine");
            System.out.println("2. View All Medicines");
            System.out.println("3. Increase / Decrease Stock");
            System.out.println("4. Search Medicine");
            System.out.println("5. Low Stock & Expiry Alerts");
            System.out.println("6. Remove Medicine");
            System.out.println("0. Back (Logout)");
            System.out.print("Choice: ");
            String ch = sc.nextLine().trim();

            switch (ch) {
                case "1": InventoryManager.addMedicine(sc); break;
                case "2": InventoryManager.viewInventory(); break;
                case "3": InventoryManager.updateStock(sc); break;
                case "4": InventoryManager.searchMedicine(sc); break;
                case "5": InventoryManager.checkAlerts(); break;
                case "6": InventoryManager.removeMedicine(sc); break;
                case "0": return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    private static void customerMenu(Scanner sc) {
        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. View Available Medicines");
            System.out.println("2. Search Medicine");
            System.out.println("3. Buy Medicine & Payment");
            System.out.println("0. Back (Logout)");
            System.out.print("Choice: ");
            String ch = sc.nextLine().trim();

            switch (ch) {
                case "1": InventoryManager.viewInventory(); break;
                case "2": InventoryManager.searchMedicine(sc); break;
                case "3": Payment.processPurchase(sc); break;
                case "0": return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    private static void showComparison(Scanner sc) {
        while (true) {
            System.out.println("\n--- Project Features & Real-Life Comparison ---");
            System.out.println("Compared with: Arogga & Lazz Pharma POS");
            System.out.println("1. User Authentication (Login, Register & Forget Password)");
            System.out.println("2. Pre-loaded Inventory + Add/Remove Medicines");
            System.out.println("3. Dynamic Stock Increase & Decrease");
            System.out.println("4. Prescription Check for Special Medicine");
            System.out.println("5. Expiry Date Check (Blocks expired medicine)");
            System.out.println("6. Low Stock Alert (< 5 units)");
            System.out.println("7. Discount Payment System (5% off >= 500 Tk)");
            System.out.println("8. Back Option in all menus");
            System.out.print("Press 0 to Back: ");
            if (sc.nextLine().trim().equals("0")) return;
        }
    }
}
