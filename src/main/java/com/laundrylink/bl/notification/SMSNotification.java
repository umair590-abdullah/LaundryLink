package com.laundrylink.bl.notification;

import com.laundrylink.bl.model.Customer;
import com.laundrylink.bl.model.OrderStatus;

/** Fake SMS service used in local demos; it prints rather than sending SMS. */
public class SMSNotification implements NotificationService {
    @Override public String sendVerificationEmail(Customer customer) { return print("Demo SMS verification notice sent to " + customer.getPhone() + "."); }
    @Override public String sendOrderNotification(Customer customer, OrderStatus status) { return print("Demo SMS order update for " + customer.getPhone() + ": " + status.getLabel() + "."); }
    @Override public String sendStatusUpdate(Customer customer, OrderStatus status) { return sendOrderNotification(customer, status); }
    @Override public String sendSMS(Customer customer, String message) { return print("Demo SMS to " + customer.getPhone() + ": " + message); }
    private String print(String message) { System.out.println(message); return message; }
}
