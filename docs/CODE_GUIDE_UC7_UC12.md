# Beginner code guide: UC7–UC12

Every screen sends input to a controller. The controller checks the signed-in role and rules. The DAO contains SQL and performs database work. The database keeps the final records.

```text
JavaFX screen -> controller -> DAO -> MySQL
```

## UC7 — Receive items

1. `ReceiveItemsScreen` lists Pending orders and searches by customer.
2. `ReceiveItemsController.listPending()` loads them; `lock()` reserves the selected order for this staff account.
3. The screen displays item/service/quantity rows. `reviewCounts()` accepts counted quantities and the DAO updates item subtotals and the order total in one transaction.
4. Reject releases the lock without saving a count; Confirm reception sets status Received, releases the lock, then calls the fake email notification.

Classes/patterns: screen, GRASP Controller, `StaffUseCaseDAO`, `Order` as the bill Information Expert, `NotificationService` polymorphism. `locked_at` in `schema_part2.sql` makes locks older than 15 minutes reusable.

| Diagram message | Implementing method |
| --- | --- |
| list/search Pending orders | `ReceiveItemsController.listPending(search)` |
| select / lock order | `ReceiveItemsController.lock(id)` |
| show order items and counts | `ReceiveItemsController.items(id)` |
| approve revised bill | `ReceiveItemsController.reviewCounts(id, quantities, true)` |
| reject revised bill / release lock | The screen discards uncommitted field values and calls `ReceiveItemsController.release(id)` |
| confirm reception / update status | `ReceiveItemsController.confirmReception(id)` -> `StaffUseCaseDAO.receive(...)` |

## UC8 — Assign services

1. Staff chooses a Received order and its item.
2. `AssignServicesController` loads available choices and validates the time range.
3. The DAO prevents equipment time overlap and saves the selected service, staff and machine. A service that is unavailable is saved On hold. If no equipment is selected, it enters the queue.
4. Confirm moves the order to Processing; Mark processed moves it to Ready and sends a demo status notice. Handover marks it Completed, and records PendingCash as Paid with a new cash transaction ID. If the customer cannot collect, the status stays Ready.

Classes/patterns: `ServiceAssignment`, Controller, DAO transaction, fake `NotificationService`, and cash payment recorded without storing card information.

| Diagram message | Implementing method |
| --- | --- |
| choose Received order / view items | `AssignServicesController.received()` / `items(id)` |
| list service/equipment/staff options | `services()` / `equipment()` / `staffList()` |
| assign item or batch | `assign(order,item,service,staff,equipment,priority,start,end)` |
| confirm assignment / Processing | `confirmAssignment(order)` |
| mark processed / Ready | `markProcessed(order)` |
| customer cannot collect | `customerCannotCollect(order)` |
| verify handover / complete | `handover(order)` -> `StaffUseCaseDAO.completeHandover(...)` |

## UC9 — Daily orders

`DailyOrdersScreen` loads orders placed today, due today or overdue. Staff can filter status and search order/customer; a JavaFX `Timeline` refreshes the screen every minute. The controller only permits Staff and the DAO query is read-only. Late orders are labelled overdue.

| Diagram message | Implementing method |
| --- | --- |
| request daily list | `DailyOrdersController.list(status, search)` |
| filter/search | same controller method with filter values |
| refresh | `DailyOrdersScreen` 60-second `Timeline` invokes `load` |

## UC10 — Inventory

1. Admin sees active inventory and a reorder warning when stock is below its threshold.
2. Restock or Add validates quantities/cost, then the DAO saves stock, a stock transaction, and an audit log in one DB transaction.
3. Deactivate asks for confirmation and sets `is_active=false`; it never deletes the history.

Classes/patterns: `InventoryItem.isBelowThreshold()` (Information Expert), its stock transaction Creator behavior, `InventoryController`, `AuditService` (Pure Fabrication), and DAO transaction.

| Diagram message | Implementing method |
| --- | --- |
| view stock | `InventoryController.list()` |
| restock item | `InventoryController.restock(...)` |
| add supply item | `InventoryController.add(...)` |
| deactivate item | `InventoryController.deactivate(id)` |

## UC11 — Reports

1. Admin selects report type and dates; preview calls `ReportController.preview()`.
2. The DAO returns report rows. The controller rejects a range over 12 months or more than 5,000 rows.
3. Export selects an implementation from an `EnumMap<ReportFormat, ReportExporter>`, writes to the relative `reports` directory and saves a `performance_reports` row.

Classes/patterns: `PerformanceReport` data holder, Controller, `ReportExporter` interface (Protected Variations/Polymorphism), `EnumMap` factory selection, and three exporters (OpenPDF/CSV/Apache POI).

| Diagram message | Implementing method |
| --- | --- |
| select report type/date range | `ReportController.preview(type, from, to, status)` |
| display metrics/preview | same method returns rows to `ReportScreen` |
| export PDF/CSV/Excel | `ReportController.export(..., ReportFormat)` |
| store report record | `AdminUseCaseDAO.saveReport(...)` |

## UC12 — Customer records

1. Admin searches partial name, email or phone. If no match, the screen suggests registration through UC1.
2. Selecting a row shows its profile and order history. Admin must acquire the edit lock before saving. The DAO checks its owner again in the save transaction.
3. The controller/DAO checks name, email and phone and rejects duplicates. Saving updates the customer and writes an audit log in one transaction, releasing the lock.
4. Deactivate requires confirmation and changes status to Inactive; order history remains.

Classes/patterns: `CustomerRecordsController`, DAO for SQL, `AuditService` is Pure Fabrication: it records audit entries on the same database transaction connection. Role checks restrict these screens to Admin.

| Diagram message | Implementing method |
| --- | --- |
| search customers | `CustomerRecordsController.search(query)` |
| view profile and order history | `history(customerId)` |
| lock record for edit | `lock(customerId)` |
| save edited profile | `save(id, name, email, phone)` |
| deactivate account | `deactivate(id)` |
