import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

/** Graphical inventory view. All changes are held in the supplied inventory. */
@SuppressWarnings("serial") // Swing views are not intended for Java serialization.
public final class InventoryWindow extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int WARNING_DAYS = 30;
    private static final Color NAVY = new Color(30, 55, 82);
    private final Inventory inventory;
    private final InventoryTableModel model = new InventoryTableModel();
    private final JTable table = new JTable(model);
    private final TableRowSorter<InventoryTableModel> sorter = new TableRowSorter<>(model);
    private final JLabel status = new JLabel();

    public InventoryWindow(Inventory inventory) {
        super("MedSync — Inventory");
        this.inventory = java.util.Objects.requireNonNull(inventory, "inventory");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 420));
        setLayout(new BorderLayout(12, 12));

        JPanel heading = new JPanel(new BorderLayout(8, 4));
        heading.setBackground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JLabel title = new JLabel("MedSync Inventory");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(Color.WHITE);
        heading.add(title, BorderLayout.NORTH);
        JLabel subtitle = new JLabel("Medicine batches and expiration dates");
        subtitle.setForeground(new Color(207, 221, 235));
        heading.add(subtitle, BorderLayout.SOUTH);
        add(heading, BorderLayout.NORTH);

        table.setRowSorter(sorter);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 16, 12, 16));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        addButton(actions, "Add medicine", this::addMedicine);
        addButton(actions, "Record delivery", this::recordDelivery);
        addButton(actions, "Alerts", this::showAlerts);
        addButton(actions, "Report", this::showReport);
        addButton(actions, "Load sample data", this::loadSampleData);
        bottom.add(actions, BorderLayout.NORTH);

        JPanel search = new JPanel(new BorderLayout(8, 4));
        search.add(new JLabel("Search table"), BorderLayout.WEST);
        JTextField query = new JTextField();
        search.add(query, BorderLayout.CENTER);
        query.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String text = query.getText().trim();
                sorter.setRowFilter(text.isEmpty() ? null
                        : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
                updateStatus();
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });
        JPanel footer = new JPanel(new BorderLayout(12, 6));
        footer.add(search, BorderLayout.CENTER);
        status.setHorizontalAlignment(SwingConstants.RIGHT);
        footer.add(status, BorderLayout.EAST);
        bottom.add(footer, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
        refresh();
        setSize(900, 520);
        setLocationRelativeTo(null);
    }

    private void addButton(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(e -> {
            try {
                action.run();
                refresh();
            } catch (IllegalArgumentException | DateTimeException | ArithmeticException e2) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + e2.getMessage(),
                        "MedSync", JOptionPane.WARNING_MESSAGE);
            }
        });
        panel.add(button);
    }

    private void refresh() {
        model.refresh(inventory, LocalDate.now(), WARNING_DAYS);
        updateStatus();
    }

    private void updateStatus() {
        status.setText(table.getRowCount() + " / " + model.getRowCount() + " rows");
    }

    private boolean form(String title, String[] labels, java.awt.Component[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        return JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private void addMedicine() {
        JTextField name = new JTextField(18);
        JTextField minimum = new JTextField("5");
        JTextField demand = new JTextField("1");
        JTextField days = new JTextField("7");
        if (!form("Add medicine", new String[]{"Name", "Minimum stock", "Units per day", "Days to delivery"},
                new java.awt.Component[]{name, minimum, demand, days})) return;
        inventory.addMedicine(new Medicine(name.getText(), Integer.parseInt(minimum.getText().trim()),
                Double.parseDouble(demand.getText().trim()), Integer.parseInt(days.getText().trim())));
    }

    private void recordDelivery() {
        if (inventory.getMedicines().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add a medicine first.");
            return;
        }
        String[] names = inventory.getMedicines().stream().map(Medicine::getName).toArray(String[]::new);
        JComboBox<String> medicine = new JComboBox<>(names);
        JTextField batch = new JTextField(18);
        JTextField quantity = new JTextField("1");
        JTextField expiry = new JTextField(LocalDate.now().plusMonths(6).toString());
        JTextField date = new JTextField(LocalDate.now().toString());
        if (!form("Record delivery", new String[]{"Medicine", "Batch", "Quantity", "Expiry (YYYY-MM-DD)", "Arrival (YYYY-MM-DD)"},
                new java.awt.Component[]{medicine, batch, quantity, expiry, date})) return;
        Medicine selected = inventory.findMedicine((String) medicine.getSelectedItem()).orElseThrow();
        inventory.registerDelivery(new Delivery(LocalDate.parse(date.getText().trim()), selected,
                batch.getText(), LocalDate.parse(expiry.getText().trim()), Integer.parseInt(quantity.getText().trim())));
    }

    private void showAlerts() {
        String[] choices = {"Fixed minimum", "Demand based"};
        int choice = JOptionPane.showOptionDialog(this, "Select a stock policy", "Alerts",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
        if (choice < 0) return;
        StockPolicy policy = choice == 0 ? new FixedThresholdPolicy() : new DemandBasedPolicy();
        StringBuilder message = new StringBuilder();
        for (Inventory.Alert alert : inventory.getAlerts(policy, LocalDate.now(), WARNING_DAYS)) {
            message.append(alert.type().getLabel()).append(" — ").append(alert.medicineName());
            if (alert.batchNumber() != null) message.append(" / ").append(alert.batchNumber());
            message.append('\n');
        }
        JOptionPane.showMessageDialog(this, message.length() == 0 ? "No alerts." : message.toString(), "Alerts",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showReport() {
        JTextArea report = new JTextArea(inventory.generateReport(), 14, 52);
        report.setEditable(false);
        report.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(report), "Inventory report",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadSampleData() {
        if (!inventory.getMedicines().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sample data can be loaded into an empty inventory.");
            return;
        }
        LocalDate today = LocalDate.now();
        Medicine first = new Medicine("Paracetamol", 10, 3, 7);
        Medicine second = new Medicine("Vitamin C", 5, 1, 7);
        inventory.addMedicine(first);
        inventory.addMedicine(second);
        inventory.registerDelivery(new Delivery(today, first, "P-101", today.plusMonths(8), 40));
        inventory.registerDelivery(new Delivery(today, first, "P-102", today.plusDays(12), 8));
        inventory.registerDelivery(new Delivery(today, second, "V-201", today.plusMonths(4), 6));
    }
}
