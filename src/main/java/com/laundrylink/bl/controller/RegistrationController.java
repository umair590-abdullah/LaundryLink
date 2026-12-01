package com.laundrylink.bl.controller;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Customer;
import com.laundrylink.bl.notification.EmailNotification;
import com.laundrylink.bl.util.PasswordHasher;
import com.laundrylink.db.dao.CustomerRegistrationDAO;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** GRASP Controller for UC1. It checks form rules and asks the DAO to save data. */
public class RegistrationController {
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_PATTERN = "^03\\d{9}$";
    private static final String CNIC_PATTERN = "^\\d{13}$";
    private final CustomerRegistrationDAO customers = new CustomerRegistrationDAO();
    private final EmailNotification email = new EmailNotification();
    private final Map<String, String> verificationTokens = new ConcurrentHashMap<>();

    public void clickRegister() { }
    public String displayRegistrationForm() { return "Enter your details to create a customer account."; }
    public String showRegistrationForm() { return displayRegistrationForm(); }
    public String showErrorMessage() { return "Please correct the highlighted information and try again."; }
    public String displayEmailAlreadyRegisteredMessage() { return "An account already uses this email or phone. Use another detail or go to sign in."; }
    public String showSuccessMessageAndVerificationNotice() { return "Account created with status Pending verification. Open the verification link below to activate it."; }

    /** SSD message: submitRegistration(name, phone, email, CNIC, password). */
    public RegistrationResult submitRegistration(String name, String phone, String emailAddress, String cnic,
                                                   String password, String confirmation) {
        String cleanName = safeTrim(name);
        String cleanPhone = safeTrim(phone);
        String cleanEmail = safeTrim(emailAddress).toLowerCase();
        String cleanCnic = safeTrim(cnic);
        String invalid = validate(cleanName, cleanPhone, cleanEmail, cleanCnic, password, confirmation);
        if (invalid != null) return RegistrationResult.failure(invalid, false);
        try {
            if (customers.emailOrPhoneIsUsed(cleanEmail, cleanPhone))
                return RegistrationResult.failure(displayEmailAlreadyRegisteredMessage(), true);
            PasswordHasher.PasswordHash savedPassword = PasswordHasher.hash(password);
            Customer customer = new Customer(0, cleanName, cleanPhone, cleanEmail, savedPassword.hash(), savedPassword.salt(),
                    "Pending verification", cleanCnic, LocalDate.now(), false, false, null);
            customers.register(customer);
            String token = UUID.randomUUID().toString();
            verificationTokens.put(cleanEmail, token);
            String notice = email.sendVerificationEmail(customer);
            String link = createVerificationLink(cleanEmail, token);
            return RegistrationResult.success(customer, notice + "\nDemo verification link: " + link, link, token);
        } catch (DatabaseException exception) {
            String detail = exception.getMessage() == null ? "" : exception.getMessage().toLowerCase();
            if (detail.contains("duplicate") || detail.contains("1062"))
                return RegistrationResult.failure(displayEmailAlreadyRegisteredMessage(), true);
            return RegistrationResult.failure("Database unavailable. Your account was not registered. Start MySQL and try again.", false);
        } catch (RuntimeException exception) {
            return RegistrationResult.failure("Registration could not be completed. Please check your details and try again.", false);
        }
    }

    /** The button simulates opening the fake link in this app; tokens expire on app restart. */
    public RegistrationResult openVerificationLink(String emailAddress, String token) {
        String emailKey = safeTrim(emailAddress).toLowerCase();
        String expected = verificationTokens.get(emailKey);
        if (expected == null || token == null || !java.security.MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8)))
            return RegistrationResult.failure("This verification link is invalid or has expired.", false);
        try {
            if (!customers.activatePendingAccount(emailKey))
                return RegistrationResult.failure("This account is already active or no longer pending verification.", false);
            verificationTokens.remove(emailKey);
            return RegistrationResult.success(null, "Email verified. Your account is now Active and ready to sign in.", null, null);
        } catch (DatabaseException exception) {
            return RegistrationResult.failure("Database unavailable. The account was not verified. Please try again.", false);
        }
    }

    private String createVerificationLink(String emailAddress, String token) {
        return "laundrylink://verify?email=" + URLEncoder.encode(emailAddress, StandardCharsets.UTF_8) + "&token=" + token;
    }

    private String validate(String name, String phone, String email, String cnic, String password, String confirmation) {
        if (name.isBlank() || phone.isBlank() || email.isBlank() || cnic.isBlank() ||
                password == null || password.isBlank() || confirmation == null || confirmation.isBlank())
            return "Fill in every required field.";
        if (name.length() > 120) return "Name must be 120 characters or fewer.";
        if (!email.matches(EMAIL_PATTERN)) return "Enter a valid email address.";
        if (!phone.matches(PHONE_PATTERN)) return "Enter a Pakistani mobile number such as 03001234567.";
        if (!cnic.matches(CNIC_PATTERN)) return "Enter CNIC as exactly 13 digits without spaces or dashes.";
        if (password.length() < 8 || !password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*"))
            return "Password must have at least 8 characters, including a letter and a digit.";
        if (!password.equals(confirmation)) return "The password and confirmation do not match.";
        return null;
    }

    private static String safeTrim(String value) { return value == null ? "" : value.trim(); }

    public record RegistrationResult(boolean success, boolean duplicate, Customer customer, String message,
                                     String verificationLink, String verificationToken) {
        static RegistrationResult success(Customer customer, String message, String link, String token) {
            return new RegistrationResult(true, false, customer, message, link, token);
        }
        static RegistrationResult failure(String message, boolean duplicate) {
            return new RegistrationResult(false, duplicate, null, message, null, null);
        }
    }
}
