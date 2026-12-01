package com.laundrylink.bl.notification;

import com.laundrylink.bl.model.Customer;
import com.laundrylink.bl.model.OrderStatus;

/** Protected Variations for the app's message channels. */
public interface NotificationService {
    String sendVerificationEmail(Customer customer);
    String sendOrderNotification(Customer customer, OrderStatus status);
    String sendStatusUpdate(Customer customer, OrderStatus status);
    String sendSMS(Customer customer, String message);
}
