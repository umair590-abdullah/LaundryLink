# Code guide: shared project base

## How the app starts

`ui.LaundryLinkApp` is the JavaFX entry point. Before showing a window, it asks `db.config.DatabaseInitializer` to create the database, apply schema scripts, and insert starter records if the application tables are empty. It then opens the shared login screen. Startup errors are shown in the window.

```text
JavaFX screens (ui) -> controllers and rules (bl) -> DAOs -> MySQL (db)
```

The UI depends on business-layer controllers. Controllers use business models and database repositories. DAOs own SQL/JDBC work; screen classes should not contain SQL.

## Package tour

- `com.laundrylink.ui`: JavaFX application launch class.
- `com.laundrylink.ui.common`: sign-in, common screen contract and dashboards.
- `com.laundrylink.ui.customer`, `.staff`, `.admin`: each role's dashboard and use-case screens.
- `com.laundrylink.bl.model`: Java representations of the domain entities and status enums.
- `com.laundrylink.bl.controller`: entry points for authentication and the twelve use-case families.
- `com.laundrylink.bl.payment`: payment interface, demo payment strategies, and a factory.
- `com.laundrylink.bl.notification`: notification interface and console-only email/SMS examples.
- `com.laundrylink.bl.report`: report exporter interface and CSV, Excel and PDF writers.
- `com.laundrylink.bl.util`: salted password hashing helper.
- `com.laundrylink.db.config`: one connection/configuration singleton and schema initializer.
- `com.laundrylink.db.dao`: JDBC CRUD repositories and query methods.

## Design concepts shown

- **Encapsulation / Information Expert:** `Order` owns its order items and calculates its own total. `InventoryItem` owns stock threshold and stock change rules.
- **Inheritance / polymorphism:** abstract `User` is extended by `Customer`, `Staff`, and `Admin`; role-specific login eligibility is implemented by each subtype.
- **GRASP Controller:** use-case controller classes keep event handlers and business operations out of JavaFX layouts.
- **GoF Singleton:** `DatabaseConnection` provides one loaded configuration and connection factory.
- **GoF Factory:** `PaymentProcessorFactory` selects a payment strategy by `PaymentMethod`.
- **Strategy / polymorphism:** all payment implementations satisfy `PaymentProcessor`; notification implementations satisfy `NotificationService`.
- **DAO / Repository:** `AbstractJdbcDao` centralizes common JDBC CRUD mechanics; concrete DAOs map domain objects to their tables.

These are teaching examples, not a production security or payment system.

## Design document to code mapping

The diagrams use somewhat varying names and the two deliverables' contents are the reverse of the starter prompt's document labels. This map follows the actual document contents; see `ASSUMPTIONS.md`.

| Design concept | Code representation |
| --- | --- |
| User with Customer, Staff, Admin specializations | `bl.model.User`, `Customer`, `Staff`, `Admin`; `customers`, `staff`, `admins` tables |
| Order composed of one or more OrderItems | `Order.addItem()` / `OrderItem`; `orders` and `order_items` tables |
| LaundryService and ServiceAssignment | `LaundryService`, `ServiceAssignment`; matching tables |
| Equipment, supplier, stock and transactions | `Equipment`, `Supplier`, `InventoryItem`, `InventoryTransaction`; matching tables |
| Payment and refunds | `Payment`, `Refund`; `payments` and `refunds` tables |
| Customer and order feedback | `Feedback`; `feedback` table |
| Audit trail and performance reports | `AuditLog`, `PerformanceReport`; matching tables |
| Staff may work on many orders | `OrderStaffDAO`; `order_staff` join table |
| SSD actor flows | Customer, staff and admin use-case screens/controllers; see CODE_GUIDE_FARIS.md and CODE_GUIDE_UC7_UC12.md |

## Database configuration and first run

Edit only `src/main/resources/app.properties` to change database URL, user, password, or demo-disabled payment methods. There are no machine-specific absolute paths in application source. MySQL must be running locally before first launch. Schema changes belong in versioned `src/main/resources/db/schema*.sql` files.

The app seeds demo data on an empty database. Use case screens UC1–UC12 now include working demonstration flows. To restore those examples, `mvn javafx:run -Dapp.args=--reset` clears the configured schema and seeds it again.
