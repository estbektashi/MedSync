import java.time.LocalDate; // Imports the date type used for expiration alerts.
import java.time.temporal.ChronoUnit; // Imports time units used to calculate days between dates.
import java.util.ArrayList; // Imports a resizable list implementation.
import java.util.List; // Imports the list interface.
import java.util.Objects; // Imports helpers for checking null values.
import java.util.Optional; // Imports Optional to represent a search that may find nothing.

/** Owns the medicine list and records incoming deliveries. */
public final class Inventory { // Defines the Inventory class; final prevents subclassing.
    private final List<Medicine> medicines = new ArrayList<>(); // Creates the list of medicines in the inventory.
    private final List<Delivery> deliveries = new ArrayList<>(); // Creates the list of recorded deliveries.

    public record Alert(String medicineName, String batchNumber, AlertType type) {} // Defines an alert containing a medicine name, batch number and alert type.

    public List<Medicine> getMedicines() { return List.copyOf(medicines); } // Returns a read-only copy of the medicine list.
    public List<Delivery> getDeliveries() { return List.copyOf(deliveries); } // Returns a read-only copy of the delivery list.

    public void addMedicine(Medicine medicine) { // Defines a method to add a medicine.
        Objects.requireNonNull(medicine, "medicine"); // Rejects a null medicine.
        if (findMedicine(medicine.getName()).isPresent()) { // Checks whether a medicine with this name already exists.
            throw new IllegalArgumentException("Medicine already exists: " + medicine.getName()); // Throws an error to prevent a duplicate medicine.
        } // Ends the duplicate check.
        medicines.add(medicine); // Adds the medicine to the inventory.
    } // Ends the addMedicine method.

    public Optional<Medicine> findMedicine(String name) { // Defines a search that may return a medicine or an empty result.
        if (name == null || name.isBlank()) return Optional.empty(); // Returns an empty result for a null or blank search name.
        return medicines.stream() // Starts processing the medicine list as a stream.
                .filter(medicine -> medicine.getName().equalsIgnoreCase(name.trim())) // Keeps medicines whose names match after trimming spaces, ignoring case.
                .findFirst(); // Returns the first matching medicine, or an empty Optional.
    } // Ends the findMedicine method.

    public boolean removeMedicine(String name) { // Defines a method to remove a medicine by name.
        Optional<Medicine> medicine = findMedicine(name); // Searches for the medicine and stores the optional result.
        return medicine.isPresent() && medicines.remove(medicine.get()); // Removes it if found; returns true only if removal succeeds.
    } // Ends the removeMedicine method.

    /** Adds stock to an existing batch or creates a new one. */
    public void registerDelivery(Delivery delivery) { // Defines a method that records a delivery and updates stock.
        Objects.requireNonNull(delivery, "delivery"); // Rejects a null delivery.
        Medicine medicine = delivery.getMedicine(); // Gets the medicine from the delivery.
        if (findMedicine(medicine.getName()).orElse(null) != medicine) { // Checks that this exact medicine object is registered in the inventory.
            throw new IllegalArgumentException("Delivery medicine must be registered in this inventory"); // Rejects deliveries for medicines outside this inventory.
        } // Ends the registration check.
        for (Batch batch : medicine.getBatches()) { // Loops through the medicine's existing batches.
            if (batch.getBatchNumber().equals(delivery.getBatchNumber())) { // Checks whether the batch number matches the delivery.
                if (!batch.getExpirationDate().equals(delivery.getExpirationDate())) { // Checks whether the matching batch has a different expiration date.
                    throw new IllegalArgumentException("Expiration date differs for existing batch"); // Rejects a conflicting expiration date.
                } // Ends the expiration consistency check.
                Math.addExact(batch.getQuantity(), delivery.getQuantity()); // Checks that adding the quantities will not overflow an integer.
                batch.addQuantity(delivery.getQuantity()); // Adds the delivered quantity to the existing batch.
                deliveries.add(delivery); // Records the delivery in the history list.
                return; // Returns immediately because the existing batch was updated.
            } // Ends the matching-batch check.
        } // Ends the loop over existing batches.
        medicine.addBatch(new Batch(delivery.getBatchNumber(), delivery.getQuantity(), // Starts creating a new batch using the delivery's number and quantity.
                delivery.getExpirationDate())); // Supplies the expiration date and adds the new batch to the medicine.
        deliveries.add(delivery); // Records the delivery in the history list.
    } // Ends the registerDelivery method.

    /** A batch expires after its expiration date; the date itself is still usable. */
    public List<Alert> getAlerts(StockPolicy policy, LocalDate today, int warningDays) { // Defines an alert method using a stock policy, date and warning window.
        Objects.requireNonNull(policy, "policy"); // Rejects a null stock policy.
        Objects.requireNonNull(today, "today"); // Rejects a null date.
        if (warningDays < 0) throw new IllegalArgumentException("warningDays must be nonnegative"); // Rejects a negative warning window.
        List<Alert> alerts = new ArrayList<>(); // Creates the list that will hold the alerts.
        for (Medicine medicine : medicines) { // Loops through all medicines.
            if (policy.isLowStock(medicine)) { // Asks the selected policy whether this medicine has low stock.
                alerts.add(new Alert(medicine.getName(), null, AlertType.LOW_STOCK)); // Adds a low-stock alert; null means it applies to the whole medicine.
            } // Ends the low-stock check.
            for (Batch batch : medicine.getBatches()) { // Loops through the medicine's batches.
                if (batch.getQuantity() <= 0) continue; // Skips batches with no remaining quantity.
                long days = ChronoUnit.DAYS.between(today, batch.getExpirationDate()); // Calculates days from the supplied date to the expiration date.
                if (days < 0) { // Checks whether the expiration date is in the past.
                    alerts.add(new Alert(medicine.getName(), batch.getBatchNumber(), AlertType.EXPIRED)); // Adds an expired alert for this batch.
                } else if (days <= warningDays) { // Otherwise checks whether expiration is within the warning window.
                    alerts.add(new Alert(medicine.getName(), batch.getBatchNumber(), AlertType.EXPIRING_SOON)); // Adds an expiring-soon alert for this batch.
                } // Ends the expiration checks.
            } // Ends the batch loop.
        } // Ends the medicine loop.
        return List.copyOf(alerts); // Returns a read-only copy of the alert list.
    } // Ends the getAlerts method.

    public String generateReport() { // Defines a method that builds an inventory report as text.
        StringBuilder report = new StringBuilder("Inventory report\n"); // Creates a text builder with the report heading and a newline.
        for (Medicine medicine : medicines) { // Loops through all medicines for the report.
            long total = 0; // Starts the medicine's total quantity at zero.
            for (Batch batch : medicine.getBatches()) total += batch.getQuantity(); // Adds every batch quantity, including expired stock, to the total.
            report.append(medicine.getName()).append(" | Total: ").append(total).append('\n'); // Appends the medicine name and total, then starts a new line.
            for (Batch batch : medicine.getBatches()) { // Loops through the medicine's batches for the report.
                report.append("  Batch ").append(batch.getBatchNumber()) // Appends the batch number.
                        .append(" | Quantity: ").append(batch.getQuantity()) // Appends the batch quantity.
                        .append(" | Expires: ").append(batch.getExpirationDate()).append('\n'); // Appends the expiration date and a newline.
            } // Ends the batch report loop.
        } // Ends the medicine report loop.
        return report.toString(); // Returns the completed report as a string.
    } // Ends the generateReport method.
} // Ends the Inventory class.
