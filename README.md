# Pharmacy Management System (Terminal & GUI)

A Java-based Pharmacy Management System built using core **Object-Oriented Programming (OOP)** principles (Encapsulation, Inheritance, Polymorphism, and Abstraction) with both a **Command-Line Interface (Terminal)** and a **Java Swing GUI**.

## Key Features
- **Role-Based Authentication:** Secure Login, Registration, and Password Reset for `Admin` and `Customer` roles.
- **Inventory Management (Admin):** Add, search, update stock (`+/-`), and remove Regular or Special medicines.
- **Safety Validations:** Automatically blocks expired medicines and verifies doctor prescriptions for restricted drugs.
- **Automated POS Billing:** Generates itemized receipts with a **5% discount** on purchases of `500 Tk` or more.
- **Persistent Storage:** Saves all medicine and user records in `medicines.txt` and `users.txt`.

## How to Run
- **GUI Version:** Compile `javac *.java` and run `java LoginFrame`
- **Terminal Version:** Compile `javac *.java` and run `java Main`
