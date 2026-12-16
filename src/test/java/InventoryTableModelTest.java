import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Checks the rows and expiration labels without opening a window. */
public class InventoryTableModelTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Inventory inventory = new Inventory(Clock.fixed(Instant.parse("2026-01-10T12:00:00Z"), ZoneOffset.UTC));
        Medicine medicine = new Medicine("Test", 5, 1, 7);
        inventory.addMedicine(medicine);
        inventory.addMedicine(new Medicine("Empty", 0, 0, 0));
        inventory.registerDelivery(new Delivery(today.minusDays(3), medicine, "OLD", today.minusDays(1), 2));
        inventory.registerDelivery(new Delivery(today, medicine, "SOON", today.plusDays(5), 3));
        inventory.registerDelivery(new Delivery(today, medicine, "NEW", today.plusDays(60), 4));

        InventoryTableModel model = new InventoryTableModel();
        model.refresh(inventory, today, 30);
        check(model.getRowCount() == 4 && model.getColumnCount() == 5, "table dimensions");
        check(model.getValueAt(0, 4).equals("Expired"), "expired status");
        check(model.getValueAt(1, 4).equals("Expiring soon"), "warning status");
        check(model.getValueAt(2, 4).equals("Available"), "available status");
        check(model.getValueAt(3, 4).equals("No batches"), "empty medicine row");
        check(model.getColumnClass(2) == Integer.class, "quantity sorts numerically");
        check(model.getColumnClass(3) == LocalDate.class, "expiration sorts by date");
        System.out.println("Inventory table model test passed");
    }
}
