package com.laundrylink.db.dao;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.Feedback;
import com.laundrylink.db.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Saves feedback only when the completed order belongs to that customer. */
public class CustomerFeedbackDAO {
    public void submitForCompletedOrder(int customerId, Feedback feedback) {
        String sql = "INSERT INTO feedback (customer_id,order_id,reaction,comments,submission_date) " +
                "SELECT ?,o.id,?,?,? FROM orders o WHERE o.id=? AND o.customer_id=? AND o.order_status='Completed' " +
                "AND NOT EXISTS (SELECT 1 FROM feedback f WHERE f.order_id=o.id)";
        try (Connection connection = DatabaseConnection.getInstance().openConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, customerId); statement.setString(2, feedback.getReaction().name());
                statement.setString(3, feedback.getComments()); statement.setObject(4, feedback.getSubmissionDate());
                statement.setInt(5, feedback.getOrderId()); statement.setInt(6, customerId);
                if (statement.executeUpdate() != 1) {
                    connection.rollback();
                    throw new DatabaseException("Feedback was not saved. Choose a completed order that has not already received feedback.", null);
                }
                connection.commit();
            } catch (DatabaseException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw exception;
            } catch (RuntimeException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw exception;
            } catch (SQLException exception) {
                try { connection.rollback(); } catch (SQLException rollbackError) { exception.addSuppressed(rollbackError); }
                throw new DatabaseException("Feedback submission failed. " + exception.getMessage(), exception);
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Feedback submission failed. " + exception.getMessage(), exception);
        }
    }
}
