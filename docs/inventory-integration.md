# Inventory and deliveries

`Inventory` owns the medicine list and delivery history. Register a medicine before recording its deliveries. The delivery must reference the same medicine object held by the inventory.

`Delivery` creates a unique ID by default. When restoring or retrying a delivery, use the constructor that accepts its original ID. The inventory rejects repeated IDs and future arrival dates. A matching batch number must have the same expiration date. A new batch is created when the number is not present.

Expiration dates are usable through the stated day. `getAlerts` passes its supplied date to the stock policy. The demand policy considers when each batch expires and uses the earliest expiration first. Reports show both total and currently usable quantities.

See the README for compilation and test commands.
