package com.laundrylink.bl.payment;

import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.PaymentStatus;
import java.util.UUID;

/** Fake card processor for classroom demos; it never contacts Stripe. */
public class StripePayment implements PaymentProcessor {
    @Override public String validateDetails(PaymentDetails details) {
        String number = digits(details.cardNumber());
        if (!number.matches("\\d{16}")) return "Card number must contain exactly 16 digits.";
        if (!validExpiry(details.expiry())) return "Enter a valid expiry date in MM/YY or MM/YYYY format that has not passed.";
        if (details.cvv() == null || !details.cvv().trim().matches("\\d{3,4}")) return "CVV must contain 3 or 4 digits.";
        return null;
    }
    @Override public String paymentReference(PaymentDetails details) { return digits(details.cardNumber()); }
    private static String digits(String value) { return value == null ? "" : value.replaceAll("\\D", ""); }
    private static boolean validExpiry(String value) {
        if (value == null || !value.trim().matches("(0[1-9]|1[0-2])/(\\d{2}|\\d{4})")) return false;
        String[] parts = value.trim().split("/"); int year = Integer.parseInt(parts[1]);
        if (parts[1].length() == 2) year += 2000;
        try { return !java.time.YearMonth.of(year, Integer.parseInt(parts[0])).isBefore(java.time.YearMonth.now()); }
        catch (java.time.DateTimeException exception) { return false; }
    }
    @Override public PaymentResult processPayment(PaymentRequest request) {
        if (request.amount() == null || request.amount().signum() <= 0) throw new ValidationException("Payment amount must be greater than zero.");
        String digits = request.paymentDetails() == null ? "" : request.paymentDetails().replaceAll("\\D", "");
        if (digits.length() < 12 || digits.length() > 19) throw new ValidationException("Enter a card number with 12 to 19 digits.");
        if (digits.endsWith("0000")) return new PaymentResult(false, null, "Card payment was declined. Try another method.", PaymentStatus.UNPAID);
        if (digits.endsWith("9999")) return new PaymentResult(false, null, "The demo card gateway is unavailable. Please retry later.", PaymentStatus.UNPAID);
        return new PaymentResult(true, "CARD-" + UUID.randomUUID(), "Demo card payment approved.", PaymentStatus.PAID);
    }
    @Override public boolean verifyTransaction(String transactionId) { return transactionId != null && transactionId.startsWith("CARD-"); }
}
