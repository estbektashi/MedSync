/** Inventory alerts, with higher severity values indicating greater urgency. */
public enum AlertType {
    LOW_STOCK("Low stock", 2),
    EXPIRING_SOON("Expiring soon", 1),
    EXPIRED("Expired", 3);

    private final String label;
    private final int severity;

    AlertType(String label, int severity) {
        this.label = label;
        this.severity = severity;
    }

    public String getLabel() { return label; }
    public int getSeverity() { return severity; }
}
