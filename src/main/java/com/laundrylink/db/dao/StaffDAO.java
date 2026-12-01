package com.laundrylink.db.dao;

import com.laundrylink.bl.model.Staff;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

/** JDBC repository for staff accounts. */
public class StaffDAO extends AbstractUserDao<Staff> {
    @Override protected String tableName() { return "staff"; }
    @Override protected String entityName() { return "staff member"; }
    @Override protected void addUserValues(LinkedHashMap<String, Object> v, Staff s) { v.put("role", s.getRoleName()); v.put("employment_status", s.getEmploymentStatus()); }
    @Override protected Staff createUser(ResultSet r) throws SQLException {
        return new Staff(r.getInt("id"), r.getString("name"), r.getString("phone"), r.getString("email"),
                r.getString("password_hash"), r.getString("password_salt"), r.getString("role"), r.getString("employment_status"));
    }
}
