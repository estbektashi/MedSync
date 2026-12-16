import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.table.AbstractTableModel;

/** Read-only rows for the inventory table, including medicines without batches. */
@SuppressWarnings("serial") // Swing views are not intended for Java serialization.
public final class InventoryTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"Medicine", "Batch", "Quantity", "Expiration", "Batch status"};

    private record Row(String medicine, String batch, int quantity, LocalDate expiration, String status) {}
    private final List<Row> rows = new ArrayList<>();

    public void refresh(Inventory inventory, LocalDate today, int warningDays) {
        Objects.requireNonNull(inventory, "inventory");
        Objects.requireNonNull(today, "today");
        if (warningDays < 0) throw new IllegalArgumentException("Warning days must be nonnegative");

        List<Row> updated = new ArrayList<>();
        for (Medicine medicine : inventory.getMedicines()) {
            if (medicine.getBatches().isEmpty()) {
                updated.add(new Row(medicine.getName(), "—", 0, null, "No batches"));
            }
            for (Batch batch : medicine.getBatches()) {
                LocalDate expiry = batch.getExpirationDate();
                long days = ChronoUnit.DAYS.between(today, expiry);
                String status = batch.getQuantity() == 0 ? "Empty"
                        : days < 0 ? "Expired"
                        : days <= warningDays ? "Expiring soon" : "Available";
                updated.add(new Row(medicine.getName(), batch.getBatchNumber(),
                        batch.getQuantity(), expiry, status));
            }
        }
        rows.clear();
        rows.addAll(updated);
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int column) { return COLUMNS[column]; }

    @Override
    public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 2 -> Integer.class;
            case 3 -> LocalDate.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {
        Row value = rows.get(row);
        return switch (column) {
            case 0 -> value.medicine();
            case 1 -> value.batch();
            case 2 -> value.quantity();
            case 3 -> value.expiration();
            case 4 -> value.status();
            default -> throw new IndexOutOfBoundsException("Column: " + column);
        };
    }
}
