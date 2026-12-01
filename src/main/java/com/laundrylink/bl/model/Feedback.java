package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;
import java.time.LocalDateTime;

/** A customer reaction and comment for one completed order. */
public class Feedback implements IdentifiedEntity {
    private int id;
    private Reaction reaction;
    private String comments;
    private LocalDateTime submissionDate;
    private Customer customer;
    private Order order;
    private int customerId;
    private int orderId;
    public Feedback(int id, Reaction reaction, String comments, LocalDateTime submissionDate, Customer customer, Order order) {
        this.id=id; setReaction(reaction); setComments(comments); this.submissionDate=submissionDate; this.customer=customer; this.order=order;
        this.customerId = customer == null ? 0 : customer.getId(); this.orderId = order == null ? 0 : order.getId();
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id=id; }
    public Reaction getReaction() { return reaction; }
    public void setReaction(Reaction reaction) { if (reaction == null) throw new ValidationException("Choose a reaction."); this.reaction=reaction; }
    public String getComments() { return comments; }
    public void setComments(String comments) {
        String text=comments == null ? "" : comments.trim();
        if (text.length() > 500) throw new ValidationException("Feedback must be 500 characters or fewer.");
        this.comments=text;
    }
    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate=submissionDate; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer=customer; }
    public int getCustomerId() { return customer == null ? customerId : customer.getId(); }
    public void setCustomerId(int customerId) { this.customerId=customerId; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order=order; }
    public int getOrderId() { return order == null ? orderId : order.getId(); }
    public void setOrderId(int orderId) { this.orderId=orderId; }
    public boolean checkCompletedOrder() { return order != null && order.getOrderStatus() == OrderStatus.COMPLETED; }
    public boolean validateFeedback() { return reaction != null && comments != null && comments.length() <= 500; }
}
