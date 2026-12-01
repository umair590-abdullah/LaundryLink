package com.laundrylink.db.dao;

import com.laundrylink.bl.model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Optional;

/** Shared email finder and password-column support for the three user repositories. */
public abstract class AbstractUserDao<T extends User> extends AbstractJdbcDao<T> implements UserRepository<T> {
    protected abstract T createUser(ResultSet row) throws SQLException;
    protected abstract void addUserValues(LinkedHashMap<String, Object> values, T user);

    @Override protected LinkedHashMap<String, Object> values(T user) {
        LinkedHashMap<String, Object> values = new LinkedHashMap<>();
        values.put("name", user.getName()); values.put("phone", user.getPhone()); values.put("email", user.getEmail());
        values.put("password_hash", user.getPasswordHash()); values.put("password_salt", user.getPasswordSalt());
        addUserValues(values, user);
        return values;
    }

    @Override protected T mapRow(ResultSet row) throws SQLException { return createUser(row); }

    @Override public Optional<T> findByEmail(String email) {
        return queryOne("SELECT * FROM " + tableName() + " WHERE email = ?", java.util.List.of(email.toLowerCase().trim()));
    }
}
