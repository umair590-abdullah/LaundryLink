package com.laundrylink.db.dao;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.db.config.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Atomically cancels an owned order and, when needed, creates a refund request. */
public class CustomerCancellationDAO {
    public enum Outcome { CANCELLED_PAID, CANCELLED_UNPAID, NOT_FOUND, NOT_ALLOWED }

    public Outcome cancelOrder(int customerId, int orderId) {
        try (Connection connection = DatabaseConnection.getInstance().openConnection()) {
            connection.setAutoCommit(false);
            try {
                String lockSql = "SELECT order_status,payment_status FROM orders WHERE id=? AND customer_id=? FOR UPDATE";
                String orderStatus;
                String paymentStatus;
                try (PreparedStatement statement = connection.prepareStatement(lockSql)) {
                    statement.setInt(1, orderId); statement.setInt(2, customerId);
                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) { connection.rollback(); return Outcome.NOT_FOUND; }
                        orderStatus = row.getString("order_status");
                        paymentStatus = row.getString("payment_status");
                    }
                }
                if (!orderStatus.equals("Pending") && !orderStatus.equals("Received")) {
                    connection.rollback(); return Outcome.NOT_ALLOWED;
                }
                LocalDateTime now = LocalDateTime.now();
                boolean wasPaid = "Paid".equals(paymentStatus);
                String nextPaymentStatus = wasPaid ? "RefundPending" : "Unpaid";
                try (PreparedStatement statement = connection.prepareStatement("UPDATE orders SET order_status='Cancelled', payment_status=?, cancellation_date=?, last_updated=? WHERE id=? AND customer_id=?")) {
                    statement.setString(1, nextPaymentStatus); statement.setObject(2, now); statement.setObject(3, now);
                    statement.setInt(4, orderId); statement.setInt(5, customerId);
                    if (statement.executeUpdate() != 1) throw new SQLException("Order ownership changed while it was being cancelled.");
                }
                if (wasPaid) {
                    String paymentSql = "SELECT id,amount,payment_method FROM payments WHERE order_id=? AND customer_id=? AND payment_status='Paid' FOR UPDATE";
                    try (PreparedStatement statement = connection.prepareStatement(paymentSql)) {
                        statement.setInt(1, orderId); statement.setInt(2, customerId);
                        try (ResultSet payment = statement.executeQuery()) {
                            if (!payment.next()) throw new SQLException("The paid order did not have a matching payment record.");
                            int paymentId = payment.getInt("id");
                            BigDecimal amount = payment.getBigDecimal("amount");
                            String method = payment.getString("payment_method");
                            try (PreparedStatement refund = connection.prepareStatement("INSERT INTO refunds (payment_id,amount,refund_status,refund_date,reason,payment_method) VALUES (?,?,?,?,?,?)")) {
                                refund.setInt(1, paymentId); refund.setBigDecimal(2, amount); refund.setString(3, "PENDING");
                                refund.setObject(4, now); refund.setString(5, "Customer cancelled before processing."); refund.setString(6, method);
                                refund.executeUpdate();
                            }
                            try (PreparedStatement updatePayment = connection.prepareStatement("UPDATE payments SET payment_status='RefundPending' WHERE id=?")) {
                                updatePayment.setInt(1, paymentId); updatePayment.executeUpdate();
                            }
                        }
                    }
                } else if ("PendingCash".equals(paymentStatus)) {
                    try (PreparedStatement statement = connection.prepareStatement("UPDATE payments SET payment_status='Unpaid',transaction_id=NULL,payment_date=NULL WHERE order_id=? AND customer_id=?")) {
                        statement.setInt(1, orderId); statement.setInt(2, customerId); statement.executeUpdate();
                    }
                }
                connection.commit();
                return wasPaid ? Outcome.CANCELLED_PAID : Outcome.CANCELLED_UNPAID;
            } catch (RuntimeException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw exception;
            } catch (SQLException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw new DatabaseException("Cancellation failed. The order was left unchanged. " + exception.getMessage(), exception);
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Cancellation failed. The order was left unchanged. " + exception.getMessage(), exception);
        }
    }
}
