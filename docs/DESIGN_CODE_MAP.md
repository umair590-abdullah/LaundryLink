# Design to code map

This guide uses the actual document contents: `del3.pdf` contains the domain model and system sequence diagrams; `del4.pdf` contains detailed sequence/class diagrams and GRASP notes. `del2.docx` supplies the written use cases. Diagram labels and implementation choices are reconciled in `ASSUMPTIONS.md`.

## Domain class diagram: classes to files and tables

| Diagram class | Java file | MySQL table |
| --- | --- | --- |
| Customer | `src/main/java/com/laundrylink/bl/model/Customer.java` | `customers` |
| Staff | `src/main/java/com/laundrylink/bl/model/Staff.java` | `staff` |
| Admin | `src/main/java/com/laundrylink/bl/model/Admin.java` | `admins` |
| Order | `src/main/java/com/laundrylink/bl/model/Order.java` | `orders` |
| OrderItem | `src/main/java/com/laundrylink/bl/model/OrderItem.java` | `order_items` |
| LaundryService | `src/main/java/com/laundrylink/bl/model/LaundryService.java` | `laundry_services` |
| ServiceAssignment | `src/main/java/com/laundrylink/bl/model/ServiceAssignment.java` | `service_assignments` |
| Equipment | `src/main/java/com/laundrylink/bl/model/Equipment.java` | `equipment` |
| Payment | `src/main/java/com/laundrylink/bl/model/Payment.java` | `payments` |
| Refund | `src/main/java/com/laundrylink/bl/model/Refund.java` | `refunds` |
| Feedback | `src/main/java/com/laundrylink/bl/model/Feedback.java` | `feedback` |
| InventoryItem | `src/main/java/com/laundrylink/bl/model/InventoryItem.java` | `inventory_items` |
| InventoryTransaction | `src/main/java/com/laundrylink/bl/model/InventoryTransaction.java` | `inventory_transactions` |
| Supplier | `src/main/java/com/laundrylink/bl/model/Supplier.java` | `suppliers` |
| AuditLog | `src/main/java/com/laundrylink/bl/model/AuditLog.java` | `audit_logs` |
| PerformanceReport | `src/main/java/com/laundrylink/bl/model/PerformanceReport.java` | `performance_reports` |

`User` is an abstract parent of Customer, Staff and Admin; it has no single `users` table. Java-only support types include `Role`, `PaymentMethod`, `PaymentStatus`, `OrderStatus`, `RefundStatus`, `AssignmentStatus`, `Reaction`, and `IdentifiedEntity`. The project also adds controllers, screens, DAOs, notification/payment/report interfaces and exception types that are not domain entities in the class diagram.

## Associations and multiplicities

The multiplicities below follow the diagram's end labels. Foreign keys and the `order_staff` join table implement the durable links. The code column names the main class/DAO path. “Optional” means the database permits a missing related row/value even where the diagram depicts a required relationship.

| Association | Multiplicity | Code and database evidence |
| --- | --- | --- |
| Customer places Order | Customer `1` — Order `0..*` | `CustomerOrderDAO` reads/writes `orders.customer_id`; each order has one customer. |
| Order contains OrderItem | Order `1` — OrderItem `1..*` | `Order.addItem()` / `attachLoadedItem()` and `CustomerOrderDAO`; `order_items.order_id`. UI/controller prevents an empty new order; SQL does not enforce minimum one row. |
| Staff performs ServiceAssignment | Staff `1` — ServiceAssignment `0..*` | `StaffUseCaseDAO.assign`; `service_assignments.staff_id`. |
| LaundryService selected for ServiceAssignment | LaundryService `1` — ServiceAssignment `0..*` | `StaffUseCaseDAO.assign`; `service_assignments.service_id`. |
| Equipment allocated to ServiceAssignment | Equipment `0..1` — ServiceAssignment `0..*` | Equipment is optional for queued work; `service_assignments.equipment_id` nullable. `Equipment` checks availability and DAO rechecks transactionally. |
| Order has Payment | Order `1` — Payment `0..1` | `CustomerPaymentDAO`; unique `payments.order_id`, with payment row created when selected/deferred. |
| Payment may result in Refund | Payment `1` — Refund `0..*` | `CustomerCancellationDAO`; `refunds.payment_id`. The FK is required for each refund. |
| Customer submits Feedback | Customer `1` — Feedback `0..*` | `CustomerFeedbackDAO`; `feedback.customer_id`. |
| Order has Feedback | Order `1` — Feedback `0..1` | `CustomerFeedbackDAO`; unique `feedback.order_id` permits at most one feedback. |
| Admin manages InventoryItem | Admin `1` — InventoryItem `0..*` | `InventoryController`/`AdminUseCaseDAO`; no direct admin FK on `inventory_items`. Actor is recorded in audit trail. |
| InventoryItem has InventoryTransaction | InventoryItem `1` — InventoryTransaction `0..*` | `InventoryItem` / `AdminUseCaseDAO`; `inventory_transactions.inventory_item_id`. |
| Supplier supplies through InventoryTransaction | Supplier `1` — InventoryTransaction `0..*` | `AdminUseCaseDAO`; `inventory_transactions.supplier_id` is nullable for older/other records. |
| Admin authorizes InventoryTransaction | Admin `1` — InventoryTransaction `0..*` | `AdminUseCaseDAO`; `authorized_by_admin_id` nullable in schema though app writes it for admin operations. |
| Admin generates PerformanceReport | Admin `1` — PerformanceReport `0..*` | `ReportController` and `AdminUseCaseDAO.saveReport`; `performance_reports.admin_id`. |
| Admin authorizes AuditLog | Admin `1` — AuditLog `0..*` | `AuditService` / DAO writes `audit_logs.admin_id` when applicable. |
| Staff performs AuditLog | Staff `1` — AuditLog `0..*` | Actor columns in `audit_logs`; staff operations record staff identity. |
| Customer associated with AuditLog | Customer `0..1` — AuditLog `0..*` | `audit_logs.customer_id` optional; admin customer edits can point to the affected customer. |
| Staff processes Order | Staff `0..*` — Order `0..*` | `OrderStaffDAO` + `order_staff(order_id,staff_id)`. `StaffUseCaseDAO.receive` and `.assign` now insert the relationship in their transaction. A separate `orders.locked_by_staff_id` is only the temporary edit lock. |

Other important database links shown by the detailed diagram are OrderItem to ServiceAssignment (`order_item_id`), Payment to Order, LaundryService and Equipment to ServiceAssignment, and the author/actor references described above. Their multiplicities are represented by the required or nullable foreign keys and unique constraints listed here.

## Use case map: screen, controller, DAO

The main UI/controller/DAO path for every use case is below. DAO names are under `src/main/java/com/laundrylink/db/dao/`; screens under `src/main/java/com/laundrylink/ui/`; controllers under `src/main/java/com/laundrylink/bl/controller/`.

| UC | Screen | Controller | Data access / supporting service |
| --- | --- | --- | --- |
| UC1 Register | `customer/RegisterCustomerScreen` | `RegistrationController` | `CustomerRegistrationDAO`, `CustomerDAO`, fake `EmailNotification` |
| UC2 Place order | `customer/PlaceOrderScreen` | `OrderController` | `CustomerOrderDAO`, `LaundryServiceDAO`, `OrderDAO` |
| UC3 Track | `customer/TrackOrderScreen` | `TrackingController` | `CustomerOrderDAO` |
| UC4 Cancel | `customer/CancelOrderScreen` | `CancellationController` | `CustomerCancellationDAO` (cancellation and refund transaction) |
| UC5 Feedback | `customer/SubmitFeedbackScreen` | `FeedbackController` | `CustomerFeedbackDAO`, `CustomerOrderDAO` |
| UC6 Payment | `customer/MakePaymentScreen` | `PaymentController` | `CustomerPaymentDAO`, `CustomerOrderDAO`, `PaymentProcessorFactory` and strategies |
| UC7 Receive items | `staff/ReceiveItemsScreen` | `ReceiveItemsController` | `StaffUseCaseDAO`, `OrderDAO`, `OrderItemDAO`, notification interface |
| UC8 Assign services / handover | `staff/AssignServicesScreen` | `AssignServicesController` | `StaffUseCaseDAO`, `EquipmentDAO`, `OrderDAO`, `CustomerDAO`, notification interface |
| UC9 Daily orders | `staff/DailyOrdersScreen` | `DailyOrdersController` | `StaffUseCaseDAO` |
| UC10 Inventory | `admin/InventoryScreen` | `InventoryController` | `AdminUseCaseDAO`, `AuditService` |
| UC11 Reports | `admin/ReportScreen` | `ReportController` | `AdminUseCaseDAO`; PDF/CSV/Excel `ReportExporter` implementations |
| UC12 Customer records | `admin/CustomerRecordsScreen` | `CustomerRecordsController` | `AdminUseCaseDAO`, `AuditService` |

`LoginScreen` and `AuthController` cover shared sign-in; `DashboardFactory` and role-specific dashboards choose the correct menu. Role checks are in controllers and DAOs recheck ownership/authorization at writes.

## SSD and sequence messages to methods

The detailed message tables in `docs/CODE_GUIDE_FARIS.md` and `docs/CODE_GUIDE_UC7_UC12.md` map the SSD and sequence messages by name. This section records the method families so both the simple SSD actions and detailed sequence branches can be located.

| UC | Diagram messages and corresponding implementation methods |
| --- | --- |
| UC1 | `clickRegister`, `showRegistrationForm`, `submitRegistration`, `validateRegistration`, success/error display methods, `openVerificationLink` -> `RegistrationController`; `CustomerRegistrationDAO.checkEmailExists/saveCustomer`; `EmailNotification` simulates sending notice. |
| UC2 | `placeOrder`, `displayAvailableServices`, `selectItems`, unavailable/invalid-item notices, `reviewOrder`, `displayOrderSummary`, empty-cart request, `confirmOrder`, `discardDraft`, `displayOrderConfirmation`, payment handoff -> `OrderController` (`getAvailableServices`, `selectItems`, `reviewOrder`, `confirmOrder`, `createOrder`, `discardDraft`, display methods); `CustomerOrderDAO.createOrder`. |
| UC3 | `trackOrder`, `displayTrackingForm`, `submitOrderID`, `validateOrderId`, invalid/not-found notices, `displayOrderDetails` -> `TrackingController`; customer-scoped `CustomerOrderDAO.findOrderForCustomer`. |
| UC4 | `selectOrder`, detail display, `cancelOrder`, cancellation eligibility and confirmation/decline/failure messages, `updateOrderStatus`, `createRefundRequest`, final status -> `CancellationController`; atomic SQL/refund creation in `CustomerCancellationDAO.cancelOrder`. The sequence's separate `RefundController` is not a class in this implementation. |
| UC5 | `submitFeedback`, `displayFeedbackForm`, `enterFeedback`, `validateFeedback`, required-reaction/length/failure/success messages -> `FeedbackController`; `CustomerFeedbackDAO.submitForCompletedOrder`. |
| UC6 | `makePayment`, `checkPaymentStatus`, already-paid, bill display, `selectPaymentMethod`, unavailable method, cash instructions, payment form, `enterPaymentDetails`, confirm/process, unavailable/failed/successful gateway branches, `recordPayment`, status and confirmation -> `PaymentController`; `PaymentProcessorFactory.getProcessor`, strategy validation/processing, `CustomerPaymentDAO` commits payment and order status together. |
| UC7 | `openReceiveLaundry`, pending list/search, select/lock, show item counts, verify/update counts/revised bill, reject/release, approve/confirm reception, failure/success, release lock and notify -> `ReceiveItemsController.listPending/lock/items/reviewCounts/release/confirmReception`; `StaffUseCaseDAO` transactional writes. |
| UC8 | choose received order and item/service/staff/equipment, check unavailable service and OnHold, allocate or queue resource, confirm Processing, mark Ready/notify, verify handover, deny early collection, record pending cash, complete/release -> `AssignServicesController.received/items/services/equipment/staffList/assign/confirmAssignment/markProcessed/customerCannotCollect/handover`; `StaffUseCaseDAO` transactions. |
| UC9 | request daily list, fetch active orders, empty list, sort/overdue, filter/search, show detail, refresh -> `DailyOrdersController.list`; `DailyOrdersScreen` uses a 60-second JavaFX `Timeline`; `StaffUseCaseDAO` query. |
| UC10 | open inventory, show stock/threshold warning, choose action, add/restock, validate/save, transaction and audit, deactivate/confirm -> `InventoryController.list/add/restock/deactivate`; `AdminUseCaseDAO` transaction and `AuditService`. |
| UC11 | open reports, select criteria/date range, preview/no rows, metrics, choose PDF/CSV/Excel export, timeout/limit, save file and success -> `ReportController.preview/export`; exporter interface implementations; `AdminUseCaseDAO.saveReport`. Diagram says browser download, implementation writes local `reports/` files. |
| UC12 | open customer management, search/not-found, profile/history, deactivate and confirm/cancel, lock/read-only, edit/validate/duplicate/database error, save/audit/release/success -> `CustomerRecordsController.search/history/lock/save/deactivate`; `AdminUseCaseDAO` and `AuditService`. |

“Display”, “confirm”, “failure” and “success” diagram messages map to controller response methods plus JavaFX labels/alerts in the named screen. Persistence messages map to DAO methods. The detailed named action pairs and their exact controller method signatures are listed in the two beginner guides above.

## GRASP and GoF patterns

| Pattern | Where it appears |
| --- | --- |
| GRASP Controller | Each `*Controller` receives use-case actions from its screen and coordinates model/DAO work. |
| Information Expert | `Order` owns item collection and total; `OrderItem` computes subtotal; `InventoryItem.isBelowThreshold`; `Equipment` checks resource availability (DAO repeats the check under lock). |
| Creator | `Order.addItem` creates/adds an `OrderItem`; `InventoryItem.addTransaction` represents stock history creation. Some DB persistence is performed in `AdminUseCaseDAO` transaction. |
| Low Coupling | Screens know controllers, controllers call DAOs and service interfaces; UI has no JDBC. |
| High Cohesion | Separate Payment, Refund, Feedback, AuditLog and ServiceAssignment concepts keep distinct responsibilities. |
| Protected Variations | `PaymentProcessor`, `NotificationService`, and `ReportExporter` interfaces hide provider/format changes. |
| GoF Singleton | `DatabaseConnection.getInstance()` and `AppSession` provide one shared instance. |
| GoF Factory | `PaymentProcessorFactory` uses an `EnumMap`; `ReportController` similarly selects report exporters from a format map. |
| GoF Strategy | Cash, card, Easypaisa and bank transfer implement `PaymentProcessor`; PDF, CSV and Excel implement `ReportExporter`. Notifications also use `NotificationService` implementations. |

## OOP principles

- **Encapsulation:** model state is held in private fields with methods that validate or change it; `Order` owns its item list and total calculation.
- **Abstraction:** abstract `User` and interfaces `PaymentProcessor`, `NotificationService`, `ReportExporter`, and `IdentifiedEntity` express contracts.
- **Inheritance:** `Customer`, `Staff`, and `Admin` extend `User`.
- **Polymorphism:** login eligibility and role behavior are overridden by user subtypes; payment, notifications and report exporters are called through their interfaces. Payment field validation is now also implemented by each payment strategy.

## Differences between diagrams and code

1. Deliverable 1 specifies SQL Server and an internal owner/staff scope; this project follows the later explicit JavaFX + XAMPP/MySQL setup and implements customer UC1–UC6 too. See `ASSUMPTIONS.md`.
2. Registration sequence expects an email verification link. `EmailNotification` is a local simulation; token is held in memory and expires at app restart.
3. Payment sequence shows Stripe/bank/wallet external systems. They are fake local strategies and never make external transactions.
4. UC4 detailed sequence shows a separate `RefundController`; cancellation and refund are one atomic operation in `CustomerCancellationDAO` and coordinated by `CancellationController`.
5. UC11 sequence shows download in a browser. JavaFX saves files under the relative `reports/` directory and stores report metadata.
6. Domain diagram requires at least one OrderItem and shows required suppliers/admin authorization in places; SQL foreign keys cannot enforce the minimum child count, and some transaction FK columns are nullable. Controllers/DAOs validate normal flows.
7. Admin-to-InventoryItem is not a direct database relation; the actor is captured in inventory audit/transaction records instead. The `inventory_items` table has no admin id.
8. The class diagram's Staff–Order many-to-many relation was initially not populated by use-case writes. Task 2 added transactional `order_staff` writes on reception and assignment.
9. Diagram labels vary between SSD and detailed sequence names; implemented response methods and storage methods are cross-referenced in the beginner guides and this map.
10. The diagrams omit supporting classes such as `Role`, status enums, session, exceptions, DAOs, screens, database configuration, factories and exporters. They are implementation support, not missing domain classes.
11. The diagram names `PaymentGateway`; code uses the more focused `PaymentProcessor` strategy interface.
12. Email/SMS notifications print locally; report files are local, and there is no browser download or remote service.

## Type checks

Business logic no longer uses `instanceof` to choose a payment implementation or to rethrow mixed exception types. Exception handlers use separate typed catches, and payment validation/reference extraction are polymorphic on `PaymentProcessor`. `DatabaseInitializer` branches on the resource URL protocol (`jar` or `file`) when finding schema scripts. There are no `instanceof` occurrences in production Java sources and no long business `if/else` chains selecting payment types.

