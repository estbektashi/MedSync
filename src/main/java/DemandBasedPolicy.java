import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/** Flags stock that cannot cover expected demand until the next delivery. */
public final class DemandBasedPolicy extends StockPolicy {
    private final Clock clock;

    public DemandBasedPolicy() { this(Clock.systemDefaultZone()); }

    public DemandBasedPolicy(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public boolean isLowStock(Medicine medicine) {
        Objects.requireNonNull(medicine, "medicine");
        double dailyDemand = medicine.getDailyDemand();
        int days = medicine.getDaysUntilNextDelivery();
        if (!Double.isFinite(dailyDemand) || dailyDemand < 0 || days < 0) {
            throw new IllegalArgumentException("Demand and delivery interval must be nonnegative");
        }
        LocalDate today = LocalDate.now(clock);
        long usableStock = 0;
        for (Batch batch : medicine.getBatches()) {
            if (!batch.getExpirationDate().isBefore(today)) {
                usableStock += batch.getQuantity();
            }
        }
        return usableStock < dailyDemand * days;
    }
}
