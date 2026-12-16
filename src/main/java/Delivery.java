import java.time.LocalDate;
import java.util.Objects;

/** An incoming delivery of one medicine batch. */
public final class Delivery {
    private final LocalDate date;
    private final Medicine medicine;
    private final String batchNumber;
    private final LocalDate expirationDate;
    private final int quantity;

    public Delivery(LocalDate date, Medicine medicine, String batchNumber,
                    LocalDate expirationDate, int quantity) {
        this.date = Objects.requireNonNull(date, "date");
        this.medicine = Objects.requireNonNull(medicine, "medicine");
        this.batchNumber = Objects.requireNonNull(batchNumber, "batchNumber").trim();
        this.expirationDate = Objects.requireNonNull(expirationDate, "expirationDate");
        if (this.batchNumber.isEmpty() || quantity <= 0) {
            throw new IllegalArgumentException("Batch number and positive quantity are required");
        }
        if (expirationDate.isBefore(date)) {
            throw new IllegalArgumentException("Delivery cannot be dated after expiration");
        }
        this.quantity = quantity;
    }

    public LocalDate getDate() { return date; }
    public Medicine getMedicine() { return medicine; }
    public String getBatchNumber() { return batchNumber; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public int getQuantity() { return quantity; }
}
