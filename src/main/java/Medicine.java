import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Medicine details, stock settings and the batches held for this medicine. */
public final class Medicine {
    private final String name;
    private final int minimumStock;
    private final double dailyDemand;
    private final int daysUntilNextDelivery;
    private final List<Batch> batches = new ArrayList<>();

    public Medicine(String name, int minimumStock, double dailyDemand, int daysUntilNextDelivery) {
        this.name = Objects.requireNonNull(name, "name").trim();
        if (this.name.isEmpty() || minimumStock < 0 || !Double.isFinite(dailyDemand)
                || dailyDemand < 0 || daysUntilNextDelivery < 0) {
            throw new IllegalArgumentException("Name and nonnegative stock and demand settings are required");
        }
        this.minimumStock = minimumStock;
        this.dailyDemand = dailyDemand;
        this.daysUntilNextDelivery = daysUntilNextDelivery;
    }

    public String getName() { return name; }
    public int getMinimumStock() { return minimumStock; }
    public double getDailyDemand() { return dailyDemand; }
    public int getDaysUntilNextDelivery() { return daysUntilNextDelivery; }
    public List<Batch> getBatches() { return List.copyOf(batches); }

    public void addBatch(Batch batch) {
        Objects.requireNonNull(batch, "batch");
        if (batches.stream().anyMatch(existing -> existing.getBatchNumber().equals(batch.getBatchNumber()))) {
            throw new IllegalArgumentException("Duplicate batch number: " + batch.getBatchNumber());
        }
        batches.add(batch);
    }

    public long getTotalQuantity() {
        return batches.stream().mapToLong(Batch::getQuantity).sum();
    }

    public long getUsableQuantity(LocalDate date) {
        Objects.requireNonNull(date, "date");
        return batches.stream().filter(batch -> !batch.isExpired(date))
                .mapToLong(Batch::getQuantity).sum();
    }
}
