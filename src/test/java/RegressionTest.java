import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

/** Tests dates, duplicate deliveries and stock coverage across expiry dates. */
public class RegressionTest {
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
        Inventory inventory = new Inventory(clock);
        Medicine medicine = new Medicine("Test", 0, 2, 10);
        inventory.addMedicine(medicine);
        Delivery delivery = new Delivery(today, medicine, "A", today, 20);
        inventory.registerDelivery(delivery);
        rejects(() -> inventory.registerDelivery(delivery));
        rejects(() -> inventory.registerDelivery(new Delivery(delivery.getId(), today, medicine,
                "A", today, 20)));
        rejects(() -> inventory.registerDelivery(new Delivery(today.plusDays(1), medicine,
                "B", today.plusDays(20), 1)));
        check(medicine.getTotalQuantity() == 20, "rejected deliveries must not change stock");
        check(inventory.getDeliveries().size() == 1, "rejected deliveries must not enter history");
        DemandBasedPolicy demand = new DemandBasedPolicy(clock);
        check(demand.isLowStock(medicine), "stock expiring today cannot cover ten days");
        inventory.registerDelivery(new Delivery(UUID.randomUUID(), today, medicine,
                "B", today.plusDays(20), 18));
        check(!demand.isLowStock(medicine), "earliest expiry plus later stock covers demand");
        Medicine dated = new Medicine("Date test", 0, 0, 0);
        dated.addBatch(new Batch("C", 1, today));
        Inventory dates = new Inventory(clock);
        dates.addMedicine(dated);
        Clock tomorrow = Clock.offset(clock, java.time.Duration.ofDays(1));
        var alerts = dates.getAlerts(new FixedThresholdPolicy(tomorrow), today, 0);
        check(alerts.stream().noneMatch(a -> a.type() == AlertType.LOW_STOCK),
                "alerts must use the supplied date for stock too");
        check(alerts.stream().anyMatch(a -> a.type() == AlertType.EXPIRING_SOON),
                "expiration day is usable");
        check(dates.getAlerts(new FixedThresholdPolicy(clock), today.plusDays(1), 0)
                .stream().anyMatch(a -> a.type() == AlertType.EXPIRED), "expired alert");
        System.out.println("Regression tests passed");
    }
}
