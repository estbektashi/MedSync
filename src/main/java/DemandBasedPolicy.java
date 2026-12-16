import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Flags stock that cannot cover expected demand until the next delivery. */
public final class DemandBasedPolicy extends StockPolicy {
    public DemandBasedPolicy() { super(); } // Uses the default clock.

    public DemandBasedPolicy(Clock clock) { super(clock); } // Allows a fixed clock in tests.

    @Override
    public boolean isLowStock(Medicine medicine, LocalDate date) {
        Objects.requireNonNull(medicine, "medicine"); // Rejects a missing medicine.
        Objects.requireNonNull(date, "date"); // Rejects a missing date.
        double dailyDemand = medicine.getDailyDemand(); // Expected units per day.
        int days = medicine.getDaysUntilNextDelivery(); // Number of days to cover.
        double needed = dailyDemand * days; // Total expected demand.
        if (needed == 0) return false; // There is no demand to cover.
        List<Batch> batches = medicine.getBatches().stream()
                .filter(batch -> !batch.isExpired(date)) // Ignore already expired batches.
                .sorted(Comparator.comparing(Batch::getExpirationDate)) // Use the earliest expiry first.
                .toList();
        double covered = 0; // Expected demand covered by usable batches.
        for (Batch batch : batches) {
            long usableDays = Math.min((long) days,
                    ChronoUnit.DAYS.between(date, batch.getExpirationDate()) + 1); // Expiry day is usable.
            double demandBeforeExpiry = dailyDemand * usableDays; // Demand that can use this batch.
            double remaining = Math.max(0, demandBeforeExpiry - covered); // Avoid counting demand twice.
            covered += Math.min(batch.getQuantity(), remaining); // Limit coverage to available stock.
            if (covered >= needed) return false; // Enough stock covers the full period.
        }
        return covered < needed; // Flag a shortage when some demand remains uncovered.
    }
}
