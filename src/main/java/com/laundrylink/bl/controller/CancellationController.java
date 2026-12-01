package com.laundrylink.bl.controller;

import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.OrderStatus;
import com.laundrylink.bl.model.PaymentStatus;
import com.laundrylink.db.dao.CustomerCancellationDAO;
import java.util.List;

/** GRASP Controller for UC4. It checks the Order expert rule before one atomic DAO change. */
public class CancellationController {
    private final CustomerCancellationDAO cancellations = new CustomerCancellationDAO();
    private final OrderController orderController = new OrderController();
    public List<Order> customerOrders() { return orderController.listCustomerOrders(); }
    public Order selectOrder(int orderID) { return orderController.ownedOrder(orderID); }
    public String displayOrderDetails(Order order) {
        return "Order " + order.getDisplayId() + " — " + order.getOrderStatus().getLabel() +
                ", payment " + order.getPaymentStatus().getLabel() + ", bill Rs " + order.getTotalAmount().toPlainString();
    }
    public String displayCancellationNotAllowedMessage() { return "This order cannot be cancelled because processing has started or it has already finished."; }
    public String displayCancellationConfirmation(String refundInformation) {
        return "Cancel this order? " + refundInformation;
    }
    public String declineCancellation() { return "Cancellation declined. The order status is unchanged."; }
    public String displayCancellationFailure() { return "Cancellation failed. The order was left unchanged. Check the database and try again."; }
    public String updateOrderStatus(Order order) {
        return "Order " + order.getDisplayId() + " is " + order.getOrderStatus().getLabel() +
                " (" + order.getPaymentStatus().getLabel() + ").";
    }
    public String createRefundRequest(String paymentMethod) { return "A refund request will be sent back through " + paymentMethod + "."; }
    public String displayCancellationConfirmation(String orderID, OrderStatus orderStatus, PaymentStatus paymentStatus) {
        return "Order " + orderID + " is now " + orderStatus.getLabel() + ", payment " + paymentStatus.getLabel() + ".";
    }

    /** SSD cancelOrder(orderID); only Pending and Received may proceed to confirmation. */
    public String cancelOrder(int orderID) {
        Order order = selectOrder(orderID);
        if (!order.canBeCancelled()) return displayCancellationNotAllowedMessage();
        String refund = order.getPaymentStatus() == PaymentStatus.PAID
                ? "Paid orders create a refund request for Rs " + order.getTotalAmount().toPlainString() + "."
                : "No payment has been collected, so no refund is needed.";
        return displayCancellationConfirmation(refund);
    }

    /** SSD confirmCancellation(orderID); refund and order updates commit or roll back together. */
    public CancellationResult confirmCancellation(int orderID) {
        CustomerCancellationDAO.Outcome outcome = cancellations.cancelOrder(OrderController.currentCustomer().getId(), orderID);
        return switch (outcome) {
            case CANCELLED_PAID -> new CancellationResult(true, true, displayCancellationConfirmation("LL-" + orderID, OrderStatus.CANCELLED, PaymentStatus.REFUND_PENDING));
            case CANCELLED_UNPAID -> new CancellationResult(true, false, displayCancellationConfirmation("LL-" + orderID, OrderStatus.CANCELLED, PaymentStatus.UNPAID));
            case NOT_ALLOWED -> new CancellationResult(false, false, displayCancellationNotAllowedMessage());
            case NOT_FOUND -> new CancellationResult(false, false, "Order not found in your account.");
        };
    }

    public void validateSelectedOrder(int orderID) {
        if (!selectOrder(orderID).canBeCancelled()) throw new ValidationException(displayCancellationNotAllowedMessage());
    }
    public record CancellationResult(boolean success, boolean refundPending, String message) { }
}
