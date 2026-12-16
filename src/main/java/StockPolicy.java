/** Defines how a medicine's stock is assessed. */
public abstract class StockPolicy { // Defines an abstract class that other stock policies extend.
    public abstract boolean isLowStock(Medicine medicine); // Declares a method subclasses must implement; it returns true for low stock.
} // Ends the StockPolicy class.
