import java.awt.GraphicsEnvironment;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;
import javax.swing.SwingUtilities;

/** Starts the inventory table, or the console with --console. */
public final class Main {
    private final Inventory inventory = new Inventory();
    private final Scanner input;

    private Main(Scanner input) {
        this.input = input;
    }

    public static void main(String[] args) {
        if (!Arrays.asList(args).contains("--console") && !GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> new InventoryWindow(new Inventory()).setVisible(true));
            return;
        }
        try (Scanner input = new Scanner(System.in)) {
            new Main(input).run();
        }
    }

    private String read(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) throw new NoSuchElementException("Input closed");
        return input.nextLine().trim();
    }

    private Medicine findMedicine() {
        String name = read("Medicine name: ");
        return inventory.findMedicine(name)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + name));
    }

    private void addMedicine() {
        String name = read("Medicine name: ");
        int minimum = Integer.parseInt(read("Minimum stock: "));
        double demand = Double.parseDouble(read("Expected units per day: "));
        int days = Integer.parseInt(read("Days until next delivery: "));
        inventory.addMedicine(new Medicine(name, minimum, demand, days));
        System.out.println("Medicine added.");
    }

    private void search() {
        Medicine medicine = findMedicine();
        System.out.println(medicine.getName() + " | Total: " + medicine.getTotalQuantity());
        for (Batch batch : medicine.getBatches()) {
            System.out.println("Batch " + batch.getBatchNumber() + " | Quantity: "
                    + batch.getQuantity() + " | Expires: " + batch.getExpirationDate());
        }
    }

    private void receive() {
        Medicine medicine = findMedicine();
        String number = read("Batch number: ");
        LocalDate expiry = LocalDate.parse(read("Expiration date (YYYY-MM-DD): "));
        int quantity = Integer.parseInt(read("Quantity: "));
        String date = read("Delivery date (YYYY-MM-DD, blank for today): ");
        LocalDate received = date.isEmpty() ? LocalDate.now() : LocalDate.parse(date);
        inventory.registerDelivery(new Delivery(received, medicine, number, expiry, quantity));
        System.out.println("Delivery recorded.");
    }

    private void alerts() {
        String choice = read("Stock policy (1 fixed minimum, 2 demand): ");
        StockPolicy policy;
        if (choice.equals("1")) policy = new FixedThresholdPolicy();
        else if (choice.equals("2")) policy = new DemandBasedPolicy();
        else throw new IllegalArgumentException("Choose 1 or 2");
        int warningDays = Integer.parseInt(read("Expiration warning days: "));
        var alerts = inventory.getAlerts(policy, LocalDate.now(), warningDays);
        if (alerts.isEmpty()) System.out.println("No alerts.");
        for (Inventory.Alert alert : alerts) {
            String batch = alert.batchNumber() == null ? "" : " | Batch: " + alert.batchNumber();
            System.out.println(alert.type().getLabel() + " | " + alert.medicineName() + batch);
        }
    }

    private void run() {
        while (true) {
            System.out.println("\nMedSync\n1. Add medicine\n2. Search medicine\n3. Record delivery"
                    + "\n4. Show alerts\n5. Inventory report\n0. Exit");
            try {
                switch (read("Choose: ")) {
                    case "1" -> addMedicine();
                    case "2" -> search();
                    case "3" -> receive();
                    case "4" -> alerts();
                    case "5" -> System.out.print(inventory.generateReport());
                    case "0" -> { return; }
                    default -> System.out.println("Choose a listed option.");
                }
            } catch (NoSuchElementException e) {
                System.out.println("\nInput closed.");
                return;
            } catch (IllegalArgumentException | DateTimeException | ArithmeticException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }
}
