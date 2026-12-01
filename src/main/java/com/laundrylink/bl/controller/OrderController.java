package com.laundrylink.bl.controller;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.Customer;
import com.laundrylink.bl.model.LaundryService;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.OrderItem;
import com.laundrylink.bl.model.OrderStatus;
import com.laundrylink.bl.model.PaymentStatus;
import com.laundrylink.bl.model.Role;
import com.laundrylink.bl.model.User;
import com.laundrylink.db.dao.CustomerOrderDAO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** GRASP Controller for UC2. Drafts stay in memory until one DAO transaction confirms them. */
public class OrderController {
    private final CustomerOrderDAO orders = new CustomerOrderDAO();
    public Order placeOrder() { return newDraft(); }
    public String displayAvailableServices() { return "Available laundry services loaded."; }
    public List<LaundryService> displayAvailableServices(List<LaundryService> services) { return List.copyOf(services); }
    public String displayServiceUnavailable() { return "That service is unavailable. Choose another service."; }
    public String requestAnotherService() { return "Choose an available service and add the item again."; }
    public String displayInvalidItemWarning() { return "Enter a valid item type and quantity (1–1000)."; }
    public String confirmItemSelection() { return "Item added to your draft order."; }
    public String requestAtLeastOneItem() { return "Add at least one item before reviewing or confirming."; }
    public String displayOrderPlacementFailure() { return "The order could not be placed. No order was created and no payment was requested."; }
    public String displayOrderCreatedSuccessfully() { return "Order created successfully."; }

    public List<LaundryService> availableServices() { return orders.findAvailableServices(); }

    /** SSD message selectItems(service,itemType,quantity). Order creates the child item. */
    public OrderItem selectItems(Order draft, int serviceId, String itemType, int quantity, String instructions) {
        if (draft == null) throw new ValidationException("Start a new order first.");
        String item = itemType == null ? "" : itemType.trim();
        if (item.isBlank() || item.length() > 100) throw new ValidationException("Item type is required and must be 100 characters or fewer.");
        if (quantity < 1 || quantity > 1000) throw new ValidationException("Quantity must be between 1 and 1000.");
        String notes = instructions == null ? "" : instructions.trim();
        if (notes.length() > 500) throw new ValidationException("Special instructions must be 500 characters or fewer.");
        LaundryService service = availableServices().stream().filter(value -> value.getId() == serviceId).findFirst()
                .orElseThrow(() -> new ValidationException(displayServiceUnavailable()));
        return draft.addItem(item, quantity, notes, service.getPricePerItem(), service);
    }

    /** SSD reviewOrder/displayOrderSummary: Order is the Information Expert for the bill. */
    public OrderSummary reviewOrder(Order draft) {
        if (draft == null || draft.getItems().isEmpty()) throw new ValidationException(requestAtLeastOneItem());
        return new OrderSummary(List.copyOf(draft.getItems()), draft.calculateTotal());
    }
    public String displayOrderSummary(List<OrderItem> items, BigDecimal bill) {
        return items.size() + " item line(s) — total Rs " + bill.toPlainString();
    }

    /** SSD confirmOrder/createOrder: persists parent and child rows atomically. */
    public Order confirmOrder(Order draft) {
        if (draft == null || draft.getItems().isEmpty()) throw new ValidationException(requestAtLeastOneItem());
        try { return orders.createOrder(currentCustomer(), draft); }
        catch (DatabaseException exception) { throw exception; }
    }
    public Order createOrder(Order draft) { return confirmOrder(draft); }
    public void discardDraft(Order draft) { /* Nothing is written until confirmOrder, so dropping the reference discards it. */ }

    public String displayOrderConfirmation(Order order) {
        return "Order " + order.getDisplayId() + " created — " + order.getOrderStatus().getLabel() +
                ", Rs " + order.getTotalAmount().toPlainString() + ", payment " + order.getPaymentStatus().getLabel() +
                ". Target completion: " + order.getTargetCompletionTime().toString().replace('T', ' ');
    }
    public String displayFinalOrderStatus(Order order) {
        return "Final order status: " + order.getOrderStatus().getLabel() + ", payment " + order.getPaymentStatus().getLabel() + ".";
    }
    public String confirmPayment(PaymentStatus status) { return "Payment status: " + status.getLabel() + "."; }
    public String confirmPaymentPending(PaymentStatus status) { return "Payment is " + status.getLabel() + ". You can pay later from Make payment."; }
    public String confirmCashOnDelivery(PaymentStatus status) { return "Cash on delivery selected. Payment remains " + status.getLabel() + " until staff records cash at handover."; }
    public Order makePayment(int orderId) { return ownedOrder(orderId); }
    public List<Order> listCustomerOrders() { return orders.findOrdersForCustomer(currentCustomer().getId()); }
    public Order ownedOrder(int orderId) {
        return orders.findOrderForCustomer(currentCustomer().getId(), orderId)
                .orElseThrow(() -> new ValidationException("Order not found."));
    }

    private Order newDraft() {
        LocalDateTime now = LocalDateTime.now();
        return new Order(0, currentCustomer(), now, OrderStatus.PENDING, PaymentStatus.UNPAID,
                BigDecimal.ZERO, null, null, now, now.plusDays(2), null, false, null, 0);
    }
    static Customer currentCustomer() {
        User user = AppSession.getInstance().getCurrentUser();
        if (user == null || user.getRole() != Role.CUSTOMER)
            throw new ValidationException("Sign in with a customer account first.");
        return (Customer) user;
    }
    public record OrderSummary(List<OrderItem> items, BigDecimal bill) { }
}
