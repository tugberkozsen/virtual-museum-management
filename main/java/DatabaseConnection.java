package org.museum.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DatabaseConnection {

    private static final Logger LOGGER =
            Logger.getLogger(DatabaseConnection.class.getName());

    private static final String PROPERTIES_FILE = "db.properties";

    private static final String PROP_URL      = "db.url";
    private static final String PROP_USER     = "db.username";
    private static final String PROP_PASSWORD = "db.password";

    private Connection connection;

    private final String url;
    private final String username;
    private final String password;

    private DatabaseConnection() {
        Properties props = loadProperties();
        this.url      = props.getProperty(PROP_URL);
        this.username = props.getProperty(PROP_USER);
        this.password = props.getProperty(PROP_PASSWORD);

        validateProperties();   // fail fast with a clear message
        this.connection = openConnection();
    }

    private static final class SingletonHolder {
        private static final DatabaseConnection INSTANCE = new DatabaseConnection();
    }

    public static DatabaseConnection getInstance() {
        return SingletonHolder.INSTANCE;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(3)) {
                LOGGER.info("Database connection is stale or closed — reconnecting...");
                connection = openConnection();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to validate existing connection.", e);
            connection = openConnection();   // attempt recovery
        }
        return connection;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    LOGGER.info("Database connection closed successfully.");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error while closing the database connection.", e);
            } finally {
                connection = null;
            }
        }
    }

    public void printConnectionInfo() {
        try {
            if (connection != null && !connection.isClosed()) {
                System.out.println("=== Database Connection Status ===");
                System.out.println("  URL      : " + url);
                System.out.println("  User     : " + username);
                System.out.println("  Schema   : "
                        + connection.getCatalog());
                System.out.println("  Valid    : " + connection.isValid(2));
                System.out.println("  AutoCommit: " + connection.getAutoCommit());
                System.out.println("==================================");
            } else {
                System.out.println("[DB] No active connection.");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Unable to retrieve connection metadata.", e);
        }
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in =
                     DatabaseConnection.class
                             .getClassLoader()
                             .getResourceAsStream(PROPERTIES_FILE)) {

            if (in == null) {
                throw new RuntimeException(
                        "'" + PROPERTIES_FILE + "' not found on the classpath.\n"
                                + "Create src/main/resources/" + PROPERTIES_FILE
                                + " — see the template in this file's Javadoc.");
            }
            props.load(in);
            LOGGER.info("Database properties loaded from " + PROPERTIES_FILE);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read " + PROPERTIES_FILE, e);
        }
        return props;
    }

    private void validateProperties() {
        if (isBlank(url))       throwMissingProperty(PROP_URL);
        if (isBlank(username))  throwMissingProperty(PROP_USER);
        if (password == null)   throwMissingProperty(PROP_PASSWORD); // blank password is allowed
    }

    private static void throwMissingProperty(String key) {
        throw new RuntimeException(
                "Required property '" + key + "' is missing or empty in "
                        + PROPERTIES_FILE);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private Connection openConnection() {
        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection conn = DriverManager.getConnection(url, username, password);
            LOGGER.info("Successfully connected to the database: " + url);
            return conn;

        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                    "MySQL JDBC driver not found. "
                            + "Ensure com.mysql:mysql-connector-j is on the classpath.", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to establish database connection to: " + url
                            + "\nCheck credentials and server availability.", e);
        }
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException(
                "Cloning a Singleton is not allowed.");
    }
}
