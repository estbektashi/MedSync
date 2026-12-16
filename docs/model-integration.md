# Medicine and stock policies

The four classes in `src/main/java` implement the medicine model and fixed threshold policy. They use Java 17 or later and the default package, matching the proposed inventory integration contract on the `fadiol/inventory-deliveries` branch.

`Medicine` holds its name, minimum stock, daily demand, days until the next delivery and batches. Batch numbers are unique within a medicine. `Batch` accepts nonnegative initial quantities and positive additions. A batch remains usable on its expiration date.

`FixedThresholdPolicy` flags usable stock at or below the minimum. Its optional `Clock` constructor supports repeatable tests. `StockPolicy` is the base class for both fixed and demand-based policies.

Run the model smoke test from the repository root with Java 17 or later.

```sh
mkdir -p build/test-classes
javac -d build/test-classes src/main/java/*.java src/test/java/*.java
java -cp build/test-classes MedicineSmokeTest
```

After combining with `fadiol/inventory-deliveries`, also run `java -cp build/test-classes InventorySmokeTest`.
