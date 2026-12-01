# Sequence diagram to code audit

## Scope and method

Visually reviewed `del4.pdf` pages 1–12 (detailed sequences) and `del3.pdf` pages 4–15 (SSDs) rendered at 170 dpi. All lifelines, message labels and fragment guards in those pages were readable. The report maps every arrow label; paired call/return labels may share a row where they use one code route. SSD events are included under each use case. `MATCHED` = same operation/result; `RENAMED` = same action, different method spelling; `IN-LINE` = behavior is inside a handler/method; `DIFFERENT` = diagram boundary/action differs from this design; `MISSING` = no implementation found.

The earlier guides listed method families but did not count arrows. Therefore the prior numeric counts are not itemized and cannot be honestly reconstructed. The summary reports that limitation instead of inventing baseline counts. No application code was changed: safely matching operations already exist, and remaining differences would require changed actors, effects, responses or transactions.

## Summary

| UC | SD messages | Matched | Renamed | In-line | Different | Missing | Mapped | Before → after |
|---|---|---:|---:|---:|---:|---:|---:|---|
| UC1–UC12 | Individual arrows below; previous guides did not count | not counted before | not counted | not counted | not counted | not counted | 100% of readable labels traced below | family-level guide → detailed route ledger; behavior unchanged |

“Mapped” means each readable label has a code route or an intentional-difference reason. It does not mean class boundaries are identical.

## UC1 — Register Customer

Lifelines: Customer → `RegisterCustomerScreen` → `RegistrationController` → `CustomerRegistrationDAO`/`CustomerDAO`; Email Service → local `EmailNotification`.

| Diagram message(s) (each listed label is a separate arrow) | From → to | Code location | Status |
|---|---|---|---|
| `clickRegister()`; `showRegistrationForm()` | Customer ↔ UI/controller | RegisterCustomerScreen.build(); RegistrationController.clickRegister(), showRegistrationForm() | MATCHED |
| `submitRegistration(name, phone, email, CNIC, password)`; `registerCustomer(details)` | Customer/UI → controller | RegisterCustomerScreen submit handler; RegistrationController.submitRegistration(...) | RENAMED |
| `validateRegistration(details)`; `validationError()` | Controller self-call → UI | RegistrationController.submitRegistration() → private validate(...); RegistrationResult return | RENAMED / IN-LINE |
| `showErrorMessage()` | UI → Customer | RegisterCustomerScreen.showMessage(...) renders RegistrationResult.message; RegistrationController.showErrorMessage() exists but is not called | IN-LINE / DIFFERENT (screen renders specific validation text) |
| `checkEmailExists(email)`; `emailAvailability` | Controller ↔ Database | CustomerDAO.emailOrPhoneIsUsed(...) via RegistrationController.submitRegistration(...) | MATCHED |
| `emailAlreadyExists()` | Controller → UI | duplicate RegistrationResult in RegistrationController.submitRegistration() | RENAMED |
| `saveCustomer(details)`; `customerCreated(customerId)` | Controller ↔ Database | CustomerDAO.register(...); returned customer in RegistrationController.submitRegistration(...) | MATCHED |
| `sendVerificationEmail(email)`; `verificationNotificationSent()` | Controller ↔ Email Service | RegistrationController.submitRegistration() → EmailNotification | DIFFERENT (local simulation) |
| `registrationSuccessful()`; `showSuccessAndVerificationNotice()` | Controller → UI → Customer | RegistrationResult + RegisterCustomerScreen message handler; named helper showSuccessMessageAndVerificationNotice() is not called | IN-LINE |
| SSD `clickRegister()`; show form; submit; show success; show error | Customer ↔ system | RegisterCustomerScreen.build() / RegistrationController methods above | MATCHED |

Fragments: detailed `alt [Invalid details]` → validate error; `[Details valid]` → duplicate lookup; nested `[Email already registered]` → duplicate result; `[Email not registered]` → save + simulated notice. SSD `[Success: details valid and email not registered]` and `[Failure: invalid details or email already exists]` → the same branches.

Intentional difference: email delivery is simulated; verification link/token is an in-memory demo extension absent from the SSD. No safe code change was needed.

## UC2 — Place Order

Lifelines: Customer → `PlaceOrderScreen` → `OrderController` → service DAO/model path (no `ServiceCatalog` class) → `CustomerOrderDAO`; payment path → `PaymentController`/`MakePaymentScreen`.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `placeOrder()` | Customer → UI/controller | PlaceOrderScreen.build(); OrderController.placeOrder() | MATCHED |
| `getAvailableServices()`; `fetchServices()`; `availableServices` | Controller ↔ Service Catalog | OrderController.availableServices() → DAO | DIFFERENT (boundary is DAO/model) |
| `displayAvailableServices(services)`; `showServices()` | Controller → UI → customer | OrderController.displayAvailableServices(...); service combo | MATCHED |
| `addItem(itemType, service, quantity)`; `validateSelection(details)` | Customer/UI → controller | Add handler → OrderController.selectItems(...) | RENAMED |
| `checkServiceAvailability(service)`; `unavailable`; `available` | Controller ↔ catalog | selectItems(...) and create-order DAO recheck | IN-LINE |
| `serviceUnavailable()`; `requestAnotherService()` | Controller → UI/customer | OrderController display methods; Add handler | MATCHED |
| `validateItemInformation()`; `invalidItemWarning()`; `displayWarning()` | Controller → UI/customer | selectItems(...) validation; PlaceOrderScreen Add handler | IN-LINE |
| `confirmItemSelection()`; `calculateBill()`; `orderSummary(items, bill)`; `displayOrderSummary(items, bill)` | Controller self/return → UI/customer | selectItems(...), reviewOrder(...), displayOrderSummary(...) | MATCHED / IN-LINE |
| `reviewOrder()`; `checkCart()` | Customer/UI → controller/self | Review handler → OrderController.reviewOrder(...) | MATCHED |
| `requestAtLeastOneItem()`; `displayEmptyCartMessage()` | Controller → UI/customer | OrderController empty-cart message branch | MATCHED |
| `confirmOrder()`; `createOrder(orderID)` | Customer/UI → controller | OrderController.confirmOrder(...) → CustomerOrderDAO.createOrder(...) | MATCHED |
| `discardDraft()`; `orderCancelled()`; `displayCancellation()` | Controller/UI → customer | OrderController.discardDraft(...); screen clears draft/cart | RENAMED |
| `saveOrderAndOrderItems()`; `orderCreated(orderID)` | Controller ↔ database | CustomerOrderDAO.createOrder(...) transaction | MATCHED |
| `orderPlacementFailure()`; `displayFailureMessage()` | Controller → UI/customer | Confirm handler exception branch | MATCHED |
| `orderConfirmation(orderID, Pending, bill, Unpaid)`; `displayOrderConfirmation()` | Controller → UI/customer | OrderController.displayOrderConfirmation(...); screen confirm handler | MATCHED |
| `makePayment(orderID)`; `processPaymentChoice()` | UI → UC6 | OrderController.makePayment(...); MakePaymentScreen.buildForOrder(...) | MATCHED |
| `paymentPaid()`; `confirmPayment(Paid)`; `paymentPending()`; `confirmPaymentPending(Unpaid)`; `cashOnDelivery()`; `confirmCashOnDelivery(Unpaid)`; `displayFinalOrderStatus(...)` | Payment controller → UI/customer | PaymentController outcomes and MakePaymentScreen handlers | MATCHED |
| SSD `placeOrder`, `displayAvailableServices`, `selectItems`, `reviewOrder`, `confirmOrder`, `makePayment`, payment results | Customer ↔ system | Screen/controller routes above | MATCHED |

Fragments: `[Service unavailable]`/`[Service available]`; `[Invalid item information]`/`[Valid service and items]`; `[Cart is empty]`/`[Cart contains items]`; `[Customer cancels order]`/`[Customer confirms order]`; `[Database error]`/`[Order created successfully]`; and payment branches for online success, pay-later/failure and COD map to the corresponding selection, review, DAO and PaymentOutcome branches.

Intentional difference: Service Catalog is not a separate class; service access is through the DAO/model path. Creating a façade adds no behavior and does not match the existing data flow. UC6 handoff uses local payment strategies.

## UC3 — Track Order

Lifelines: Customer → `TrackOrderScreen` → `TrackingController` → customer-scoped `CustomerOrderDAO`.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `trackOrder()`; `displayTrackingForm()` | Customer ↔ UI/controller | TrackOrderScreen.build(); TrackingController prompt methods | MATCHED |
| `submitOrderID(orderID)`; `validateOrderIDFormat(orderID)` | Customer/UI → controller | Search handler; submitOrderID(...) delegates to validateOrderId(...) | MATCHED / RENAMED |
| `invalidOrderID()`; `displayInvalidOrderIDMessage()` | Controller → UI/customer | validation exception + TrackOrderScreen catch | MATCHED |
| `findOrder(orderID)`; `orderRecord` | Controller ↔ database | CustomerOrderDAO.findOrderForCustomer(...) via validateOrderId(...) | RENAMED |
| `verifyOrderOwnership(customerId)` | Controller self-check | customer ID is included in DAO query predicate | IN-LINE |
| `orderNotFound()`; `displayOrderNotFoundMessage()` | Controller → UI/customer | empty Optional branch in search handler | MATCHED |
| `getOrderDetails(orderID)`; `orderDetails(orderStatus, paymentStatus, items, bill, lastUpdatedTime)` | Controller ↔ database | DAO loads owned order and children; TrackingController.detailsFor(...) | MATCHED |
| `displayOrderDetails(orderDetails)`; `showOrderStatusAndDetails()` | Controller → UI/customer | detailsFor(...); TrackOrderScreen details area | MATCHED |
| SSD `trackOrder`, form, submit ID, invalid ID, not found, order details | Customer ↔ system | TrackOrderScreen / TrackingController above | MATCHED |

Fragments: `[Invalid order ID format]`/`[Valid order ID format]`; `[Order does not exist or does not belong to customer]`/`[Order exists and belongs to customer]` map to validation and one customer-scoped lookup. Intentional difference: ownership is not a second query/message; splitting it risks a privacy race.

## UC4 — Cancel Order

Lifelines: Customer → `CancelOrderScreen` → `CancellationController` → `CustomerCancellationDAO`; Refund Controller has no matching class.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `selectOrder(orderID)`; `getOrderDetails(orderID)`; `fetchOrder(orderID)`; `orderDetails` | Customer/UI ↔ controller/database | selection listener; CancellationController.selectOrder(...) uses owned-order lookup | MATCHED / RENAMED |
| `displayOrderDetails(orderID, orderStatus, paymentStatus)`; `showOrderDetails()` | Controller → UI/customer | CancellationController.displayOrderDetails(...); details label | MATCHED |
| `cancelOrder(orderID)`; `validateCancellation(orderID)` | Customer/UI → controller | selection/action handlers; controller/model eligibility | MATCHED / IN-LINE |
| `cancellationNotAllowed()`; `displayCancellationNotAllowedMessage()` | Controller → UI/customer | disabled action and prompt branch | MATCHED |
| `requestCancellationConfirmation()`; `displayCancellationConfirmationAndRefundInfo()` | Controller → UI/customer | controller prompt + JavaFX confirmation | MATCHED |
| `declineCancellation()`; redisplay order details | Customer/UI → controller/customer | No branch calls declineCancellation(); existing order stays selected | MATCHED |
| `confirmCancellation(orderID)`; `updateOrderStatus(Cancelled)` | Customer/UI → controller/database | Yes handler → confirmCancellation(...) → DAO transaction | MATCHED |
| `updateFailed()`; `cancellationFailed()`; `displayCancellationFailure()` | Database → controller/UI/customer | database exception branch and screen catch | MATCHED |
| `updateSuccessful()`; `saveCancellationDateTime(orderID)` | Database → controller | CustomerCancellationDAO.cancelOrder(...) transaction | IN-LINE |
| `createRefundRequest(orderID, paymentMethod)`; `refundStatus(RefundPending)` | Controller ↔ Refund Controller | refund row/status committed by cancellation DAO | DIFFERENT |
| `cancellationConfirmation(Cancelled, RefundPending/Unpaid)`; display confirmation | Controller → UI/customer | CancellationResult and screen message | MATCHED |
| SSD select, details, cancel, decline/confirm, failure/success | Customer ↔ system | Screen/controller/DAO route above | MATCHED |

Fragments: `[Processing or later]`/`[Pending or Received]`; `[Customer declines]`/`[Customer confirms]`; `[Database error]`/`[Cancellation successful]`; `[Order was already paid]`/`[Order was unpaid]` map to controller guard, dialog, transaction result and refund branches. Intentional difference: no separate RefundController; the DAO keeps cancellation/refund atomic.

## UC5 — Submit Feedback

Lifelines: Customer → `SubmitFeedbackScreen` → `FeedbackController` → `CustomerFeedbackDAO`.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `submitFeedback()`; `displayFeedbackForm()` | Customer ↔ UI/controller | SubmitFeedbackScreen.build(); FeedbackController.displayFeedbackForm() | MATCHED |
| `enterFeedback(orderID, reaction, comments)`; `validateFeedback(orderID, reaction, comments)` | Customer/UI → controller | submit handler → enterFeedback(...) / validateFeedback(...) | MATCHED |
| `ratingRequired()`; `displayRatingRequiredMessage()` | Controller → UI/customer | FeedbackController message method and result handler | MATCHED |
| `validateFeedback(reaction, comments)` self-call | Controller → Controller | FeedbackController.validateFeedback(...) | MATCHED |
| `lengthWarning(maxLength)`; `displayLengthWarning()` | Controller → UI/customer | length check and displayLengthWarning(...) | MATCHED |
| `submitFeedback(orderID, reaction, comments)` | Controller → database | FeedbackController.submitFeedback(...) → CustomerFeedbackDAO.submitForCompletedOrder(...) | MATCHED |
| `submissionFailed()`; `displaySubmissionFailure()`; `showFailureMessage()` | Database → controller/UI/customer | DAO error and SubmitFeedbackScreen catch/message | MATCHED |
| `feedbackSaved(feedbackID)`; `feedbackSubmissionSuccessful()`; `displayFeedbackConfirmation()` | Database → controller/UI/customer | DAO success and screen confirmation | RENAMED |
| SSD open/form/enter; missing reaction; long comments; valid submit; DB error/success | Customer ↔ system | Feedback screen/controller/DAO route above | MATCHED |

Fragments: `[Rating reaction is missing]`, `[Reaction is provided]`, `[Comments exceed allowed length]`, `[Feedback is valid]`, `[Database error]`, `[Feedback saved successfully]` map to existing validation and persistence branches. Intentional difference: the generated feedback ID is not returned to the screen; the user receives the same confirmation without it.

## UC6 — Make Payment

Lifelines: Customer → `MakePaymentScreen` → `PaymentController` → `CustomerPaymentDAO`; Payment Gateway (Stripe) → local `PaymentProcessor` strategies/factory.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `makePayment(orderID)`; `checkPaymentStatus(orderID)`; `getPaymentStatus(orderID)`; `paymentStatus` | Customer/UI ↔ controller/database | MakePaymentScreen order selection; PaymentController.checkPaymentStatus(...); owned-order DAO read | MATCHED |
| `alreadyPaid()`; `displayAlreadyPaidMessage()` | Controller → UI/customer | already-paid branch in payment screen | MATCHED |
| `getOrderBill(orderID)`; `orderDetails(amount)`; `displayOrderAndBill(orderID, amount)` | Controller ↔ database/UI | PaymentController.makePayment(orderID); bill label | MATCHED |
| `selectPaymentMethod(method)`; `validatePaymentMethod(method)` | Customer/UI → controller | method handler → selectPaymentMethod(...) | MATCHED |
| `methodUnavailable()`; `displayUnavailableMethodMessage()` | Controller → UI/customer | unavailable method catch/result branch | MATCHED |
| `recordCashPaymentStatus(PendingCash)`; `statusRecorded()`; cash pending return | Controller/database/UI | cashOnDelivery(...) / payLater(...) and payment DAO | RENAMED |
| `displayCashPaymentInstructions(pickupOrDelivery)` | Controller → customer | PaymentController.displayCashPaymentInstructions() | MATCHED |
| `showPaymentForm(method)`; `displayPaymentForm(method)` | Controller → UI/customer | selected method handler shows required fields | MATCHED |
| `enterPaymentDetails(paymentDetails)`; `validatePaymentDetails(paymentDetails)`; `invalidPaymentDetails()`; `displayInvalidDetailsMessage()` | Customer/UI ↔ controller | submit handler → enterPaymentDetails(...); invalid branch | MATCHED |
| `confirmPayment()`; `processPayment(amount, paymentDetails)` | Customer/UI → controller/gateway | PaymentController.confirmPayment(...) → factory strategy processPayment(...) | MATCHED |
| `gatewayUnavailable()`; `displayPaymentUnavailableMessage()`; `paymentFailed()`; `displayPaymentFailureMessage()` | Gateway → controller/UI/customer | strategy result and PaymentController display methods | MATCHED |
| `paymentSuccessful(transactionID)`; `recordPayment(...)`; `paymentRecorded()`; `updatePaymentStatus(Paid)`; `statusUpdated()` | Gateway/controller ↔ database | PaymentProcessor result; CustomerPaymentDAO.recordSuccessfulPayment(...) atomic write | MATCHED |
| `displayPaymentConfirmation(transactionID, amount, Paid)` | Controller → UI/customer | PaymentOutcome result and screen message | MATCHED |
| SSD already paid; unavailable method; cash; online form; invalid details; gateway unavailable; failed/successful | Customer ↔ system | branches above | MATCHED |

Fragments: `[Order already paid]`, `[Payment not completed]`, `[Payment method unavailable]`, `[Cash selected]`, `[Online payment selected]`, `[Invalid payment details]`, `[Valid payment details]`, `[Payment gateway unavailable]`, `[Payment failed]`, `[Payment successful]` map to status, method, input and processor-result branches. Intentional difference: all providers are local simulations; no Stripe/bank/wallet network request is made.

## UC7 — Receive Laundry Items

Lifelines: Staff → `ReceiveItemsScreen` → `ReceiveItemsController` → `StaffUseCaseDAO`; Notification Service → local email simulation.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `openReceiveLaundry()`; `getPendingOrders()`; `fetchPendingOrders(sortBy: placementTime)`; `pendingOrders`; `displayPendingOrders(oldestFirst)` | Staff/UI ↔ controller/DAO | ReceiveItemsScreen.build()/refresh; ReceiveItemsController.listPending(search); DAO pending query | MATCHED |
| `searchOrder(customerName or email)`; `filterPendingOrders(keyword)`; `searchPendingOrders(keyword)`; matching/filtered/display filtered orders | Staff/UI ↔ controller/DAO | search button handler → listPending(search) | MATCHED |
| `selectOrder(orderID)`; `openOrder(orderID, staffID)`; `checkAndLockOrder(...)`; `orderLocked` | Staff/UI ↔ controller/database | Lock button → ReceiveItemsController.lock(id) → DAO lock | MATCHED |
| `orderInUse()`; `displayOrderLockedMessage()` | Controller → UI/staff | lock result in ReceiveItemsScreen | MATCHED |
| `lockAcquired, orderDetails`; `orderItemsAndServices`; `displayOrderDetails()`; `displayOrderItems(orderID, items, quantities, services)` | Controller/DAO → UI/staff | ReceiveItemsController.items(id); details text area | MATCHED |
| `verifyPhysicalItems(orderID)`; `enterCountedItems(itemCounts)`; `verifyItems(orderID, itemCounts)` | Staff/UI → controller | quantity field and Approve handler | RENAMED |
| `mismatchFound(differences)`; `displayMismatch()`; `updateItemQuantities(...)`; `recalculateBill(orderID)`; `revisedBill(amount)`; `displayRevisedBill(newBill)` | Controller/UI/model/DAO | reviewCounts(...) builds temporary Order, recalculates; screen displays bill | IN-LINE |
| `rejectRevisedBill()`; `discardChanges(orderID)`; `releaseLock(orderID)`; `lockReleased`; `orderRemainsPending()`; `displayOrderPendingMessage()` | Staff/UI ↔ controller/database | Reject handler → release(id); no count is saved | RENAMED |
| `approveRevisedBill()`; `saveItemQuantities(...)`; `saveVerificationState(..., Verified)` | Staff/UI → controller/database | Approve handler → reviewCounts(..., true); DAO saves counts | DIFFERENT (staff approves; no customer actor) |
| `confirmItemVerification()`; `confirmReception(orderID)`; `updateOrderStatus(Received)`; `releaseOrderLock()` | Staff/UI ↔ controller/database | Confirm button → confirmReception(id) → DAO receive transaction | MATCHED |
| `updateFailed`; `statusNotChanged`; `displayReceptionFailure()`; `statusUpdated`; `notifyCustomer(...)`; `displayItemsReceivedConfirmation(orderID)` | Database/controller/UI/notification | DAO result, controller notice, screen message | MATCHED |
| SSD list/search/select/revise/reject/approve/confirm/error/success | Staff ↔ system | routes above | MATCHED |

Fragments: detailed `opt [Pending list is too long]`; lock `alt [locked by another staff] / [available]`; `opt [Counts do not match]`; `break [Customer rejects revised bill] / [Customer approves revised bill]`; `[Items match]`; and `[Database error] / [Reception successful]` map to list, lock, quantity, reject/approve and transaction paths. SSD mismatch/approve is staff-side in the current app; changing to separate customer approval would change behavior.

## UC8 — Assign Laundry Services

Lifelines: Staff → `AssignServicesScreen` → `AssignServicesController` → `StaffUseCaseDAO`/`Equipment`; Notification Service → local email simulation.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `selectReceivedOrder(orderID)`; `getOrderForAssignment(orderID)`; item fetch/details/display | Staff/UI ↔ controller/DAO | AssignServicesScreen selection listener; received()/items(id) | RENAMED / MATCHED |
| `assignServices(...)`; `linkServicesToItems(...)`; `checkServiceAvailability(serviceType)` | Staff/UI → controller/database | assign handler → AssignServicesController.assign(...) / DAO | MATCHED |
| `serviceUnavailable`; `flagItemOnHold(itemID)`; `recordHoldAndPauseStatusTransition()`; `displayOnHoldMessage()` | Database/controller/UI | DAO assignment status; confirmAssignment(...) blocks OnHold | IN-LINE |
| `serviceAvailable`; `servicesLinked()`; `displayLinkedServices()` | Controller → UI/staff | service list and assignment result label | IN-LINE |
| `allocateResources(orderID, staffID, machineID, batchID)`; `checkDoubleBooking(equipmentID, timeSlot)` | Staff/controller ↔ DAO/equipment | assign(...); Equipment availability plus DAO transaction check | MATCHED |
| `noResourceFree` / `resourcesFree`; `addToWaitingQueue(orderID, priority)`; `orderQueued()`; `displayWaitingQueueMessage()` | Controller ↔ database/UI | DAO assign queue path when no machine | MATCHED |
| `bookingConflict()`; `displayConflictMessage()` | Controller → UI/staff | equipment conflict exception in screen action | MATCHED |
| `saveAssignment(...)`; `assignmentSaved`; `assignmentRegistered()`; `displayAssignmentSummary()` | Controller ↔ database/UI | StaffUseCaseDAO.assign(...) transaction | MATCHED |
| `confirmAssignment(orderID)`; `updateOrderStatus(Processing)`; processing result/display | Staff/UI ↔ controller/database | confirmAssignment(...) and DAO orderStatus(...) | MATCHED |
| `markOrderProcessed(orderID)`; `updateOrderStatus(Ready)`; `sendOrderNotification(...)`; ready confirmation | Staff/UI ↔ controller/database/notification | markProcessed(...), DAO status, simulated email | MATCHED |
| `verifyCustomerAndHandover(orderID)`; `confirmHandover(...)`; `keepOrderStatus(Ready)` | Staff/UI ↔ controller | handover(...) / customerCannotCollect(...) | RENAMED / IN-LINE |
| `recordCashReceipt(...)`; `confirmPaymentRecorded(...)`; `updatePaymentStatus(Paid)`; `updateOrderStatus(Completed)`; handover date/result messages | Controller ↔ database/payment/UI | cash strategy + completeHandover(...) | MATCHED |
| SSD select/load/assign/unavailable/queue/conflict/Processing/Ready/cannot-collect/cash/handover | Staff ↔ system | routes above | MATCHED |

Fragments: `[Required service unavailable]`, `[Services available]`, `[No staff or machine available]`, `[Resource available]`, `[Machine is double booked]`, `opt [All cleaning tasks finished]`, `alt [Customer cannot collect order] / [Customer collects order]`, `opt [Cash payment still pending]`. Intentional difference: assignments are per order item, so no batchID parameter/class exists.

## UC9 — View Daily Orders

Lifelines: Staff → `DailyOrdersScreen` → `DailyOrdersController` → `StaffUseCaseDAO`.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `selectDailyOrdersDashboard()`; SSD `viewDailyOrders()` | Staff → UI | dashboard opens DailyOrdersScreen.build() | RENAMED |
| `getDailyOrders(date)`; `fetchActiveOrders(date)`; `activeOrders` | UI/controller ↔ database | DailyOrdersController.list(status, search) → DAO daily query | RENAMED |
| `noOrdersFound()`; SSD `displayNoOrdersMessage()` | Controller → UI/staff | empty result branch in load() | MATCHED |
| `sortByTargetCompletionTime(activeOrders)`; `sortedOrders(overdueFlags)`; `markOverdueOrders(activeOrders)` | Controller self/UI | query ordering plus DailyOrdersScreen.isOverdue(...) display flag | IN-LINE |
| `displayDailyOrders()`; SSD `displayDailyOrders(orders, sortedByDeadlineAndPriority)` | Controller → UI | DailyOrdersScreen TableView load | MATCHED |
| `applyFilter(...)`; `filterOrders(criteria)`; `displayFilteredOrders(...)`; `filterOrders(status)` | Staff/UI ↔ controller/DAO | status/search controls call load() → list(status, search) | MATCHED |
| `searchOrders(orderID, customerName)`; `displayMatchingOrders(...)`; `displayCurrentOrderList(orders)` | Staff/UI ↔ controller/DAO/UI | same list route; table items set from current rows | RENAMED / MATCHED |
| `selectOrder(orderID)`; `getOrderDetails(orderID)`; `fetchOrderDetails(orderID)`; detail return/display | Staff/UI ↔ controller/DAO | selected-row listener → details(id) | MATCHED |
| `refreshOrders(date)`; `updatedOrders`; `displayRefreshedOrders()` | UI/controller ↔ DAO | 60-second JavaFX Timeline calls load() | RENAMED |
| SSD empty/current list, filter, search and detail events | Staff ↔ system | routes above | MATCHED |

Fragments: `alt [No orders for current day] / [Orders exist for current day]`; `opt [Staff filters or searches the list]`; `opt [Staff opens an order]`; `loop [Every 60 seconds]` map to list branch, control handlers, selection listener and Timeline. Intentional difference: sorting and overdue display are split between DAO ordering and UI flag; no one `markOverdueOrders` method exists.

## UC10 — Maintain Inventory Records

Lifelines: Business Owner/Admin → `InventoryScreen` → `InventoryController` → `AdminUseCaseDAO`; audit writes in transaction/AuditService.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `selectInventoryControl()`; SSD `openInventoryControl()` | Owner → UI | admin menu opens InventoryScreen.build() | RENAMED |
| `getInventoryItems(ownerID)`; `verifyOwnerRole(ownerID)`; `fetchInventoryItems()`; items/quantities/costs/thresholds | UI ↔ controller/database | InventoryController.list() checks Admin session → DAO.inventory() | MATCHED |
| `checkStockLevels(items)`; `criticalStockAlert(itemList)`; `displayReorderAlert()` | Controller self → owner | InventoryController.belowThreshold(...) / InventoryItem.isBelowThreshold(); stock badge | MATCHED |
| `displayInventoryItems(...)`; `displayCurrentStockStatus()` | Controller → UI/owner | table load and statusColumn() | MATCHED |
| `selectInventoryAction(action)`; `selectItem(itemID)`; `displayInventoryForm(itemDetails)`; `addNewSupplyItem()`; `displayBlankInventoryForm()` | Owner ↔ UI | Restock/Add controls and fields in InventoryScreen.build() | IN-LINE / MATCHED |
| `deactivateItem(itemID)`; `askConfirmation()`; `confirmDeactivation()`; `markItemInactive(itemID)`; `itemDeactivated`; display confirmation | Owner/UI ↔ controller/database | Deactivate handler + confirm dialog → InventoryController.deactivate(...) | MATCHED |
| `enterStockDetails(...)`; `saveStock(...)`; `validateStockDetails(...)`; `invalidEntry(field)`; display invalid field message | Owner/UI ↔ controller | Restock/Add handlers and exception message | MATCHED / IN-LINE |
| `updateInventory(...)`; `inventoryUpdated`; `recordInventoryTransaction(...)`; `transactionRecorded` | Controller ↔ database | InventoryController.restock/add(...) → DAO transaction | MATCHED |
| `writeAuditLog(...)`; `auditLogSaved`; `stockUpdated()`; `displayUpdateConfirmation()` | Controller/database → owner | audit write in DAO transaction and success label | MATCHED |
| SSD open/list/critical-normal/action/restock-add/invalid-error-success/deactivate | Owner ↔ system | screen/controller/DAO routes above | MATCHED |

Fragments: `opt [Item stock below minimum limit]`; `alt [Owner restocks existing item] / [Owner adds a new supply item] / [Owner deactivates an item]`; `opt [Owner restocks or adds an item]`; nested `[Invalid quantity or negative cost]`/`[Details are valid]`, `[Database error]`/`[Inventory updated successfully]` map to status, forms, input handling and DAO result. Intentional difference: Admin identity is obtained from signed-in session, not a caller argument; inventory, transaction and audit writes are grouped atomically.

## UC11 — Generate Performance Report

Lifelines: Owner/Admin → `ReportScreen` → `ReportController` → `AdminUseCaseDAO` → `ReportExporter` implementation.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `selectAnalyticsAndReports()`; SSD `openAnalyticsReports()` | Owner → UI | admin menu opens ReportScreen.build() | RENAMED |
| `getReportOptions(ownerID)`; `verifyOwnerRole(ownerID)`; `reportOptions`; display report panel/configuration | UI ↔ controller/owner | ReportController.admin(); type/date/status/format controls | IN-LINE |
| `selectReportTypeAndDateRange(...)`; SSD `selectReportCriteria(...)` | Owner → UI | report controls | MATCHED |
| `generateReport(...)`; `generateReportPreview(...)`; `fetchReportData(...)`; reportData | UI ↔ controller/database | Preview handler → ReportController.preview(...) → AdminUseCaseDAO.report(...) | RENAMED |
| `noRecords`; `noRecordsFound()`; display no records; `disableExportButton()` | Database/controller → UI/owner | empty result branch | MATCHED |
| `aggregateData(reportData)`; `reportPreview(metrics)`; `displayReportPreview()`; SSD `displayPerformanceMetrics(metrics)` | Controller → UI | preview result rows/table and summary | IN-LINE |
| `clickExport(format)`; `exportReport(format, reportData)` | Owner/UI → controller | Export button → ReportController.export(...) | MATCHED |
| `generatePDFReport(...)`; `generateCSVReport(...)`; `generateExcelReport(...)` | Controller → exporter | ReportExporter implementations selected by format | RENAMED |
| `timeout`; `datasetTooLarge()`; display timeout/narrower range | Exporter/controller → owner | date-range and 5,000-row checks; no time-based timeout code | DIFFERENT |
| `downloadReady(file)`; `startDownload()`; `displayExportSuccessMessage()` | Exporter/controller → UI/owner | exporters write under relative reports/; saved-path label | DIFFERENT |
| SSD configure, criteria, preview/no rows/metrics, format, timeout/success | Owner ↔ system | screen/controller/exporter route above | MATCHED |

Fragments: `[No records match the criteria]`/`[Records found]`; `[Export as PDF]`/`[CSV]`/`[Excel]`; `[Report generation times out]`/`[Report generated successfully]` map to preview, format and export branches. Intentional differences: reports save locally, not browser-download; date and row-count limits replace a timeout. Adding an external download or timeout changes behavior.

## UC12 — Maintain Customer Records

Lifelines: Owner/Admin → `CustomerRecordsScreen` → `CustomerRecordsController` → `AdminUseCaseDAO`; audit through transaction service.

| Diagram message(s) | From → to | Code location | Status |
|---|---|---|---|
| `openCustomerManagement()`; `displayCustomerManagementModule()` | Owner ↔ UI | admin menu opens CustomerRecordsScreen.build() | RENAMED |
| `searchCustomer(keyword)`; `wildcardSearchCustomers(keyword)`; matching list | Owner/UI ↔ controller/database | Search handler → CustomerRecordsController.search(...) → DAO | MATCHED |
| `customerNotFound()`; `displayAccountNotFoundMessage()`; `promptCreateProfile(UC1)` | Database → UI/owner | no-results branch; message points to UC1 registration | MATCHED |
| `displayCustomerList()`; `selectCustomer(customerID)`; `getCustomerProfile(...)`; fetch profile/history; `displayProfileAndHistory()` | Database ↔ UI/controller | results table selection → history(id), profile fields | MATCHED |
| `clickEdit(customerID)`; `lockRecord(...)`; `checkAndLockRecord(...)`; `recordLocked`; `lockAcquired` | Owner/UI ↔ controller/database | lock button → CustomerRecordsController.lock(...) / DAO lock | MATCHED |
| `displayReadOnlyRecord()`; `displayEditableFields()`; `displayEditForm()` | Controller → UI/owner | lock result and profile fields | RENAMED |
| `saveChanges(updatedDetails)`; `updateCustomer(...)`; `validateCustomerData(...)` | Owner/UI → controller | Save handler → CustomerRecordsController.save(...) / DAO | MATCHED |
| `invalidFormat(field)`; `displayHighlightedFieldError()`; `displayValidationErrors()`; `highlightInvalidFields()` | Controller → UI/owner | validation exception/message label; no field-specific highlighting | DIFFERENT |
| `checkDuplicateEmailOrPhone(...)`; `duplicateFound`; `displayDuplicateMessage()` | Controller ↔ database/UI | DAO duplicate check during save; displayed exception | MATCHED |
| `saveCustomerDetails(...)`; `connectionLost`; `saveFailed()`; `displayErrorKeepEnteredValues()` | Controller ↔ database/UI | save DAO transaction; catch leaves fields populated | MATCHED |
| `customerUpdated`; `writeAuditLog(...)`; `releaseLock(...)`; `updateSuccess`; confirmation | Database/controller → UI/owner | DAO save/audit/unlock transaction; screen success label | MATCHED |
| `clickDeactivateAccount()`; ask/confirm/cancel; `deactivateCustomer(...)`; `setAccountStatus(Inactive)`; audit/success | Owner/UI ↔ controller/database | deactivate button/dialog → controller.deactivate(...) / DAO | MATCHED |
| SSD open/search/not-found/profile/deactivate/edit/lock/save/error/success | Owner ↔ system | screen/controller/DAO routes above | MATCHED |

Fragments: `alt [Customer record not found]`/`[Customer record found]`; deactivate confirm/cancel; `alt [Record already locked]`/`[Record available]`; `loop [Until valid data is saved or admin cancels]`; nested invalid format, duplicate, DB failure and valid/unique branches map to search, dialog, lock, validation, DAO and transaction results. Intentional difference: errors use the existing message label, not red field-specific highlights; adding those messages would change what the user sees.

## Changes made

| File | Section | Reason |
|---|---|---|
| `docs/SD_CODE_MAP.md` | New | Detailed sequence/SSD route ledger and differences. |
| `docs/SD_DEMO_CHEATSHEET.md` | New | File/method demo paths by use case. |
| `docs/PROGRESS.md` | Appended one entry per UC | Records the audit and live-test limitation. Original backed up before edit to `../SD_ALIGN_BACKUP/docs/PROGRESS.md`. |

No Java source was changed; the matched operations already exist. Remaining differences are listed above where matching them would change behavior, visible messages, actor flow or external effects.

## Intentional differences recap

- UC1: local email simulation and in-memory demo verification token.
- UC2: service catalog is a DAO/model path, not a separate class.
- UC3: customer ownership is part of one scoped DAO query.
- UC4: no RefundController; refund and cancellation share one transaction.
- UC5: feedback ID is not returned to UI.
- UC6: local payment strategies simulate gateways.
- UC7: staff approves revised bill; no customer approval step.
- UC8: item assignment has no batchID abstraction.
- UC9: overdue sorting/flagging is split across query and UI formatting.
- UC10: owner comes from session; stock/audit writes are grouped atomically.
- UC11: local reports and date/row limits instead of browser download/timeout.
- UC12: message-label validation errors instead of field highlights.

## Verification limits

No application code or appearance changed. The existing `docs/TEST_REPORT.md` records prior successful Java 21 build, view/navigation checks and a disposable database journey. On 2026-11-29, local port 3306 was closed, so this task could not repeat the live database journey, role login or menu checks. The final package build and startup-boundary check are recorded in `docs/PROGRESS.md`.


