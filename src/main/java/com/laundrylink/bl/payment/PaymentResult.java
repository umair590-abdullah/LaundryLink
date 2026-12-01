package com.laundrylink.bl.payment;

import com.laundrylink.bl.model.PaymentStatus;

/** Result returned by a payment provider implementation. */
public record PaymentResult(boolean success, String transactionId, String message, PaymentStatus status) { }
