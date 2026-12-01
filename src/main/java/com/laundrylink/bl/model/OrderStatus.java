package com.laundrylink.bl.model;

public enum OrderStatus {
    PENDING("Pending"), RECEIVED("Received"), PROCESSING("Processing"), READY("Ready"), COMPLETED("Completed"), CANCELLED("Cancelled");
    private final String label;
    OrderStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
    @Override public String toString() { return label; }
}

