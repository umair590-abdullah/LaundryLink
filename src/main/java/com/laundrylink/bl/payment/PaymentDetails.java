package com.laundrylink.bl.payment;

/** Temporary form values. Controllers/providers never persist these fields. */
public record PaymentDetails(String cardNumber, String expiry, String cvv, String phone, String iban) { }
