package com.laundrylink.bl.payment;

import com.laundrylink.bl.model.PaymentMethod;
import java.math.BigDecimal;

/** Input passed to any fake payment provider. Payment details are never persisted. */
public record PaymentRequest(PaymentMethod method, BigDecimal amount, String paymentDetails) { }
