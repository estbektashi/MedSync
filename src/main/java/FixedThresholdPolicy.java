import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/** Flags usable stock at or below the medicine's configured minimum. */
public final class FixedThresholdPolicy extends StockPolicy {
    private final Clock clock;

    public FixedThresholdPolicy() { this(Clock.systemDefaultZone()); }

    public FixedThresholdPolicy(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public boolean isLowStock(Medicine medicine) {
        Objects.requireNonNull(medicine, "medicine");
        return medicine.getUsableQuantity(LocalDate.now(clock)) <= medicine.getMinimumStock();
    }
}
