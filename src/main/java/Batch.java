import java.time.LocalDate; // Imports the date type for the expiration date.
import java.util.Objects; // Imports helpers for checking null values.

/** A quantity of one medicine with a shared batch number and expiration date. */
public final class Batch { // Defines the Batch class; final prevents subclassing.
    private final String batchNumber; // Stores the batch number once.
    private int quantity; // Stores the quantity, which can increase when stock arrives.
    private final LocalDate expirationDate; // Stores the expiration date once.

    public Batch(String batchNumber, int quantity, LocalDate expirationDate) { // Constructor receives the batch number, quantity and expiration date.
        this.batchNumber = Objects.requireNonNull(batchNumber, "batchNumber").trim(); // Rejects a null batch number, trims spaces and stores it.
        this.expirationDate = Objects.requireNonNull(expirationDate, "expirationDate"); // Rejects a null expiration date and stores it.
        if (this.batchNumber.isEmpty() || quantity < 0) { // Checks whether the number is empty or the quantity is negative.
            throw new IllegalArgumentException("Batch number and nonnegative quantity are required"); // Throws an error if the batch information is invalid.
        } // Ends the validation block.
        this.quantity = quantity; // Stores the validated quantity.
    } // Ends the constructor.

    public String getBatchNumber() { return batchNumber; } // Returns the batch number.
    public int getQuantity() { return quantity; } // Returns the current quantity.
    public LocalDate getExpirationDate() { return expirationDate; } // Returns the expiration date.

    public void addQuantity(int amount) { // Defines a method that adds an amount to the quantity.
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive"); // Rejects zero or negative amounts.
        quantity = Math.addExact(quantity, amount); // Adds the amount and throws an error if the integer overflows.
    } // Ends the addQuantity method.

    /** The medicine remains usable on its expiration date. */
    public boolean isExpired(LocalDate date) { // Defines a method that checks expiration on a given date.
        return expirationDate.isBefore(Objects.requireNonNull(date, "date")); // Rejects a null date and returns true if expiration is earlier.
    } // Ends the expiration check method.
} // Ends the Batch class.
