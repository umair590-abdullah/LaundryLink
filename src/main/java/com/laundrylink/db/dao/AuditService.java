package com.laundrylink.db.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Pure Fabrication: keeps audit writing reusable and inside the caller's transaction. */
public class AuditService {
    public void recordAdminAction(Connection connection, int adminId, String action,
                                  String entityType, int entityId, String details) throws SQLException {
        String sql = "INSERT INTO audit_logs(action,entity_type,entity_id,timestamp,details,performed_by_user_id,performed_by_role,admin_id) VALUES(?,?,?,NOW(),?,?,'ADMIN',?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, action);
            statement.setString(2, entityType);
            statement.setInt(3, entityId);
            statement.setString(4, details);
            statement.setInt(5, adminId);
            statement.setInt(6, adminId);
            statement.executeUpdate();
        }
    }
}
