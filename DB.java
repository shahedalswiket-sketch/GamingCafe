package cafesystemguii;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection helper.
 *
 * Connection settings are read (in this order) from:
 *   1. Environment variables: DB_URL, DB_USER, DB_PASSWORD
 *   2. A local file named db.properties in the project folder (not committed to Git)
 *   3. Defaults below
 *
 * Copy db.properties.example to db.properties and put your own MySQL password there.
 */
class DB {
    private static final Properties CONFIG = loadConfig();

    private static final String URL  = setting("DB_URL", "db.url", "jdbc:mysql://localhost:3306/cafe");
    private static final String USER = setting("DB_USER", "db.user", "root");
    private static final String PASS = setting("DB_PASSWORD", "db.password", "");

    private static Properties loadConfig() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException ignored) {
            // No local config file - fall back to environment variables / defaults
        }
        return p;
    }

    private static String setting(String envName, String propName, String defaultValue) {
        String env = System.getenv(envName);
        if (env != null && !env.isEmpty()) return env;
        return CONFIG.getProperty(propName, defaultValue);
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
