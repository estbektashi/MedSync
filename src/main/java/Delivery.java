import java.time.LocalDate; // Imports the date type used for delivery and expiration dates.
import java.util.Objects; // Imports helpers for checking null values.

/** An incoming delivery of one medicine batch. */
public final class Delivery { // Defines the Delivery class; final prevents subclassing.
    private final LocalDate date; // Stores the date the delivery arrived.
    private final Medicine medicine; // Stores the medicine being delivered.
    private final String batchNumber; // Stores the batch number as text.
    private final LocalDate expirationDate; // Stores the batch expiration date.
    private final int quantity; // Stores the number of units delivered.

    public Delivery(LocalDate date, Medicine medicine, String batchNumber, // Starts the constructor with the delivery date, medicine and batch number.
                    LocalDate expirationDate, int quantity) { // Finishes the constructor parameters with expiration and quantity.
        this.date = Objects.requireNonNull(date, "date"); // Rejects a null date and stores the date.
        this.medicine = Objects.requireNonNull(medicine, "medicine"); // Rejects a null medicine and stores the medicine.
        this.batchNumber = Objects.requireNonNull(batchNumber, "batchNumber").trim(); // Rejects a null batch number, trims spaces and stores it.
        this.expirationDate = Objects.requireNonNull(expirationDate, "expirationDate"); // Rejects a null expiration date and stores it.
        if (this.batchNumber.isEmpty() || quantity <= 0) { // Checks whether the batch number is empty or the quantity is zero or negative.
            throw new IllegalArgumentException("Batch number and positive quantity are required"); // Throws an error if the batch number or quantity is invalid.
        } // Ends the first validation block.
        if (expirationDate.isBefore(date)) { // Checks whether the batch expires before the delivery date.
            throw new IllegalArgumentException("Delivery cannot be dated after expiration"); // Rejects a delivery dated after its expiration.
        } // Ends the expiration validation block.
        this.quantity = quantity; // Stores the validated quantity.
    } // Ends the constructor.

    public LocalDate getDate() { return date; } // Returns the delivery date.
    public Medicine getMedicine() { return medicine; } // Returns the medicine.
    public String getBatchNumber() { return batchNumber; } // Returns the batch number.
    public LocalDate getExpirationDate() { return expirationDate; } // Returns the expiration date.
    public int getQuantity() { return quantity; } // Returns the delivered quantity.
} // Ends the Delivery class.
