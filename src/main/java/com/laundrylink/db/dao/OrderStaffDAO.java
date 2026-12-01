package com.laundrylink.db.dao;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.db.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** DAO for the many-to-many Order/Staff association table. */
public class OrderStaffDAO {
    public void assign(int orderId, int staffId) {
        String sql = "INSERT IGNORE INTO order_staff (order_id, staff_id) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getInstance().openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            statement.setInt(2, staffId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Could not assign staff member to the order. " + exception.getMessage(), exception);
        }
    }
    public void unassign(int orderId, int staffId) {
        String sql = "DELETE FROM order_staff WHERE order_id = ? AND staff_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            statement.setInt(2, staffId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Could not remove the staff assignment. " + exception.getMessage(), exception);
        }
    }
}
