package com.laundrylink.db.dao;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Order;
import com.laundrylink.bl.model.PaymentMethod;
import com.laundrylink.bl.model.PaymentStatus;
import com.laundrylink.bl.payment.PaymentResult;
import com.laundrylink.db.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

/** Transactional, customer-scoped payment records; never stores card or wallet details. */
public class CustomerPaymentDAO {
    private final CustomerOrderDAO orders = new CustomerOrderDAO();

    public Optional<Order> findOwnedOrder(int customerId, int orderId) {
        return orders.findOrderForCustomer(customerId, orderId);
    }

    public PaymentStatus recordSuccessfulPayment(int customerId, int orderId, PaymentMethod method, PaymentResult result) {
        try (Connection connection = DatabaseConnection.getInstance().openConnection()) {
            connection.setAutoCommit(false);
            try {
                String select = "SELECT total_amount,payment_status FROM orders WHERE id=? AND customer_id=? FOR UPDATE";
                java.math.BigDecimal amount;
                String currentStatus;
                try (PreparedStatement statement = connection.prepareStatement(select)) {
                    statement.setInt(1, orderId); statement.setInt(2, customerId);
                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) throw new SQLException("Order was not found for this customer.");
                        amount = row.getBigDecimal("total_amount"); currentStatus = row.getString("payment_status");
                    }
                }
                if ("Paid".equals(currentStatus) || "Refunded".equals(currentStatus)) {
                    connection.rollback();
                    throw new DatabaseException("This order is already paid. No second payment was recorded.", null);
                }
                LocalDateTime date = result.status() == PaymentStatus.PENDING_CASH ? null : LocalDateTime.now();
                String existingPaymentSql = "SELECT id FROM payments WHERE order_id=? FOR UPDATE";
                Integer existingId = null;
                try (PreparedStatement statement = connection.prepareStatement(existingPaymentSql)) {
                    statement.setInt(1, orderId);
                    try (ResultSet row = statement.executeQuery()) { if (row.next()) existingId = row.getInt(1); }
                }
                if (existingId == null) {
                    String insert = "INSERT INTO payments (order_id,customer_id,amount,payment_method,payment_status,transaction_id,payment_date) VALUES (?,?,?,?,?,?,?)";
                    try (PreparedStatement statement = connection.prepareStatement(insert)) {
                        statement.setInt(1, orderId); statement.setInt(2, customerId); statement.setBigDecimal(3, amount);
                        statement.setString(4, method.name()); statement.setString(5, result.status().getStorageValue());
                        statement.setString(6, result.transactionId()); statement.setObject(7, date); statement.executeUpdate();
                    }
                } else {
                    String update = "UPDATE payments SET amount=?,payment_method=?,payment_status=?,transaction_id=?,payment_date=? WHERE id=? AND customer_id=?";
                    try (PreparedStatement statement = connection.prepareStatement(update)) {
                        statement.setBigDecimal(1, amount); statement.setString(2, method.name());
                        statement.setString(3, result.status().getStorageValue()); statement.setString(4, result.transactionId());
                        statement.setObject(5, date); statement.setInt(6, existingId); statement.setInt(7, customerId);
                        if (statement.executeUpdate() != 1) throw new SQLException("Payment ownership check failed.");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement("UPDATE orders SET payment_status=?,last_updated=? WHERE id=? AND customer_id=?")) {
                    statement.setString(1, result.status().getStorageValue()); statement.setObject(2, LocalDateTime.now());
                    statement.setInt(3, orderId); statement.setInt(4, customerId);
                    if (statement.executeUpdate() != 1) throw new SQLException("Order ownership check failed.");
                }
                connection.commit();
                return result.status();
            } catch (RuntimeException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw exception;
            } catch (SQLException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw new DatabaseException("Payment could not be recorded. The order remains unpaid. " + exception.getMessage(), exception);
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Payment could not be recorded. The order remains unpaid. " + exception.getMessage(), exception);
        }
    }

    /** Pay later and cash-on-delivery are explicit unpaid choices, not payment records. */
    public void deferPayment(int customerId, int orderId) {
        try (Connection connection = DatabaseConnection.getInstance().openConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement order = connection.prepareStatement("UPDATE orders SET payment_status='Unpaid',last_updated=? WHERE id=? AND customer_id=? AND payment_status NOT IN ('Paid','Refunded')")) {
                    order.setObject(1, LocalDateTime.now()); order.setInt(2, orderId); order.setInt(3, customerId);
                    if (order.executeUpdate() != 1) throw new SQLException("Order was not found or was already paid.");
                }
                try (PreparedStatement payment = connection.prepareStatement("UPDATE payments SET payment_status='Unpaid',transaction_id=NULL,payment_date=NULL WHERE order_id=? AND customer_id=? AND payment_status='PendingCash'")) {
                    payment.setInt(1, orderId); payment.setInt(2, customerId); payment.executeUpdate();
                }
                connection.commit();
            } catch (RuntimeException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw exception;
            } catch (SQLException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw new DatabaseException("Could not save your payment choice. " + exception.getMessage(), exception);
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Could not save your payment choice. " + exception.getMessage(), exception);
        }
    }
}
