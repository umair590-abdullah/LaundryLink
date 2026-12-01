package com.laundrylink.bl.model;

public enum PaymentMethod {
    CASH, CARD, BANK_TRANSFER, EASYPAISA;
    public String getLabel() { return this == EASYPAISA ? "Easypaisa" : name().replace('_', ' '); }
}
