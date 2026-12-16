import java.time.LocalDate;
import java.util.Objects;

/** A quantity of one medicine with a shared batch number and expiration date. */
public final class Batch {
    private final String batchNumber;
    private int quantity;
    private final LocalDate expirationDate;

    public Batch(String batchNumber, int quantity, LocalDate expirationDate) {
        this.batchNumber = Objects.requireNonNull(batchNumber, "batchNumber").trim();
        this.expirationDate = Objects.requireNonNull(expirationDate, "expirationDate");
        if (this.batchNumber.isEmpty() || quantity < 0) {
            throw new IllegalArgumentException("Batch number and nonnegative quantity are required");
        }
        this.quantity = quantity;
    }

    public String getBatchNumber() { return batchNumber; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpirationDate() { return expirationDate; }

    public void addQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        quantity = Math.addExact(quantity, amount);
    }

    /** The medicine remains usable on its expiration date. */
    public boolean isExpired(LocalDate date) {
        return expirationDate.isBefore(Objects.requireNonNull(date, "date"));
    }
}
