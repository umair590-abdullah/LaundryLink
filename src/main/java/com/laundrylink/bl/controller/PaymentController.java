package com.laundrylink.bl.controller;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.OrderStatus;
import com.laundrylink.bl.model.PaymentMethod;
import com.laundrylink.bl.model.PaymentStatus;
import com.laundrylink.bl.payment.PaymentProcessor;
import com.laundrylink.bl.payment.PaymentProcessorFactory;
import com.laundrylink.bl.payment.PaymentDetails;
import com.laundrylink.bl.payment.PaymentRequest;
import com.laundrylink.bl.payment.PaymentResult;
import com.laundrylink.db.config.DatabaseConnection;
import com.laundrylink.db.dao.CustomerOrderDAO;
import com.laundrylink.db.dao.CustomerPaymentDAO;
import java.math.BigDecimal;
import java.util.List;

/** GRASP Controller for UC6. The GoF factory chooses a provider; no type if/else is used. */
public class PaymentController {
    private final CustomerPaymentDAO payments = new CustomerPaymentDAO();
    private final CustomerOrderDAO orders = new CustomerOrderDAO();

    public String makePayment() { return "Choose an unpaid order to view its bill and payment options."; }
    public String makePayment(int orderID) { Order order = ownedOrder(orderID); return displayOrderAndBill(order, order.getTotalAmount()); }
    public String confirmPayment(PaymentStatus status) { return "Payment status is " + status.getLabel() + "."; }
    public String confirmPaymentPending(PaymentStatus status) { return "Payment remains " + status.getLabel() + ". You can pay later."; }
    public String confirmCashOnDelivery(PaymentStatus status) { return "Cash on delivery selected. Payment remains " + status.getLabel() + " until handover."; }
    public PaymentStatus checkPaymentStatus(int orderID) { return ownedOrder(orderID).getPaymentStatus(); }
    public String displayAlreadyPaidMessage() { return "This order is already paid. A second payment was not recorded."; }
    public String displayOrderAndBill(Order orderID, BigDecimal amount) {
        return "Order " + orderID.getDisplayId() + " — bill Rs " + amount.toPlainString();
    }
    public String displayUnavailableMethodMessage() { return "That payment method is unavailable. Choose another method."; }
    public String recordCashPaymentStatus(PaymentStatus status) { return "Cash payment status: " + status.getLabel() + "."; }
    public String displayCashPaymentInstructions() { return "Please pay cash at pickup or delivery. Staff will record receipt at handover."; }
    public String displayCashPaymentInstructions(String pickupOrDelivery) { return displayCashPaymentInstructions() + " Payment due at " + pickupOrDelivery + "."; }
    public String displayPaymentForm(PaymentMethod method) { return "Enter the details for " + method.getLabel() + "."; }
    public String displayInvalidDetailsMessage(String detail) { return detail == null || detail.isBlank() ? "Check the payment details and try again." : detail; }
    public String gatewayUnavailable() { return "The demo payment gateway is unavailable. Your order is still unpaid; retry later or choose another method."; }
    public String displayPaymentUnavailableMessage() { return gatewayUnavailable(); }
    public String displayPaymentFailureMessage(String reason) { return "Payment failed. " + (reason == null ? "Retry or choose another method." : reason); }
    public String paymentFailed(String reason) { return displayPaymentFailureMessage(reason); }
    public String paymentSuccessful(String transactionID) { return "Payment gateway approved transaction " + transactionID + "."; }
    public String displayPaymentConfirmation(String transactionID, BigDecimal amount, PaymentStatus status) {
        return "Payment " + status.getLabel() + " — Rs " + amount.toPlainString() + ", transaction " + transactionID + ".";
    }
    public String updatePaymentStatus(PaymentStatus status) { return "Payment status updated to " + status.getLabel() + "."; }
    public boolean isPaymentMethodAvailable(PaymentMethod method) { return method != null && DatabaseConnection.getInstance().isPaymentMethodAvailable(method); }

    public List<Order> unpaidOrders() {
        return orders.findOrdersForCustomer(OrderController.currentCustomer().getId()).stream()
                .filter(order -> order.getOrderStatus() != OrderStatus.CANCELLED)
                .filter(order -> order.getPaymentStatus() != PaymentStatus.PAID && order.getPaymentStatus() != PaymentStatus.REFUNDED)
                .toList();
    }
    public Order ownedOrder(int orderID) {
        return payments.findOwnedOrder(OrderController.currentCustomer().getId(), orderID)
                .orElseThrow(() -> new ValidationException("Order not found in your account."));
    }
    public String selectPaymentMethod(PaymentMethod method) {
        if (method == null) throw new ValidationException("Choose a payment method.");
        if (!DatabaseConnection.getInstance().isPaymentMethodAvailable(method)) throw new ValidationException(displayUnavailableMethodMessage());
        return displayPaymentForm(method);
    }

    /** Validate UI payment fields before handing only necessary demo data to the fake strategy. */
    public String enterPaymentDetails(PaymentMethod method, String cardNumber, String expiry, String cvv,
                                      String phone, String iban) {
        if (method == null) return "Choose a payment method.";
        PaymentProcessor processor = PaymentProcessorFactory.getProcessor(method);
        return processor.validateDetails(new PaymentDetails(cardNumber, expiry, cvv, phone, iban));
    }

    /** SSD confirmPayment -> processPayment(amount,paymentDetails); secrets are not saved. */
    public PaymentOutcome confirmPayment(int orderID, PaymentMethod method, String cardNumber, String expiry,
                                         String cvv, String phone, String iban) {
        Order order;
        try { order = ownedOrder(orderID); }
        catch (RuntimeException exception) { return PaymentOutcome.failure("Order not found in your account.", PaymentStatus.UNPAID); }
        if (order.getPaymentStatus() == PaymentStatus.PAID || order.getPaymentStatus() == PaymentStatus.REFUNDED)
            return PaymentOutcome.failure(displayAlreadyPaidMessage(), order.getPaymentStatus());
        if (method == null || !isPaymentMethodAvailable(method))
            return PaymentOutcome.failure(displayUnavailableMethodMessage(), order.getPaymentStatus());
        if (order.getOrderStatus() == OrderStatus.CANCELLED)
            return PaymentOutcome.failure("A cancelled order cannot be paid.", order.getPaymentStatus());
        String invalid = enterPaymentDetails(method, cardNumber, expiry, cvv, phone, iban);
        if (invalid != null) return PaymentOutcome.failure(displayInvalidDetailsMessage(invalid), order.getPaymentStatus());
        try {
            PaymentProcessor processor = PaymentProcessorFactory.getProcessor(method);
            String detail = processor.paymentReference(new PaymentDetails(cardNumber, expiry, cvv, phone, iban));
            PaymentResult result = processPayment(processor, method, order.getTotalAmount(), detail);
            if (!result.success()) {
                boolean gatewayDown = result.message() != null && result.message().toLowerCase().contains("gateway is unavailable");
                return PaymentOutcome.failure(gatewayDown ? displayPaymentUnavailableMessage() : paymentFailed(result.message()), order.getPaymentStatus());
            }
            PaymentStatus status = recordPayment(orderID, method, result);
            String message = status == PaymentStatus.PENDING_CASH
                    ? recordCashPaymentStatus(status) + " " + displayCashPaymentInstructions() + " " + updatePaymentStatus(status)
                    : paymentSuccessful(result.transactionId()) + " " + displayPaymentConfirmation(result.transactionId(), order.getTotalAmount(), status);
            return new PaymentOutcome(true, false, message, status, result.transactionId(), order.getTotalAmount());
        } catch (ValidationException exception) {
            String message = exception.getMessage() == null ? displayUnavailableMethodMessage() : exception.getMessage();
            return PaymentOutcome.failure(message, order.getPaymentStatus());
        } catch (DatabaseException exception) {
            return PaymentOutcome.failure("Payment could not be recorded because of a database error. Your order is still unpaid.", order.getPaymentStatus());
        } catch (RuntimeException exception) {
            return PaymentOutcome.failure(displayPaymentFailureMessage("Please retry or choose another method."), order.getPaymentStatus());
        }
    }

    /** A processor call is polymorphic: factory returns one PaymentProcessor strategy. */
    public PaymentResult processPayment(PaymentProcessor processor, PaymentMethod method, BigDecimal amount, String paymentDetails) {
        return processor.processPayment(new PaymentRequest(method, amount, paymentDetails));
    }

    /** SSD recordPayment; DAO commits the payment row and order status together. */
    public PaymentStatus recordPayment(int orderID, PaymentMethod method, PaymentResult result) {
        return payments.recordSuccessfulPayment(OrderController.currentCustomer().getId(), orderID, method, result);
    }

    public PaymentOutcome payLater(int orderID) { return keepUnpaid(orderID, false); }
    public PaymentOutcome cashOnDelivery(int orderID) { return keepUnpaid(orderID, true); }
    private PaymentOutcome keepUnpaid(int orderID, boolean cashOnDelivery) {
        try {
            Order order = ownedOrder(orderID);
            if (order.getPaymentStatus() == PaymentStatus.PAID || order.getPaymentStatus() == PaymentStatus.REFUNDED)
                return PaymentOutcome.failure(displayAlreadyPaidMessage(), order.getPaymentStatus());
            payments.deferPayment(OrderController.currentCustomer().getId(), orderID);
            Order updated = ownedOrder(orderID);
            String message = cashOnDelivery
                    ? confirmCashOnDelivery(updated.getPaymentStatus())
                    : confirmPaymentPending(updated.getPaymentStatus());
            return new PaymentOutcome(true, false, displayFinalOrderStatus(updated) + " " + message, updated.getPaymentStatus(), null, updated.getTotalAmount());
        } catch (DatabaseException exception) {
            return PaymentOutcome.failure("Could not save your payment choice. Please try again.", PaymentStatus.UNPAID);
        } catch (RuntimeException exception) {
            return PaymentOutcome.failure("Order not found in your account.", PaymentStatus.UNPAID);
        }
    }

    public String displayFinalOrderStatus(Order order) {
        return "Order " + order.getDisplayId() + " is " + order.getOrderStatus().getLabel() +
                ", payment " + order.getPaymentStatus().getLabel() + ".";
    }
    public String displayPaymentConfirmation(String transactionID, BigDecimal amount) {
        return displayPaymentConfirmation(transactionID, amount, PaymentStatus.PAID);
    }

    public record PaymentOutcome(boolean success, boolean alreadyPaid, String message,
                                 PaymentStatus status, String transactionId, BigDecimal amount) {
        static PaymentOutcome failure(String message, PaymentStatus status) {
            return new PaymentOutcome(false, status == PaymentStatus.PAID || status == PaymentStatus.REFUNDED,
                    message, status, null, null);
        }
    }
}
