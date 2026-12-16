# MedSync

MedSync is a Java console application for tracking pharmacy medicine batches, deliveries, stock levels and expiration alerts.

## Run locally

Install a Java 17 or later JDK. Open the repository folder in VS Code and use its terminal from the repository root.

```sh
mkdir -p build/classes
javac --release 17 -d build/classes src/main/java/*.java src/test/java/*.java
java -cp build/classes Main
```

The menu lets you add medicines, search batches, record deliveries, view alerts and generate a report. Enter dates as YYYY-MM-DD. Inventory is held in memory for the current run.

## Tests

After compiling, run these checks from the repository root.

```sh
java -cp build/classes MedicineSmokeTest
java -cp build/classes InventorySmokeTest
java -cp build/classes RegressionTest
```

The tests use fixed dates where appropriate. Deliveries must have arrived by today, and a delivery ID can only be recorded once. Stock policies evaluate expiration on the requested date.
