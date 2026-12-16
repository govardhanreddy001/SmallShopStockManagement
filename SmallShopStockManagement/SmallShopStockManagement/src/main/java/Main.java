import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String[] CATEGORIES = {"Stationery", "Grocery", "Household", "Other"};
    private static InventoryService inventory;

    public static void main(String[] args) {
        try {
            inventory = new InventoryService(new FileManager());
            System.out.println("==================================");
            System.out.println(" SMALL SHOP STOCK MANAGEMENT");
            System.out.println("==================================");
            boolean running = true;
            while (running) {
                System.out.println("\nMAIN MENU");
                System.out.println("1. Owner menu");
                System.out.println("2. Staff menu");
                System.out.println("0. Exit");
                int choice = readInt("Choose: ", 0, 2);
                switch (choice) {
                    case 1 -> showOwnerMenu(new Owner());
                    case 2 -> showStaffMenu(new Staff());
                    case 0 -> running = false;
                }
            }
            System.out.println("Thank you. Goodbye!");
        } catch (IOException ex) {
            System.out.println("Startup/file error: " + ex.getMessage());
            System.out.println("Correct the data file and restart the application.");
        }
    }

    private static void showOwnerMenu(Owner owner) {
        owner.showProfile();
        boolean back = false;
        while (!back) {
            System.out.println("\nOWNER MENU");
            System.out.println("1. Add product");
            System.out.println("2. View products and stock");
            System.out.println("3. Add stock");
            System.out.println("4. Remove stock");
            System.out.println("5. View low stock and reports");
            System.out.println("0. Back");
            int choice = readInt("Choose: ", 0, 5);
            try {
                switch (choice) {
                    case 1 -> addProduct();
                    case 2 -> viewProducts();
                    case 3 -> changeStock(true);
                    case 4 -> changeStock(false);
                    case 5 -> showReports();
                    case 0 -> back = true;
                }
            } catch (IOException | IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void showStaffMenu(Staff staff) {
        User user = staff;
        user.showProfile(); // Demonstrates polymorphism.
        boolean back = false;
        while (!back) {
            System.out.println("\nSTAFF MENU");
            System.out.println("1. View products and stock");
            System.out.println("2. Add stock");
            System.out.println("3. Remove stock");
            System.out.println("0. Back");
            int choice = readInt("Choose: ", 0, 3);
            try {
                switch (choice) {
                    case 1 -> viewProducts();
                    case 2 -> changeStock(true);
                    case 3 -> changeStock(false);
                    case 0 -> back = true;
                }
            } catch (IOException | IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void addProduct() throws IOException {
        System.out.println("\nADD PRODUCT");
        String code = readText("Product code: ");
        String name = readText("Product name: ");
        String category = chooseCategory();
        int opening = readInt("Opening stock (0-1000000): ", 0, 1_000_000);
        int limit = readInt("Low-stock limit (0-1000000): ", 0, 1_000_000);
        inventory.addProduct(code, name, category, opening, limit);
        System.out.println("Product saved. ID: " + (inventory.getProducts().get(inventory.getProducts().size() - 1).getId())
                + " | Code: " + code.trim().toUpperCase(java.util.Locale.ROOT));
    }

    private static String chooseCategory() {
        while (true) {
            System.out.println("Choose category:");
            for (int i = 0; i < CATEGORIES.length; i++)
                System.out.println((i + 1) + ". " + CATEGORIES[i]);
            int choice = readInt("Category: ", 1, 4);
            return CATEGORIES[choice - 1];
        }
    }

    private static void viewProducts() {
        System.out.println("\nPRODUCTS AND CURRENT STOCK");
        List<Product> products = inventory.getProducts();
        if (products.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Product p : products) p.showDetails(inventory.getCurrentStock(p.getId()));
    }

    private static void changeStock(boolean add) throws IOException {
        if (inventory.getProducts().isEmpty()) {
            System.out.println("No records found. Add a product first.");
            return;
        }
        viewProducts();
        int id = readInt("Product ID: ", 1, Integer.MAX_VALUE);
        if (inventory.findProduct(id) == null) throw new IllegalArgumentException("Unknown product ID.");
        int quantity = readInt("Quantity (1-1000000): ", 1, 1_000_000);
        if (add) inventory.addStock(id, quantity);
        else inventory.removeStock(id, quantity);
        System.out.println("Stock movement saved. Current stock: " + inventory.getCurrentStock(id));
    }

    private static void showReports() throws IOException {
        System.out.println("\nLOW-STOCK PRODUCTS");
        List<Product> low = inventory.getLowStockProducts();
        if (low.isEmpty()) System.out.println("No low-stock products.");
        else for (Product p : low)
            System.out.printf("ID: %d | %s | Current: %d | Limit: %d%n",
                    p.getId(), p.getName(), inventory.getCurrentStock(p.getId()), p.getLowStockLimit());

        System.out.println("\n" + inventory.buildReport());
        System.out.print("Save report to report.txt? (y/n): ");
        String answer = scanner.nextLine().trim();
        if (answer.equalsIgnoreCase("y")) {
            inventory.saveReport();
            System.out.println("Report saved to data/report.txt.");
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty() && !value.contains("|") && !value.contains("\n") && !value.contains("\r"))
                return value;
            System.out.println("Enter a non-empty value without | or line breaks.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) return number;
            } catch (NumberFormatException ignored) { }
            System.out.println("Invalid input. Enter a number from " + min + " to " + max + ".");
        }
    }
}
