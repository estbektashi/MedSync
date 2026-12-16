/** Defines how a medicine's stock is assessed. */
public abstract class StockPolicy {
    public abstract boolean isLowStock(Medicine medicine);
}
