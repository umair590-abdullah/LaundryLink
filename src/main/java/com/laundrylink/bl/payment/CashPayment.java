package com.laundrylink.bl.payment;

import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.PaymentStatus;
import java.util.UUID;

/** Cash is recorded as pending until staff receives it at handover. */
public class CashPayment implements PaymentProcessor {
    @Override public String validateDetails(PaymentDetails details) { return null; }
    @Override public String paymentReference(PaymentDetails details) { return ""; }
    @Override public PaymentResult processPayment(PaymentRequest request) {
        if (request.amount() == null || request.amount().signum() <= 0) throw new ValidationException("Payment amount must be greater than zero.");
        return new PaymentResult(true, "CASH-" + UUID.randomUUID(), "Pay cash at pickup or delivery.", PaymentStatus.PENDING_CASH);
    }
    @Override public boolean verifyTransaction(String transactionId) { return transactionId != null && transactionId.startsWith("CASH-"); }
}
