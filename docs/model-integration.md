# Medicine and stock policies

`Medicine` holds its name, minimum stock, daily demand, days until the next delivery and batches. Batch numbers are unique within a medicine. `Batch` accepts nonnegative initial quantities and positive additions. A batch remains usable on its expiration date.

`StockPolicy` defines a date-aware stock check. Its one-argument method uses its clock to determine today. `FixedThresholdPolicy` flags usable stock at or below the minimum. `DemandBasedPolicy` checks whether batches can cover expected demand before they expire. Both policies accept a clock for repeatable tests.

See the README for compilation and test commands.
