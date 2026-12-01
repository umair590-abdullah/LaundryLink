# Sequence diagram demo cheatsheet

Open these files in order while discussing the code. The report `docs/SD_CODE_MAP.md` contains the full message and fragment ledger. No system service below performs real external email, payment or download activity.

## UC1 — Register customer

**Files:** `ui/customer/RegisterCustomerScreen.java` → `bl/controller/RegistrationController.java` → `db/dao/CustomerRegistrationDAO.java` / `CustomerDAO.java` → `bl/notification/EmailNotification.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `clickRegister()` / `showRegistrationForm()` | RegisterCustomerScreen.build / RegistrationController.clickRegister, showRegistrationForm | Opens the registration fields and prompt. |
| `submitRegistration(...)` / `registerCustomer(details)` | RegisterCustomerScreen submit handler / RegistrationController.submitRegistration | Passes values to controller validation and account creation. |
| `validateRegistration(details)` | RegistrationController.validate | Checks required fields and formats. |
| `checkEmailExists(email)` / `saveCustomer(details)` | CustomerRegistrationDAO.checkEmailExists / saveCustomer | Checks duplicate details and persists the account. |
| `sendVerificationEmail(email)` | EmailNotification.sendVerificationEmail | Prints the demo notice locally. |

## UC2 — Place order

**Files:** `ui/customer/PlaceOrderScreen.java` → `bl/controller/OrderController.java` → `db/dao/CustomerOrderDAO.java`; payment handoff: `ui/customer/MakePaymentScreen.java` → `bl/controller/PaymentController.java` → `db/dao/CustomerPaymentDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `placeOrder()` / `getAvailableServices()` | PlaceOrderScreen.build / OrderController.placeOrder, availableServices | Starts a draft and loads available services. |
| `selectItems(...)` / `validateItemInformation()` | OrderController.selectItems | Checks and adds a draft item. |
| `reviewOrder()` / `calculateBill()` | OrderController.reviewOrder / Order.calculateTotal | Reviews lines and total. |
| `confirmOrder()` / `createOrder(orderID)` | OrderController.confirmOrder / CustomerOrderDAO.createOrder | Saves order and items in one transaction. |
| `discardDraft()` | OrderController.discardDraft | Drops the unsaved draft. |
| `makePayment(orderID)` | OrderController.makePayment / MakePaymentScreen.buildForOrder | Opens UC6 for the created order. |

## UC3 — Track order

**Files:** `ui/customer/TrackOrderScreen.java` → `bl/controller/TrackingController.java` → `db/dao/CustomerOrderDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `trackOrder()` / `displayTrackingForm()` | TrackingController.trackOrder / displayTrackingForm | Shows the order-ID prompt. |
| `submitOrderID(orderID)` / `validateOrderId(orderID)` | TrackOrderScreen search handler / TrackingController.submitOrderID, validateOrderId | Checks format and loads an owned order. |
| `findOrder(orderID)` / ownership check | CustomerOrderDAO.findOrderForCustomer | Restricts lookup to the signed-in customer. |
| `displayOrderDetails(...)` | TrackingController.detailsFor / TrackOrderScreen | Shows status, payment status, lines and bill. |

## UC4 — Cancel order

**Files:** `ui/customer/CancelOrderScreen.java` → `bl/controller/CancellationController.java` → `db/dao/CustomerCancellationDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `selectOrder(orderID)` / `displayOrderDetails(...)` | CancellationController.selectOrder / displayOrderDetails | Loads an owned order and its visible summary. |
| `cancelOrder(orderID)` / `validateCancellation(orderID)` | CancellationController.cancelOrder / Order.canBeCancelled | Checks if the order may be cancelled. |
| `declineCancellation()` | CancellationController.declineCancellation | Reports that the order stayed unchanged. |
| `confirmCancellation(orderID)` | CancellationController.confirmCancellation | Coordinates the confirmed cancellation. |
| `updateOrderStatus(...)` / `createRefundRequest(...)` | CustomerCancellationDAO.cancelOrder | Atomically updates order and any refund. |

## UC5 — Submit feedback

**Files:** `ui/customer/SubmitFeedbackScreen.java` → `bl/controller/FeedbackController.java` → `db/dao/CustomerFeedbackDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `submitFeedback()` / `displayFeedbackForm()` | FeedbackController.submitFeedback / displayFeedbackForm | Shows feedback prompt. |
| `enterFeedback(...)` / `validateFeedback(...)` | FeedbackController.enterFeedback / validateFeedback | Checks reaction and comment length. |
| `displayRatingRequiredMessage()` / `displayLengthWarning(...)` | FeedbackController display methods | Returns the matching validation message. |
| `submitFeedback(orderID, reaction, comments)` | FeedbackController.submitFeedback / CustomerFeedbackDAO.submitForCompletedOrder | Persists eligible feedback. |

## UC6 — Make payment

**Files:** `ui/customer/MakePaymentScreen.java` → `bl/controller/PaymentController.java` → `bl/payment/PaymentProcessorFactory.java` and strategy → `db/dao/CustomerPaymentDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `makePayment(orderID)` / `checkPaymentStatus(orderID)` | PaymentController.makePayment / checkPaymentStatus | Loads an owned order and prevents a second payment. |
| `selectPaymentMethod(method)` / `enterPaymentDetails(...)` | PaymentController.selectPaymentMethod / enterPaymentDetails | Checks method and details. |
| `confirmPayment()` / `processPayment(...)` | PaymentController.confirmPayment / processor.processPayment | Runs the local demo processor. |
| `paymentFailed()` / `gatewayUnavailable()` | PaymentController result methods | Returns the simulated failure result. |
| `recordPayment(...)` / `updatePaymentStatus(Paid)` | PaymentController.recordPayment / CustomerPaymentDAO.recordSuccessfulPayment | Saves payment and paid status together. |

## UC7 — Receive laundry

**Files:** `ui/staff/ReceiveItemsScreen.java` → `bl/controller/ReceiveItemsController.java` → `db/dao/StaffUseCaseDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `getPendingOrders()` / `searchPendingOrders(keyword)` | ReceiveItemsController.listPending | Loads or filters pending orders. |
| `openOrder(...)` / `checkAndLockOrder(...)` | ReceiveItemsController.lock / StaffUseCaseDAO.lock | Reserves the order for staff. |
| `verifyItems(...)` / `recalculateBill(...)` | ReceiveItemsController.reviewCounts | Reviews count and revised bill. |
| `rejectRevisedBill()` / `releaseOrderLock()` | ReceiveItemsController.release | Drops unapproved counts and releases the lock. |
| `confirmReception(orderID)` / `updateOrderStatus(Received)` | ReceiveItemsController.confirmReception / StaffUseCaseDAO.receive | Receives items and records the status. |
| `notifyCustomer(...)` | ReceiveItemsController.notifyCustomer | Sends the local demo notice. |

## UC8 — Assign services

**Files:** `ui/staff/AssignServicesScreen.java` → `bl/controller/AssignServicesController.java` → `db/dao/StaffUseCaseDAO.java` and `bl/model/Equipment.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `selectReceivedOrder(...)` / `displayOrderItemsAndPreferences(...)` | AssignServicesController.received / items | Loads eligible order and lines. |
| `assignCleaningServices(...)` / `checkServiceAvailability(...)` | AssignServicesController.assign / StaffUseCaseDAO.assign | Records service assignment and hold state. |
| `allocateResources(...)` / `checkDoubleBooking(...)` | AssignServicesController.assign / Equipment.isAvailableFor | Checks resource time slot and stores assignment. |
| `addToWaitingQueue(...)` | StaffUseCaseDAO.assign | Queues work when no machine is selected. |
| `confirmAssignment(...)` / `markOrderProcessed(...)` | AssignServicesController.confirmAssignment / markProcessed | Moves order through Processing and Ready. |
| `verifyCustomerAndHandover(...)` / `recordCashReceipt(...)` | AssignServicesController.handover / StaffUseCaseDAO.completeHandover | Completes handover and records cash when due. |

## UC9 — View daily orders

**Files:** `ui/staff/DailyOrdersScreen.java` → `bl/controller/DailyOrdersController.java` → `db/dao/StaffUseCaseDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `getDailyOrders(date)` / `fetchActiveOrders(date)` | DailyOrdersScreen.load / DailyOrdersController.list | Gets current, due and overdue rows. |
| `sortByTargetCompletionTime(...)` / `markOverdueOrders(...)` | DAO daily query / DailyOrdersScreen.isOverdue | Orders and flags the displayed rows. |
| `filterOrders(criteria)` / `searchOrders(...)` | DailyOrdersController.list | Applies the status/search controls. |
| `getOrderDetails(orderID)` | DailyOrdersScreen selection listener / DailyOrdersController.details | Loads selected order details. |
| `refreshOrders(date)` | DailyOrdersScreen Timeline / load | Refreshes every 60 seconds. |

## UC10 — Inventory

**Files:** `ui/admin/InventoryScreen.java` → `bl/controller/InventoryController.java` → `db/dao/AdminUseCaseDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `getInventoryItems(ownerID)` / `fetchInventoryItems()` | InventoryController.list / AdminUseCaseDAO.inventory | Loads stock rows for the signed-in admin. |
| `checkStockLevels(items)` / `criticalStockAlert(...)` | InventoryController.belowThreshold / InventoryItem.isBelowThreshold | Determines the display-only reorder warning. |
| `saveInventoryDetails(...)` / `updateInventory(...)` | InventoryController.restock / add | Saves restock or new item. |
| `recordInventoryTransaction(...)` / `writeAuditLog(...)` | AdminUseCaseDAO restock/add transaction | Saves inventory transaction and audit record. |
| `deactivateItem(...)` / `markItemInactive(...)` | InventoryController.deactivate / AdminUseCaseDAO | Marks selected item inactive after confirmation. |

## UC11 — Reports

**Files:** `ui/admin/ReportScreen.java` → `bl/controller/ReportController.java` → `db/dao/AdminUseCaseDAO.java` → `bl/report/ReportExporter` and implementations.

| SD message | Class.method | What it does |
|---|---|---|
| `selectReportCriteria(...)` / `generateReportPreview(...)` | ReportScreen Preview handler / ReportController.preview | Retrieves report rows for filters and dates. |
| `noRecordsFound()` / `disableExportButton()` | ReportScreen preview result branch | Displays empty result and disables export. |
| `displayPerformanceMetrics(metrics)` | ReportScreen preview table | Shows data rows and row count. |
| `exportReport(format, reportData)` | ReportController.export | Selects a local exporter and saves output. |
| `generatePDF/CSV/ExcelReport(...)` | ReportExporter.exportReport | Writes chosen report format. |
| `downloadReady(file)` / success | ReportController.export / ReportScreen handler | Returns and displays saved local path. |

## UC12 — Customer records

**Files:** `ui/admin/CustomerRecordsScreen.java` → `bl/controller/CustomerRecordsController.java` → `db/dao/AdminUseCaseDAO.java`.

| SD message | Class.method | What it does |
|---|---|---|
| `searchCustomer(keyword)` / `wildcardSearchCustomers(keyword)` | CustomerRecordsController.search / AdminUseCaseDAO.customers | Searches by name, email or phone. |
| `displayCustomerProfile(...)` / `fetchProfileAndOrderHistory(...)` | CustomerRecordsController.history / AdminUseCaseDAO.history | Loads the selected profile and history. |
| `lockRecord(customerID, ownerID)` | CustomerRecordsController.lock / AdminUseCaseDAO.lockCustomer | Acquires an edit lock. |
| `updateCustomerDetails(...)` / `saveChanges()` | CustomerRecordsController.save / AdminUseCaseDAO.saveCustomer | Validates and saves profile changes. |
| `checkDuplicateEmailOrPhone(...)` / `writeAuditLog()` / `releaseLock(...)` | AdminUseCaseDAO save transaction | Protects uniqueness, records audit and releases lock. |
| `deactivateCustomer(customerID)` / `setAccountStatus(Inactive)` | CustomerRecordsController.deactivate / AdminUseCaseDAO.deactivateCustomer | Deactivates account after confirmation. |

## If the teacher asks “show me this message in the code”

Start at the screen listed above, find the handler that calls the controller method in the middle column, then follow that controller method to its DAO/service call. For a display/return message, point to the screen branch that renders the returned result. For an intentional difference, show the listed implementation path and explain why there is no separate lifeline/class.
