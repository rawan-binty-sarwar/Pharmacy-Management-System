public class SpecialMedicine extends Medicine {
    private String restrictionType;

    public SpecialMedicine(int id, String name, double price, int quantity, String restrictionType) {
        super(id, name, price, quantity, "2028-12-31");
        this.restrictionType = restrictionType;
    }

    public SpecialMedicine(int id, String name, double price, int quantity, String expiryDate, String restrictionType) {
        super(id, name, price, quantity, expiryDate);
        this.restrictionType = restrictionType;
    }

    public String getRestrictionType() {
        return restrictionType;
    }

    @Override
    public String getType() {
        return "Special";
    }

    @Override
    public String toFileString() {
        return getType() + "," + getId() + "," + getName() + "," + getPrice() + "," + getQuantity() + "," + getExpiryDate() + "," + restrictionType;
    }

    @Override
    public void displayInfo() {
        System.out.println("ID: " + getId() + " | Name: " + getName() + " | Type: " + getType() +
                " | Price: " + getPrice() + " Tk | Stock: " + getQuantity() + " | Expiry: " + getExpiryDate() +
                " | Note: " + restrictionType);
    }
}
