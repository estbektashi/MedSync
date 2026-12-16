import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/** Flags usable stock at or below the configured minimum. */
public final class FixedThresholdPolicy extends StockPolicy {
    public FixedThresholdPolicy() { super(); } // Uses the default clock.

    public FixedThresholdPolicy(Clock clock) { super(clock); } // Allows a fixed clock in tests.

    @Override
    public boolean isLowStock(Medicine medicine, LocalDate date) {
        Objects.requireNonNull(medicine, "medicine"); // Rejects a missing medicine.
        Objects.requireNonNull(date, "date"); // Rejects a missing date.
        return medicine.getUsableQuantity(date) <= medicine.getMinimumStock(); // Includes equality.
    }
}
