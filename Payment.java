import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Payment {
    public static void processPurchase(Scanner sc) {
        List<Medicine> list = InventoryManager.loadMedicines();
        if (list.isEmpty()) {
            System.out.println("No medicines available.");
            return;
        }

        InventoryManager.viewInventory();
        int medId;
        try {
            System.out.print("\nEnter Medicine ID to Buy (or 0 to Back): ");
            medId = Integer.parseInt(sc.nextLine().trim());
            if (medId == 0) return;
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID!");
            return;
        }

        Medicine selected = null;
        for (Medicine m : list) {
            if (m.getId() == medId) {
                selected = m;
                break;
            }
        }

        if (selected == null) {
            System.out.println("Medicine not found!");
            return;
        }

        if (LocalDate.parse(selected.getExpiryDate()).isBefore(LocalDate.now())) {
            System.out.println("Cannot sell! This medicine is expired (" + selected.getExpiryDate() + ").");
            return;
        }

        if (selected instanceof SpecialMedicine) {
            SpecialMedicine sp = (SpecialMedicine) selected;
            System.out.println("Warning: " + sp.getRestrictionType());
            System.out.print("Do you have a doctor prescription? (yes/no): ");
            String ans = sc.nextLine().trim();
            if (!ans.equalsIgnoreCase("yes")) {
                System.out.println("Purchase cancelled! Prescription required.");
                return;
            }
        }

        int qty;
        try {
            System.out.print("Enter Quantity (or 0 to Back): ");
            qty = Integer.parseInt(sc.nextLine().trim());
            if (qty == 0) return;
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity!");
            return;
        }

        if (qty < 0 || qty > selected.getQuantity()) {
            System.out.println("Not enough stock! Available: " + selected.getQuantity());
            return;
        }

        double total = selected.getPrice() * qty;
        double discount = (total >= 500) ? total * 0.05 : 0;
        double finalBill = total - discount;

        System.out.println("\n--- Bill Summary ---");
        System.out.println("Medicine: " + selected.getName() + " x " + qty);
        System.out.println("Total: " + total + " Tk");
        System.out.println("Discount (5%): " + discount + " Tk");
        System.out.println("Net Payable: " + finalBill + " Tk");

        System.out.println("\nPayment Method:");
        System.out.println("1. Cash");
        System.out.println("2. bKash / Nagad");
        System.out.println("3. Card");
        System.out.println("0. Cancel & Back");
        System.out.print("Choice: ");
        String ch = sc.nextLine().trim();
        if (ch.equals("0")) return;

        String method = "Cash";
        if (ch.equals("2")) method = "bKash/Nagad";
        else if (ch.equals("3")) method = "Card";

        try {
            selected.reduceQuantity(qty);
            InventoryManager.saveMedicines(list);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        System.out.println("\n--- Payment Receipt ---");
        System.out.println("Item: " + selected.getName());
        System.out.println("Quantity: " + qty);
        System.out.println("Paid Amount: " + finalBill + " Tk");
        System.out.println("Method: " + method);
        System.out.println("Status: Paid");
        System.out.println("-----------------------");
    }
}
