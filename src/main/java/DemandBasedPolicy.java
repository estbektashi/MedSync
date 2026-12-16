import java.time.Clock; // Imports Clock so tests can control the current date.
import java.time.LocalDate; // Imports the date type used to check batch expiration.
import java.util.Objects; // Imports helpers for checking null values.

/** Flags stock that cannot cover expected demand until the next delivery. */
public final class DemandBasedPolicy extends StockPolicy { // Defines a stock policy that inherits from StockPolicy.
    private final Clock clock; // Stores the clock used to determine today.

    public DemandBasedPolicy() { this(Clock.systemDefaultZone()); } // The default constructor uses the computer's local time zone.

    public DemandBasedPolicy(Clock clock) { // This constructor accepts a clock, including a fixed clock for tests.
        this.clock = Objects.requireNonNull(clock, "clock"); // Rejects a null clock and stores the supplied clock.
    } // Ends the constructor.

    @Override // Tells Java this method implements the inherited abstract method.
    public boolean isLowStock(Medicine medicine) { // Defines the low-stock check for a medicine.
        Objects.requireNonNull(medicine, "medicine"); // Rejects a null medicine.
        double dailyDemand = medicine.getDailyDemand(); // Reads the expected number of units needed each day.
        int days = medicine.getDaysUntilNextDelivery(); // Reads the number of days until the next delivery.
        if (!Double.isFinite(dailyDemand) || dailyDemand < 0 || days < 0) { // Checks for invalid demand values or a negative delivery interval.
            throw new IllegalArgumentException("Demand and delivery interval must be nonnegative"); // Throws an error when the demand settings are invalid.
        } // Ends the validation block.
        LocalDate today = LocalDate.now(clock); // Gets today's date from the clock.
        long usableStock = 0; // Starts the usable stock total at zero.
        for (Batch batch : medicine.getBatches()) { // Loops through every batch of the medicine.
            if (!batch.getExpirationDate().isBefore(today)) { // Checks that the batch has not expired today; ! means NOT.
                usableStock += batch.getQuantity(); // Adds the quantity of this usable batch to the total.
            } // Ends the expiration check.
        } // Ends the batch loop.
        return usableStock < dailyDemand * days; // Returns true if usable stock is less than daily demand times days until delivery.
    } // Ends the low-stock method.
} // Ends the DemandBasedPolicy class.
