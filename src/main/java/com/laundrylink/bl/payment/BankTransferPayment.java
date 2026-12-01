package com.laundrylink.bl.payment;

import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.PaymentStatus;
import java.util.UUID;

/** Fake bank transfer processor; no bank connection is made. */
public class BankTransferPayment implements PaymentProcessor {
    @Override public String validateDetails(PaymentDetails details) {
        return details.iban() != null && details.iban().trim().replace(" ", "").toUpperCase().matches("PK\\d{2}[A-Z0-9]{20}")
                ? null : "Enter a Pakistan IBAN-like number (PK, two digits, then 20 letters or digits).";
    }
    @Override public String paymentReference(PaymentDetails details) { return details.iban() == null ? "" : details.iban().trim().replace(" ", "").toUpperCase(); }
    @Override public PaymentResult processPayment(PaymentRequest request) {
        if (request.amount() == null || request.amount().signum() <= 0) throw new ValidationException("Payment amount must be greater than zero.");
        if (request.paymentDetails() == null || request.paymentDetails().isBlank()) throw new ValidationException("Enter the bank transfer reference.");
        return new PaymentResult(true, "BANK-" + UUID.randomUUID(), "Demo bank transfer recorded.", PaymentStatus.PAID);
    }
    @Override public boolean verifyTransaction(String transactionId) { return transactionId != null && transactionId.startsWith("BANK-"); }
}
