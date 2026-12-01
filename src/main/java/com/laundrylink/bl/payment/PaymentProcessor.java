package com.laundrylink.bl.payment;

/** Protected Variations: each payment method uses the same operations. */
public interface PaymentProcessor {
    /** Returns a validation message, or null when these UI fields are valid. */
    String validateDetails(PaymentDetails details);
    /** Returns the non-secret demo value passed to the fake provider. */
    String paymentReference(PaymentDetails details);
    PaymentResult processPayment(PaymentRequest request);
    boolean verifyTransaction(String transactionId);
}
