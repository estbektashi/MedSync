# Inventory integration

Fadiol’s classes are in `src/main/java`. They use the default Java package and Java 17 or later. Esti’s model classes are still being developed. The following signatures are the proposed integration contract.

| Class | Methods used |
| --- | --- |
| `Medicine` | `String getName()`, `List<Batch> getBatches()`, `void addBatch(Batch)`, `double getDailyDemand()`, `int getDaysUntilNextDelivery()` |
| `Batch` | `Batch(String batchNumber, int quantity, LocalDate expirationDate)`, `String getBatchNumber()`, `int getQuantity()`, `LocalDate getExpirationDate()`, `void addQuantity(int)` |
| `StockPolicy` | `public abstract boolean isLowStock(Medicine medicine)` |

The standalone smoke test also expects `Medicine(String name, int minimumStock, double dailyDemand, int daysUntilNextDelivery)`. Confirm these signatures with Esti when combining the branches, or adapt the callers to the agreed model API.

`Inventory.registerDelivery` requires the same `Medicine` instance that was added to the inventory. It combines matching batch numbers and checks their expiration dates. A delivery dated after its expiration is rejected. Expiration dates are usable through the stated day. Demand-based stock excludes expired batches and compares usable quantity with daily demand multiplied by days until the next delivery.

`Inventory.getAlerts` accepts a date and warning window. The demand policy uses its own clock, which can be supplied for testing. Use the same date for both when testing. Reports include all recorded stock, including expired batches.

Once the model classes are present, compile and run the smoke test from the repository root with Java 17 or later:

```sh
mkdir -p build/test-classes
javac -d build/test-classes src/main/java/*.java src/test/java/*.java
java -cp build/test-classes InventorySmokeTest
```
