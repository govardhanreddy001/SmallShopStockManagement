public class Product {
    private final int id;
    private final String code;
    private final String name;
    private final String category;
    private final int openingStock;
    private final int lowStockLimit;

    public Product(int id, String code, String name, String category,
                   int openingStock, int lowStockLimit) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.category = category;
        this.openingStock = openingStock;
        this.lowStockLimit = lowStockLimit;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getOpeningStock() { return openingStock; }
    public int getLowStockLimit() { return lowStockLimit; }

    public void showDetails(long currentStock) {
        System.out.printf("ID: %d | Code: %s | Name: %s | Category: %s | Stock: %d | Low limit: %d%n",
                id, code, name, category, currentStock, lowStockLimit);
    }
}
