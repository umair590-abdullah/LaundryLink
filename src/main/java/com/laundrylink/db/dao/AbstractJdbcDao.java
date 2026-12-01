package com.laundrylink.db.dao;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.IdentifiedEntity;
import com.laundrylink.db.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Shared JDBC template keeps SQL execution and error handling out of controllers. */
public abstract class AbstractJdbcDao<T extends IdentifiedEntity> implements CrudDao<T> {
    protected abstract String tableName();
    protected abstract LinkedHashMap<String, Object> values(T entity);
    protected abstract T mapRow(ResultSet row) throws SQLException;
    protected abstract String entityName();
    protected DatabaseConnection connectionProvider() { return DatabaseConnection.getInstance(); }

    protected final LinkedHashMap<String, Object> columns(Object... namesAndValues) {
        LinkedHashMap<String, Object> fields = new LinkedHashMap<>();
        for (int i = 0; i < namesAndValues.length; i += 2) fields.put((String) namesAndValues[i], namesAndValues[i + 1]);
        return fields;
    }
    protected static LocalDateTime dateTime(ResultSet row, String column) throws SQLException {
        Timestamp value = row.getTimestamp(column);
        return value == null ? null : value.toLocalDateTime();
    }
    protected static LocalDate date(ResultSet row, String column) throws SQLException {
        Date value = row.getDate(column);
        return value == null ? null : value.toLocalDate();
    }
    protected static Integer nullableInt(ResultSet row, String column) throws SQLException {
        int value = row.getInt(column);
        return row.wasNull() ? null : value;
    }

    @Override public T save(T entity) {
        LinkedHashMap<String, Object> fields = values(entity);
        String columns = String.join(", ", fields.keySet());
        String marks = String.join(", ", java.util.Collections.nCopies(fields.size(), "?"));
        String sql = "INSERT INTO " + tableName() + " (" + columns + ") VALUES (" + marks + ")";
        try (Connection connection = connectionProvider().openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, new ArrayList<>(fields.values()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) { if (keys.next()) entity.setId(keys.getInt(1)); }
            return entity;
        } catch (SQLException exception) { throw databaseError("save", exception); }
    }

    @Override public Optional<T> findById(int id) { return queryOne("SELECT * FROM " + tableName() + " WHERE id = ?", List.of(id)); }

    @Override public List<T> findAll() { return queryMany("SELECT * FROM " + tableName() + " ORDER BY id", List.of()); }

    @Override public T update(T entity) {
        LinkedHashMap<String, Object> fields = values(entity);
        String assignments = String.join(", ", fields.keySet().stream().map(column -> column + " = ?").toList());
        List<Object> parameters = new ArrayList<>(fields.values());
        parameters.add(entity.getId());
        String sql = "UPDATE " + tableName() + " SET " + assignments + " WHERE id = ?";
        try (Connection connection = connectionProvider().openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            if (statement.executeUpdate() == 0) throw new DatabaseException(entityName() + " was not found for update.", null);
            return entity;
        } catch (SQLException exception) { throw databaseError("update", exception); }
    }

    @Override public boolean delete(int id) {
        try (Connection connection = connectionProvider().openConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM " + tableName() + " WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) { throw databaseError("delete", exception); }
    }

    protected Optional<T> queryOne(String sql, List<?> parameters) {
        List<T> rows = queryMany(sql, parameters);
        return rows.stream().findFirst();
    }

    protected List<T> queryMany(String sql, List<?> parameters) {
        try (Connection connection = connectionProvider().openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            try (ResultSet rows = statement.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (rows.next()) results.add(mapRow(rows));
                return results;
            }
        } catch (SQLException exception) { throw databaseError("read", exception); }
    }

    protected int executeUpdate(String sql, List<?> parameters) {
        try (Connection connection = connectionProvider().openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            return statement.executeUpdate();
        } catch (SQLException exception) { throw databaseError("update", exception); }
    }

    protected Optional<Integer> findId(String table, String column, Object value) {
        String sql = "SELECT id FROM " + table + " WHERE " + column + " = ?";
        try (Connection connection = connectionProvider().openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, value);
            try (ResultSet row = statement.executeQuery()) { return row.next() ? Optional.of(row.getInt(1)) : Optional.empty(); }
        } catch (SQLException exception) { throw databaseError("read", exception); }
    }

    protected DatabaseException databaseError(String action, SQLException cause) {
        return new DatabaseException("Could not " + action + " " + entityName() + ". " + cause.getMessage(), cause);
    }

    private static void bind(PreparedStatement statement, List<?> parameters) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) statement.setObject(i + 1, parameters.get(i));
    }
}
