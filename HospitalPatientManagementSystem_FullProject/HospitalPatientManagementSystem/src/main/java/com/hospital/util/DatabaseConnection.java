package com.hospital.util;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens JDBC connections.
 *
 * <p>MySQL is used when it is reachable (configured with DB_URL, DB_USER and DB_PASSWORD).
 * When it is not, the application falls back to an embedded H2 database stored in
 * {@code ~/.hospital-pms}, so the system can still be demonstrated without a database server.
 * Set {@code HPMS_DB=mysql} to forbid the fallback, or {@code HPMS_DB=embedded} to skip MySQL
 * (the {@code hpms.db} system property does the same and wins over the variable).</p>
 */
public final class DatabaseConnection {

    public enum Mode { MYSQL, EMBEDDED }

    private static final String DEFAULT_MYSQL_URL =
            "jdbc:mysql://localhost:3306/hospital_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static volatile Mode mode;
    private static String url;
    private static String user;
    private static String password;
    private static String mysqlError;

    private DatabaseConnection() { }

    /** Decides which database to use. Safe to call more than once. */
    public static synchronized void initialize() {
        if (mode != null) return;
        String preference = System.getProperty("hpms.db", env("HPMS_DB", "auto")).toLowerCase();
        String mysqlUrl = env("DB_URL", DEFAULT_MYSQL_URL);
        String mysqlUser = env("DB_USER", "root");
        String mysqlPassword = env("DB_PASSWORD", "");

        if (!preference.equals("embedded")) {
            Properties props = new Properties();
            props.setProperty("user", mysqlUser);
            props.setProperty("password", mysqlPassword);
            props.setProperty("connectTimeout", "3000");
            try (Connection ignored = DriverManager.getConnection(mysqlUrl, props)) {
                url = mysqlUrl;
                user = mysqlUser;
                password = mysqlPassword;
                mode = Mode.MYSQL;
                return;
            } catch (SQLException ex) {
                mysqlError = ex.getMessage();
                if (preference.equals("mysql")) {
                    throw new IllegalStateException("MySQL is not reachable: " + ex.getMessage(), ex);
                }
            }
        }

        Path file = Path.of(System.getProperty("user.home"), ".hospital-pms", "hospital");
        url = "jdbc:h2:file:" + file.toString().replace('\\', '/') + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE";
        user = "sa";
        password = "";
        mode = Mode.EMBEDDED;
    }

    public static Connection getConnection() throws SQLException {
        if (mode == null) initialize();
        return DriverManager.getConnection(url, user, password);
    }

    public static Mode mode() {
        if (mode == null) initialize();
        return mode;
    }

    public static boolean isEmbedded() { return mode() == Mode.EMBEDDED; }

    /** A short human-readable description of the active database. */
    public static String describe() {
        return isEmbedded() ? "Embedded H2 database" : "MySQL server";
    }

    /** The JDBC URL in use, without credentials. */
    public static String url() {
        mode();
        return url;
    }

    /** Why MySQL could not be used, or null when it was used or not attempted. */
    public static String mysqlError() { return mysqlError; }

    public static boolean testConnection() {
        try (Connection ignored = getConnection()) {
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }
}
