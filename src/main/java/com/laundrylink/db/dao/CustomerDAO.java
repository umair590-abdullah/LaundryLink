package com.laundrylink.db.dao;

import com.laundrylink.bl.model.Customer;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

/** JDBC repository for customer records and customer login lookup. */
public class CustomerDAO extends AbstractUserDao<Customer> {
    @Override protected String tableName() { return "customers"; }
    @Override protected String entityName() { return "customer"; }
    @Override protected void addUserValues(LinkedHashMap<String, Object> v, Customer c) {
        v.put("cnic", c.getCnic()); v.put("account_status", c.getAccountStatus()); v.put("registration_date", c.getRegistrationDate());
        v.put("email_verified", c.isEmailVerified()); v.put("is_locked", c.isLocked()); v.put("locked_by_user", c.getLockedByUser());
    }
    @Override protected Customer createUser(ResultSet r) throws SQLException {
        java.sql.Date registered = r.getDate("registration_date");
        return new Customer(r.getInt("id"), r.getString("name"), r.getString("phone"), r.getString("email"),
                r.getString("password_hash"), r.getString("password_salt"), r.getString("account_status"), r.getString("cnic"),
                registered == null ? null : registered.toLocalDate(), r.getBoolean("email_verified"), r.getBoolean("is_locked"), r.getString("locked_by_user"));
    }
    public java.util.List<Customer> findByNameOrPhone(String query) {
        String like = "%" + query.trim() + "%";
        return queryMany("SELECT * FROM customers WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY name", java.util.List.of(like, like, like));
    }
}
