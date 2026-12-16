import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** An incoming delivery of one medicine batch. */
public final class Delivery {
    private final UUID id; // Identifies a delivery so it cannot be recorded twice.
    private final LocalDate date; // Date the delivery arrived.
    private final Medicine medicine; // Medicine being delivered.
    private final String batchNumber; // Batch identifier within the medicine.
    private final LocalDate expirationDate; // Last usable date for the batch.
    private final int quantity; // Number of units received.

    public Delivery(LocalDate date, Medicine medicine, String batchNumber,
                    LocalDate expirationDate, int quantity) {
        this(UUID.randomUUID(), date, medicine, batchNumber, expirationDate, quantity); // Creates a new ID.
    }

    public Delivery(UUID id, LocalDate date, Medicine medicine, String batchNumber,
                    LocalDate expirationDate, int quantity) {
        this.id = Objects.requireNonNull(id, "id"); // Keep the ID for duplicate detection.
        this.date = Objects.requireNonNull(date, "date"); // Reject a missing date.
        this.medicine = Objects.requireNonNull(medicine, "medicine"); // Reject a missing medicine.
        this.batchNumber = Objects.requireNonNull(batchNumber, "batchNumber").trim(); // Trim spaces.
        this.expirationDate = Objects.requireNonNull(expirationDate, "expirationDate"); // Require expiry.
        if (this.batchNumber.isEmpty() || quantity <= 0) {
            throw new IllegalArgumentException("Batch number and positive quantity are required");
        }
        if (expirationDate.isBefore(date)) {
            throw new IllegalArgumentException("Delivery cannot be dated after expiration");
        }
        this.quantity = quantity; // Store the validated quantity.
    }

    public UUID getId() { return id; } // Return the delivery ID.
    public LocalDate getDate() { return date; } // Return the arrival date.
    public Medicine getMedicine() { return medicine; } // Return the medicine.
    public String getBatchNumber() { return batchNumber; } // Return the batch number.
    public LocalDate getExpirationDate() { return expirationDate; } // Return the expiration date.
    public int getQuantity() { return quantity; } // Return the delivered quantity.
}
