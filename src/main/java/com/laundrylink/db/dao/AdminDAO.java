package com.laundrylink.db.dao;

import com.laundrylink.bl.model.Admin;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

/** JDBC repository for owner/admin accounts. */
public class AdminDAO extends AbstractUserDao<Admin> {
    @Override protected String tableName() { return "admins"; }
    @Override protected String entityName() { return "administrator"; }
    @Override protected void addUserValues(LinkedHashMap<String, Object> v, Admin a) { v.put("role", a.getRoleName()); }
    @Override protected Admin createUser(ResultSet r) throws SQLException {
        return new Admin(r.getInt("id"), r.getString("name"), r.getString("phone"), r.getString("email"),
                r.getString("password_hash"), r.getString("password_salt"), r.getString("role"));
    }
}
