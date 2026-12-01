# Faris code guide: customer use cases UC1–UC6

This guide explains the customer flows in plain language. A screen collects input, its controller applies the use-case rules, and a DAO runs database work. Screens and controllers contain no SQL.

```text
JavaFX screen -> GRASP controller -> customer DAO -> MySQL
                       |                 |
                  model rules       JDBC transaction
```

The diagram messages below come from the UC1–UC6 sequence diagrams in the actual `del3.pdf` pages 4–9 and the written cases in `del2.docx`. The starter materials reverse the “del3/del4” diagram labels in one prompt; see `ASSUMPTIONS.md`.

## UC1 — Register Customer

### Flow

1. `RegisterCustomerScreen` shows name, phone, email, CNIC, password and confirmation fields.
2. The screen calls `RegistrationController.submitRegistration(...)` when Create account is pressed.
3. The controller checks required fields, email shape, Pakistani mobile format, 13 digit CNIC, password strength and matching confirmation.
4. `CustomerRegistrationDAO` checks for a duplicate email or phone. `CustomerDAO` saves the customer with a salted password hash and `Pending verification` status.
5. `EmailNotification` prints a demo notice. The controller attaches a demo `laundrylink://verify?...` link, which appears on screen.
6. The Open verification link button passes the same email and token back to the controller. The DAO changes the account to Active and marks email verified.
7. If email or phone is already used, the screen offers Go to sign in. A database error gets a friendly message and no new account is claimed.

### Classes, patterns and OOP

- `Customer` is the account model; `PasswordHasher` creates a salted hash.
- `RegistrationController` is the GRASP Controller. It coordinates validation and account creation.
- `CustomerRegistrationDAO` isolates SQL operations from the UI and business rules.
- `EmailNotification` is the notification interface implementation. The notification is fake; it prints to the console.
- The model keeps customer data private and exposes methods for account activation (encapsulation).

## UC2 — Place Order

### Flow

1. `PlaceOrderScreen` asks `OrderController` for available services. The DAO returns only services marked Available.
2. For each cart line, the controller checks service, item name, quantity (1–1000) and instruction length. `Order.addItem()` creates the child `OrderItem`; each item calculates its subtotal.
3. Review asks `Order.calculateTotal()` to total the bill. No database rows exist yet, so Cancel draft simply drops the temporary order.
4. Confirm calls `CustomerOrderDAO.createOrder()`. In one transaction it rechecks each selected service and current price, inserts the Pending/Unpaid order, then inserts every item. Any error rolls everything back.
5. The target completion time is two days after placement. The screen confirms the generated `LL-####` order ID and immediately opens UC6 for that order.
6. Pay later and Cash on delivery both keep the order Unpaid. A failed or unavailable online payment also leaves the order Pending and Unpaid.

### Classes, patterns and OOP

- `Order` is the Information Expert for order totals and the Creator of `OrderItem` children (composition).
- `OrderController` is the GRASP Controller. `CustomerOrderDAO` owns the parent-plus-child transaction.
- `LaundryService` supplies the price; the DAO checks that price again at confirmation to avoid stale UI prices.
- `OrderSummary` carries a read-only summary from controller to screen (low coupling).

## UC3 — Track Order

### Flow

1. `TrackOrderScreen` asks for an order number.
2. `TrackingController` accepts `LL-1001` or `1001`, rejects other formats, and gets the current customer ID from `AppSession`.
3. `CustomerOrderDAO.findOrderForCustomer(customerId, orderId)` searches with both IDs in the SQL condition, then loads its items and service names.
4. If no owned row exists, the screen says “Order not found in your account.” Otherwise it shows status, payment status, items, bill and last update.

### Classes, patterns and OOP

- `TrackingController` controls the use case and validates the order number.
- `CustomerOrderDAO` protects customer privacy by checking order ID and customer ID together.
- `Order` provides the bill, display ID and current status; no exact location is claimed because the design says tracking is status-only.

## UC4 — Cancel order

### Flow

1. `CancelOrderScreen` lists only orders belonging to the signed-in customer.
2. Select loads owned details. `CancellationController` asks the `Order` model whether its status is Pending or Received.
3. For an allowed order, the customer sees a confirmation dialog. If paid, the dialog explains the refund amount and payment method.
4. Choosing No calls `declineCancellation()` and makes no database change.
5. Choosing Yes calls `CustomerCancellationDAO.cancelOrder()`. It locks the owned row and transactionally updates it to Cancelled, stores the time, and, for a paid order, creates a Pending refund and sets both order and payment to Refund pending.
6. An unpaid or not-yet-collected cash order is cancelled without a refund. A database error rolls back the transaction and the screen says the order was left unchanged.

### Classes, patterns and OOP

- `Order.canBeCancelled()` is the Information Expert for the status rule.
- `CancellationController` is the GRASP Controller.
- `CustomerCancellationDAO` groups the order update and any refund into one transaction.
- The original `Payment` is retained and a `Refund` request is added; the order is not deleted.

## UC5 — Submit Feedback

### Flow

1. `SubmitFeedbackScreen` gets only Completed orders for the current customer that do not already have feedback.
2. The customer chooses Happy, Sad, Neutral or Excited and can enter up to 250 characters.
3. `FeedbackController` checks that a reaction exists and that the comment is within the rule.
4. `CustomerFeedbackDAO` inserts only if the order is still Completed, still belongs to that customer, and still has no feedback. It reports database errors without a false success message.

### Classes, patterns and OOP

- `FeedbackController` has one focused job (high cohesion) and coordinates model/repository calls.
- `Feedback` stores a reaction and comment and remains linked to one customer and order.
- The DAO repeats the ownership/eligibility checks at write time to protect against a stale screen.

## UC6 — Make payment

### Flow

1. `MakePaymentScreen` lists this customer's unpaid or PendingCash orders and displays the order bill.
2. `PaymentController.checkPaymentStatus()` blocks an already-paid order before any processor runs.
3. The controller checks whether the selected method is disabled in `app.properties`.
4. Cash calls `PaymentProcessorFactory` and records Pending (cash) with instructions to pay at pickup or delivery.
5. Card requires 16 digits, a future MM/YY or MM/YYYY expiry, and a 3–4 digit CVV. Easypaisa requires `03XXXXXXXXX`; bank transfer requires a Pakistan IBAN-like value.
6. `PaymentProcessorFactory` returns a `PaymentProcessor` strategy from an `EnumMap`. The controller calls the interface, without a payment-method if/else chain.
7. A successful demo strategy returns a transaction ID. `CustomerPaymentDAO` transactionally saves the payment and updates the order to Paid. Card/wallet/bank inputs are never stored.
8. A declined card (ending `0000`) or gateway-unavailable demo card (ending `9999`) displays a clear message and leaves the order Unpaid. The customer can retry, choose another method or defer payment.

### Classes, patterns and OOP

- `PaymentProcessor` is a protected-variation interface; each processor is a polymorphic strategy.
- `PaymentProcessorFactory` is the GoF Factory. It chooses the implementation using the method enum.
- `PaymentController` is the GRASP Controller; `CustomerPaymentDAO` owns atomic payment/order writes.
- The fake providers are for classroom demonstration only; no real Stripe, bank or Easypaisa request is made.

## SSD and sequence message to controller method mapping

The response messages (“display…”, “confirm…”, and similar) are controller methods returning text or view data for the screen. This keeps the diagram's message names visible in code and lets screens avoid business rules.

| Use case | Diagram message | Controller method |
| --- | --- | --- |
| UC1 | `clickRegister()` | `RegistrationController.clickRegister()` |
| UC1 | Show registration form | `RegistrationController.showRegistrationForm()` |
| UC1 | `submitRegistration(name, phone, email, CNIC, password)` | `RegistrationController.submitRegistration(...)` |
| UC1 | Show success message and verification notice | `RegistrationController.showSuccessMessageAndVerificationNotice()` |
| UC1 | Show error message | `RegistrationController.showErrorMessage()` |
| UC1 extension | Email already registered / open verification link | `displayEmailAlreadyRegisteredMessage()` / `openVerificationLink(email, token)` |
| UC2 | `placeOrder()` | `OrderController.placeOrder()` |
| UC2 | `displayAvailableServices(services)` | `OrderController.displayAvailableServices(services)` |
| UC2 | `selectItems(service, itemType, quantity)` | `OrderController.selectItems(draft, serviceId, itemType, quantity, instructions)` |
| UC2 | `displayServiceUnavailable()` | `OrderController.displayServiceUnavailable()` |
| UC2 | `requestAnotherService()` | `OrderController.requestAnotherService()` |
| UC2 | `displayInvalidItemWarning()` | `OrderController.displayInvalidItemWarning()` |
| UC2 | `confirmItemSelection()` | `OrderController.confirmItemSelection()` |
| UC2 | `reviewOrder()` | `OrderController.reviewOrder(draft)` |
| UC2 | `displayOrderSummary(items, bill)` | `OrderController.displayOrderSummary(items, bill)` |
| UC2 | `requestAtLeastOneItem()` | `OrderController.requestAtLeastOneItem()` |
| UC2 | `confirmOrder()` / `createOrder(orderID)` | `OrderController.confirmOrder(draft)` / `createOrder(draft)` |
| UC2 | `discardDraft()` | `OrderController.discardDraft(draft)` |
| UC2 | `displayOrderPlacementFailure()` | `OrderController.displayOrderPlacementFailure()` |
| UC2 | `displayOrderConfirmation(orderID, Pending, bill, Unpaid)` | `OrderController.displayOrderConfirmation(order)` |
| UC2 → UC6 | `makePayment(orderID)` | `OrderController.makePayment(orderID)`; then `MakePaymentScreen.buildForOrder(orderID)` |
| UC2 payment result | `confirmPayment(Paid)` / `confirmPaymentPending(Unpaid)` / `confirmCashOnDelivery(Unpaid)` | `PaymentController.confirmPayment(...)` / `payLater(...)` / `cashOnDelivery(...)` |
| UC2 payment result | `displayFinalOrderStatus(...)` | `PaymentController.displayFinalOrderStatus(order)` |
| UC3 | `trackOrder()` / `displayTrackingForm()` | `TrackingController.trackOrder()` / `displayTrackingForm()` |
| UC3 | `submitOrderID(orderID)` | `TrackingController.submitOrderID(orderID)` |
| UC3 | `displayInvalidOrderIDMessage()` | `TrackingController.displayInvalidOrderIDMessage()` |
| UC3 | `validateOrderId(orderID)` | `TrackingController.validateOrderId(orderID)` |
| UC3 | `displayOrderNotFoundMessage()` | `TrackingController.displayOrderNotFoundMessage()` |
| UC3 | `displayOrderDetails(orderID, orderStatus, paymentStatus, items, bill, lastUpdateTime)` | `TrackingController.displayOrderDetails(...)` |
| UC4 | `selectOrder(orderID)` / `displayOrderDetails(...)` | `CancellationController.selectOrder(orderID)` / `displayOrderDetails(order)` |
| UC4 | `cancelOrder(orderID)` | `CancellationController.cancelOrder(orderID)` |
| UC4 | `displayCancellationNotAllowedMessage()` | `CancellationController.displayCancellationNotAllowedMessage()` |
| UC4 | `displayCancellationConfirmation(refundInformation)` | `CancellationController.displayCancellationConfirmation(refundInformation)` |
| UC4 | `declineCancellation()` | `CancellationController.declineCancellation()` |
| UC4 | `confirmCancellation(orderID)` | `CancellationController.confirmCancellation(orderID)` |
| UC4 | `displayCancellationFailure()` | `CancellationController.displayCancellationFailure()` |
| UC4 | `updateOrderStatus(Cancelled, cancellationDateTime)` | `CancellationController.updateOrderStatus(order)`; transaction is done by DAO |
| UC4 | `createRefundRequest(paymentMethod)` | `CancellationController.createRefundRequest(paymentMethod)`; refund row is done by DAO |
| UC4 | `displayCancellationConfirmation(orderID, Cancelled, RefundPending/Unpaid)` | `CancellationController.displayCancellationConfirmation(...)` |
| UC5 | `submitFeedback()` / `displayFeedbackForm()` | `FeedbackController.submitFeedback()` / `displayFeedbackForm()` |
| UC5 | `enterFeedback(orderID, reaction, comments)` | `FeedbackController.enterFeedback(...)` |
| UC5 | `displayRatingRequiredMessage()` | `FeedbackController.displayRatingRequiredMessage()` |
| UC5 | `validateFeedback(reaction, comments)` | `FeedbackController.validateFeedback(...)` |
| UC5 | `displayLengthWarning(maxLength)` | `FeedbackController.displayLengthWarning(maxLength)` |
| UC5 | `submitFeedback(orderID, reaction, comments)` | `FeedbackController.submitFeedback(...)` |
| UC5 | `displaySubmissionFailure()` / `displayFeedbackConfirmation()` | `FeedbackController.displaySubmissionFailure()` / `displayFeedbackConfirmation()` |
| UC6 | `makePayment(orderID)` / `checkPaymentStatus(orderID)` | `PaymentController.makePayment(orderID)` / `checkPaymentStatus(orderID)` |
| UC6 | `displayAlreadyPaidMessage()` / `displayOrderAndBill(orderID, amount)` | `PaymentController.displayAlreadyPaidMessage()` / `displayOrderAndBill(...)` |
| UC6 | `selectPaymentMethod(method)` / `displayUnavailableMethodMessage()` | `PaymentController.selectPaymentMethod(method)` / `displayUnavailableMethodMessage()` |
| UC6 | `recordCashPaymentStatus(PendingCash)` / `displayCashPaymentInstructions(pickupOrDelivery)` | `PaymentController.recordCashPaymentStatus(...)` / `displayCashPaymentInstructions(...)` |
| UC6 | `displayPaymentForm(method)` / `enterPaymentDetails(paymentDetails)` | `PaymentController.displayPaymentForm(method)` / `enterPaymentDetails(method, fields...)` |
| UC6 | `confirmPayment()` / `processPayment(amount, paymentDetails)` | `PaymentController.confirmPayment(orderID, method, fields...)` / `processPayment(processor, method, amount, details)` |
| UC6 | `gatewayUnavailable()` / `displayPaymentUnavailableMessage()` | `PaymentController.gatewayUnavailable()` / `displayPaymentUnavailableMessage()` |
| UC6 | `paymentFailed()` / `displayPaymentFailureMessage()` | `PaymentController.paymentFailed()` / `displayPaymentFailureMessage()` |
| UC6 | `paymentSuccessful(transactionID)` | `PaymentController.paymentSuccessful(transactionID)` |
| UC6 | `recordPayment(...)` / `updatePaymentStatus(Paid)` | `PaymentController.recordPayment(...)` / `updatePaymentStatus(...)`; the DAO persists both records atomically |
| UC6 | `displayPaymentConfirmation(transactionID, amount, Paid)` | `PaymentController.displayPaymentConfirmation(...)` |

## OOP / design choices to explain in a viva

- A screen does not know SQL. It delegates to a controller; the controller delegates SQL to a DAO.
- The controller checks input and session access. The DAO checks ownership again at the moment it writes, which prevents changing an order by guessing another customer's ID.
- The `Order` owns its `OrderItem` list and bill calculation. That is composition, Creator and Information Expert.
- Payment method details select a `PaymentProcessor` implementation through a factory and interface. The controller calls the same method on every provider (polymorphism).
- Multi-row operations use one JDBC transaction. If any SQL statement fails before commit, the DAO rolls the transaction back.

