package com.laundrylink.bl.payment;

import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.PaymentStatus;
import java.util.UUID;

/** Fake Easypaisa processor; no mobile wallet connection is made. */
public class EasypaisaPayment implements PaymentProcessor {
    @Override public String validateDetails(PaymentDetails details) {
        return digits(details.phone()).matches("03\\d{9}") ? null : "Enter a Pakistani Easypaisa phone number such as 03001234567.";
    }
    @Override public String paymentReference(PaymentDetails details) { return digits(details.phone()); }
    private static String digits(String value) { return value == null ? "" : value.replaceAll("\\D", ""); }
    @Override public PaymentResult processPayment(PaymentRequest request) {
        if (request.amount() == null || request.amount().signum() <= 0) throw new ValidationException("Payment amount must be greater than zero.");
        String phone = request.paymentDetails() == null ? "" : request.paymentDetails().replaceAll("\\D", "");
        if (!phone.matches("^03\\d{9}$")) throw new ValidationException("Enter a valid Easypaisa mobile number.");
        return new PaymentResult(true, "EASYPAISA-" + UUID.randomUUID(), "Demo Easypaisa payment approved.", PaymentStatus.PAID);
    }
    @Override public boolean verifyTransaction(String transactionId) { return transactionId != null && transactionId.startsWith("EASYPAISA-"); }
}
