package com.laundrylink.bl.notification;

import com.laundrylink.bl.model.Customer;
import com.laundrylink.bl.model.OrderStatus;

/** Fake email service used in local demos; it prints rather than sending email. */
public class EmailNotification implements NotificationService {
    @Override public String sendVerificationEmail(Customer customer) { return print("Verification email for " + customer.getEmail() + " (demo only). Open the app to verify this account."); }
    @Override public String sendOrderNotification(Customer customer, OrderStatus status) { return print("Order update for " + customer.getName() + ": " + status.getLabel() + " (demo email)."); }
    @Override public String sendStatusUpdate(Customer customer, OrderStatus status) { return sendOrderNotification(customer, status); }
    @Override public String sendSMS(Customer customer, String message) { return print("Demo SMS to " + customer.getPhone() + ": " + message); }
    private String print(String message) { System.out.println(message); return message; }
}
