package com.laundrylink.db.config;

import com.laundrylink.bl.DemoDataSeeder;
import com.laundrylink.bl.exception.DatabaseException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/** Creates the database/schema and loads demo data before the login window opens. */
public final class DatabaseInitializer {
    private DatabaseInitializer() { }

    public static void initialize() { initialize(false); }

    public static void initialize(boolean resetDemoData) {
        DatabaseConnection config = DatabaseConnection.getInstance();
        try (Connection server = config.openServerConnection(); Statement statement = server.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS `" + config.getDatabaseName() + "`");
        } catch (SQLException exception) {
            throw new DatabaseException("Could not create or open the laundrylink database. Start MySQL in XAMPP and try again.", exception);
        }

        List<URL> scripts = schemaScripts();
        if (scripts.isEmpty()) throw new DatabaseException("No db/schema*.sql files were found in the application resources.", null);
        for (URL script : scripts) runScript(script);
        if (resetDemoData) clearDemoData();
        if (tablesAreEmpty()) DemoDataSeeder.seed();
    }

    private static List<URL> schemaScripts() {
        List<URL> scripts = new ArrayList<>();
        try {
            Enumeration<URL> roots = DatabaseInitializer.class.getClassLoader().getResources("db");
            while (roots.hasMoreElements()) {
                URL root = roots.nextElement();
                if ("jar".equalsIgnoreCase(root.getProtocol())) {
                    JarURLConnection jarConnection = (JarURLConnection) root.openConnection();
                    try (JarFile jar = jarConnection.getJarFile()) {
                        Enumeration<JarEntry> entries = jar.entries();
                        while (entries.hasMoreElements()) {
                            JarEntry entry = entries.nextElement();
                            if (entry.getName().startsWith("db/schema") && entry.getName().endsWith(".sql")) {
                                scripts.add(new URL("jar:" + jarConnection.getJarFileURL() + "!/" + entry.getName()));
                            }
                        }
                    }
                } else if ("file".equalsIgnoreCase(root.getProtocol())) {
                    try (var paths = Files.list(Path.of(root.toURI()))) {
                        paths.filter(Files::isRegularFile).filter(path -> path.getFileName().toString().startsWith("schema") && path.toString().endsWith(".sql"))
                                .map(path -> { try { return path.toUri().toURL(); } catch (IOException e) { throw new IllegalStateException(e); } })
                                .forEach(scripts::add);
                    }
                }
            }
        } catch (Exception exception) {
            throw new DatabaseException("Could not find schema files.", exception);
        }
        scripts.sort((first, second) -> first.toExternalForm().compareToIgnoreCase(second.toExternalForm()));
        return Collections.unmodifiableList(scripts);
    }

    private static void runScript(URL script) {
        try (InputStream input = script.openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
             Connection connection = DatabaseConnection.getInstance().openConnection();
             Statement statement = connection.createStatement()) {
            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("--") || trimmed.isEmpty()) continue;
                sql.append(line).append('\n');
            }
            for (String command : sql.toString().split(";")) {
                if (!command.isBlank()) statement.execute(command);
            }
        } catch (IOException | SQLException exception) {
            throw new DatabaseException("Could not apply " + Path.of(script.getPath()).getFileName() + ".", exception);
        }
    }

    private static boolean tablesAreEmpty() {
        String sql = "SELECT (SELECT COUNT(*) FROM customers) + (SELECT COUNT(*) FROM staff) + (SELECT COUNT(*) FROM admins) + (SELECT COUNT(*) FROM laundry_services) + (SELECT COUNT(*) FROM equipment) + (SELECT COUNT(*) FROM suppliers) + (SELECT COUNT(*) FROM orders) + (SELECT COUNT(*) FROM order_items) + (SELECT COUNT(*) FROM order_staff) + (SELECT COUNT(*) FROM service_assignments) + (SELECT COUNT(*) FROM payments) + (SELECT COUNT(*) FROM refunds) + (SELECT COUNT(*) FROM feedback) + (SELECT COUNT(*) FROM inventory_items) + (SELECT COUNT(*) FROM inventory_transactions) + (SELECT COUNT(*) FROM audit_logs) + (SELECT COUNT(*) FROM performance_reports)";
        try (Connection connection = DatabaseConnection.getInstance().openConnection(); Statement statement = connection.createStatement(); var result = statement.executeQuery(sql)) {
            return result.next() && result.getLong(1) == 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Could not check whether demo data is needed.", exception);
        }
    }

    private static void clearDemoData() {
        String[] tables = {"audit_logs", "performance_reports", "inventory_transactions", "service_assignments", "feedback",
                "refunds", "payments", "order_staff", "order_items", "orders", "inventory_items", "suppliers",
                "equipment", "laundry_services", "customers", "staff", "admins"};
        try (Connection connection = DatabaseConnection.getInstance().openConnection(); Statement statement = connection.createStatement()) {
            for (String table : tables) statement.executeUpdate("DELETE FROM " + table);
            statement.executeUpdate("ALTER TABLE orders AUTO_INCREMENT = 1001");
        } catch (SQLException exception) {
            throw new DatabaseException("Could not reset demo data.", exception);
        }
    }
}
