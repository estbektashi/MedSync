import java.time.LocalDate; // Imports the date type used for checking expired batches.
import java.util.ArrayList; // Imports a resizable list implementation.
import java.util.List; // Imports the list interface.
import java.util.Objects; // Imports helpers for checking null values.

/** Medicine details, stock settings and the batches held for this medicine. */
public final class Medicine { // Defines the Medicine class; final prevents subclassing.
    private final String name; // Stores the medicine name; final means the field is assigned once.
    private final int minimumStock; // Stores the minimum stock level as a whole number.
    private final double dailyDemand; // Stores the expected demand per day, which may be fractional.
    private final int daysUntilNextDelivery; // Stores the number of days until the next delivery.
    private final List<Batch> batches = new ArrayList<>(); // Creates an empty list of batches for this medicine.

    public Medicine(String name, int minimumStock, double dailyDemand, int daysUntilNextDelivery) { // Constructor receives the medicine name and stock settings.
        this.name = Objects.requireNonNull(name, "name").trim(); // Rejects a null name, trims spaces and stores the result in this object.
        if (this.name.isEmpty() || minimumStock < 0 || !Double.isFinite(dailyDemand) // Checks for an empty name, negative minimum or non-finite demand.
                || dailyDemand < 0 || daysUntilNextDelivery < 0) { // Also checks for negative demand or delivery days; || means OR.
            throw new IllegalArgumentException("Name and nonnegative stock and demand settings are required"); // Stops construction with an error if any setting is invalid.
        } // Ends the validation block.
        this.minimumStock = minimumStock; // Stores the validated minimum stock level.
        this.dailyDemand = dailyDemand; // Stores the validated daily demand.
        this.daysUntilNextDelivery = daysUntilNextDelivery; // Stores the validated delivery interval.
    } // Ends the constructor.

    public String getName() { return name; } // Returns the medicine name.
    public int getMinimumStock() { return minimumStock; } // Returns the minimum stock level.
    public double getDailyDemand() { return dailyDemand; } // Returns the expected daily demand.
    public int getDaysUntilNextDelivery() { return daysUntilNextDelivery; } // Returns the number of days until delivery.
    public List<Batch> getBatches() { return List.copyOf(batches); } // Returns a read-only copy of the batch list.

    public void addBatch(Batch batch) { // Defines a method to add a batch; void means it returns no value.
        Objects.requireNonNull(batch, "batch"); // Rejects a null batch.
        if (batches.stream().anyMatch(existing -> existing.getBatchNumber().equals(batch.getBatchNumber()))) { // Checks whether any existing batch has the same number.
            throw new IllegalArgumentException("Duplicate batch number: " + batch.getBatchNumber()); // Throws an error when the batch number already exists.
        } // Ends the duplicate check.
        batches.add(batch); // Adds the batch to the list.
    } // Ends the addBatch method.

    public long getTotalQuantity() { // Defines a method that returns the total quantity as a long integer.
        return batches.stream().mapToLong(Batch::getQuantity).sum(); // Reads every batch quantity as a long and adds the values together.
    } // Ends the total quantity method.

    public long getUsableQuantity(LocalDate date) { // Defines a method to count usable stock on the supplied date.
        Objects.requireNonNull(date, "date"); // Rejects a null date.
        return batches.stream().filter(batch -> !batch.isExpired(date)) // Keeps only batches that have not expired on that date.
                .mapToLong(Batch::getQuantity).sum(); // Adds the quantities of the remaining batches and returns the sum.
    } // Ends the usable quantity method.
} // Ends the Medicine class.
