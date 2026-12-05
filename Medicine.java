public class Medicine {
    private int id;
    private String name;
    private double price;
    private int quantity;
    private String expiryDate;

    public Medicine(int id, String name, double price, int quantity) {
        this(id, name, price, quantity, "2028-12-31");
    }

    public Medicine(int id, String name, double price, int quantity, String expiryDate) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getExpiryDate() { return expiryDate; }

    public void reduceQuantity(int qty) {
        if (qty > this.quantity) {
            throw new RuntimeException("Not enough stock available!");
        }
        this.quantity -= qty;
    }

    public void increaseQuantity(int qty) {
        if (qty <= 0) {
            throw new RuntimeException("Quantity must be greater than zero!");
        }
        this.quantity += qty;
    }

    public String getType() {
        return "Regular";
    }

    public String toFileString() {
        return getType() + "," + id + "," + name + "," + price + "," + quantity + "," + expiryDate + ",None";
    }

    public void displayInfo() {
        System.out.println("ID: " + id + " | Name: " + name + " | Type: " + getType() +
                " | Price: " + price + " Tk | Stock: " + quantity + " | Expiry: " + expiryDate);
    }
}