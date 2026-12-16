import java.io.IOException;
import java.util.*;

public class InventoryService {
    private final FileManager fileManager;
    private final List<Product> products;
    private final List<StockMovement> movements;
    private final Set<String> codes = new HashSet<>();
    private int nextProductId = 1;
    private int nextMovementId = 1;

    public InventoryService(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;
        List<Product> loadedProducts = fileManager.loadProducts();
        List<StockMovement> loadedMovements = fileManager.loadMovements();

        Set<Integer> productIds = new HashSet<>();
        Set<Integer> movementIds = new HashSet<>();
        Set<String> loadedCodes = new HashSet<>();
        for (Product p : loadedProducts) {
            if (!productIds.add(p.getId())) throw new IOException("Duplicate product ID: " + p.getId());
            if (!loadedCodes.add(p.getCode())) throw new IOException("Duplicate product code: " + p.getCode());
            if (!List.of("Stationery", "Grocery", "Household", "Other").contains(p.getCategory()))
                throw new IOException("Invalid category for product ID " + p.getId());
        }
        Map<Integer, Long> balances = new HashMap<>();
        for (Product p : loadedProducts) balances.put(p.getId(), (long) p.getOpeningStock());
        for (StockMovement m : loadedMovements) {
            if (!movementIds.add(m.getId())) throw new IOException("Duplicate movement ID: " + m.getId());
            if (!balances.containsKey(m.getProductId()))
                throw new IOException("Movement " + m.getId() + " refers to unknown product " + m.getProductId());
            long old = balances.get(m.getProductId());
            long updated = old + (m.getType() == MovementType.IN ? m.getQuantity() : -m.getQuantity());
            if (updated < 0) throw new IOException("Movement " + m.getId() + " would make stock negative");
            balances.put(m.getProductId(), updated);
        }

        this.products = new ArrayList<>(loadedProducts);
        this.movements = new ArrayList<>(loadedMovements);
        this.codes.addAll(loadedCodes);
        nextProductId = loadedProducts.stream().mapToInt(Product::getId).max().orElse(0) + 1;
        nextMovementId = loadedMovements.stream().mapToInt(StockMovement::getId).max().orElse(0) + 1;
    }

    public List<Product> getProducts() { return Collections.unmodifiableList(products); }
    public List<StockMovement> getMovements() { return Collections.unmodifiableList(movements); }

    public Product findProduct(int id) {
        return products.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    public void addProduct(String code, String name, String category, int openingStock, int lowStockLimit)
            throws IOException {
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        validateText(normalized, "Product code");
        validateText(name, "Product name");
        if (codes.contains(normalized)) throw new IllegalArgumentException("That product code already exists.");
        if (!List.of("Stationery", "Grocery", "Household", "Other").contains(category))
            throw new IllegalArgumentException("Invalid category.");
        checkRange(openingStock, 0, 1_000_000, "Opening stock");
        checkRange(lowStockLimit, 0, 1_000_000, "Low-stock limit");

        Product p = new Product(nextProductId, normalized, name.trim(), category, openingStock, lowStockLimit);
        products.add(p);
        try {
            fileManager.saveProducts(products);
            codes.add(normalized);
            nextProductId++;
        } catch (IOException ex) {
            products.remove(p);
            throw ex;
        }
    }

    public void addStock(int productId, int quantity) throws IOException {
        recordMovement(productId, MovementType.IN, quantity);
    }

    public void removeStock(int productId, int quantity) throws IOException {
        recordMovement(productId, MovementType.OUT, quantity);
    }

    private void recordMovement(int productId, MovementType type, int quantity) throws IOException {
        Product p = findProduct(productId);
        if (p == null) throw new IllegalArgumentException("Product ID not found.");
        checkRange(quantity, 1, 1_000_000, "Quantity");
        if (type == MovementType.OUT && quantity > getCurrentStock(productId))
            throw new IllegalArgumentException("Not enough stock. Change refused.");

        StockMovement movement = new StockMovement(nextMovementId, productId, type, quantity);
        movements.add(movement);
        try {
            fileManager.saveMovements(movements);
            nextMovementId++;
        } catch (IOException ex) {
            movements.remove(movement);
            throw ex;
        }
    }

    public long getCurrentStock(int productId) {
        Product p = findProduct(productId);
        if (p == null) throw new IllegalArgumentException("Product ID not found.");
        long balance = p.getOpeningStock();
        for (StockMovement m : movements) {
            if (m.getProductId() == productId)
                balance += m.getType() == MovementType.IN ? m.getQuantity() : -m.getQuantity();
        }
        return balance;
    }

    public List<Product> getLowStockProducts() {
        List<Product> low = new ArrayList<>();
        for (Product p : products)
            if (getCurrentStock(p.getId()) <= p.getLowStockLimit()) low.add(p);
        return low;
    }

    public String buildReport() {
        long units = 0;
        for (Product p : products) units += getCurrentStock(p.getId());
        return "SMALL SHOP STOCK REPORT\n"
                + "Total products: " + products.size() + "\n"
                + "Total stock units: " + units + "\n"
                + "Low-stock products: " + getLowStockProducts().size() + "\n"
                + "Recorded movements: " + movements.size();
    }

    public void saveReport() throws IOException {
        fileManager.saveReport(buildReport());
    }

    private static void validateText(String value, String label) {
        if (value == null || value.trim().isEmpty() || value.contains("|")
                || value.contains("\n") || value.contains("\r"))
            throw new IllegalArgumentException(label + " cannot be blank or contain | or line breaks.");
    }

    private static void checkRange(int value, int min, int max, String label) {
        if (value < min || value > max)
            throw new IllegalArgumentException(label + " must be from " + min + " to " + max + ".");
    }
}
