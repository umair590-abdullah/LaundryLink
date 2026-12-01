package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Refund request linked to the original payment. */
public class Refund implements IdentifiedEntity {
    private int id;
    private BigDecimal amount;
    private RefundStatus status;
    private LocalDateTime refundDate;
    private String reason;
    private Payment payment;
    private String paymentMethod;
    private int paymentId;
    public Refund(int id, BigDecimal amount, RefundStatus status, LocalDateTime refundDate, String reason, Payment payment, String paymentMethod) {
        this.id=id; setAmount(amount); this.status=status; this.refundDate=refundDate; this.reason=reason; this.payment=payment; this.paymentMethod=paymentMethod;
        this.paymentId = payment == null ? 0 : payment.getId();
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id=id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { if (amount == null || amount.signum() < 0) throw new ValidationException("Refund amount cannot be negative."); this.amount=amount; }
    public RefundStatus getStatus() { return status; }
    public void setStatus(RefundStatus status) { this.status=status; }
    public LocalDateTime getRefundDate() { return refundDate; }
    public void setRefundDate(LocalDateTime refundDate) { this.refundDate=refundDate; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason=reason; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment=payment; }
    public int getPaymentId() { return payment == null ? paymentId : payment.getId(); }
    public void setPaymentId(int paymentId) { this.paymentId=paymentId; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod=paymentMethod; }
}
