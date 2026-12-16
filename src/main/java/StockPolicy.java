import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/** Base class for policies that decide whether stock is low. */
public abstract class StockPolicy {
    private final Clock clock; // Supplies today's date for the one-argument method.

    protected StockPolicy() { this(Clock.systemDefaultZone()); } // Uses the local time zone.

    protected StockPolicy(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock"); // Rejects a missing clock.
    }

    public final boolean isLowStock(Medicine medicine) {
        return isLowStock(medicine, LocalDate.now(clock)); // Uses the policy's clock.
    }

    /** Checks stock on the supplied date, so alerts and stock use the same day. */
    public abstract boolean isLowStock(Medicine medicine, LocalDate date);
}
