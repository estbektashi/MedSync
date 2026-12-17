import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Owns the medicine list and records incoming deliveries. */
public final class Inventory {
    private final List<Medicine> medicines = new ArrayList<>(); // Registered medicines.
    private final List<Delivery> deliveries = new ArrayList<>(); // Delivery history.
    private final Set<UUID> deliveryIds = new HashSet<>(); // IDs already recorded.
    private final Clock clock; // Controls today's date for delivery validation and reports.

    public Inventory() { this(Clock.systemDefaultZone()); } // Use the local time zone.

    public Inventory(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock"); // Allow a fixed clock in tests.
    }

    public record Alert(String medicineName, String batchNumber, AlertType type) {}

    public List<Medicine> getMedicines() { return List.copyOf(medicines); } // Read-only list copy.
    public List<Delivery> getDeliveries() { return List.copyOf(deliveries); } // Read-only history copy.

    public void addMedicine(Medicine medicine) {
        Objects.requireNonNull(medicine, "medicine");
        if (findMedicine(medicine.getName()).isPresent()) {
            throw new IllegalArgumentException("Medicine already exists: " + medicine.getName());
        }
        medicines.add(medicine);
    }

    public Optional<Medicine> findMedicine(String name) {
        if (name == null || name.isBlank()) return Optional.empty(); // No valid search name.
        return medicines.stream()
                .filter(medicine -> medicine.getName().equalsIgnoreCase(name.trim())) // Ignore case.
                .findFirst(); // Return the first match, if any.
    }

    public boolean removeMedicine(String name) {
        Optional<Medicine> medicine = findMedicine(name);
        return medicine.isPresent() && medicines.remove(medicine.get()); // Remove only if found.
    }

    /** Records a delivery once and updates its batch. */
    public void registerDelivery(Delivery delivery) {
        Objects.requireNonNull(delivery, "delivery");
        if (delivery.getDate().isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException("A future delivery cannot be added to stock");
        }
        if (deliveryIds.contains(delivery.getId())) {
            throw new IllegalArgumentException("Delivery already recorded: " + delivery.getId());
        }
        Medicine medicine = delivery.getMedicine();
        if (findMedicine(medicine.getName()).orElse(null) != medicine) {
            throw new IllegalArgumentException("Delivery medicine must be registered in this inventory");
        }
        for (Batch batch : medicine.getBatches()) {
            if (batch.getBatchNumber().equals(delivery.getBatchNumber())) {
                if (!batch.getExpirationDate().equals(delivery.getExpirationDate())) {
                    throw new IllegalArgumentException("Expiration date differs for existing batch");
                }
                batch.addQuantity(delivery.getQuantity()); // This also checks for integer overflow.
                recordDelivery(delivery);
                return;
            }
        }
        medicine.addBatch(new Batch(delivery.getBatchNumber(), delivery.getQuantity(),
                delivery.getExpirationDate()));
        recordDelivery(delivery);
    }

    private void recordDelivery(Delivery delivery) {
        deliveries.add(delivery); // Keep the history and ID set in sync after stock is updated.
        deliveryIds.add(delivery.getId());
    }

    /** Expiration dates remain usable through the stated day. */
    public List<Alert> getAlerts(StockPolicy policy, LocalDate today, int warningDays) {
        Objects.requireNonNull(policy, "policy");
        Objects.requireNonNull(today, "today");
        if (warningDays < 0) throw new IllegalArgumentException("warningDays must be nonnegative");
        List<Alert> alerts = new ArrayList<>();
        for (Medicine medicine : medicines) {
            if (policy.isLowStock(medicine, today)) { // Use the same date for every alert.
                alerts.add(new Alert(medicine.getName(), null, AlertType.LOW_STOCK));
            }
            for (Batch batch : medicine.getBatches()) {
                if (batch.getQuantity() <= 0) continue; // Empty batches need no alert.
                long days = ChronoUnit.DAYS.between(today, batch.getExpirationDate());
                if (days < 0) {
                    alerts.add(new Alert(medicine.getName(), batch.getBatchNumber(), AlertType.EXPIRED));
                } else if (days <= warningDays) {
                    alerts.add(new Alert(medicine.getName(), batch.getBatchNumber(), AlertType.EXPIRING_SOON));
                }
            }
        }
        return List.copyOf(alerts);
    }

    public String generateReport() {
        LocalDate today = LocalDate.now(clock);
        StringBuilder report = new StringBuilder("Inventory report\n");
        for (Medicine medicine : medicines) {
            report.append(medicine.getName()).append(" | Total: ").append(medicine.getTotalQuantity())
                    .append(" | Usable: ").append(medicine.getUsableQuantity(today)).append('\n');
            for (Batch batch : medicine.getBatches()) {
                report.append("  Batch ").append(batch.getBatchNumber())
                        .append(" | Quantity: ").append(batch.getQuantity())
                        .append(" | Expires: ").append(batch.getExpirationDate()).append('\n');
            }
        }
        return report.toString();
    }
}
