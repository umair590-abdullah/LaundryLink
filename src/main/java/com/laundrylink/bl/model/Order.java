package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Order aggregate: it creates and owns its OrderItems (GRASP Creator). */
public class Order implements IdentifiedEntity {
    private int id;
    private Customer customer;
    private int customerId;
    private LocalDateTime date;
    private OrderStatus orderStatus;
    private PaymentStatus paymentStatus;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private LocalDateTime receivedDate;
    private LocalDateTime completedDate;
    private LocalDateTime lastUpdated;
    private LocalDateTime targetCompletionTime;
    private LocalDateTime cancellationDate;
    private boolean locked;
    private Integer lockedByStaffId;
    private int priority;
    private Payment payment;
    private Feedback feedback;
    private final List<OrderItem> items = new ArrayList<>();
    private final Set<Staff> processingStaff = new LinkedHashSet<>();

    public Order(int id, Customer customer, LocalDateTime date, OrderStatus orderStatus, PaymentStatus paymentStatus,
                 BigDecimal totalAmount, LocalDateTime receivedDate, LocalDateTime completedDate,
                 LocalDateTime lastUpdated, LocalDateTime targetCompletionTime, LocalDateTime cancellationDate,
                 boolean locked, Integer lockedByStaffId, int priority) {
        this.id = id;
        this.customer = customer;
        this.customerId = customer == null ? 0 : customer.getId();
        this.date = date;
        this.orderStatus = orderStatus;
        this.paymentStatus = paymentStatus;
        this.totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
        this.receivedDate = receivedDate;
        this.completedDate = completedDate;
        this.lastUpdated = lastUpdated;
        this.targetCompletionTime = targetCompletionTime;
        this.cancellationDate = cancellationDate;
        this.locked = locked;
        this.lockedByStaffId = lockedByStaffId;
        this.priority = priority;
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public int getCustomerId() { return customer == null ? customerId : customer.getId(); }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public OrderStatus getOrderStatus() { return orderStatus; }
    public void setOrderStatus(OrderStatus orderStatus) { this.orderStatus = orderStatus; touch(); }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; touch(); }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public LocalDateTime getReceivedDate() { return receivedDate; }
    public void setReceivedDate(LocalDateTime receivedDate) { this.receivedDate = receivedDate; }
    public LocalDateTime getCompletedDate() { return completedDate; }
    public void setCompletedDate(LocalDateTime completedDate) { this.completedDate = completedDate; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
    public LocalDateTime getTargetCompletionTime() { return targetCompletionTime; }
    public void setTargetCompletionTime(LocalDateTime targetCompletionTime) { this.targetCompletionTime = targetCompletionTime; }
    public LocalDateTime getCancellationDate() { return cancellationDate; }
    public void setCancellationDate(LocalDateTime cancellationDate) { this.cancellationDate = cancellationDate; }
    public boolean isLocked() { return locked; }
    public Integer getLockedByStaffId() { return lockedByStaffId; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }
    public Feedback getFeedback() { return feedback; }
    public void setFeedback(Feedback feedback) { this.feedback = feedback; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public Set<Staff> getProcessingStaff() { return Collections.unmodifiableSet(processingStaff); }

    /** Creates the child item here so it cannot exist outside its order. */
    public OrderItem addItem(String itemType, int quantity, String specialInstructions,
                             BigDecimal unitPrice, LaundryService preferredService) {
        OrderItem item = new OrderItem(0, this, itemType, quantity, specialInstructions, unitPrice, preferredService);
        items.add(item);
        calculateTotal();
        return item;
    }
    /** Used by the DAO to restore a previously saved composition. */
    public void attachLoadedItem(OrderItem item) {
        if (item != null && !items.contains(item)) { items.add(item); calculateTotal(); }
    }
    public void addProcessingStaff(Staff staff) { if (staff != null) processingStaff.add(staff); }

    /** Information Expert: the order knows all item subtotals. */
    public BigDecimal calculateTotal() {
        totalAmount = items.stream().map(OrderItem::calculateSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalAmount;
    }
    /** Orders can be cancelled only before processing starts. */
    public boolean canBeCancelled() { return orderStatus == OrderStatus.PENDING || orderStatus == OrderStatus.RECEIVED; }
    public String getDisplayId() { return "LL-" + id; }
    public void lockForStaff(int staffId) {
        if (locked && lockedByStaffId != null && lockedByStaffId != staffId) throw new ValidationException("This order is being handled by another staff member.");
        locked = true;
        lockedByStaffId = staffId;
    }
    public void releaseLock() { locked = false; lockedByStaffId = null; }
    private void touch() { lastUpdated = LocalDateTime.now(); }
}
