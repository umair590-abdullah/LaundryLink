package com.laundrylink.db.dao;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Customer;
import com.laundrylink.db.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Database operations used only by customer registration and verification. */
public class CustomerRegistrationDAO {
    private final CustomerDAO customers = new CustomerDAO();

    public boolean emailOrPhoneIsUsed(String email, String phone) {
        String sql = "SELECT COUNT(*) FROM customers WHERE email = ? OR phone = ?";
        try (Connection connection = DatabaseConnection.getInstance().openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, phone);
            try (var rows = statement.executeQuery()) { return rows.next() && rows.getInt(1) > 0; }
        } catch (SQLException exception) {
            throw new DatabaseException("Could not check customer details. " + exception.getMessage(), exception);
        }
    }

    public Customer register(Customer customer) { return customers.save(customer); }

    /** A demo verification link only works in the running app session. */
    public boolean activatePendingAccount(String email) {
        String sql = "UPDATE customers SET account_status='Active', email_verified=TRUE WHERE email=? AND account_status='Pending verification'";
        try (Connection connection = DatabaseConnection.getInstance().openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new DatabaseException("Could not verify the customer account. " + exception.getMessage(), exception);
        }
    }
}
