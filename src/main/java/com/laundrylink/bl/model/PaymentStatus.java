package com.laundrylink.bl.model;

public enum PaymentStatus {
    UNPAID("Unpaid"), PENDING_CASH("Pending (cash)"), PAID("Paid"), REFUND_PENDING("Refund pending"), REFUNDED("Refunded");
    private final String label;
    PaymentStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
    public String getStorageValue() { return this == PENDING_CASH ? "PendingCash" : this == REFUND_PENDING ? "RefundPending" : label; }
    @Override public String toString() { return label; }
}
