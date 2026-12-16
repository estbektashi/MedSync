import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Owns the medicine list and records incoming deliveries. */
public final class Inventory {
    private final List<Medicine> medicines = new ArrayList<>();
    private final List<Delivery> deliveries = new ArrayList<>();

    public record Alert(String medicineName, String batchNumber, AlertType type) {}

    public List<Medicine> getMedicines() { return List.copyOf(medicines); }
    public List<Delivery> getDeliveries() { return List.copyOf(deliveries); }

    public void addMedicine(Medicine medicine) {
        Objects.requireNonNull(medicine, "medicine");
        if (findMedicine(medicine.getName()).isPresent()) {
            throw new IllegalArgumentException("Medicine already exists: " + medicine.getName());
        }
        medicines.add(medicine);
    }

    public Optional<Medicine> findMedicine(String name) {
        if (name == null || name.isBlank()) return Optional.empty();
        return medicines.stream()
                .filter(medicine -> medicine.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }

    public boolean removeMedicine(String name) {
        Optional<Medicine> medicine = findMedicine(name);
        return medicine.isPresent() && medicines.remove(medicine.get());
    }

    /** Adds stock to an existing batch or creates a new one. */
    public void registerDelivery(Delivery delivery) {
        Objects.requireNonNull(delivery, "delivery");
        Medicine medicine = delivery.getMedicine();
        if (findMedicine(medicine.getName()).orElse(null) != medicine) {
            throw new IllegalArgumentException("Delivery medicine must be registered in this inventory");
        }
        for (Batch batch : medicine.getBatches()) {
            if (batch.getBatchNumber().equals(delivery.getBatchNumber())) {
                if (!batch.getExpirationDate().equals(delivery.getExpirationDate())) {
                    throw new IllegalArgumentException("Expiration date differs for existing batch");
                }
                Math.addExact(batch.getQuantity(), delivery.getQuantity());
                batch.addQuantity(delivery.getQuantity());
                deliveries.add(delivery);
                return;
            }
        }
        medicine.addBatch(new Batch(delivery.getBatchNumber(), delivery.getQuantity(),
                delivery.getExpirationDate()));
        deliveries.add(delivery);
    }

    /** A batch expires after its expiration date; the date itself is still usable. */
    public List<Alert> getAlerts(StockPolicy policy, LocalDate today, int warningDays) {
        Objects.requireNonNull(policy, "policy");
        Objects.requireNonNull(today, "today");
        if (warningDays < 0) throw new IllegalArgumentException("warningDays must be nonnegative");
        List<Alert> alerts = new ArrayList<>();
        for (Medicine medicine : medicines) {
            if (policy.isLowStock(medicine)) {
                alerts.add(new Alert(medicine.getName(), null, AlertType.LOW_STOCK));
            }
            for (Batch batch : medicine.getBatches()) {
                if (batch.getQuantity() <= 0) continue;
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
        StringBuilder report = new StringBuilder("Inventory report\n");
        for (Medicine medicine : medicines) {
            long total = 0;
            for (Batch batch : medicine.getBatches()) total += batch.getQuantity();
            report.append(medicine.getName()).append(" | Total: ").append(total).append('\n');
            for (Batch batch : medicine.getBatches()) {
                report.append("  Batch ").append(batch.getBatchNumber())
                        .append(" | Quantity: ").append(batch.getQuantity())
                        .append(" | Expires: ").append(batch.getExpirationDate()).append('\n');
            }
        }
        return report.toString();
    }
}
