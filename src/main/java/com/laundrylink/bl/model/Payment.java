package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Payment record associated with one order. */
public class Payment implements IdentifiedEntity {
    private int id;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private String transactionId;
    private LocalDateTime paymentDate;
    private Order order;
    private Customer customer;
    private int orderId;
    private int customerId;
    public Payment(int id, BigDecimal amount, PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                   String transactionId, LocalDateTime paymentDate, Order order, Customer customer) {
        this.id = id; setAmount(amount); this.paymentMethod = paymentMethod; this.paymentStatus = paymentStatus;
        this.transactionId = transactionId; this.paymentDate = paymentDate; this.order = order; this.customer = customer;
        this.orderId = order == null ? 0 : order.getId(); this.customerId = customer == null ? 0 : customer.getId();
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { if (amount == null || amount.signum() < 0) throw new ValidationException("Payment amount cannot be negative."); this.amount = amount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public int getOrderId() { return order == null ? orderId : order.getId(); }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public int getCustomerId() { return customer == null ? customerId : customer.getId(); }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    /** Information Expert: payment state tells whether another payment must be blocked. */
    public boolean isAlreadyPaid() { return paymentStatus == PaymentStatus.PAID || paymentStatus == PaymentStatus.REFUNDED; }
}
