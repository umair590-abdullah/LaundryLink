# Laundry Link UI redesign notes

## Files changed

- `src/main/resources/styles/app.css` — shared colors, spacing, cards, buttons, input focus states, table styling, status badges and message styling.
- `src/main/java/com/laundrylink/ui/common/LoginScreen.java` — clearer sign-in labels and form card.
- `src/main/java/com/laundrylink/ui/common/AbstractDashboardProvider.java` — shared header identity, welcome card and role dashboard shell.
- `src/main/java/com/laundrylink/ui/common/StatusBadgeCell.java` — reusable display-only status badge cell.
- `src/main/java/com/laundrylink/ui/customer/PlaceOrderScreen.java`, `CancelOrderScreen.java`, `MakePaymentScreen.java`, `RegisterCustomerScreen.java` — clearer action buttons, totals and form presentation.
- `src/main/java/com/laundrylink/ui/staff/ReceiveItemsScreen.java`, `AssignServicesScreen.java`, `DailyOrdersScreen.java` — staff lists changed to tables, readable dates, status and overdue highlighting.
- `src/main/java/com/laundrylink/ui/admin/InventoryScreen.java`, `ReportScreen.java`, `CustomerRecordsScreen.java` — inventory, report preview, customer search and history changed to tables and grouped cards/forms.
- `docs/UI_PROGRESS.md` — one entry for each requested redesign step.

## Visual changes

The app now uses a navy and teal palette with soft grey backgrounds, white cards, Segoe UI, rounded controls and clear focus states. The shared dashboard header shows the signed-in name and role. Lists are easier to scan in tables; report previews have column headings and a row count. Inventory stock warnings and order statuses use colored badges. The daily orders view marks overdue orders in red. Customer forms and bills have stronger visual grouping.

## Behavior and restricted files

No files in `bl` or `db` were changed. No schema files, `app.properties`, or `pom.xml` were changed. Screen class names and constructors remain in place. Existing calls from screens to controllers retain the same methods, arguments and argument order. The UI contains no SQL or new business rules; date and status presentation is display-only. No exception was needed.

## Verification

`mvn -DskipTests package` completed successfully. `mvn javafx:run` launched the JavaFX startup window. It displayed “Start MySQL in XAMPP and try again” because MySQL was unavailable in the environment, so login, role separation and database-backed screen interaction could not be verified here. Start MySQL in XAMPP, then run `mvn javafx:run` to open the app.

The sign-in brand panel also has a custom gold and teal LL logo mark, a short all-caps caption, and a larger white headline for easier reading.
