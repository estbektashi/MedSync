# Project card

## Team

Team name: MedSync

| Name | GitHub username |
|------|-----------------|
| Esti | estbektashi |
| Fadiol |ffadiol |

Repository: https://github.com/estbektashi/MedSync

## The idea

What the program does, in two sentences:

MedSync is a Java application that helps a pharmacy track medicine inventory by batch. It records incoming deliveries, checks stock and expiration dates, alerts staff when action is needed, and generates inventory reports.

Who uses it, and what they want to get done:

Pharmacy employees use MedSync to check medicine quantities, record deliveries, find items that need reordering or are nearing expiration, and review stock reports.

## Classes

| Class | What it is responsible for, in one sentence |
|-------|---------------------------------------------|
| `Medicine` | Stores a medicine’s details, stock threshold, demand information, and batches. |
| `Batch` | Tracks one medicine batch’s quantity and expiration date. |
| `Delivery` | Records the date, medicine, batch, and quantity of an incoming delivery. |
| `Inventory` | Owns the medicine list, registers deliveries, finds items, and prepares reports. |
| `StockPolicy` (abstract) | Defines how MedSync decides whether a medicine’s stock is low. |
| `FixedThresholdPolicy` | Flags a medicine when its quantity reaches its set minimum. |
| `DemandBasedPolicy` | Flags a medicine when its stock will not cover expected demand until the next delivery. |

## Relationships

- Hierarchy: abstract `StockPolicy` with subclasses `FixedThresholdPolicy` and `DemandBasedPolicy`. Each implements `isLowStock` using a different calculation.
- Owns a list: `Inventory` holds a list of `Medicine` objects and is the only class that adds or removes medicines from it.
- Enum: `AlertType` with `LOW_STOCK`, `EXPIRING_SOON`, and `EXPIRED`, each carrying a display label and severity.

## Menu

1. Add a medicine.
2. Search for a medicine and view its batches.
3. Record an incoming delivery.
4. Show low-stock and expiration alerts.
5. Generate an inventory report.

## Sprint 2

The next version will save inventory between runs and provide a graphical interface instead of the console menu.

## Who builds what first

| Member | The part they build first |
|--------|---------------------------|
| Esti | `Medicine`, `Batch`, `StockPolicy`, and `FixedThresholdPolicy` |
| Fadiol | `Delivery`, `Inventory`, `DemandBasedPolicy`, and `AlertType` |

