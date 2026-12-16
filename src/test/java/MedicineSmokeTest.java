import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Standalone tests for the medicine model and fixed threshold policy. */
public class MedicineSmokeTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void rejects(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Clock clock = Clock.fixed(Instant.parse("2026-01-10T12:00:00Z"), ZoneOffset.UTC);
        Medicine medicine = new Medicine(" Paracetamol ", 5, 2.5, 3);
        FixedThresholdPolicy policy = new FixedThresholdPolicy(clock);
        check(medicine.getName().equals("Paracetamol"), "trimmed name");
        check(policy.isLowStock(medicine), "empty stock is low");

        Batch current = new Batch("A", 5, today);
        medicine.addBatch(current);
        medicine.addBatch(new Batch("B", 100, today.minusDays(1)));
        check(medicine.getTotalQuantity() == 105, "total includes expired stock");
        check(medicine.getUsableQuantity(today) == 5, "expiration day is usable");
        check(policy.isLowStock(medicine), "threshold equality is low");
        current.addQuantity(1);
        check(!policy.isLowStock(medicine), "above threshold is not low");
        rejects(() -> medicine.addBatch(new Batch("A", 1, today)));
        rejects(() -> current.addQuantity(0));
        rejects(() -> new Batch(" ", 1, today));
        rejects(() -> new Medicine("", 0, 0, 0));
        rejects(() -> new Medicine("Invalid", 0, Double.NaN, 1));
        rejects(() -> new Medicine("Invalid", -1, 1, 1));
        try {
            medicine.getBatches().clear();
            throw new AssertionError("Batch list must be read-only");
        } catch (UnsupportedOperationException expected) {
            // Inventory changes must go through the model methods.
        }
        System.out.println("Medicine smoke test passed");
    }
}
