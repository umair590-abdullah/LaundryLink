package com.laundrylink.bl.model;

import com.laundrylink.bl.exception.ValidationException;

/** Abstract parent for the three account types in the class diagram. */
public abstract class User implements IdentifiedEntity {
    private int id;
    private String name;
    private String phone;
    private String email;
    private String passwordHash;
    private String passwordSalt;
    private boolean loggedIn;

    protected User(int id, String name, String phone, String email, String passwordHash, String passwordSalt) {
        this.id = id;
        setName(name);
        setPhone(phone);
        setEmail(email);
        setPasswordCredential(passwordHash, passwordSalt);
    }

    @Override public int getId() { return id; }
    @Override public void setId(int id) { if (id < 0) throw new ValidationException("User id cannot be negative."); this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = required(name, "Name"); }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = required(phone, "Phone"); }
    public String getEmail() { return email; }
    public void setEmail(String email) {
        String value = required(email, "Email");
        if (!value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new ValidationException("Enter a valid email address.");
        this.email = value.toLowerCase();
    }
    public String getPasswordHash() { return passwordHash; }
    public String getPasswordSalt() { return passwordSalt; }
    public void setPasswordCredential(String passwordHash, String passwordSalt) {
        this.passwordHash = required(passwordHash, "Password hash");
        this.passwordSalt = required(passwordSalt, "Password salt");
    }
    public boolean isLoggedIn() { return loggedIn; }
    public void login() { loggedIn = true; }
    public void logout() { loggedIn = false; }

    /** Each subclass supplies its role; dashboards use that role through the parent type. */
    public abstract Role getRole();
    public abstract boolean isAllowedToLogin();
    public abstract String getLoginBlockedMessage();

    private static String required(String value, String label) {
        if (value == null || value.isBlank()) throw new ValidationException(label + " is required.");
        return value.trim();
    }
}
