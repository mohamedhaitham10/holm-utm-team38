package holm.dataaccess;

import java.sql.*;
import java.util.*;
import java.util.function.Supplier;
import java.time.*;
import java.nio.charset.StandardCharsets;
import java.io.*;

public final class Database {
    private static Connection connection;

    private Database() {}

    public static synchronized void connect(String url, String user, String password) throws Exception {
        connection = DriverManager.getConnection(url, user, password);
        connection.setAutoCommit(false);
    }

    public static synchronized void close() throws SQLException {
        if (connection != null)
            connection.close();
    }

    public static synchronized <T> T transaction(Supplier<T> work) {
        try {
            T value = work.get();
            connection.commit();
            return value;
        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (SQLException rollback) {
                e.addSuppressed(rollback);
            }
            if (e instanceof RuntimeException r)
                throw r;
            throw new StorageException(e);
        }
    }

    public static class StorageException extends RuntimeException {
        StorageException(Exception e) {
            super("Storage operation failed.", e);
        }
    }

    @FunctionalInterface
    interface Reader<T> {
        T read(ResultSet row) throws SQLException;
    }

    private static PreparedStatement prepare(String sql, boolean keys, Object... args) throws SQLException {
        var ps = connection.prepareStatement(sql,
                keys ? Statement.RETURN_GENERATED_KEYS : Statement.NO_GENERATED_KEYS);
        for (int i = 0; i < args.length; i++)
            ps.setObject(i + 1, args[i] instanceof Enum<?> e ? e.name() : args[i]);
        return ps;
    }

    static int change(String sql, Object... args) {
        try (var ps = prepare(sql, false, args)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException(e);
        }
    }

    static int insert(String sql, Object... args) {
        try (var ps = prepare(sql, true, args)) {
            ps.executeUpdate();
            try (var keys = ps.getGeneratedKeys()) {
                if (!keys.next())
                    throw new SQLException("No generated key");
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new StorageException(e);
        }
    }

    static <T> List<T> list(String sql, Reader<T> read, Object... args) {
        try (var ps = prepare(sql, false, args); var rs = ps.executeQuery()) {
            List<T> values = new ArrayList<>();
            while (rs.next())
                values.add(read.read(rs));
            return values;
        } catch (SQLException e) {
            throw new StorageException(e);
        }
    }

    static <T> T one(String sql, Reader<T> read, Object... args) {
        var values = list(sql, read, args);
        if (values.isEmpty())
            throw new IllegalArgumentException("Record not found. Refresh and check the selected ID.");
        return values.get(0);
    }

    static LocalDateTime time(ResultSet r, String field) throws SQLException {
        return r.getObject(field, LocalDateTime.class);
    }

    public static void initializeDemo() throws Exception {
        try (var rs = connection.getMetaData().getTables(connection.getCatalog(), null, "%",
                new String[]{"TABLE", "BASE TABLE"})) {
            while (rs.next())
                if ("FLIGHT_PLAN".equalsIgnoreCase(rs.getString("TABLE_NAME"))) {
                    change("CREATE TABLE IF NOT EXISTS DEMO_FEED(plan_id INT PRIMARY KEY, feed_mode VARCHAR(12) NOT NULL, FOREIGN KEY(plan_id) REFERENCES FLIGHT_PLAN(plan_id))");
                    connection.commit();
                    return;
                }
        }

        for (String file : List.of("/schema.sql", "/demo.sql")) {
            try (var stream = Database.class.getResourceAsStream(file)) {
                String ddl = new String(Objects.requireNonNull(stream).readAllBytes(),
                        StandardCharsets.UTF_8);
                for (String sql : ddl.replaceAll("(?m)--.*$", "").split(";\\s*(?:\\r?\\n|$)"))
                    if (!sql.isBlank())
                        change(sql);
            }
        }
        connection.commit();
    }
}
