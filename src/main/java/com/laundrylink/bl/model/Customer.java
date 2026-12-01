package com.laundrylink.bl.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Customer account; its history is held through order and feedback associations. */
public class Customer extends User {
    private String accountStatus;
    private String cnic;
    private LocalDate registrationDate;
    private boolean emailVerified;
    private boolean locked;
    private String lockedByUser;
    private final List<Order> orders = new ArrayList<>();
    private final List<Feedback> feedbacks = new ArrayList<>();

    public Customer(int id, String name, String phone, String email, String passwordHash, String passwordSalt,
                    String accountStatus, String cnic, LocalDate registrationDate, boolean emailVerified,
                    boolean locked, String lockedByUser) {
        super(id, name, phone, email, passwordHash, passwordSalt);
        this.accountStatus = accountStatus;
        this.cnic = cnic;
        this.registrationDate = registrationDate;
        this.emailVerified = emailVerified;
        this.locked = locked;
        this.lockedByUser = lockedByUser;
    }

    @Override public Role getRole() { return Role.CUSTOMER; }
    @Override public boolean isAllowedToLogin() { return canLogIn(); }
    @Override public String getLoginBlockedMessage() {
        return "Pending verification".equalsIgnoreCase(accountStatus)
                ? "Please verify your email before signing in."
                : "This customer account is inactive.";
    }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
    public String getCnic() { return cnic; }
    public void setCnic(String cnic) { this.cnic = cnic; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
    public boolean isLocked() { return locked; }
    public String getLockedByUser() { return lockedByUser; }
    public void lock(String user) { locked = true; lockedByUser = user; }
    public void unlock() { locked = false; lockedByUser = null; }
    public boolean canLogIn() { return "Active".equalsIgnoreCase(accountStatus) && emailVerified; }
    public void activateAfterVerification() { emailVerified = true; accountStatus = "Active"; }
    public void addOrder(Order order) { if (order != null && !orders.contains(order)) orders.add(order); }
    public void addFeedback(Feedback feedback) { if (feedback != null && !feedbacks.contains(feedback)) feedbacks.add(feedback); }
    public List<Order> getOrders() { return Collections.unmodifiableList(orders); }
    public List<Feedback> getFeedbacks() { return Collections.unmodifiableList(feedbacks); }
}
