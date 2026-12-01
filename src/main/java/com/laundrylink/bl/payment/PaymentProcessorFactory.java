package com.laundrylink.bl.payment;

import com.laundrylink.bl.exception.ValidationException;
import com.laundrylink.bl.model.PaymentMethod;
import com.laundrylink.db.config.DatabaseConnection;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/** GoF Factory: an EnumMap replaces payment-method if/else chains. */
public final class PaymentProcessorFactory {
    private static final Map<PaymentMethod, PaymentProcessor> PROCESSORS = new EnumMap<>(PaymentMethod.class);
    static {
        PROCESSORS.put(PaymentMethod.CASH, new CashPayment());
        PROCESSORS.put(PaymentMethod.CARD, new StripePayment());
        PROCESSORS.put(PaymentMethod.BANK_TRANSFER, new BankTransferPayment());
        PROCESSORS.put(PaymentMethod.EASYPAISA, new EasypaisaPayment());
    }
    private PaymentProcessorFactory() { }
    public static PaymentProcessor getProcessor(PaymentMethod method) {
        return Optional.ofNullable(method)
                .filter(DatabaseConnection.getInstance()::isPaymentMethodAvailable)
                .map(PROCESSORS::get)
                .orElseThrow(() -> new ValidationException("Unsupported or currently unavailable payment method."));
    }
}
