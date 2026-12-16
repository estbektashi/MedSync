import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/** Run with the model classes once both branches are combined. */
public class InventorySmokeTest {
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
        Medicine medicine = new Medicine("Amoxicillin", 5, 3.0, 4);
        Inventory inventory = new Inventory(clock);
        inventory.addMedicine(medicine);
        rejects(() -> inventory.addMedicine(medicine));
        check(inventory.findMedicine(" amoxicillin ").orElseThrow() == medicine, "case-insensitive search");

        inventory.registerDelivery(new Delivery(today, medicine, "A", today.plusDays(2), 5));
        inventory.registerDelivery(new Delivery(today, medicine, "A", today.plusDays(2), 2));
        inventory.registerDelivery(new Delivery(today.minusDays(3), medicine, "B", today.minusDays(1), 50));
        check(medicine.getBatches().size() == 2, "matching batches should be combined");
        check(medicine.getBatches().get(0).getQuantity() == 7, "batch quantity");
        rejects(() -> inventory.registerDelivery(new Delivery(today, medicine, "A", today.plusDays(3), 1)));
        check(inventory.getDeliveries().size() == 3, "failed delivery should not be recorded");

        DemandBasedPolicy policy = new DemandBasedPolicy(clock);
        check(policy.isLowStock(medicine), "expired stock must not cover demand");
        List<Inventory.Alert> alerts = inventory.getAlerts(policy, today, 2);
        check(alerts.stream().anyMatch(a -> a.type() == AlertType.LOW_STOCK), "low stock alert");
        check(alerts.stream().anyMatch(a -> a.type() == AlertType.EXPIRING_SOON), "expiring alert");
        check(alerts.stream().anyMatch(a -> a.type() == AlertType.EXPIRED), "expired alert");
        check(inventory.generateReport().contains("Total: 57"), "report total");
        check(inventory.removeMedicine("Amoxicillin"), "remove medicine");
        check(inventory.getMedicines().isEmpty(), "inventory should be empty");
        System.out.println("Inventory smoke test passed");
    }
}
