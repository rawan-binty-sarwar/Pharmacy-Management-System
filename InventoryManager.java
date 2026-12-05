import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class InventoryManager {
    private static final String FILE_NAME = "medicines.txt";

    public static void addDefaultMedicines() {
        File f = new File(FILE_NAME);
        if (!f.exists() || f.length() == 0) {
            List<Medicine> list = new ArrayList<>();
            list.add(new Medicine(101, "Napa", 10.0, 100, "2028-12-31"));
            list.add(new Medicine(102, "Seclo", 7.0, 50, "2028-06-15"));
            list.add(new SpecialMedicine(103, "Azithromycin", 35.0, 3, "2027-11-20", "Prescription Only"));
            list.add(new SpecialMedicine(104, "Sedil", 5.0, 40, "2027-09-10", "Doctor Rx Required"));
            list.add(new Medicine(105, "Histacin", 2.0, 20, "2024-01-01"));
            saveMedicines(list);
        }
    }

    public static List<Medicine> loadMedicines() {
        addDefaultMedicines();
        List<Medicine> list = new ArrayList<>();
        File f = new File(FILE_NAME);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                StringTokenizer st = new StringTokenizer(line, ",");
                if (st.countTokens() == 7) {
                    String type = st.nextToken();
                    int id = Integer.parseInt(st.nextToken());
                    String name = st.nextToken();
                    double price = Double.parseDouble(st.nextToken());
                    int qty = Integer.parseInt(st.nextToken());
                    String exp = st.nextToken();
                    String res = st.nextToken();

                    if (type.equalsIgnoreCase("Special")) {
                        list.add(new SpecialMedicine(id, name, price, qty, exp, res));
                    } else {
                        list.add(new Medicine(id, name, price, qty, exp));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading medicines: " + e.getMessage());
        }
        return list;
    }

    public static void saveMedicines(List<Medicine> list) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Medicine m : list) {
                bw.write(m.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving medicines: " + e.getMessage());
        }
    }

    public static void addMedicine(Scanner sc) {
        System.out.println("\n--- Add New Medicine ---");
        List<Medicine> list = loadMedicines();
        try {
            System.out.print("Enter Medicine ID (or 0 to Back): ");
            int id = Integer.parseInt(sc.nextLine().trim());
            if (id == 0) return;

            for (Medicine m : list) {
                if (m.getId() == id) {
                    System.out.println("ID already exists!");
                    return;
                }
            }

            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();
            System.out.print("Is it Special Medicine? (yes/no): ");
            String sp = sc.nextLine().trim();

            String resType = "None";
            if (sp.equalsIgnoreCase("yes")) {
                System.out.print("Enter Restriction Type: ");
                resType = sc.nextLine().trim();
            }

            System.out.print("Enter Price: ");
            double price = Double.parseDouble(sc.nextLine().trim());
            System.out.print("Enter Quantity: ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Enter Expiry Date (YYYY-MM-DD): ");
            String exp = sc.nextLine().trim();
            LocalDate.parse(exp);

            if (sp.equalsIgnoreCase("yes")) {
                list.add(new SpecialMedicine(id, name, price, qty, exp, resType));
            } else {
                list.add(new Medicine(id, name, price, qty, exp));
            }
            saveMedicines(list);
            System.out.println("Medicine added successfully!");
        } catch (Exception e) {
            System.out.println("Invalid input!");
        }
    }

    public static void viewInventory() {
        List<Medicine> list = loadMedicines();
        System.out.println("\n--- Available Medicines ---");
        if (list.isEmpty()) {
            System.out.println("No medicines available.");
            return;
        }
        for (Medicine m : list) {
            m.displayInfo();
        }
    }

    public static void updateStock(Scanner sc) {
        List<Medicine> list = loadMedicines();
        viewInventory();
        try {
            System.out.print("\nEnter Medicine ID to Update Stock (or 0 to Back): ");
            int id = Integer.parseInt(sc.nextLine().trim());
            if (id == 0) return;

            Medicine target = null;
            for (Medicine m : list) {
                if (m.getId() == id) {
                    target = m;
                    break;
                }
            }
            if (target == null) {
                System.out.println("Medicine not found!");
                return;
            }

            System.out.println("1. Increase Stock");
            System.out.println("2. Decrease Stock");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            String ch = sc.nextLine().trim();
            if (ch.equals("0")) return;

            if (ch.equals("1")) {
                System.out.print("Enter quantity to add: ");
                int q = Integer.parseInt(sc.nextLine().trim());
                target.increaseQuantity(q);
                saveMedicines(list);
                System.out.println("Stock increased! New Stock: " + target.getQuantity());
            } else if (ch.equals("2")) {
                System.out.print("Enter quantity to reduce: ");
                int q = Integer.parseInt(sc.nextLine().trim());
                target.reduceQuantity(q);
                saveMedicines(list);
                System.out.println("Stock decreased! New Stock: " + target.getQuantity());
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void searchMedicine(Scanner sc) {
        System.out.print("\nSearch by Name or ID (or 0 to Back): ");
        String q = sc.nextLine().trim();
        if (q.equals("0")) return;
        List<Medicine> list = loadMedicines();
        boolean found = false;
        for (Medicine m : list) {
            if (m.getName().toLowerCase().contains(q.toLowerCase()) || String.valueOf(m.getId()).equals(q)) {
                m.displayInfo();
                found = true;
            }
        }
        if (!found) System.out.println("Medicine not found.");
    }

    public static void checkAlerts() {
        List<Medicine> list = loadMedicines();
        LocalDate today = LocalDate.now();
        System.out.println("\n--- Stock & Expiry Alerts ---");
        boolean alert = false;
        for (Medicine m : list) {
            if (m.getQuantity() < 5) {
                System.out.println("Low Stock: " + m.getName() + " (Only " + m.getQuantity() + " left)");
                alert = true;
            }
            if (LocalDate.parse(m.getExpiryDate()).isBefore(today)) {
                System.out.println("Expired: " + m.getName() + " (Expiry Date: " + m.getExpiryDate() + ")");
                alert = true;
            }
        }
        if (!alert) System.out.println("All stocks and expiry dates are fine.");
    }

    public static void removeMedicine(Scanner sc) {
        List<Medicine> list = loadMedicines();
        viewInventory();
        try {
            System.out.print("\nEnter Medicine ID to Remove (or 0 to Back): ");
            int id = Integer.parseInt(sc.nextLine().trim());
            if (id == 0) return;
            if (list.removeIf(m -> m.getId() == id)) {
                saveMedicines(list);
                System.out.println("Medicine removed!");
            } else {
                System.out.println("Medicine not found!");
            }
        } catch (Exception e) {
            System.out.println("Invalid input!");
        }
    }
}