import java.time.Clock; // Imports Clock so the current date can be controlled in tests.
import java.time.LocalDate; // Imports the date type used for the stock check.
import java.util.Objects; // Imports helpers for checking null values.

/** Flags usable stock at or below the medicine's configured minimum. */
public final class FixedThresholdPolicy extends StockPolicy { // Defines a policy that inherits from StockPolicy.
    private final Clock clock; // Stores the clock used to determine today's date.

    public FixedThresholdPolicy() { this(Clock.systemDefaultZone()); } // Default constructor uses the computer's local time zone.

    public FixedThresholdPolicy(Clock clock) { // Constructor accepts a clock, which can also be fixed for tests.
        this.clock = Objects.requireNonNull(clock, "clock"); // Rejects a null clock and stores the supplied clock.
    } // Ends the constructor.

    @Override // Tells Java this method implements the inherited abstract method.
    public boolean isLowStock(Medicine medicine) { // Defines the low-stock check for a medicine.
        Objects.requireNonNull(medicine, "medicine"); // Rejects a null medicine.
        return medicine.getUsableQuantity(LocalDate.now(clock)) <= medicine.getMinimumStock(); // Returns true when usable stock today is at or below the minimum.
    } // Ends the low-stock check.
} // Ends the FixedThresholdPolicy class.
