package com.laundrylink.db.config;

import com.laundrylink.bl.exception.DatabaseException;
import com.laundrylink.bl.model.PaymentMethod;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Properties;
import java.util.Set;

/** GoF Singleton that reads the one app.properties file and opens JDBC connections. */
public final class DatabaseConnection {
    private final String url;
    private final String user;
    private final String password;
    private final String databaseName;
    private final String serverUrl;
    private final Set<PaymentMethod> unavailablePaymentMethods;

    private DatabaseConnection() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getResourceAsStream("/app.properties")) {
            if (input == null) throw new IOException("app.properties was not found.");
            properties.load(input);
        } catch (IOException exception) {
            throw new DatabaseException("Cannot read database settings.", exception);
        }
        url = required(properties, "database.url");
        user = required(properties, "database.user");
        password = properties.getProperty("database.password", "");
        int slash = url.lastIndexOf('/');
        if (slash < 0 || slash == url.length() - 1) throw new DatabaseException("database.url must include a database name.", null);
        String path = url.substring(slash + 1);
        databaseName = path.split("\\?", 2)[0];
        if (!databaseName.matches("[A-Za-z0-9_]+")) throw new DatabaseException("The database name must use letters, numbers or underscores.", null);
        serverUrl = url.substring(0, slash + 1);
        EnumSet<PaymentMethod> disabled = EnumSet.noneOf(PaymentMethod.class);
        String unavailable = properties.getProperty("payment.unavailable-methods", "");
        for (String item : unavailable.split(",")) {
            if (!item.isBlank()) {
                try { disabled.add(PaymentMethod.valueOf(item.trim().toUpperCase().replace(' ', '_'))); }
                catch (IllegalArgumentException exception) { throw new DatabaseException("Unknown unavailable payment method: " + item.trim(), exception); }
            }
        }
        unavailablePaymentMethods = Collections.unmodifiableSet(disabled);
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) throw new DatabaseException("Missing setting: " + key, null);
        return value.trim();
    }

    private static class Holder {
        private static final DatabaseConnection INSTANCE = new DatabaseConnection();
    }
    public static DatabaseConnection getInstance() { return Holder.INSTANCE; }
    public String getUrl() { return url; }
    public String getDatabaseName() { return databaseName; }
    public String getServerUrl() { return serverUrl; }
    public String getUser() { return user; }
    public String getPassword() { return password; }
    public Set<PaymentMethod> getUnavailablePaymentMethods() { return unavailablePaymentMethods; }
    public boolean isPaymentMethodAvailable(PaymentMethod method) { return !unavailablePaymentMethods.contains(method); }
    public Connection openConnection() throws SQLException { return DriverManager.getConnection(url, user, password); }
    public Connection openServerConnection() throws SQLException { return DriverManager.getConnection(serverUrl, user, password); }
}
