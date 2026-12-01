package com.laundrylink.bl.controller;

import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.Order;
import com.laundrylink.db.dao.CustomerOrderDAO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** GRASP Controller for UC3. Order lookup is always restricted to the signed-in customer. */
public class TrackingController {
    private final CustomerOrderDAO orders = new CustomerOrderDAO();
    public String trackOrder() { return "Track one of your orders by its number."; }
    public String displayTrackingForm() { return "Enter an order number, for example LL-1001."; }
    public String displayInvalidOrderIDMessage() { return "Enter a valid order ID such as LL-1001 or 1001."; }
    public String displayOrderNotFoundMessage() { return "Order not found in your account."; }

    public String displayOrderDetails(String orderId, String orderStatus, String paymentStatus,
                                      List<String> items, BigDecimal bill, LocalDateTime lastUpdateTime) {
        return "Order " + orderId + "\nStatus: " + orderStatus + "\nPayment: " + paymentStatus +
                "\nItems: " + String.join("; ", items) + "\nBill: Rs " + bill.toPlainString() +
                "\nLast updated: " + (lastUpdateTime == null ? "Not available" : lastUpdateTime.toString().replace('T', ' '));
    }

    /** SSD submitOrderID(orderID), followed by validateOrderId(orderID). */
    public Optional<Order> submitOrderID(String orderID) { return validateOrderId(orderID); }
    public Optional<Order> validateOrderID(String orderID) { return validateOrderId(orderID); }
    public Optional<Order> validateOrderId(String orderID) {
        String value = orderID == null ? "" : orderID.trim();
        if (value.matches("(?i)^LL-\\d+$")) value = value.substring(3);
        if (!value.matches("^\\d+$")) throw new ValidationException(displayInvalidOrderIDMessage());
        try {
            int id = Integer.parseInt(value);
            if (id <= 0) throw new NumberFormatException();
            return orders.findOrderForCustomer(OrderController.currentCustomer().getId(), id);
        } catch (NumberFormatException exception) {
            throw new ValidationException(displayInvalidOrderIDMessage());
        }
    }
    public String detailsFor(Order order) {
        List<String> items = order.getItems().stream().map(item -> item.getQuantity() + " × " + item.getItemType() +
                (item.getPreferredService() == null ? "" : " (" + item.getPreferredService().getName() + ")")).toList();
        return displayOrderDetails(order.getDisplayId(), order.getOrderStatus().getLabel(), order.getPaymentStatus().getLabel(),
                items, order.getTotalAmount(), order.getLastUpdated());
    }
    public String notFound() { return displayOrderNotFoundMessage(); }
}
