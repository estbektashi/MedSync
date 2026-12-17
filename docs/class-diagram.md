# MedSync class diagram

This diagram describes the Java classes in `src/main/java`. A minus sign marks a private member, a plus sign a public member, and a hash a protected member. The Swing parent classes are shown for context. Lists and optional values use Java style type names.

```mermaid
classDiagram
    direction TB

    class Medicine {
        -String name
        -int minimumStock
        -double dailyDemand
        -int daysUntilNextDelivery
        -List~Batch~ batches
        +Medicine(String name, int minimumStock, double dailyDemand, int daysUntilNextDelivery)
        +getName() String
        +getMinimumStock() int
        +getDailyDemand() double
        +getDaysUntilNextDelivery() int
        +getBatches() List~Batch~
        +addBatch(Batch batch) void
        +getTotalQuantity() long
        +getUsableQuantity(LocalDate date) long
    }
    class Batch {
        -String batchNumber
        -int quantity
        -LocalDate expirationDate
        +Batch(String batchNumber, int quantity, LocalDate expirationDate)
        +getBatchNumber() String
        +getQuantity() int
        +getExpirationDate() LocalDate
        +addQuantity(int amount) void
        +isExpired(LocalDate date) boolean
    }
    class Delivery {
        -UUID id
        -LocalDate date
        -Medicine medicine
        -String batchNumber
        -LocalDate expirationDate
        -int quantity
        +Delivery(LocalDate date, Medicine medicine, String batchNumber, LocalDate expirationDate, int quantity)
        +Delivery(UUID id, LocalDate date, Medicine medicine, String batchNumber, LocalDate expirationDate, int quantity)
        +getId() UUID
        +getDate() LocalDate
        +getMedicine() Medicine
        +getBatchNumber() String
        +getExpirationDate() LocalDate
        +getQuantity() int
    }
    class Inventory {
        -List~Medicine~ medicines
        -List~Delivery~ deliveries
        -Set~UUID~ deliveryIds
        -Clock clock
        +Inventory()
        +Inventory(Clock clock)
        +getMedicines() List~Medicine~
        +getDeliveries() List~Delivery~
        +addMedicine(Medicine medicine) void
        +findMedicine(String name) Optional~Medicine~
        +removeMedicine(String name) boolean
        +registerDelivery(Delivery delivery) void
        -recordDelivery(Delivery delivery) void
        +getAlerts(StockPolicy policy, LocalDate today, int warningDays) List~Alert~
        +generateReport() String
    }
    class InventoryAlert {
        <<record>>
        +String medicineName
        +String batchNumber
        +AlertType type
    }
    class StockPolicy {
        <<abstract>>
        -Clock clock
        #StockPolicy()
        #StockPolicy(Clock clock)
        +isLowStock(Medicine medicine) boolean
        +isLowStock(Medicine medicine, LocalDate date)* boolean
    }
    class FixedThresholdPolicy {
        +FixedThresholdPolicy()
        +FixedThresholdPolicy(Clock clock)
        +isLowStock(Medicine medicine, LocalDate date) boolean
    }
    class DemandBasedPolicy {
        +DemandBasedPolicy()
        +DemandBasedPolicy(Clock clock)
        +isLowStock(Medicine medicine, LocalDate date) boolean
    }
    class AlertType {
        <<enumeration>>
        LOW_STOCK
        EXPIRING_SOON
        EXPIRED
        -String label
        -int severity
        +getLabel() String
        +getSeverity() int
    }
    class Main {
        -Inventory inventory
        -Scanner input
        -Main(Scanner input)
        +main(String[] args) void
        -read(String prompt) String
        -findMedicine() Medicine
        -addMedicine() void
        -search() void
        -receive() void
        -alerts() void
        -run() void
    }
    class InventoryWindow {
        -int WARNING_DAYS
        -Color NAVY
        -Inventory inventory
        -InventoryTableModel model
        -JTable table
        -TableRowSorter sorter
        -JLabel status
        +InventoryWindow(Inventory inventory)
        -addButton(JPanel panel, String label, Runnable action) void
        -refresh() void
        -updateStatus() void
        -form(String title, String[] labels, Component[] fields) boolean
        -addMedicine() void
        -recordDelivery() void
        -showAlerts() void
        -showReport() void
        -loadSampleData() void
    }
    class InventoryTableModel {
        -String[] COLUMNS
        -List~Row~ rows
        +refresh(Inventory inventory, LocalDate today, int warningDays) void
        +getRowCount() int
        +getColumnCount() int
        +getColumnName(int column) String
        +getColumnClass(int column) Class
        +getValueAt(int row, int column) Object
    }
    class InventoryTableRow {
        <<record>>
        -String medicine
        -String batch
        -int quantity
        -LocalDate expiration
        -String status
    }
    class JFrame {
        <<external>>
    }
    class AbstractTableModel {
        <<external>>
    }

    StockPolicy <|-- FixedThresholdPolicy
    StockPolicy <|-- DemandBasedPolicy
    JFrame <|-- InventoryWindow
    AbstractTableModel <|-- InventoryTableModel
    Inventory "1" o-- "0..*" Medicine : stores
    Inventory "1" o-- "0..*" Delivery : records
    Medicine "1" o-- "0..*" Batch : holds
    Delivery --> "1" Medicine : references
    Inventory ..> StockPolicy : checks stock with
    Inventory ..> InventoryAlert : creates
    InventoryAlert --> AlertType : has type
    FixedThresholdPolicy ..> Medicine : checks
    DemandBasedPolicy ..> Medicine : reads demand
    DemandBasedPolicy ..> Batch : checks expiry
    Main --> Inventory : uses
    Main ..> InventoryWindow : starts
    InventoryWindow --> Inventory : operates on
    InventoryWindow --> InventoryTableModel : displays
    InventoryTableModel ..> Inventory : reads
    InventoryTableModel "1" *-- "0..*" InventoryTableRow : contains
```

## How to read the arrows

- A hollow triangle points to the parent class. Both stock policies extend StockPolicy.
- A hollow diamond marks a class holding references to other objects. For example, Medicine holds its batches.
- A filled diamond marks the rows owned by the table model.
- A solid arrow points to a referenced class. A dotted arrow shows a class used during an operation.
- `0..*` means zero or more objects. `1` means one object.

InventoryAlert represents the nested Inventory.Alert record. InventoryTableRow represents the private InventoryTableModel.Row record.

The graphical window uses Swing. Its search listener and button actions are created inside the window class. The inventory is held in memory during a run.

## Test classes

The tests exercise the application classes. Each test has its own main method.

```mermaid
classDiagram
    class MedicineSmokeTest
    class InventorySmokeTest
    class InventoryTableModelTest
    class RegressionTest
    class Medicine
    class Batch
    class FixedThresholdPolicy
    class Inventory
    class Delivery
    class DemandBasedPolicy
    class AlertType
    class InventoryTableModel
    MedicineSmokeTest ..> Medicine
    MedicineSmokeTest ..> Batch
    MedicineSmokeTest ..> FixedThresholdPolicy
    InventorySmokeTest ..> Inventory
    InventorySmokeTest ..> Delivery
    InventorySmokeTest ..> DemandBasedPolicy
    InventorySmokeTest ..> AlertType
    InventoryTableModelTest ..> InventoryTableModel
    InventoryTableModelTest ..> Inventory
    RegressionTest ..> Inventory
    RegressionTest ..> Delivery
    RegressionTest ..> FixedThresholdPolicy
    RegressionTest ..> DemandBasedPolicy
```
