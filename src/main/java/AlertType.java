/** Inventory alerts, with higher severity values indicating greater urgency. */
public enum AlertType { // Defines an enum with a fixed set of alert types.
    LOW_STOCK("Low stock", 2), // Defines the low-stock alert with severity 2.
    EXPIRING_SOON("Expiring soon", 1), // Defines the expiring-soon alert with severity 1.
    EXPIRED("Expired", 3); // Defines the expired alert with severity 3; the semicolon ends the constants.

    private final String label; // Stores the display label for each alert type.
    private final int severity; // Stores the severity number; larger values mean greater urgency.

    AlertType(String label, int severity) { // The enum constructor receives a label and severity for each constant.
        this.label = label; // Stores the label.
        this.severity = severity; // Stores the severity.
    } // Ends the enum constructor.

    public String getLabel() { return label; } // Returns the display label.
    public int getSeverity() { return severity; } // Returns the severity number.
} // Ends the AlertType enum.
