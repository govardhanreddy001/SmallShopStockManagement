public class StockMovement {
    private final int id;
    private final int productId;
    private final MovementType type;
    private final int quantity;

    public StockMovement(int id, int productId, MovementType type, int quantity) {
        this.id = id;
        this.productId = productId;
        this.type = type;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public MovementType getType() { return type; }
    public int getQuantity() { return quantity; }
}
